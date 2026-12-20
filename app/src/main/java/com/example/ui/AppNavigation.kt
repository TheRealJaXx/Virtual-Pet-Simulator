package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aistudio.pocketpal.shared.AdClaimQuotaEngine
import com.aistudio.pocketpal.shared.DailyCheckInEngine
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.MiniGameQuota
import com.aistudio.pocketpal.shared.PetRequestEngine
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.SitterHireMethod
import com.example.R
import com.example.ads.CozyAdBanner
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.LocalPetGateway
import com.example.data.PetLocalCache
import com.example.data.PetRepository
import com.example.data.PetRequestSlotState
import com.example.notifications.PetNotificationScheduler
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.TimeZone

const val ROUTE_HABITAT = "habitat"
const val ROUTE_SHOP = "shop"
const val ROUTE_GOALS = "goals"
const val ROUTE_ALBUM = "album"

@Composable
fun AppNavigation(auth: FirebaseAuth? = null) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val localCache = remember(context) { PetLocalCache(context.applicationContext) }
  val guestTestMode by localCache.guestTestModeFlow.collectAsStateWithLifecycle(initialValue = false)
  val effectiveAuth = remember(auth, context) {
    auth ?: runCatching {
      if (FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null) {
        Firebase.auth
      } else {
        null
      }
    }.getOrNull()
  }
  val currentUser by if (effectiveAuth != null) {
    effectiveAuth.authStateFlow().collectAsStateWithLifecycle(initialValue = effectiveAuth.currentUser)
  } else {
    remember { mutableStateOf(null) }
  }

  MyApplicationTheme(darkTheme = isSystemInDarkTheme()) {
    val user = currentUser
    when {
      user != null -> {
        key(user.uid) {
          MainShell(
            currentUserId = user.uid,
            isGuestMode = false,
          )
        }
      }
      guestTestMode -> {
        key(GUEST_USER_ID) {
          MainShell(
            currentUserId = GUEST_USER_ID,
            isGuestMode = true,
          )
        }
      }
      else -> {
        AuthScreen(
          onAuthSuccess = { },
          onContinueWithoutSignIn = {
            scope.launch {
              localCache.setGuestTestMode(true)
            }
          },
        )
      }
    }
  }
}

private const val GUEST_USER_ID = "local_guest"

@Composable
private fun MainShell(
  currentUserId: String,
  isGuestMode: Boolean,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val snackbarHostState = remember { SnackbarHostState() }

  val petViewModel: PetViewModel = viewModel(
    key = "${if (isGuestMode) "guest" else "cloud"}_$currentUserId",
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) {
          "APPLICATION_KEY missing from CreationExtras"
        }
        val cache = PetLocalCache(app)
        val gateway = if (isGuestMode) {
          LocalPetGateway(localCache = cache, appContext = app)
        } else {
          val databaseId = app.getString(R.string.firestore_database_id)
          val db = FirebaseFirestore.getInstance(databaseId)
          PetRepository(db = db, localCache = cache, appContext = app)
        }
        PetViewModel(
          repository = gateway,
          currentUserId = currentUserId,
        )
      }
    },
  )

  val petsState by petViewModel.petsState.collectAsStateWithLifecycle()
  val economyState by petViewModel.economyState.collectAsStateWithLifecycle()
  val selectedSlotId by petViewModel.selectedSlotId.collectAsStateWithLifecycle()
  val adoptingSlotId by petViewModel.adoptingSlotId.collectAsStateWithLifecycle()
  val isBusy by petViewModel.isBusy.collectAsStateWithLifecycle()
  val feedback by petViewModel.feedbackMessage.collectAsStateWithLifecycle()
  val floatingPopup by petViewModel.floatingPopup.collectAsStateWithLifecycle()
  val actionBounce by petViewModel.actionBounce.collectAsStateWithLifecycle()
  val evolvedTo by petViewModel.evolvedTo.collectAsStateWithLifecycle()
  val dailyCheckInReward by petViewModel.dailyCheckInReward.collectAsStateWithLifecycle()
  val hasResetPin by petViewModel.hasResetPinState.collectAsStateWithLifecycle()

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    if (granted) {
      petViewModel.showMessage("Care alerts enabled!")
    } else {
      scope.launch {
        PetLocalCache(context.applicationContext).setNotificationsEnabled(false)
      }
    }
  }

  LaunchedEffect(feedback) {
    val msg = feedback
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      petViewModel.dismissFeedback()
    }
  }

  val navController = rememberNavController()
  val onNavigate: (String) -> Unit = { route ->
    navController.navigate(route) {
      launchSingleTop = true
    }
  }
  val onNavigateBackToHabitat: () -> Unit = {
    navController.popBackStack(ROUTE_HABITAT, inclusive = false)
  }

  val onSignOut: () -> Unit = {
    val cache = PetLocalCache(context.applicationContext)
    scope.launch {
      if (isGuestMode) {
        cache.setGuestTestMode(false)
      } else {
        cache.clearSnapshot()
        signOut(credentialManager = credentialManager, scope = scope)
      }
    }
  }

  val pets = (petsState as? UiState.Success)?.data.orEmpty()
  val activePet = petViewModel.resolveActivePet(pets, selectedSlotId)
  val localCache = remember(context) { PetLocalCache(context.applicationContext) }
  val eggStartMillisMap by localCache.eggStartMillisMapFlow.collectAsStateWithLifecycle(initialValue = emptyMap())
  val timeOffsetMillis by localCache.timeOffsetMillisFlow.collectAsStateWithLifecycle(initialValue = 0L)
  val bakedOffsetMillis by localCache.bakedOffsetMillisFlow.collectAsStateWithLifecycle(initialValue = 0L)
  val birthOffsetMillisMap by localCache.birthOffsetMillisMapFlow.collectAsStateWithLifecycle(initialValue = emptyMap())
  val notificationsEnabled by localCache.notificationsEnabledFlow.collectAsStateWithLifecycle(initialValue = true)
  val miniGamePlaysMap by localCache.miniGamePlayTimestampsFlow.collectAsStateWithLifecycle(initialValue = emptyMap())
  val petRequestsMap by localCache.petRequestsFlow.collectAsStateWithLifecycle(initialValue = emptyMap())

  // Track last stage of active pet so POST_NOTIFICATIONS is requested contextually after the first hatch.
  var sawEggForSlot by remember { mutableStateOf<String?>(null) }
  LaunchedEffect(activePet?.docId, activePet?.stage) {
    val pet = activePet ?: return@LaunchedEffect
    val slot = PetLocalCache.normalizeSlotId(pet.docId)
    if (pet.stage == EvolutionStage.EGG.name) {
      sawEggForSlot = slot
    } else if (sawEggForSlot == slot && pet.stage == EvolutionStage.BABY.name) {
      sawEggForSlot = null
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        !localCache.wasNotificationsPrompted() &&
        !PetNotificationScheduler.hasPermission(context)
      ) {
        localCache.markNotificationsPrompted()
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
    }
  }

  val virtualNowForEconomy = System.currentTimeMillis() + timeOffsetMillis
  val todayEpochDay = remember(virtualNowForEconomy) {
    val tzOffset = TimeZone.getDefault().getOffset(virtualNowForEconomy).toLong()
    DailyCheckInEngine.localEpochDay(virtualNowForEconomy, tzOffset)
  }
  val adClaimsRemaining = remember(economyState.adClaimsToday, economyState.adClaimEpochDay, todayEpochDay) {
    AdClaimQuotaEngine.status(
      claimsUsed = economyState.adClaimsToday,
      storedEpochDay = economyState.adClaimEpochDay,
      todayEpochDay = todayEpochDay,
    ).remainingClaimsToday
  }

  LaunchedEffect(pets, todayEpochDay) {
    if (pets.isNotEmpty()) {
      petViewModel.ensureEconomyFresh(pets)
    }
  }

  // Trigger daily login check-in reward once per local day when a pet is loaded.
  LaunchedEffect(activePet?.docId, activePet?.lastCheckInEpochDay, timeOffsetMillis) {
    val pet = activePet ?: return@LaunchedEffect
    val virtualNow = System.currentTimeMillis() + timeOffsetMillis
    val tzOffset = TimeZone.getDefault().getOffset(virtualNow).toLong()
    val epochDay = DailyCheckInEngine.localEpochDay(virtualNow, tzOffset)
    petViewModel.checkDailyLoginReward(pet, epochDay)
  }

  LaunchedEffect(pets, eggStartMillisMap) {
    for (p in pets) {
      val slot = PetLocalCache.normalizeSlotId(p.docId)
      if (p.stage == EvolutionStage.EGG.name && (eggStartMillisMap[slot] ?: 0L) <= 0L) {
        localCache.ensureEggStartMillis(slot, localCache.currentVirtualTimeMillis())
      }
    }
  }

  val activeEggStartMillis = activePet?.let {
    eggStartMillisMap[PetLocalCache.normalizeSlotId(it.docId)] ?: 0L
  } ?: 0L

  val activeSlotNormalized = activePet?.let { PetLocalCache.normalizeSlotId(it.docId) }
    ?: PetSnapshot.PET_SLOT_IDS.first()
  val activeQuotaStatus = remember(miniGamePlaysMap, activeSlotNormalized, timeOffsetMillis) {
    MiniGameQuota.status(
      timestamps = miniGamePlaysMap[activeSlotNormalized].orEmpty(),
      nowMillis = System.currentTimeMillis() + timeOffsetMillis,
    )
  }

  val activeRequestSlot = petRequestsMap[activeSlotNormalized]
  val activePetRequest = activeRequestSlot?.activeRequest?.takeIf {
    it.isActive(System.currentTimeMillis() + timeOffsetMillis)
  }

  // Schedule and expire per-pet thought-bubble requests every 2-4 hours of virtual time.
  LaunchedEffect(activeSlotNormalized, activePet?.stage, activePet?.sleeping, timeOffsetMillis) {
    val pet = activePet ?: return@LaunchedEffect
    if (pet.stage == EvolutionStage.EGG.name || pet.sleeping) return@LaunchedEffect
    while (true) {
      val virtualNow = System.currentTimeMillis() + timeOffsetMillis
      val slotState = localCache.readPetRequestSlot(activeSlotNormalized)
      val currentReq = slotState.activeRequest
      when {
        currentReq != null && currentReq.isActive(virtualNow) -> {
          // Wait quietly until the active request expires or is fulfilled.
          delay(15_000L)
        }
        currentReq != null && virtualNow >= currentReq.expiresAtMillis -> {
          // Expired with no penalty; schedule the next request in 2-4h virtual time.
          val nextAt = virtualNow + PetRequestEngine.nextIntervalMillis(virtualNow + activeSlotNormalized.hashCode())
          localCache.savePetRequestSlot(
            activeSlotNormalized,
            PetRequestSlotState(activeRequest = null, nextRequestAtMillis = nextAt),
          )
          delay(30_000L)
        }
        slotState.nextRequestAtMillis <= 0L -> {
          val nextAt = virtualNow + PetRequestEngine.nextIntervalMillis(virtualNow + activeSlotNormalized.hashCode())
          localCache.savePetRequestSlot(
            activeSlotNormalized,
            PetRequestSlotState(activeRequest = null, nextRequestAtMillis = nextAt),
          )
          delay(30_000L)
        }
        virtualNow >= slotState.nextRequestAtMillis -> {
          val spawned = PetRequestEngine.spawnRequest(nowMillis = virtualNow, seed = virtualNow + activeSlotNormalized.hashCode())
          val nextAfter = spawned.expiresAtMillis + PetRequestEngine.nextIntervalMillis(virtualNow + 997L)
          localCache.savePetRequestSlot(
            activeSlotNormalized,
            PetRequestSlotState(activeRequest = spawned, nextRequestAtMillis = nextAfter),
          )
          delay(15_000L)
        }
        else -> {
          delay(30_000L)
        }
      }
    }
  }

  val onTriggerTestRequest: () -> Unit = {
    val pet = activePet
    if (pet != null && pet.stage != EvolutionStage.EGG.name && !pet.sleeping) {
      scope.launch {
        val virtualNow = localCache.currentVirtualTimeMillis()
        val spawned = PetRequestEngine.spawnRequest(nowMillis = virtualNow, seed = virtualNow + System.nanoTime())
        val nextAfter = spawned.expiresAtMillis + PetRequestEngine.nextIntervalMillis(virtualNow + 31L)
        localCache.savePetRequestSlot(
          activeSlotNormalized,
          PetRequestSlotState(activeRequest = spawned, nextRequestAtMillis = nextAfter),
        )
        petViewModel.showMessage("Request spawned: ${spawned.shortPrompt()}")
      }
    }
  }

  // One-time LCD popup when reopening the app after a pet sitter has expired.
  var sitterExpiredNotice by remember { mutableStateOf<Pair<String, Pair<String, Long>>?>(null) }
  LaunchedEffect(activePet?.docId, activePet?.sitterUntilMillis, timeOffsetMillis) {
    val pet = activePet ?: return@LaunchedEffect
    val virtualNow = System.currentTimeMillis() + timeOffsetMillis
    val until = pet.sitterUntilMillis
    val slot = PetLocalCache.normalizeSlotId(pet.docId)
    if (until in 1L..virtualNow) {
      val seen = localCache.readLastSeenExpiredSitterMillis(slot)
      if (until > seen) {
        sitterExpiredNotice = pet.name to (slot to until)
      }
    } else if (sitterExpiredNotice?.second?.first == slot) {
      sitterExpiredNotice = null
    }
  }
  val onDismissSitterExpired: () -> Unit = {
    val pending = sitterExpiredNotice
    sitterExpiredNotice = null
    if (pending != null) {
      val (slot, until) = pending.second
      scope.launch {
        localCache.markExpiredSitterSeen(slot, until)
      }
    }
  }
  val onHireSitter: (SitterHireMethod) -> Unit = { method ->
    petViewModel.hireSitter(method) { outcome ->
      if (notificationsEnabled) {
        scope.launch {
          PetNotificationScheduler.scheduleSitterEndingSoon(
            context = context.applicationContext,
            petName = outcome.updated.name,
            sitterUntilMillis = outcome.updated.sitterUntilMillis,
            virtualNowMillis = localCache.currentVirtualTimeMillis(),
          )
        }
      }
    }
  }

  val onToggleNotifications: () -> Unit = {
    scope.launch {
      val next = !notificationsEnabled
      if (next && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        !PetNotificationScheduler.hasPermission(context)
      ) {
        localCache.setNotificationsEnabled(true)
        localCache.markNotificationsPrompted()
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      } else {
        localCache.setNotificationsEnabled(next)
        if (!next) {
          PetNotificationScheduler.cancelAllOnAppOpen(context.applicationContext)
        }
        petViewModel.showMessage(if (next) "Care alerts turned ON" else "Care alerts turned OFF")
      }
    }
  }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      // Top banner outside the console shell to avoid accidental taps near controls
      CozyAdBanner(modifier = Modifier.fillMaxWidth())

      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
      ) {
        NavHost(
          navController = navController,
          startDestination = ROUTE_HABITAT,
        ) {
          composable(ROUTE_HABITAT) {
            HabitatScreen(
              petsState = petsState,
              selectedSlotId = selectedSlotId,
              adoptingSlotId = adoptingSlotId,
              hasResetPin = hasResetPin,
              actionBounce = actionBounce,
              floatingPopup = floatingPopup,
              evolvedTo = evolvedTo,
              dailyCheckInReward = dailyCheckInReward,
              sitterExpiredPetName = sitterExpiredNotice?.first,
              miniGameQuotaStatus = activeQuotaStatus,
              economy = economyState,
              adClaimsRemaining = adClaimsRemaining,
              activePetRequest = activePetRequest,
              notificationsEnabled = notificationsEnabled,
              eggStartMillis = activeEggStartMillis,
              timeOffsetMillis = timeOffsetMillis,
              bakedOffsetMillis = bakedOffsetMillis,
              birthOffsetMillisMap = birthOffsetMillisMap,
              isBusy = isBusy,
              isGuestMode = isGuestMode,
              onSelectPetSlot = { slotId ->
                petViewModel.selectPetSlot(slotId)
                val normalized = PetLocalCache.normalizeSlotId(slotId)
                val targetPet = pets.firstOrNull { PetLocalCache.normalizeSlotId(it.docId) == normalized }
                scope.launch {
                  localCache.setActiveSlotId(slotId)
                  if (targetPet != null) {
                    val birthOffset = birthOffsetMillisMap[normalized] ?: localCache.readBirthOffsetMillis(normalized)
                    localCache.saveSnapshot(targetPet.toSnapshot(bakedOffsetMillis, birthOffset))
                  }
                  com.example.widget.PocketPalWidgetUpdater.refreshAllAsync(context)
                }
              },
              onStartAdoptSlot = petViewModel::startAdoptingInSlot,
              onCancelAdopt = petViewModel::cancelAdoption,
              onToggleNotifications = onToggleNotifications,
              onDismissDailyCheckIn = petViewModel::dismissDailyCheckIn,
              onDismissSitterExpired = onDismissSitterExpired,
              onHireSitter = onHireSitter,
              onShowMessage = petViewModel::showMessage,
              onAdvanceTime = { deltaMillis ->
                scope.launch {
                  localCache.advanceTimeOffset(deltaMillis)
                  com.example.widget.PocketPalWidgetUpdater.refreshAllAsync(context)
                }
              },
              onResetTimeOffset = {
                scope.launch {
                  localCache.resetTimeOffset()
                  com.example.widget.PocketPalWidgetUpdater.refreshAllAsync(context)
                }
              },
              onSetSickForTesting = petViewModel::setPetSickForTesting,
              onTriggerTestRequest = onTriggerTestRequest,
              onSaveResetPin = petViewModel::saveResetPin,
              onResetPetWithPin = petViewModel::resetPetWithPin,
              onHatchPet = petViewModel::hatchPet,
              onCompleteEggHatch = petViewModel::completeEggHatch,
              onCareAction = { action, awardCleanHappiness ->
                petViewModel.performCare(
                  action = action,
                  activeRequest = activePetRequest,
                  awardCleanHappiness = awardCleanHappiness,
                )
              },
              onFeedFood = { food ->
                petViewModel.feedPet(food, activePetRequest)
              },
              onMiniGameReward = { gameName, coins, engine, score, doubledWithAd ->
                petViewModel.recordMiniGameReward(
                  gameName = gameName,
                  coinsEarned = coins,
                  engine = engine,
                  score = score,
                  doubledWithAd = doubledWithAd,
                  activeRequest = activePetRequest,
                )
              },
              onOpenShop = { onNavigate(ROUTE_SHOP) },
              onOpenGoals = { onNavigate(ROUTE_GOALS) },
              onOpenAlbum = { onNavigate(ROUTE_ALBUM) },
              onRetirePet = { pet, keepAccessory, onDone ->
                petViewModel.retirePetToAlbum(pet, keepAccessory, onDone)
              },
              onRenamePet = petViewModel::renamePet,
              onDismissEvolution = petViewModel::dismissEvolutionDialog,
              onSignOut = onSignOut,
            )
          }
          composable(ROUTE_SHOP) {
            ShopScreen(
              pet = activePet,
              economy = economyState,
              adClaimsRemaining = adClaimsRemaining,
              isBusy = isBusy,
              onBuyOrEquipAccessory = petViewModel::buyOrEquipAccessory,
              onBuyOrEquipTheme = petViewModel::buyOrEquipTheme,
              onRewardedAdEarned = petViewModel::grantRewardedAdBonus,
              onOpenGoals = { onNavigate(ROUTE_GOALS) },
              onOpenAlbum = { onNavigate(ROUTE_ALBUM) },
              onShowMessage = petViewModel::showMessage,
              onBack = onNavigateBackToHabitat,
            )
          }
          composable(ROUTE_GOALS) {
            GoalsScreen(
              pet = activePet,
              goals = economyState.goals,
              onClaimGoal = petViewModel::claimGoal,
              onBack = { navController.popBackStack() },
            )
          }
          composable(ROUTE_ALBUM) {
            AlbumScreen(
              album = economyState.album,
              onBack = { navController.popBackStack() },
            )
          }
        }
      }
    }
  }
}
