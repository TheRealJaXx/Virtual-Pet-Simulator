package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.ads.AdConsentManager
import com.example.data.PetLocalCache
import com.example.notifications.PetNotificationScheduler
import com.example.ui.AppNavigation
import com.example.ui.ProvidePetSpriteSheets
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    PetNotificationScheduler.ensureChannel(applicationContext)
    PetNotificationScheduler.cancelAllOnAppOpen(applicationContext)
    AdConsentManager.gatherConsent(this)
    setContent {
      ProvidePetSpriteSheets {
        AppNavigation()
      }
    }
  }

  override fun onResume() {
    super.onResume()
    PetNotificationScheduler.cancelAllOnAppOpen(applicationContext)
  }

  override fun onStop() {
    super.onStop()
    val appCtx = applicationContext
    lifecycleScope.launch {
      val cache = PetLocalCache(appCtx)
      val virtualNow = cache.currentVirtualTimeMillis()
      cache.setLastActiveAtMillis(virtualNow)
      if (cache.isNotificationsEnabled()) {
        PetNotificationScheduler.schedulePeriodicChecks(appCtx)
        val primary = cache.readSnapshotOrNull()
        if (primary != null && primary.isSitterActive(virtualNow)) {
          PetNotificationScheduler.scheduleSitterEndingSoon(
            context = appCtx,
            petName = primary.name,
            sitterUntilMillis = primary.sitterUntilMillis,
            virtualNowMillis = virtualNow,
          )
        }
      }
      com.example.widget.PocketPalWidgetUpdater.refreshAllAsync(appCtx)
    }
  }
}
