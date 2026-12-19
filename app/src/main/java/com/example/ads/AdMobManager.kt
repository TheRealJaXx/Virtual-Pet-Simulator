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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

private tailrec fun Context?.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}

object AdConsentManager {
  private const val TAG = "AdConsentManager"
  private val consentRequested = AtomicBoolean(false)

  private val _canRequestAds = MutableStateFlow(false)
  val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

  private val _consentResolved = MutableStateFlow(false)
  val consentResolved: StateFlow<Boolean> = _consentResolved.asStateFlow()

  fun gatherConsent(activity: Activity, onComplete: (Boolean) -> Unit = {}) {
    if (!AdMobManager.hasConfiguredAdAppId()) {
      _canRequestAds.value = false
      _consentResolved.value = true
      onComplete(false)
      return
    }
    val consentInformation = runCatching {
      UserMessagingPlatform.getConsentInformation(activity)
    }.getOrElse { err ->
      Log.w(TAG, "UMP unavailable: ${err.message}")
      _canRequestAds.value = false
      _consentResolved.value = true
      onComplete(false)
      return
    }

    if (consentInformation.canRequestAds()) {
      _canRequestAds.value = true
    }

    if (!consentRequested.compareAndSet(false, true)) {
      val allowed = consentInformation.canRequestAds()
      _canRequestAds.value = allowed
      onComplete(allowed)
      return
    }

    val params = ConsentRequestParameters.Builder()
      .setTagForUnderAgeOfConsent(false)
      .build()

    consentInformation.requestConsentInfoUpdate(
      activity,
      params,
      {
        UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
          if (formError != null) {
            Log.w(TAG, "UMP consent form warning: ${formError.message}")
          }
          val allowed = consentInformation.canRequestAds()
          _canRequestAds.value = allowed
          _consentResolved.value = true
          onComplete(allowed)
        }
      },
      { requestError ->
        Log.w(TAG, "UMP consent info update failed: ${requestError.message}")
        val allowed = consentInformation.canRequestAds()
        _canRequestAds.value = allowed
        _consentResolved.value = true
        onComplete(allowed)
      },
    )
  }
}

object AdMobManager {
  private const val TAG = "AdMobManager"
  private const val GOOGLE_TEST_PUBLISHER_PREFIX = "ca-app-pub-3940256099942544"
  private const val DEBUG_TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/9214589741"
  private const val DEBUG_TEST_REWARDED_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"

  private val initScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val initLock = Any()
  private var initDeferred: CompletableDeferred<Boolean>? = null

  fun isTestAdId(id: String): Boolean = id.startsWith(GOOGLE_TEST_PUBLISHER_PREFIX)

  fun hasConfiguredAdAppId(): Boolean {
    val appId = BuildConfig.ADMOB_APP_ID.trim()
    return if (BuildConfig.DEBUG) {
      true
    } else {
      appId.isNotBlank() && !isTestAdId(appId)
    }
  }

  fun resolveBannerUnitId(): String? {
    val configured = BuildConfig.ADMOB_BANNER_AD_UNIT_ID.trim()
    return if (BuildConfig.DEBUG) {
      configured.ifBlank { DEBUG_TEST_BANNER_UNIT_ID }
    } else {
      configured.takeIf { it.isNotBlank() && !isTestAdId(it) }
    }
  }

  fun resolveRewardedUnitId(): String? {
    val configured = BuildConfig.ADMOB_REWARDED_AD_UNIT_ID.trim()
    return if (BuildConfig.DEBUG) {
      configured.ifBlank { DEBUG_TEST_REWARDED_UNIT_ID }
    } else {
      configured.takeIf { it.isNotBlank() && !isTestAdId(it) }
    }
  }

  suspend fun ensureInitialized(context: Context): Boolean {
    if (!hasConfiguredAdAppId()) return false
    if (!AdConsentManager.canRequestAds.value) return false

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
  val unitId = remember { AdMobManager.resolveBannerUnitId() }
  val canRequestAds by AdConsentManager.canRequestAds.collectAsStateWithLifecycle()

  if (unitId == null) {
    // Release build with no production AdMob unit ID configured: skip ad loading cleanly.
    return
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

  LaunchedEffect(canRequestAds, bannerView) {
    val view = bannerView ?: return@LaunchedEffect
    if (!canRequestAds || isDisposed) return@LaunchedEffect
    if (AdMobManager.ensureInitialized(context) && !isDisposed) {
      withContext(Dispatchers.Main) {
        if (!isDisposed) {
          runCatching { view.loadAd(AdRequest.Builder().build()) }
        }
      }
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
      if (canRequestAds) {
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

  private val unitId: String? = AdMobManager.resolveRewardedUnitId()

  fun preload() {
    val activeUnitId = unitId ?: run {
      isReady = false
      isLoading = false
      return
    }
    if (!AdConsentManager.canRequestAds.value) {
      isReady = false
      isLoading = false
      return
    }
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
            activeUnitId,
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
    if (unitId == null) {
      onUnavailable("Sponsor videos are not configured in this build.")
      return
    }
    val activity = context.findActivity()
    if (!AdConsentManager.canRequestAds.value) {
      if (activity != null) {
        AdConsentManager.gatherConsent(activity) { allowed ->
          if (allowed) preload()
        }
      }
      onUnavailable("Privacy consent is required before loading ads.")
      return
    }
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
  val canRequestAds by AdConsentManager.canRequestAds.collectAsStateWithLifecycle()
  val controller = remember(context, scope) { RewardedAdController(context, scope) }
  DisposableEffect(controller, canRequestAds) {
    if (canRequestAds) {
      controller.preload()
    }
    onDispose { }
  }
  return controller
}
