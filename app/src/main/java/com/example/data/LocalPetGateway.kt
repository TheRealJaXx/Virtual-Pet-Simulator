package com.example.data

import android.content.Context
import com.aistudio.pocketpal.shared.AccessoryItem
import com.aistudio.pocketpal.shared.CareActionOutcome
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.RoomTheme
import com.aistudio.pocketpal.shared.SpeciesPalette
import com.aistudio.pocketpal.shared.StatDecayEngine
import com.example.wear.WearBridge
import com.example.widget.PocketPalWidgetUpdater
import com.google.firebase.Timestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.Date
import java.util.concurrent.TimeUnit

/**
 * Pure on-device PetGateway implementation used when testing in Local (No Sign-In) mode.
 * Never touches Firebase Auth or Firestore.
 */
class LocalPetGateway(
  private val localCache: PetLocalCache,
  private val appContext: Context,
) : PetGateway {

  override fun observePet(userId: String): Flow<PetProfile?> = localCache.observeLocalProfile()

  override fun observeActivityLogs(userId: String): Flow<List<ActivityLogEntry>> =
    localCache.observeLocalLogs()

  override suspend fun createInitialPet(
    userId: String,
    petName: String,
    palette: SpeciesPalette,
  ): Result<Unit> = try {
    val cleanName = petName.trim().take(20)
    require(cleanName.isNotEmpty()) { "Please enter a name for your pet." }
    val now = Timestamp(Date())
    val profile = PetProfile(
      docId = "local_primary",
      userId = "local_guest",
      name = cleanName,
      speciesPalette = palette.name,
      stage = EvolutionStage.BABY.name,
      xp = 20L,
      coins = 60L,
      hunger = 90L,
      hygiene = 95L,
      energy = 90L,
      happiness = 95L,
      sleeping = false,
      equippedAccessoryId = "",
      unlockedAccessories = emptyList(),
      equippedThemeId = "COTTAGE_DAY",
      unlockedThemes = listOf("COTTAGE_DAY"),
      checkInStreak = 0L,
      lastCheckInEpochDay = 0L,
      createdAt = now,
      updatedAt = now,
    )
    saveAndSync(profile)
    localCache.appendLocalLog(
      actionType = "HATCH",
      title = "Hatched $cleanName (${palette.displayName})!",
      coinsDelta = 60,
      xpDelta = 20,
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
    val outcome = StatDecayEngine.applyCareAction(
      snapshot = currentPet.toSnapshot(),
      action = action,
      nowMillis = System.currentTimeMillis(),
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
      sleeping = s.sleeping,
      updatedAt = Timestamp(Date()),
    )
    saveAndSync(updatedProfile)
    localCache.appendLocalLog(
      actionType = action.wireName,
      title = outcome.logTitle.take(80),
      coinsDelta = outcome.coinsGained,
      xpDelta = outcome.xpGained,
    )
    if (outcome.evolvedTo != null) {
      localCache.appendLocalLog(
        actionType = "EVOLVE",
        title = "${s.name} evolved to ${outcome.evolvedTo!!.displayName}!",
        coinsDelta = 20,
        xpDelta = 0,
      )
    }
    Result.success(outcome)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  override suspend fun claimDailyCheckIn(
    userId: String,
    currentPet: PetProfile,
  ): Result<Int> = try {
    val todayEpochDay = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
    if (currentPet.lastCheckInEpochDay == todayEpochDay) {
      return Result.failure(IllegalStateException("Today's cozy check-in is already claimed!"))
    }
    val nextStreak = if (currentPet.lastCheckInEpochDay == todayEpochDay - 1L) {
      (currentPet.checkInStreak + 1L).coerceAtMost(10_000L)
    } else {
      1L
    }
    val streakBonus = ((nextStreak - 1L).coerceAtMost(5L) * 5L).toInt()
    val coinsEarned = 35 + streakBonus
    val xpEarned = 25

    val snap = StatDecayEngine.applyElapsedDecay(currentPet.toSnapshot(), System.currentTimeMillis())
    val newXp = (snap.xp + xpEarned).coerceAtMost(1_000_000)
    val newCoins = (snap.coins + coinsEarned).coerceAtMost(1_000_000)
    val newEnergy = (snap.energy + 25).coerceAtMost(100)
    val newHappiness = (snap.happiness + 18).coerceAtMost(100)
    val newStage = EvolutionStage.stageForXp(newXp, snap.stage)

    val updated = currentPet.copy(
      stage = newStage.name,
      xp = newXp.toLong(),
      coins = newCoins.toLong(),
      energy = newEnergy.toLong(),
      happiness = newHappiness.toLong(),
      checkInStreak = nextStreak,
      lastCheckInEpochDay = todayEpochDay,
      updatedAt = Timestamp(Date()),
    )
    saveAndSync(updated)
    localCache.appendLocalLog(
      actionType = "CHECK_IN",
      title = "Daily Cozy Check-In (Day $nextStreak)",
      coinsDelta = coinsEarned,
      xpDelta = xpEarned,
    )
    Result.success(coinsEarned)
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
    xpEarned: Int,
  ): Result<EvolutionStage?> = try {
    val safeCoins = coinsEarned.coerceIn(0, 500)
    val safeXp = xpEarned.coerceIn(0, 500)
    val snap = StatDecayEngine.applyElapsedDecay(currentPet.toSnapshot(), System.currentTimeMillis())
    val newXp = (snap.xp + safeXp).coerceAtMost(1_000_000)
    val newCoins = (snap.coins + safeCoins).coerceAtMost(1_000_000)
    val newHappiness = (snap.happiness + 16).coerceAtMost(100)
    val nextStage = EvolutionStage.stageForXp(newXp, snap.stage)
    val evolvedTo = if (nextStage != snap.stage) nextStage else null

    val updated = currentPet.copy(
      stage = nextStage.name,
      xp = newXp.toLong(),
      coins = newCoins.toLong(),
      happiness = newHappiness.toLong(),
      sleeping = false,
      updatedAt = Timestamp(Date()),
    )
    saveAndSync(updated)
    localCache.appendLocalLog(
      actionType = "MINI_GAME",
      title = "Played $gameName with ${snap.name}".take(80),
      coinsDelta = safeCoins,
      xpDelta = safeXp,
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
    val snap = StatDecayEngine.applyElapsedDecay(currentPet.toSnapshot(), System.currentTimeMillis())
    val updated = currentPet.copy(
      coins = (snap.coins + 25).coerceAtMost(1_000_000).toLong(),
      hunger = (snap.hunger + 12).coerceAtMost(100).toLong(),
      happiness = (snap.happiness + 12).coerceAtMost(100).toLong(),
      updatedAt = Timestamp(Date()),
    )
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

  override suspend fun renamePet(userId: String, newName: String): Result<Unit> = try {
    val clean = newName.trim().take(20)
    require(clean.isNotEmpty()) { "Name cannot be empty." }
    val current = localCache.observeLocalProfile().first()
    if (current != null) {
      saveAndSync(current.copy(name = clean, updatedAt = Timestamp(Date())))
    }
    Result.success(Unit)
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }

  private suspend fun saveAndSync(profile: PetProfile) {
    localCache.saveLocalProfile(profile)
    PocketPalWidgetUpdater.refresh(appContext)
    WearBridge.pushPetSnapshot(appContext, profile.toSnapshot())
  }
}
