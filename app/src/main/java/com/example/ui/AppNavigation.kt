package com.example.ui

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
import com.aistudio.pocketpal.shared.EvolutionStage
import com.example.R
import com.example.ads.CozyAdBanner
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.LocalPetGateway
import com.example.data.PetLocalCache
import com.example.data.PetRepository
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

const val ROUTE_HABITAT = "habitat"
const val ROUTE_SHOP = "shop"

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
  val selectedSlotId by petViewModel.selectedSlotId.collectAsStateWithLifecycle()
  val adoptingSlotId by petViewModel.adoptingSlotId.collectAsStateWithLifecycle()
  val isBusy by petViewModel.isBusy.collectAsStateWithLifecycle()
  val feedback by petViewModel.feedbackMessage.collectAsStateWithLifecycle()
  val floatingPopup by petViewModel.floatingPopup.collectAsStateWithLifecycle()
  val actionBounce by petViewModel.actionBounce.collectAsStateWithLifecycle()
  val evolvedTo by petViewModel.evolvedTo.collectAsStateWithLifecycle()
  val hasResetPin by petViewModel.hasResetPinState.collectAsStateWithLifecycle()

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
              eggStartMillis = activeEggStartMillis,
              timeOffsetMillis = timeOffsetMillis,
              bakedOffsetMillis = bakedOffsetMillis,
              isBusy = isBusy,
              isGuestMode = isGuestMode,
              onSelectPetSlot = petViewModel::selectPetSlot,
              onStartAdoptSlot = petViewModel::startAdoptingInSlot,
              onCancelAdopt = petViewModel::cancelAdoption,
              onAdvanceTime = { deltaMillis ->
                scope.launch { localCache.advanceTimeOffset(deltaMillis) }
              },
              onResetTimeOffset = {
                scope.launch { localCache.resetTimeOffset() }
              },
              onSetSickForTesting = petViewModel::setPetSickForTesting,
              onSaveResetPin = petViewModel::saveResetPin,
              onResetPetWithPin = petViewModel::resetPetWithPin,
              onHatchPet = petViewModel::hatchPet,
              onCompleteEggHatch = petViewModel::completeEggHatch,
              onCareAction = petViewModel::performCare,
              onFeedFood = petViewModel::feedPet,
              onMiniGameReward = { gameName, coins ->
                petViewModel.recordMiniGameReward(gameName, coins)
              },
              onOpenShop = { onNavigate(ROUTE_SHOP) },
              onRenamePet = petViewModel::renamePet,
              onDismissEvolution = petViewModel::dismissEvolutionDialog,
              onSignOut = onSignOut,
            )
          }
          composable(ROUTE_SHOP) {
            ShopScreen(
              pet = activePet,
              isBusy = isBusy,
              onBuyOrEquipAccessory = petViewModel::buyOrEquipAccessory,
              onBuyOrEquipTheme = petViewModel::buyOrEquipTheme,
              onRewardedAdEarned = petViewModel::grantRewardedAdBonus,
              onShowMessage = petViewModel::showMessage,
              onBack = onNavigateBackToHabitat,
            )
          }
        }
      }
    }
  }
}
