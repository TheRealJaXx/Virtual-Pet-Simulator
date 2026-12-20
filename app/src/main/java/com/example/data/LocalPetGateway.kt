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
import com.aistudio.pocketpal.shared.SpeciesPalette
import com.aistudio.pocketpal.shared.StatDecayEngine
import com.google.firebase.Timestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date
import java.util.TimeZone

/**
 * Pure on-device PetGateway implementation used when testing in Local (No Sign-In) mode.
 * Never touches Firebase Auth or Firestore.
 */
class LocalPetGateway(
  private val localCache: PetLocalCache,
  private val appContext: Context,
) : PetGateway {

  private suspend fun toLiveSnapshot(profile: PetProfile, bakedOffset: Long): PetSnapshot {
    val slot = PetLocalCache.normalizeSlotId(profile.docId)
    val decay = localCache.readUnconsumedDecay(slot)
    val birthOffset = localCache.readBirthOffsetMillis(slot)
    return profile.toSnapshot(bakedOffset, birthOffset).copy(
      unconsumedHungerMs = decay.hungerMs,
      unconsumedHygieneMs = decay.hygieneMs,
      unconsumedHappinessMs = decay.happinessMs,
      unconsumedEnergyMs = decay.energyMs,
    )
  }

  override fun observePets(userId: String): Flow<List<PetProfile>> = localCache.observeLocalPets()

  override fun observePet(userId: String): Flow<PetProfile?> =
    localCache.observeLocalPets().map { it.firstOrNull() }

  override fun observeActivityLogs(userId: String): Flow<List<ActivityLogEntry>> =
    localCache.observeLocalLogs()

  override fun observeEconomy(userId: String): Flow<EconomyState> =
    localCache.economyStateFlow

  private fun localTodayEpochDay(nowMillis: Long): Int {
    val tzOffset = TimeZone.getDefault().getOffset(nowMillis).toLong()
    return DailyCheckInEngine.localEpochDay(nowMillis, tzOffset)
  }

  private suspend fun consumeActiveRequest(slotId: String, nowMillis: Long) {
    localCache.savePetRequestSlot(
      slotId,
      PetRequestSlotState(
        activeRequest = null,
        nextRequestAtMillis = nowMillis + PetRequestEngine.nextIntervalMillis(nowMillis + slotId.hashCode()),
      ),
    )
  }

  override suspend fun ensureEconomyFresh(userId: String, pets: List<PetProfile>) {
    try {
      val virtualNow = localCache.currentVirtualTimeMillis()
      val today = localTodayEpochDay(virtualNow)
      val current = localCache.readEconomyState()
      val nextGoals = GoalsEngine.refreshIfNeeded(current.goals, today)
      var nextAlbum = current.album
      for (pet in pets) {
        nextAlbum = AlbumEngine.recordStage(
          nextAlbum,
          PetSpecies.fromNameOrDefault(pet.species),
          EvolutionStage.fromNameOrDefault(pet.stage),
        )
        for (acc in pet.unlockedAccessories) {
          nextAlbum = AlbumEngine.recordAccessory(nextAlbum, acc)
        }
        for (th in pet.unlockedThemes) {
          nextAlbum = AlbumEngine.recordTheme(nextAlbum, th)
        }
      }
      val next = current.copy(goals = nextGoals, album = nextAlbum)
      if (next != current) {
        localCache.saveEconomyState(next)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (_: Exception) {
    }
  }

  override suspend fun createInitialPet(
    userId: String,
    slotId: String,
    petName: String,
    species: PetSpecies,
  ): Result<String> = try {
    val cleanName = petName.trim().take(20)
    require(cleanName.isNotEmpty()) { "Please enter a name for your pet." }

    val existingPets = localCache.readLocalPets()
    val targetSlot = resolveTargetSlot(slotId, existingPets)
    val otherPets = existingPets.filter { PetLocalCache.normalizeSlotId(it.docId) != targetSlot }
    require(otherPets.none { it.species == species.name }) {
      "You already have a ${species.displayName}! Pick a different pet."
    }

    if (existingPets.isEmpty()) {
      localCache.resetTimeOffset()
    }
    val currentTimeOffset = localCache.readTimeOffsetMillis()
    val virtualNow = System.currentTimeMillis() + currentTimeOffset
    val nowMillis = System.currentTimeMillis()
    val now = Timestamp(Date(nowMillis))
    val economy = localCache.readEconomyState()
    val bonusCoins = economy.pendingBonusCoins.coerceAtLeast(0)
    val startingCoins = (60 + bonusCoins).coerceAtMost(1_000_000)
    val profile = PetProfile(
      docId = targetSlot,
      userId = "local_guest",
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
      createdAt = now,
      updatedAt = now,
    )
    localCache.setBirthOffsetMillis(targetSlot, currentTimeOffset)
    localCache.setEggStartMillis(targetSlot, virtualNow)
    localCache.clearUnconsumedDecay(targetSlot)
    saveAndSync(profile)
    if (bonusCoins > 0) {
      localCache.saveEconomyState(economy.copy(pendingBonusCoins = 0))
    }
    localCache.setActiveSlotId(targetSlot)
    localCache.appendLocalLog(
      actionType = "HATCH",
      title = "Adopted a ${species.displayName} egg named $cleanName!",
      coinsDelta = startingCoins,
      xpDelta = 0,
    )
    Result.success(targetSlot)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  override suspend fun completeEggHatch(
    userId: String,
    currentPet: PetProfile,
  ): Result<Unit> = try {
    val slotId = PetLocalCache.normalizeSlotId(currentPet.docId)
    val virtualNow = localCache.currentVirtualTimeMillis()
    val bakedOffset = localCache.readBakedOffsetMillis()
    val birthOffset = localCache.readBirthOffsetMillis(slotId)
    val outcome = StatDecayEngine.completeEggHatch(
      snapshot = currentPet.toSnapshot(bakedOffset, birthOffset),
      nowMillis = virtualNow,
    )
    val s = outcome.updated
    val updated = currentPet.copy(
      docId = slotId,
      stage = s.stage.name,
      hunger = s.hunger.toLong(),
      hygiene = s.hygiene.toLong(),
      energy = s.energy.toLong(),
      happiness = s.happiness.toLong(),
      health = s.health.toLong(),
      education = s.education.toLong(),
      music = s.music.toLong(),
      sleeping = false,
      poopPresent = false,
      poopCount = 0L,
      poopCreatedAtMillis = 0L,
      lastPoopAtMillis = s.lastPoopAtMillis,
      lowHungerSinceMillis = s.lowHungerSinceMillis,
      sick = false,
      sickDosesRemaining = 0L,
      updatedAt = Timestamp(Date()),
    )
    localCache.markBakedOffsetMatchesCurrentTimeOffset()
    saveAndSync(updated)
    localCache.setEggStartMillis(slotId, 0L)
    localCache.clearUnconsumedDecay(slotId)
    val today = localTodayEpochDay(virtualNow)
    val economy = localCache.readEconomyState()
    val sp = PetSpecies.fromNameOrDefault(currentPet.species)
    val isNewSpecies = !economy.album.hasEverOwned(sp)
    val nextAlbum = AlbumEngine.recordStage(economy.album, sp, EvolutionStage.BABY)
    val nextGoals = if (isNewSpecies) {
      GoalsEngine.recordEvent(economy.goals, today, GoalMetric.HATCH_NEW_SPECIES)
    } else {
      GoalsEngine.refreshIfNeeded(economy.goals, today)
    }
    localCache.saveEconomyState(economy.copy(goals = nextGoals, album = nextAlbum))
    localCache.appendLocalLog(
      actionType = "HATCH",
      title = outcome.logTitle.take(80),
      coinsDelta = 0,
      xpDelta = 0,
    )
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  override suspend fun performCareAction(
    userId: String,
    currentPet: PetProfile,
    action: PetCareAction,
    activeRequest: PetRequest?,
    awardCleanHappiness: Boolean,
  ): Result<CareResultWithBonus> = try {
    val slotId = PetLocalCache.normalizeSlotId(currentPet.docId)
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
    val updatedProfile = currentPet.copy(
      stage = s.stage.name,
      xp = s.xp.toLong(),
      coins = s.coins.toLong(),
      hunger = s.hunger.toLong(),
      hygiene = s.hygiene.toLong(),
      energy = s.energy.toLong(),
      happiness = s.happiness.toLong(),
      health = s.health.toLong(),
      education = s.education.toLong(),
      music = s.music.toLong(),
      sleeping = s.sleeping,
      poopPresent = s.poopPresent,
      poopCount = s.poopCount.toLong(),
      poopCreatedAtMillis = s.poopCreatedAtMillis,
      lastPoopAtMillis = s.lastPoopAtMillis,
      lowHungerSinceMillis = s.lowHungerSinceMillis,
      sick = s.sick,
      sickDosesRemaining = s.sickDosesRemaining.toLong(),
      updatedAt = Timestamp(Date()),
    )
    localCache.saveUnconsumedDecay(slotId, s)
    localCache.markBakedOffsetMatchesCurrentTimeOffset()
    saveAndSync(updatedProfile)
    if (matchedReq) {
      consumeActiveRequest(slotId, virtualNow)
      localCache.appendLocalLog(
        actionType = "PET_REQUEST",
        title = "Granted ${s.name}'s request (+${reqBonusCoins}c)",
        coinsDelta = reqBonusCoins,
        xpDelta = 0,
      )
    }
    if (action == PetCareAction.CLEAN || finalOutcome.evolvedTo != null) {
      val today = localTodayEpochDay(virtualNow)
      val economy = localCache.readEconomyState()
      val nextGoals = if (action == PetCareAction.CLEAN) {
        GoalsEngine.recordEvent(economy.goals, today, GoalMetric.CLEAN_COUNT)
      } else {
        economy.goals
      }
      val nextAlbum = finalOutcome.evolvedTo?.let {
        AlbumEngine.recordStage(economy.album, PetSpecies.fromNameOrDefault(currentPet.species), it)
      } ?: economy.album
      localCache.saveEconomyState(economy.copy(goals = nextGoals, album = nextAlbum))
    }
    localCache.appendLocalLog(
      actionType = action.wireName,
      title = finalOutcome.logTitle.take(80),
      coinsDelta = finalOutcome.coinsGained,
      xpDelta = 0,
    )
    if (finalOutcome.evolvedTo != null) {
      localCache.appendLocalLog(
        actionType = "EVOLVE",
        title = "${s.name} evolved to ${finalOutcome.evolvedTo!!.displayName}!",
        coinsDelta = 0,
        xpDelta = 0,
      )
    }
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
    Result.failure(e)
  }

  override suspend fun feedPet(
    userId: String,
    currentPet: PetProfile,
    food: FoodItem,
    activeRequest: PetRequest?,
  ): Result<CareResultWithBonus> = try {
    val slotId = PetLocalCache.normalizeSlotId(currentPet.docId)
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
    val updatedProfile = currentPet.copy(
      stage = s.stage.name,
      xp = s.xp.toLong(),
      coins = s.coins.toLong(),
      hunger = s.hunger.toLong(),
      hygiene = s.hygiene.toLong(),
      energy = s.energy.toLong(),
      happiness = s.happiness.toLong(),
      health = s.health.toLong(),
      sleeping = s.sleeping,
      poopPresent = s.poopPresent,
      poopCount = s.poopCount.toLong(),
      poopCreatedAtMillis = s.poopCreatedAtMillis,
      lastPoopAtMillis = s.lastPoopAtMillis,
      lowHungerSinceMillis = s.lowHungerSinceMillis,
      sick = s.sick,
      sickDosesRemaining = s.sickDosesRemaining.toLong(),
      updatedAt = Timestamp(Date()),
    )
    localCache.saveUnconsumedDecay(slotId, s)
    localCache.markBakedOffsetMatchesCurrentTimeOffset()
    saveAndSync(updatedProfile)
    if (matchedReq) {
      consumeActiveRequest(slotId, virtualNow)
      localCache.appendLocalLog(
        actionType = "PET_REQUEST",
        title = "Fed ${s.name}'s craving for ${food.name} (+${reqBonusCoins}c)",
        coinsDelta = reqBonusCoins,
        xpDelta = 0,
      )
    }
    val today = localTodayEpochDay(virtualNow)
    val economy = localCache.readEconomyState()
    val nextGoals = GoalsEngine.recordEvent(economy.goals, today, GoalMetric.FEED_COUNT)
    val nextAlbum = finalOutcome.evolvedTo?.let {
      AlbumEngine.recordStage(economy.album, PetSpecies.fromNameOrDefault(currentPet.species), it)
    } ?: economy.album
    localCache.saveEconomyState(economy.copy(goals = nextGoals, album = nextAlbum))
    localCache.appendLocalLog(
      actionType = PetCareAction.FEED.wireName,
      title = finalOutcome.logTitle.take(80),
      coinsDelta = finalOutcome.coinsGained,
      xpDelta = 0,
    )
    if (finalOutcome.evolvedTo != null) {
      localCache.appendLocalLog(
        actionType = "EVOLVE",
        title = "${s.name} evolved to ${finalOutcome.evolvedTo!!.displayName}!",
        coinsDelta = 0,
        xpDelta = 0,
      )
    }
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
    Result.failure(e)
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
  ): Result<MiniGameRewardOutcome> = try {
    val slotId = PetLocalCache.normalizeSlotId(currentPet.docId)
    val nowMillis = localCache.currentVirtualTimeMillis()
    val today = localTodayEpochDay(nowMillis)
    val bakedOffset = localCache.readBakedOffsetMillis()
    val lastActiveAt = localCache.readLastActiveAtMillis()
    val timestamps = localCache.readMiniGamePlayTimestamps(slotId)
    val quotaBefore = MiniGameQuota.status(timestamps, nowMillis)
    val paidAllowed = !quotaBefore.isOnCooldown
    val baseCoins = if (paidAllowed) coinsEarned.coerceIn(0, 500) else 0
    val economy = localCache.readEconomyState()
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

    val updated = currentPet.copy(
      stage = nextStage.name,
      coins = newCoins.toLong(),
      happiness = newHappiness.toLong(),
      sleeping = false,
      updatedAt = Timestamp(Date()),
    )
    localCache.saveUnconsumedDecay(slotId, snap)
    localCache.markBakedOffsetMatchesCurrentTimeOffset()
    saveAndSync(updated)
    if (matchedReq) {
      consumeActiveRequest(slotId, nowMillis)
      localCache.appendLocalLog(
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
    localCache.saveEconomyState(
      economy.copy(
        adClaimsToday = adQuotaNext?.claimsUsedToday ?: economy.adClaimsToday,
        adClaimEpochDay = adQuotaNext?.epochDay ?: economy.adClaimEpochDay,
        goals = nextGoals,
        album = nextAlbum,
      )
    )
    localCache.appendLocalLog(
      actionType = "MINI_GAME",
      title = "Played $gameName with ${snap.name}${if (didDouble) " (2x Ad)" else ""}".take(80),
      coinsDelta = safeCoins,
      xpDelta = 0,
    )
    if (evolvedTo != null) {
      localCache.appendLocalLog(
        actionType = "EVOLVE",
        title = "${snap.name} evolved to ${evolvedTo.displayName}!",
        coinsDelta = 0,
        xpDelta = 0,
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
    Result.failure(e)
  }

  override suspend fun claimDailyCheckIn(
    userId: String,
    currentPet: PetProfile,
  ): Result<DailyCheckInReward?> = try {
    val virtualNow = localCache.currentVirtualTimeMillis()
    val tzOffset = TimeZone.getDefault().getOffset(virtualNow).toLong()
    val todayEpochDay = DailyCheckInEngine.localEpochDay(virtualNow, tzOffset)
    val reward = DailyCheckInEngine.evaluate(
      currentStreak = currentPet.checkInStreak.toInt(),
      lastCheckInEpochDay = currentPet.lastCheckInEpochDay.toInt(),
      todayEpochDay = todayEpochDay,
    ) ?: return Result.success(null)

    val newCoins = (currentPet.coins + reward.coinsAwarded).coerceAtMost(1_000_000L)
    saveAndSync(
      currentPet.copy(
        coins = newCoins,
        checkInStreak = reward.newStreak.toLong(),
        lastCheckInEpochDay = reward.epochDay.toLong(),
        updatedAt = Timestamp(Date()),
      )
    )
    localCache.appendLocalLog(
      actionType = "CHECK_IN",
      title = "Day ${reward.dayInCycle}/7 check-in (+${reward.coinsAwarded} Coins)",
      coinsDelta = reward.coinsAwarded,
      xpDelta = 0,
    )
    Result.success(reward)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  override suspend fun grantRewardedAdBonus(
    userId: String,
    currentPet: PetProfile,
  ): Result<AdClaimQuotaStatus> = try {
    val slotId = PetLocalCache.normalizeSlotId(currentPet.docId)
    val virtualNow = localCache.currentVirtualTimeMillis()
    val today = localTodayEpochDay(virtualNow)
    val economy = localCache.readEconomyState()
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
    val updated = currentPet.copy(
      coins = (snap.coins + EconomyConfig.SHOP_AD_COINS_REWARD).coerceAtMost(1_000_000).toLong(),
      hunger = (snap.hunger + EconomyConfig.SHOP_AD_HUNGER_BONUS).coerceAtMost(100).toLong(),
      happiness = (snap.happiness + EconomyConfig.SHOP_AD_HAPPINESS_BONUS).coerceAtMost(100).toLong(),
      updatedAt = Timestamp(Date()),
    )
    localCache.saveUnconsumedDecay(slotId, snap)
    localCache.markBakedOffsetMatchesCurrentTimeOffset()
    localCache.saveEconomyState(
      economy.copy(
        adClaimsToday = nextQuota.claimsUsedToday,
        adClaimEpochDay = nextQuota.epochDay,
      )
    )
    saveAndSync(updated)
    localCache.appendLocalLog(
      actionType = "REWARD_AD",
      title = "Sponsor Treat Box (+${EconomyConfig.SHOP_AD_COINS_REWARD} Coins)",
      coinsDelta = EconomyConfig.SHOP_AD_COINS_REWARD,
      xpDelta = 0,
    )
    Result.success(nextQuota)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  override suspend fun claimGoal(
    userId: String,
    currentPet: PetProfile,
    goalId: String,
  ): Result<GoalItem> = try {
    val virtualNow = localCache.currentVirtualTimeMillis()
    val today = localTodayEpochDay(virtualNow)
    val economy = localCache.readEconomyState()
    val (nextGoals, claimed) = GoalsEngine.claimGoal(economy.goals, today, goalId)
    if (claimed == null) {
      return Result.failure(IllegalStateException("Goal is not ready to claim yet."))
    }
    localCache.saveEconomyState(economy.copy(goals = nextGoals))
    saveAndSync(
      currentPet.copy(
        coins = (currentPet.coins + claimed.rewardCoins).coerceAtMost(1_000_000L),
        updatedAt = Timestamp(Date()),
      )
    )
    localCache.appendLocalLog(
      actionType = "GOAL_CLAIM",
      title = "Claimed goal: ${claimed.title}".take(80),
      coinsDelta = claimed.rewardCoins,
      xpDelta = 0,
    )
    Result.success(claimed)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  override suspend fun retirePetToAlbum(
    userId: String,
    pet: PetProfile,
    allPets: List<PetProfile>,
    keepAccessory: Boolean,
  ): Result<String> = try {
    val slotId = PetLocalCache.normalizeSlotId(pet.docId)
    require(pet.stage == EvolutionStage.ADULT.name) {
      "Only Adult pets can retire to the Album."
    }
    val virtualNow = localCache.currentVirtualTimeMillis()
    val economy = localCache.readEconomyState()
    val sp = PetSpecies.fromNameOrDefault(pet.species)
    val pal = SpeciesPalette.fromNameOrDefault(pet.speciesPalette)
    val nextAlbum = AlbumEngine.retireAdultPet(
      state = economy.album,
      name = pet.name,
      species = sp,
      palette = pal,
      equippedAccessoryId = pet.equippedAccessoryId,
      keepAccessory = keepAccessory,
      nowMillis = virtualNow,
    )
    val remaining = allPets.filter { PetLocalCache.normalizeSlotId(it.docId) != slotId }
    val nextPendingBonus = if (remaining.isEmpty()) {
      economy.pendingBonusCoins + EconomyConfig.RETIRE_BONUS_COINS
    } else {
      economy.pendingBonusCoins
    }
    localCache.saveEconomyState(economy.copy(album = nextAlbum, pendingBonusCoins = nextPendingBonus))
    localCache.deleteLocalSlot(slotId)
    localCache.clearUnconsumedDecay(slotId)
    localCache.clearPetRequestSlot(slotId)
    remaining.firstOrNull()?.let { recipient ->
      saveAndSync(
        recipient.copy(
          coins = (recipient.coins + EconomyConfig.RETIRE_BONUS_COINS).coerceAtMost(1_000_000L),
          updatedAt = Timestamp(Date()),
        )
      )
    }
    localCache.appendLocalLog(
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
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  override suspend fun hireSitter(
    userId: String,
    currentPet: PetProfile,
    method: SitterHireMethod,
  ): Result<CareActionOutcome> = try {
    val slotId = PetLocalCache.normalizeSlotId(currentPet.docId)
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
    val updatedProfile = currentPet.copy(
      stage = s.stage.name,
      coins = s.coins.toLong(),
      hunger = s.hunger.toLong(),
      hygiene = s.hygiene.toLong(),
      energy = s.energy.toLong(),
      happiness = s.happiness.toLong(),
      health = s.health.toLong(),
      poopPresent = s.poopPresent,
      poopCount = s.poopCount.toLong(),
      poopCreatedAtMillis = s.poopCreatedAtMillis,
      lastPoopAtMillis = s.lastPoopAtMillis,
      lowHungerSinceMillis = s.lowHungerSinceMillis,
      sick = s.sick,
      sickDosesRemaining = s.sickDosesRemaining.toLong(),
      sitterUntilMillis = s.sitterUntilMillis,
      sitterHiresToday = s.sitterHiresToday.toLong(),
      sitterHireEpochDay = s.sitterHireEpochDay.toLong(),
      updatedAt = Timestamp(Date()),
    )
    localCache.saveUnconsumedDecay(slotId, s)
    localCache.markBakedOffsetMatchesCurrentTimeOffset()
    saveAndSync(updatedProfile)
    localCache.appendLocalLog(
      actionType = "SITTER",
      title = outcome.logTitle.take(80),
      coinsDelta = outcome.coinsGained,
      xpDelta = 0,
    )
    Result.success(outcome)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  override suspend fun buyOrEquipAccessory(
    userId: String,
    currentPet: PetProfile,
    item: AccessoryItem,
  ): Result<String> = try {
    val economy = localCache.readEconomyState()
    val unlocked = currentPet.unlockedAccessories.toMutableList()
    val isOwned = unlocked.contains(item.id) || economy.album.unlockedAccessories.contains(item.id)
    val isEquipped = currentPet.equippedAccessoryId == item.id

    when {
      isEquipped -> {
        saveAndSync(currentPet.copy(equippedAccessoryId = "", updatedAt = Timestamp(Date())))
        Result.success("Removed ${item.name}")
      }
      !isOwned -> {
        if (currentPet.coins < item.priceCoins) {
          return Result.failure(IllegalStateException("Need ${item.priceCoins - currentPet.coins} more coins!"))
        }
        unlocked.add(item.id)
        localCache.saveEconomyState(economy.copy(album = AlbumEngine.recordAccessory(economy.album, item.id)))
        saveAndSync(
          currentPet.copy(
            coins = currentPet.coins - item.priceCoins,
            unlockedAccessories = unlocked.take(EconomyConfig.MAX_UNLOCKED_ACCESSORIES),
            equippedAccessoryId = item.id,
            updatedAt = Timestamp(Date()),
          )
        )
        localCache.appendLocalLog(
          actionType = "SHOP_BUY",
          title = "Unlocked & equipped ${item.name}",
          coinsDelta = -item.priceCoins,
          xpDelta = 0,
        )
        Result.success("Unlocked & equipped ${item.name}!")
      }
      else -> {
        if (!unlocked.contains(item.id)) unlocked.add(item.id)
        saveAndSync(
          currentPet.copy(
            unlockedAccessories = unlocked.take(EconomyConfig.MAX_UNLOCKED_ACCESSORIES),
            equippedAccessoryId = item.id,
            updatedAt = Timestamp(Date()),
          )
        )
        Result.success("Equipped ${item.name}!")
      }
    }
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  override suspend fun buyOrEquipTheme(
    userId: String,
    currentPet: PetProfile,
    theme: RoomTheme,
  ): Result<String> = try {
    val economy = localCache.readEconomyState()
    val unlocked = currentPet.unlockedThemes.toMutableList()
    val isOwned = unlocked.contains(theme.id) ||
      economy.album.unlockedThemes.contains(theme.id) ||
      theme.priceCoins == 0

    if (!isOwned) {
      if (currentPet.coins < theme.priceCoins) {
        return Result.failure(IllegalStateException("Need ${theme.priceCoins - currentPet.coins} more coins!"))
      }
      unlocked.add(theme.id)
      localCache.saveEconomyState(economy.copy(album = AlbumEngine.recordTheme(economy.album, theme.id)))
      saveAndSync(
        currentPet.copy(
          coins = currentPet.coins - theme.priceCoins,
          unlockedThemes = unlocked.take(EconomyConfig.MAX_UNLOCKED_THEMES),
          equippedThemeId = theme.id,
          updatedAt = Timestamp(Date()),
        )
      )
      localCache.appendLocalLog(
        actionType = "SHOP_BUY",
        title = "Decorated habitat with ${theme.name}",
        coinsDelta = -theme.priceCoins,
        xpDelta = 0,
      )
      Result.success("Applied ${theme.name}!")
    } else {
      if (!unlocked.contains(theme.id)) unlocked.add(theme.id)
      saveAndSync(
        currentPet.copy(
          unlockedThemes = unlocked.take(EconomyConfig.MAX_UNLOCKED_THEMES),
          equippedThemeId = theme.id,
          updatedAt = Timestamp(Date()),
        )
      )
      Result.success("Switched to ${theme.name}!")
    }
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  override suspend fun renamePet(
    userId: String,
    slotId: String,
    newName: String,
  ): Result<Unit> = try {
    val clean = newName.trim().take(20)
    require(clean.isNotEmpty()) { "Name cannot be empty." }
    val normalizedSlot = PetLocalCache.normalizeSlotId(slotId)
    val current = localCache.readLocalPets().firstOrNull {
      PetLocalCache.normalizeSlotId(it.docId) == normalizedSlot
    }
    if (current != null) {
      saveAndSync(current.copy(name = clean, updatedAt = Timestamp(Date())))
    }
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  override suspend fun setPetSickForTesting(
    userId: String,
    currentPet: PetProfile,
    sick: Boolean,
  ): Result<Unit> = try {
    val normalizedSlot = PetLocalCache.normalizeSlotId(currentPet.docId)
    val current = localCache.readLocalPets().firstOrNull {
      PetLocalCache.normalizeSlotId(it.docId) == normalizedSlot
    } ?: currentPet
    val nextHealth = if (sick) minOf(current.health, 45L).coerceAtLeast(0L) else 100L
    val nextDoses = if (sick) 1L else 0L
    saveAndSync(
      current.copy(
        sick = sick,
        sickDosesRemaining = nextDoses,
        health = nextHealth,
        updatedAt = Timestamp(Date()),
      )
    )
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  override fun observeHasResetPin(userId: String): Flow<Boolean> =
    localCache.hasLocalResetPinFlow

  override suspend fun saveResetPin(userId: String, pin: String): Result<Unit> = try {
    val err = ResetPinCrypto.validateNewPin(pin, pin)
    require(err == null) { err ?: "Invalid PIN." }
    localCache.saveLocalResetPin(ResetPinCrypto.hashNewPin(pin))
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  override suspend fun resetPetWithPin(
    userId: String,
    slotId: String,
    pin: String,
  ): Result<Unit> = try {
    val stored = localCache.readLocalResetPinOrNull()
      ?: return Result.failure(IllegalStateException("Set your secret PIN first before resetting."))
    if (!ResetPinCrypto.verifyPin(pin, stored.saltHex, stored.hashHex)) {
      return Result.failure(IllegalArgumentException("Incorrect PIN. Your pet was not reset."))
    }
    localCache.deleteLocalSlot(slotId)
    localCache.clearUnconsumedDecay(slotId)
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  private fun resolveTargetSlot(requestedSlotId: String, existingPets: List<PetProfile>): String {
    val occupied = existingPets.map { PetLocalCache.normalizeSlotId(it.docId) }.toSet()
    val cleanRequested = PetLocalCache.normalizeSlotId(requestedSlotId)
    if (cleanRequested in PetSnapshot.PET_SLOT_IDS && cleanRequested !in occupied) {
      return cleanRequested
    }
    return PetSnapshot.PET_SLOT_IDS.firstOrNull { it !in occupied }
      ?: throw IllegalStateException("All ${PetSnapshot.MAX_PET_SLOTS} pet slots are full. Reset a slot first!")
  }

  private suspend fun saveAndSync(profile: PetProfile) {
    localCache.saveLocalProfile(profile)
    com.example.widget.PocketPalWidgetUpdater.refreshAllAsync(appContext)
  }
}
