package com.example.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.width
import com.example.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Interactive PocketPal monochrome handheld console home screen widget.
 * Limited intentionally to 4 quick-care controls (Food, Medicine, Cleanup, Light/Sleep)
 * so mini-games, shop, goals, stats, sitter, and album live inside the main app.
 */
class PocketPalWidget : GlanceAppWidget() {

  override val sizeMode: SizeMode = SizeMode.Exact

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    val state = WidgetCareExecutor.loadRenderState(context)
    val slices = PocketPalConsoleRenderer.renderSlices(state)
    provideContent {
      PocketPalConsoleWidgetContent(state = state, slices = slices)
    }
  }
}

@Composable
private fun PocketPalConsoleWidgetContent(
  state: WidgetRenderState,
  slices: PocketPalConsoleRenderer.ConsoleSlices,
) {
  val size = LocalSize.current
  val (consoleW, consoleH) = PocketPalConsoleRenderer.computeDisplaySizeDp(
    containerWidthDp = size.width.value,
    containerHeightDp = size.height.value,
  )
  val upperH = consoleH * (PocketPalConsoleRenderer.SLICE_TOP_END_Y.toFloat() / PocketPalConsoleRenderer.CANVAS_HEIGHT.toFloat())
  val btnH = (consoleH - upperH).coerceAtLeast(1f)
  val wCancel = consoleW * (PocketPalConsoleRenderer.BTN_COL_0_END_X.toFloat() / PocketPalConsoleRenderer.CANVAS_WIDTH.toFloat())
  val wLeft = consoleW * ((PocketPalConsoleRenderer.BTN_COL_1_END_X - PocketPalConsoleRenderer.BTN_COL_0_END_X).toFloat() / PocketPalConsoleRenderer.CANVAS_WIDTH.toFloat())
  val wRight = consoleW * ((PocketPalConsoleRenderer.BTN_COL_2_END_X - PocketPalConsoleRenderer.BTN_COL_1_END_X).toFloat() / PocketPalConsoleRenderer.CANVAS_WIDTH.toFloat())
  val wEnter = (consoleW - wCancel - wLeft - wRight).coerceAtLeast(1f)

  val screenDescription = buildString {
    val name = state.snapshot?.name ?: "No pet yet"
    append("PocketPal console showing ")
    append(name)
    append(". Selected option: ")
    append(state.selectedOption.contentDescription)
    append(". Tap screen to open app.")
  }

  Box(
    modifier = GlanceModifier.fillMaxSize(),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = GlanceModifier
        .width(consoleW.dp)
        .height(consoleH.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Image(
        provider = ImageProvider(slices.upperConsole),
        contentDescription = screenDescription,
        contentScale = ContentScale.FillBounds,
        modifier = GlanceModifier
          .width(consoleW.dp)
          .height(upperH.dp)
          .clickable(actionStartActivity<MainActivity>()),
      )
      Row(
        modifier = GlanceModifier
          .width(consoleW.dp)
          .height(btnH.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Image(
          provider = ImageProvider(slices.btnCancel),
          contentDescription = "Cancel or reset selection",
          contentScale = ContentScale.FillBounds,
          modifier = GlanceModifier
            .width(wCancel.dp)
            .height(btnH.dp)
            .clickable(actionRunCallback<WidgetCancelAction>()),
        )
        Image(
          provider = ImageProvider(slices.btnLeft),
          contentDescription = "Select previous option",
          contentScale = ContentScale.FillBounds,
          modifier = GlanceModifier
            .width(wLeft.dp)
            .height(btnH.dp)
            .clickable(actionRunCallback<WidgetLeftAction>()),
        )
        Image(
          provider = ImageProvider(slices.btnRight),
          contentDescription = "Select next option",
          contentScale = ContentScale.FillBounds,
          modifier = GlanceModifier
            .width(wRight.dp)
            .height(btnH.dp)
            .clickable(actionRunCallback<WidgetRightAction>()),
        )
        Image(
          provider = ImageProvider(slices.btnEnter),
          contentDescription = "Enter: ${state.selectedOption.contentDescription}",
          contentScale = ContentScale.FillBounds,
          modifier = GlanceModifier
            .width(wEnter.dp)
            .height(btnH.dp)
            .clickable(actionRunCallback<WidgetEnterAction>()),
        )
      }
    }
  }
}

class WidgetCancelAction : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    val cleared = PocketPalWidgetPrefs.clearFeedback(context)
    if (!cleared) {
      PocketPalWidgetPrefs.setSelectedIndex(context, WidgetMenuOption.FOOD.ordinal)
    }
    PocketPalWidget().update(context, glanceId)
  }
}

class WidgetLeftAction : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    PocketPalWidgetPrefs.cycleLeft(context)
    PocketPalWidget().update(context, glanceId)
  }
}

class WidgetRightAction : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    PocketPalWidgetPrefs.cycleRight(context)
    PocketPalWidget().update(context, glanceId)
  }
}

class WidgetEnterAction : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    WidgetCareExecutor.executeSelected(context)
    PocketPalWidget().update(context, glanceId)
  }
}

class PocketPalWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = PocketPalWidget()
}

object PocketPalWidgetUpdater {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  fun refreshAllAsync(context: Context) {
    val appCtx = context.applicationContext
    scope.launch {
      refreshAll(appCtx)
    }
  }

  suspend fun refreshAll(context: Context) {
    runCatching {
      PocketPalWidget().updateAll(context.applicationContext)
    }
  }
}
