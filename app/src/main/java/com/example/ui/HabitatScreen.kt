package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aistudio.pocketpal.shared.AccessoryCatalog
import com.aistudio.pocketpal.shared.ActivityCircleNoSprite
import com.aistudio.pocketpal.shared.ActivityCirclePetSprite
import com.aistudio.pocketpal.shared.BalanceConfig
import com.aistudio.pocketpal.shared.CheatInput
import com.aistudio.pocketpal.shared.DailyCheckInEngine
import com.aistudio.pocketpal.shared.DailyCheckInReward
import com.aistudio.pocketpal.shared.DevClockCheatDetector
import com.aistudio.pocketpal.shared.EconomyConfig
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.FoodCatalog
import com.aistudio.pocketpal.shared.FoodCategory
import com.aistudio.pocketpal.shared.FoodItem
import com.aistudio.pocketpal.shared.MiniGameEngine
import com.aistudio.pocketpal.shared.MiniGameQuota
import com.aistudio.pocketpal.shared.MiniGameQuotaStatus
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.PetMiniGameCatalog
import com.aistudio.pocketpal.shared.PetMiniGameSpec
import com.aistudio.pocketpal.shared.PetMood
import com.aistudio.pocketpal.shared.PetRequest
import com.aistudio.pocketpal.shared.PetRequestEngine
import com.aistudio.pocketpal.shared.PetRequestKind
import com.aistudio.pocketpal.shared.PetSitterEngine
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PetSpecies
import com.aistudio.pocketpal.shared.PixelEggExplosionSprite
import com.aistudio.pocketpal.shared.PixelFoodOrPropSprite
import com.aistudio.pocketpal.shared.PixelPetSprite
import com.aistudio.pocketpal.shared.PixelRandomEggBadge
import com.aistudio.pocketpal.shared.PixelSickGroundShadow
import com.aistudio.pocketpal.shared.PixelSickThermometer
import com.aistudio.pocketpal.shared.PixelSickWavyLines
import com.aistudio.pocketpal.shared.PixelSyringeSprite
import com.aistudio.pocketpal.shared.ResetPinCrypto
import com.aistudio.pocketpal.shared.RoomTheme
import com.aistudio.pocketpal.shared.RoomThemeCatalog
import com.aistudio.pocketpal.shared.SitterHireMethod
import com.aistudio.pocketpal.shared.StatDecayEngine
import com.aistudio.pocketpal.shared.TamagotchiSelection
import com.example.BuildConfig
import com.example.R
import com.example.ads.rememberRewardedAdController
import com.example.data.EconomyState
import com.example.data.PetLocalCache
import com.example.data.PetProfile
import java.util.TimeZone
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

private sealed interface LcdMode {
  data object Idle : LcdMode
  data class FoodCategoryMenu(val focusedIndex: Int = 0) : LcdMode
  data class FoodItemMenu(val category: FoodCategory, val focusedIndex: Int = 0) : LcdMode
  data class GameMenu(val focusedIndex: Int = 0) : LcdMode
  data class ActiveMiniGame(val gameIndex: Int, val spec: PetMiniGameSpec) : LcdMode
  data class StatsViewer(val page: Int = 0) : LcdMode
  data class ActivityAnimation(
    val propId: String,
    val isEating: Boolean,
    val foodItem: FoodItem? = null,
    val careAction: PetCareAction? = null,
  ) : LcdMode
  data object CleanPoopAnimation : LcdMode
  data object HealthSyringeAnimation : LcdMode
  data object NoAnimation : LcdMode
}

@Composable
fun HabitatScreen(
  petsState: UiState<List<PetProfile>>,
  selectedSlotId: String,
  adoptingSlotId: String?,
  hasResetPin: Boolean?,
  actionBounce: Boolean,
  floatingPopup: String?,
  evolvedTo: EvolutionStage?,
  dailyCheckInReward: DailyCheckInReward? = null,
  sitterExpiredPetName: String? = null,
  miniGameQuotaStatus: MiniGameQuotaStatus = MiniGameQuotaStatus(0, MiniGameQuota.MAX_PAID_PLAYS_PER_HOUR, 0L),
  economy: EconomyState = EconomyState(),
  adClaimsRemaining: Int = EconomyConfig.AD_COIN_DAILY_LIMIT,
  activePetRequest: PetRequest? = null,
  notificationsEnabled: Boolean = true,
  eggStartMillis: Long,
  timeOffsetMillis: Long = 0L,
  bakedOffsetMillis: Long = 0L,
  birthOffsetMillisMap: Map<String, Long> = emptyMap(),
  isBusy: Boolean,
  isGuestMode: Boolean = false,
  onSelectPetSlot: (String) -> Unit = {},
  onStartAdoptSlot: (String?) -> Unit = {},
  onCancelAdopt: () -> Unit = {},
  onToggleNotifications: () -> Unit = {},
  onDismissDailyCheckIn: () -> Unit = {},
  onDismissSitterExpired: () -> Unit = {},
  onHireSitter: (SitterHireMethod) -> Unit = {},
  onShowMessage: (String) -> Unit = {},
  onAdvanceTime: (Long) -> Unit = {},
  onResetTimeOffset: () -> Unit = {},
  onSetSickForTesting: (Boolean) -> Unit = {},
  onTriggerTestRequest: () -> Unit = {},
  onSaveResetPin: (String, () -> Unit) -> Unit,
  onResetPetWithPin: (String, (String?) -> Unit) -> Unit,
  onHatchPet: (String, PetSpecies) -> Unit,
  onCompleteEggHatch: () -> Unit,
  onCareAction: (PetCareAction, Boolean) -> Unit,
  onFeedFood: (FoodItem) -> Unit,
  onMiniGameReward: (String, Int, MiniGameEngine, Int, Boolean) -> Unit,
  onOpenShop: () -> Unit,
  onOpenGoals: () -> Unit = {},
  onOpenAlbum: () -> Unit = {},
  onRetirePet: (PetProfile, Boolean, () -> Unit) -> Unit = { _, _, _ -> },
  onRenamePet: (String) -> Unit,
  onDismissEvolution: () -> Unit,
  onSignOut: () -> Unit,
) {
  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    when (petsState) {
      UiState.Loading -> {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Text("Waking up your PocketPals...", style = MaterialTheme.typography.titleSmall)
          }
        }
      }

      is UiState.Error -> {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
          Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text("Cloud Sync Issue", style = MaterialTheme.typography.titleLarge)
              Text(petsState.message, style = MaterialTheme.typography.bodyMedium)
              OutlinedButton(onClick = onSignOut) { Text("Switch Account") }
            }
          }
        }
      }

      is UiState.Success -> {
        val pets = petsState.data
        val isAdopting = pets.isEmpty() || adoptingSlotId != null
        if (isAdopting) {
          when (hasResetPin) {
            null -> {
              Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                  Text("Checking console lock...", style = MaterialTheme.typography.titleSmall)
                }
              }
            }
            false -> {
              SecretPinSetupContent(
                isBusy = isBusy,
                isGuestMode = isGuestMode,
                onSavePin = { pin -> onSaveResetPin(pin) {} },
                onSignOut = onSignOut,
              )
            }
            true -> {
              val ownedSpecies = remember(pets) {
                pets.map { PetSpecies.fromNameOrDefault(it.species) }.toSet()
              }
              val targetSlotIndex = PetSnapshot.PET_SLOT_IDS
                .indexOf(adoptingSlotId ?: PetSnapshot.PET_SLOT_IDS.first())
                .coerceAtLeast(0)
              HatchOnboardingContent(
                ownedSpecies = ownedSpecies,
                slotNumber = targetSlotIndex + 1,
                canCancel = pets.isNotEmpty(),
                isBusy = isBusy,
                isGuestMode = isGuestMode,
                onHatch = onHatchPet,
                onCancel = onCancelAdopt,
                onSignOut = onSignOut,
              )
            }
          }
        } else {
          val normalizedSelected = PetLocalCache.normalizeSlotId(selectedSlotId)
          val activePet = pets.firstOrNull {
            PetLocalCache.normalizeSlotId(it.docId) == normalizedSelected
          } ?: pets.first()
          val activeSlotId = PetLocalCache.normalizeSlotId(activePet.docId)

          var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
          LaunchedEffect(activePet.docId, activePet.stage, activePet.updatedAt, timeOffsetMillis) {
            nowMillis = System.currentTimeMillis()
            while (true) {
              delay(30_000L)
              nowMillis = System.currentTimeMillis()
            }
          }
          val effectiveNowMillis = nowMillis + timeOffsetMillis
          val activeBirthOffset = birthOffsetMillisMap[activeSlotId] ?: 0L
          val liveSnapshot = remember(activePet, effectiveNowMillis, bakedOffsetMillis, activeBirthOffset) {
            StatDecayEngine.applyElapsedDecay(
              activePet.toSnapshot(bakedOffsetMillis, activeBirthOffset),
              effectiveNowMillis,
            )
          }
          ActiveTamagotchiHabitat(
            snapshot = liveSnapshot,
            activePetProfile = activePet,
            pets = pets,
            activeSlotId = activeSlotId,
            hasResetPin = hasResetPin,
            dailyCheckInReward = dailyCheckInReward,
            sitterExpiredPetName = sitterExpiredPetName,
            miniGameQuotaStatus = miniGameQuotaStatus,
            economy = economy,
            adClaimsRemaining = adClaimsRemaining,
            activePetRequest = activePetRequest,
            notificationsEnabled = notificationsEnabled,
            eggStartMillis = eggStartMillis,
            timeOffsetMillis = timeOffsetMillis,
            effectiveNowMillis = effectiveNowMillis,
            bakedOffsetMillis = bakedOffsetMillis,
            birthOffsetMillisMap = birthOffsetMillisMap,
            actionBounce = actionBounce,
            floatingPopup = floatingPopup,
            isBusy = isBusy,
            isGuestMode = isGuestMode,
            onSelectPetSlot = onSelectPetSlot,
            onStartAdoptSlot = onStartAdoptSlot,
            onToggleNotifications = onToggleNotifications,
            onDismissDailyCheckIn = onDismissDailyCheckIn,
            onDismissSitterExpired = onDismissSitterExpired,
            onHireSitter = onHireSitter,
            onShowMessage = onShowMessage,
            onAdvanceTime = onAdvanceTime,
            onResetTimeOffset = onResetTimeOffset,
            onSetSickForTesting = onSetSickForTesting,
            onTriggerTestRequest = onTriggerTestRequest,
            onSaveResetPin = onSaveResetPin,
            onResetPetWithPin = onResetPetWithPin,
            onCompleteEggHatch = onCompleteEggHatch,
            onCareAction = onCareAction,
            onFeedFood = onFeedFood,
            onMiniGameReward = onMiniGameReward,
            onOpenShop = onOpenShop,
            onOpenGoals = onOpenGoals,
            onOpenAlbum = onOpenAlbum,
            onRetirePet = onRetirePet,
            onRenamePet = onRenamePet,
            onSignOut = onSignOut,
          )
        }
      }
    }
  }

  if (evolvedTo != null) {
    AlertDialog(
      onDismissRequest = onDismissEvolution,
      icon = {
        Icon(
          imageVector = Icons.Filled.AutoAwesome,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.tertiary,
          modifier = Modifier.size(36.dp),
        )
      },
      title = { Text("Evolution Milestone!", style = MaterialTheme.typography.headlineSmall) },
      text = {
        Text(
          "Your PocketPal grew into a ${evolvedTo.displayName}! ${evolvedTo.subtitle}",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        Button(onClick = onDismissEvolution) {
          Text("Yay!")
        }
      },
    )
  }
}

private data class IdleMotionStyle(
  val walkDurationMillis: Int,
  val frameDurationMillis: Int,
  val yOffsetPx: Float,
)

private fun speciesWalkDurationMillis(species: PetSpecies): Int = when (species) {
  PetSpecies.DOG -> 4200
  PetSpecies.CAT -> 5200
  PetSpecies.FISH -> 4800
  PetSpecies.MOUSE -> 3200
  PetSpecies.TURTLE -> 8200
  PetSpecies.BIRD -> 4000
  PetSpecies.RABBIT -> 4600
  PetSpecies.ALIEN -> 4400
  PetSpecies.HAMSTER -> 3400
  PetSpecies.FERRET -> 3600
  PetSpecies.HEDGEHOG -> 5800
  PetSpecies.DINOSAUR -> 5000
  PetSpecies.UNICORN -> 4200
  PetSpecies.PENGUIN -> 5400
  PetSpecies.FOX -> 3900
  PetSpecies.FROG -> 4600
}

private fun speciesFrameDurationMillis(species: PetSpecies): Int = when (species) {
  PetSpecies.DOG -> 420
  PetSpecies.CAT -> 620
  PetSpecies.FISH -> 440
  PetSpecies.MOUSE -> 300
  PetSpecies.TURTLE -> 900
  PetSpecies.BIRD -> 340
  PetSpecies.RABBIT -> 480
  PetSpecies.ALIEN -> 380
  PetSpecies.HAMSTER -> 290
  PetSpecies.FERRET -> 320
  PetSpecies.HEDGEHOG -> 520
  PetSpecies.DINOSAUR -> 480
  PetSpecies.UNICORN -> 390
  PetSpecies.PENGUIN -> 460
  PetSpecies.FOX -> 350
  PetSpecies.FROG -> 430
}

private fun speciesYOffsetPx(
  species: PetSpecies,
  walkFraction: Float,
  densityScale: Float,
): Float {
  val phase = walkFraction * (2f * PI.toFloat())
  val dpOffset = when (species) {
    PetSpecies.DOG -> -abs(sin(phase * 3.0f)) * 5.5f
    PetSpecies.CAT -> -abs(sin(phase * 2.0f)) * 2.5f
    PetSpecies.FISH -> -20f + sin(phase * 2.5f) * 9.5f
    PetSpecies.MOUSE -> -abs(sin(phase * 5.0f)) * 2.2f
    PetSpecies.TURTLE -> -abs(sin(phase * 1.5f)) * 1.2f
    PetSpecies.BIRD -> -24f - abs(sin(phase * 3.5f)) * 9.0f
    PetSpecies.RABBIT -> -abs(sin(phase * 2.5f)).pow(0.75f) * 16.0f
    PetSpecies.ALIEN -> -10f + sin(phase * 3.0f) * 6.5f
    PetSpecies.HAMSTER -> -abs(sin(phase * 4.5f)) * 2.5f
    PetSpecies.FERRET -> -abs(sin(phase * 3.5f)) * 6.0f
    PetSpecies.HEDGEHOG -> -abs(sin(phase * 2.5f)) * 1.8f
    PetSpecies.DINOSAUR -> -abs(sin(phase * 2.0f)) * 4.0f
    PetSpecies.UNICORN -> -abs(sin(phase * 3.0f)).pow(0.85f) * 8.5f
    PetSpecies.PENGUIN -> -abs(sin(phase * 2.5f)) * 3.0f
    PetSpecies.FOX -> -abs(sin(phase * 3.5f)) * 5.0f
    PetSpecies.FROG -> -abs(sin(phase * 2.0f)).pow(0.70f) * 18.0f
  }
  return dpOffset * densityScale
}

private suspend fun animateLinearValue(
  from: Float,
  to: Float,
  durationMillis: Int,
  onUpdate: (Float) -> Unit,
) {
  val clampedDurationMs = durationMillis.coerceAtLeast(1).toFloat()
  val span = to - from
  var elapsedMs = 0f
  var lastNanos = 0L
  onUpdate(from)
  while (elapsedMs < clampedDurationMs) {
    withFrameNanos { nowNanos ->
      if (lastNanos == 0L) {
        lastNanos = nowNanos
      } else {
        val dtMs = ((nowNanos - lastNanos) / 1_000_000f).coerceIn(0f, 50f)
        lastNanos = nowNanos
        elapsedMs = (elapsedMs + dtMs).coerceAtMost(clampedDurationMs)
        val t = (elapsedMs / clampedDurationMs).coerceIn(0f, 1f)
        onUpdate(from + span * t)
      }
    }
  }
  onUpdate(to)
}

@Composable
private fun SecretPinSetupContent(
  isBusy: Boolean,
  isGuestMode: Boolean,
  onSavePin: (String) -> Unit,
  onSignOut: () -> Unit,
) {
  var pin by remember { mutableStateOf("") }
  var confirmPin by remember { mutableStateOf("") }
  var showPins by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  Column(
    modifier = Modifier
      .widthIn(max = 560.dp)
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Secret Console PIN", style = MaterialTheme.typography.headlineSmall)
      IconButton(onClick = onSignOut) {
        Icon(
          Icons.AutoMirrored.Filled.Logout,
          contentDescription = if (isGuestMode) "Exit test mode" else "Sign out",
        )
      }
    }

    if (isGuestMode) {
      LocalTestModeBanner(onSignInClick = onSignOut)
    }

    Card(
      shape = RoundedCornerShape(32.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      modifier = Modifier
        .fillMaxWidth()
        .border(3.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(32.dp)),
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(64.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.Lock,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(32.dp),
            )
          }
        }

        Text(
          text = "Set Your Secret Reset PIN",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "Choose a ${ResetPinCrypto.MIN_PIN_LENGTH}-${ResetPinCrypto.MAX_PIN_LENGTH} digit PIN you will remember. Only someone with this PIN can reset your pet later.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )

        OutlinedTextField(
          value = pin,
          onValueChange = { raw ->
            pin = raw.filter { it.isDigit() }.take(ResetPinCrypto.MAX_PIN_LENGTH)
            errorText = null
          },
          label = { Text("Secret PIN (${ResetPinCrypto.MIN_PIN_LENGTH}-${ResetPinCrypto.MAX_PIN_LENGTH} digits)") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          visualTransformation = if (showPins) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            IconButton(onClick = { showPins = !showPins }) {
              Icon(
                imageVector = if (showPins) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                contentDescription = if (showPins) "Hide PIN" else "Show PIN",
              )
            }
          },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("setup_pin_input"),
        )

        OutlinedTextField(
          value = confirmPin,
          onValueChange = { raw ->
            confirmPin = raw.filter { it.isDigit() }.take(ResetPinCrypto.MAX_PIN_LENGTH)
            errorText = null
          },
          label = { Text("Confirm Secret PIN") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          visualTransformation = if (showPins) VisualTransformation.None else PasswordVisualTransformation(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("setup_pin_confirm_input"),
        )

        val currentError = errorText
        if (currentError != null) {
          Text(
            text = currentError,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.fillMaxWidth(),
          )
        }

        Button(
          onClick = {
            val validationError = ResetPinCrypto.validateNewPin(pin, confirmPin)
            if (validationError != null) {
              errorText = validationError
            } else {
              onSavePin(pin.trim())
            }
          },
          enabled = !isBusy,
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("save_pin_button"),
        ) {
          Text(if (isBusy) "Saving PIN..." else "Save Secret PIN")
        }
      }
    }
  }
}

@Composable
private fun HatchOnboardingContent(
  ownedSpecies: Set<PetSpecies>,
  slotNumber: Int,
  canCancel: Boolean,
  isBusy: Boolean,
  isGuestMode: Boolean,
  onHatch: (String, PetSpecies) -> Unit,
  onCancel: () -> Unit,
  onSignOut: () -> Unit,
) {
  BackHandler(enabled = canCancel) { onCancel() }

  val haptic = LocalHapticFeedback.current
  val speciesList = remember { PetSpecies.entries }
  val availableSpecies = remember(ownedSpecies) { speciesList.filter { it !in ownedSpecies } }
  val totalOptions = speciesList.size + 1 // 16 species + Random
  val defaultIndex = remember(ownedSpecies) {
    speciesList.indexOfFirst { it !in ownedSpecies }.coerceAtLeast(0)
  }
  var selectedOptionIndex by remember(ownedSpecies) { mutableIntStateOf(defaultIndex) }
  var petName by remember(slotNumber) {
    mutableStateOf(
      when (slotNumber) {
        2 -> "Pip"
        3 -> "Pebble"
        else -> "Mochi"
      }
    )
  }

  val currentSpecies = speciesList.getOrNull(selectedOptionIndex)
  val isRandom = currentSpecies == null
  val isAlreadyOwned = currentSpecies != null && currentSpecies in ownedSpecies

  var previewWalk by remember(currentSpecies) { mutableFloatStateOf(0.5f) }
  var previewWalkingRight by remember(currentSpecies) { mutableStateOf(true) }

  LaunchedEffect(currentSpecies) {
    if (currentSpecies != null) {
      val dur = speciesWalkDurationMillis(currentSpecies)
      var current = previewWalk.coerceIn(0f, 1f)
      while (true) {
        previewWalkingRight = true
        val firstDur = ((1f - current).coerceIn(0f, 1f) * dur).roundToInt()
        if (firstDur > 0) {
          animateLinearValue(from = current, to = 1f, durationMillis = firstDur) { previewWalk = it }
        } else {
          previewWalk = 1f
        }
        current = 1f
        delay(280L)
        previewWalkingRight = false
        animateLinearValue(from = 1f, to = 0f, durationMillis = dur) { previewWalk = it }
        current = 0f
        delay(280L)
      }
    }
  }

  val stepLeft: () -> Unit = {
    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    selectedOptionIndex = (selectedOptionIndex - 1 + totalOptions) % totalOptions
  }
  val stepRight: () -> Unit = {
    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    selectedOptionIndex = (selectedOptionIndex + 1) % totalOptions
  }
  val confirmAdopt: () -> Unit = {
    if (!isBusy && petName.trim().isNotEmpty() && !isAlreadyOwned && availableSpecies.isNotEmpty()) {
      haptic.performHapticFeedback(HapticFeedbackType.LongPress)
      val resolvedSpecies = currentSpecies ?: availableSpecies.random()
      onHatch(petName, resolvedSpecies)
    }
  }

  Column(
    modifier = Modifier
      .widthIn(max = 560.dp)
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        if (canCancel) {
          IconButton(
            onClick = onCancel,
            modifier = Modifier.testTag("cancel_adopt_button"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to pets")
          }
        }
        Column {
          Text(
            text = if (canCancel) "Adopt Pet (Slot $slotNumber/${PetSnapshot.MAX_PET_SLOTS})" else "Choose Your PocketPal",
            style = MaterialTheme.typography.headlineSmall,
          )
          if (ownedSpecies.isNotEmpty()) {
            Text(
              text = "Pick a different species than your current pets",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      IconButton(onClick = onSignOut) {
        Icon(
          Icons.AutoMirrored.Filled.Logout,
          contentDescription = if (isGuestMode) "Exit test mode" else "Sign out",
        )
      }
    }

    if (isGuestMode) {
      LocalTestModeBanner(onSignInClick = onSignOut)
    }

    Card(
      shape = RoundedCornerShape(32.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      modifier = Modifier
        .fillMaxWidth()
        .border(3.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(32.dp)),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // LCD Console Viewport showing 1 Baby pet at a time (or Random)
        val defaultTheme = remember { RoomThemeCatalog.themes.first() }
        BoxWithConstraints(
          modifier = Modifier
            .fillMaxWidth()
            .height(236.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(defaultTheme.lcdBgHex))
            .border(2.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            .testTag("species_chooser_lcd"),
        ) {
          val density = LocalDensity.current
          Image(
            painter = painterResource(id = R.drawable.img_cozy_habitat),
            contentDescription = null,
            modifier = Modifier
              .fillMaxSize()
              .alpha(0.20f),
            contentScale = ContentScale.Crop,
          )
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .align(Alignment.BottomCenter)
              .background(Color(defaultTheme.lcdFloorHex).copy(alpha = 0.85f)),
          )

          Row(
            modifier = Modifier
              .align(Alignment.TopCenter)
              .padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            ) {
              val label = if (currentSpecies == null) {
                "$totalOptions/$totalOptions • Random Surprise"
              } else {
                "${selectedOptionIndex + 1}/$totalOptions • ${currentSpecies.displayName}"
              }
              Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
              )
            }
            if (isAlreadyOwned) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.errorContainer,
              ) {
                Text(
                  text = "Owned",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
          }

          if (isRandom) {
            Column(
              modifier = Modifier.align(Alignment.Center),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              PixelRandomEggBadge(
                modifier = Modifier
                  .size(108.dp)
                  .testTag("species_preview_random"),
              )
              Text(
                text = "Picks one of the ${availableSpecies.size} unowned pets",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          } else {
            val previewSnapshot = remember(currentSpecies) {
              PetSnapshot(
                name = petName.ifBlank { "Mochi" },
                species = currentSpecies,
                speciesPalette = currentSpecies.defaultPalette,
                stage = EvolutionStage.BABY,
              )
            }
            val spriteSize = 120.dp
            val spritePx = with(density) { spriteSize.toPx() }
            val usableWidthPx = with(density) { (maxWidth - 28.dp).toPx() }
            val travelPx = (usableWidthPx - spritePx).coerceAtLeast(0f)

            PixelPetSprite(
              snapshot = previewSnapshot,
              flipHorizontal = !previewWalkingRight,
              frameDurationMillis = speciesFrameDurationMillis(currentSpecies),
              modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 14.dp, bottom = 18.dp)
                .offset {
                  val wf = previewWalk
                  IntOffset(
                    x = (travelPx * wf).roundToInt(),
                    y = speciesYOffsetPx(currentSpecies, wf, density.density).roundToInt(),
                  )
                }
                .size(spriteSize)
                .alpha(if (isAlreadyOwned) 0.55f else 1f)
                .testTag("species_preview_${currentSpecies.name}"),
            )
          }

          IconButton(
            onClick = stepLeft,
            modifier = Modifier
              .align(Alignment.CenterStart)
              .padding(start = 2.dp)
              .minimumInteractiveComponentSize()
              .testTag("chooser_arrow_left"),
          ) {
            Icon(
              Icons.Filled.ChevronLeft,
              contentDescription = "Previous pet",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          IconButton(
            onClick = stepRight,
            modifier = Modifier
              .align(Alignment.CenterEnd)
              .padding(end = 2.dp)
              .minimumInteractiveComponentSize()
              .testTag("chooser_arrow_right"),
          ) {
            Icon(
              Icons.Filled.ChevronRight,
              contentDescription = "Next pet",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        OutlinedTextField(
          value = petName,
          onValueChange = { if (it.length <= 20) petName = it },
          label = { Text("Pet Name (1-20 chars)") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("pet_name_input"),
        )

        // Classic 4 Handheld Buttons: Back, Left, Right, Enter
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HandheldButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            label = if (canCancel) "Cancel" else "Back",
            isPrimary = false,
            onClick = { if (canCancel) onCancel() else selectedOptionIndex = defaultIndex },
            modifier = Modifier.weight(1f).testTag("chooser_btn_back"),
          )
          HandheldButton(
            icon = Icons.Filled.ChevronLeft,
            label = "Left",
            isPrimary = false,
            onClick = stepLeft,
            modifier = Modifier.weight(1f).testTag("chooser_btn_left"),
          )
          HandheldButton(
            icon = Icons.Filled.ChevronRight,
            label = "Right",
            isPrimary = false,
            onClick = stepRight,
            modifier = Modifier.weight(1f).testTag("chooser_btn_right"),
          )
          HandheldButton(
            icon = Icons.Filled.CheckCircle,
            label = when {
              isBusy -> "..."
              isAlreadyOwned -> "Owned"
              else -> "Enter"
            },
            isPrimary = true,
            onClick = confirmAdopt,
            modifier = Modifier.weight(1f).testTag("hatch_button"),
          )
        }
      }
    }
  }
}

@Composable
private fun ActiveTamagotchiHabitat(
  snapshot: PetSnapshot,
  activePetProfile: PetProfile,
  pets: List<PetProfile>,
  activeSlotId: String,
  hasResetPin: Boolean?,
  dailyCheckInReward: DailyCheckInReward?,
  sitterExpiredPetName: String?,
  miniGameQuotaStatus: MiniGameQuotaStatus,
  economy: EconomyState,
  adClaimsRemaining: Int,
  activePetRequest: PetRequest?,
  notificationsEnabled: Boolean,
  eggStartMillis: Long,
  timeOffsetMillis: Long,
  effectiveNowMillis: Long,
  bakedOffsetMillis: Long,
  birthOffsetMillisMap: Map<String, Long>,
  actionBounce: Boolean,
  floatingPopup: String?,
  isBusy: Boolean,
  isGuestMode: Boolean,
  onSelectPetSlot: (String) -> Unit,
  onStartAdoptSlot: (String?) -> Unit,
  onToggleNotifications: () -> Unit,
  onDismissDailyCheckIn: () -> Unit,
  onDismissSitterExpired: () -> Unit,
  onHireSitter: (SitterHireMethod) -> Unit,
  onShowMessage: (String) -> Unit,
  onAdvanceTime: (Long) -> Unit,
  onResetTimeOffset: () -> Unit,
  onSetSickForTesting: (Boolean) -> Unit,
  onTriggerTestRequest: () -> Unit,
  onSaveResetPin: (String, () -> Unit) -> Unit,
  onResetPetWithPin: (String, (String?) -> Unit) -> Unit,
  onCompleteEggHatch: () -> Unit,
  onCareAction: (PetCareAction, Boolean) -> Unit,
  onFeedFood: (FoodItem) -> Unit,
  onMiniGameReward: (String, Int, MiniGameEngine, Int, Boolean) -> Unit,
  onOpenShop: () -> Unit,
  onOpenGoals: () -> Unit,
  onOpenAlbum: () -> Unit,
  onRetirePet: (PetProfile, Boolean, () -> Unit) -> Unit,
  onRenamePet: (String) -> Unit,
  onSignOut: () -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  val rewardedAdController = rememberRewardedAdController()
  val roomTheme = remember(snapshot.equippedThemeId) {
    RoomThemeCatalog.findById(snapshot.equippedThemeId)
  }
  var showRenameDialog by remember { mutableStateOf(false) }
  var showResetDialog by remember { mutableStateOf(false) }
  var showSitterDialog by remember { mutableStateOf(false) }
  var showRetireDialog by remember { mutableStateOf(false) }
  var showTimeTravelDialog by remember { mutableStateOf(false) }
  val cheatDetector = remember { DevClockCheatDetector() }

  LaunchedEffect(showSitterDialog) {
    if (showSitterDialog) {
      rewardedAdController.preload()
    }
  }

  // Egg waiting (10s) -> hatching animation (5s) -> mini explosion (1.2s) -> baby hatched
  val currentIsBusy by rememberUpdatedState(isBusy)
  val currentOnCompleteEggHatch by rememberUpdatedState(onCompleteEggHatch)
  val currentTimeOffsetMillis by rememberUpdatedState(timeOffsetMillis)
  var eggClockMillis by remember(snapshot.stage, eggStartMillis, timeOffsetMillis) {
    mutableLongStateOf(System.currentTimeMillis() + timeOffsetMillis)
  }
  var fallbackEggStartMillis by remember(snapshot.stage) {
    mutableLongStateOf(
      if (snapshot.createdAtMillis > 0L) snapshot.createdAtMillis else System.currentTimeMillis()
    )
  }
  var lastHatchAttemptMillis by remember(snapshot.stage) { mutableLongStateOf(0L) }

  LaunchedEffect(snapshot.stage, eggStartMillis) {
    if (snapshot.stage == EvolutionStage.EGG) {
      while (true) {
        val now = System.currentTimeMillis() + currentTimeOffsetMillis
        eggClockMillis = now
        val baseline = if (eggStartMillis > 0L) eggStartMillis else fallbackEggStartMillis
        val elapsed = (now - baseline).coerceAtLeast(0L)
        if (elapsed >= PetSnapshot.EGG_TOTAL_HATCH_MILLIS &&
          !currentIsBusy &&
          (now - lastHatchAttemptMillis) >= 2_500L
        ) {
          lastHatchAttemptMillis = now
          currentOnCompleteEggHatch()
        }
        delay(80L)
      }
    }
  }

  val eggBaselineMillis = if (eggStartMillis > 0L) eggStartMillis else fallbackEggStartMillis
  val eggElapsedMillis = if (snapshot.stage == EvolutionStage.EGG) {
    (eggClockMillis - eggBaselineMillis).coerceAtLeast(0L)
  } else 0L
  val isEggHatchingAnim = snapshot.stage == EvolutionStage.EGG &&
    eggElapsedMillis >= PetSnapshot.EGG_WAIT_MILLIS &&
    eggElapsedMillis < PetSnapshot.EGG_WAIT_MILLIS + PetSnapshot.EGG_HATCH_ANIM_MILLIS
  val isEggExplosion = snapshot.stage == EvolutionStage.EGG &&
    eggElapsedMillis >= PetSnapshot.EGG_WAIT_MILLIS + PetSnapshot.EGG_HATCH_ANIM_MILLIS
  val eggHatchPhaseProgress = if (isEggHatchingAnim) {
    ((eggElapsedMillis - PetSnapshot.EGG_WAIT_MILLIS).toFloat() / PetSnapshot.EGG_HATCH_ANIM_MILLIS.toFloat())
      .coerceIn(0f, 1f)
  } else 0f
  val eggExplosionProgress = if (isEggExplosion) {
    ((eggElapsedMillis - (PetSnapshot.EGG_WAIT_MILLIS + PetSnapshot.EGG_HATCH_ANIM_MILLIS)).toFloat() /
      PetSnapshot.EGG_EXPLOSION_MILLIS.toFloat()).coerceIn(0f, 1f)
  } else 0f

  // Tamagotchi handheld cursor (0..9 across the 10 active icons)
  val usableSelections = remember { TamagotchiSelection.orderedUsable }
  var selectedIconIndex by remember { mutableIntStateOf(0) }
  var lcdMode by remember { mutableStateOf<LcdMode>(LcdMode.Idle) }

  LaunchedEffect(activeSlotId, snapshot.species) {
    lcdMode = LcdMode.Idle
  }

  LaunchedEffect(lcdMode) {
    if (lcdMode is LcdMode.ActiveMiniGame) {
      rewardedAdController.preload()
    }
  }

  // Idle walking animation across the LCD floor
  var walkFraction by remember(activeSlotId, snapshot.species) { mutableFloatStateOf(0.5f) }
  var walkingRight by remember(activeSlotId, snapshot.species) { mutableStateOf(true) }

  // In-LCD mini-game hardware controls
  var snackBasketX by remember { mutableFloatStateOf(0.5f) }
  var hopTrigger by remember { mutableIntStateOf(0) }
  var miniGameCellIndex by remember { mutableIntStateOf(0) }
  var miniGameActionTrigger by remember { mutableIntStateOf(0) }

  // Universal circle sprite eating/activity/no/mop/syringe animation states
  var animMouthOpen by remember { mutableStateOf(false) }
  var animBitesTaken by remember { mutableIntStateOf(0) }
  var animLookRight by remember { mutableStateOf(false) }
  var animSyringeStep by remember { mutableIntStateOf(0) }
  var mopProgress by remember { mutableFloatStateOf(0f) }
  var mopWiped by remember { mutableStateOf(false) }
  var cleanSessionAwardedHappiness by remember(activeSlotId) { mutableStateOf(false) }
  var lastHealthAnimVirtualMillis by remember(activeSlotId) { mutableLongStateOf(0L) }
  var useFastHealthAnim by remember(activeSlotId) { mutableStateOf(false) }

  LaunchedEffect(snapshot.poopCount, activeSlotId) {
    if (snapshot.poopCount <= 0) {
      cleanSessionAwardedHappiness = false
    }
  }

  val isAnimating = lcdMode is LcdMode.ActivityAnimation ||
    lcdMode is LcdMode.CleanPoopAnimation ||
    lcdMode is LcdMode.HealthSyringeAnimation ||
    lcdMode is LcdMode.NoAnimation

  val shouldWalkIdle = lcdMode is LcdMode.Idle &&
    !snapshot.sleeping &&
    snapshot.stage != EvolutionStage.EGG

  LaunchedEffect(shouldWalkIdle, snapshot.species, activeSlotId, snapshot.sick) {
    if (shouldWalkIdle) {
      val baseDuration = speciesWalkDurationMillis(snapshot.species)
      val minBound = if (snapshot.sick) 0.28f else 0f
      val maxBound = if (snapshot.sick) 0.72f else 1f
      val duration = if (snapshot.sick) (baseDuration * 2.1f).roundToInt() else baseDuration
      val pauseMs = if (snapshot.sick) 760L else 320L
      val span = (maxBound - minBound).coerceAtLeast(0.01f)
      var current = walkFraction.coerceIn(minBound, maxBound)
      walkFraction = current
      while (true) {
        if (walkingRight) {
          val rightDur = (((maxBound - current).coerceIn(0f, span) / span) * duration).roundToInt()
          if (rightDur > 0) {
            animateLinearValue(from = current, to = maxBound, durationMillis = rightDur) { walkFraction = it }
          } else {
            walkFraction = maxBound
          }
          current = maxBound
          delay(pauseMs)
          walkingRight = false
        } else {
          val leftDur = (((current - minBound).coerceIn(0f, span) / span) * duration).roundToInt()
          if (leftDur > 0) {
            animateLinearValue(from = current, to = minBound, durationMillis = leftDur) { walkFraction = it }
          } else {
            walkFraction = minBound
          }
          current = minBound
          delay(pauseMs)
          walkingRight = true
        }
      }
    }
  }

  // System Back reverses LCD submenus / mini-games / stats when open
  BackHandler(enabled = lcdMode !is LcdMode.Idle) {
    lcdMode = when (val m = lcdMode) {
      is LcdMode.FoodItemMenu -> LcdMode.FoodCategoryMenu(
        focusedIndex = if (m.category == FoodCategory.SNACKS) 0 else 1
      )
      is LcdMode.ActiveMiniGame -> LcdMode.GameMenu(focusedIndex = m.gameIndex)
      else -> LcdMode.Idle
    }
  }

  // Run active LCD animations (4-bite eating/activity, mop poop sweep, 4-step syringe, 2x No shake)
  LaunchedEffect(lcdMode) {
    when (val mode = lcdMode) {
      is LcdMode.ActivityAnimation -> {
        animBitesTaken = 0
        animMouthOpen = false
        for (bite in 0 until 4) {
          animMouthOpen = true
          delay(280L)
          animMouthOpen = false
          if (mode.isEating) {
            animBitesTaken = bite + 1
          }
          delay(260L)
        }
        if (mode.isEating && mode.foodItem != null) {
          onFeedFood(mode.foodItem)
        } else if (mode.careAction != null) {
          onCareAction(mode.careAction, true)
        }
        lcdMode = LcdMode.Idle
      }

      LcdMode.CleanPoopAnimation -> {
        mopWiped = false
        mopProgress = 0f
        animateLinearValue(from = 0f, to = 0.55f, durationMillis = BalanceConfig.CLEAN_ANIM_SWEEP_IN_MS) { mopProgress = it }
        mopWiped = true
        animateLinearValue(from = 0.55f, to = 1f, durationMillis = BalanceConfig.CLEAN_ANIM_SWEEP_OUT_MS) { mopProgress = it }
        delay(BalanceConfig.CLEAN_ANIM_FINISH_DELAY_MS)
        val awardHappiness = !cleanSessionAwardedHappiness
        cleanSessionAwardedHappiness = true
        onCareAction(PetCareAction.CLEAN, awardHappiness)
        lcdMode = LcdMode.Idle
      }

      LcdMode.HealthSyringeAnimation -> {
        val introMs = if (useFastHealthAnim) BalanceConfig.HEALTH_ANIM_INTRO_FAST_MS else BalanceConfig.HEALTH_ANIM_INTRO_NORMAL_MS
        val stepMs = if (useFastHealthAnim) BalanceConfig.HEALTH_ANIM_STEP_FAST_MS else BalanceConfig.HEALTH_ANIM_STEP_NORMAL_MS
        val outroMs = if (useFastHealthAnim) BalanceConfig.HEALTH_ANIM_OUTRO_FAST_MS else BalanceConfig.HEALTH_ANIM_OUTRO_NORMAL_MS
        animSyringeStep = 0
        delay(introMs)
        for (step in 1..4) {
          animSyringeStep = step
          delay(stepMs)
        }
        delay(outroMs)
        onCareAction(PetCareAction.HEALTH, true)
        lcdMode = LcdMode.Idle
      }

      LcdMode.NoAnimation -> {
        repeat(2) {
          animLookRight = false
          delay(240L)
          animLookRight = true
          delay(240L)
        }
        lcdMode = LcdMode.Idle
      }

      else -> Unit
    }
  }

  val activateSelection: (TamagotchiSelection) -> Unit = { sel ->
    selectedIconIndex = usableSelections.indexOf(sel).coerceAtLeast(0)
    if (!isAnimating) {
      val refusal = snapshot.needRefusalReason(sel, activePetRequest, effectiveNowMillis)
      if (refusal != null) {
        lcdMode = LcdMode.NoAnimation
      } else {
        when (sel) {
          TamagotchiSelection.FEEDING -> lcdMode = LcdMode.FoodCategoryMenu(focusedIndex = 0)
          TamagotchiSelection.LIGHT -> {
            lcdMode = LcdMode.Idle
            onCareAction(if (snapshot.sleeping) PetCareAction.WAKE else PetCareAction.SLEEP, true)
          }
          TamagotchiSelection.PLAYING -> lcdMode = LcdMode.GameMenu(focusedIndex = 0)
          TamagotchiSelection.EDUCATION -> lcdMode = LcdMode.ActivityAnimation(
            propId = "book",
            isEating = false,
            careAction = PetCareAction.EDUCATION,
          )
          TamagotchiSelection.MUSIC -> lcdMode = LcdMode.ActivityAnimation(
            propId = "music_note",
            isEating = false,
            careAction = PetCareAction.MUSIC,
          )
          TamagotchiSelection.HEALTH -> {
            val nowVirtual = System.currentTimeMillis() + currentTimeOffsetMillis
            useFastHealthAnim = lastHealthAnimVirtualMillis > 0L &&
              (nowVirtual - lastHealthAnimVirtualMillis) in 0L..BalanceConfig.HEALTH_REPEAT_WINDOW_MILLIS
            lastHealthAnimVirtualMillis = nowVirtual
            lcdMode = LcdMode.HealthSyringeAnimation
          }
          TamagotchiSelection.CLEANUP -> lcdMode = LcdMode.CleanPoopAnimation
          TamagotchiSelection.STATS -> lcdMode = LcdMode.StatsViewer(page = 0)
          TamagotchiSelection.SHOP -> onOpenShop()
          TamagotchiSelection.SITTER -> showSitterDialog = true
        }
      }
    }
  }

  val startEatingFood: (FoodItem) -> Unit = { food ->
    if (!isAnimating) {
      val matchesActiveRequest = PetRequestEngine.matchesFood(activePetRequest, food, effectiveNowMillis)
      when {
        snapshot.hunger >= 90 && !matchesActiveRequest -> lcdMode = LcdMode.NoAnimation
        snapshot.coins < food.priceCoins -> {
          val diff = food.priceCoins - snapshot.coins
          onShowMessage("Need $diff more coin${if (diff == 1) "" else "s"} for ${food.name}! Try the free option.")
          lcdMode = LcdMode.NoAnimation
        }
        else -> {
          lcdMode = LcdMode.ActivityAnimation(
            propId = food.id,
            isEating = true,
            foodItem = food,
          )
        }
      }
    }
  }

  val startMiniGame: (Int, PetMiniGameSpec) -> Unit = { idx, spec ->
    snackBasketX = 0.5f
    hopTrigger = 0
    miniGameCellIndex = 0
    miniGameActionTrigger = 0
    lcdMode = LcdMode.ActiveMiniGame(gameIndex = idx, spec = spec)
  }

  val handleBackButton: () -> Unit = {
    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    lcdMode = when (val mode = lcdMode) {
      is LcdMode.FoodItemMenu -> LcdMode.FoodCategoryMenu(
        focusedIndex = if (mode.category == FoodCategory.SNACKS) 0 else 1
      )
      is LcdMode.ActiveMiniGame -> LcdMode.GameMenu(focusedIndex = mode.gameIndex)
      else -> LcdMode.Idle
    }
  }

  val handleLeftButton: () -> Unit = {
    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    when (val mode = lcdMode) {
      LcdMode.Idle -> {
        selectedIconIndex = (selectedIconIndex - 1 + usableSelections.size) % usableSelections.size
      }
      is LcdMode.FoodCategoryMenu -> {
        val count = FoodCategory.entries.size
        lcdMode = mode.copy(focusedIndex = (mode.focusedIndex - 1 + count) % count)
      }
      is LcdMode.FoodItemMenu -> {
        val count = FoodCatalog.forCategory(mode.category).size
        lcdMode = mode.copy(focusedIndex = (mode.focusedIndex - 1 + count) % count)
      }
      is LcdMode.GameMenu -> {
        lcdMode = mode.copy(focusedIndex = (mode.focusedIndex - 1 + 2) % 2)
      }
      is LcdMode.ActiveMiniGame -> when (mode.spec.engine) {
        MiniGameEngine.CATCHER -> snackBasketX = (snackBasketX - 0.14f).coerceIn(0.12f, 0.88f)
        MiniGameEngine.TIMING_HOP -> hopTrigger++
        MiniGameEngine.SPOT_TAP -> miniGameCellIndex = (miniGameCellIndex - 1 + 9) % 9
        MiniGameEngine.MEMORY_MATCH -> miniGameCellIndex = (miniGameCellIndex - 1 + 12) % 12
      }
      is LcdMode.StatsViewer -> {
        lcdMode = mode.copy(page = (mode.page - 1 + 4) % 4)
      }
      else -> Unit
    }
  }

  val handleRightButton: () -> Unit = {
    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    when (val mode = lcdMode) {
      LcdMode.Idle -> {
        selectedIconIndex = (selectedIconIndex + 1) % usableSelections.size
      }
      is LcdMode.FoodCategoryMenu -> {
        val count = FoodCategory.entries.size
        lcdMode = mode.copy(focusedIndex = (mode.focusedIndex + 1) % count)
      }
      is LcdMode.FoodItemMenu -> {
        val count = FoodCatalog.forCategory(mode.category).size
        lcdMode = mode.copy(focusedIndex = (mode.focusedIndex + 1) % count)
      }
      is LcdMode.GameMenu -> {
        lcdMode = mode.copy(focusedIndex = (mode.focusedIndex + 1) % 2)
      }
      is LcdMode.ActiveMiniGame -> when (mode.spec.engine) {
        MiniGameEngine.CATCHER -> snackBasketX = (snackBasketX + 0.14f).coerceIn(0.12f, 0.88f)
        MiniGameEngine.TIMING_HOP -> hopTrigger++
        MiniGameEngine.SPOT_TAP -> miniGameCellIndex = (miniGameCellIndex + 1) % 9
        MiniGameEngine.MEMORY_MATCH -> miniGameCellIndex = (miniGameCellIndex + 1) % 12
      }
      is LcdMode.StatsViewer -> {
        lcdMode = mode.copy(page = (mode.page + 1) % 4)
      }
      else -> Unit
    }
  }

  val handleEnterButton: () -> Unit = {
    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    if (sitterExpiredPetName != null) {
      onDismissSitterExpired()
    } else if (dailyCheckInReward != null) {
      onDismissDailyCheckIn()
    } else when (val mode = lcdMode) {
      LcdMode.Idle -> {
        activateSelection(usableSelections[selectedIconIndex])
      }
      is LcdMode.FoodCategoryMenu -> {
        val cat = FoodCategory.entries[mode.focusedIndex]
        lcdMode = LcdMode.FoodItemMenu(category = cat, focusedIndex = 0)
      }
      is LcdMode.FoodItemMenu -> {
        val items = FoodCatalog.forCategory(mode.category)
        val food = items.getOrNull(mode.focusedIndex)
        if (food != null) startEatingFood(food)
      }
      is LcdMode.GameMenu -> {
        val games = PetMiniGameCatalog.gamesFor(snapshot.species)
        val idx = mode.focusedIndex.coerceIn(0, games.lastIndex)
        startMiniGame(idx, games[idx])
      }
      is LcdMode.ActiveMiniGame -> {
        miniGameActionTrigger++
      }
      is LcdMode.StatsViewer -> {
        lcdMode = mode.copy(page = (mode.page + 1) % 4)
      }
      else -> Unit
    }
  }

  val ageYears = remember(snapshot.createdAtMillis, effectiveNowMillis) {
    snapshot.ageYears(effectiveNowMillis)
  }
  val ageLabel = if (ageYears == 1) "1 yr" else "$ageYears yrs"

  Column(
    modifier = Modifier
      .widthIn(max = 600.dp)
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Top Header Bar
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = snapshot.name,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
        )
        IconButton(
          onClick = { showRenameDialog = true },
          modifier = Modifier.size(38.dp).testTag("rename_pet_button"),
        ) {
          Icon(Icons.Filled.Edit, contentDescription = "Rename pet", modifier = Modifier.size(18.dp))
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.tertiaryContainer,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              Icons.Filled.MonetizationOn,
              contentDescription = "Coins",
              tint = MaterialTheme.colorScheme.tertiary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "${snapshot.coins}",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
          }
        }
        IconButton(
          onClick = onToggleNotifications,
          modifier = Modifier.testTag("notifications_toggle_button"),
        ) {
          Icon(
            imageVector = if (notificationsEnabled) {
              Icons.Filled.NotificationsActive
            } else {
              Icons.Filled.NotificationsOff
            },
            contentDescription = if (notificationsEnabled) "Disable care alerts" else "Enable care alerts",
            tint = if (notificationsEnabled) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
          )
        }
        IconButton(
          onClick = { showResetDialog = true },
          modifier = Modifier.testTag("reset_pet_button"),
        ) {
          Icon(
            Icons.Filled.RestartAlt,
            contentDescription = "Reset pet",
          )
        }
        IconButton(
          onClick = onSignOut,
          modifier = Modifier.testTag("sign_out_button"),
        ) {
          Icon(
            Icons.AutoMirrored.Filled.Logout,
            contentDescription = if (isGuestMode) "Exit test mode" else "Sign out",
          )
        }
      }
    }

    if (isGuestMode) {
      LocalTestModeBanner(onSignInClick = onSignOut)
    }

    // 3-Pet Slot Roster Bar (Raise up to 3 different pets at once)
    PetSlotsBar(
      pets = pets,
      activeSlotId = activeSlotId,
      effectiveNowMillis = effectiveNowMillis,
      bakedOffsetMillis = bakedOffsetMillis,
      birthOffsetMillisMap = birthOffsetMillisMap,
      onSelectSlot = onSelectPetSlot,
      onAdoptSlot = { slotId -> onStartAdoptSlot(slotId) },
    )

    // Quick Economy & Collection Row: Goals, Album, and Retire (Adult only)
    val claimableGoalsCount = remember(economy.goals) {
      economy.goals.dailyGoals.count { it.canClaim } +
        (if (economy.goals.weeklyGoal?.canClaim == true) 1 else 0)
    }
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("economy_quick_bar"),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      FilledTonalButton(
        onClick = onOpenGoals,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .testTag("habitat_goals_button"),
      ) {
        Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(6.dp))
        Text(
          text = if (claimableGoalsCount > 0) "Goals ($claimableGoalsCount!)" else "Goals",
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
        )
      }
      FilledTonalButton(
        onClick = onOpenAlbum,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .testTag("habitat_album_button"),
      ) {
        Icon(Icons.Filled.CollectionsBookmark, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(6.dp))
        Text("Album", style = MaterialTheme.typography.labelLarge, maxLines = 1)
      }
      if (snapshot.stage == EvolutionStage.ADULT) {
        OutlinedButton(
          onClick = { showRetireDialog = true },
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          modifier = Modifier
            .height(48.dp)
            .testTag("retire_pet_button"),
        ) {
          Text("Retire", style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
      }
    }

    // Classic Handheld Tamagotchi Device Shell
    Card(
      shape = RoundedCornerShape(32.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      modifier = Modifier
        .fillMaxWidth()
        .border(3.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(32.dp)),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Top 5 Selection Icons: Feeding, Light, Playing, Education, Music
        TamagotchiIconRow(
          items = TamagotchiSelection.topSlots,
          selectedSelection = usableSelections[selectedIconIndex],
          sleeping = snapshot.sleeping,
          onIconClick = activateSelection,
        )

        // Central LCD Screen
        TamagotchiLcdViewport(
          snapshot = snapshot,
          roomTheme = roomTheme,
          ageLabel = ageLabel,
          effectiveNowMillis = effectiveNowMillis,
          lcdMode = lcdMode,
          dailyCheckInReward = dailyCheckInReward,
          sitterExpiredPetName = sitterExpiredPetName,
          miniGameQuotaStatus = miniGameQuotaStatus,
          activePetRequest = activePetRequest,
          adReady = rewardedAdController.isReady,
          adClaimsRemaining = adClaimsRemaining,
          actionBounce = actionBounce,
          floatingPopup = floatingPopup,
          walkFractionProvider = { walkFraction },
          walkingRight = walkingRight,
          isEggHatchingAnim = isEggHatchingAnim,
          isEggExplosion = isEggExplosion,
          eggHatchPhaseProgress = eggHatchPhaseProgress,
          eggExplosionProgress = eggExplosionProgress,
          eggClockMillis = eggClockMillis,
          snackBasketX = snackBasketX,
          hopTrigger = hopTrigger,
          miniGameCellIndex = miniGameCellIndex,
          miniGameActionTrigger = miniGameActionTrigger,
          animMouthOpen = animMouthOpen,
          animBitesTaken = animBitesTaken,
          animLookRight = animLookRight,
          animSyringeStep = animSyringeStep,
          mopProgressProvider = { mopProgress },
          mopWiped = mopWiped,
          onDismissDailyCheckIn = onDismissDailyCheckIn,
          onDismissSitterExpired = onDismissSitterExpired,
          onSelectCategory = { cat ->
            lcdMode = LcdMode.FoodItemMenu(category = cat, focusedIndex = 0)
          },
          onSelectFood = startEatingFood,
          onTapPetRequest = { req ->
            when (req.kind) {
              PetRequestKind.FOOD -> {
                selectedIconIndex = usableSelections.indexOf(TamagotchiSelection.FEEDING).coerceAtLeast(0)
                val requestedFood = FoodCatalog.findById(req.foodId)
                if (requestedFood != null) {
                  val catItems = FoodCatalog.forCategory(requestedFood.category)
                  val idx = catItems.indexOfFirst { it.id == requestedFood.id }.coerceAtLeast(0)
                  lcdMode = LcdMode.FoodItemMenu(category = requestedFood.category, focusedIndex = idx)
                } else {
                  lcdMode = LcdMode.FoodCategoryMenu(focusedIndex = 0)
                }
              }
              PetRequestKind.PLAY -> activateSelection(TamagotchiSelection.PLAYING)
              PetRequestKind.EDUCATION -> activateSelection(TamagotchiSelection.EDUCATION)
              PetRequestKind.MUSIC -> activateSelection(TamagotchiSelection.MUSIC)
            }
          },
          onOpenMiniGame = startMiniGame,
          onDragSnackBasket = { snackBasketX = it },
          onWatchAdForDouble = { onEarned ->
            rewardedAdController.show(
              onRewardEarned = onEarned,
              onUnavailable = onShowMessage,
            )
          },
          onFinishMiniGame = { gameName, coins, engine, score, doubledWithAd ->
            onMiniGameReward(gameName, coins, engine, score, doubledWithAd)
            lcdMode = LcdMode.Idle
          },
          onPrevStatsPage = {
            val current = (lcdMode as? LcdMode.StatsViewer)?.page ?: 0
            lcdMode = LcdMode.StatsViewer(page = (current - 1 + 4) % 4)
          },
          onNextStatsPage = {
            val current = (lcdMode as? LcdMode.StatsViewer)?.page ?: 0
            lcdMode = LcdMode.StatsViewer(page = (current + 1) % 4)
          },
          onCheatSwipe = { swipe ->
            if (BuildConfig.DEBUG) {
              cheatDetector.onInput(swipe)
            }
          },
        )

        // Bottom 5 Selection Icons: Health, Cleanup, Stats, Shop, Sitter
        TamagotchiIconRow(
          items = TamagotchiSelection.bottomSlots,
          selectedSelection = usableSelections[selectedIconIndex],
          sleeping = snapshot.sleeping,
          onIconClick = activateSelection,
        )

        // Classic 4 Hardware Buttons: Back, Left, Right, Enter
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HandheldButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            label = "Back",
            isPrimary = false,
            onClick = {
              if (BuildConfig.DEBUG) cheatDetector.onInput(CheatInput.BTN_BACK)
              handleBackButton()
            },
            modifier = Modifier.weight(1f).testTag("tama_btn_back"),
          )
          HandheldButton(
            icon = Icons.Filled.ChevronLeft,
            label = "Left",
            isPrimary = false,
            onClick = {
              if (BuildConfig.DEBUG) cheatDetector.onInput(CheatInput.BTN_LEFT)
              handleLeftButton()
            },
            modifier = Modifier.weight(1f).testTag("tama_btn_left"),
          )
          HandheldButton(
            icon = Icons.Filled.ChevronRight,
            label = "Right",
            isPrimary = false,
            onClick = {
              if (BuildConfig.DEBUG) cheatDetector.onInput(CheatInput.BTN_RIGHT)
              handleRightButton()
            },
            modifier = Modifier.weight(1f).testTag("tama_btn_right"),
          )
          HandheldButton(
            icon = Icons.Filled.CheckCircle,
            label = "Enter",
            isPrimary = true,
            onClick = {
              if (BuildConfig.DEBUG && cheatDetector.onInput(CheatInput.BTN_ENTER)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                lcdMode = LcdMode.Idle
                showTimeTravelDialog = true
              } else {
                handleEnterButton()
              }
            },
            modifier = Modifier.weight(1f).testTag("tama_btn_enter"),
          )
        }
      }
    }
  }

  if (BuildConfig.DEBUG && showTimeTravelDialog) {
    TimeTravelBackdoorDialog(
      snapshot = snapshot,
      ageLabel = ageLabel,
      timeOffsetMillis = timeOffsetMillis,
      onAdvanceTime = onAdvanceTime,
      onResetTimeOffset = onResetTimeOffset,
      onSetSickForTesting = onSetSickForTesting,
      onTriggerTestRequest = onTriggerTestRequest,
      onDismiss = { showTimeTravelDialog = false },
    )
  }

  if (showRenameDialog) {
    var draftName by remember(snapshot.name) { mutableStateOf(snapshot.name) }
    AlertDialog(
      onDismissRequest = { showRenameDialog = false },
      title = { Text("Rename PocketPal", style = MaterialTheme.typography.titleLarge) },
      text = {
        OutlinedTextField(
          value = draftName,
          onValueChange = { if (it.length <= 20) draftName = it },
          label = { Text("New Name") },
          singleLine = true,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onRenamePet(draftName)
            showRenameDialog = false
          },
          enabled = draftName.trim().isNotEmpty(),
        ) { Text("Save") }
      },
      dismissButton = {
        TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
      },
    )
  }

  if (showResetDialog) {
    ResetPetPinDialog(
      petName = snapshot.name,
      hasResetPin = hasResetPin == true,
      isBusy = isBusy,
      onSaveResetPin = onSaveResetPin,
      onConfirmReset = { pin, onError ->
        onResetPetWithPin(pin) { err ->
          if (err == null) {
            showResetDialog = false
          } else {
            onError(err)
          }
        }
      },
      onDismiss = { if (!isBusy) showResetDialog = false },
    )
  }

  if (showSitterDialog) {
    PetSitterDialog(
      snapshot = snapshot,
      effectiveNowMillis = effectiveNowMillis,
      adReady = rewardedAdController.isReady,
      isBusy = isBusy,
      onWatchAd = {
        rewardedAdController.show(
          onRewardEarned = {
            showSitterDialog = false
            onHireSitter(SitterHireMethod.AD)
          },
          onUnavailable = { message ->
            onShowMessage(message)
          },
        )
      },
      onPayCoins = {
        showSitterDialog = false
        onHireSitter(SitterHireMethod.COINS)
      },
      onDismiss = { showSitterDialog = false },
    )
  }

  if (showRetireDialog) {
    RetirePetDialog(
      snapshot = snapshot,
      isBusy = isBusy,
      onConfirmRetire = { keepAccessory ->
        onRetirePet(activePetProfile, keepAccessory) {
          showRetireDialog = false
        }
      },
      onDismiss = { if (!isBusy) showRetireDialog = false },
    )
  }
}

@Composable
private fun ResetPetPinDialog(
  petName: String,
  hasResetPin: Boolean,
  isBusy: Boolean,
  onSaveResetPin: (String, () -> Unit) -> Unit,
  onConfirmReset: (String, (String) -> Unit) -> Unit,
  onDismiss: () -> Unit,
) {
  var enteredPin by remember { mutableStateOf("") }
  var confirmPin by remember { mutableStateOf("") }
  var showPins by remember { mutableStateOf(false) }
  var errorText by remember(hasResetPin) { mutableStateOf<String?>(null) }

  if (hasResetPin) {
    AlertDialog(
      onDismissRequest = onDismiss,
      icon = {
        Icon(
          imageVector = Icons.Filled.Lock,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
        )
      },
      title = { Text("Reset PocketPal?", style = MaterialTheme.typography.titleLarge) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Enter your secret PIN to reset $petName and choose a new pet.",
            style = MaterialTheme.typography.bodyMedium,
          )
          OutlinedTextField(
            value = enteredPin,
            onValueChange = { raw ->
              enteredPin = raw.filter { it.isDigit() }.take(ResetPinCrypto.MAX_PIN_LENGTH)
              errorText = null
            },
            label = { Text("Secret PIN") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = if (showPins) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
              IconButton(onClick = { showPins = !showPins }) {
                Icon(
                  imageVector = if (showPins) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                  contentDescription = if (showPins) "Hide PIN" else "Show PIN",
                )
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("reset_pin_input"),
          )
          val err = errorText
          if (err != null) {
            Text(
              text = err,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (enteredPin.length < ResetPinCrypto.MIN_PIN_LENGTH) {
              errorText = "Enter your ${ResetPinCrypto.MIN_PIN_LENGTH}-${ResetPinCrypto.MAX_PIN_LENGTH} digit secret PIN."
            } else {
              onConfirmReset(enteredPin) { err -> errorText = err }
            }
          },
          enabled = !isBusy,
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
          ),
          modifier = Modifier.testTag("confirm_reset_pet_button"),
        ) {
          Text(if (isBusy) "Checking..." else "Reset Pet")
        }
      },
      dismissButton = {
        TextButton(onClick = onDismiss, enabled = !isBusy) { Text("Cancel") }
      },
    )
  } else {
    AlertDialog(
      onDismissRequest = onDismiss,
      icon = {
        Icon(
          imageVector = Icons.Filled.Lock,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      title = { Text("Set Secret PIN First", style = MaterialTheme.typography.titleLarge) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Create a ${ResetPinCrypto.MIN_PIN_LENGTH}-${ResetPinCrypto.MAX_PIN_LENGTH} digit secret PIN you will remember before resetting $petName.",
            style = MaterialTheme.typography.bodyMedium,
          )
          OutlinedTextField(
            value = enteredPin,
            onValueChange = { raw ->
              enteredPin = raw.filter { it.isDigit() }.take(ResetPinCrypto.MAX_PIN_LENGTH)
              errorText = null
            },
            label = { Text("Secret PIN (${ResetPinCrypto.MIN_PIN_LENGTH}-${ResetPinCrypto.MAX_PIN_LENGTH} digits)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = if (showPins) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
              IconButton(onClick = { showPins = !showPins }) {
                Icon(
                  imageVector = if (showPins) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                  contentDescription = if (showPins) "Hide PIN" else "Show PIN",
                )
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("dialog_setup_pin_input"),
          )
          OutlinedTextField(
            value = confirmPin,
            onValueChange = { raw ->
              confirmPin = raw.filter { it.isDigit() }.take(ResetPinCrypto.MAX_PIN_LENGTH)
              errorText = null
            },
            label = { Text("Confirm Secret PIN") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = if (showPins) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("dialog_setup_pin_confirm_input"),
          )
          val err = errorText
          if (err != null) {
            Text(
              text = err,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val validationError = ResetPinCrypto.validateNewPin(enteredPin, confirmPin)
            if (validationError != null) {
              errorText = validationError
            } else {
              onSaveResetPin(enteredPin.trim()) {
                enteredPin = ""
                confirmPin = ""
              }
            }
          },
          enabled = !isBusy,
          modifier = Modifier.testTag("dialog_save_pin_button"),
        ) {
          Text(if (isBusy) "Saving..." else "Save PIN")
        }
      },
      dismissButton = {
        TextButton(onClick = onDismiss, enabled = !isBusy) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun TamagotchiIconRow(
  items: List<TamagotchiSelection?>,
  selectedSelection: TamagotchiSelection,
  sleeping: Boolean,
  onIconClick: (TamagotchiSelection) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    items.forEach { item ->
      if (item == null) {
        Spacer(modifier = Modifier.weight(1f).height(52.dp))
      } else {
        val active = item == selectedSelection
        val tint = if (active) {
          MaterialTheme.colorScheme.onSurface
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.36f)
        }
        val bg = if (active) {
          MaterialTheme.colorScheme.primaryContainer
        } else {
          Color.Transparent
        }
        val borderColor = if (active) {
          MaterialTheme.colorScheme.onSurface
        } else {
          Color.Transparent
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = bg,
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .border(width = if (active) 2.dp else 0.dp, color = borderColor, shape = RoundedCornerShape(12.dp))
            .clickable { onIconClick(item) }
            .minimumInteractiveComponentSize()
            .testTag("tama_icon_${item.name}"),
        ) {
          Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Icon(
              imageVector = selectionIcon(item, sleeping),
              contentDescription = item.label,
              tint = tint,
              modifier = Modifier.size(22.dp),
            )
            Text(
              text = item.label,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
              color = if (active) MaterialTheme.colorScheme.onSurface else tint,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

private fun selectionIcon(selection: TamagotchiSelection, sleeping: Boolean): ImageVector = when (selection) {
  TamagotchiSelection.FEEDING -> Icons.Filled.Fastfood
  TamagotchiSelection.LIGHT -> if (sleeping) Icons.Filled.Lightbulb else Icons.Outlined.Lightbulb
  TamagotchiSelection.PLAYING -> Icons.Filled.SportsEsports
  TamagotchiSelection.EDUCATION -> Icons.Filled.School
  TamagotchiSelection.MUSIC -> Icons.Filled.MusicNote
  TamagotchiSelection.HEALTH -> Icons.Filled.MedicalServices
  TamagotchiSelection.CLEANUP -> Icons.Filled.CleaningServices
  TamagotchiSelection.STATS -> Icons.Filled.Assessment
  TamagotchiSelection.SHOP -> Icons.Filled.Storefront
  TamagotchiSelection.SITTER -> Icons.Filled.ChildCare
}

@Composable
private fun PetSlotsBar(
  pets: List<PetProfile>,
  activeSlotId: String,
  effectiveNowMillis: Long,
  bakedOffsetMillis: Long,
  birthOffsetMillisMap: Map<String, Long>,
  onSelectSlot: (String) -> Unit,
  onAdoptSlot: (String) -> Unit,
) {
  val petsBySlot = remember(pets) {
    pets.associateBy { PetLocalCache.normalizeSlotId(it.docId) }
  }
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("pet_slots_bar"),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    PetSnapshot.PET_SLOT_IDS.forEachIndexed { idx, slotId ->
      val profile = petsBySlot[slotId]
      val isActive = profile != null && slotId == activeSlotId
      val slotBirthOffset = birthOffsetMillisMap[slotId] ?: 0L
      val liveSnap = remember(profile, effectiveNowMillis, bakedOffsetMillis, slotBirthOffset) {
        profile?.let {
          StatDecayEngine.applyElapsedDecay(
            it.toSnapshot(bakedOffsetMillis, slotBirthOffset),
            effectiveNowMillis,
          )
        }
      }
      val containerColor = when {
        isActive -> MaterialTheme.colorScheme.primaryContainer
        profile != null -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
      }
      val borderColor = when {
        isActive -> MaterialTheme.colorScheme.primary
        profile != null -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
      }

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(16.dp))
          .border(width = if (isActive) 2.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(16.dp))
          .clickable {
            if (profile != null) {
              onSelectSlot(slotId)
            } else {
              onAdoptSlot(slotId)
            }
          }
          .minimumInteractiveComponentSize()
          .testTag("pet_slot_$idx"),
      ) {
        if (profile != null && liveSnap != null) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            PixelPetSprite(
              snapshot = liveSnap,
              frameDurationMillis = speciesFrameDurationMillis(liveSnap.species),
              modifier = Modifier.size(38.dp),
            )
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
              Text(
                text = liveSnap.name,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              val sitterActive = liveSnap.isSitterActive(effectiveNowMillis)
              val subLabel = when {
                liveSnap.stage == EvolutionStage.EGG -> "Egg"
                liveSnap.sick -> "Sick!"
                sitterActive -> "Sitter"
                liveSnap.poopCount > 0 -> "Mess ${liveSnap.poopCount}/${BalanceConfig.MAX_POOP_COUNT}"
                liveSnap.mood == PetMood.HUNGRY -> "Hungry"
                else -> liveSnap.stage.displayName
              }
              val subColor = when {
                liveSnap.sick || (!sitterActive && (liveSnap.poopCount > 0 || liveSnap.mood == PetMood.HUNGRY)) ->
                  MaterialTheme.colorScheme.error
                sitterActive -> MaterialTheme.colorScheme.secondary
                isActive -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
              }
              Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = subColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        } else {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = "Adopt pet in slot ${idx + 1}",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = " Adopt",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TamagotchiLcdViewport(
  snapshot: PetSnapshot,
  roomTheme: RoomTheme,
  ageLabel: String,
  effectiveNowMillis: Long,
  lcdMode: LcdMode,
  dailyCheckInReward: DailyCheckInReward?,
  sitterExpiredPetName: String?,
  miniGameQuotaStatus: MiniGameQuotaStatus,
  activePetRequest: PetRequest?,
  adReady: Boolean,
  adClaimsRemaining: Int,
  actionBounce: Boolean,
  floatingPopup: String?,
  walkFractionProvider: () -> Float,
  walkingRight: Boolean,
  isEggHatchingAnim: Boolean,
  isEggExplosion: Boolean,
  eggHatchPhaseProgress: Float,
  eggExplosionProgress: Float,
  eggClockMillis: Long,
  snackBasketX: Float,
  hopTrigger: Int,
  miniGameCellIndex: Int,
  miniGameActionTrigger: Int,
  animMouthOpen: Boolean,
  animBitesTaken: Int,
  animLookRight: Boolean,
  animSyringeStep: Int,
  mopProgressProvider: () -> Float,
  mopWiped: Boolean,
  onDismissDailyCheckIn: () -> Unit,
  onDismissSitterExpired: () -> Unit,
  onSelectCategory: (FoodCategory) -> Unit,
  onSelectFood: (FoodItem) -> Unit,
  onTapPetRequest: (PetRequest) -> Unit,
  onOpenMiniGame: (Int, PetMiniGameSpec) -> Unit,
  onDragSnackBasket: (Float) -> Unit,
  onWatchAdForDouble: (onEarned: () -> Unit) -> Unit,
  onFinishMiniGame: (String, Int, MiniGameEngine, Int, Boolean) -> Unit,
  onPrevStatsPage: () -> Unit,
  onNextStatsPage: () -> Unit,
  onCheatSwipe: (CheatInput) -> Unit,
) {
  val isLightsOffScreen = snapshot.sleeping && (lcdMode is LcdMode.Idle || lcdMode is LcdMode.NoAnimation)
  val effectiveLcdBg = if (isLightsOffScreen) Color(0xFF0D111C) else Color(roomTheme.lcdBgHex)
  val effectiveLcdFloor = if (isLightsOffScreen) Color(0xFF151B2B) else Color(roomTheme.lcdFloorHex).copy(alpha = 0.85f)
  val density = LocalDensity.current
  val swipeMinPx = with(density) { 24.dp.toPx() }
  val cheatSwipeModifier = if (BuildConfig.DEBUG && lcdMode !is LcdMode.ActiveMiniGame) {
    Modifier.pointerInput(Unit) {
      var totalDx = 0f
      var totalDy = 0f
      detectDragGestures(
        onDragStart = {
          totalDx = 0f
          totalDy = 0f
        },
        onDrag = { change, dragAmount ->
          change.consume()
          totalDx += dragAmount.x
          totalDy += dragAmount.y
        },
        onDragEnd = {
          if (abs(totalDx) >= swipeMinPx || abs(totalDy) >= swipeMinPx) {
            val dir = if (abs(totalDy) >= abs(totalDx)) {
              if (totalDy < 0f) CheatInput.SWIPE_UP else CheatInput.SWIPE_DOWN
            } else {
              if (totalDx < 0f) CheatInput.SWIPE_LEFT else CheatInput.SWIPE_RIGHT
            }
            onCheatSwipe(dir)
          }
        },
      )
    }
  } else {
    Modifier
  }

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(256.dp)
      .clip(RoundedCornerShape(18.dp))
      .background(effectiveLcdBg)
      .border(2.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
      .then(cheatSwipeModifier)
      .testTag("pet_habitat_canvas"),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_cozy_habitat),
      contentDescription = null,
      modifier = Modifier
        .fillMaxSize()
        .alpha(if (isLightsOffScreen) 0f else 0.20f),
      contentScale = ContentScale.Crop,
    )
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
        .align(Alignment.BottomCenter)
        .background(effectiveLcdFloor),
    )

    when (lcdMode) {
      LcdMode.Idle -> {
        val sitterActive = snapshot.isSitterActive(effectiveNowMillis)
        val liveRequest = activePetRequest?.takeIf {
          !snapshot.sleeping && snapshot.stage != EvolutionStage.EGG && it.isActive(effectiveNowMillis)
        }
        if (liveRequest != null) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            modifier = Modifier
              .align(Alignment.TopStart)
              .padding(horizontal = 10.dp, vertical = 8.dp)
              .clip(RoundedCornerShape(14.dp))
              .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
              .clickable { onTapPetRequest(liveRequest) }
              .minimumInteractiveComponentSize()
              .testTag("lcd_pet_request_bubble"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              when (liveRequest.kind) {
                PetRequestKind.FOOD -> PixelFoodOrPropSprite(
                  propId = liveRequest.foodId.ifBlank { "chicken" },
                  modifier = Modifier.size(20.dp),
                )
                PetRequestKind.PLAY -> Icon(
                  Icons.Filled.SportsEsports,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                PetRequestKind.EDUCATION -> Icon(
                  Icons.Filled.School,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                PetRequestKind.MUSIC -> Icon(
                  Icons.Filled.MusicNote,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
              }
              Text(
                text = liveRequest.shortPrompt(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
              )
              Text(
                text = PetRequestEngine.formatRemainingShort(liveRequest.remainingMillis(effectiveNowMillis)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
              )
            }
          }
        }
        if (snapshot.sick || snapshot.sleeping || sitterActive) {
          Row(
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (sitterActive) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.testTag("lcd_sitter_badge"),
              ) {
                Text(
                  text = "SITTER",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            if (snapshot.sick) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.errorContainer,
              ) {
                Text(
                  text = "SICK",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            if (snapshot.sleeping) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF283044),
              ) {
                Text(
                  text = "Zzz",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFF6D98E),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
          }
        }

        if (snapshot.stage == EvolutionStage.EGG) {
          if (isEggExplosion) {
            val babyPreview = remember(snapshot) { snapshot.copy(stage = EvolutionStage.BABY) }
            Box(
              modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 18.dp),
              contentAlignment = Alignment.BottomCenter,
            ) {
              if (eggExplosionProgress >= 0.25f) {
                val revealAlpha = ((eggExplosionProgress - 0.25f) / 0.45f).coerceIn(0f, 1f)
                PixelPetSprite(
                  snapshot = babyPreview,
                  modifier = Modifier
                    .size(122.dp)
                    .alpha(revealAlpha),
                )
              }
              PixelEggExplosionSprite(
                progress = eggExplosionProgress,
                modifier = Modifier
                  .size(176.dp)
                  .testTag("lcd_egg_explosion"),
              )
            }
          } else {
            val pulseStep = ((eggClockMillis / 140L) % 4L).toInt()
            val shakeXPx = when {
              !isEggHatchingAnim -> if ((eggClockMillis / 450L) % 2L == 0L) -3 else 3
              pulseStep == 0 -> -9
              pulseStep == 1 -> 9
              pulseStep == 2 -> -6
              else -> 6
            }
            val bounceYPx = when {
              !isEggHatchingAnim -> if ((eggClockMillis / 500L) % 2L == 0L) -4 else 0
              eggHatchPhaseProgress > 0.65f && pulseStep % 2 == 0 -> -14
              pulseStep % 2 == 0 -> -6
              else -> 0
            }
            val crackLevel = when {
              !isEggHatchingAnim -> 0
              eggHatchPhaseProgress < 0.45f -> 1
              else -> 2
            }

            Box(
              modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 18.dp),
              contentAlignment = Alignment.BottomCenter,
            ) {
              if (isEggHatchingAnim && eggHatchPhaseProgress >= 0.45f) {
                PixelFoodOrPropSprite(
                  propId = "cleanup_sparkles",
                  modifier = Modifier
                    .offset { IntOffset(-72, -88) }
                    .size(44.dp),
                )
                PixelFoodOrPropSprite(
                  propId = "cleanup_sparkles",
                  modifier = Modifier
                    .offset { IntOffset(72, -96) }
                    .size(40.dp),
                )
              }
              PixelPetSprite(
                snapshot = snapshot,
                eggCrackLevel = crackLevel,
                frameDurationMillis = if (isEggHatchingAnim) 240 else 550,
                modifier = Modifier
                  .offset { IntOffset(shakeXPx, bounceYPx) }
                  .size(134.dp)
                  .testTag(if (isEggHatchingAnim) "lcd_egg_hatching" else "lcd_egg_sitting"),
              )
            }
          }
        } else if (snapshot.sleeping) {
          val sleepSpriteSize = when (snapshot.stage) {
            EvolutionStage.BABY -> 114.dp
            EvolutionStage.TEEN -> 126.dp
            EvolutionStage.ADULT -> 136.dp
            EvolutionStage.EGG -> 124.dp
          }
          Box(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .padding(bottom = 18.dp),
            contentAlignment = Alignment.BottomCenter,
          ) {
            if (snapshot.sick) {
              PixelSickGroundShadow(
                modifier = Modifier
                  .size(width = sleepSpriteSize * 0.88f, height = 16.dp)
                  .offset(y = 2.dp),
              )
            }
            Row(
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box {
                // Lights off: show only a vague dark outline silhouette of the sleeping pet
                PixelPetSprite(
                  snapshot = snapshot,
                  actionBounce = false,
                  silhouette = true,
                  silhouetteColor = Color(0xFF1F273B),
                  modifier = Modifier
                    .size(sleepSpriteSize)
                    .alpha(0.72f)
                    .testTag("lcd_sleeping_silhouette"),
                )
                if (snapshot.sick) {
                  PixelSickWavyLines(
                    modifier = Modifier
                      .align(Alignment.TopStart)
                      .offset(x = (-26).dp, y = (-8).dp)
                      .size(38.dp)
                      .testTag("lcd_sick_waves"),
                  )
                  SickThermometerWithDoses(
                    dosesRemaining = snapshot.sickDosesRemaining,
                    modifier = Modifier
                      .align(Alignment.TopEnd)
                      .offset(x = 34.dp, y = (-26).dp),
                  )
                }
              }
              Text(
                text = "Zzz",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF6D98E),
                modifier = Modifier.padding(top = 12.dp),
              )
            }
          }
          if (sitterActive) {
            PixelFoodOrPropSprite(
              propId = "pet_sitter",
              modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 22.dp)
                .size(44.dp)
                .testTag("lcd_sitter_sprite"),
            )
          }
        } else {
          var sickShiverStep by remember { mutableIntStateOf(0) }
          LaunchedEffect(snapshot.sick) {
            if (snapshot.sick) {
              while (true) {
                delay(140L)
                sickShiverStep = (sickShiverStep + 1) % 6
              }
            } else {
              sickShiverStep = 0
            }
          }

          BoxWithConstraints(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 10.dp, vertical = 18.dp),
          ) {
            val density = LocalDensity.current
            val spriteSize = when (snapshot.stage) {
              EvolutionStage.BABY -> 114.dp
              EvolutionStage.TEEN -> 126.dp
              EvolutionStage.ADULT -> 136.dp
              EvolutionStage.EGG -> 124.dp
            }
            val spritePx = with(density) { spriteSize.toPx() }
            val maxXPx = with(density) { maxWidth.toPx() }
            val sickSideMarginPx = if (snapshot.sick) with(density) { 26.dp.toPx() } else 0f
            val poopReservePx = when (snapshot.poopCount.coerceIn(0, BalanceConfig.MAX_POOP_COUNT)) {
              0 -> 0f
              1 -> with(density) { 48.dp.toPx() }
              2 -> with(density) { 80.dp.toPx() }
              else -> with(density) { 88.dp.toPx() }
            }
            val sitterReservePx = if (sitterActive) with(density) { 54.dp.toPx() } else 0f
            val maxTravelPx = (maxXPx - spritePx - poopReservePx - sitterReservePx - sickSideMarginPx * 2f)
              .coerceAtLeast(0f)
            val shiverXPx = when {
              !snapshot.sick -> 0
              sickShiverStep == 1 -> with(density) { (-1.5f).dp.toPx() }.roundToInt()
              sickShiverStep == 2 -> with(density) { 1.5f.dp.toPx() }.roundToInt()
              else -> 0
            }
            val frameDuration = if (snapshot.sick) {
              (speciesFrameDurationMillis(snapshot.species) * 1.7f).roundToInt()
            } else {
              speciesFrameDurationMillis(snapshot.species)
            }

            Box(
              modifier = Modifier
                .align(Alignment.BottomStart)
                .offset {
                  val wf = walkFractionProvider()
                  val baseY = speciesYOffsetPx(
                    species = snapshot.species,
                    walkFraction = wf,
                    densityScale = density.density,
                  )
                  val effectiveY = if (snapshot.sick) baseY * 0.18f else baseY
                  IntOffset(
                    x = (sickSideMarginPx + maxTravelPx * wf).roundToInt() + shiverXPx,
                    y = effectiveY.roundToInt(),
                  )
                }
                .size(spriteSize),
            ) {
              if (snapshot.sick) {
                PixelSickGroundShadow(
                  modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(width = spriteSize * 0.88f, height = 16.dp)
                    .offset(y = 2.dp),
                )
              }

              PixelPetSprite(
                snapshot = snapshot,
                actionBounce = actionBounce,
                flipHorizontal = !walkingRight,
                frameDurationMillis = frameDuration,
                modifier = Modifier.fillMaxSize(),
              )

              if (snapshot.sick) {
                PixelSickWavyLines(
                  modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-24).dp, y = (-8).dp)
                    .size(40.dp)
                    .testTag("lcd_sick_waves"),
                )
                SickThermometerWithDoses(
                  dosesRemaining = snapshot.sickDosesRemaining,
                  modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 34.dp, y = (-18).dp),
                )
              }
            }

            if (snapshot.poopCount > 0) {
              val poopPositions = listOf(
                0.dp to 2.dp,    // slot 0: bottom-right
                34.dp to 4.dp,   // slot 1: left of slot 0
                16.dp to 32.dp,  // slot 2: stacked behind right
                50.dp to 30.dp,  // slot 3: stacked behind left
              )
              val count = snapshot.poopCount.coerceIn(0, BalanceConfig.MAX_POOP_COUNT)
              Box(
                modifier = Modifier
                  .align(Alignment.BottomEnd)
                  .testTag("lcd_poop_sprite"),
              ) {
                for (i in 0 until count) {
                  val (endPad, bottomPad) = poopPositions[i]
                  PixelFoodOrPropSprite(
                    propId = "poop",
                    modifier = Modifier
                      .align(Alignment.BottomEnd)
                      .padding(end = endPad, bottom = bottomPad)
                      .size(38.dp)
                      .testTag("lcd_poop_sprite_$i"),
                  )
                }
              }
            } else if (sitterActive) {
              PixelFoodOrPropSprite(
                propId = "pet_sitter",
                modifier = Modifier
                  .align(Alignment.BottomEnd)
                  .padding(end = 6.dp, bottom = 4.dp)
                  .size(44.dp)
                  .testTag("lcd_sitter_sprite"),
              )
            }
          }
        }
      }

      is LcdMode.FoodCategoryMenu -> {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
          ) {
            Text(
              text = "FEEDING • Pick Snacks or Drinks",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }

          val liveFoodReq = activePetRequest?.takeIf {
            it.isActive(effectiveNowMillis) && it.kind == PetRequestKind.FOOD
          }
          val wantedFoodCategory = liveFoodReq?.let { FoodCatalog.findById(it.foodId)?.category }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            FoodCategory.entries.forEachIndexed { idx, category ->
              val focused = idx == lcdMode.focusedIndex
              val isWantedCat = wantedFoodCategory == category
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (focused) {
                  MaterialTheme.colorScheme.primaryContainer
                } else {
                  MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                },
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(16.dp))
                  .border(
                    width = if (focused || isWantedCat) 2.5.dp else 1.dp,
                    color = when {
                      isWantedCat -> MaterialTheme.colorScheme.primary
                      focused -> MaterialTheme.colorScheme.onSurface
                      else -> MaterialTheme.colorScheme.outline
                    },
                    shape = RoundedCornerShape(16.dp),
                  )
                  .clickable { onSelectCategory(category) }
                  .minimumInteractiveComponentSize()
                  .testTag("food_cat_${category.name}"),
              ) {
                Column(
                  modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  PixelFoodOrPropSprite(
                    propId = if (category == FoodCategory.SNACKS) "chicken" else "warm_milk",
                    modifier = Modifier.size(56.dp),
                  )
                  Text(
                    text = category.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (focused) FontWeight.Bold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }

          Text(
            text = "Tap a category or use Left / Right + Enter",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      is LcdMode.FoodItemMenu -> {
        val items = remember(lcdMode.category) { FoodCatalog.forCategory(lcdMode.category) }
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
          ) {
            Text(
              text = "${lcdMode.category.label.uppercase()} • Choose Item",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            items.forEachIndexed { idx, food ->
              val focused = idx == lcdMode.focusedIndex
              val affordable = snapshot.coins >= food.priceCoins
              val isWanted = PetRequestEngine.matchesFood(activePetRequest, food, effectiveNowMillis)
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (focused) {
                  MaterialTheme.colorScheme.primaryContainer
                } else {
                  MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                },
                modifier = Modifier
                  .weight(1f)
                  .alpha(if (affordable) 1f else 0.58f)
                  .clip(RoundedCornerShape(12.dp))
                  .border(
                    width = if (focused || isWanted) 2.5.dp else 1.dp,
                    color = when {
                      isWanted -> MaterialTheme.colorScheme.primary
                      focused -> MaterialTheme.colorScheme.onSurface
                      else -> MaterialTheme.colorScheme.outline
                    },
                    shape = RoundedCornerShape(12.dp),
                  )
                  .clickable { onSelectFood(food) }
                  .minimumInteractiveComponentSize()
                  .testTag("food_item_${food.id}"),
              ) {
                Column(
                  modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  PixelFoodOrPropSprite(
                    propId = food.id,
                    modifier = Modifier.size(40.dp),
                  )
                  Text(
                    text = food.name,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (focused) FontWeight.Bold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  val scaledGain = StatDecayEngine.hungerGainForStage(food.hungerGain, snapshot.stage)
                  Text(
                    text = "+$scaledGain HGR",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                  )
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when {
                      isWanted -> MaterialTheme.colorScheme.primary
                      food.priceCoins == 0 -> MaterialTheme.colorScheme.secondaryContainer
                      affordable -> MaterialTheme.colorScheme.tertiaryContainer
                      else -> MaterialTheme.colorScheme.errorContainer
                    },
                  ) {
                    Text(
                      text = when {
                        isWanted && food.priceCoins == 0 -> "WANT • FREE"
                        isWanted -> "WANT • ${food.priceCoins}c"
                        food.priceCoins == 0 -> "FREE"
                        else -> "${food.priceCoins}c"
                      },
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = when {
                        isWanted -> MaterialTheme.colorScheme.onPrimary
                        food.priceCoins == 0 -> MaterialTheme.colorScheme.onSecondaryContainer
                        affordable -> MaterialTheme.colorScheme.onTertiaryContainer
                        else -> MaterialTheme.colorScheme.onErrorContainer
                      },
                      maxLines = 1,
                      modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                  }
                }
              }
            }
          }

          Text(
            text = "Back for Snacks/Drinks • Enter or tap to feed",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      is LcdMode.GameMenu -> {
        GameMenuLcd(
          species = snapshot.species,
          focusedIndex = lcdMode.focusedIndex,
          quotaStatus = miniGameQuotaStatus,
          onSelectGame = onOpenMiniGame,
        )
      }

      is LcdMode.ActiveMiniGame -> {
        SpeciesMiniGameLcd(
          spec = lcdMode.spec,
          basketX = snackBasketX,
          onDragBasket = onDragSnackBasket,
          hopTrigger = hopTrigger,
          focusedCellIndex = miniGameCellIndex,
          actionTrigger = miniGameActionTrigger,
          adReady = adReady,
          adClaimsRemaining = adClaimsRemaining,
          onWatchAdForDouble = onWatchAdForDouble,
          onFinish = { score, coins, doubledWithAd ->
            onFinishMiniGame(lcdMode.spec.title, coins, lcdMode.spec.engine, score, doubledWithAd)
          },
        )
      }

      is LcdMode.StatsViewer -> {
        StatsViewerLcd(
          snapshot = snapshot,
          ageLabel = ageLabel,
          page = lcdMode.page,
          effectiveNowMillis = effectiveNowMillis,
          onPrevPage = onPrevStatsPage,
          onNextPage = onNextStatsPage,
        )
      }

      is LcdMode.ActivityAnimation -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
          contentAlignment = Alignment.Center,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
          ) {
            ActivityCirclePetSprite(
              palette = snapshot.speciesPalette,
              mouthOpen = animMouthOpen,
              modifier = Modifier.size(116.dp),
            )
            PixelFoodOrPropSprite(
              propId = lcdMode.propId,
              bitesTaken = if (lcdMode.isEating) animBitesTaken else 0,
              modifier = Modifier.size(74.dp),
            )
          }
        }
      }

      LcdMode.CleanPoopAnimation -> {
        BoxWithConstraints(
          modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
          contentAlignment = Alignment.BottomCenter,
        ) {
          val density = LocalDensity.current
          val mopSizePx = with(density) { 86.dp.toPx() }
          val maxXPx = with(density) { maxWidth.toPx() }
          val startX = maxXPx
          val endX = -mopSizePx

          if (!mopWiped) {
            PixelFoodOrPropSprite(
              propId = "poop",
              modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
                .size(64.dp),
            )
          }

          PixelFoodOrPropSprite(
            propId = "mop",
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(bottom = 10.dp)
              .offset {
                val currentX = startX + (endX - startX) * mopProgressProvider()
                IntOffset(currentX.roundToInt(), 0)
              }
              .size(86.dp)
              .testTag("lcd_mop_sprite"),
          )
        }
      }

      LcdMode.HealthSyringeAnimation -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
          contentAlignment = Alignment.Center,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
          ) {
            ActivityCirclePetSprite(
              palette = snapshot.speciesPalette,
              mouthOpen = animSyringeStep % 2 == 1,
              modifier = Modifier.size(116.dp),
            )
            PixelSyringeSprite(
              step = animSyringeStep,
              modifier = Modifier
                .size(78.dp)
                .testTag("lcd_syringe_sprite"),
            )
          }
        }
      }

      LcdMode.NoAnimation -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
          contentAlignment = Alignment.Center,
        ) {
          ActivityCircleNoSprite(
            palette = snapshot.speciesPalette,
            lookRight = animLookRight,
            modifier = Modifier
              .size(126.dp)
              .testTag("lcd_no_animation"),
          )
        }
      }
    }

    AnimatedVisibility(
      visible = floatingPopup != null,
      enter = fadeIn() + slideInVertically { it / 2 },
      exit = fadeOut(),
      modifier = Modifier
        .align(Alignment.TopCenter)
        .padding(top = 38.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primary,
      ) {
        Text(
          text = floatingPopup.orEmpty(),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
      }
    }

    if (dailyCheckInReward != null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.28f))
          .padding(18.dp),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
          modifier = Modifier
            .fillMaxWidth()
            .border(2.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .testTag("lcd_daily_checkin_popup"),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = if (dailyCheckInReward.wasReset) {
                "DAILY LOGIN • DAY 1/7"
              } else {
                "DAILY LOGIN • DAY ${dailyCheckInReward.dayInCycle}/7"
              },
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "+${dailyCheckInReward.coinsAwarded} COINS",
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            Row(
              horizontalArrangement = Arrangement.spacedBy(5.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              DailyCheckInEngine.REWARD_CYCLE.forEachIndexed { idx, coins ->
                val dayNum = idx + 1
                val active = dayNum == dailyCheckInReward.dayInCycle
                val claimed = dayNum < dailyCheckInReward.dayInCycle
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = when {
                    active -> MaterialTheme.colorScheme.primary
                    claimed -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                  },
                ) {
                  Text(
                    text = "$coins",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                    color = when {
                      active -> MaterialTheme.colorScheme.onPrimary
                      claimed -> MaterialTheme.colorScheme.onSecondaryContainer
                      else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                  )
                }
              }
            }
            Button(
              onClick = onDismissDailyCheckIn,
              contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
              modifier = Modifier.testTag("lcd_daily_checkin_ok"),
            ) {
              Text("Nice!", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    } else if (sitterExpiredPetName != null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.28f))
          .padding(18.dp),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
          modifier = Modifier
            .fillMaxWidth()
            .border(2.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .testTag("lcd_sitter_expired_popup"),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            PixelFoodOrPropSprite(
              propId = "pet_sitter",
              modifier = Modifier.size(40.dp),
            )
            Text(
              text = "Sitter has left. $sitterExpiredPetName was well looked after.",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )
            Button(
              onClick = onDismissSitterExpired,
              contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
              modifier = Modifier.testTag("lcd_sitter_expired_ok"),
            ) {
              Text("OK", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PetSitterDialog(
  snapshot: PetSnapshot,
  effectiveNowMillis: Long,
  adReady: Boolean,
  isBusy: Boolean,
  onWatchAd: () -> Unit,
  onPayCoins: () -> Unit,
  onDismiss: () -> Unit,
) {
  val isActive = snapshot.isSitterActive(effectiveNowMillis)
  val remainingMs = snapshot.sitterRemainingMillis(effectiveNowMillis)
  val todayEpochDay = DailyCheckInEngine.localEpochDay(
    effectiveNowMillis,
    TimeZone.getDefault().getOffset(effectiveNowMillis).toLong(),
  )
  val usedToday = snapshot.sitterHiresUsedToday(todayEpochDay)
  val remainingToday = (PetSnapshot.SITTER_MAX_HIRES_PER_DAY - usedToday).coerceAtLeast(0)
  val canAffordCoins = snapshot.coins >= PetSnapshot.SITTER_COST_COINS
  val canHire = !isActive && remainingToday > 0 && !isBusy

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      PixelFoodOrPropSprite(
        propId = "pet_sitter",
        modifier = Modifier.size(44.dp),
      )
    },
    title = { Text("Pet Sitter", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Hire a sitter for 3 hours. They'll keep ${snapshot.name} fed, clean and rested while you're away.",
          style = MaterialTheme.typography.bodyMedium,
        )
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (isActive) {
            MaterialTheme.colorScheme.secondaryContainer
          } else {
            MaterialTheme.colorScheme.surfaceVariant
          },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            if (isActive) {
              Text(
                text = "Sitter: ${PetSitterEngine.formatRemaining(remainingMs)}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.testTag("sitter_active_status"),
              )
            }
            Text(
              text = "$remainingToday/${PetSnapshot.SITTER_MAX_HIRES_PER_DAY} hires left today for ${snapshot.name}",
              style = MaterialTheme.typography.labelMedium,
              color = if (isActive) {
                MaterialTheme.colorScheme.onSecondaryContainer
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
            )
          }
        }
        if (canHire) {
          if (adReady) {
            Button(
              onClick = onWatchAd,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("sitter_hire_ad_button"),
            ) {
              Text("Watch an ad")
            }
          }
          FilledTonalButton(
            onClick = onPayCoins,
            enabled = canAffordCoins,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("sitter_hire_coins_button"),
          ) {
            Text("Pay ${PetSnapshot.SITTER_COST_COINS} Coins")
          }
          if (!canAffordCoins) {
            val needed = PetSnapshot.SITTER_COST_COINS - snapshot.coins
            Text(
              text = "Need $needed more coin${if (needed == 1) "" else "s"} (you have ${snapshot.coins}).",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.error,
            )
          }
        } else if (!isActive) {
          Text(
            text = "Daily sitter limit reached. Try again tomorrow!",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text(if (canHire) "Cancel" else "Close")
      }
    },
  )
}

@Composable
private fun HandheldButton(
  icon: ImageVector,
  label: String,
  isPrimary: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (isPrimary) {
    Button(
      onClick = onClick,
      shape = RoundedCornerShape(18.dp),
      colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
      ),
      contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
      modifier = modifier
        .height(58.dp)
        .minimumInteractiveComponentSize(),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
      }
    }
  } else {
    FilledTonalButton(
      onClick = onClick,
      shape = RoundedCornerShape(18.dp),
      contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
      modifier = modifier
        .height(58.dp)
        .minimumInteractiveComponentSize(),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
      }
    }
  }
}

@Composable
private fun LocalTestModeBanner(
  onSignInClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.secondaryContainer,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.local_mode_badge),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.weight(1f),
      )
      TextButton(
        onClick = onSignInClick,
        modifier = Modifier.testTag("local_mode_sign_in_button"),
      ) {
        Text(stringResource(R.string.local_mode_sign_in_cta))
      }
    }
  }
}

@Composable
private fun RetirePetDialog(
  snapshot: PetSnapshot,
  isBusy: Boolean,
  onConfirmRetire: (Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val equippedAccessory = remember(snapshot.equippedAccessoryId) {
    AccessoryCatalog.findById(snapshot.equippedAccessoryId)
  }
  var keepAccessory by remember(snapshot.equippedAccessoryId) { mutableStateOf(true) }

  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Icon(
        imageVector = Icons.Filled.CollectionsBookmark,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    },
    title = { Text("Retire ${snapshot.name} to Album?", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "${snapshot.name} will be saved forever in your Album with their species and name. This frees the slot and grants a one-time +${EconomyConfig.RETIRE_BONUS_COINS} coin bonus.",
          style = MaterialTheme.typography.bodyMedium,
        )
        if (equippedAccessory != null) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .fillMaxWidth()
              .clickable { keepAccessory = !keepAccessory }
              .minimumInteractiveComponentSize()
              .testTag("retire_keep_accessory_row"),
          ) {
            Checkbox(
              checked = keepAccessory,
              onCheckedChange = { keepAccessory = it },
              modifier = Modifier.testTag("retire_keep_accessory_checkbox"),
            )
            Text(
              text = "Keep ${equippedAccessory.name} for future pets",
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirmRetire(equippedAccessory != null && keepAccessory) },
        enabled = !isBusy,
        modifier = Modifier.testTag("confirm_retire_pet_button"),
      ) {
        Text(if (isBusy) "Retiring..." else "Retire (+${EconomyConfig.RETIRE_BONUS_COINS}c)")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, enabled = !isBusy) {
        Text("Cancel")
      }
    },
  )
}

@Composable
private fun TimeTravelBackdoorDialog(
  snapshot: PetSnapshot,
  ageLabel: String,
  timeOffsetMillis: Long,
  onAdvanceTime: (Long) -> Unit,
  onResetTimeOffset: () -> Unit,
  onSetSickForTesting: (Boolean) -> Unit,
  onTriggerTestRequest: () -> Unit,
  onDismiss: () -> Unit,
) {
  val totalSec = (timeOffsetMillis / 1000L).coerceAtLeast(0L)
  val days = totalSec / 86_400L
  val hours = (totalSec % 86_400L) / 3_600L
  val mins = (totalSec % 3_600L) / 60L
  val secs = totalSec % 60L
  val offsetLabel = buildString {
    append("+")
    if (days > 0L) append("${days}d ")
    if (hours > 0L || days > 0L) append("${hours}h ")
    if (mins > 0L || hours > 0L || days > 0L) append("${mins}m") else append("${secs}s")
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Time Warp (Test)", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Stage: ${snapshot.stage.displayName} ($ageLabel) • Offset: $offsetLabel",
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = "Fast-forward virtual time to test egg hatching, decay, poop, sickness, and evolutions:",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = { onAdvanceTime(10_000L) },
            modifier = Modifier.weight(1f),
          ) { Text("+10s") }
          OutlinedButton(
            onClick = { onAdvanceTime(30L * 60_000L) },
            modifier = Modifier.weight(1f),
          ) { Text("+30m") }
          OutlinedButton(
            onClick = { onAdvanceTime(3L * 3_600_000L) },
            modifier = Modifier.weight(1f),
          ) { Text("+3h") }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = { onAdvanceTime(6L * 3_600_000L) },
            modifier = Modifier.weight(1f),
          ) { Text("+6h") }
          OutlinedButton(
            onClick = { onAdvanceTime(86_400_000L) },
            modifier = Modifier.weight(1f),
          ) { Text("+1d") }
          OutlinedButton(
            onClick = { onAdvanceTime(7L * 86_400_000L) },
            modifier = Modifier.weight(1f),
          ) { Text("+7d") }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = { onAdvanceTime(11L * 86_400_000L) },
            modifier = Modifier.weight(1f),
          ) { Text("+11d (Adult)") }
          OutlinedButton(
            onClick = onResetTimeOffset,
            modifier = Modifier.weight(1f),
          ) { Text("Reset Clock") }
        }
        val canToggleSick = snapshot.stage != EvolutionStage.EGG
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilledTonalButton(
            onClick = { onSetSickForTesting(!snapshot.sick) },
            enabled = canToggleSick,
            colors = if (!snapshot.sick) {
              ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
              )
            } else {
              ButtonDefaults.filledTonalButtonColors()
            },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("cheat_toggle_sick_button"),
          ) {
            Text(
              when {
                !canToggleSick -> "Make Sick (Hatch First)"
                snapshot.sick -> "Cure Pet (Test)"
                else -> "Make Sick (Test)"
              }
            )
          }
        }
        val canRequest = snapshot.stage != EvolutionStage.EGG && !snapshot.sleeping
        OutlinedButton(
          onClick = {
            onTriggerTestRequest()
            onDismiss()
          },
          enabled = canRequest,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("cheat_trigger_request_button"),
        ) {
          Text(if (canRequest) "Trigger Pet Request (Test)" else "Pet Request (Awake Non-Egg)")
        }
      }
    },
    confirmButton = {
      Button(onClick = onDismiss) { Text("Done") }
    },
  )
}

@Composable
private fun SickThermometerWithDoses(
  dosesRemaining: Int,
  modifier: Modifier = Modifier,
) {
  val clampedDoses = dosesRemaining.coerceIn(1, BalanceConfig.MAX_SICK_DOSES)
  Row(
    modifier = modifier.testTag("lcd_sick_thermometer"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    PixelSickThermometer(
      modifier = Modifier.size(width = 30.dp, height = 40.dp),
    )
    Row(
      modifier = Modifier
        .clip(RoundedCornerShape(6.dp))
        .background(Color(0xE6221C2A))
        .border(1.dp, Color(0xFFFFFFFF).copy(alpha = 0.35f), RoundedCornerShape(6.dp))
        .padding(horizontal = 4.dp, vertical = 3.dp)
        .testTag("lcd_sick_dose_meter"),
      horizontalArrangement = Arrangement.spacedBy(3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      for (pip in 0 until BalanceConfig.MAX_SICK_DOSES) {
        val active = pip < clampedDoses
        Box(
          modifier = Modifier
            .size(6.dp)
            .clip(CircleShape)
            .background(if (active) Color(0xFFFF6B6B) else Color(0xFF5A5266))
            .border(0.5.dp, Color(0xFF1A1622), CircleShape),
        )
      }
    }
  }
}

