package com.example.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.aistudio.pocketpal.shared.BalanceConfig
import com.aistudio.pocketpal.shared.DogSpriteArt
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PetSpecies
import com.aistudio.pocketpal.shared.PixelSpriteAtlas
import com.aistudio.pocketpal.shared.ProceduralPetAnim
import kotlin.math.roundToInt

/**
 * Renders the PocketPal handheld console widget as a crisp transparent-background egg shell
 * with a monochrome olive-green LCD screen (4 care icons: Food, Medicine, Cleanup, Light).
 */
object PocketPalConsoleRenderer {

  const val CANVAS_WIDTH = 360
  const val CANVAS_HEIGHT = 390

  // Horizontal slice boundaries used by Glance so every button hit target aligns 1:1.
  const val SLICE_TOP_END_Y = 278
  const val BTN_COL_0_END_X = 114
  const val BTN_COL_1_END_X = 180
  const val BTN_COL_2_END_X = 246

  data class ConsoleSlices(
    val full: Bitmap,
    val upperConsole: Bitmap,
    val btnCancel: Bitmap,
    val btnLeft: Bitmap,
    val btnRight: Bitmap,
    val btnEnter: Bitmap,
  ) {
    fun byteCountTotal(): Int =
      upperConsole.byteCount + btnCancel.byteCount + btnLeft.byteCount +
        btnRight.byteCount + btnEnter.byteCount
  }

  private data class LcdPalette(
    val bg: Int,
    val gridLine: Int,
    val lightest: Int,
    val midLight: Int,
    val midDark: Int,
    val ink: Int,
    val shadow: Int,
  )

  private val awakePalette = LcdPalette(
    bg = Color.rgb(0xAE, 0xBC, 0x9F),
    gridLine = Color.rgb(0xA4, 0xB2, 0x95),
    lightest = Color.rgb(0xC2, 0xD0, 0xB0),
    midLight = Color.rgb(0x90, 0x9F, 0x80),
    midDark = Color.rgb(0x55, 0x64, 0x4A),
    ink = Color.rgb(0x18, 0x20, 0x14),
    shadow = Color.rgb(0x78, 0x87, 0x6A),
  )

  private val sleepPalette = LcdPalette(
    bg = Color.rgb(0x6E, 0x7C, 0x63),
    gridLine = Color.rgb(0x66, 0x73, 0x5B),
    lightest = Color.rgb(0x80, 0x8F, 0x73),
    midLight = Color.rgb(0x59, 0x67, 0x4F),
    midDark = Color.rgb(0x38, 0x44, 0x32),
    ink = Color.rgb(0x12, 0x19, 0x0F),
    shadow = Color.rgb(0x4A, 0x56, 0x41),
  )

  fun renderSlices(state: WidgetRenderState): ConsoleSlices {
    val full = renderConsoleBitmap(state)
    val upper = Bitmap.createBitmap(full, 0, 0, CANVAS_WIDTH, SLICE_TOP_END_Y)
    val btnHeight = CANVAS_HEIGHT - SLICE_TOP_END_Y
    val cancel = Bitmap.createBitmap(full, 0, SLICE_TOP_END_Y, BTN_COL_0_END_X, btnHeight)
    val left = Bitmap.createBitmap(
      full,
      BTN_COL_0_END_X,
      SLICE_TOP_END_Y,
      BTN_COL_1_END_X - BTN_COL_0_END_X,
      btnHeight,
    )
    val right = Bitmap.createBitmap(
      full,
      BTN_COL_1_END_X,
      SLICE_TOP_END_Y,
      BTN_COL_2_END_X - BTN_COL_1_END_X,
      btnHeight,
    )
    val enter = Bitmap.createBitmap(
      full,
      BTN_COL_2_END_X,
      SLICE_TOP_END_Y,
      CANVAS_WIDTH - BTN_COL_2_END_X,
      btnHeight,
    )
    return ConsoleSlices(
      full = full,
      upperConsole = upper,
      btnCancel = cancel,
      btnLeft = left,
      btnRight = right,
      btnEnter = enter,
    )
  }

  fun renderConsoleBitmap(state: WidgetRenderState): Bitmap {
    val bitmap = Bitmap.createBitmap(CANVAS_WIDTH, CANVAS_HEIGHT, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(Color.TRANSPARENT)

    drawKeychainLoop(canvas)
    val eggPath = buildEggPath()
    drawEggShell(canvas, eggPath)
    drawHeaderBanner(canvas, eggPath)
    drawSideAccents(canvas, eggPath)
    drawBottomBumper(canvas, eggPath)
    drawLcdBezelAndScreen(canvas, state)
    drawConsoleButtons(canvas)

    return bitmap
  }

  private fun buildEggPath(): Path {
    // Classic rounded PocketPal egg silhouette centered at x = 180.
    return Path().apply {
      moveTo(180f, 34f)
      cubicTo(268f, 34f, 342f, 114f, 342f, 226f)
      cubicTo(342f, 324f, 276f, 382f, 180f, 382f)
      cubicTo(84f, 382f, 18f, 324f, 18f, 226f)
      cubicTo(18f, 114f, 92f, 34f, 180f, 34f)
      close()
    }
  }

  private fun drawKeychainLoop(canvas: Canvas) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val loopOuter = RectF(152f, 6f, 208f, 54f)
    paint.style = Paint.Style.FILL
    paint.shader = LinearGradient(
      152f, 6f, 208f, 50f,
      Color.rgb(0x6D, 0xB8, 0xFF),
      Color.rgb(0x28, 0x70, 0xE6),
      Shader.TileMode.CLAMP,
    )
    canvas.drawRoundRect(loopOuter, 24f, 24f, paint)
    paint.shader = null
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 5f
    paint.color = Color.rgb(0x14, 0x22, 0x46)
    canvas.drawRoundRect(loopOuter, 24f, 24f, paint)

    // Cutout hole
    paint.style = Paint.Style.FILL
    paint.color = Color.rgb(0x14, 0x22, 0x46)
    canvas.drawCircle(180f, 24f, 10.5f, paint)
    paint.color = Color.rgb(0x23, 0x33, 0x5C)
    canvas.drawCircle(180f, 24f, 6.5f, paint)
    // Tiny top sheen
    paint.color = Color.argb(140, 255, 255, 255)
    canvas.drawCircle(167f, 14f, 3f, paint)
  }

  private fun drawEggShell(canvas: Canvas, eggPath: Path) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Main cobalt-blue gradient body
    paint.style = Paint.Style.FILL
    paint.shader = LinearGradient(
      60f, 40f, 300f, 376f,
      intArrayOf(
        Color.rgb(0x55, 0xAA, 0xFF),
        Color.rgb(0x2F, 0x82, 0xFA),
        Color.rgb(0x1D, 0x5B, 0xCE),
      ),
      floatArrayOf(0f, 0.55f, 1f),
      Shader.TileMode.CLAMP,
    )
    canvas.drawPath(eggPath, paint)
    paint.shader = null

    // Inner glossy highlight along upper-left curve
    canvas.save()
    canvas.clipPath(eggPath)
    val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 10f
      color = Color.argb(85, 195, 232, 255)
    }
    canvas.drawOval(RectF(28f, 44f, 330f, 354f), rimPaint)

    // Bottom shadow crescent for chunky 3D feel
    val shadePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 16f
      color = Color.argb(95, 18, 42, 118)
    }
    canvas.drawOval(RectF(20f, 48f, 340f, 378f), shadePaint)
    canvas.restore()

    // Crisp outer dark-navy console outline
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 5.5f
    paint.color = Color.rgb(0x14, 0x22, 0x46)
    canvas.drawPath(eggPath, paint)
  }

  private fun drawHeaderBanner(canvas: Canvas, eggPath: Path) {
    canvas.save()
    canvas.clipPath(eggPath)

    // Royal purple arched faceplate behind "Pocket Pal"
    val plaque = Path().apply {
      moveTo(58f, 96f)
      cubicTo(78f, 38f, 282f, 38f, 302f, 96f)
      cubicTo(244f, 106f, 116f, 106f, 58f, 96f)
      close()
    }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      shader = LinearGradient(
        180f, 40f, 180f, 102f,
        Color.rgb(0x7B, 0x58, 0xF0),
        Color.rgb(0x4E, 0x2E, 0xC4),
        Shader.TileMode.CLAMP,
      )
    }
    canvas.drawPath(plaque, paint)
    paint.shader = null
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 3f
    paint.color = Color.rgb(0x2F, 0x1A, 0x86)
    canvas.drawPath(plaque, paint)

    // Subtle specular ribbon on purple arch
    val highlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 4f
      color = Color.argb(95, 196, 182, 255)
    }
    val hPath = Path().apply {
      moveTo(86f, 64f)
      quadTo(180f, 42f, 274f, 64f)
    }
    canvas.drawPath(hPath, highlight)

    // Bold retro yellow "Pocket Pal" title slightly shifted left to make room for the paw print
    val titleText = "Pocket Pal"
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textSize = 31f
      textAlign = Paint.Align.CENTER
      letterSpacing = -0.02f
    }
    // Deep outline shadow
    textPaint.color = Color.rgb(0x26, 0x12, 0x6E)
    textPaint.style = Paint.Style.STROKE
    textPaint.strokeWidth = 6.5f
    textPaint.strokeJoin = Paint.Join.ROUND
    canvas.drawText(titleText, 162f, 84f, textPaint)

    // Yellow fill
    textPaint.style = Paint.Style.FILL
    textPaint.shader = LinearGradient(
      162f, 58f, 162f, 86f,
      Color.rgb(0xFF, 0xEC, 0x5E),
      Color.rgb(0xFF, 0xB8, 0x0A),
      Shader.TileMode.CLAMP,
    )
    canvas.drawText(titleText, 162f, 84f, textPaint)
    textPaint.shader = null

    // Cute dark paw badge on the right of the purple header
    drawPawPrint(canvas, cx = 264f, cy = 78f, scale = 1.0f, color = Color.rgb(0x18, 0x10, 0x45))

    canvas.restore()
  }

  private fun drawPawPrint(canvas: Canvas, cx: Float, cy: Float, scale: Float, color: Int) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      this.color = color
    }
    // Main pad
    canvas.drawOval(
      RectF(cx - 8f * scale, cy - 3f * scale, cx + 8f * scale, cy + 9f * scale),
      p,
    )
    // 4 toes
    val toes = listOf(
      -9f to -7f,
      -3.5f to -11f,
      3.5f to -11f,
      9f to -7f,
    )
    for ((dx, dy) in toes) {
      canvas.drawCircle(cx + dx * scale, cy + dy * scale, 3.2f * scale, p)
    }
  }

  private fun drawSideAccents(canvas: Canvas, eggPath: Path) {
    canvas.save()
    canvas.clipPath(eggPath)

    val yellowFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.rgb(0xFF, 0xD2, 0x24)
    }
    val yellowOutline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 2.5f
      color = Color.rgb(0xC2, 0x81, 0x00)
      strokeJoin = Paint.Join.ROUND
    }

    // Yellow outer contour bands on left & right flanks (matching the reference shell)
    val leftArc = Path().apply {
      moveTo(12f, 165f)
      cubicTo(42f, 198f, 44f, 250f, 16f, 294f)
      lineTo(0f, 294f)
      lineTo(0f, 165f)
      close()
    }
    canvas.drawPath(leftArc, yellowFill)
    canvas.drawPath(leftArc, yellowOutline)

    val rightArc = Path().apply {
      moveTo(348f, 165f)
      cubicTo(318f, 198f, 316f, 250f, 344f, 294f)
      lineTo(360f, 294f)
      lineTo(360f, 165f)
      close()
    }
    canvas.drawPath(rightArc, yellowFill)
    canvas.drawPath(rightArc, yellowOutline)

    // Three yellow ray wedges on left and right pointing toward the LCD bezel
    val angles = listOf(-26f, 0f, 26f)
    for (angle in angles) {
      drawRayWedge(canvas, 60f, 189f, leftSide = true, angleDeg = angle, yellowFill, yellowOutline)
      drawRayWedge(canvas, 300f, 189f, leftSide = false, angleDeg = -angle, yellowFill, yellowOutline)
    }

    canvas.restore()
  }

  private fun drawRayWedge(
    canvas: Canvas,
    tipX: Float,
    tipY: Float,
    leftSide: Boolean,
    angleDeg: Float,
    fill: Paint,
    stroke: Paint,
  ) {
    val dir = if (leftSide) -1f else 1f
    val wedge = Path().apply {
      moveTo(tipX, tipY)
      lineTo(tipX + dir * 24f, tipY - 8f)
      lineTo(tipX + dir * 26f, tipY + 6f)
      close()
    }
    canvas.save()
    canvas.rotate(angleDeg, tipX, tipY)
    canvas.drawPath(wedge, fill)
    canvas.drawPath(wedge, stroke)
    canvas.restore()
  }

  private fun drawBottomBumper(canvas: Canvas, eggPath: Path) {
    canvas.save()
    canvas.clipPath(eggPath)
    val bumper = Path().apply {
      moveTo(86f, 386f)
      quadTo(180f, 356f, 274f, 386f)
      close()
    }
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      color = Color.rgb(0xFF, 0xCC, 0x1E)
    }
    canvas.drawPath(bumper, p)
    p.style = Paint.Style.STROKE
    p.strokeWidth = 2.5f
    p.color = Color.rgb(0xBD, 0x7A, 0x00)
    canvas.drawPath(bumper, p)
    canvas.restore()
  }

  private fun drawLcdBezelAndScreen(canvas: Canvas, state: WidgetRenderState) {
    val bezelOuter = RectF(68f, 106f, 292f, 274f)
    val bezelPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    // Outer recessed charcoal bezel
    bezelPaint.style = Paint.Style.FILL
    bezelPaint.shader = LinearGradient(
      68f, 106f, 292f, 274f,
      Color.rgb(0x3B, 0x41, 0x4D),
      Color.rgb(0x18, 0x1C, 0x24),
      Shader.TileMode.CLAMP,
    )
    canvas.drawRoundRect(bezelOuter, 14f, 14f, bezelPaint)
    bezelPaint.shader = null
    bezelPaint.style = Paint.Style.STROKE
    bezelPaint.strokeWidth = 3.5f
    bezelPaint.color = Color.rgb(0x10, 0x16, 0x26)
    canvas.drawRoundRect(bezelOuter, 14f, 14f, bezelPaint)

    // Inner metallic rim
    val bezelInner = RectF(74f, 112f, 286f, 268f)
    bezelPaint.color = Color.rgb(0x70, 0x78, 0x84)
    bezelPaint.strokeWidth = 2f
    canvas.drawRoundRect(bezelInner, 10f, 10f, bezelPaint)

    // Crisp monochrome olive-green LCD screen (exact integer coordinates)
    val lcdLeft = 80
    val lcdTop = 117
    val lcdRight = 280
    val lcdBottom = 263
    val lcdRect = RectF(lcdLeft.toFloat(), lcdTop.toFloat(), lcdRight.toFloat(), lcdBottom.toFloat())
    val isSleeping = state.snapshot?.sleeping == true
    val pal = if (isSleeping) sleepPalette else awakePalette

    val px = Paint().apply { isAntiAlias = false; style = Paint.Style.FILL }
    px.color = pal.bg
    canvas.drawRect(lcdRect, px)

    // Subtle LCD dot-matrix texture lines
    px.color = pal.gridLine
    var y = lcdTop + 2
    while (y < lcdBottom) {
      canvas.drawRect(lcdLeft.toFloat(), y.toFloat(), lcdRight.toFloat(), (y + 1).toFloat(), px)
      y += 4
    }

    // Subtle inner top/left shadow of LCD glass
    px.color = pal.shadow
    canvas.drawRect(lcdLeft.toFloat(), lcdTop.toFloat(), lcdRight.toFloat(), (lcdTop + 2).toFloat(), px)
    canvas.drawRect(lcdLeft.toFloat(), lcdTop.toFloat(), (lcdLeft + 2).toFloat(), lcdBottom.toFloat(), px)

    // Top 4 monochrome menu icons: FOOD, MEDICINE, CLEANUP, LIGHT
    drawTopIconBar(canvas, state, pal, lcdLeft, lcdTop + 5)

    // Subtle horizontal pixel divider under the icon bar
    px.color = pal.shadow
    canvas.drawRect((lcdLeft + 6).toFloat(), 149f, (lcdRight - 6).toFloat(), 150f, px)

    // Main pet stage
    val snap = state.snapshot
    if (snap == null) {
      drawEmptyState(canvas, pal, lcdLeft, lcdRight)
    } else {
      drawPetScene(canvas, snap, pal, lcdLeft, lcdRight)
    }

    // Bottom status / feedback strip
    drawLcdStatusBar(canvas, state, pal, lcdLeft, lcdRight, lcdBottom)

    // Thin dark glass border around LCD
    px.style = Paint.Style.STROKE
    px.strokeWidth = 2f
    px.color = Color.rgb(0x14, 0x1A, 0x14)
    canvas.drawRect(lcdRect, px)
  }

  private fun drawTopIconBar(
    canvas: Canvas,
    state: WidgetRenderState,
    pal: LcdPalette,
    lcdLeft: Int,
    topY: Int,
  ) {
    val snap = state.snapshot
    val isEgg = snap?.stage == EvolutionStage.EGG
    val isSleeping = snap?.sleeping == true
    val slotWidth = 46
    val barStartX = lcdLeft + 8

    WidgetMenuOption.entries.forEachIndexed { idx, option ->
      val slotX = barStartX + idx * slotWidth
      val isSelected = option == state.selectedOption
      val needsAttention = snap != null && !isEgg && when (option) {
        WidgetMenuOption.FOOD -> !isSleeping && snap.hunger < BalanceConfig.LOW_HUNGER_THRESHOLD
        WidgetMenuOption.MEDICINE -> !isSleeping && snap.sick
        WidgetMenuOption.CLEANUP -> !isSleeping && snap.poopCount > 0
        WidgetMenuOption.LIGHT -> false
      }

      val p = Paint().apply { isAntiAlias = false; style = Paint.Style.FILL }
      if (isSelected) {
        // Crisp monochrome inverted selection pill matching retro LCD style
        p.color = pal.ink
        canvas.drawRect(
          (slotX + 3).toFloat(),
          (topY - 1).toFloat(),
          (slotX + slotWidth - 3).toFloat(),
          (topY + 23).toFloat(),
          p,
        )
        // Corner knockouts for pixel rounded-pill look
        p.color = pal.bg
        canvas.drawRect((slotX + 3).toFloat(), (topY - 1).toFloat(), (slotX + 5).toFloat(), (topY + 1).toFloat(), p)
        canvas.drawRect((slotX + slotWidth - 5).toFloat(), (topY - 1).toFloat(), (slotX + slotWidth - 3).toFloat(), (topY + 1).toFloat(), p)
        canvas.drawRect((slotX + 3).toFloat(), (topY + 21).toFloat(), (slotX + 5).toFloat(), (topY + 23).toFloat(), p)
        canvas.drawRect((slotX + slotWidth - 5).toFloat(), (topY + 21).toFloat(), (slotX + slotWidth - 3).toFloat(), (topY + 23).toFloat(), p)
        // Tiny pixel pointer under active icon
        p.color = pal.ink
        val cx = slotX + slotWidth / 2
        canvas.drawRect((cx - 3).toFloat(), (topY + 24).toFloat(), (cx + 3).toFloat(), (topY + 25).toFloat(), p)
        canvas.drawRect((cx - 1).toFloat(), (topY + 25).toFloat(), (cx + 1).toFloat(), (topY + 26).toFloat(), p)
      }

      val iconColor = if (isSelected) pal.lightest else pal.ink
      val grid = when (option) {
        WidgetMenuOption.FOOD -> ICON_FOOD
        WidgetMenuOption.MEDICINE -> ICON_MEDICINE
        WidgetMenuOption.CLEANUP -> ICON_CLEANUP
        WidgetMenuOption.LIGHT -> if (isSleeping) ICON_MOON else ICON_BULB
      }
      drawMonoGrid(
        canvas = canvas,
        grid = grid,
        startX = slotX + (slotWidth - grid[0].length * 2) / 2,
        startY = topY + (22 - grid.size * 2) / 2,
        cellPx = 2,
        color = iconColor,
      )

      // Small attention pip when the pet urgently needs this action
      if (needsAttention) {
        val pipColor = if (isSelected) pal.lightest else pal.ink
        p.color = pipColor
        canvas.drawRect((slotX + slotWidth - 10).toFloat(), (topY + 2).toFloat(), (slotX + slotWidth - 6).toFloat(), (topY + 6).toFloat(), p)
        if (!isSelected) {
          p.color = pal.lightest
          canvas.drawRect((slotX + slotWidth - 9).toFloat(), (topY + 3).toFloat(), (slotX + slotWidth - 7).toFloat(), (topY + 5).toFloat(), p)
        }
      }
    }
  }

  private fun drawEmptyState(canvas: Canvas, pal: LcdPalette, lcdLeft: Int, lcdRight: Int) {
    val cx = (lcdLeft + lcdRight) / 2
    val eggGrid = PixelSpriteAtlas.baseGrid(EvolutionStage.EGG, frame = 0, sleeping = false)
    drawGroundShadow(canvas, cx, 232, halfW = 28, pal)
    drawMonochromePetGrid(
      canvas = canvas,
      grid = eggGrid,
      centerX = cx,
      bottomY = 232,
      cellPx = 4,
      species = null,
      sleeping = false,
      pal = pal,
    )
    drawPixelText(canvas, "NO PET YET", cx, 160, 1, pal.ink, centered = true)
  }

  private fun drawPetScene(
    canvas: Canvas,
    snap: PetSnapshot,
    pal: LcdPalette,
    lcdLeft: Int,
    lcdRight: Int,
  ) {
    val cx = (lcdLeft + lcdRight) / 2
    val groundY = 236

    // Ground shadow oval (matches the crisp retro shadow in the reference image)
    drawGroundShadow(canvas, cx, groundY, halfW = if (snap.stage == EvolutionStage.EGG) 24 else 38, pal)

    // Render pet sprite in crisp 4-shade monochrome LCD olive palette
    val petOffsetX = if (snap.poopCount >= 3) -8 else 0
    if (snap.stage != EvolutionStage.EGG) {
      val anim = when {
        snap.sleeping -> ProceduralPetAnim.SLEEPING
        snap.sick -> ProceduralPetAnim.SICK
        snap.hunger < 40 -> ProceduralPetAnim.HUNGRY
        else -> ProceduralPetAnim.IDLE_SITTING
      }
      drawMonochromeDogSprite(
        canvas = canvas,
        stage = snap.stage,
        anim = anim,
        centerX = cx + petOffsetX,
        bottomY = groundY,
        sleeping = snap.sleeping,
        sick = snap.sick,
        pal = pal,
      )
    } else {
      val grid = PixelSpriteAtlas.baseGrid(
        stage = snap.stage,
        frame = 0,
        sleeping = snap.sleeping,
        species = snap.species,
      )
      drawMonochromePetGrid(
        canvas = canvas,
        grid = grid,
        centerX = cx + petOffsetX,
        bottomY = groundY,
        cellPx = 4,
        species = null,
        sleeping = snap.sleeping,
        pal = pal,
      )
    }

    // Up to 4 monochrome pixel poop sprites along fixed floor positions
    if (snap.poopCount > 0) {
      val poopPositions = listOf(
        lcdLeft + 24 to groundY - 2,
        lcdRight - 30 to groundY - 2,
        lcdLeft + 46 to groundY - 20,
        lcdRight - 50 to groundY - 20,
      )
      val count = snap.poopCount.coerceIn(0, BalanceConfig.MAX_POOP_COUNT)
      for (i in 0 until count) {
        val (pxX, pxY) = poopPositions[i]
        drawMonoGrid(canvas, ICON_POOP, pxX, pxY - 16, cellPx = 2, color = pal.ink)
      }
    }

    // Sleeping Zzz cue on the right
    if (snap.sleeping) {
      drawMonoGrid(canvas, ICON_ZZZ, lcdRight - 42, 160, cellPx = 2, color = pal.ink)
    }

    // Sick cue: wavy fever lines (left) + thermometer & 3-pip dose meter (top right)
    if (snap.sick && !snap.sleeping && snap.stage != EvolutionStage.EGG) {
      drawMonoGrid(canvas, ICON_SICK_WAVES, lcdLeft + 14, 160, cellPx = 2, color = pal.midDark)
      drawMonoGrid(canvas, ICON_THERMOMETER, lcdRight - 34, 155, cellPx = 2, color = pal.ink)
      // 3-pip medicine dose meter next to thermometer
      val remaining = snap.sickDosesRemaining.coerceIn(0, BalanceConfig.MAX_SICK_DOSES)
      val pipX = lcdRight - 44
      val p = Paint().apply { isAntiAlias = false; style = Paint.Style.FILL }
      for (pip in 0 until BalanceConfig.MAX_SICK_DOSES) {
        val py = 178 - pip * 8
        p.color = pal.ink
        canvas.drawRect(pipX.toFloat(), py.toFloat(), (pipX + 6).toFloat(), (py + 6).toFloat(), p)
        if (pip >= remaining) {
          p.color = pal.bg
          canvas.drawRect((pipX + 1).toFloat(), (py + 1).toFloat(), (pipX + 5).toFloat(), (py + 5).toFloat(), p)
        }
      }
    }
  }

  private fun drawGroundShadow(canvas: Canvas, cx: Int, groundY: Int, halfW: Int, pal: LcdPalette) {
    val p = Paint().apply { isAntiAlias = false; style = Paint.Style.FILL; color = pal.shadow }
    canvas.drawRect((cx - halfW).toFloat(), (groundY - 4).toFloat(), (cx + halfW).toFloat(), groundY.toFloat(), p)
    canvas.drawRect((cx - halfW + 10).toFloat(), (groundY - 6).toFloat(), (cx + halfW - 10).toFloat(), (groundY + 2).toFloat(), p)
  }

  private fun drawLcdStatusBar(
    canvas: Canvas,
    state: WidgetRenderState,
    pal: LcdPalette,
    lcdLeft: Int,
    lcdRight: Int,
    lcdBottom: Int,
  ) {
    val cx = (lcdLeft + lcdRight) / 2
    val barTop = lcdBottom - 16
    val p = Paint().apply { isAntiAlias = false; style = Paint.Style.FILL }

    val feedback = state.feedbackMessage
    if (!feedback.isNullOrBlank()) {
      p.color = pal.ink
      canvas.drawRect((lcdLeft + 4).toFloat(), barTop.toFloat(), (lcdRight - 4).toFloat(), (lcdBottom - 3).toFloat(), p)
      drawPixelText(canvas, feedback, cx, barTop + 3, scale = 1, color = pal.lightest, centered = true)
      return
    }

    val snap = state.snapshot ?: run {
      drawPixelText(canvas, "TAP TO ADOPT", cx, barTop + 3, scale = 1, color = pal.ink, centered = true)
      return
    }

    val statusText = when {
      snap.stage == EvolutionStage.EGG -> "HATCH IN APP"
      snap.sleeping -> "SLEEPING"
      snap.sick -> "SICK ${snap.sickDosesRemaining}/${BalanceConfig.MAX_SICK_DOSES}"
      snap.poopCount > 0 -> "MESS ${snap.poopCount}/${BalanceConfig.MAX_POOP_COUNT}"
      snap.hunger < BalanceConfig.LOW_HUNGER_THRESHOLD -> "HUNGRY"
      snap.energy < 25 -> "TIRED"
      else -> "OK"
    }
    val nameTrim = snap.name.uppercase().take(7)
    val line = if (snap.stage == EvolutionStage.EGG) statusText else "$nameTrim $statusText"
    drawPixelText(canvas, line, cx, barTop + 3, scale = 1, color = pal.ink, centered = true)
  }

  private fun drawMonochromeDogSprite(
    canvas: Canvas,
    stage: EvolutionStage,
    anim: ProceduralPetAnim,
    centerX: Int,
    bottomY: Int,
    sleeping: Boolean,
    sick: Boolean,
    pal: LcdPalette,
  ) {
    val size = DogSpriteArt.SIZE
    val px = DogSpriteArt.renderFrame(
      stage = stage,
      anim = anim,
      frame = 0,
      sick = sick,
      silhouette = false,
      showEmote = false,
    )
    val cellPx = 1.6f
    val drawW = size * cellPx
    val drawH = size * cellPx
    val startX = centerX - drawW / 2f
    val startY = bottomY - drawH + 10f
    val p = Paint().apply { isAntiAlias = false; style = Paint.Style.FILL }

    for (y in 0 until size) {
      for (x in 0 until size) {
        val c = px[y * size + x]
        if (c == 0) continue
        val monoColor = if (sleeping) {
          val isEdge = x == 0 || x == size - 1 || y == 0 || y == size - 1 ||
            px[y * size + x - 1] == 0 || px[y * size + x + 1] == 0 ||
            px[(y - 1) * size + x] == 0 || px[(y + 1) * size + x] == 0
          if (isEdge) pal.midDark else pal.shadow
        } else {
          val rr = (c ushr 16) and 0xFF
          val gg = (c ushr 8) and 0xFF
          val bb = c and 0xFF
          val lum = 0.299f * rr + 0.587f * gg + 0.114f * bb
          when {
            lum < 72f -> pal.ink
            lum < 145f -> pal.midDark
            lum < 220f -> pal.midLight
            else -> pal.lightest
          }
        }
        p.color = monoColor
        canvas.drawRect(
          startX + x * cellPx,
          startY + y * cellPx,
          startX + (x + 1) * cellPx,
          startY + (y + 1) * cellPx,
          p,
        )
      }
    }
  }

  private fun drawMonochromePetGrid(
    canvas: Canvas,
    grid: List<String>,
    centerX: Int,
    bottomY: Int,
    cellPx: Int,
    species: PetSpecies?,
    sleeping: Boolean,
    pal: LcdPalette,
  ) {
    val rows = grid.size
    val cols = grid.firstOrNull()?.length ?: return
    val startX = centerX - (cols * cellPx) / 2
    val startY = bottomY - rows * cellPx
    val p = Paint().apply { isAntiAlias = false; style = Paint.Style.FILL }

    for (r in 0 until rows) {
      val rowStr = grid[r]
      for (c in 0 until cols) {
        val ch = rowStr[c]
        if (ch == '.') continue
        val monoColor = if (sleeping && species != null) {
          val isEdge = r == 0 || r == rows - 1 || c == 0 || c == cols - 1 ||
            grid[r - 1][c] == '.' || grid[r + 1][c] == '.' ||
            rowStr[c - 1] == '.' || rowStr[c + 1] == '.'
          if (isEdge) pal.midDark else pal.shadow
        } else {
          when (ch) {
            'O' -> pal.ink
            'E' -> if (sleeping) pal.midDark else pal.ink
            'I' -> if (sleeping) pal.midLight else pal.lightest
            else -> {
              val argb = PixelSpriteAtlas.resolvePixelArgb(
                ch = ch,
                palette = species?.defaultPalette ?: com.aistudio.pocketpal.shared.SpeciesPalette.SAGE_MOSS,
                sleeping = sleeping,
                accessoryColor = 0xFF333333L,
                species = species,
              )
              if (argb == null) {
                pal.midLight
              } else {
                val rr = ((argb ushr 16) and 0xFFL).toInt()
                val gg = ((argb ushr 8) and 0xFFL).toInt()
                val bb = (argb and 0xFFL).toInt()
                val lum = (0.299f * rr + 0.587f * gg + 0.114f * bb)
                when {
                  lum < 72f -> pal.ink
                  lum < 138f -> pal.midDark
                  lum < 210f -> pal.midLight
                  else -> pal.lightest
                }
              }
            }
          }
        }
        p.color = monoColor
        canvas.drawRect(
          (startX + c * cellPx).toFloat(),
          (startY + r * cellPx).toFloat(),
          (startX + (c + 1) * cellPx).toFloat(),
          (startY + (r + 1) * cellPx).toFloat(),
          p,
        )
      }
    }
  }

  private fun drawMonoGrid(
    canvas: Canvas,
    grid: List<String>,
    startX: Int,
    startY: Int,
    cellPx: Int,
    color: Int,
  ) {
    val p = Paint().apply { isAntiAlias = false; style = Paint.Style.FILL; this.color = color }
    for (r in grid.indices) {
      val row = grid[r]
      for (c in row.indices) {
        if (row[c] == '#') {
          canvas.drawRect(
            (startX + c * cellPx).toFloat(),
            (startY + r * cellPx).toFloat(),
            (startX + (c + 1) * cellPx).toFloat(),
            (startY + (r + 1) * cellPx).toFloat(),
            p,
          )
        }
      }
    }
  }

  private fun drawConsoleButtons(canvas: Canvas) {
    // Centers aligned cleanly inside the 4 slice columns:
    // [0..114] -> 83, [114..180] -> 147, [180..246] -> 213, [246..360] -> 277
    data class ConsoleBtn(val cx: Float, val cy: Float, val label: String)
    val buttons = listOf(
      ConsoleBtn(83f, 306f, "CANCEL"),
      ConsoleBtn(147f, 314f, "LEFT"),
      ConsoleBtn(213f, 314f, "RIGHT"),
      ConsoleBtn(277f, 306f, "ENTER"),
    )

    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(0x10, 0x1E, 0x45)
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textSize = 13.5f
      textAlign = Paint.Align.CENTER
    }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 3.2f
      color = Color.rgb(0x1A, 0x10, 0x42)
    }

    for (btn in buttons) {
      val r = 20.5f
      // Button socket shadow
      fillPaint.shader = null
      fillPaint.color = Color.argb(120, 14, 24, 62)
      canvas.drawCircle(btn.cx, btn.cy + 3.5f, r + 1.5f, fillPaint)

      // 3D glossy purple button dome
      fillPaint.shader = LinearGradient(
        btn.cx - r, btn.cy - r, btn.cx + r, btn.cy + r,
        intArrayOf(
          Color.rgb(0xB1, 0x86, 0xFF),
          Color.rgb(0x7A, 0x47, 0xE6),
          Color.rgb(0x4C, 0x22, 0xA8),
        ),
        floatArrayOf(0f, 0.55f, 1f),
        Shader.TileMode.CLAMP,
      )
      canvas.drawCircle(btn.cx, btn.cy, r, fillPaint)
      fillPaint.shader = null
      canvas.drawCircle(btn.cx, btn.cy, r, rimPaint)

      // Crisp specular highlight
      fillPaint.color = Color.argb(165, 255, 255, 255)
      canvas.drawOval(
        RectF(btn.cx - 10f, btn.cy - 13f, btn.cx - 1f, btn.cy - 6f),
        fillPaint,
      )

      // Subtle dark text with light edge halo for readability
      val haloPaint = Paint(labelPaint).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
        color = Color.argb(110, 190, 224, 255)
      }
      val labelY = btn.cy + r + 16f
      canvas.drawText(btn.label, btn.cx, labelY, haloPaint)
      canvas.drawText(btn.label, btn.cx, labelY, labelPaint)
    }
  }

  private fun drawPixelText(
    canvas: Canvas,
    text: String,
    x: Int,
    y: Int,
    scale: Int,
    color: Int,
    centered: Boolean,
  ) {
    val clean = text.uppercase()
    val glyphW = 4
    val spacing = 1
    val totalW = if (clean.isEmpty()) 0 else (clean.length * (glyphW + spacing) - spacing) * scale
    var cursorX = if (centered) x - totalW / 2 else x
    val p = Paint().apply { isAntiAlias = false; style = Paint.Style.FILL; this.color = color }
    for (ch in clean) {
      val glyph = PIXEL_FONT_4X5[ch] ?: PIXEL_FONT_4X5[' ']!!
      for (r in glyph.indices) {
        val row = glyph[r]
        for (c in row.indices) {
          if (row[c] == '#') {
            canvas.drawRect(
              (cursorX + c * scale).toFloat(),
              (y + r * scale).toFloat(),
              (cursorX + (c + 1) * scale).toFloat(),
              (y + (r + 1) * scale).toFloat(),
              p,
            )
          }
        }
      }
      cursorX += (glyphW + spacing) * scale
    }
  }

  // Crisp 1-bit monochrome LCD menu icons (10x9 / 9x9 grids)
  private val ICON_FOOD = listOf(
    "#.#.#..##.",
    "#.#.#.###.",
    "#.#.#.###.",
    "#####.###.",
    "..#....##.",
    "..#....##.",
    "..#....##.",
    "..#....##.",
    "..#....##.",
  )

  private val ICON_MEDICINE = listOf(
    "...####...",
    "..#....#..",
    ".########.",
    "#...##...#",
    "#..####..#",
    "#...##...#",
    "#........#",
    ".########.",
    "..........",
  )

  private val ICON_CLEANUP = listOf(
    "......##..",
    ".....##...",
    "....##....",
    "...##.....",
    "..####....",
    ".######...",
    ".##.###...",
    "##.#.###..",
    "#..#..##..",
  )

  private val ICON_BULB = listOf(
    "#...#...#.",
    "..#####...",
    ".#.....#..",
    "#..###..#.",
    ".#.....#..",
    "..#####...",
    "...###....",
    "...###....",
    "....#.....",
  )

  private val ICON_MOON = listOf(
    "....####..",
    "..###.....",
    ".###......",
    "###.......",
    "###.......",
    "###...#...",
    ".###.###..",
    "..#####...",
    "...###....",
  )

  private val ICON_POOP = listOf(
    "....#...",
    "...##...",
    "..####..",
    ".##..##.",
    "########",
    "##.##.##",
    "########",
    ".######.",
  )

  private val ICON_ZZZ = listOf(
    "####......",
    "..#...###.",
    ".#.....#..",
    "####..###.",
    "..........",
    "..###.....",
    "...#......",
    "..###.....",
  )

  private val ICON_SICK_WAVES = listOf(
    ".#...#..",
    "#...#...",
    ".#...#..",
    "..#...#.",
    ".#...#..",
    "#...#...",
    ".#...#..",
    "..#...#.",
  )

  private val ICON_THERMOMETER = listOf(
    "..###...",
    ".#.#.#..",
    ".#.#.#..",
    ".#####..",
    ".#####..",
    "#######.",
    "#######.",
    ".#####..",
    "..###...",
  )

  // Compact 4x5 uppercase bitmap font for crisp integer-pixel LCD labels
  private val PIXEL_FONT_4X5: Map<Char, List<String>> = mapOf(
    ' ' to listOf("....", "....", "....", "....", "...."),
    'A' to listOf(".##.", "#..#", "####", "#..#", "#..#"),
    'B' to listOf("###.", "#..#", "###.", "#..#", "###."),
    'C' to listOf(".###", "#...", "#...", "#...", ".###"),
    'D' to listOf("###.", "#..#", "#..#", "#..#", "###."),
    'E' to listOf("####", "#...", "###.", "#...", "####"),
    'F' to listOf("####", "#...", "###.", "#...", "#..."),
    'G' to listOf(".###", "#...", "#.##", "#..#", ".###"),
    'H' to listOf("#..#", "#..#", "####", "#..#", "#..#"),
    'I' to listOf("###.", ".#..", ".#..", ".#..", "###."),
    'J' to listOf("..##", "...#", "...#", "#..#", ".##."),
    'K' to listOf("#..#", "#.#.", "##..", "#.#.", "#..#"),
    'L' to listOf("#...", "#...", "#...", "#...", "####"),
    'M' to listOf("#..#", "####", "####", "#..#", "#..#"),
    'N' to listOf("#..#", "##.#", "#.##", "#..#", "#..#"),
    'O' to listOf(".##.", "#..#", "#..#", "#..#", ".##."),
    'P' to listOf("###.", "#..#", "###.", "#...", "#..."),
    'Q' to listOf(".##.", "#..#", "#.##", ".##.", "...#"),
    'R' to listOf("###.", "#..#", "###.", "#.#.", "#..#"),
    'S' to listOf(".###", "#...", ".##.", "...#", "###."),
    'T' to listOf("####", ".#..", ".#..", ".#..", ".#.."),
    'U' to listOf("#..#", "#..#", "#..#", "#..#", ".##."),
    'V' to listOf("#..#", "#..#", "#..#", ".##.", ".#.."),
    'W' to listOf("#..#", "#..#", "####", "####", "#..#"),
    'X' to listOf("#..#", ".##.", ".##.", ".##.", "#..#"),
    'Y' to listOf("#..#", "#..#", ".##.", ".#..", ".#.."),
    'Z' to listOf("####", "..#.", ".#..", "#...", "####"),
    '0' to listOf(".##.", "#.##", "##.#", "#..#", ".##."),
    '1' to listOf(".#..", "##..", ".#..", ".#..", "###."),
    '2' to listOf("###.", "...#", ".##.", "#...", "####"),
    '3' to listOf("###.", "...#", ".##.", "...#", "###."),
    '4' to listOf("#..#", "#..#", "####", "...#", "...#"),
    '5' to listOf("####", "#...", "###.", "...#", "###."),
    '6' to listOf(".###", "#...", "###.", "#..#", ".##."),
    '7' to listOf("####", "...#", "..#.", ".#..", ".#.."),
    '8' to listOf(".##.", "#..#", ".##.", "#..#", ".##."),
    '9' to listOf(".##.", "#..#", ".###", "...#", "###."),
    '!' to listOf(".#..", ".#..", ".#..", "....", ".#.."),
    '/' to listOf("...#", "..#.", ".#..", "#...", "...."),
    '.' to listOf("....", "....", "....", "....", ".#.."),
    '-' to listOf("....", "....", "####", "....", "...."),
    ':' to listOf("....", ".#..", "....", ".#..", "...."),
  )

  fun computeDisplaySizeDp(containerWidthDp: Float, containerHeightDp: Float): Pair<Float, Float> {
    val safeW = containerWidthDp.coerceAtLeast(120f)
    val safeH = containerHeightDp.coerceAtLeast(130f)
    val aspect = CANVAS_WIDTH.toFloat() / CANVAS_HEIGHT.toFloat()
    val widthIfHeightBound = safeH * aspect
    return if (widthIfHeightBound <= safeW) {
      widthIfHeightBound to safeH
    } else {
      safeW to (safeW / aspect)
    }
  }
}
