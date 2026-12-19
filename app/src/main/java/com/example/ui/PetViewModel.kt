package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.pocketpal.shared.AccessoryItem
import com.aistudio.pocketpal.shared.CareActionOutcome
import com.aistudio.pocketpal.shared.DailyCheckInReward
import com.aistudio.pocketpal.shared.EconomyConfig
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.FoodItem
import com.aistudio.pocketpal.shared.MiniGameEngine
import com.aistudio.pocketpal.shared.MiniGameQuota
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.PetRequest
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PetSpecies
import com.aistudio.pocketpal.shared.RoomTheme
import com.aistudio.pocketpal.shared.SitterHireMethod
import com.example.data.ActivityLogEntry
import com.example.data.EconomyState
import com.example.data.PetGateway
import com.example.data.PetLocalCache
import com.example.data.PetProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

class PetViewModel(
  private val repository: PetGateway,
  private val currentUserId: String,
) : ViewModel() {

  val petsState: StateFlow<UiState<List<PetProfile>>> = repository.observePets(currentUserId)
    .map<List<PetProfile>, UiState<List<PetProfile>>> { UiState.Success(it) }
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val rootError = firestoreError ?: error
      Log.w(TAG, "Error observing pets", rootError)
      emit(UiState.Error(rootError.message ?: "Unable to load your PocketPals"))
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = UiState.Loading,
    )

  val logsState: StateFlow<List<ActivityLogEntry>> = repository.observeActivityLogs(currentUserId)
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      Log.w(TAG, "Error observing logs", firestoreError ?: error)
      emit(emptyList())
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = emptyList(),
    )

  val economyState: StateFlow<EconomyState> = repository.observeEconomy(currentUserId)
    .catch { error ->
      if (error is CancellationException) throw error
      Log.w(TAG, "Error observing economy", error)
      emit(EconomyState())
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = EconomyState(),
    )

  val hasResetPinState: StateFlow<Boolean?> = repository.observeHasResetPin(currentUserId)
    .map<Boolean, Boolean?> { it }
    .catch { error ->
      if (error is CancellationException) throw error
      Log.w(TAG, "Error observing reset PIN state", error)
      emit(false)
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = null,
    )

  private val _selectedSlotId = MutableStateFlow(PetSnapshot.PET_SLOT_IDS.first())
  val selectedSlotId: StateFlow<String> = _selectedSlotId.asStateFlow()

  private val _adoptingSlotId = MutableStateFlow<String?>(null)
  val adoptingSlotId: StateFlow<String?> = _adoptingSlotId.asStateFlow()

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  private val _feedbackMessage = MutableStateFlow<String?>(null)
  val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

  private val _floatingPopup = MutableStateFlow<String?>(null)
  val floatingPopup: StateFlow<String?> = _floatingPopup.asStateFlow()

  private val _actionBounce = MutableStateFlow(false)
  val actionBounce: StateFlow<Boolean> = _actionBounce.asStateFlow()

  private val _evolvedTo = MutableStateFlow<EvolutionStage?>(null)
  val evolvedTo: StateFlow<EvolutionStage?> = _evolvedTo.asStateFlow()

  private val _dailyCheckInReward = MutableStateFlow<DailyCheckInReward?>(null)
  val dailyCheckInReward: StateFlow<DailyCheckInReward?> = _dailyCheckInReward.asStateFlow()

  private var checkInCheckedForDay: Int = -1
  private var isCheckingIn: Boolean = false

  private fun currentPets(): List<PetProfile> =
    (petsState.value as? UiState.Success)?.data.orEmpty()

  fun resolveActivePet(
    pets: List<PetProfile> = currentPets(),
    slotId: String = _selectedSlotId.value,
  ): PetProfile? {
    val normalized = PetLocalCache.normalizeSlotId(slotId)
    return pets.firstOrNull { PetLocalCache.normalizeSlotId(it.docId) == normalized }
      ?: pets.firstOrNull()
  }

  private fun nextEmptySlot(pets: List<PetProfile>): String? {
    val occupied = pets.map { PetLocalCache.normalizeSlotId(it.docId) }.toSet()
    return PetSnapshot.PET_SLOT_IDS.firstOrNull { it !in occupied }
  }

  fun selectPetSlot(slotId: String) {
    _adoptingSlotId.value = null
    _selectedSlotId.value = PetLocalCache.normalizeSlotId(slotId)
  }

  fun startAdoptingInSlot(slotId: String?) {
    val pets = currentPets()
    val target = slotId?.let { PetLocalCache.normalizeSlotId(it) } ?: nextEmptySlot(pets)
    if (target != null) {
      _adoptingSlotId.value = target
    } else {
      _feedbackMessage.value = "All ${PetSnapshot.MAX_PET_SLOTS} pet slots are full!"
    }
  }

  fun cancelAdoption() {
    _adoptingSlotId.value = null
  }

  fun dismissFeedback() {
    _feedbackMessage.value = null
  }

  fun dismissEvolutionDialog() {
    _evolvedTo.value = null
  }

  fun dismissDailyCheckIn() {
    _dailyCheckInReward.value = null
  }

  fun checkDailyLoginReward(pet: PetProfile, localEpochDay: Int) {
    if (isCheckingIn || checkInCheckedForDay == localEpochDay) return
    if (pet.lastCheckInEpochDay.toInt() >= localEpochDay && pet.lastCheckInEpochDay > 0L) {
      checkInCheckedForDay = localEpochDay
      return
    }
    isCheckingIn = true
    viewModelScope.launch {
      val res = repository.claimDailyCheckIn(currentUserId, pet)
      isCheckingIn = false
      res.onSuccess { reward ->
        checkInCheckedForDay = localEpochDay
        if (reward != null) {
          _dailyCheckInReward.value = reward
          triggerBounce("+${reward.coinsAwarded} Daily")
        }
      }.onFailure { err ->
        Log.w(TAG, "Daily check-in skipped: ${err.message}")
      }
    }
  }

  fun hatchPet(name: String, species: PetSpecies) {
    if (_isBusy.value) {
      _feedbackMessage.value = "Still finishing the previous step..."
      return
    }
    val pets = currentPets()
    val targetSlot = _adoptingSlotId.value
      ?: nextEmptySlot(pets)
      ?: PetSnapshot.PET_SLOT_IDS.first()

    viewModelScope.launch {
      _isBusy.value = true
      try {
        val res = repository.createInitialPet(currentUserId, targetSlot, name, species)
        res.onSuccess { assignedSlot ->
          _adoptingSlotId.value = null
          _selectedSlotId.value = assignedSlot
          triggerBounce("+60 Coins")
          _feedbackMessage.value = "Take good care of your ${species.displayName} egg!"
        }.onFailure { err ->
          _feedbackMessage.value = err.message ?: "Could not adopt egg"
        }
      } finally {
        _isBusy.value = false
      }
    }
  }

  fun completeEggHatch() {
    val pet = resolveActivePet() ?: return
    if (pet.stage != EvolutionStage.EGG.name) return
    if (_isBusy.value) {
      _feedbackMessage.value = "Finishing hatch..."
      return
    }
    viewModelScope.launch {
      _isBusy.value = true
      try {
        val res = repository.completeEggHatch(currentUserId, pet)
        res.onSuccess {
          triggerBounce("Hatched!")
          _feedbackMessage.value = "${pet.name} hatched!"
        }.onFailure { err ->
          _feedbackMessage.value = err.message ?: "Could not finish hatching"
        }
      } finally {
        _isBusy.value = false
      }
    }
  }

  fun ensureEconomyFresh(pets: List<PetProfile>) {
    viewModelScope.launch {
      repository.ensureEconomyFresh(currentUserId, pets)
    }
  }

  fun performCare(
    action: PetCareAction,
    activeRequest: PetRequest? = null,
    awardCleanHappiness: Boolean = true,
  ) {
    val pet = resolveActivePet() ?: return
    viewModelScope.launch {
      val res = repository.performCareAction(
        userId = currentUserId,
        currentPet = pet,
        action = action,
        activeRequest = activeRequest,
        awardCleanHappiness = awardCleanHappiness,
      )
      res.onSuccess { wrapped ->
        val outcome = wrapped.outcome
        val popup = if (wrapped.requestBonusCoins > 0) {
          "${action.label} +${wrapped.requestBonusCoins}c!"
        } else {
          action.label
        }
        triggerBounce(popup)
        wrapped.requestBonusLabel?.let { _feedbackMessage.value = it }
        if (outcome.evolvedTo != null) {
          _evolvedTo.value = outcome.evolvedTo
        }
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Action could not be saved"
      }
    }
  }

  fun feedPet(food: FoodItem, activeRequest: PetRequest? = null) {
    val pet = resolveActivePet() ?: return
    viewModelScope.launch {
      val res = repository.feedPet(currentUserId, pet, food, activeRequest)
      res.onSuccess { wrapped ->
        val outcome = wrapped.outcome
        val costTag = if (food.priceCoins > 0) " -${food.priceCoins}c" else ""
        val bonusTag = if (wrapped.requestBonusCoins > 0) " +${wrapped.requestBonusCoins}c!" else ""
        triggerBounce("${food.name}!$costTag$bonusTag")
        wrapped.requestBonusLabel?.let { _feedbackMessage.value = it }
        if (outcome.evolvedTo != null) {
          _evolvedTo.value = outcome.evolvedTo
        }
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not feed pet"
      }
    }
  }

  fun recordMiniGameReward(
    gameName: String,
    coinsEarned: Int,
    engine: MiniGameEngine = MiniGameEngine.CATCHER,
    score: Int = 0,
    doubledWithAd: Boolean = false,
    activeRequest: PetRequest? = null,
  ) {
    val pet = resolveActivePet() ?: return
    viewModelScope.launch {
      val res = repository.recordMiniGameReward(
        userId = currentUserId,
        currentPet = pet,
        gameName = gameName,
        coinsEarned = coinsEarned,
        engine = engine,
        score = score,
        doubledWithAd = doubledWithAd,
        activeRequest = activeRequest,
      )
      res.onSuccess { outcome ->
        val totalBonus = outcome.requestBonusCoins
        val bonusNote = if (totalBonus > 0) " +${totalBonus}c request bonus!" else ""
        val adNote = if (outcome.adDoubled) " (2x ad!)" else ""
        if (outcome.coinsAwarded > 0) {
          triggerBounce("+${outcome.coinsAwarded + totalBonus} Coins")
          _feedbackMessage.value = "$gameName complete! +${outcome.coinsAwarded}c$adNote$bonusNote (${outcome.remainingPaidPlays}/${MiniGameQuota.MAX_PAID_PLAYS_PER_HOUR} left)"
        } else {
          val waitLabel = MiniGameQuota.formatCooldown(outcome.cooldownMillis)
          triggerBounce(if (totalBonus > 0) "+${totalBonus}c Request!" else "Fun Run!")
          _feedbackMessage.value = "$gameName complete!$bonusNote Coin rewards reset in $waitLabel."
        }
        if (outcome.evolvedTo != null) _evolvedTo.value = outcome.evolvedTo
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not save mini-game reward"
      }
    }
  }

  fun grantRewardedAdBonus() {
    val pet = resolveActivePet() ?: return
    viewModelScope.launch {
      val res = repository.grantRewardedAdBonus(currentUserId, pet)
      res.onSuccess { quota ->
        triggerBounce("+${EconomyConfig.SHOP_AD_COINS_REWARD} Coins")
        _feedbackMessage.value = "Sponsor box opened! +${EconomyConfig.SHOP_AD_COINS_REWARD} Coins (${quota.remainingClaimsToday}/${EconomyConfig.AD_COIN_DAILY_LIMIT} left today)"
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Unable to credit reward"
      }
    }
  }

  fun claimGoal(goalId: String) {
    val pet = resolveActivePet() ?: return
    viewModelScope.launch {
      val res = repository.claimGoal(currentUserId, pet, goalId)
      res.onSuccess { claimed ->
        triggerBounce("+${claimed.rewardCoins} Goal!")
        _feedbackMessage.value = "Claimed \"${claimed.title}\" for +${claimed.rewardCoins} Coins!"
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not claim goal"
      }
    }
  }

  fun retirePetToAlbum(
    pet: PetProfile,
    keepAccessory: Boolean,
    onDone: () -> Unit = {},
  ) {
    if (_isBusy.value) {
      _feedbackMessage.value = "Still finishing the previous action..."
      return
    }
    val allPets = currentPets()
    val slotId = PetLocalCache.normalizeSlotId(pet.docId)
    viewModelScope.launch {
      _isBusy.value = true
      try {
        val res = repository.retirePetToAlbum(currentUserId, pet, allPets, keepAccessory)
        res.onSuccess { msg ->
          val remaining = allPets.filter { PetLocalCache.normalizeSlotId(it.docId) != slotId }
          _adoptingSlotId.value = null
          _selectedSlotId.value = remaining.firstOrNull()?.let {
            PetLocalCache.normalizeSlotId(it.docId)
          } ?: PetSnapshot.PET_SLOT_IDS.first()
          triggerBounce("+${EconomyConfig.RETIRE_BONUS_COINS}c Retired!")
          _feedbackMessage.value = msg
          onDone()
        }.onFailure { err ->
          _feedbackMessage.value = err.message ?: "Could not retire pet"
        }
      } finally {
        _isBusy.value = false
      }
    }
  }

  fun hireSitter(
    method: SitterHireMethod,
    onSuccess: (CareActionOutcome) -> Unit = {},
  ) {
    val pet = resolveActivePet() ?: return
    viewModelScope.launch {
      val res = repository.hireSitter(currentUserId, pet, method)
      res.onSuccess { outcome ->
        triggerBounce("Sitter 3h!")
        _feedbackMessage.value = "Sitter hired for ${pet.name}! Covered for 3 hours."
        onSuccess(outcome)
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not hire a sitter"
      }
    }
  }

  fun buyOrEquipAccessory(item: AccessoryItem) {
    val pet = resolveActivePet() ?: return
    viewModelScope.launch {
      val res = repository.buyOrEquipAccessory(currentUserId, pet, item)
      res.onSuccess { msg ->
        _feedbackMessage.value = msg
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not update accessory"
      }
    }
  }

  fun buyOrEquipTheme(theme: RoomTheme) {
    val pet = resolveActivePet() ?: return
    viewModelScope.launch {
      val res = repository.buyOrEquipTheme(currentUserId, pet, theme)
      res.onSuccess { msg ->
        _feedbackMessage.value = msg
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not update room theme"
      }
    }
  }

  fun renamePet(newName: String) {
    val pet = resolveActivePet() ?: return
    val slotId = PetLocalCache.normalizeSlotId(pet.docId)
    viewModelScope.launch {
      val res = repository.renamePet(currentUserId, slotId, newName)
      res.onSuccess {
        _feedbackMessage.value = "Renamed to ${newName.trim().take(20)}!"
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not rename pet"
      }
    }
  }

  fun setPetSickForTesting(sick: Boolean) {
    val pet = resolveActivePet() ?: return
    if (pet.stage == EvolutionStage.EGG.name) return
    viewModelScope.launch {
      val res = repository.setPetSickForTesting(currentUserId, pet, sick)
      res.onSuccess {
        triggerBounce(if (sick) "Sick!" else "Cured!")
        _feedbackMessage.value = if (sick) {
          "${pet.name} is now sick (test mode)."
        } else {
          "${pet.name} is feeling healthy again!"
        }
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not update sick status"
      }
    }
  }

  fun saveResetPin(
    pin: String,
    onComplete: () -> Unit = {},
  ) {
    if (_isBusy.value) {
      _feedbackMessage.value = "Still saving, please wait..."
      return
    }
    viewModelScope.launch {
      _isBusy.value = true
      try {
        val res = repository.saveResetPin(currentUserId, pin)
        res.onSuccess {
          _feedbackMessage.value = "Secret reset PIN saved!"
          onComplete()
        }.onFailure { err ->
          _feedbackMessage.value = err.message ?: "Could not save secret PIN"
        }
      } finally {
        _isBusy.value = false
      }
    }
  }

  fun resetPetWithPin(
    pin: String,
    onResult: (String?) -> Unit,
  ) {
    val pet = resolveActivePet() ?: return
    if (_isBusy.value) {
      onResult("Still processing the previous action. Please wait a moment.")
      return
    }
    val slotId = PetLocalCache.normalizeSlotId(pet.docId)
    viewModelScope.launch {
      _isBusy.value = true
      try {
        val res = repository.resetPetWithPin(currentUserId, slotId, pin)
        res.onSuccess {
          val remaining = currentPets().filter {
            PetLocalCache.normalizeSlotId(it.docId) != slotId
          }
          _adoptingSlotId.value = null
          _selectedSlotId.value = remaining.firstOrNull()?.let {
            PetLocalCache.normalizeSlotId(it.docId)
          } ?: PetSnapshot.PET_SLOT_IDS.first()
          _feedbackMessage.value = "${pet.name} reset! Slot is ready for a new PocketPal."
          onResult(null)
        }.onFailure { err ->
          onResult(err.message ?: "Could not reset pet")
        }
      } finally {
        _isBusy.value = false
      }
    }
  }

  fun showMessage(msg: String) {
    _feedbackMessage.value = msg
  }

  private fun triggerBounce(popupText: String) {
    viewModelScope.launch {
      _actionBounce.value = true
      _floatingPopup.value = popupText
      delay(900L)
      _actionBounce.value = false
      delay(800L)
      _floatingPopup.value = null
    }
  }

  private companion object {
    const val TAG = "PetViewModel"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
