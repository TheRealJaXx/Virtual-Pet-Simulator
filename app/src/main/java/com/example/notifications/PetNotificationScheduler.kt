package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.aistudio.pocketpal.shared.DailyCheckInEngine
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.StatDecayEngine
import com.example.MainActivity
import com.example.R
import com.example.data.PetLocalCache
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class PetCareAlert(
  val title: String,
  val body: String,
  val notificationId: Int,
)

object PetNotificationPolicy {
  const val MAX_PER_DAY = 3
  const val QUIET_START_HOUR = 22
  const val QUIET_END_HOUR = 8

  fun isQuietHours(hourOfDay: Int): Boolean =
    hourOfDay >= QUIET_START_HOUR || hourOfDay < QUIET_END_HOUR

  fun delayUntilAllowedMillis(nowMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
    val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
    val hour = cal.get(Calendar.HOUR_OF_DAY)
    if (!isQuietHours(hour)) return 0L
    if (hour >= QUIET_START_HOUR) {
      cal.add(Calendar.DAY_OF_YEAR, 1)
    }
    cal.set(Calendar.HOUR_OF_DAY, QUIET_END_HOUR)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return (cal.timeInMillis - nowMillis).coerceAtLeast(60_000L)
  }

  fun canSendToday(countToday: Int): Boolean = countToday < MAX_PER_DAY

  fun evaluateAlert(
    snapshot: PetSnapshot,
    eggStartMillis: Long,
    nowMillis: Long,
  ): PetCareAlert? = when {
    snapshot.stage == EvolutionStage.EGG &&
      eggStartMillis > 0L &&
      (nowMillis - eggStartMillis) >= PetSnapshot.EGG_TOTAL_HATCH_MILLIS -> {
      PetCareAlert(
        title = "Your egg is ready to hatch!",
        body = "${snapshot.name} is wiggling and ready to meet you.",
        notificationId = 1001,
      )
    }
    snapshot.stage != EvolutionStage.EGG && snapshot.isSitterActive(nowMillis) -> null
    snapshot.stage != EvolutionStage.EGG && snapshot.sick -> {
      PetCareAlert(
        title = "${snapshot.name} feels sick!",
        body = "Open PocketPal to give ${snapshot.name} medicine.",
        notificationId = 1002,
      )
    }
    snapshot.stage != EvolutionStage.EGG && snapshot.poopPresent -> {
      PetCareAlert(
        title = "Cleanup needed",
        body = "${snapshot.name} left a mess in the habitat!",
        notificationId = 1003,
      )
    }
    snapshot.stage != EvolutionStage.EGG && snapshot.hunger < 40 -> {
      PetCareAlert(
        title = "${snapshot.name} is hungry",
        body = "Hunger is down to ${snapshot.hunger}%. Time for a snack!",
        notificationId = 1004,
      )
    }
    else -> null
  }

  fun sitterEndingSoonDelayMillis(sitterUntilMillis: Long, nowMillis: Long): Long? {
    val triggerAt = sitterUntilMillis - PetSnapshot.SITTER_REMINDER_BEFORE_EXPIRY_MILLIS
    return if (sitterUntilMillis > nowMillis && triggerAt > nowMillis) {
      triggerAt - nowMillis
    } else {
      null
    }
  }
}

class PetNotificationWorker(
  appContext: Context,
  params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

  override suspend fun doWork(): Result {
    val cache = PetLocalCache(applicationContext)
    if (!cache.isNotificationsEnabled()) return Result.success()
    if (!PetNotificationScheduler.hasPermission(applicationContext)) return Result.success()

    val now = System.currentTimeMillis()
    val tz = TimeZone.getDefault()
    val quietDelay = PetNotificationPolicy.delayUntilAllowedMillis(now, tz)
    if (quietDelay > 0L) {
      PetNotificationScheduler.scheduleDeferredCheck(applicationContext, quietDelay)
      return Result.success()
    }

    val todayEpochDay = DailyCheckInEngine.localEpochDay(now, tz.getOffset(now).toLong())
    val sentToday = cache.readNotificationDailyCount(todayEpochDay)
    if (!PetNotificationPolicy.canSendToday(sentToday)) return Result.success()

    val primarySnapshot = cache.readSnapshotOrNull() ?: return Result.success()
    val lastActiveAt = cache.readLastActiveAtMillis()
    val virtualNow = cache.currentVirtualTimeMillis()
    val decay = cache.readUnconsumedDecay(PetSnapshot.PET_SLOT_IDS.first())
    val hydrated = primarySnapshot.copy(
      unconsumedHungerMs = decay.hungerMs,
      unconsumedHygieneMs = decay.hygieneMs,
      unconsumedHappinessMs = decay.happinessMs,
      unconsumedEnergyMs = decay.energyMs,
    )
    val evaluated = StatDecayEngine.applyElapsedDecay(
      snapshot = hydrated,
      nowMillis = virtualNow,
      lastActiveAtMillis = lastActiveAt,
    )
    val eggStart = if (evaluated.stage == EvolutionStage.EGG) {
      cache.ensureEggStartMillis(PetSnapshot.PET_SLOT_IDS.first(), virtualNow)
    } else {
      0L
    }

    val alert = PetNotificationPolicy.evaluateAlert(
      snapshot = evaluated,
      eggStartMillis = eggStart,
      nowMillis = virtualNow,
    ) ?: return Result.success()

    PetNotificationScheduler.postAlert(applicationContext, alert)
    cache.recordNotificationSent(todayEpochDay)
    return Result.success()
  }
}

class SitterEndingSoonWorker(
  appContext: Context,
  params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

  override suspend fun doWork(): Result {
    val cache = PetLocalCache(applicationContext)
    if (!cache.isNotificationsEnabled()) return Result.success()
    if (!PetNotificationScheduler.hasPermission(applicationContext)) return Result.success()

    val now = System.currentTimeMillis()
    val tz = TimeZone.getDefault()
    if (PetNotificationPolicy.isQuietHours(Calendar.getInstance(tz).get(Calendar.HOUR_OF_DAY))) {
      return Result.success()
    }
    val todayEpochDay = DailyCheckInEngine.localEpochDay(now, tz.getOffset(now).toLong())
    val sentToday = cache.readNotificationDailyCount(todayEpochDay)
    if (!PetNotificationPolicy.canSendToday(sentToday)) return Result.success()

    val petName = inputData.getString(KEY_PET_NAME)?.takeIf { it.isNotBlank() } ?: "your pet"
    val sitterUntil = inputData.getLong(KEY_SITTER_UNTIL_MILLIS, 0L)
    val virtualNow = cache.currentVirtualTimeMillis()
    if (sitterUntil <= virtualNow) return Result.success()

    PetNotificationScheduler.postAlert(
      applicationContext,
      PetCareAlert(
        title = "Sitter finishing soon",
        body = "Your pet sitter leaves $petName in about 15 minutes!",
        notificationId = 1005,
      ),
    )
    cache.recordNotificationSent(todayEpochDay)
    return Result.success()
  }

  companion object {
    const val KEY_PET_NAME = "pet_name"
    const val KEY_SITTER_UNTIL_MILLIS = "sitter_until_millis"
  }
}

object PetNotificationScheduler {
  const val CHANNEL_ID = "pocketpal_alerts"
  private const val UNIQUE_PERIODIC_WORK = "pocketpal_care_alerts_periodic"
  private const val UNIQUE_DEFERRED_WORK = "pocketpal_care_alerts_deferred"
  private const val UNIQUE_SITTER_REMINDER_WORK = "pocketpal_sitter_ending_soon"

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      val channel = NotificationChannel(
        CHANNEL_ID,
        context.getString(R.string.notification_channel_name),
        NotificationManager.IMPORTANCE_DEFAULT,
      ).apply {
        description = context.getString(R.string.notification_channel_desc)
      }
      manager.createNotificationChannel(channel)
    }
  }

  fun hasPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
    } else {
      NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
  }

  fun cancelAllOnAppOpen(context: Context) {
    runCatching {
      WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_PERIODIC_WORK)
      WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_DEFERRED_WORK)
      WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_SITTER_REMINDER_WORK)
    }
    runCatching {
      NotificationManagerCompat.from(context).cancelAll()
    }
  }

  fun scheduleSitterEndingSoon(
    context: Context,
    petName: String,
    sitterUntilMillis: Long,
    virtualNowMillis: Long,
  ) {
    val delayMs = PetNotificationPolicy.sitterEndingSoonDelayMillis(sitterUntilMillis, virtualNowMillis)
      ?: return
    ensureChannel(context)
    val request = OneTimeWorkRequestBuilder<SitterEndingSoonWorker>()
      .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
      .setInputData(
        workDataOf(
          SitterEndingSoonWorker.KEY_PET_NAME to petName,
          SitterEndingSoonWorker.KEY_SITTER_UNTIL_MILLIS to sitterUntilMillis,
        )
      )
      .build()
    runCatching {
      WorkManager.getInstance(context).enqueueUniqueWork(
        UNIQUE_SITTER_REMINDER_WORK,
        ExistingWorkPolicy.REPLACE,
        request,
      )
    }
  }

  fun schedulePeriodicChecks(context: Context) {
    ensureChannel(context)
    val initialDelayMs = PetNotificationPolicy.delayUntilAllowedMillis(System.currentTimeMillis())
      .coerceAtLeast(TimeUnit.MINUTES.toMillis(20))
    val request = PeriodicWorkRequestBuilder<PetNotificationWorker>(30, TimeUnit.MINUTES)
      .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
      .build()
    runCatching {
      WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        UNIQUE_PERIODIC_WORK,
        ExistingPeriodicWorkPolicy.UPDATE,
        request,
      )
    }
  }

  internal fun scheduleDeferredCheck(context: Context, delayMillis: Long) {
    val request = OneTimeWorkRequestBuilder<PetNotificationWorker>()
      .setInitialDelay(delayMillis.coerceAtLeast(60_000L), TimeUnit.MILLISECONDS)
      .build()
    runCatching {
      WorkManager.getInstance(context).enqueueUniqueWork(
        UNIQUE_DEFERRED_WORK,
        ExistingWorkPolicy.REPLACE,
        request,
      )
    }
  }

  internal fun postAlert(context: Context, alert: PetCareAlert) {
    ensureChannel(context)
    val intent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pendingIntent = PendingIntent.getActivity(
      context,
      alert.notificationId,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentTitle(alert.title)
      .setContentText(alert.body)
      .setContentIntent(pendingIntent)
      .setAutoCancel(true)
      .setPriority(NotificationCompat.PRIORITY_DEFAULT)
      .build()
    if (hasPermission(context)) {
      runCatching {
        NotificationManagerCompat.from(context).notify(alert.notificationId, notification)
      }
    }
  }
}
