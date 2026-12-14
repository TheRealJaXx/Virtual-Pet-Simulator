package com.example.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private tailrec fun Context?.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}

object AdMobManager {
  private const val TAG = "AdMobManager"
  private val initScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val initLock = Any()
  private var initDeferred: CompletableDeferred<Boolean>? = null

  suspend fun ensureInitialized(context: Context): Boolean {
    val existing = synchronized(initLock) {
      val current = initDeferred
      if (current != null) {
        current to false
      } else {
        CompletableDeferred<Boolean>().also { initDeferred = it } to true
      }
    }
    val deferred = existing.first
    val isStarter = existing.second
    if (isStarter) {
      val appCtx = context.applicationContext
      initScope.launch {
        try {
          MobileAds.initialize(appCtx) {
            Log.d(TAG, "MobileAds initialized")
            deferred.complete(true)
          }
        } catch (e: CancellationException) {
          deferred.complete(false)
          throw e
        } catch (e: Exception) {
          Log.w(TAG, "MobileAds initialization skipped: ${e.message}")
          deferred.complete(false)
        }
      }
    }
    return try {
      deferred.await()
    } catch (_: Exception) {
      false
    }
  }
}

@Composable
fun CozyAdBanner(
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val unitId = remember {
    BuildConfig.ADMOB_BANNER_AD_UNIT_ID.ifBlank { "ca-app-pub-3940256099942544/9214589741" }
  }
  var adLoaded by remember { mutableStateOf(false) }
  var bannerView by remember { mutableStateOf<AdView?>(null) }
  var isDisposed by remember { mutableStateOf(false) }

  DisposableEffect(Unit) {
    isDisposed = false
    onDispose {
      isDisposed = true
      runCatching { bannerView?.destroy() }
      bannerView = null
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 52.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
      contentAlignment = Alignment.Center,
    ) {
      if (!adLoaded) {
        Text(
          text = "Free-to-play sponsor banner",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(vertical = 12.dp),
        )
      }
      AndroidView(
        factory = { ctx ->
          runCatching {
            AdView(ctx).apply {
              setAdSize(AdSize.BANNER)
              adUnitId = unitId
              adListener = object : AdListener() {
                override fun onAdLoaded() {
                  adLoaded = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                  adLoaded = false
                  Log.d("AdMobBanner", "Banner ad not loaded: ${error.message}")
                }
              }
            }.also { view ->
              bannerView = view
              scope.launch {
                if (AdMobManager.ensureInitialized(ctx) && !isDisposed) {
                  withContext(Dispatchers.Main) {
                    if (!isDisposed) {
                      runCatching { view.loadAd(AdRequest.Builder().build()) }
                    }
                  }
                }
              }
            }
          }.getOrElse { err ->
            Log.w("AdMobBanner", "Banner view skipped: ${err.message}")
            android.widget.Space(ctx)
          }
        },
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

class RewardedAdController(
  private val context: Context,
  private val scope: CoroutineScope,
) {
  private var rewardedAd: RewardedAd? = null
  var isReady by mutableStateOf(false)
    private set
  var isLoading by mutableStateOf(false)
    private set

  private val unitId: String =
    BuildConfig.ADMOB_REWARDED_AD_UNIT_ID.ifBlank { "ca-app-pub-3940256099942544/5224354917" }

  fun preload() {
    if (isLoading || rewardedAd != null) return
    isLoading = true
    val appCtx = context.applicationContext
    scope.launch {
      try {
        val ready = AdMobManager.ensureInitialized(appCtx)
        if (!ready) {
          isLoading = false
          isReady = false
          return@launch
        }
        withContext(Dispatchers.Main) {
          RewardedAd.load(
            appCtx,
            unitId,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
              override fun onAdLoaded(ad: RewardedAd) {
                rewardedAd = ad
                isReady = true
                isLoading = false
              }

              override fun onAdFailedToLoad(error: LoadAdError) {
                rewardedAd = null
                isReady = false
                isLoading = false
                Log.d("RewardedAd", "Failed to load rewarded ad: ${error.message}")
              }
            },
          )
        }
      } catch (e: CancellationException) {
        isLoading = false
        throw e
      } catch (_: Exception) {
        isLoading = false
        isReady = false
      }
    }
  }

  fun show(
    onRewardEarned: () -> Unit,
    onUnavailable: (String) -> Unit,
  ) {
    val activity = context.findActivity()
    val ad = rewardedAd
    if (activity == null || ad == null) {
      onUnavailable("Ad is still warming up—try again in a moment!")
      preload()
      return
    }
    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
      override fun onAdDismissedFullScreenContent() {
        rewardedAd = null
        isReady = false
        preload()
      }

      override fun onAdFailedToShowFullScreenContent(error: AdError) {
        rewardedAd = null
        isReady = false
        onUnavailable("Could not display ad right now.")
        preload()
      }
    }
    ad.show(activity) {
      onRewardEarned()
    }
  }
}

@Composable
fun rememberRewardedAdController(): RewardedAdController {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val controller = remember(context, scope) { RewardedAdController(context, scope) }
  DisposableEffect(controller) {
    controller.preload()
    onDispose { }
  }
  return controller
}
