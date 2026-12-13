package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.LocalPetGateway
import com.example.data.PetLocalCache
import com.example.data.PetRepository
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

const val ROUTE_HABITAT = "habitat"
const val ROUTE_ARCADE = "arcade"
const val ROUTE_SHOP = "shop"
const val ROUTE_JOURNAL = "journal"

private data class NavTab(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
)

private val navTabs = listOf(
  NavTab(ROUTE_HABITAT, R.string.nav_habitat, Icons.Filled.Home, Icons.Outlined.Home, "tab_habitat"),
  NavTab(ROUTE_ARCADE, R.string.nav_arcade, Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "tab_arcade"),
  NavTab(ROUTE_SHOP, R.string.nav_shop, Icons.Filled.Storefront, Icons.Outlined.Storefront, "tab_shop"),
  NavTab(ROUTE_JOURNAL, R.string.nav_journal, Icons.Filled.AutoStories, Icons.Outlined.AutoStories, "tab_journal"),
)

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val localCache = remember(context) { PetLocalCache(context.applicationContext) }
  val nightLampEnabled by localCache.nightLampFlow.collectAsStateWithLifecycle(initialValue = false)
  val guestTestMode by localCache.guestTestModeFlow.collectAsStateWithLifecycle(initialValue = false)
  val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

  MyApplicationTheme(darkTheme = nightLampEnabled) {
    val user = currentUser
    when {
      user != null -> {
        key(user.uid) {
          MainShell(
            currentUserId = user.uid,
            isGuestMode = false,
            nightLampEnabled = nightLampEnabled,
          )
        }
      }
      guestTestMode -> {
        key(GUEST_USER_ID) {
          MainShell(
            currentUserId = GUEST_USER_ID,
            isGuestMode = true,
            nightLampEnabled = nightLampEnabled,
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
  nightLampEnabled: Boolean,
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
          localCache = cache,
          currentUserId = currentUserId,
        )
      }
    },
  )

  val petState by petViewModel.petState.collectAsStateWithLifecycle()
  val logs by petViewModel.logsState.collectAsStateWithLifecycle()
  val isBusy by petViewModel.isBusy.collectAsStateWithLifecycle()
  val feedback by petViewModel.feedbackMessage.collectAsStateWithLifecycle()
  val floatingPopup by petViewModel.floatingPopup.collectAsStateWithLifecycle()
  val actionBounce by petViewModel.actionBounce.collectAsStateWithLifecycle()
  val evolvedTo by petViewModel.evolvedTo.collectAsStateWithLifecycle()

  LaunchedEffect(feedback) {
    val msg = feedback
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      petViewModel.dismissFeedback()
    }
  }

  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HABITAT

  val onNavigate: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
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

  val activePet = (petState as? UiState.Success)?.data

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useRail) {
          NavigationBar(windowInsets = WindowInsets.navigationBars) {
            navTabs.forEach { tab ->
              val selected = currentRoute == tab.route
              val label = stringResource(tab.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag(tab.tag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useRail) {
          NavigationRail {
            navTabs.forEach { tab ->
              val selected = currentRoute == tab.route
              val label = stringResource(tab.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { onNavigate(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag(tab.tag),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          NavHost(
            navController = navController,
            startDestination = ROUTE_HABITAT,
          ) {
            composable(ROUTE_HABITAT) {
              HabitatScreen(
                petState = petState,
                actionBounce = actionBounce,
                floatingPopup = floatingPopup,
                evolvedTo = evolvedTo,
                isBusy = isBusy,
                nightLampEnabled = nightLampEnabled,
                isGuestMode = isGuestMode,
                onToggleNightLamp = petViewModel::toggleNightLamp,
                onHatchPet = petViewModel::hatchPet,
                onCareAction = petViewModel::performCare,
                onClaimDailyCheckIn = petViewModel::claimDailyCheckIn,
                onRenamePet = petViewModel::renamePet,
                onDismissEvolution = petViewModel::dismissEvolutionDialog,
                onSignOut = onSignOut,
              )
            }
            composable(ROUTE_ARCADE) {
              ArcadeScreen(
                pet = activePet,
                onRewardEarned = petViewModel::recordMiniGameReward,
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
              )
            }
            composable(ROUTE_JOURNAL) {
              JournalScreen(
                pet = activePet,
                logs = logs,
              )
            }
          }
        }
      }
    }
  }
}
