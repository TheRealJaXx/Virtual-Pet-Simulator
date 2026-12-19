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
import com.google.firebase.Timestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date

/**
 * Pure on-device PetGateway implementation used when testing in Local (No Sign-In) mode.
 * Never touches Firebase Auth or Firestore.
 */
class LocalPetGateway(
  private val localCache: PetLocalCache,
  private val appContext: Context,
) : PetGateway {

  override fun observePets(userId: String): Flow<List<PetProfile>> = localCache.observeLocalPets()

  override fun observePet(userId: String): Flow<PetProfile?> =
    localCache.observeLocalPets().map { it.firstOrNull() }

  override fun observeActivityLogs(userId: String): Flow<List<ActivityLogEntry>> =
    localCache.observeLocalLogs()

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
    val virtualNow = localCache.currentVirtualTimeMillis()
    val nowMillis = System.currentTimeMillis()
    val now = Timestamp(Date(nowMillis))
    val profile = PetProfile(
      docId = targetSlot,
      userId = "local_guest",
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
      createdAt = now,
      updatedAt = now,
    )
    localCache.setEggStartMillis(targetSlot, virtualNow)
    saveAndSync(profile)
    localCache.setActiveSlotId(targetSlot)
    localCache.appendLocalLog(
      actionType = "HATCH",
      title = "Adopted a ${species.displayName} egg named $cleanName!",
      coinsDelta = 60,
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
    val outcome = StatDecayEngine.completeEggHatch(
      snapshot = currentPet.toSnapshot(bakedOffset),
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
      poopCreatedAtMillis = 0L,
      lastPoopAtMillis = s.lastPoopAtMillis,
      lowHungerSinceMillis = s.lowHungerSinceMillis,
      sick = false,
      updatedAt = Timestamp(Date()),
    )
    localCache.markBakedOffsetMatchesCurrentTimeOffset()
    saveAndSync(updated)
    localCache.setEggStartMillis(slotId, 0L)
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
  ): Result<CareActionOutcome> = try {
    val virtualNow = localCache.currentVirtualTimeMillis()
    val bakedOffset = localCache.readBakedOffsetMillis()
    val outcome = StatDecayEngine.applyCareAction(
      snapshot = currentPet.toSnapshot(bakedOffset),
      action = action,
      nowMillis = virtualNow,
    )
    val s = outcome.updated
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
      poopCreatedAtMillis = s.poopCreatedAtMillis,
      lastPoopAtMillis = s.lastPoopAtMillis,
      lowHungerSinceMillis = s.lowHungerSinceMillis,
      sick = s.sick,
      updatedAt = Timestamp(Date()),
    )
    localCache.markBakedOffsetMatchesCurrentTimeOffset()
    saveAndSync(updatedProfile)
    localCache.appendLocalLog(
      actionType = action.wireName,
      title = outcome.logTitle.take(80),
      coinsDelta = outcome.coinsGained,
      xpDelta = 0,
    )
    if (outcome.evolvedTo != null) {
      localCache.appendLocalLog(
        actionType = "EVOLVE",
        title = "${s.name} evolved to ${outcome.evolvedTo!!.displayName}!",
        coinsDelta = 0,
        xpDelta = 0,
      )
    }
    Result.success(outcome)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  override suspend fun feedPet(
    userId: String,
    currentPet: PetProfile,
    food: FoodItem,
  ): Result<CareActionOutcome> = try {
    val virtualNow = localCache.currentVirtualTimeMillis()
    val bakedOffset = localCache.readBakedOffsetMillis()
    val outcome = StatDecayEngine.applyFoodItem(
      snapshot = currentPet.toSnapshot(bakedOffset),
      food = food,
      nowMillis = virtualNow,
    )
    val s = outcome.updated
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
      poopCreatedAtMillis = s.poopCreatedAtMillis,
      lastPoopAtMillis = s.lastPoopAtMillis,
      lowHungerSinceMillis = s.lowHungerSinceMillis,
      sick = s.sick,
      updatedAt = Timestamp(Date()),
    )
    localCache.markBakedOffsetMatchesCurrentTimeOffset()
    saveAndSync(updatedProfile)
    localCache.appendLocalLog(
      actionType = PetCareAction.FEED.wireName,
      title = outcome.logTitle.take(80),
      coinsDelta = outcome.coinsGained,
      xpDelta = 0,
    )
    if (outcome.evolvedTo != null) {
      localCache.appendLocalLog(
        actionType = "EVOLVE",
        title = "${s.name} evolved to ${outcome.evolvedTo!!.displayName}!",
        coinsDelta = 0,
        xpDelta = 0,
      )
    }
    Result.success(outcome)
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
  ): Result<EvolutionStage?> = try {
    val nowMillis = localCache.currentVirtualTimeMillis()
    val bakedOffset = localCache.readBakedOffsetMillis()
    val safeCoins = coinsEarned.coerceIn(0, 500)
    val snap = StatDecayEngine.applyElapsedDecay(currentPet.toSnapshot(bakedOffset), nowMillis)
    val newCoins = (snap.coins + safeCoins).coerceAtMost(1_000_000)
    val newHappiness = (snap.happiness + 16).coerceAtMost(100)
    val nextStage = EvolutionStage.stageForAge(snap.ageDays(nowMillis), snap.stage)
    val evolvedTo = if (nextStage != snap.stage) nextStage else null

    val updated = currentPet.copy(
      stage = nextStage.name,
      coins = newCoins.toLong(),
      happiness = newHappiness.toLong(),
      sleeping = false,
      updatedAt = Timestamp(Date()),
    )
    localCache.markBakedOffsetMatchesCurrentTimeOffset()
    saveAndSync(updated)
    localCache.appendLocalLog(
      actionType = "MINI_GAME",
      title = "Played $gameName with ${snap.name}".take(80),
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
    Result.success(evolvedTo)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  override suspend fun grantRewardedAdBonus(
    userId: String,
    currentPet: PetProfile,
  ): Result<Unit> = try {
    val virtualNow = localCache.currentVirtualTimeMillis()
    val bakedOffset = localCache.readBakedOffsetMillis()
    val snap = StatDecayEngine.applyElapsedDecay(currentPet.toSnapshot(bakedOffset), virtualNow)
    val updated = currentPet.copy(
      coins = (snap.coins + 25).coerceAtMost(1_000_000).toLong(),
      hunger = (snap.hunger + 12).coerceAtMost(100).toLong(),
      happiness = (snap.happiness + 12).coerceAtMost(100).toLong(),
      updatedAt = Timestamp(Date()),
    )
    localCache.markBakedOffsetMatchesCurrentTimeOffset()
    saveAndSync(updated)
    localCache.appendLocalLog(
      actionType = "REWARD_AD",
      title = "Sponsor Treat Box (+25 Coins)",
      coinsDelta = 25,
      xpDelta = 0,
    )
    Result.success(Unit)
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
    val unlocked = currentPet.unlockedAccessories.toMutableList()
    val isOwned = unlocked.contains(item.id)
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
        saveAndSync(
          currentPet.copy(
            coins = currentPet.coins - item.priceCoins,
            unlockedAccessories = unlocked.take(30),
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
        saveAndSync(currentPet.copy(equippedAccessoryId = item.id, updatedAt = Timestamp(Date())))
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
    val unlocked = currentPet.unlockedThemes.toMutableList()
    val isOwned = unlocked.contains(theme.id) || theme.priceCoins == 0

    if (!isOwned) {
      if (currentPet.coins < theme.priceCoins) {
        return Result.failure(IllegalStateException("Need ${theme.priceCoins - currentPet.coins} more coins!"))
      }
      unlocked.add(theme.id)
      saveAndSync(
        currentPet.copy(
          coins = currentPet.coins - theme.priceCoins,
          unlockedThemes = unlocked.take(10),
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
      saveAndSync(currentPet.copy(equippedThemeId = theme.id, updatedAt = Timestamp(Date())))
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
    saveAndSync(
      current.copy(
        sick = sick,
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
  }
}
