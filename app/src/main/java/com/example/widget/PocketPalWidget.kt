package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.Button
import androidx.glance.ButtonDefaults
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.StatDecayEngine
import com.aistudio.pocketpal.shared.renderPetWidgetBitmap
import com.example.MainActivity
import com.example.R
import com.example.data.LocalPetGateway
import com.example.data.PetLocalCache
import com.example.wear.WearBridge
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.first

object PocketPalWidgetUpdater {
  private val KEY_REVISION = longPreferencesKey("widget_revision")

  suspend fun refresh(context: Context) {
    val appContext = context.applicationContext
    val manager = GlanceAppWidgetManager(appContext)
    val widget = PocketPalWidget()
    val ids = manager.getGlanceIds(PocketPalWidget::class.java)
    val now = System.currentTimeMillis()
    for (id in ids) {
      updateAppWidgetState(appContext, id) { prefs ->
        prefs[KEY_REVISION] = now
      }
      widget.update(appContext, id)
    }
    if (ids.isEmpty()) {
      widget.updateAll(appContext)
    }
  }
}

class PocketPalWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = PocketPalWidget()
}

class PocketPalWidget : GlanceAppWidget() {

  override val sizeMode: SizeMode = SizeMode.Responsive(
    setOf(DpSize(180.dp, 110.dp), DpSize(250.dp, 140.dp))
  )

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    val cache = PetLocalCache(context.applicationContext)
    val stored = cache.readSnapshotOrNull()
    val snapshot = if (stored != null) {
      StatDecayEngine.applyElapsedDecay(stored, System.currentTimeMillis())
    } else {
      null
    }
    val petBitmap: Bitmap? = snapshot?.let { renderPetWidgetBitmap(it, sizePx = 144) }

    provideContent {
      // Read revision key so state updates trigger recomposition during active sessions
      currentState<androidx.datastore.preferences.core.Preferences>()
      WidgetContent(snapshot = snapshot, petBitmap = petBitmap)
    }
  }

  @Composable
  private fun WidgetContent(
    snapshot: PetSnapshot?,
    petBitmap: Bitmap?,
  ) {
    val bg = ColorProvider(Color(0xFFFFF8EE))
    val cardBg = ColorProvider(Color(0xFFF4E8D5))
    val ink = ColorProvider(Color(0xFF2D241E))
    val muted = ColorProvider(Color(0xFF6B5B50))
    val coral = ColorProvider(Color(0xFFE06D53))
    val mint = ColorProvider(Color(0xFF4E9F76))
    val white = ColorProvider(Color.White)

    Box(
      modifier = GlanceModifier
        .fillMaxSize()
        .background(bg)
        .cornerRadius(20.dp)
        .padding(12.dp)
        .clickable(actionStartActivity<MainActivity>()),
    ) {
      if (snapshot == null || petBitmap == null) {
        Column(
          modifier = GlanceModifier.fillMaxSize(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "PocketPal",
            style = TextStyle(color = ink, fontSize = 16.sp, fontWeight = FontWeight.Bold),
          )
          Spacer(GlanceModifier.height(4.dp))
          Text(
            text = "Tap to hatch your cozy pet!",
            style = TextStyle(color = muted, fontSize = 12.sp),
          )
        }
      } else {
        Row(
          modifier = GlanceModifier.fillMaxSize(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Image(
            provider = ImageProvider(petBitmap),
            contentDescription = "${snapshot.name} pixel pet",
            modifier = GlanceModifier
              .size(84.dp)
              .cornerRadius(14.dp),
          )
          Spacer(GlanceModifier.width(10.dp))
          Column(
            modifier = GlanceModifier.defaultWeight(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              modifier = GlanceModifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = snapshot.name,
                style = TextStyle(color = ink, fontSize = 15.sp, fontWeight = FontWeight.Bold),
                maxLines = 1,
              )
              Spacer(GlanceModifier.width(6.dp))
              Text(
                text = snapshot.mood.badgeText,
                style = TextStyle(color = coral, fontSize = 11.sp, fontWeight = FontWeight.Medium),
              )
            }
            Spacer(GlanceModifier.height(4.dp))
            Box(
              modifier = GlanceModifier
                .fillMaxWidth()
                .background(cardBg)
                .cornerRadius(8.dp)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
              Text(
                text = "HGR ${snapshot.hunger}%  •  HAP ${snapshot.happiness}%  •  ENG ${snapshot.energy}%",
                style = TextStyle(color = muted, fontSize = 11.sp),
                maxLines = 1,
              )
            }
            Spacer(GlanceModifier.height(6.dp))
            Row(
              modifier = GlanceModifier.fillMaxWidth(),
              horizontalAlignment = Alignment.Start,
            ) {
              Button(
                text = "Feed",
                onClick = actionRunCallback<WidgetCareActionCallback>(
                  actionParametersOf(ACTION_KEY to PetCareAction.FEED.wireName)
                ),
                colors = ButtonDefaults.buttonColors(backgroundColor = coral, contentColor = white),
              )
              Spacer(GlanceModifier.width(6.dp))
              Button(
                text = "Play",
                onClick = actionRunCallback<WidgetCareActionCallback>(
                  actionParametersOf(ACTION_KEY to PetCareAction.PLAY.wireName)
                ),
                colors = ButtonDefaults.buttonColors(backgroundColor = mint, contentColor = white),
              )
            }
          }
        }
      }
    }
  }

  companion object {
    val ACTION_KEY = ActionParameters.Key<String>("care_action")
  }
}

class WidgetCareActionCallback : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    val appContext = context.applicationContext
    val wire = parameters[PocketPalWidget.ACTION_KEY] ?: return
    val action = PetCareAction.fromWire(wire) ?: return
    val cache = PetLocalCache(appContext)
    val uid = Firebase.auth.currentUser?.uid
    if (uid.isNullOrBlank() && cache.guestTestModeFlow.first()) {
      val localProfile = cache.observeLocalProfile().first()
      if (localProfile != null) {
        LocalPetGateway(cache, appContext).performCareAction("local_guest", localProfile, action)
        return
      }
    }

    val current = cache.readSnapshotOrNull() ?: return
    val outcome = StatDecayEngine.applyCareAction(current, action, System.currentTimeMillis())

    cache.saveSnapshot(outcome.updated)
    WearBridge.pushPetSnapshot(appContext, outcome.updated)

    if (!uid.isNullOrBlank()) {
      try {
        val db = FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
        db.collection("users").document(uid).collection("pet").document("primary")
          .update(
            mapOf(
              "stage" to outcome.updated.stage.name,
              "xp" to outcome.updated.xp.toLong(),
              "coins" to outcome.updated.coins.toLong(),
              "hunger" to outcome.updated.hunger.toLong(),
              "hygiene" to outcome.updated.hygiene.toLong(),
              "energy" to outcome.updated.energy.toLong(),
              "happiness" to outcome.updated.happiness.toLong(),
              "sleeping" to outcome.updated.sleeping,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
      } catch (_: Exception) {
        // Offline or rule failure is safely ignored here; cache remains updated
      }
    }

    PocketPalWidgetUpdater.refresh(appContext)
  }
}
