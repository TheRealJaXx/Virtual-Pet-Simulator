package com.example.data

import com.aistudio.pocketpal.shared.AccessoryItem
import com.aistudio.pocketpal.shared.AdClaimQuotaStatus
import com.aistudio.pocketpal.shared.CareActionOutcome
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.FoodItem
import com.aistudio.pocketpal.shared.GoalItem
import com.aistudio.pocketpal.shared.MiniGameEngine
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.PetRequest
import com.aistudio.pocketpal.shared.PetSpecies
import com.aistudio.pocketpal.shared.RoomTheme
import com.aistudio.pocketpal.shared.SitterHireMethod
import kotlinx.coroutines.flow.Flow

data class MiniGameRewardOutcome(
  val evolvedTo: EvolutionStage?,
  val coinsAwarded: Int,
  val remainingPaidPlays: Int,
  val cooldownMillis: Long,
  val adDoubled: Boolean = false,
  val requestBonusCoins: Int = 0,
  val requestBonusLabel: String? = null,
)

data class CareResultWithBonus(
  val outcome: CareActionOutcome,
  val requestBonusCoins: Int = 0,
  val requestBonusLabel: String? = null,
)

interface PetGateway {
  fun observePets(userId: String): Flow<List<PetProfile>>
  fun observePet(userId: String): Flow<PetProfile?>
  fun observeActivityLogs(userId: String): Flow<List<ActivityLogEntry>>
  fun observeEconomy(userId: String): Flow<EconomyState>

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
    activeRequest: PetRequest? = null,
    awardCleanHappiness: Boolean = true,
  ): Result<CareResultWithBonus>

  suspend fun feedPet(
    userId: String,
    currentPet: PetProfile,
    food: FoodItem,
    activeRequest: PetRequest? = null,
  ): Result<CareResultWithBonus>

  suspend fun recordMiniGameReward(
    userId: String,
    currentPet: PetProfile,
    gameName: String,
    coinsEarned: Int,
    engine: MiniGameEngine = MiniGameEngine.CATCHER,
    score: Int = 0,
    doubledWithAd: Boolean = false,
    activeRequest: PetRequest? = null,
  ): Result<MiniGameRewardOutcome>

  suspend fun claimDailyCheckIn(
    userId: String,
    currentPet: PetProfile,
  ): Result<com.aistudio.pocketpal.shared.DailyCheckInReward?>

  suspend fun grantRewardedAdBonus(
    userId: String,
    currentPet: PetProfile,
  ): Result<AdClaimQuotaStatus>

  suspend fun claimGoal(
    userId: String,
    currentPet: PetProfile,
    goalId: String,
  ): Result<GoalItem>

  suspend fun ensureEconomyFresh(userId: String, pets: List<PetProfile>)

  suspend fun retirePetToAlbum(
    userId: String,
    pet: PetProfile,
    allPets: List<PetProfile>,
    keepAccessory: Boolean,
  ): Result<String>

  suspend fun hireSitter(
    userId: String,
    currentPet: PetProfile,
    method: SitterHireMethod,
  ): Result<CareActionOutcome>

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
