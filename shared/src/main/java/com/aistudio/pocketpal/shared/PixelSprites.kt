package com.aistudio.pocketpal.shared

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

/**
 * 16x16 pixel grid legend:
 * '.' = transparent
 * 'O' = dark espresso outline (#2D241E)
 * 'B' = primary species body
 * 'S' = shaded body
 * 'L' = cream belly / highlight
 * 'C' = rosy cheek
 * 'E' = eye (open / closed handled dynamically)
 * 'W' = white eye shine
 * 'A' = accent (ears/crest/spots)
 * 'H' = accessory primary
 * 'J' = accessory highlight/trim
 */
object PixelSpriteAtlas {
  private val eggFrame0 = listOf(
    "................",
    "......OOOO......",
    "....OOBBBBOO....",
    "...OBBBLLBBBO...",
    "..OBBLBLLLLBBO..",
    "..OBBBLAAABBOO..",
    ".OBBBBAABBBBBSO.",
    ".OBBBBBBBBBBBBSO",
    ".OBBLLAABBBBBSO.",
    ".OBBLLBBBBBBBSO.",
    "..OBBBBAAABBSO..",
    "..OBBBBBBBBSSO..",
    "...OBBBSSSSSO...",
    "....OOBSSSOO....",
    "......OOOO......",
    "................",
  )

  private val eggFrame1 = listOf(
    "................",
    "................",
    "......OOOO......",
    "....OOBBBBOO....",
    "...OBBBLLBBBO...",
    "..OBBLBLLLLBBO..",
    "..OBBBLAAABBOO..",
    ".OBBBBAABBBBBSO.",
    ".OBBBBBBBBBBBBSO",
    ".OBBLLAABBBBBSO.",
    ".OBBLLBBBBBBBSO.",
    "..OBBBBAAABBSO..",
    "..OBBBBBBBBSSO..",
    "...OBBBSSSSSO...",
    "....OOBSSSOO....",
    "......OOOO......",
  )

  private val babyIdle0 = listOf(
    "................",
    "......OO.OO.....",
    ".....OAAOAAO....",
    ".....OBBBBBBO...",
    "....OBBBLBBBBO..",
    "...OBBBBBBBBBBO.",
    "...OBEWBBBBEWBO.",
    "...OBCEBBBBCEBO.",
    "...OBBBBOBBBBBO.",
    "...OBBLLLLLLBSO.",
    "....OBLLLLLBSO..",
    "....OBBBBBBBSSO.",
    ".....OOBSSSOO...",
    ".....OOB..BOO...",
    ".....OOO..OOO...",
    "................",
  )

  private val babyIdle1 = listOf(
    "................",
    "................",
    "......OO.OO.....",
    ".....OAAOAAO....",
    ".....OBBBBBBO...",
    "....OBBBLBBBBO..",
    "...OBBBBBBBBBBO.",
    "...OBEEBBBBEEBO.",
    "...OBCEBBBBCEBO.",
    "...OBBBBOBBBBBO.",
    "...OBBLLLLLLBSO.",
    "....OBLLLLLBSO..",
    "....OBBBBBBBSSO.",
    ".....OOB..BOO...",
    ".....OOO..OOO...",
    "................",
  )

  private val teenIdle0 = listOf(
    "....OO....OO....",
    "...OAAO..OAAO...",
    "...OABO..OABO...",
    "...OBBBOOBBBO...",
    "..OBBBLLBBBBBO..",
    "..OBBBBBBBBBBO..",
    "..OBEWBBBBBEWO..",
    "..OBCEBBBBCEBO..",
    "..OBBBBBOBBBBO..",
    "...OBBLLLLLBSO..",
    "..OOBLLLLLLBSOO.",
    ".OBBBLLLLLLBSSSO",
    "..OOOBBBBBSSOOO.",
    "....OOBB..BBOO..",
    "....OOOO..OOOO..",
    "................",
  )

  private val teenIdle1 = listOf(
    "................",
    "....OO....OO....",
    "...OAAO..OAAO...",
    "...OABO..OABO...",
    "...OBBBOOBBBO...",
    "..OBBBLLBBBBBO..",
    "..OBBBBBBBBBBO..",
    "..OBEEBBBBEEBO..",
    "..OBCEBBBBCEBO..",
    "..OBBBBBOBBBBO..",
    "...OBBLLLLLBSO..",
    "..OOBLLLLLLBSOO.",
    ".OBBBLLLLLLBSSSO",
    "..OOOBBBBBSSOOO.",
    "....OOBB..BBOO..",
    "....OOOO..OOOO..",
  )

  private val adultIdle0 = listOf(
    "...OOO....OOO...",
    "..OAAAO..OAAAO..",
    "..OAABO..OABAO..",
    "...OBBBOOBBBO...",
    "..OBBBLLLLBBBO..",
    ".OBBBBBBBBBBBBO.",
    ".OBBEWBBBBBEWBO.",
    ".OBBCEBBBBCEBBO.",
    ".OBBBBBOBBBBBBO.",
    "..OBBBLLLLLBSO..",
    ".OOBBBLLLLLBSOO.",
    "OBBBBBLLLLLBSSSO",
    ".OOOBBBBBBBSSOO.",
    "...OOBBO..OBBOO.",
    "...OOOOO..OOOOO.",
    "................",
  )

  private val adultIdle1 = listOf(
    "................",
    "...OOO....OOO...",
    "..OAAAO..OAAAO..",
    "..OAABO..OABAO..",
    "...OBBBOOBBBO...",
    "..OBBBLLLLBBBO..",
    ".OBBBBBBBBBBBBO.",
    ".OBBEEBBBBEEBBO.",
    ".OBBCEBBBBCEBBO.",
    ".OBBBBBOBBBBBBO.",
    "..OBBBLLLLLBSO..",
    ".OOBBBLLLLLBSOO.",
    "OBBBBBLLLLLBSSSO",
    ".OOOBBBBBBBSSOO.",
    "...OOBBO..OBBOO.",
    "...OOOOO..OOOOO.",
  )

  fun baseGrid(stage: EvolutionStage, frame: Int, sleeping: Boolean): List<String> {
    val idx = if (sleeping) 1 else (frame % 2)
    return when (stage) {
      EvolutionStage.EGG -> if (idx == 0) eggFrame0 else eggFrame1
      EvolutionStage.BABY -> if (idx == 0) babyIdle0 else babyIdle1
      EvolutionStage.TEEN -> if (idx == 0) teenIdle0 else teenIdle1
      EvolutionStage.ADULT -> if (idx == 0) adultIdle0 else adultIdle1
    }
  }

  fun accessoryOverlay(accessoryId: String): List<String>? = when (accessoryId) {
    "sprout_clip" -> listOf(
      "......JJ.JJ.....",
      "......OHHO......",
      ".......OO.......",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
    )
    "tiny_beret" -> listOf(
      "......OOOOO.....",
      "....OOHHHJJOO...",
      "...OHHHHHHHHO...",
      "...OOOOOOOOOO...",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
    )
    "golden_crown" -> listOf(
      "....O..OO..O....",
      "....OHJHHJHO....",
      "....OHHHHHHO....",
      "....OOOOOOOO....",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
    )
    "star_glasses" -> listOf(
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "..OOOOO..OOOOO..",
      "..OHJHOOOOHJHO..",
      "..OOOOO..OOOOO..",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
    )
    "cozy_scarf" -> listOf(
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "...OOOOOOOOOO...",
      "...OHHJJHHHHO...",
      "....OOOHHOOO....",
      ".......OHJHO....",
      ".......OOOO.....",
      "................",
      "................",
    )
    "retro_headphones" -> listOf(
      "....OOOOOOOO....",
      "...OJJOOOOJJO...",
      "..OHO......OHO..",
      "..OHO......OHO..",
      "..OHO......OHO..",
      ".OHJHO....OHJHO.",
      ".OHJHO....OHJHO.",
      "..OOO......OOO..",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
    )
    else -> null
  }

  fun resolvePixelArgb(
    ch: Char,
    palette: SpeciesPalette,
    sleeping: Boolean,
    accessoryColor: Long,
  ): Long? = when (ch) {
    '.' -> null
    'O' -> 0xFF2D241E
    'B' -> palette.bodyHex
    'S' -> palette.shadowHex
    'L' -> palette.bellyHex
    'C' -> palette.cheekHex
    'A' -> palette.accentHex
    'E' -> 0xFF2D241E
    'W' -> if (sleeping) palette.bodyHex else 0xFFFFFFFF
    'H' -> accessoryColor
    'J' -> 0xFFFFF4D2
    else -> null
  }
}

@Composable
fun PixelPetSprite(
  snapshot: PetSnapshot,
  modifier: Modifier = Modifier,
  actionBounce: Boolean = false,
) {
  val transition = rememberInfiniteTransition(label = "pet_idle")
  val tick by transition.animateFloat(
    initialValue = 0f,
    targetValue = 2f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "pet_frame",
  )

  val frame = if (actionBounce) 0 else tick.toInt() % 2
  val grid = PixelSpriteAtlas.baseGrid(snapshot.stage, frame, snapshot.sleeping)
  val overlay = if (snapshot.stage != EvolutionStage.EGG) {
    PixelSpriteAtlas.accessoryOverlay(snapshot.equippedAccessoryId)
  } else null
  val accessoryColor = AccessoryCatalog.findById(snapshot.equippedAccessoryId)?.previewColorHex
    ?: 0xFFE06D53

  Canvas(modifier = modifier) {
    val cols = 16
    val rows = 16
    val cell = (size.minDimension / cols).coerceAtLeast(1f)
    val startX = (size.width - cell * cols) / 2f
    val yHopOffset = if (actionBounce) -cell * 0.8f else 0f
    val startY = (size.height - cell * rows) / 2f + yHopOffset

    for (r in 0 until rows) {
      val rowStr = grid[r]
      val overStr = overlay?.getOrNull(r)
      for (c in 0 until cols) {
        val baseCh = rowStr[c]
        val overCh = overStr?.getOrNull(c) ?: '.'
        val chosenCh = if (overCh != '.') overCh else baseCh
        val argb = PixelSpriteAtlas.resolvePixelArgb(
          ch = chosenCh,
          palette = snapshot.speciesPalette,
          sleeping = snapshot.sleeping,
          accessoryColor = accessoryColor,
        )
        if (argb != null) {
          drawRect(
            color = Color(argb),
            topLeft = Offset(startX + c * cell, startY + r * cell),
            size = Size(cell + 0.5f, cell + 0.5f),
          )
        }
      }
    }
  }
}

/**
 * Renders a crisp, low-memory RGB_565 bitmap of the pet on its room backdrop for Jetpack Glance widgets.
 */
fun renderPetWidgetBitmap(
  snapshot: PetSnapshot,
  sizePx: Int = 160,
): Bitmap {
  val safeSize = sizePx.coerceIn(64, 192)
  val bitmap = Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.RGB_565)
  val canvas = AndroidCanvas(bitmap)
  val theme = RoomThemeCatalog.findById(snapshot.equippedThemeId)

  val bgPaint = Paint().apply {
    color = theme.lcdBgHex.toInt()
    style = Paint.Style.FILL
  }
  canvas.drawRect(0f, 0f, safeSize.toFloat(), safeSize.toFloat(), bgPaint)

  val floorPaint = Paint().apply {
    color = theme.lcdFloorHex.toInt()
    style = Paint.Style.FILL
  }
  canvas.drawRect(0f, safeSize * 0.72f, safeSize.toFloat(), safeSize.toFloat(), floorPaint)

  val cell = safeSize / 18f
  val offset = cell
  val grid = PixelSpriteAtlas.baseGrid(snapshot.stage, frame = 0, sleeping = snapshot.sleeping)
  val overlay = if (snapshot.stage != EvolutionStage.EGG) {
    PixelSpriteAtlas.accessoryOverlay(snapshot.equippedAccessoryId)
  } else null
  val accessoryColor = AccessoryCatalog.findById(snapshot.equippedAccessoryId)?.previewColorHex
    ?: 0xFFE06D53

  val pixelPaint = Paint().apply {
    style = Paint.Style.FILL
    isAntiAlias = false
  }

  for (r in 0 until 16) {
    val rowStr = grid[r]
    val overStr = overlay?.getOrNull(r)
    for (c in 0 until 16) {
      val overCh = overStr?.getOrNull(c) ?: '.'
      val chosen = if (overCh != '.') overCh else rowStr[c]
      val argb = PixelSpriteAtlas.resolvePixelArgb(
        ch = chosen,
        palette = snapshot.speciesPalette,
        sleeping = snapshot.sleeping,
        accessoryColor = accessoryColor,
      )
      if (argb != null) {
        pixelPaint.color = argb.toInt()
        val left = (offset + c * cell).roundToInt().toFloat()
        val top = (offset + r * cell).roundToInt().toFloat()
        val right = (offset + (c + 1) * cell).roundToInt().toFloat()
        val bottom = (offset + (r + 1) * cell).roundToInt().toFloat()
        canvas.drawRect(left, top, right, bottom, pixelPaint)
      }
    }
  }
  return bitmap
}
