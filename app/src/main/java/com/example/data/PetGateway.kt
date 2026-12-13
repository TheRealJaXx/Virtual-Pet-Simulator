package com.example.data

import com.aistudio.pocketpal.shared.AccessoryItem
import com.aistudio.pocketpal.shared.CareActionOutcome
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.RoomTheme
import com.aistudio.pocketpal.shared.SpeciesPalette
import kotlinx.coroutines.flow.Flow

interface PetGateway {
  fun observePet(userId: String): Flow<PetProfile?>
  fun observeActivityLogs(userId: String): Flow<List<ActivityLogEntry>>

  suspend fun createInitialPet(
    userId: String,
    petName: String,
    palette: SpeciesPalette,
  ): Result<Unit>

  suspend fun performCareAction(
    userId: String,
    currentPet: PetProfile,
    action: PetCareAction,
  ): Result<CareActionOutcome>

  suspend fun claimDailyCheckIn(
    userId: String,
    currentPet: PetProfile,
  ): Result<Int>

  suspend fun recordMiniGameReward(
    userId: String,
    currentPet: PetProfile,
    gameName: String,
    coinsEarned: Int,
    xpEarned: Int,
  ): Result<EvolutionStage?>

  suspend fun grantRewardedAdBonus(
    userId: String,
    currentPet: PetProfile,
  ): Result<Unit>

  suspend fun buyOrEquipAccessory(
    userId: String,
    currentPet: PetProfile,
    item: AccessoryItem,
  ): Result<String>

  suspend fun buyOrEquipTheme(
    userId: String,
    currentPet: PetProfile,
    theme: RoomTheme,
  ): Result<String>

  suspend fun renamePet(
    userId: String,
    newName: String,
  ): Result<Unit>
}
