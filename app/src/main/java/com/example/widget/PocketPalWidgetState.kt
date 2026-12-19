package com.example.widget

import android.content.Context
import com.aistudio.pocketpal.shared.BalanceConfig
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.StatDecayEngine
import com.example.R
import com.example.data.PetLocalCache
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.first
import java.util.Date

/**
 * The four care options displayed on the monochrome PocketPal widget LCD.
 * Intentionally limited so deeper play, shop, goals, stats, and album stay inside the app.
 */
enum class WidgetMenuOption(
  val shortLabel: String,
  val contentDescription: String,
) {
  FOOD("FEED", "Feed pet"),
  MEDICINE("MEDS", "Give medicine"),
  CLEANUP("CLEAN", "Clean mess"),
  LIGHT("LIGHT", "Toggle light for sleep or wake");

  companion object {
    fun fromIndex(index: Int): WidgetMenuOption {
      val list = entries
      val wrapped = ((index % list.size) + list.size) % list.size
      return list[wrapped]
    }

    fun nextIndex(currentIndex: Int): Int {
      val size = entries.size
      return ((currentIndex + 1) % size + size) % size
    }

    fun previousIndex(currentIndex: Int): Int {
      val size = entries.size
      return ((currentIndex - 1) % size + size) % size
    }
  }
}

data class WidgetRenderState(
  val selectedOption: WidgetMenuOption,
  val snapshot: PetSnapshot?,
  val feedbackMessage: String?,
  val virtualNowMillis: Long,
)

object PocketPalWidgetPrefs {
  private const val PREFS_NAME = "pocket_pal_widget_prefs"
  private const val KEY_SELECTED_INDEX = "selected_index"
  private const val KEY_FEEDBACK_TEXT = "feedback_text"
  private const val KEY_FEEDBACK_UNTIL = "feedback_until_ms"
  private const val FEEDBACK_DURATION_MS = 8_000L

  private fun prefs(context: Context) =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun getSelectedIndex(context: Context): Int =
    prefs(context).getInt(KEY_SELECTED_INDEX, 0).let {
      ((it % WidgetMenuOption.entries.size) + WidgetMenuOption.entries.size) % WidgetMenuOption.entries.size
    }

  fun setSelectedIndex(context: Context, index: Int) {
    val wrapped = WidgetMenuOption.fromIndex(index).ordinal
    prefs(context).edit().putInt(KEY_SELECTED_INDEX, wrapped).apply()
  }

  fun cycleLeft(context: Context): WidgetMenuOption {
    val next = WidgetMenuOption.previousIndex(getSelectedIndex(context))
    setSelectedIndex(context, next)
    clearFeedback(context)
    return WidgetMenuOption.fromIndex(next)
  }

  fun cycleRight(context: Context): WidgetMenuOption {
    val next = WidgetMenuOption.nextIndex(getSelectedIndex(context))
    setSelectedIndex(context, next)
    clearFeedback(context)
    return WidgetMenuOption.fromIndex(next)
  }

  fun setFeedback(context: Context, message: String, nowRealMillis: Long = System.currentTimeMillis()) {
    prefs(context).edit()
      .putString(KEY_FEEDBACK_TEXT, message.uppercase().take(16))
      .putLong(KEY_FEEDBACK_UNTIL, nowRealMillis + FEEDBACK_DURATION_MS)
      .apply()
  }

  fun getActiveFeedback(context: Context, nowRealMillis: Long = System.currentTimeMillis()): String? {
    val p = prefs(context)
    val until = p.getLong(KEY_FEEDBACK_UNTIL, 0L)
    if (until <= nowRealMillis) return null
    return p.getString(KEY_FEEDBACK_TEXT, null)?.takeIf { it.isNotBlank() }
  }

  fun clearFeedback(context: Context): Boolean {
    val hadFeedback = getActiveFeedback(context) != null
    prefs(context).edit()
      .remove(KEY_FEEDBACK_TEXT)
      .remove(KEY_FEEDBACK_UNTIL)
      .apply()
    return hadFeedback
  }
}

object WidgetCareExecutor {

  suspend fun loadRenderState(context: Context): WidgetRenderState {
    val appCtx = context.applicationContext
    val cache = PetLocalCache(appCtx)
    val virtualNow = cache.currentVirtualTimeMillis()
    val lastActiveAt = cache.readLastActiveAtMillis()
    val selected = WidgetMenuOption.fromIndex(PocketPalWidgetPrefs.getSelectedIndex(appCtx))
    val feedback = PocketPalWidgetPrefs.getActiveFeedback(appCtx)
    val pair = cache.readActiveSnapshotWithSlot()
    val decayed = pair?.second?.let { raw ->
      StatDecayEngine.applyElapsedDecay(
        snapshot = raw,
        nowMillis = virtualNow,
        lastActiveAtMillis = lastActiveAt,
      )
    }
    return WidgetRenderState(
      selectedOption = selected,
      snapshot = decayed,
      feedbackMessage = feedback,
      virtualNowMillis = virtualNow,
    )
  }

  suspend fun executeSelected(context: Context): String {
    val option = WidgetMenuOption.fromIndex(PocketPalWidgetPrefs.getSelectedIndex(context))
    return executeOption(context, option)
  }

  suspend fun executeOption(context: Context, option: WidgetMenuOption): String {
    val appCtx = context.applicationContext
    val cache = PetLocalCache(appCtx)
    val pair = cache.readActiveSnapshotWithSlot()
    if (pair == null) {
      val msg = "OPEN APP!"
      PocketPalWidgetPrefs.setFeedback(appCtx, msg)
      return msg
    }

    val (slotId, rawSnapshot) = pair
    val virtualNow = cache.currentVirtualTimeMillis()
    val lastActiveAt = cache.readLastActiveAtMillis()
    val current = StatDecayEngine.applyElapsedDecay(
      snapshot = rawSnapshot,
      nowMillis = virtualNow,
      lastActiveAtMillis = lastActiveAt,
    )

    if (current.stage == EvolutionStage.EGG) {
      val msg = "HATCH IN APP"
      PocketPalWidgetPrefs.setFeedback(appCtx, msg)
      return msg
    }

    val action = when (option) {
      WidgetMenuOption.LIGHT -> if (current.sleeping) PetCareAction.WAKE else PetCareAction.SLEEP
      WidgetMenuOption.FOOD -> {
        if (current.sleeping) {
          val msg = "SLEEPING!"
          PocketPalWidgetPrefs.setFeedback(appCtx, msg)
          return msg
        }
        if (current.hunger >= 90) {
          val msg = "NOT HUNGRY"
          PocketPalWidgetPrefs.setFeedback(appCtx, msg)
          return msg
        }
        PetCareAction.FEED
      }
      WidgetMenuOption.MEDICINE -> {
        if (current.sleeping) {
          val msg = "SLEEPING!"
          PocketPalWidgetPrefs.setFeedback(appCtx, msg)
          return msg
        }
        if (!current.sick) {
          val msg = "NOT SICK!"
          PocketPalWidgetPrefs.setFeedback(appCtx, msg)
          return msg
        }
        PetCareAction.HEALTH
      }
      WidgetMenuOption.CLEANUP -> {
        if (current.sleeping) {
          val msg = "SLEEPING!"
          PocketPalWidgetPrefs.setFeedback(appCtx, msg)
          return msg
        }
        if (current.poopCount <= 0) {
          val msg = "ALL CLEAN!"
          PocketPalWidgetPrefs.setFeedback(appCtx, msg)
          return msg
        }
        PetCareAction.CLEAN
      }
    }

    val outcome = StatDecayEngine.applyCareAction(
      snapshot = current,
      action = action,
      nowMillis = virtualNow,
      lastActiveAtMillis = lastActiveAt,
      awardCleanHappiness = true,
    )
    val updated = outcome.updated

    // Persist locally (updates both multi-pet slot list if local & primary summary keys)
    cache.saveSnapshot(updated)
    cache.saveUnconsumedDecay(slotId, updated)
    cache.markBakedOffsetMatchesCurrentTimeOffset()
    cache.setLastActiveAtMillis(virtualNow)

    val localPets = cache.readLocalPets()
    val matchingLocal = localPets.firstOrNull {
      PetLocalCache.normalizeSlotId(it.docId) == PetLocalCache.normalizeSlotId(slotId)
    }
    if (matchingLocal != null) {
      cache.saveLocalProfile(
        matchingLocal.copy(
          stage = updated.stage.name,
          xp = updated.xp.toLong(),
          coins = updated.coins.toLong(),
          hunger = updated.hunger.toLong(),
          hygiene = updated.hygiene.toLong(),
          energy = updated.energy.toLong(),
          happiness = updated.happiness.toLong(),
          health = updated.health.toLong(),
          education = updated.education.toLong(),
          music = updated.music.toLong(),
          sleeping = updated.sleeping,
          poopPresent = updated.poopPresent,
          poopCount = updated.poopCount.toLong(),
          poopCreatedAtMillis = updated.poopCreatedAtMillis,
          lastPoopAtMillis = updated.lastPoopAtMillis,
          lowHungerSinceMillis = updated.lowHungerSinceMillis,
          sick = updated.sick,
          sickDosesRemaining = updated.sickDosesRemaining.toLong(),
          updatedAt = Timestamp(Date()),
        )
      )
    }

    val isGuest = cache.guestTestModeFlow.first()
    if (!isGuest) {
      syncActionToFirestoreIfSignedIn(appCtx, slotId, updated)
    } else {
      cache.appendLocalLog(
        actionType = action.wireName,
        title = outcome.logTitle.take(80),
        coinsDelta = outcome.coinsGained,
        xpDelta = 0,
      )
    }

    val msg = when (action) {
      PetCareAction.FEED -> "YUM! FED!"
      PetCareAction.HEALTH -> if (!updated.sick) {
        "CURED!"
      } else {
        "MEDS ${updated.sickDosesRemaining}/${BalanceConfig.MAX_SICK_DOSES}"
      }
      PetCareAction.CLEAN -> if (updated.poopCount == 0) {
        "ALL CLEAN!"
      } else {
        "CLEAN ${updated.poopCount}/${BalanceConfig.MAX_POOP_COUNT}"
      }
      PetCareAction.SLEEP -> "LIGHTS OFF"
      PetCareAction.WAKE -> "GOOD MORNING"
      else -> "DONE!"
    }
    PocketPalWidgetPrefs.setFeedback(appCtx, msg)
    return msg
  }

  private fun syncActionToFirestoreIfSignedIn(
    context: Context,
    slotId: String,
    s: PetSnapshot,
  ) {
    runCatching {
      if (FirebaseApp.getApps(context).isEmpty()) return
      val user = Firebase.auth.currentUser ?: return
      val db = FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
      val cleanSlot = if (slotId in PetSnapshot.PET_SLOT_IDS) slotId else PetSnapshot.PET_SLOT_IDS.first()
      db.collection("users").document(user.uid).collection("pet").document(cleanSlot)
        .update(
          mapOf(
            "stage" to s.stage.name,
            "xp" to s.xp.toLong(),
            "coins" to s.coins.toLong(),
            "hunger" to s.hunger.toLong(),
            "hygiene" to s.hygiene.toLong(),
            "energy" to s.energy.toLong(),
            "happiness" to s.happiness.toLong(),
            "health" to s.health.toLong(),
            "education" to s.education.toLong(),
            "music" to s.music.toLong(),
            "sleeping" to s.sleeping,
            "poopPresent" to s.poopPresent,
            "poopCount" to s.poopCount.toLong(),
            "poopCreatedAtMillis" to s.poopCreatedAtMillis,
            "lastPoopAtMillis" to s.lastPoopAtMillis,
            "lowHungerSinceMillis" to s.lowHungerSinceMillis,
            "sick" to s.sick,
            "sickDosesRemaining" to s.sickDosesRemaining.toLong(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
    }
  }
}
