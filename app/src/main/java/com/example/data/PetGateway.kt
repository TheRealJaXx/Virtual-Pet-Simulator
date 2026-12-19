package com.example.data

import com.aistudio.pocketpal.shared.AccessoryItem
import com.aistudio.pocketpal.shared.CareActionOutcome
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.FoodItem
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.PetSpecies
import com.aistudio.pocketpal.shared.RoomTheme
import kotlinx.coroutines.flow.Flow

interface PetGateway {
  fun observePets(userId: String): Flow<List<PetProfile>>
  fun observePet(userId: String): Flow<PetProfile?>
  fun observeActivityLogs(userId: String): Flow<List<ActivityLogEntry>>

  suspend fun createInitialPet(
    userId: String,
    slotId: String,
    petName: String,
    species: PetSpecies,
  ): Result<String>

  suspend fun completeEggHatch(
    userId: String,
    currentPet: PetProfile,
  ): Result<Unit>

  suspend fun performCareAction(
    userId: String,
    currentPet: PetProfile,
    action: PetCareAction,
  ): Result<CareActionOutcome>

  suspend fun feedPet(
    userId: String,
    currentPet: PetProfile,
    food: FoodItem,
  ): Result<CareActionOutcome>

  suspend fun recordMiniGameReward(
    userId: String,
    currentPet: PetProfile,
    gameName: String,
    coinsEarned: Int,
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
    slotId: String,
    newName: String,
  ): Result<Unit>

  suspend fun setPetSickForTesting(
    userId: String,
    currentPet: PetProfile,
    sick: Boolean,
  ): Result<Unit>

  fun observeHasResetPin(userId: String): Flow<Boolean>

  suspend fun saveResetPin(
    userId: String,
    pin: String,
  ): Result<Unit>

  suspend fun resetPetWithPin(
    userId: String,
    slotId: String,
    pin: String,
  ): Result<Unit>
}
