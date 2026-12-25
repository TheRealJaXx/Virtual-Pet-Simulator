package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PetSpecies
import com.example.widget.PocketPalConsoleRenderer
import com.example.widget.PocketPalWidgetPrefs
import com.example.widget.WidgetMenuOption
import com.example.widget.WidgetRenderState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Pocket Pal Retro", appName)
  }

  @Test
  fun `widget prefs cycle across four options`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    PocketPalWidgetPrefs.setSelectedIndex(context, 0)
    assertEquals(WidgetMenuOption.MEDICINE, PocketPalWidgetPrefs.cycleRight(context))
    assertEquals(WidgetMenuOption.CLEANUP, PocketPalWidgetPrefs.cycleRight(context))
    assertEquals(WidgetMenuOption.LIGHT, PocketPalWidgetPrefs.cycleRight(context))
    assertEquals(WidgetMenuOption.FOOD, PocketPalWidgetPrefs.cycleRight(context))
    assertEquals(WidgetMenuOption.LIGHT, PocketPalWidgetPrefs.cycleLeft(context))
  }

  @Test
  fun `widget console renderer produces crisp slices within binder budget`() {
    val states = listOf(
      WidgetRenderState(WidgetMenuOption.FOOD, null, null, 1000L),
      WidgetRenderState(
        WidgetMenuOption.FOOD,
        PetSnapshot(name = "Mochi", species = PetSpecies.HAMSTER, stage = EvolutionStage.BABY, hunger = 30),
        "YUM! FED!",
        1000L,
      ),
      WidgetRenderState(
        WidgetMenuOption.MEDICINE,
        PetSnapshot(
          name = "Pip",
          species = PetSpecies.DINOSAUR,
          stage = EvolutionStage.TEEN,
          sick = true,
          sickDosesRemaining = 3,
          poopCount = 4,
        ),
        null,
        1000L,
      ),
      WidgetRenderState(
        WidgetMenuOption.LIGHT,
        PetSnapshot(name = "Luna", species = PetSpecies.CAT, stage = EvolutionStage.ADULT, sleeping = true),
        null,
        1000L,
      ),
    )

    for (state in states) {
      val slices = PocketPalConsoleRenderer.renderSlices(state)
      assertEquals(PocketPalConsoleRenderer.CANVAS_WIDTH, slices.full.width)
      assertEquals(PocketPalConsoleRenderer.CANVAS_HEIGHT, slices.full.height)
      assertEquals(
        PocketPalConsoleRenderer.CANVAS_WIDTH,
        slices.btnCancel.width + slices.btnLeft.width + slices.btnRight.width + slices.btnEnter.width,
      )
      assertEquals(
        PocketPalConsoleRenderer.CANVAS_HEIGHT,
        slices.upperConsole.height + slices.btnCancel.height,
      )
      assertTrue(
        "Total widget slice bytes (${slices.byteCountTotal()}) must stay well under Binder limit",
        slices.byteCountTotal() <= 700_000,
      )
    }
  }

  @Test
  fun `widget console aspect sizing preserves console proportions`() {
    val (wTall, hTall) = PocketPalConsoleRenderer.computeDisplaySizeDp(260f, 360f)
    assertEquals(260f, wTall, 0.5f)
    assertTrue(hTall <= 360f)
    val (wWide, hWide) = PocketPalConsoleRenderer.computeDisplaySizeDp(360f, 260f)
    assertEquals(260f, hWide, 0.5f)
    assertTrue(wWide <= 360f)
    val expectedRatio = PocketPalConsoleRenderer.CANVAS_WIDTH.toFloat() /
      PocketPalConsoleRenderer.CANVAS_HEIGHT.toFloat()
    assertEquals(expectedRatio, wTall / hTall, 0.01f)
    assertEquals(expectedRatio, wWide / hWide, 0.01f)
  }
}
