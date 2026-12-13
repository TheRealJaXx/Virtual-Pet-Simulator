package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.pocketpal.shared.AccessoryItem
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.RoomTheme
import com.aistudio.pocketpal.shared.SpeciesPalette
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
  private val localCache: PetLocalCache,
  private val currentUserId: String,
) : ViewModel() {

  val petState: StateFlow<UiState<PetProfile?>> = repository.observePet(currentUserId)
    .map<PetProfile?, UiState<PetProfile?>> { UiState.Success(it) }
    .catch { error ->
      val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
      if (firestoreError == null && error is CancellationException) throw error
      val rootError = firestoreError ?: error
      Log.w(TAG, "Error observing pet", rootError)
      emit(UiState.Error(rootError.message ?: "Unable to load your PocketPal"))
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

  val nightLampEnabled: StateFlow<Boolean> = localCache.nightLampFlow
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
      initialValue = false,
    )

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

  fun dismissFeedback() {
    _feedbackMessage.value = null
  }

  fun dismissEvolutionDialog() {
    _evolvedTo.value = null
  }

  fun toggleNightLamp() {
    viewModelScope.launch {
      localCache.setNightLamp(!nightLampEnabled.value)
    }
  }

  fun hatchPet(name: String, palette: SpeciesPalette) {
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.createInitialPet(currentUserId, name, palette)
      _isBusy.value = false
      res.onSuccess {
        triggerBounce("+20 XP  +60 Coins")
        _feedbackMessage.value = "Welcome home, ${name.trim().take(20)}!"
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not hatch pet"
      }
    }
  }

  fun performCare(action: PetCareAction) {
    val pet = (petState.value as? UiState.Success)?.data ?: return
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.performCareAction(currentUserId, pet, action)
      _isBusy.value = false
      res.onSuccess { outcome ->
        triggerBounce("+${outcome.xpGained} XP  +${outcome.coinsGained} Coins")
        if (outcome.evolvedTo != null) {
          _evolvedTo.value = outcome.evolvedTo
        }
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Action could not be saved"
      }
    }
  }

  fun claimDailyCheckIn() {
    val pet = (petState.value as? UiState.Success)?.data ?: return
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.claimDailyCheckIn(currentUserId, pet)
      _isBusy.value = false
      res.onSuccess { coins ->
        triggerBounce("+$coins Coins  +25 XP")
        _feedbackMessage.value = "Daily Cozy Check-In claimed! +$coins Coins"
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Check-in already claimed today"
      }
    }
  }

  fun recordMiniGameReward(gameName: String, coinsEarned: Int, xpEarned: Int) {
    val pet = (petState.value as? UiState.Success)?.data ?: return
    viewModelScope.launch {
      val res = repository.recordMiniGameReward(currentUserId, pet, gameName, coinsEarned, xpEarned)
      res.onSuccess { evolved ->
        triggerBounce("+$coinsEarned Coins  +$xpEarned XP")
        _feedbackMessage.value = "$gameName complete! +$coinsEarned Coins, +$xpEarned XP"
        if (evolved != null) _evolvedTo.value = evolved
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not save mini-game reward"
      }
    }
  }

  fun grantRewardedAdBonus() {
    val pet = (petState.value as? UiState.Success)?.data ?: return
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
    val pet = (petState.value as? UiState.Success)?.data ?: return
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
    val pet = (petState.value as? UiState.Success)?.data ?: return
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
    if (_isBusy.value) return
    viewModelScope.launch {
      _isBusy.value = true
      val res = repository.renamePet(currentUserId, newName)
      _isBusy.value = false
      res.onSuccess {
        _feedbackMessage.value = "Renamed to ${newName.trim().take(20)}!"
      }.onFailure { err ->
        _feedbackMessage.value = err.message ?: "Could not rename pet"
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
