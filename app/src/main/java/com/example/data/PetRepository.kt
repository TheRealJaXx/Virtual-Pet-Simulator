package com.example.data

import android.content.Context
import com.aistudio.pocketpal.shared.AccessoryItem
import com.aistudio.pocketpal.shared.CareActionOutcome
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.FoodItem
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PetSpecies
import com.aistudio.pocketpal.shared.ResetPinCrypto
import com.aistudio.pocketpal.shared.RoomTheme
import com.aistudio.pocketpal.shared.StatDecayEngine
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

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
          for (profile in sorted) {
            val slot = slotDocId(profile.docId)
            val decayed = StatDecayEngine.applyElapsedDecay(
              profile.toSnapshot(bakedOffset),
              virtualNow,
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

      val existingDocs = db.collection("users").document(uid).collection("pet").get().await()
      val existingSpeciesBySlot = existingDocs.documents.associate { doc ->
        doc.id to doc.getString("species")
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
      val virtualNow = localCache.currentVirtualTimeMillis()
      val nowMillis = System.currentTimeMillis()
      val profile = PetProfile(
        docId = targetSlot,
        userId = uid,
        name = cleanName,
        species = species.name,
        speciesPalette = species.defaultPalette.name,
        stage = EvolutionStage.EGG.name,
        xp = 0L,
        coins = 60L,
        hunger = 0L,
        hygiene = 0L,
        energy = 100L,
        happiness = 0L,
        health = 100L,
        education = 0L,
        music = 0L,
        sleeping = false,
        poopPresent = false,
        poopCreatedAtMillis = 0L,
        lastPoopAtMillis = nowMillis,
        lowHungerSinceMillis = 0L,
        sick = false,
        equippedAccessoryId = "",
        unlockedAccessories = emptyList(),
        equippedThemeId = "COTTAGE_DAY",
        unlockedThemes = listOf("COTTAGE_DAY"),
        checkInStreak = 0L,
        lastCheckInEpochDay = 0L,
      )

      localCache.setEggStartMillis(targetSlot, virtualNow)
      db.collection("users").document(uid).collection("pet").document(targetSlot)
        .set(profile.toCreateMap())
        .await()
      localCache.setActiveSlotId(targetSlot)

      appendLog(
        userId = uid,
        actionType = "HATCH",
        title = "Adopted a ${species.displayName} egg named $cleanName!",
        coinsDelta = 60,
        xpDelta = 0,
      )
      if (targetSlot == PET_DOC_ID) {
        syncSurfaces(profile.toSnapshot())
      }
      Result.success(targetSlot)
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
      val outcome = StatDecayEngine.completeEggHatch(
        snapshot = currentPet.toSnapshot(bakedOffset),
        nowMillis = virtualNow,
      )
      val s = outcome.updated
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
            "poopCreatedAtMillis" to 0L,
            "lastPoopAtMillis" to s.lastPoopAtMillis,
            "lowHungerSinceMillis" to s.lowHungerSinceMillis,
            "sick" to false,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()

      localCache.markBakedOffsetMatchesCurrentTimeOffset()
      localCache.setEggStartMillis(slotId, 0L)
      appendLog(
        userId = uid,
        actionType = "HATCH",
        title = outcome.logTitle.take(80),
        coinsDelta = 0,
        xpDelta = 0,
      )
      if (slotId == PET_DOC_ID) syncSurfaces(s)
      Result.success(Unit)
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
  ): Result<CareActionOutcome> {
    val slotId = slotDocId(currentPet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      val virtualNow = localCache.currentVirtualTimeMillis()
      val bakedOffset = localCache.readBakedOffsetMillis()
      val outcome = StatDecayEngine.applyCareAction(
        snapshot = currentPet.toSnapshot(bakedOffset),
        action = action,
        nowMillis = virtualNow,
      )
      val s = outcome.updated
      db.collection("users").document(uid).collection("pet").document(slotId)
        .update(
          mapOf(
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
            "poopCreatedAtMillis" to s.poopCreatedAtMillis,
            "lastPoopAtMillis" to s.lastPoopAtMillis,
            "lowHungerSinceMillis" to s.lowHungerSinceMillis,
            "sick" to s.sick,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      localCache.markBakedOffsetMatchesCurrentTimeOffset()

      appendLog(
        userId = uid,
        actionType = action.wireName,
        title = outcome.logTitle.take(80),
        coinsDelta = outcome.coinsGained,
        xpDelta = 0,
      )
      if (outcome.evolvedTo != null) {
        appendLog(
          userId = uid,
          actionType = "EVOLVE",
          title = "${s.name} evolved to ${outcome.evolvedTo!!.displayName}!",
          coinsDelta = 0,
          xpDelta = 0,
        )
      }
      if (slotId == PET_DOC_ID) syncSurfaces(s)
      Result.success(outcome)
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
  ): Result<CareActionOutcome> {
    val slotId = slotDocId(currentPet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      val virtualNow = localCache.currentVirtualTimeMillis()
      val bakedOffset = localCache.readBakedOffsetMillis()
      val outcome = StatDecayEngine.applyFoodItem(
        snapshot = currentPet.toSnapshot(bakedOffset),
        food = food,
        nowMillis = virtualNow,
      )
      val s = outcome.updated
      db.collection("users").document(uid).collection("pet").document(slotId)
        .update(
          mapOf(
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
            "poopCreatedAtMillis" to s.poopCreatedAtMillis,
            "lastPoopAtMillis" to s.lastPoopAtMillis,
            "lowHungerSinceMillis" to s.lowHungerSinceMillis,
            "sick" to s.sick,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      localCache.markBakedOffsetMatchesCurrentTimeOffset()

      appendLog(
        userId = uid,
        actionType = PetCareAction.FEED.wireName,
        title = outcome.logTitle.take(80),
        coinsDelta = outcome.coinsGained,
        xpDelta = 0,
      )
      if (outcome.evolvedTo != null) {
        appendLog(
          userId = uid,
          actionType = "EVOLVE",
          title = "${s.name} evolved to ${outcome.evolvedTo!!.displayName}!",
          coinsDelta = 0,
          xpDelta = 0,
        )
      }
      if (slotId == PET_DOC_ID) syncSurfaces(s)
      Result.success(outcome)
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
  ): Result<EvolutionStage?> {
    val slotId = slotDocId(currentPet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      val nowMillis = localCache.currentVirtualTimeMillis()
      val bakedOffset = localCache.readBakedOffsetMillis()
      val safeCoins = coinsEarned.coerceIn(0, 500)
      val snap = StatDecayEngine.applyElapsedDecay(currentPet.toSnapshot(bakedOffset), nowMillis)
      val newCoins = (snap.coins + safeCoins).coerceAtMost(1_000_000)
      val newHappiness = (snap.happiness + 16).coerceAtMost(100)
      val nextStage = EvolutionStage.stageForAge(snap.ageDays(nowMillis), snap.stage)
      val evolvedTo = if (nextStage != snap.stage) nextStage else null

      db.collection("users").document(uid).collection("pet").document(slotId)
        .update(
          mapOf(
            "stage" to nextStage.name,
            "coins" to newCoins.toLong(),
            "happiness" to newHappiness.toLong(),
            "sleeping" to false,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      localCache.markBakedOffsetMatchesCurrentTimeOffset()

      appendLog(
        userId = uid,
        actionType = "MINI_GAME",
        title = "Played $gameName with ${snap.name}".take(80),
        coinsDelta = safeCoins,
        xpDelta = 0,
      )
      if (evolvedTo != null) {
        appendLog(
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
      Result.success(evolvedTo)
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
  ): Result<Unit> {
    val slotId = slotDocId(currentPet.docId)
    val path = "users/$userId/pet/$slotId"
    return try {
      val uid = requireUserId(userId)
      val virtualNow = localCache.currentVirtualTimeMillis()
      val bakedOffset = localCache.readBakedOffsetMillis()
      val snap = StatDecayEngine.applyElapsedDecay(currentPet.toSnapshot(bakedOffset), virtualNow)
      val newCoins = (snap.coins + 25).coerceAtMost(1_000_000)
      val newHunger = (snap.hunger + 12).coerceAtMost(100)
      val newHappiness = (snap.happiness + 12).coerceAtMost(100)

      db.collection("users").document(uid).collection("pet").document(slotId)
        .update(
          mapOf(
            "coins" to newCoins.toLong(),
            "hunger" to newHunger.toLong(),
            "happiness" to newHappiness.toLong(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      localCache.markBakedOffsetMatchesCurrentTimeOffset()

      appendLog(
        userId = uid,
        actionType = "REWARD_AD",
        title = "Sponsor Treat Box (+25 Coins)",
        coinsDelta = 25,
        xpDelta = 0,
      )
      if (slotId == PET_DOC_ID) {
        syncSurfaces(snap.copy(coins = newCoins, hunger = newHunger, happiness = newHappiness))
      }
      Result.success(Unit)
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
      val unlocked = currentPet.unlockedAccessories.toMutableList()
      val isOwned = unlocked.contains(item.id)
      val isEquipped = currentPet.equippedAccessoryId == item.id

      if (isEquipped) {
        db.collection("users").document(uid).collection("pet").document(slotId)
          .update(
            mapOf(
              "equippedAccessoryId" to "",
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
        if (slotId == PET_DOC_ID) syncSurfaces(currentPet.toSnapshot().copy(equippedAccessoryId = ""))
        return Result.success("Removed ${item.name}")
      }

      if (!isOwned) {
        if (currentPet.coins < item.priceCoins) {
          return Result.failure(IllegalStateException("Need ${item.priceCoins - currentPet.coins} more coins!"))
        }
        if (unlocked.size >= 30) {
          return Result.failure(IllegalStateException("Wardrobe limit reached."))
        }
        unlocked.add(item.id)
        val newCoins = currentPet.coins - item.priceCoins
        db.collection("users").document(uid).collection("pet").document(slotId)
          .update(
            mapOf(
              "coins" to newCoins,
              "unlockedAccessories" to unlocked,
              "equippedAccessoryId" to item.id,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
        appendLog(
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
        db.collection("users").document(uid).collection("pet").document(slotId)
          .update(
            mapOf(
              "equippedAccessoryId" to item.id,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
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
      val unlocked = currentPet.unlockedThemes.toMutableList()
      val isOwned = unlocked.contains(theme.id) || theme.priceCoins == 0

      if (!isOwned) {
        if (currentPet.coins < theme.priceCoins) {
          return Result.failure(IllegalStateException("Need ${theme.priceCoins - currentPet.coins} more coins!"))
        }
        unlocked.add(theme.id)
        val newCoins = currentPet.coins - theme.priceCoins
        db.collection("users").document(uid).collection("pet").document(slotId)
          .update(
            mapOf(
              "coins" to newCoins,
              "unlockedThemes" to unlocked.take(10),
              "equippedThemeId" to theme.id,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
        appendLog(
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
        db.collection("users").document(uid).collection("pet").document(slotId)
          .update(
            mapOf(
              "equippedThemeId" to theme.id,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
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
      db.collection("users").document(uid).collection("pet").document(cleanSlot)
        .update(
          mapOf(
            "name" to clean,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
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
      db.collection("users").document(uid).collection("pet").document(slotId)
        .update(
          mapOf(
            "sick" to sick,
            "health" to nextHealth,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      if (slotId == PET_DOC_ID) {
        val bakedOffset = localCache.readBakedOffsetMillis()
        syncSurfaces(currentPet.toSnapshot(bakedOffset).copy(sick = sick, health = nextHealth.toInt()))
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
      Result.success(Unit)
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
      val securityDoc = db.collection("users").document(uid)
        .collection("settings").document(SECURITY_DOC_ID)
        .get()
        .await()
      val salt = securityDoc.getString("saltHex").orEmpty()
      val hash = securityDoc.getString("hashHex").orEmpty()
      if (salt.isBlank() || hash.isBlank()) {
        return Result.failure(IllegalStateException("Set your secret PIN first before resetting."))
      }
      if (!ResetPinCrypto.verifyPin(pin, salt, hash)) {
        return Result.failure(IllegalArgumentException("Incorrect PIN. Your pet was not reset."))
      }
      db.collection("users").document(uid).collection("pet").document(cleanSlot)
        .delete()
        .await()
      localCache.setEggStartMillis(cleanSlot, 0L)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, "$securityPath / $petPath")
      Result.failure(e)
    }
  }

  private suspend fun appendLog(
    userId: String,
    actionType: String,
    title: String,
    coinsDelta: Int,
    xpDelta: Int,
  ) {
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
      ).await()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, logRef.path)
    }
  }

  private suspend fun syncSurfaces(snapshot: PetSnapshot) {
    localCache.saveSnapshot(snapshot)
  }

  companion object {
    const val PET_DOC_ID = "primary"
    const val SECURITY_DOC_ID = "security"
  }
}
