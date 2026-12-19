package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.pocketpal.shared.AccessoryItem
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.FoodItem
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PetSpecies
import com.aistudio.pocketpal.shared.RoomTheme
import com.example.data.ActivityLogEntry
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

  fun hatchPet(name: String, species: PetSpecies) {
    if (_isBusy.value) return
    val pets = currentPets()
    val targetSlot = _adoptingSlotId.value
      ?: nextEmptySlot(pets)
      ?: PetSnapshot.PET_SLOT_IDS.first()

    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.createInitialPet(currentUserId, targetSlot, name, species)
      _isBusy.value = false
      res.onSuccess { assignedSlot ->
        _adoptingSlotId.value = null
        _selectedSlotId.value = assignedSlot
        triggerBounce("+60 Coins")
        _feedbackMessage.value = "Take good care of your ${species.displayName} egg!"
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not adopt egg"
      }
    }
  }

  fun completeEggHatch() {
    val pet = resolveActivePet() ?: return
    if (pet.stage != EvolutionStage.EGG.name || _isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.completeEggHatch(currentUserId, pet)
      _isBusy.value = false
      res.onSuccess {
        triggerBounce("Hatched!")
        _feedbackMessage.value = "${pet.name} hatched!"
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not finish hatching"
      }
    }
  }

  fun performCare(action: PetCareAction) {
    val pet = resolveActivePet() ?: return
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.performCareAction(currentUserId, pet, action)
      _isBusy.value = false
      res.onSuccess { outcome ->
        triggerBounce(action.label)
        if (outcome.evolvedTo != null) {
          _evolvedTo.value = outcome.evolvedTo
        }
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Action could not be saved"
      }
    }
  }

  fun feedPet(food: FoodItem) {
    val pet = resolveActivePet() ?: return
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.feedPet(currentUserId, pet, food)
      _isBusy.value = false
      res.onSuccess { outcome ->
        triggerBounce("${food.name}!")
        if (outcome.evolvedTo != null) {
          _evolvedTo.value = outcome.evolvedTo
        }
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not feed pet"
      }
    }
  }

  fun recordMiniGameReward(gameName: String, coinsEarned: Int) {
    val pet = resolveActivePet() ?: return
    viewModelScope.launch {
      val res = repository.recordMiniGameReward(currentUserId, pet, gameName, coinsEarned)
      res.onSuccess { evolved ->
        triggerBounce("+$coinsEarned Coins")
        _feedbackMessage.value = "$gameName complete! +$coinsEarned Coins"
        if (evolved != null) _evolvedTo.value = evolved
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not save mini-game reward"
      }
    }
  }

  fun grantRewardedAdBonus() {
    val pet = resolveActivePet() ?: return
    viewModelScope.launch {
      val res = repository.grantRewardedAdBonus(currentUserId, pet)
      res.onSuccess {
        triggerBounce("+25 Coins  +Treat")
        _feedbackMessage.value = "Sponsor Treat Box opened! +25 Coins"
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Unable to credit reward"
      }
    }
  }

  fun buyOrEquipAccessory(item: AccessoryItem) {
    val pet = resolveActivePet() ?: return
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.buyOrEquipAccessory(currentUserId, pet, item)
      _isBusy.value = false
      res.onSuccess { msg ->
        _feedbackMessage.value = msg
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not update accessory"
      }
    }
  }

  fun buyOrEquipTheme(theme: RoomTheme) {
    val pet = resolveActivePet() ?: return
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.buyOrEquipTheme(currentUserId, pet, theme)
      _isBusy.value = false
      res.onSuccess { msg ->
        _feedbackMessage.value = msg
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not update room theme"
      }
    }
  }

  fun renamePet(newName: String) {
    val pet = resolveActivePet() ?: return
    if (_isBusy.value) return
    val slotId = PetLocalCache.normalizeSlotId(pet.docId)
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.renamePet(currentUserId, slotId, newName)
      _isBusy.value = false
      res.onSuccess {
        _feedbackMessage.value = "Renamed to ${newName.trim().take(20)}!"
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not rename pet"
      }
    }
  }

  fun setPetSickForTesting(sick: Boolean) {
    val pet = resolveActivePet() ?: return
    if (_isBusy.value || pet.stage == EvolutionStage.EGG.name) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.setPetSickForTesting(currentUserId, pet, sick)
      _isBusy.value = false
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
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.saveResetPin(currentUserId, pin)
      _isBusy.value = false
      res.onSuccess {
        _feedbackMessage.value = "Secret reset PIN saved!"
        onComplete()
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not save secret PIN"
      }
    }
  }

  fun resetPetWithPin(
    pin: String,
    onResult: (String?) -> Unit,
  ) {
    val pet = resolveActivePet() ?: return
    if (_isBusy.value) return
    val slotId = PetLocalCache.normalizeSlotId(pet.docId)
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.resetPetWithPin(currentUserId, slotId, pin)
      _isBusy.value = false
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
