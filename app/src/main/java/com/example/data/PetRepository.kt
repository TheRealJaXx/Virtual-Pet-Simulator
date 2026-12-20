package com.example.data

import android.content.Context
import com.aistudio.pocketpal.shared.AccessoryItem
import com.aistudio.pocketpal.shared.AdClaimQuotaEngine
import com.aistudio.pocketpal.shared.AdClaimQuotaStatus
import com.aistudio.pocketpal.shared.AlbumEngine
import com.aistudio.pocketpal.shared.CareActionOutcome
import com.aistudio.pocketpal.shared.DailyCheckInEngine
import com.aistudio.pocketpal.shared.DailyCheckInReward
import com.aistudio.pocketpal.shared.EconomyConfig
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.FoodItem
import com.aistudio.pocketpal.shared.GoalItem
import com.aistudio.pocketpal.shared.GoalMetric
import com.aistudio.pocketpal.shared.GoalsEngine
import com.aistudio.pocketpal.shared.MiniGameEngine
import com.aistudio.pocketpal.shared.MiniGameQuota
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.PetRequest
import com.aistudio.pocketpal.shared.PetRequestEngine
import com.aistudio.pocketpal.shared.PetSitterEngine
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PetSpecies
import com.aistudio.pocketpal.shared.ResetPinCrypto
import com.aistudio.pocketpal.shared.RoomTheme
import com.aistudio.pocketpal.shared.SitterHireMethod
import com.aistudio.pocketpal.shared.StatDecayEngine
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import java.util.TimeZone

class PetRepository(
  private val db: FirebaseFirestore,
  private val localCache: PetLocalCache,
  private val appContext: Context,
  private val auth: FirebaseAuth = Firebase.auth,
) : PetGateway {
  constructor(context: Context) : this(
    db = FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    ),
    localCache = PetLocalCache(context.applicationContext),
    appContext = context.applicationContext,
  )

  private val logScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private fun requireUserId(expectedUserId: String? = null): String {
    val uid = auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    if (expectedUserId != null) {
      check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user access." }
    }
    return uid
  }

  private fun slotDocId(raw: String?): String {
    val candidate = raw.orEmpty().trim()
    return if (candidate in PetSnapshot.PET_SLOT_IDS) candidate else PET_DOC_ID
  }

  private suspend fun toLiveSnapshot(
    profile: PetProfile,
    bakedOffset: Long,
  ): PetSnapshot {
    val slot = slotDocId(profile.docId)
    val decay = localCache.readUnconsumedDecay(slot)
    val birthOffset = localCache.readBirthOffsetMillis(slot)
    return profile.toSnapshot(bakedOffset, birthOffset).copy(
      unconsumedHungerMs = decay.hungerMs,
      unconsumedHygieneMs = decay.hygieneMs,
      unconsumedHappinessMs = decay.happinessMs,
      unconsumedEnergyMs = decay.energyMs,
    )
  }

  private fun fireUpdate(
    docRef: DocumentReference,
    fields: Map<String, Any>,
    path: String,
  ) {
    docRef.update(fields).addOnFailureListener { err ->
      handleFirestoreError(err, OperationType.UPDATE, path)
    }
  }

  private fun economyDocRef(userId: String): DocumentReference =
    db.collection("users").document(userId).collection("settings").document(ECONOMY_DOC_ID)

  private fun localTodayEpochDay(nowMillis: Long): Int {
    val tzOffset = TimeZone.getDefault().getOffset(nowMillis).toLong()
    return DailyCheckInEngine.localEpochDay(nowMillis, tzOffset)
  }

  private suspend fun saveEconomy(userId: String, state: EconomyState) {
    localCache.saveEconomyState(state)
    val docRef = economyDocRef(userId)
    docRef.set(EconomyCodec.toFirestoreMap(userId, state)).addOnFailureListener { err ->
      handleFirestoreError(err, OperationType.WRITE, docRef.path)
    }
  }

  private suspend fun readEconomyBestEffort(userId: String): EconomyState {
    val local = localCache.readEconomyState()
    return try {
      val cached = economyDocRef(userId).get(Source.CACHE).await()
      if (cached.exists()) {
        EconomyCodec.fromFirestoreFields(cached.data)
      } else {
        local
      }
    } catch (_: Exception) {
      local
    }
  }

  private suspend fun consumeActiveRequestIfMatched(
    slotId: String,
    nowMillis: Long,
  ) {
    val current = localCache.readPetRequestSlot(slotId)
    localCache.savePetRequestSlot(
      slotId,
      PetRequestSlotState(
        activeRequest = null,
        nextRequestAtMillis = nowMillis + PetRequestEngine.nextIntervalMillis(nowMillis + slotId.hashCode()),
      ),
    )
    if (current.activeRequest != null) {
      // Request fulfilled and cleared; next scheduled in 2-4h virtual time.
    }
  }

  override fun observePets(userId: String): Flow<List<PetProfile>> = flow {
    requireUserId(userId)
    val colRef = db.collection("users").document(userId).collection("pet")
    emitAll(
      colRef.snapshots()
        .map { snapshot ->
          val rawProfiles = snapshot.documents.mapNotNull { doc ->
            doc.toObject(
              PetProfile::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )?.let { prof ->
              if (prof.docId.isBlank()) prof.copy(docId = doc.id) else prof
            }
          }
          val slotOrder = PetSnapshot.PET_SLOT_IDS.withIndex().associate { it.value to it.index }
          val sorted = rawProfiles
            .sortedBy { slotOrder[it.docId] ?: Int.MAX_VALUE }
            .take(PetSnapshot.MAX_PET_SLOTS)

          val virtualNow = localCache.currentVirtualTimeMillis()
          val bakedOffset = localCache.readBakedOffsetMillis()
          val lastActiveAt = localCache.readLastActiveAtMillis()
          for (profile in sorted) {
            val slot = slotDocId(profile.docId)
            val decayed = StatDecayEngine.applyElapsedDecay(
              snapshot = toLiveSnapshot(profile, bakedOffset),
              nowMillis = virtualNow,
              lastActiveAtMillis = lastActiveAt,
            )
            if (decayed.stage == EvolutionStage.EGG) {
              localCache.ensureEggStartMillis(slot, virtualNow)
            }
            if (slot == PET_DOC_ID) {
              localCache.saveSnapshot(decayed)
            }
          }
          sorted
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
          }
          throw error
        }
    )
  }

  override fun observePet(userId: String): Flow<PetProfile?> =
    observePets(userId).map { it.firstOrNull() }

  override fun observeActivityLogs(userId: String): Flow<List<ActivityLogEntry>> = flow {
    requireUserId(userId)
    val path = "users/$userId/activity_logs"
    emitAll(
      db.collection("users").document(userId).collection("activity_logs")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(25)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            ActivityLogEntry::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  override fun observeEconomy(userId: String): Flow<EconomyState> = flow {
    requireUserId(userId)
    val docRef = economyDocRef(userId)
    emitAll(
      docRef.snapshots()
        .map { snapshot ->
          val state = if (snapshot.exists()) {
            EconomyCodec.fromFirestoreFields(snapshot.data)
          } else {
            localCache.readEconomyState()
          }
          localCache.saveEconomyState(state)
          state
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
          }
          emit(localCache.readEconomyState())
        }
    )
  }

  override suspend fun ensureEconomyFresh(userId: String, pets: List<PetProfile>) {
    try {
      val uid = requireUserId(userId)
      val virtualNow = localCache.currentVirtualTimeMillis()
      val today = localTodayEpochDay(virtualNow)
      val current = readEconomyBestEffort(uid)
      val nextGoals = GoalsEngine.refreshIfNeeded(current.goals, today)
      var nextAlbum = current.album
      for (pet in pets) {
        val sp = PetSpecies.fromNameOrDefault(pet.species)
        val st = EvolutionStage.fromNameOrDefault(pet.stage)
        nextAlbum = AlbumEngine.recordStage(nextAlbum, sp, st)
        for (acc in pet.unlockedAccessories) {
          nextAlbum = AlbumEngine.recordAccessory(nextAlbum, acc)
        }
        for (th in pet.unlockedThemes) {
          nextAlbum = AlbumEngine.recordTheme(nextAlbum, th)
        }
      }
      val next = current.copy(goals = nextGoals, album = nextAlbum)
      if (next != current) {
        saveEconomy(uid, next)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
      // Non-fatal background sync.
    }
  }

  override suspend fun createInitialPet(
    userId: String,
    slotId: String,
    petName: String,
    species: PetSpecies,
  ): Result<String> {
    return try {
      val uid = requireUserId(userId)
      val cleanName = petName.trim().take(20)
      require(cleanName.isNotEmpty()) { "Please enter a name for your pet." }

      val petCol = db.collection("users").document(uid).collection("pet")
      val existingSpeciesBySlot: Map<String, String?> = try {
        val serverDocs = withTimeout(AWAIT_TIMEOUT_MILLIS) { petCol.get().await() }
        serverDocs.documents.associate { doc -> doc.id to doc.getString("species") }
      } catch (_: Exception) {
        try {
          val cachedDocs = withTimeout(AWAIT_TIMEOUT_MILLIS) { petCol.get(Source.CACHE).await() }
          cachedDocs.documents.associate { doc -> doc.id to doc.getString("species") }
        } catch (_: Exception) {
          localCache.readLocalPets().associate { slotDocId(it.docId) to it.species }
        }
      }

      val occupiedSlots = existingSpeciesBySlot.keys
      val requested = slotDocId(slotId)
      val targetSlot = if (requested !in occupiedSlots) {
        requested
      } else {
        PetSnapshot.PET_SLOT_IDS.firstOrNull { it !in occupiedSlots }
          ?: return Result.failure(IllegalStateException("All ${PetSnapshot.MAX_PET_SLOTS} pet slots are full. Reset a slot first!"))
      }

      val duplicateExists = existingSpeciesBySlot.any { (existingSlot, existingSpecies) ->
        existingSlot != targetSlot && existingSpecies == species.name
      }
      require(!duplicateExists) {
        "You already have a ${species.displayName}! Pick a different pet."
      }

      if (occupiedSlots.isEmpty()) {
        localCache.resetTimeOffset()
      }
      val currentTimeOffset = localCache.readTimeOffsetMillis()
      val virtualNow = System.currentTimeMillis() + currentTimeOffset
      val economy = readEconomyBestEffort(uid)
      val bonusCoins = economy.pendingBonusCoins.coerceAtLeast(0)
      val startingCoins = (60 + bonusCoins).coerceAtMost(1_000_000)
      val profile = PetProfile(
        docId = targetSlot,
        userId = uid,
        name = cleanName,
        species = species.name,
        speciesPalette = species.defaultPalette.name,
        stage = EvolutionStage.EGG.name,
        xp = 0L,
        coins = startingCoins.toLong(),
        hunger = 0L,
        hygiene = 0L,
        energy = 100L,
        happiness = 0L,
        health = 100L,
        education = 0L,
        music = 0L,
        sleeping = false,
        poopPresent = false,
        poopCount = 0L,
        poopCreatedAtMillis = 0L,
        lastPoopAtMillis = virtualNow,
        lowHungerSinceMillis = 0L,
        sick = false,
        sickDosesRemaining = 0L,
        equippedAccessoryId = "",
        unlockedAccessories = emptyList(),
        equippedThemeId = "COTTAGE_DAY",
        unlockedThemes = listOf("COTTAGE_DAY"),
        checkInStreak = 0L,
        lastCheckInEpochDay = 0L,
      )

      localCache.setBirthOffsetMillis(targetSlot, currentTimeOffset)
      localCache.setEggStartMillis(targetSlot, virtualNow)
      localCache.clearUnconsumedDecay(targetSlot)
      withTimeout(AWAIT_TIMEOUT_MILLIS) {
        petCol.document(targetSlot).set(profile.toCreateMap()).await()
      }
      if (bonusCoins > 0) {
        saveEconomy(uid, economy.copy(pendingBonusCoins = 0))
      }
      localCache.setActiveSlotId(targetSlot)

      appendLogFireAndForget(
        userId = uid,
        actionType = "HATCH",
        title = "Adopted a ${species.displayName} egg named $cleanName!",
        coinsDelta = startingCoins,
        xpDelta = 0,
      )
      if (targetSlot == PET_DOC_ID) {
        syncSurfaces(profile.toSnapshot(birthOffsetMillis = currentTimeOffset))
      }
      Result.success(targetSlot)
    } catch (e: TimeoutCancellationException) {
      Result.failure(IllegalStateException("Connection timed out while adopting your egg. Please try again."))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, "users/$userId/pet/$slotId")
      Result.failure(e)
    }
  }

  override suspend fun completeEggHatch(
    userId: String,
    currentPet: PetProfile,
  ): Result<Unit> {
    val slotId = slotDocId(currentPet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      val virtualNow = localCache.currentVirtualTimeMillis()
      val bakedOffset = localCache.readBakedOffsetMillis()
      val birthOffset = localCache.readBirthOffsetMillis(slotId)
      val outcome = StatDecayEngine.completeEggHatch(
        snapshot = currentPet.toSnapshot(bakedOffset, birthOffset),
        nowMillis = virtualNow,
      )
      val s = outcome.updated
      withTimeout(AWAIT_TIMEOUT_MILLIS) {
        db.collection("users").document(uid).collection("pet").document(slotId)
          .update(
            mapOf(
              "stage" to s.stage.name,
              "hunger" to s.hunger.toLong(),
              "hygiene" to s.hygiene.toLong(),
              "energy" to s.energy.toLong(),
              "happiness" to s.happiness.toLong(),
              "health" to s.health.toLong(),
              "education" to s.education.toLong(),
              "music" to s.music.toLong(),
              "sleeping" to false,
              "poopPresent" to false,
              "poopCount" to 0L,
              "poopCreatedAtMillis" to 0L,
              "lastPoopAtMillis" to s.lastPoopAtMillis,
              "lowHungerSinceMillis" to s.lowHungerSinceMillis,
              "sick" to false,
              "sickDosesRemaining" to 0L,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }

      localCache.markBakedOffsetMatchesCurrentTimeOffset()
      localCache.setEggStartMillis(slotId, 0L)
      localCache.clearUnconsumedDecay(slotId)
      val today = localTodayEpochDay(virtualNow)
      val economy = readEconomyBestEffort(uid)
      val sp = PetSpecies.fromNameOrDefault(currentPet.species)
      val isNewSpecies = !economy.album.hasEverOwned(sp)
      val nextAlbum = AlbumEngine.recordStage(economy.album, sp, EvolutionStage.BABY)
      val nextGoals = if (isNewSpecies) {
        GoalsEngine.recordEvent(economy.goals, today, GoalMetric.HATCH_NEW_SPECIES)
      } else {
        GoalsEngine.refreshIfNeeded(economy.goals, today)
      }
      saveEconomy(uid, economy.copy(goals = nextGoals, album = nextAlbum))
      appendLogFireAndForget(
        userId = uid,
        actionType = "HATCH",
        title = outcome.logTitle.take(80),
        coinsDelta = 0,
        xpDelta = 0,
      )
      if (slotId == PET_DOC_ID) syncSurfaces(s)
      Result.success(Unit)
    } catch (e: TimeoutCancellationException) {
      Result.failure(IllegalStateException("Connection timed out while hatching. Please try again."))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  override suspend fun performCareAction(
    userId: String,
    currentPet: PetProfile,
    action: PetCareAction,
    activeRequest: PetRequest?,
    awardCleanHappiness: Boolean,
  ): Result<CareResultWithBonus> {
    val slotId = slotDocId(currentPet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      val virtualNow = localCache.currentVirtualTimeMillis()
      val bakedOffset = localCache.readBakedOffsetMillis()
      val lastActiveAt = localCache.readLastActiveAtMillis()
      val outcome = StatDecayEngine.applyCareAction(
        snapshot = toLiveSnapshot(currentPet, bakedOffset),
        action = action,
        nowMillis = virtualNow,
        lastActiveAtMillis = lastActiveAt,
        awardCleanHappiness = awardCleanHappiness,
      )
      val matchedReq = PetRequestEngine.matchesCareAction(activeRequest, action, virtualNow)
      val reqBonusCoins = if (matchedReq) EconomyConfig.REQUEST_REWARD_COINS else 0
      val reqBonusHappy = if (matchedReq) EconomyConfig.REQUEST_HAPPINESS_BONUS else 0
      val baseS = outcome.updated
      val s = if (matchedReq) {
        baseS.copy(
          coins = (baseS.coins + reqBonusCoins).coerceAtMost(1_000_000),
          happiness = (baseS.happiness + reqBonusHappy).coerceAtMost(100),
        )
      } else {
        baseS
      }
      val finalOutcome = outcome.copy(updated = s)
      localCache.saveUnconsumedDecay(slotId, s)
      localCache.markBakedOffsetMatchesCurrentTimeOffset()
      val docRef = db.collection("users").document(uid).collection("pet").document(slotId)
      fireUpdate(
        docRef = docRef,
        fields = mapOf(
          "stage" to s.stage.name,
          "xp" to s.xp.toLong(),
          "coins" to s.coins.toLong(),
          "hunger" to s.hunger.toLong(),
          "hygiene" to s.hygiene.toLong(),
          "energy" to s.energy.toLong(),
          "happiness" to s.happiness.toLong(),
          "health" to s.health.toLong(),
          "education" to s.education.toLong(),
          "music" to s.music.toLong(),
          "sleeping" to s.sleeping,
          "poopPresent" to s.poopPresent,
          "poopCount" to s.poopCount.toLong(),
          "poopCreatedAtMillis" to s.poopCreatedAtMillis,
          "lastPoopAtMillis" to s.lastPoopAtMillis,
          "lowHungerSinceMillis" to s.lowHungerSinceMillis,
          "sick" to s.sick,
          "sickDosesRemaining" to s.sickDosesRemaining.toLong(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        path = path,
      )
      if (matchedReq) {
        consumeActiveRequestIfMatched(slotId, virtualNow)
        appendLogFireAndForget(
          userId = uid,
          actionType = "PET_REQUEST",
          title = "Granted ${s.name}'s request (+${reqBonusCoins}c)",
          coinsDelta = reqBonusCoins,
          xpDelta = 0,
        )
      }
      if (action == PetCareAction.CLEAN || finalOutcome.evolvedTo != null) {
        val today = localTodayEpochDay(virtualNow)
        val economy = readEconomyBestEffort(uid)
        val nextGoals = if (action == PetCareAction.CLEAN) {
          GoalsEngine.recordEvent(economy.goals, today, GoalMetric.CLEAN_COUNT)
        } else {
          economy.goals
        }
        val nextAlbum = finalOutcome.evolvedTo?.let {
          AlbumEngine.recordStage(economy.album, PetSpecies.fromNameOrDefault(currentPet.species), it)
        } ?: economy.album
        saveEconomy(uid, economy.copy(goals = nextGoals, album = nextAlbum))
      }

      appendLogFireAndForget(
        userId = uid,
        actionType = action.wireName,
        title = finalOutcome.logTitle.take(80),
        coinsDelta = finalOutcome.coinsGained,
        xpDelta = 0,
      )
      if (finalOutcome.evolvedTo != null) {
        appendLogFireAndForget(
          userId = uid,
          actionType = "EVOLVE",
          title = "${s.name} evolved to ${finalOutcome.evolvedTo!!.displayName}!",
          coinsDelta = 0,
          xpDelta = 0,
        )
      }
      if (slotId == PET_DOC_ID) syncSurfaces(s)
      Result.success(
        CareResultWithBonus(
          outcome = finalOutcome,
          requestBonusCoins = reqBonusCoins,
          requestBonusLabel = if (matchedReq) "Request fulfilled! +${reqBonusCoins}c" else null,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  override suspend fun feedPet(
    userId: String,
    currentPet: PetProfile,
    food: FoodItem,
    activeRequest: PetRequest?,
  ): Result<CareResultWithBonus> {
    val slotId = slotDocId(currentPet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      if (currentPet.coins < food.priceCoins) {
        val diff = food.priceCoins - currentPet.coins
        return Result.failure(
          IllegalStateException("Need $diff more coin${if (diff == 1L) "" else "s"} for ${food.name}! Try the free option.")
        )
      }
      val virtualNow = localCache.currentVirtualTimeMillis()
      val bakedOffset = localCache.readBakedOffsetMillis()
      val lastActiveAt = localCache.readLastActiveAtMillis()
      val outcome = StatDecayEngine.applyFoodItem(
        snapshot = toLiveSnapshot(currentPet, bakedOffset),
        food = food,
        nowMillis = virtualNow,
        lastActiveAtMillis = lastActiveAt,
      )
      val matchedReq = PetRequestEngine.matchesFood(activeRequest, food, virtualNow)
      val reqBonusCoins = if (matchedReq) EconomyConfig.REQUEST_REWARD_COINS else 0
      val reqBonusHappy = if (matchedReq) EconomyConfig.REQUEST_HAPPINESS_BONUS else 0
      val baseS = outcome.updated
      val s = if (matchedReq) {
        baseS.copy(
          coins = (baseS.coins + reqBonusCoins).coerceAtMost(1_000_000),
          happiness = (baseS.happiness + reqBonusHappy).coerceAtMost(100),
        )
      } else {
        baseS
      }
      val finalOutcome = outcome.copy(updated = s)
      localCache.saveUnconsumedDecay(slotId, s)
      localCache.markBakedOffsetMatchesCurrentTimeOffset()
      val docRef = db.collection("users").document(uid).collection("pet").document(slotId)
      fireUpdate(
        docRef = docRef,
        fields = mapOf(
          "stage" to s.stage.name,
          "xp" to s.xp.toLong(),
          "coins" to s.coins.toLong(),
          "hunger" to s.hunger.toLong(),
          "hygiene" to s.hygiene.toLong(),
          "energy" to s.energy.toLong(),
          "happiness" to s.happiness.toLong(),
          "health" to s.health.toLong(),
          "sleeping" to s.sleeping,
          "poopPresent" to s.poopPresent,
          "poopCount" to s.poopCount.toLong(),
          "poopCreatedAtMillis" to s.poopCreatedAtMillis,
          "lastPoopAtMillis" to s.lastPoopAtMillis,
          "lowHungerSinceMillis" to s.lowHungerSinceMillis,
          "sick" to s.sick,
          "sickDosesRemaining" to s.sickDosesRemaining.toLong(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        path = path,
      )
      if (matchedReq) {
        consumeActiveRequestIfMatched(slotId, virtualNow)
        appendLogFireAndForget(
          userId = uid,
          actionType = "PET_REQUEST",
          title = "Fed ${s.name}'s craving for ${food.name} (+${reqBonusCoins}c)",
          coinsDelta = reqBonusCoins,
          xpDelta = 0,
        )
      }
      val today = localTodayEpochDay(virtualNow)
      val economy = readEconomyBestEffort(uid)
      val nextGoals = GoalsEngine.recordEvent(economy.goals, today, GoalMetric.FEED_COUNT)
      val nextAlbum = finalOutcome.evolvedTo?.let {
        AlbumEngine.recordStage(economy.album, PetSpecies.fromNameOrDefault(currentPet.species), it)
      } ?: economy.album
      saveEconomy(uid, economy.copy(goals = nextGoals, album = nextAlbum))

      appendLogFireAndForget(
        userId = uid,
        actionType = PetCareAction.FEED.wireName,
        title = finalOutcome.logTitle.take(80),
        coinsDelta = finalOutcome.coinsGained,
        xpDelta = 0,
      )
      if (finalOutcome.evolvedTo != null) {
        appendLogFireAndForget(
          userId = uid,
          actionType = "EVOLVE",
          title = "${s.name} evolved to ${finalOutcome.evolvedTo!!.displayName}!",
          coinsDelta = 0,
          xpDelta = 0,
        )
      }
      if (slotId == PET_DOC_ID) syncSurfaces(s)
      Result.success(
        CareResultWithBonus(
          outcome = finalOutcome,
          requestBonusCoins = reqBonusCoins,
          requestBonusLabel = if (matchedReq) "Craving satisfied! +${reqBonusCoins}c" else null,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  override suspend fun recordMiniGameReward(
    userId: String,
    currentPet: PetProfile,
    gameName: String,
    coinsEarned: Int,
    engine: MiniGameEngine,
    score: Int,
    doubledWithAd: Boolean,
    activeRequest: PetRequest?,
  ): Result<MiniGameRewardOutcome> {
    val slotId = slotDocId(currentPet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      val nowMillis = localCache.currentVirtualTimeMillis()
      val today = localTodayEpochDay(nowMillis)
      val bakedOffset = localCache.readBakedOffsetMillis()
      val lastActiveAt = localCache.readLastActiveAtMillis()
      val timestamps = localCache.readMiniGamePlayTimestamps(slotId)
      val quotaBefore = MiniGameQuota.status(timestamps, nowMillis)
      val paidAllowed = !quotaBefore.isOnCooldown
      val baseCoins = if (paidAllowed) coinsEarned.coerceIn(0, 500) else 0
      val economy = readEconomyBestEffort(uid)
      val adQuotaNext = if (doubledWithAd && baseCoins > 0) {
        AdClaimQuotaEngine.recordClaim(economy.adClaimsToday, economy.adClaimEpochDay, today)
      } else {
        null
      }
      val didDouble = adQuotaNext != null
      val safeCoins = if (didDouble) (baseCoins * EconomyConfig.MINIGAME_AD_COIN_MULTIPLIER).coerceAtMost(1000) else baseCoins
      if (paidAllowed) {
        localCache.recordMiniGamePlay(slotId, nowMillis)
      }
      val quotaAfter = if (paidAllowed) {
        MiniGameQuota.status(timestamps + nowMillis, nowMillis)
      } else {
        quotaBefore
      }

      val snap = StatDecayEngine.applyElapsedDecay(
        snapshot = toLiveSnapshot(currentPet, bakedOffset),
        nowMillis = nowMillis,
        lastActiveAtMillis = lastActiveAt,
      )
      val matchedReq = PetRequestEngine.matchesMiniGameFinish(activeRequest, nowMillis)
      val reqBonusCoins = if (matchedReq) EconomyConfig.REQUEST_REWARD_COINS else 0
      val reqBonusHappy = if (matchedReq) EconomyConfig.REQUEST_HAPPINESS_BONUS else 0
      val newCoins = (snap.coins + safeCoins + reqBonusCoins).coerceAtMost(1_000_000)
      val newHappiness = (snap.happiness + 16 + reqBonusHappy).coerceAtMost(100)
      val nextStage = EvolutionStage.stageForAge(snap.ageDays(nowMillis), snap.stage)
      val evolvedTo = if (nextStage != snap.stage) nextStage else null

      localCache.saveUnconsumedDecay(slotId, snap)
      localCache.markBakedOffsetMatchesCurrentTimeOffset()
      val docRef = db.collection("users").document(uid).collection("pet").document(slotId)
      fireUpdate(
        docRef = docRef,
        fields = mapOf(
          "stage" to nextStage.name,
          "coins" to newCoins.toLong(),
          "happiness" to newHappiness.toLong(),
          "sleeping" to false,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        path = path,
      )
      if (matchedReq) {
        consumeActiveRequestIfMatched(slotId, nowMillis)
        appendLogFireAndForget(
          userId = uid,
          actionType = "PET_REQUEST",
          title = "Played for ${snap.name}'s request (+${reqBonusCoins}c)",
          coinsDelta = reqBonusCoins,
          xpDelta = 0,
        )
      }
      var nextGoals = GoalsEngine.recordEvent(economy.goals, today, GoalMetric.MINIGAME_FINISH_COUNT)
      if (score > 0) {
        nextGoals = GoalsEngine.recordEvent(
          current = nextGoals,
          todayEpochDay = today,
          metric = GoalMetric.MINIGAME_ENGINE_SCORE,
          amount = score,
          engineName = engine.name,
          isHighScore = true,
        )
      }
      val nextAlbum = evolvedTo?.let {
        AlbumEngine.recordStage(economy.album, PetSpecies.fromNameOrDefault(currentPet.species), it)
      } ?: economy.album
      saveEconomy(
        uid,
        economy.copy(
          adClaimsToday = adQuotaNext?.claimsUsedToday ?: economy.adClaimsToday,
          adClaimEpochDay = adQuotaNext?.epochDay ?: economy.adClaimEpochDay,
          goals = nextGoals,
          album = nextAlbum,
        ),
      )

      appendLogFireAndForget(
        userId = uid,
        actionType = "MINI_GAME",
        title = "Played $gameName with ${snap.name}${if (didDouble) " (2x Ad)" else ""}".take(80),
        coinsDelta = safeCoins,
        xpDelta = 0,
      )
      if (evolvedTo != null) {
        appendLogFireAndForget(
          userId = uid,
          actionType = "EVOLVE",
          title = "${snap.name} evolved to ${evolvedTo.displayName}!",
          coinsDelta = 0,
          xpDelta = 0,
        )
      }
      if (slotId == PET_DOC_ID) {
        syncSurfaces(
          snap.copy(
            stage = nextStage,
            coins = newCoins,
            happiness = newHappiness,
            sleeping = false,
          )
        )
      }
      Result.success(
        MiniGameRewardOutcome(
          evolvedTo = evolvedTo,
          coinsAwarded = safeCoins,
          remainingPaidPlays = quotaAfter.remainingPaidPlays,
          cooldownMillis = quotaAfter.cooldownMillis,
          adDoubled = didDouble,
          requestBonusCoins = reqBonusCoins,
          requestBonusLabel = if (matchedReq) "Play request! +${reqBonusCoins}c" else null,
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  override suspend fun claimDailyCheckIn(
    userId: String,
    currentPet: PetProfile,
  ): Result<DailyCheckInReward?> {
    val slotId = slotDocId(currentPet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      val virtualNow = localCache.currentVirtualTimeMillis()
      val tzOffset = TimeZone.getDefault().getOffset(virtualNow).toLong()
      val todayEpochDay = DailyCheckInEngine.localEpochDay(virtualNow, tzOffset)
      val reward = DailyCheckInEngine.evaluate(
        currentStreak = currentPet.checkInStreak.toInt(),
        lastCheckInEpochDay = currentPet.lastCheckInEpochDay.toInt(),
        todayEpochDay = todayEpochDay,
      ) ?: return Result.success(null)

      val newCoins = (currentPet.coins + reward.coinsAwarded).coerceAtMost(1_000_000L)
      val docRef = db.collection("users").document(uid).collection("pet").document(slotId)
      fireUpdate(
        docRef = docRef,
        fields = mapOf(
          "coins" to newCoins,
          "checkInStreak" to reward.newStreak.toLong(),
          "lastCheckInEpochDay" to reward.epochDay.toLong(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        path = path,
      )
      appendLogFireAndForget(
        userId = uid,
        actionType = "CHECK_IN",
        title = "Day ${reward.dayInCycle}/7 check-in (+${reward.coinsAwarded} Coins)",
        coinsDelta = reward.coinsAwarded,
        xpDelta = 0,
      )
      if (slotId == PET_DOC_ID) {
        syncSurfaces(
          currentPet.toSnapshot().copy(
            coins = newCoins.toInt(),
            checkInStreak = reward.newStreak,
            lastCheckInEpochDay = reward.epochDay,
          )
        )
      }
      Result.success(reward)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  override suspend fun grantRewardedAdBonus(
    userId: String,
    currentPet: PetProfile,
  ): Result<AdClaimQuotaStatus> {
    val slotId = slotDocId(currentPet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      val virtualNow = localCache.currentVirtualTimeMillis()
      val today = localTodayEpochDay(virtualNow)
      val economy = readEconomyBestEffort(uid)
      val nextQuota = AdClaimQuotaEngine.recordClaim(
        claimsUsed = economy.adClaimsToday,
        storedEpochDay = economy.adClaimEpochDay,
        todayEpochDay = today,
      ) ?: return Result.failure(
        IllegalStateException("Daily ad reward limit reached (${EconomyConfig.AD_COIN_DAILY_LIMIT}/${EconomyConfig.AD_COIN_DAILY_LIMIT}). Come back tomorrow!")
      )

      val bakedOffset = localCache.readBakedOffsetMillis()
      val lastActiveAt = localCache.readLastActiveAtMillis()
      val snap = StatDecayEngine.applyElapsedDecay(
        snapshot = toLiveSnapshot(currentPet, bakedOffset),
        nowMillis = virtualNow,
        lastActiveAtMillis = lastActiveAt,
      )
      val newCoins = (snap.coins + EconomyConfig.SHOP_AD_COINS_REWARD).coerceAtMost(1_000_000)
      val newHunger = (snap.hunger + EconomyConfig.SHOP_AD_HUNGER_BONUS).coerceAtMost(100)
      val newHappiness = (snap.happiness + EconomyConfig.SHOP_AD_HAPPINESS_BONUS).coerceAtMost(100)

      localCache.saveUnconsumedDecay(slotId, snap)
      localCache.markBakedOffsetMatchesCurrentTimeOffset()
      saveEconomy(
        uid,
        economy.copy(
          adClaimsToday = nextQuota.claimsUsedToday,
          adClaimEpochDay = nextQuota.epochDay,
        ),
      )
      fireUpdate(
        docRef = db.collection("users").document(uid).collection("pet").document(slotId),
        fields = mapOf(
          "coins" to newCoins.toLong(),
          "hunger" to newHunger.toLong(),
          "happiness" to newHappiness.toLong(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        path = path,
      )

      appendLogFireAndForget(
        userId = uid,
        actionType = "REWARD_AD",
        title = "Sponsor Treat Box (+${EconomyConfig.SHOP_AD_COINS_REWARD} Coins)",
        coinsDelta = EconomyConfig.SHOP_AD_COINS_REWARD,
        xpDelta = 0,
      )
      if (slotId == PET_DOC_ID) {
        syncSurfaces(snap.copy(coins = newCoins, hunger = newHunger, happiness = newHappiness))
      }
      Result.success(nextQuota)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  override suspend fun claimGoal(
    userId: String,
    currentPet: PetProfile,
    goalId: String,
  ): Result<GoalItem> {
    val slotId = slotDocId(currentPet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      val virtualNow = localCache.currentVirtualTimeMillis()
      val today = localTodayEpochDay(virtualNow)
      val economy = readEconomyBestEffort(uid)
      val (nextGoals, claimed) = GoalsEngine.claimGoal(economy.goals, today, goalId)
      if (claimed == null) {
        return Result.failure(IllegalStateException("Goal is not ready to claim yet."))
      }
      val newCoins = (currentPet.coins + claimed.rewardCoins).coerceAtMost(1_000_000L)
      saveEconomy(uid, economy.copy(goals = nextGoals))
      fireUpdate(
        docRef = db.collection("users").document(uid).collection("pet").document(slotId),
        fields = mapOf(
          "coins" to newCoins,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        path = path,
      )
      appendLogFireAndForget(
        userId = uid,
        actionType = "GOAL_CLAIM",
        title = "Claimed goal: ${claimed.title}".take(80),
        coinsDelta = claimed.rewardCoins,
        xpDelta = 0,
      )
      if (slotId == PET_DOC_ID) {
        syncSurfaces(currentPet.toSnapshot().copy(coins = newCoins.toInt()))
      }
      Result.success(claimed)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  override suspend fun retirePetToAlbum(
    userId: String,
    pet: PetProfile,
    allPets: List<PetProfile>,
    keepAccessory: Boolean,
  ): Result<String> {
    val slotId = slotDocId(pet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      require(pet.stage == EvolutionStage.ADULT.name) {
        "Only Adult pets can retire to the Album."
      }
      val virtualNow = localCache.currentVirtualTimeMillis()
      val economy = readEconomyBestEffort(uid)
      val sp = PetSpecies.fromNameOrDefault(pet.species)
      val pal = com.aistudio.pocketpal.shared.SpeciesPalette.fromNameOrDefault(pet.speciesPalette)
      val nextAlbum = AlbumEngine.retireAdultPet(
        state = economy.album,
        name = pet.name,
        species = sp,
        palette = pal,
        equippedAccessoryId = pet.equippedAccessoryId,
        keepAccessory = keepAccessory,
        nowMillis = virtualNow,
      )
      val remaining = allPets.filter { slotDocId(it.docId) != slotId }
      val nextPendingBonus = if (remaining.isEmpty()) {
        economy.pendingBonusCoins + EconomyConfig.RETIRE_BONUS_COINS
      } else {
        economy.pendingBonusCoins
      }
      saveEconomy(uid, economy.copy(album = nextAlbum, pendingBonusCoins = nextPendingBonus))
      withTimeout(AWAIT_TIMEOUT_MILLIS) {
        db.collection("users").document(uid).collection("pet").document(slotId).delete().await()
      }
      remaining.firstOrNull()?.let { recipient ->
        val recSlot = slotDocId(recipient.docId)
        val recCoins = (recipient.coins + EconomyConfig.RETIRE_BONUS_COINS).coerceAtMost(1_000_000L)
        fireUpdate(
          docRef = db.collection("users").document(uid).collection("pet").document(recSlot),
          fields = mapOf(
            "coins" to recCoins,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
          path = "users/$uid/pet/$recSlot",
        )
      }
      localCache.setEggStartMillis(slotId, 0L)
      localCache.clearUnconsumedDecay(slotId)
      localCache.clearPetRequestSlot(slotId)
      appendLogFireAndForget(
        userId = uid,
        actionType = "RETIRE",
        title = "Retired ${pet.name} (${sp.displayName}) to Album (+${EconomyConfig.RETIRE_BONUS_COINS}c)",
        coinsDelta = EconomyConfig.RETIRE_BONUS_COINS,
        xpDelta = 0,
      )
      val keptNote = if (keepAccessory && pet.equippedAccessoryId.isNotBlank()) " Accessory saved!" else ""
      val bonusNote = if (remaining.isEmpty()) {
        "+${EconomyConfig.RETIRE_BONUS_COINS}c saved for your next egg."
      } else {
        "+${EconomyConfig.RETIRE_BONUS_COINS}c sent to ${remaining.first().name}."
      }
      Result.success("${pet.name} retired to the Album! $bonusNote$keptNote")
    } catch (e: TimeoutCancellationException) {
      Result.failure(IllegalStateException("Connection timed out while retiring pet. Please try again."))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  override suspend fun hireSitter(
    userId: String,
    currentPet: PetProfile,
    method: SitterHireMethod,
  ): Result<CareActionOutcome> {
    val slotId = slotDocId(currentPet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      val virtualNow = localCache.currentVirtualTimeMillis()
      val bakedOffset = localCache.readBakedOffsetMillis()
      val lastActiveAt = localCache.readLastActiveAtMillis()
      val tzOffset = TimeZone.getDefault().getOffset(virtualNow).toLong()
      val todayEpochDay = DailyCheckInEngine.localEpochDay(virtualNow, tzOffset)
      val outcome = PetSitterEngine.hireSitter(
        snapshot = toLiveSnapshot(currentPet, bakedOffset),
        method = method,
        nowMillis = virtualNow,
        todayEpochDay = todayEpochDay,
        lastActiveAtMillis = lastActiveAt,
      ).getOrElse { err ->
        return Result.failure(err)
      }
      val s = outcome.updated
      localCache.saveUnconsumedDecay(slotId, s)
      localCache.markBakedOffsetMatchesCurrentTimeOffset()
      fireUpdate(
        docRef = db.collection("users").document(uid).collection("pet").document(slotId),
        fields = mapOf(
          "stage" to s.stage.name,
          "coins" to s.coins.toLong(),
          "hunger" to s.hunger.toLong(),
          "hygiene" to s.hygiene.toLong(),
          "energy" to s.energy.toLong(),
          "happiness" to s.happiness.toLong(),
          "health" to s.health.toLong(),
          "poopPresent" to s.poopPresent,
          "poopCount" to s.poopCount.toLong(),
          "poopCreatedAtMillis" to s.poopCreatedAtMillis,
          "lastPoopAtMillis" to s.lastPoopAtMillis,
          "lowHungerSinceMillis" to s.lowHungerSinceMillis,
          "sick" to s.sick,
          "sickDosesRemaining" to s.sickDosesRemaining.toLong(),
          "sitterUntilMillis" to s.sitterUntilMillis,
          "sitterHiresToday" to s.sitterHiresToday.toLong(),
          "sitterHireEpochDay" to s.sitterHireEpochDay.toLong(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        path = path,
      )
      appendLogFireAndForget(
        userId = uid,
        actionType = "SITTER",
        title = outcome.logTitle.take(80),
        coinsDelta = outcome.coinsGained,
        xpDelta = 0,
      )
      if (slotId == PET_DOC_ID) {
        syncSurfaces(s)
      }
      Result.success(outcome)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  override suspend fun buyOrEquipAccessory(
    userId: String,
    currentPet: PetProfile,
    item: AccessoryItem,
  ): Result<String> {
    val slotId = slotDocId(currentPet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      val docRef = db.collection("users").document(uid).collection("pet").document(slotId)
      val economy = readEconomyBestEffort(uid)
      val unlocked = currentPet.unlockedAccessories.toMutableList()
      val isOwned = unlocked.contains(item.id) || economy.album.unlockedAccessories.contains(item.id)
      val isEquipped = currentPet.equippedAccessoryId == item.id

      if (isEquipped) {
        fireUpdate(
          docRef = docRef,
          fields = mapOf(
            "equippedAccessoryId" to "",
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
          path = path,
        )
        if (slotId == PET_DOC_ID) syncSurfaces(currentPet.toSnapshot().copy(equippedAccessoryId = ""))
        return Result.success("Removed ${item.name}")
      }

      if (!isOwned) {
        if (currentPet.coins < item.priceCoins) {
          return Result.failure(IllegalStateException("Need ${item.priceCoins - currentPet.coins} more coins!"))
        }
        if (unlocked.size >= EconomyConfig.MAX_UNLOCKED_ACCESSORIES) {
          return Result.failure(IllegalStateException("Wardrobe limit reached."))
        }
        unlocked.add(item.id)
        val newCoins = currentPet.coins - item.priceCoins
        saveEconomy(uid, economy.copy(album = AlbumEngine.recordAccessory(economy.album, item.id)))
        fireUpdate(
          docRef = docRef,
          fields = mapOf(
            "coins" to newCoins,
            "unlockedAccessories" to unlocked,
            "equippedAccessoryId" to item.id,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
          path = path,
        )
        appendLogFireAndForget(
          userId = uid,
          actionType = "SHOP_BUY",
          title = "Unlocked & equipped ${item.name}",
          coinsDelta = -item.priceCoins,
          xpDelta = 0,
        )
        if (slotId == PET_DOC_ID) {
          syncSurfaces(
            currentPet.toSnapshot().copy(coins = newCoins.toInt(), equippedAccessoryId = item.id)
          )
        }
        return Result.success("Unlocked & equipped ${item.name}!")
      } else {
        if (!unlocked.contains(item.id)) unlocked.add(item.id)
        fireUpdate(
          docRef = docRef,
          fields = mapOf(
            "unlockedAccessories" to unlocked.take(EconomyConfig.MAX_UNLOCKED_ACCESSORIES),
            "equippedAccessoryId" to item.id,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
          path = path,
        )
        if (slotId == PET_DOC_ID) syncSurfaces(currentPet.toSnapshot().copy(equippedAccessoryId = item.id))
        return Result.success("Equipped ${item.name}!")
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  override suspend fun buyOrEquipTheme(
    userId: String,
    currentPet: PetProfile,
    theme: RoomTheme,
  ): Result<String> {
    val slotId = slotDocId(currentPet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      val docRef = db.collection("users").document(uid).collection("pet").document(slotId)
      val economy = readEconomyBestEffort(uid)
      val unlocked = currentPet.unlockedThemes.toMutableList()
      val isOwned = unlocked.contains(theme.id) ||
        economy.album.unlockedThemes.contains(theme.id) ||
        theme.priceCoins == 0

      if (!isOwned) {
        if (currentPet.coins < theme.priceCoins) {
          return Result.failure(IllegalStateException("Need ${theme.priceCoins - currentPet.coins} more coins!"))
        }
        unlocked.add(theme.id)
        val newCoins = currentPet.coins - theme.priceCoins
        saveEconomy(uid, economy.copy(album = AlbumEngine.recordTheme(economy.album, theme.id)))
        fireUpdate(
          docRef = docRef,
          fields = mapOf(
            "coins" to newCoins,
            "unlockedThemes" to unlocked.take(EconomyConfig.MAX_UNLOCKED_THEMES),
            "equippedThemeId" to theme.id,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
          path = path,
        )
        appendLogFireAndForget(
          userId = uid,
          actionType = "SHOP_BUY",
          title = "Decorated habitat with ${theme.name}",
          coinsDelta = -theme.priceCoins,
          xpDelta = 0,
        )
        if (slotId == PET_DOC_ID) {
          syncSurfaces(
            currentPet.toSnapshot().copy(coins = newCoins.toInt(), equippedThemeId = theme.id)
          )
        }
        return Result.success("Applied ${theme.name}!")
      } else {
        if (!unlocked.contains(theme.id)) unlocked.add(theme.id)
        fireUpdate(
          docRef = docRef,
          fields = mapOf(
            "unlockedThemes" to unlocked.take(EconomyConfig.MAX_UNLOCKED_THEMES),
            "equippedThemeId" to theme.id,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
          path = path,
        )
        if (slotId == PET_DOC_ID) syncSurfaces(currentPet.toSnapshot().copy(equippedThemeId = theme.id))
        return Result.success("Switched to ${theme.name}!")
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  override suspend fun renamePet(
    userId: String,
    slotId: String,
    newName: String,
  ): Result<Unit> {
    val cleanSlot = slotDocId(slotId)
    val path = "users/$userId/pet/$cleanSlot"
    return try {
      val uid = requireUserId(userId)
      val clean = newName.trim().take(20)
      require(clean.isNotEmpty()) { "Name cannot be empty." }
      fireUpdate(
        docRef = db.collection("users").document(uid).collection("pet").document(cleanSlot),
        fields = mapOf(
          "name" to clean,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        path = path,
      )
      if (cleanSlot == PET_DOC_ID) {
        localCache.readSnapshotOrNull()?.let { snap ->
          syncSurfaces(snap.copy(name = clean))
        }
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  override suspend fun setPetSickForTesting(
    userId: String,
    currentPet: PetProfile,
    sick: Boolean,
  ): Result<Unit> {
    val slotId = slotDocId(currentPet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      val nextHealth = if (sick) minOf(currentPet.health, 45L).coerceAtLeast(0L) else 100L
      val nextDoses = if (sick) 1L else 0L
      fireUpdate(
        docRef = db.collection("users").document(uid).collection("pet").document(slotId),
        fields = mapOf(
          "sick" to sick,
          "sickDosesRemaining" to nextDoses,
          "health" to nextHealth,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
        path = path,
      )
      if (slotId == PET_DOC_ID) {
        val bakedOffset = localCache.readBakedOffsetMillis()
        syncSurfaces(
          currentPet.toSnapshot(bakedOffset).copy(
            sick = sick,
            sickDosesRemaining = nextDoses.toInt(),
            health = nextHealth.toInt(),
          )
        )
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  override fun observeHasResetPin(userId: String): Flow<Boolean> = flow {
    requireUserId(userId)
    val docRef = db.collection("users").document(userId).collection("settings").document(SECURITY_DOC_ID)
    emitAll(
      docRef.snapshots()
        .map { snapshot ->
          val salt = snapshot.getString("saltHex").orEmpty()
          val hash = snapshot.getString("hashHex").orEmpty()
          salt.isNotBlank() && hash.isNotBlank()
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
          }
          emit(false)
        }
    )
  }

  override suspend fun saveResetPin(
    userId: String,
    pin: String,
  ): Result<Unit> {
    val path = "users/$userId/settings/$SECURITY_DOC_ID"
    return try {
      val uid = requireUserId(userId)
      val err = ResetPinCrypto.validateNewPin(pin, pin)
      require(err == null) { err ?: "Invalid PIN." }
      val salted = ResetPinCrypto.hashNewPin(pin)
      withTimeout(AWAIT_TIMEOUT_MILLIS) {
        db.collection("users").document(uid).collection("settings").document(SECURITY_DOC_ID)
          .set(
            mapOf(
              "userId" to uid,
              "saltHex" to salted.saltHex,
              "hashHex" to salted.hashHex,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }
      Result.success(Unit)
    } catch (e: TimeoutCancellationException) {
      Result.failure(IllegalStateException("Connection timed out while saving PIN. Please try again."))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  override suspend fun resetPetWithPin(
    userId: String,
    slotId: String,
    pin: String,
  ): Result<Unit> {
    val cleanSlot = slotDocId(slotId)
    val securityPath = "users/$userId/settings/$SECURITY_DOC_ID"
    val petPath = "users/$userId/pet/$cleanSlot"
    return try {
      val uid = requireUserId(userId)
      val securityDocRef = db.collection("users").document(uid)
        .collection("settings").document(SECURITY_DOC_ID)
      val securityDoc = try {
        withTimeout(AWAIT_TIMEOUT_MILLIS) { securityDocRef.get().await() }
      } catch (_: Exception) {
        withTimeout(AWAIT_TIMEOUT_MILLIS) { securityDocRef.get(Source.CACHE).await() }
      }
      val salt = securityDoc.getString("saltHex").orEmpty()
      val hash = securityDoc.getString("hashHex").orEmpty()
      if (salt.isBlank() || hash.isBlank()) {
        return Result.failure(IllegalStateException("Set your secret PIN first before resetting."))
      }
      if (!ResetPinCrypto.verifyPin(pin, salt, hash)) {
        return Result.failure(IllegalArgumentException("Incorrect PIN. Your pet was not reset."))
      }
      withTimeout(AWAIT_TIMEOUT_MILLIS) {
        db.collection("users").document(uid).collection("pet").document(cleanSlot)
          .delete()
          .await()
      }
      localCache.setEggStartMillis(cleanSlot, 0L)
      localCache.setBirthOffsetMillis(cleanSlot, 0L)
      localCache.clearUnconsumedDecay(cleanSlot)
      Result.success(Unit)
    } catch (e: TimeoutCancellationException) {
      Result.failure(IllegalStateException("Connection timed out while resetting pet. Please try again."))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, "$securityPath / $petPath")
      Result.failure(e)
    }
  }

  private fun appendLogFireAndForget(
    userId: String,
    actionType: String,
    title: String,
    coinsDelta: Int,
    xpDelta: Int,
  ) {
    logScope.launch {
      val logRef = db.collection("users").document(userId).collection("activity_logs").document()
      try {
        logRef.set(
          mapOf(
            "userId" to userId,
            "actionType" to actionType,
            "title" to title.take(80).ifBlank { "Pet activity" },
            "coinsDelta" to coinsDelta.coerceIn(-10000, 10000),
            "xpDelta" to xpDelta.coerceIn(0, 10000),
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, logRef.path)
      }
    }
  }

  private suspend fun syncSurfaces(snapshot: PetSnapshot) {
    localCache.saveSnapshot(snapshot)
    com.example.widget.PocketPalWidgetUpdater.refreshAllAsync(appContext)
  }

  companion object {
    const val PET_DOC_ID = "primary"
    const val SECURITY_DOC_ID = "security"
    const val ECONOMY_DOC_ID = "economy"
    const val AWAIT_TIMEOUT_MILLIS = 5_000L
  }
}
