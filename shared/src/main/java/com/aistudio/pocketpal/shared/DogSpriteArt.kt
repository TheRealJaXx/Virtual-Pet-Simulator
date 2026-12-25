package com.aistudio.pocketpal.shared

import kotlin.math.roundToInt

/**
 * Pure-Kotlin 64x64 pixel-art Dog renderer, crafted faithfully after the user's Dog sprite sheet:
 * - Warm Cavalier / Spaniel chestnut-brown floppy ears with soft layered curls & crisp rim shading
 * - Signature crisp white forehead blaze flowing between big glossy double-sparkle dark eyes into
 *   the plump white muzzle, chest bib, belly, front puppy socks, and cream tail tip
 * - Baby Dog: petite plump puppy, fluffy floppy ears, stubby paws, happy smile, bouncy stubby tail
 * - Teen Dog: taller lively build, vibrant red collar with gleaming round gold charm tag
 * - Adult Dog: proud full stance, lush feathered curled cream-tipped tail, bright red triangular bandana
 * - 6 smooth 4-frame animations: WALK, HAPPY_JUMP, HUNGRY, SICK, IDLE_SITTING, SLEEPING
 *
 * Zero PNG assets, unified locked rig across every evolution stage and frame,
 * crisp 4-neighbor ink outlines, and direct JVM unit-test rendering.
 */
object DogSpriteArt {
  const val SIZE = 64

  // Warm Cavalier / Spaniel palette tuned directly from the user's Dog sheet
  private const val INK = 0xFF1F120C.toInt()
  private const val FUR = 0xFFC9681D.toInt()
  private const val FUR_HI = 0xFFE9963C.toInt()
  private const val FUR_BRIGHT = 0xFFF7B963.toInt()
  private const val FUR_SHADE = 0xFF91400E.toInt()
  private const val FUR_DARK = 0xFF5E2506.toInt()

  private const val CREAM = 0xFFFFFAF0.toInt()
  private const val CREAM_MID = 0xFFF6E6CD.toInt()
  private const val CREAM_SHADE = 0xFFDBC1A0.toInt()

  private const val EYE = 0xFF160D0B.toInt()
  private const val NOSE = 0xFF1E1210.toInt()
  private const val SHINE = 0xFFFFFFFF.toInt()
  private const val TONGUE = 0xFFF2677C.toInt()
  private const val TONGUE_HI = 0xFFFFA0AF.toInt()
  private const val MOUTH_IN = 0xFF571421.toInt()
  private const val BLUSH = 0xFFF49AA7.toInt()

  private const val RED = 0xFFDA2227.toInt()
  private const val RED_HI = 0xFFFF5552.toInt()
  private const val RED_SHADE = 0xFF961217.toInt()
  private const val GOLD = 0xFFFFD036.toInt()
  private const val GOLD_HI = 0xFFFFF0A6.toInt()
  private const val GOLD_SHADE = 0xFFBF7C0A.toInt()

  private const val SICK_SWIRL = 0xFF2B2430.toInt()

  private data class StageDims(
    val headRx: Float,
    val headRy: Float,
    val earRx: Float,
    val earRy: Float,
    val earDrop: Float,
    val earWaveAmp: Float,
    val bodyRx: Float,
    val bodyRy: Float,
    val neckLift: Float,
    val legLen: Float,
    val legR: Float,
    val eyeR: Float,
    val tailScale: Float,
    val tailFeathered: Boolean,
    val hasCollar: Boolean,
    val hasBandana: Boolean,
    val snoutLen: Float,
  )

  private fun dimsFor(stage: EvolutionStage): StageDims = when (stage) {
    EvolutionStage.BABY -> StageDims(
      headRx = 10.6f, headRy = 9.0f,
      earRx = 4.2f, earRy = 7.4f,
      earDrop = 2.0f, earWaveAmp = 0.0f,
      bodyRx = 7.5f, bodyRy = 5.3f,
      neckLift = 1.6f,
      legLen = 5.2f, legR = 2.15f,
      eyeR = 2.3f,
      tailScale = 0.78f, tailFeathered = false,
      hasCollar = false, hasBandana = false,
      snoutLen = 1.3f,
    )
    EvolutionStage.TEEN -> StageDims(
      headRx = 11.2f, headRy = 9.4f,
      earRx = 4.7f, earRy = 8.4f,
      earDrop = 2.4f, earWaveAmp = 0.5f,
      bodyRx = 9.0f, bodyRy = 6.2f,
      neckLift = 2.8f,
      legLen = 7.0f, legR = 2.35f,
      eyeR = 2.35f,
      tailScale = 0.96f, tailFeathered = false,
      hasCollar = true, hasBandana = false,
      snoutLen = 1.8f,
    )
    EvolutionStage.ADULT, EvolutionStage.EGG -> StageDims(
      headRx = 11.7f, headRy = 9.8f,
      earRx = 5.1f, earRy = 9.2f,
      earDrop = 2.8f, earWaveAmp = 0.85f,
      bodyRx = 10.4f, bodyRy = 7.0f,
      neckLift = 3.4f,
      legLen = 8.2f, legR = 2.6f,
      eyeR = 2.45f,
      tailScale = 1.10f, tailFeathered = true,
      hasCollar = false, hasBandana = true,
      snoutLen = 2.2f,
    )
  }

  /**
   * Renders one crisp 64x64 ARGB pixel-art frame for the requested stage, animation, and frame (0..3).
   */
  fun renderFrame(
    stage: EvolutionStage,
    anim: ProceduralPetAnim,
    frame: Int,
    sick: Boolean = false,
    silhouette: Boolean = false,
    silhouetteArgb: Int = 0xFF3E4452.toInt(),
    flipHorizontal: Boolean = false,
    eyesClosedOverride: Boolean = false,
    eyeGazeX: Int = 0,
    showEmote: Boolean = false,
  ): IntArray {
    val c = PixelCanvas(SIZE, SIZE)
    val d = dimsFor(stage)
    val f = frame.mod(4)

    when (anim) {
      ProceduralPetAnim.WALK -> drawWalk(c, d, f, eyesClosedOverride, eyeGazeX)
      ProceduralPetAnim.HAPPY_JUMP -> drawHappyJump(c, d, f)
      ProceduralPetAnim.HUNGRY -> drawHungry(c, d, f, eyeGazeX)
      ProceduralPetAnim.SICK -> drawSick(c, d, f, showEmote)
      ProceduralPetAnim.IDLE_SITTING -> drawSitting(c, d, f, eyesClosedOverride, eyeGazeX)
      ProceduralPetAnim.SLEEPING -> drawSleeping(c, d, f)
    }

    // Sunny warm highlight along top edges of ginger fur before crisp auto-outline
    c.applyTopWarmHighlight(FUR, FUR_HI)
    c.applyAutoOutline(INK)

    // Draw floating sick dizzy swirl AFTER auto-outline so its thin spiral stays delicate & airy
    if (showEmote && anim == ProceduralPetAnim.SICK && !silhouette) {
      val sx = 47
      val sy = (if (f % 2 == 0) 24 else 22) - (if (stage == EvolutionStage.ADULT) 2 else 0)
      drawDizzySwirl(c, sx, sy)
    }

    if (silhouette) {
      c.toSilhouette(silhouetteArgb)
    } else if (sick && anim != ProceduralPetAnim.SLEEPING) {
      c.applyWarmSickTint(INK)
    }

    if (flipHorizontal) {
      c.flipHorizontal()
    }
    return c.pixels
  }

  // -------------------------------------------------------------------------
  // WALK (4-frame lively puppy trot with clear head/neck/chest separation!)
  // -------------------------------------------------------------------------
  private fun drawWalk(
    c: PixelCanvas,
    d: StageDims,
    f: Int,
    eyesClosed: Boolean,
    eyeGazeX: Int,
  ) {
    val groundY = 56.0f
    val bobY = when (f) { 0 -> 0f; 1 -> -1.4f; 2 -> -0.2f; else -> -1.2f }
    val swing = when (f) { 0 -> 3.6f; 1 -> 1.0f; 2 -> -3.6f; else -> -0.8f }
    val liftNF = when (f) { 0 -> 0f; 1 -> 2.6f; 2 -> 0f; else -> 0.6f }
    val liftNB = when (f) { 0 -> 0f; 1 -> 0.6f; 2 -> 0f; else -> 2.6f }
    val liftFF = when (f) { 0 -> 1.0f; 1 -> 0f; 2 -> 2.4f; else -> 0f }
    val liftFB = when (f) { 0 -> 2.2f; 1 -> 0f; 2 -> 0.8f; else -> 0f }

    val bodyCx = 27.5f
    val bodyCy = groundY - d.legLen - d.bodyRy * 0.58f + bobY
    val headCx = bodyCx + d.bodyRx * 0.72f
    val headCy = bodyCy - d.bodyRy * 0.74f - d.headRy * 0.42f - d.neckLift + (if (f == 1 || f == 3) -0.5f else 0f)

    // 1. Far-side shaded legs
    drawDogLeg(c, bodyCx + d.bodyRx * 0.48f + swing * 0.85f, bodyCy + 1.5f, groundY - liftFF, d.legR * 0.90f, FUR_SHADE, CREAM_SHADE, kneeOffset = 0.6f)
    drawDogLeg(c, bodyCx - d.bodyRx * 0.58f - swing * 0.85f, bodyCy + 1.5f, groundY - liftFB, d.legR * 0.92f, FUR_SHADE, CREAM_SHADE, kneeOffset = -0.6f)

    // 2. Cheerful wagging tail (lush feathered arch on Adult!)
    val wag = when (f) { 0 -> -1.8f; 1 -> 0.8f; 2 -> 2.8f; else -> 0.8f }
    drawTail(c, d, bodyCx - d.bodyRx + 1.4f, bodyCy - 1.0f, wagX = wag, droop = 0f, curledHigh = d.tailFeathered)

    // 3. Standing body & neck bridge so head never sinks into torso
    drawNeckBridge(c, bodyCx + d.bodyRx * 0.48f, bodyCy - 1.2f, headCx - 1.6f, headCy + d.headRy * 0.58f, d.bodyRy * 0.74f)
    drawStandingBody(c, bodyCx, bodyCy, d)

    // 4. Near-side front & hind legs with rounded cream puppy paws
    drawDogLeg(c, bodyCx + d.bodyRx * 0.36f - swing, bodyCy + 2.0f, groundY - liftNF, d.legR, FUR, CREAM, kneeOffset = 0.5f, whiteSockRatio = 0.56f)
    drawDogLeg(c, bodyCx - d.bodyRx * 0.44f + swing, bodyCy + 2.0f, groundY - liftNB, d.legR * 1.04f, FUR, CREAM, kneeOffset = -0.8f, whiteSockRatio = 0.46f)

    // 5. Teen red collar + gold tag / Adult red bandana
    drawNeckwear(c, d, headCx - 1.6f, headCy + d.headRy * 0.88f, bodyCx + d.bodyRx * 0.54f, bodyCy + 0.8f)

    // 6. Expressive head
    val earFlare = when (f) { 0 -> 0.0f; 1 -> 0.14f; 2 -> 0.02f; else -> 0.10f }
    val mouth = when {
      d.hasBandana -> MouthStyle.HAPPY_TONGUE
      d.hasCollar && (f == 1 || f == 3) -> MouthStyle.HAPPY_TONGUE
      else -> MouthStyle.SMILE
    }
    drawHead(
      c = c,
      cx = headCx,
      cy = headCy,
      d = d,
      eyeStyle = if (eyesClosed) EyeStyle.CLOSED_SOFT else EyeStyle.NORMAL,
      mouthStyle = mouth,
      eyeGazeX = eyeGazeX,
      earFlareRad = earFlare,
      earDroopY = 0f,
      sadBrows = false,
      headBob = if (f == 1 || f == 3) -0.4f else 0f,
    )
  }

  // -------------------------------------------------------------------------
  // HAPPY JUMP (4-frame joyful bounding leap matching the sheet!)
  // -------------------------------------------------------------------------
  private fun drawHappyJump(c: PixelCanvas, d: StageDims, f: Int) {
    val groundY = 56.0f
    // Frame 0: crouch anticipation | 1: upward spring | 2: peak joyful hang | 3: smooth landing descend
    val lift = when (f) { 0 -> 0.0f; 1 -> 6.8f; 2 -> 10.2f; else -> 4.6f }
    val bodyAngle = when (f) { 0 -> -0.18f; 1 -> -0.58f; 2 -> -0.68f; else -> -0.42f }
    val bodyRx = d.bodyRx * when (f) { 0 -> 1.04f; 1 -> 1.06f; 2 -> 1.08f; else -> 1.04f }
    val bodyRy = d.bodyRy * when (f) { 0 -> 0.94f; 1 -> 0.95f; 2 -> 0.94f; else -> 0.96f }
    val bodyCx = 28.5f
    val bodyCy = groundY - d.legLen - bodyRy * 0.72f - lift
    val headCx = bodyCx + when (f) { 0 -> 4.2f; 1 -> 4.8f; 2 -> 5.0f; else -> 4.5f }
    val headCy = bodyCy - bodyRy * 0.92f - d.headRy * 0.56f - d.neckLift * 0.85f

    // Exuberant wagging feathered tail curving up behind!
    val flick = when (f) { 0 -> -1.0f; 1 -> 2.4f; 2 -> 3.8f; else -> 1.6f }
    drawTail(c, d, bodyCx - bodyRx * 0.78f, bodyCy + bodyRy * 0.35f, wagX = flick, droop = -1.0f, curledHigh = d.tailFeathered)

    // Back legs springing forcefully down & back (clear athletic joyful jump!)
    val backReach = when (f) { 0 -> 1.2f; 1 -> 4.2f; 2 -> 5.4f; else -> 3.0f }
    val backFootY = when (f) { 0 -> groundY; 1 -> bodyCy + bodyRy + d.legLen * 1.12f; 2 -> bodyCy + bodyRy + d.legLen * 1.02f; else -> bodyCy + bodyRy + d.legLen * 1.12f }
    drawDogLeg(c, bodyCx - bodyRx * 0.38f, bodyCy + 3.0f, backFootY.coerceAtMost(groundY), d.legR * 0.92f, FUR_SHADE, CREAM_SHADE, endOffsetX = -backReach, whiteSockRatio = 0.48f)
    drawDogLeg(c, bodyCx - bodyRx * 0.08f, bodyCy + 3.4f, (backFootY + 1.0f).coerceAtMost(groundY), d.legR, FUR, CREAM, endOffsetX = -backReach * 0.55f, whiteSockRatio = 0.52f)

    // Upright bounding torso + neck bridge
    drawNeckBridge(c, bodyCx + bodyRx * 0.32f, bodyCy - 2.0f, headCx - 1.2f, headCy + d.headRy * 0.56f, d.bodyRy * 0.72f)
    c.fillRotatedEllipse(bodyCx, bodyCy, bodyRx, bodyRy, bodyAngle, FUR)
    c.fillRotatedEllipseIfFilled(bodyCx - 1.4f, bodyCy - bodyRy * 0.25f, bodyRx * 0.72f, bodyRy * 0.50f, bodyAngle, FUR_SHADE)
    c.fillRotatedEllipseIfFilled(bodyCx - 1.8f, bodyCy - bodyRy * 0.36f, bodyRx * 0.48f, bodyRy * 0.28f, bodyAngle, FUR_BRIGHT)
    c.fillRotatedEllipseIfFilled(bodyCx + bodyRx * 0.24f, bodyCy + bodyRy * 0.32f, bodyRx * 0.76f, bodyRy * 0.62f, bodyAngle, CREAM)
    c.fillRotatedEllipseIfFilled(bodyCx - bodyRx * 0.08f, bodyCy + bodyRy * 0.66f, bodyRx * 0.54f, bodyRy * 0.28f, bodyAngle, CREAM_SHADE)

    // Front paws lifted high & waving excitedly forward!
    val pawUpY = when (f) { 0 -> groundY - 2.2f; 1 -> bodyCy - 2.0f; 2 -> bodyCy - 3.6f; else -> bodyCy - 0.6f }
    val pawOutX = when (f) { 0 -> 2.8f; 1 -> 7.6f; 2 -> 8.8f; else -> 6.4f }
    drawDogLeg(c, bodyCx + bodyRx * 0.38f, bodyCy - 0.4f, pawUpY - 0.8f, d.legR * 0.90f, FUR_SHADE, CREAM_SHADE, endOffsetX = pawOutX + 1.2f, whiteSockRatio = 0.62f)
    drawDogLeg(c, bodyCx + bodyRx * 0.24f, bodyCy + 1.2f, pawUpY + 1.4f, d.legR, FUR, CREAM, endOffsetX = pawOutX - 0.4f, whiteSockRatio = 0.62f)

    drawNeckwear(c, d, headCx - 1.4f, headCy + d.headRy * 0.86f, bodyCx + bodyRx * 0.48f, bodyCy - 0.6f, flare = if (f == 2) 1.0f else 0f)

    val earFlare = when (f) { 0 -> 0.02f; 1 -> 0.26f; 2 -> 0.36f; else -> 0.18f }
    drawHead(
      c = c,
      cx = headCx,
      cy = headCy,
      d = d,
      eyeStyle = EyeStyle.HAPPY_ARC,
      mouthStyle = if (f == 0) MouthStyle.HAPPY_TONGUE else MouthStyle.OPEN_TONGUE_BIG,
      eyeGazeX = 0,
      earFlareRad = earFlare,
      earDroopY = if (f == 2) -1.2f else -0.4f,
      sadBrows = false,
      headBob = -0.4f,
      showBlush = true,
    )
  }

  // -------------------------------------------------------------------------
  // HUNGRY (4-frame eager begging sit with tilted chin & happy panting!)
  // -------------------------------------------------------------------------
  private fun drawHungry(c: PixelCanvas, d: StageDims, f: Int, eyeGazeX: Int) {
    val groundY = 56.0f
    val leanY = when (f) { 0 -> 0f; 1 -> -0.9f; 2 -> -1.5f; else -> -0.5f }
    val bodyCx = 29.0f
    val bodyCy = groundY - d.bodyRy * 1.15f - 1.5f + leanY * 0.4f
    val headCx = bodyCx + 2.4f + (if (f == 2) 0.8f else 0f)
    val headCy = bodyCy - d.bodyRy * 0.90f - d.headRy * 0.56f - d.neckLift * 0.52f + leanY

    val wag = when (f) { 0 -> -1.6f; 1 -> 1.8f; 2 -> 3.4f; else -> 0.6f }
    drawTail(c, d, bodyCx - d.bodyRx * 0.70f, groundY - 4.4f, wagX = wag, droop = 0.2f, curledHigh = d.tailFeathered)

    drawNeckBridge(c, bodyCx + 1.0f, bodyCy - 2.2f, headCx - 1.0f, headCy + d.headRy * 0.56f, d.bodyRy * 0.72f)
    drawSeatedBody(c, bodyCx, bodyCy, groundY, d)

    // Front paws: eagerly raises near paw on peak frame 2!
    if (f == 2) {
      drawDogLeg(c, bodyCx + d.bodyRx * 0.24f, bodyCy - 0.6f, groundY, d.legR * 0.94f, FUR_SHADE, CREAM_SHADE, whiteSockRatio = 0.62f)
      drawDogLeg(c, bodyCx + d.bodyRx * 0.58f, bodyCy - 1.2f, groundY - 4.6f, d.legR, FUR, CREAM, endOffsetX = 3.2f, whiteSockRatio = 0.66f)
    } else {
      drawDogLeg(c, bodyCx + d.bodyRx * 0.20f, bodyCy - 0.5f, groundY, d.legR * 0.94f, FUR_SHADE, CREAM_SHADE, whiteSockRatio = 0.62f)
      drawDogLeg(c, bodyCx + d.bodyRx * 0.52f, bodyCy - 0.5f, groundY, d.legR, FUR, CREAM, whiteSockRatio = 0.62f)
    }

    drawNeckwear(c, d, headCx - 1.4f, headCy + d.headRy * 0.88f, bodyCx + d.bodyRx * 0.42f, bodyCy - 0.2f)

    drawHead(
      c = c,
      cx = headCx,
      cy = headCy,
      d = d,
      eyeStyle = EyeStyle.WIDE_BEG,
      mouthStyle = if (f == 1 || f == 2) MouthStyle.HAPPY_TONGUE else MouthStyle.HOPEFUL_OPEN,
      eyeGazeX = eyeGazeX,
      earFlareRad = if (f == 2) 0.14f else 0.04f,
      earDroopY = -0.3f,
      sadBrows = false,
      headBob = leanY * 0.3f,
      showBlush = f == 2,
    )
  }

  // -------------------------------------------------------------------------
  // SICK (4-frame lying flat on belly & paws with sad brows & crisp floor line!)
  // -------------------------------------------------------------------------
  private fun drawSick(c: PixelCanvas, d: StageDims, f: Int, showEmote: Boolean) {
    val groundY = 56.0f
    val breath = when (f) { 0 -> 0f; 1 -> 0.7f; 2 -> 1.1f; else -> 0.4f }
    val bodyCx = 27.5f
    val bodyCy = groundY - d.bodyRy * 0.86f + breath * 0.4f
    val headCx = bodyCx + d.bodyRx * 0.56f
    // Keep head lifted enough so floppy ears rest neatly on the floor line, never below paws!
    val headCy = (bodyCy - d.bodyRy * 0.52f - d.headRy * 0.42f + breath).coerceAtMost(groundY - d.headRy - 4.4f)

    // Low limp tail resting near floor
    drawTail(c, d, bodyCx - d.bodyRx * 0.82f, groundY - 3.6f, wagX = -1.2f, droop = 3.2f, curledHigh = false)

    // Low huddled lying body
    c.fillEllipse(bodyCx, bodyCy, d.bodyRx * 1.12f, d.bodyRy * 0.90f, FUR)
    c.fillEllipseIfFilled(bodyCx - 1.5f, bodyCy - d.bodyRy * 0.28f, d.bodyRx * 0.72f, d.bodyRy * 0.48f, FUR_SHADE)
    c.fillEllipseIfFilled(bodyCx + 2.0f, bodyCy + d.bodyRy * 0.42f, d.bodyRx * 0.76f, d.bodyRy * 0.54f, CREAM)
    c.fillEllipseIfFilled(bodyCx, bodyCy + d.bodyRy * 0.76f, d.bodyRx * 0.85f, d.bodyRy * 0.28f, CREAM_SHADE)

    // Tucked paws resting flat right in front
    c.fillEllipse(bodyCx + d.bodyRx * 0.44f, groundY - 2.2f, d.legR * 1.45f, 2.2f, CREAM_SHADE)
    c.fillEllipse(bodyCx + d.bodyRx * 0.86f, groundY - 2.2f, d.legR * 1.55f, 2.3f, CREAM)

    drawNeckwear(c, d, headCx - 1.4f, headCy + d.headRy * 0.86f, bodyCx + d.bodyRx * 0.52f, bodyCy + 0.6f, maxBottomY = groundY - 2.0f)

    val eyeStyle = if (f == 2 || f == 3) EyeStyle.CLOSED_SAD else EyeStyle.SAD_HALF
    drawHead(
      c = c,
      cx = headCx,
      cy = headCy,
      d = d,
      eyeStyle = eyeStyle,
      mouthStyle = MouthStyle.SAD_FROWN,
      eyeGazeX = 0,
      earFlareRad = -0.18f,
      earDroopY = 1.6f,
      sadBrows = true,
      headBob = breath * 0.25f,
      maxEarBottomY = groundY - 1.2f,
    )
  }

  // -------------------------------------------------------------------------
  // IDLE SITTING (4-frame sweet upright sit with blink & cheerful tongue peek!)
  // -------------------------------------------------------------------------
  private fun drawSitting(
    c: PixelCanvas,
    d: StageDims,
    f: Int,
    eyesClosed: Boolean,
    eyeGazeX: Int,
  ) {
    val groundY = 56.0f
    val breath = if (f == 1 || f == 3) -0.55f else 0f
    val bodyCx = 29.0f
    val bodyCy = groundY - d.bodyRy * 1.15f - 1.5f + breath * 0.4f
    val headCx = bodyCx + 2.2f
    val headCy = bodyCy - d.bodyRy * 0.88f - d.headRy * 0.56f - d.neckLift * 0.52f + breath

    // Gentle wagging tail
    val wag = when (f) { 0 -> 0f; 1 -> 1.8f; 2 -> 2.8f; else -> 1.0f }
    drawTail(c, d, bodyCx - d.bodyRx * 0.70f, groundY - 4.4f, wagX = wag, droop = 0.4f, curledHigh = d.tailFeathered)

    drawNeckBridge(c, bodyCx + 1.0f, bodyCy - 2.2f, headCx - 1.0f, headCy + d.headRy * 0.56f, d.bodyRy * 0.72f)
    drawSeatedBody(c, bodyCx, bodyCy, groundY, d)

    // Subtle crisp inner shade line separating seated chest & haunch
    c.drawStripeIfFilled(bodyCx - 0.6f, groundY - 11.0f, bodyCx - 1.2f, groundY - 3.0f, 0.55f, FUR_DARK)

    // Neat planted front white puppy paws
    drawDogLeg(c, bodyCx + d.bodyRx * 0.22f, bodyCy - 0.5f, groundY, d.legR * 0.94f, FUR_SHADE, CREAM_SHADE, whiteSockRatio = 0.64f)
    drawDogLeg(c, bodyCx + d.bodyRx * 0.56f, bodyCy - 0.5f, groundY, d.legR, FUR, CREAM, whiteSockRatio = 0.64f)

    drawNeckwear(c, d, headCx - 1.4f, headCy + d.headRy * 0.88f, bodyCx + d.bodyRx * 0.42f, bodyCy - 0.2f)

    val eyeStyle = when {
      eyesClosed || f == 2 -> EyeStyle.CLOSED_HAPPY
      else -> EyeStyle.NORMAL
    }
    drawHead(
      c = c,
      cx = headCx,
      cy = headCy,
      d = d,
      eyeStyle = eyeStyle,
      mouthStyle = if (f == 1) MouthStyle.HAPPY_TONGUE else MouthStyle.SMILE,
      eyeGazeX = eyeGazeX,
      earFlareRad = if (f == 1) 0.05f else 0f,
      earDroopY = if (f == 2) 0.4f else 0f,
      sadBrows = false,
      headBob = 0f,
      showBlush = f == 2,
    )
  }

  // -------------------------------------------------------------------------
  // SLEEPING (4-frame peaceful curled puppy nap resting head neatly on paws!)
  // -------------------------------------------------------------------------
  private fun drawSleeping(c: PixelCanvas, d: StageDims, f: Int) {
    val groundY = 56.0f
    val breath = when (f) { 0 -> 0f; 1 -> -0.6f; 2 -> -1.0f; else -> -0.35f }
    val bodyCx = 27.5f
    val bodyCy = groundY - d.bodyRy * 0.94f + breath * 0.45f

    // Cozy curled puppy body
    c.fillEllipse(bodyCx - 1.2f, bodyCy, d.bodyRx * 1.22f, d.bodyRy * 0.98f - breath * 0.15f, FUR)
    c.fillEllipseIfFilled(bodyCx - 2.4f, bodyCy - d.bodyRy * 0.28f, d.bodyRx * 0.80f, d.bodyRy * 0.52f, FUR_SHADE)
    c.fillEllipseIfFilled(bodyCx - 1.2f, bodyCy + 3.4f, d.bodyRx * 1.05f, d.bodyRy * 0.52f, FUR_DARK)

    // Fluffy cream-tipped tail wrapped cozily around the side & front
    c.drawFeatheredTail(
      pts = listOf(
        (bodyCx - d.bodyRx * 1.06f) to (groundY - 4.4f),
        (bodyCx - 6.0f) to (groundY - 2.4f),
        (bodyCx + 2.5f) to (groundY - 2.2f),
        (bodyCx + 8.5f) to (groundY - 4.2f),
      ),
      baseRadius = 2.6f, midRadius = 2.9f, tipRadius = 2.4f,
      furColor = FUR, shadeColor = FUR_SHADE, tipColor = CREAM,
      tipStartT = 0.58f,
      featherDrops = if (d.tailFeathered) 2 else 0,
    )

    // Resting head snuggled calmly down onto tucked paws (strictly above floor line!)
    val headCx = bodyCx + d.bodyRx * 0.62f
    val headCy = (bodyCy - d.headRy * 0.30f + breath * 0.4f).coerceAtMost(groundY - d.headRy - 3.6f)
    // Tucked paws right underneath the muzzle
    c.fillEllipse(headCx + 2.4f, groundY - 2.2f, 3.8f, 2.1f, CREAM)
    c.fillEllipse(headCx - 3.2f, groundY - 2.2f, 3.2f, 2.0f, CREAM_SHADE)

    drawHead(
      c = c,
      cx = headCx,
      cy = headCy,
      d = d,
      eyeStyle = EyeStyle.CLOSED_SLEEP_CURVE,
      mouthStyle = MouthStyle.TINY_SLEEP,
      eyeGazeX = 0,
      earFlareRad = -0.10f,
      earDroopY = 0.8f,
      sadBrows = false,
      headBob = 0f,
      maxEarBottomY = groundY - 1.6f,
    )
  }

  // -------------------------------------------------------------------------
  // SHARED RIG PARTS
  // -------------------------------------------------------------------------
  private fun drawNeckBridge(c: PixelCanvas, x0: Float, y0: Float, x1: Float, y1: Float, radius: Float) {
    c.drawCapsule(x0, y0, x1, y1, radius, FUR)
    c.drawCapsule(x0 + 1.4f, y0 + 0.6f, x1 + 1.6f, y1 + 0.8f, radius * 0.66f, CREAM)
  }

  private fun drawStandingBody(c: PixelCanvas, cx: Float, cy: Float, d: StageDims) {
    c.fillEllipse(cx, cy, d.bodyRx, d.bodyRy, FUR)
    // Warm chestnut saddle & highlight
    c.fillEllipseIfFilled(cx - d.bodyRx * 0.14f, cy - d.bodyRy * 0.32f, d.bodyRx * 0.64f, d.bodyRy * 0.48f, FUR_SHADE)
    c.fillEllipseIfFilled(cx - d.bodyRx * 0.22f, cy - d.bodyRy * 0.46f, d.bodyRx * 0.44f, d.bodyRy * 0.28f, FUR_BRIGHT)
    // Lower flank depth
    c.fillEllipseIfFilled(cx - 0.8f, cy + d.bodyRy * 0.56f, d.bodyRx * 0.82f, d.bodyRy * 0.46f, FUR_SHADE)
    // Crisp fluffy white chest bib & belly
    c.fillEllipseIfFilled(cx + d.bodyRx * 0.60f, cy + 0.5f, d.bodyRx * 0.48f, d.bodyRy * 0.82f, CREAM)
    c.fillEllipseIfFilled(cx + 1.0f, cy + d.bodyRy * 0.66f, d.bodyRx * 0.58f, d.bodyRy * 0.38f, CREAM)
    c.fillEllipseIfFilled(cx + 0.6f, cy + d.bodyRy * 0.86f, d.bodyRx * 0.46f, d.bodyRy * 0.24f, CREAM_MID)
  }

  private fun drawSeatedBody(c: PixelCanvas, cx: Float, cy: Float, groundY: Float, d: StageDims) {
    // Plump seated haunch & back thigh
    c.fillEllipse(cx - 2.2f, groundY - d.bodyRy * 0.86f, d.bodyRx * 0.94f, d.bodyRy * 0.92f, FUR)
    c.fillEllipseIfFilled(cx - d.bodyRx * 0.48f, groundY - d.bodyRy * 0.68f, d.bodyRx * 0.52f, d.bodyRy * 0.66f, FUR_SHADE)
    // Upright warm chest
    c.fillEllipse(cx + 0.8f, cy + 0.6f, d.bodyRx * 0.76f, d.bodyRy * 0.96f, FUR)
    c.fillEllipseIfFilled(cx - d.bodyRx * 0.42f, cy - 1.2f, d.bodyRx * 0.36f, d.bodyRy * 0.62f, FUR_SHADE)
    // Crisp fluffy white chest bib & belly
    c.fillEllipseIfFilled(cx + d.bodyRx * 0.40f, cy + 1.0f, d.bodyRx * 0.54f, d.bodyRy * 0.90f, CREAM)
    c.fillEllipseIfFilled(cx + d.bodyRx * 0.38f, groundY - 6.2f, d.bodyRx * 0.48f, 5.4f, CREAM)
    c.fillEllipseIfFilled(cx + d.bodyRx * 0.22f, groundY - 3.6f, d.bodyRx * 0.34f, 2.2f, CREAM_MID)
  }

  private fun drawDogLeg(
    c: PixelCanvas,
    hipX: Float,
    hipY: Float,
    footY: Float,
    radius: Float,
    furColor: Int,
    pawColor: Int,
    endOffsetX: Float = 0f,
    kneeOffset: Float = 0f,
    whiteSockRatio: Float = 0.5f,
  ) {
    val endX = hipX + endOffsetX
    val midX = (hipX + endX) * 0.5f + kneeOffset
    val midY = (hipY + footY) * 0.5f
    val splitY = hipY + (footY - hipY) * (1f - whiteSockRatio)

    c.drawCapsule(hipX, hipY, midX, midY.coerceAtMost(splitY + 1.0f), radius, furColor)
    c.drawCapsule(midX, midY.coerceAtLeast(splitY - 0.5f), endX, footY - 1.8f, radius * 0.94f, pawColor)
    val pawCx = endX + 0.9f
    val pawCy = footY - 1.5f
    c.fillEllipse(pawCx, pawCy, radius * 1.24f, radius * 0.82f, pawColor)
    c.fillEllipseIfFilled(pawCx, pawCy + radius * 0.48f, radius * 1.05f, radius * 0.35f, CREAM_SHADE)
    c.setPixel((pawCx + radius * 0.42f).roundToInt(), (pawCy + 0.7f).roundToInt(), INK)
  }

  private fun drawTail(
    c: PixelCanvas,
    d: StageDims,
    tx: Float,
    ty: Float,
    wagX: Float,
    droop: Float,
    curledHigh: Boolean,
  ) {
    val s = d.tailScale
    val pts = if (curledHigh) {
      // Lush compact curled spaniel plume hugging right over the haunch (matches sheet!)
      listOf(
        tx to ty,
        (tx - 4.4f * s) to (ty - 2.4f * s + droop * 0.4f),
        (tx - 6.0f * s + wagX * 0.4f) to (ty - 8.2f * s + droop * 0.8f),
        (tx - 3.6f * s + wagX * 0.7f) to (ty - 13.4f * s + droop),
        (tx + 0.8f * s + wagX * 0.9f) to (ty - 14.0f * s + droop * 1.1f),
      )
    } else {
      // Bouncy Baby/Teen curved tail with crisp cream tip
      listOf(
        tx to ty,
        (tx - 4.2f * s) to (ty - 1.8f * s + droop * 0.4f),
        (tx - 6.0f * s + wagX * 0.4f) to (ty - 6.8f * s + droop * 0.8f),
        (tx - 4.0f * s + wagX) to (ty - 10.8f * s + droop),
      )
    }
    c.drawFeatheredTail(
      pts = pts,
      baseRadius = if (d.tailFeathered) 3.1f else 2.4f,
      midRadius = if (d.tailFeathered) 4.0f else 2.6f,
      tipRadius = if (d.tailFeathered) 3.0f else 2.0f,
      furColor = FUR,
      shadeColor = FUR_SHADE,
      tipColor = CREAM,
      tipStartT = if (d.tailFeathered) 0.56f else 0.68f,
      featherDrops = if (d.tailFeathered) 2 else 0,
    )
  }

  private fun drawNeckwear(
    c: PixelCanvas,
    d: StageDims,
    cx: Float,
    cy: Float,
    chestX: Float,
    chestY: Float,
    flare: Float = 0f,
    maxBottomY: Float = 56.0f,
  ) {
    if (d.hasCollar) {
      // TEEN: Vibrant red collar with gleaming round gold tag charm!
      val halfW = d.headRx * 0.74f
      c.drawCapsule(cx - halfW * 0.78f, cy - 1.0f, cx + halfW * 0.68f, cy + 1.5f, 1.85f, RED)
      c.drawCapsule(cx - halfW * 0.62f, cy - 1.3f, cx + halfW * 0.54f, cy + 0.7f, 0.75f, RED_HI)
      c.drawCapsule(cx - halfW * 0.66f, cy - 0.1f, cx + halfW * 0.58f, cy + 2.1f, 0.55f, RED_SHADE)
      val tx = cx + halfW * 0.32f
      val ty = (cy + 3.6f).coerceAtMost(maxBottomY - 1.6f)
      c.fillCircle(tx, ty, 2.6f, GOLD)
      c.fillCircle(tx + 0.6f, ty - 0.7f, 0.85f, GOLD_HI)
      c.setPixel(tx.roundToInt(), (ty + 1.1f).roundToInt(), GOLD_SHADE)
      c.setPixel((tx - 0.9f).roundToInt(), (ty + 1.0f).roundToInt(), GOLD_SHADE)
    } else if (d.hasBandana) {
      // ADULT: Signature vibrant red triangular bandana draped across the chest!
      val lx = cx - d.headRx * 0.64f
      val ly = cy - 1.0f
      val rx = cx + d.headRx * 0.58f
      val ry = cy + 0.6f
      val tipX = chestX + 0.6f + flare * 0.8f
      val tipY = (cy + 8.8f).coerceAtMost(chestY + 8.8f).coerceAtMost(maxBottomY) - flare * 0.6f

      c.fillTriangle(lx - 0.4f, ly + 0.6f, rx + 0.6f, ry + 0.6f, tipX, (tipY + 0.8f).coerceAtMost(maxBottomY), RED_SHADE)
      c.fillTriangle(lx, ly, rx, ry, tipX, tipY, RED)
      c.drawCapsule(lx + 0.6f, ly + 0.2f, rx - 0.4f, ry + 0.1f, 1.35f, RED)
      c.drawCapsule(lx + 1.2f, ly - 0.1f, rx - 1.0f, ry - 0.2f, 0.65f, RED_HI)
      c.drawStripeIfFilled(cx + 0.5f, cy + 1.8f, tipX - 0.5f, tipY - 1.2f, 0.6f, RED_SHADE)
    }
  }

  private enum class EyeStyle {
    NORMAL,
    WIDE_BEG,
    HAPPY_ARC,
    CLOSED_HAPPY,
    CLOSED_SOFT,
    CLOSED_SLEEP_CURVE,
    CLOSED_SAD,
    SAD_HALF,
  }

  private enum class MouthStyle {
    SMILE,
    HAPPY_TONGUE,
    OPEN_TONGUE_BIG,
    HOPEFUL_OPEN,
    SAD_FROWN,
    TINY_SLEEP,
  }

  private fun drawHead(
    c: PixelCanvas,
    cx: Float,
    cy: Float,
    d: StageDims,
    eyeStyle: EyeStyle,
    mouthStyle: MouthStyle,
    eyeGazeX: Int,
    earFlareRad: Float,
    earDroopY: Float,
    sadBrows: Boolean,
    headBob: Float,
    showBlush: Boolean = false,
    maxEarBottomY: Float = 56.0f,
  ) {
    val hy = cy + headBob

    // 1. Far (right-side) floppy chestnut spaniel ear — plumper & higher crown so it reads cleanly!
    val reRx = d.earRx * 0.88f
    val reRy = (d.earRy * 0.90f).coerceAtLeast(4.5f)
    val reCx = cx + d.headRx * 0.68f + earFlareRad * 3.2f
    val rawReCy = hy + d.earDrop - 1.6f + earDroopY * 0.7f
    val reCy = rawReCy.coerceAtMost(maxEarBottomY - reRy * 0.9f)
    val reAngle = -0.32f - earFlareRad * 0.85f
    drawFloppyEar(c, reCx, reCy, reRx, reRy, reAngle, FUR, FUR_SHADE, d.earWaveAmp)

    // 2. Round adorable puppy head with soft cheeks
    c.fillEllipse(cx, hy, d.headRx, d.headRy, FUR)
    c.fillEllipse(cx - d.headRx * 0.42f, hy + 2.6f, d.headRx * 0.56f, d.headRy * 0.58f, FUR)
    c.fillEllipse(cx + d.headRx * 0.44f, hy + 2.2f, d.headRx * 0.58f, d.headRy * 0.56f, FUR)
    // Soft 3/4 snout projection
    val snoutCx = cx + d.headRx * 0.50f + d.snoutLen * 0.65f
    val snoutCy = hy + 3.6f
    c.fillEllipse(snoutCx, snoutCy, 4.9f, 3.8f, CREAM)

    // 3. Sunny warm highlight along upper-left crown
    c.fillEllipseIfFilled(cx - 2.6f, hy - d.headRy * 0.45f, d.headRx * 0.48f, d.headRy * 0.34f, FUR_HI)
    c.fillEllipseIfFilled(cx - 3.6f, hy - d.headRy * 0.52f, d.headRx * 0.26f, d.headRy * 0.16f, FUR_BRIGHT)

    // 4. Signature crisp Cavalier WHITE FOREHEAD BLAZE flowing into the white muzzle!
    c.fillRotatedEllipseIfFilled(cx + 2.6f, hy - d.headRy * 0.26f, 2.4f, d.headRy * 0.72f, 0.08f, CREAM)
    c.fillRotatedEllipseIfFilled(cx + 3.2f, hy + 0.6f, 3.1f, d.headRy * 0.56f, 0.06f, CREAM)
    c.fillEllipseIfFilled(cx + 2.6f, hy + 4.4f, d.headRx * 0.68f, 4.2f, CREAM)
    c.fillEllipseIfFilled(cx + 1.8f, hy + d.headRy * 0.76f, d.headRx * 0.52f, 2.2f, CREAM_MID)

    // Warm chestnut face patches framing eyes cleanly
    c.fillEllipseIfFilled(cx - 2.6f, hy - 0.8f, 4.3f, 4.3f, FUR)
    c.fillEllipseIfFilled(cx + 8.6f, hy - 1.2f, 3.2f, 3.4f, FUR)

    if (showBlush) {
      c.fillEllipseIfFilled(cx - 2.2f, hy + 3.8f, 1.8f, 1.0f, BLUSH)
      c.fillEllipseIfFilled(cx + 8.4f, hy + 3.6f, 1.4f, 0.9f, BLUSH)
    }

    // 5. Expressive glossy puppy-dog eyes (shifted gently up 0.8px so open smile has clean breathing room!)
    val leX = cx - 0.4f
    val reX = cx + 6.7f
    val eyeY = hy - 0.2f
    val gazeShift = eyeGazeX.coerceIn(-1, 1) * 0.7f
    drawEye(c, leX, eyeY, d.eyeR, eyeStyle, gazeShift, sadBrows)
    drawEye(c, reX, eyeY - 0.2f, d.eyeR * 0.86f, eyeStyle, gazeShift, sadBrows)

    // 6. Glossy dark button nose on white muzzle tip
    val nx = (snoutCx + 1.2f).roundToInt()
    val ny = (snoutCy - 1.1f).roundToInt()
    c.fillEllipse(nx.toFloat(), ny.toFloat(), 1.9f, 1.4f, NOSE)
    c.setPixel(nx - 1, ny - 1, SHINE)

    // 7. Adorable mouth & happy pink panting tongue
    val mx = nx - 0.6f
    val my = ny + 2.5f
    when (mouthStyle) {
      MouthStyle.SMILE -> {
        c.drawLine((mx - 2).roundToInt(), my.roundToInt(), (mx - 1).roundToInt(), (my + 1).roundToInt(), INK)
        c.drawLine((mx - 1).roundToInt(), (my + 1).roundToInt(), (mx + 1).roundToInt(), (my + 1).roundToInt(), INK)
        c.drawLine((mx + 1).roundToInt(), (my + 1).roundToInt(), (mx + 2).roundToInt(), my.roundToInt(), INK)
      }
      MouthStyle.HAPPY_TONGUE -> {
        c.fillEllipse(mx + 0.2f, my + 0.3f, 2.1f, 1.2f, MOUTH_IN)
        c.fillEllipse(mx + 0.4f, my + 1.4f, 1.6f, 1.5f, TONGUE)
        c.setPixel(mx.roundToInt(), (my + 1.0f).roundToInt(), TONGUE_HI)
        c.drawLine((mx - 2).roundToInt(), (my - 0.3f).roundToInt(), (mx + 2).roundToInt(), (my - 0.3f).roundToInt(), INK)
      }
      MouthStyle.OPEN_TONGUE_BIG -> {
        c.fillEllipse(mx + 0.2f, my + 0.6f, 2.5f, 1.9f, MOUTH_IN)
        c.fillEllipse(mx + 0.5f, my + 1.9f, 1.85f, 1.8f, TONGUE)
        c.setPixel(mx.roundToInt(), (my + 1.5f).roundToInt(), TONGUE_HI)
        c.setPixel((mx + 1).roundToInt(), (my + 1.0f).roundToInt(), TONGUE_HI)
        c.drawLine((mx - 2.3f).roundToInt(), (my - 0.4f).roundToInt(), (mx + 2.3f).roundToInt(), (my - 0.4f).roundToInt(), INK)
      }
      MouthStyle.HOPEFUL_OPEN -> {
        c.fillEllipse(mx + 0.2f, my + 0.4f, 1.6f, 1.1f, MOUTH_IN)
        c.setPixel(mx.roundToInt(), (my + 1).roundToInt(), TONGUE)
      }
      MouthStyle.SAD_FROWN -> {
        c.setPixel((mx - 2).roundToInt(), (my + 1).roundToInt(), INK)
        c.setPixel((mx - 1).roundToInt(), my.roundToInt(), INK)
        c.setPixel(mx.roundToInt(), my.roundToInt(), INK)
        c.setPixel((mx + 1).roundToInt(), my.roundToInt(), INK)
        c.setPixel((mx + 2).roundToInt(), (my + 1).roundToInt(), INK)
      }
      MouthStyle.TINY_SLEEP -> {
        c.setPixel((mx - 1).roundToInt(), my.roundToInt(), INK)
        c.setPixel(mx.roundToInt(), my.roundToInt(), INK)
      }
    }

    // 8. Near (left-side) signature fluffy floppy chestnut ear — clamped neatly above ground line!
    val leRy = (d.earRy).coerceAtMost(((maxEarBottomY - (hy - 4.0f)) * 0.56f).coerceAtLeast(4.5f))
    val leCx = cx - d.headRx * 0.64f - earFlareRad * 4.0f
    val rawLeCy = hy + d.earDrop - 0.6f + earDroopY
    val leCy = rawLeCy.coerceAtMost(maxEarBottomY - leRy * 0.92f)
    val leAngle = 0.26f + earFlareRad * 1.10f
    drawFloppyEar(c, leCx, leCy, d.earRx, leRy, leAngle, FUR, FUR_SHADE, d.earWaveAmp)
    // Crisp dark separator crease where the ear rests beside the cheek
    c.drawLine(
      (leCx + d.earRx * 0.56f).roundToInt(),
      (leCy - leRy * 0.36f).roundToInt(),
      (leCx + d.earRx * 0.36f).roundToInt(),
      (leCy + leRy * 0.52f).roundToInt(),
      FUR_DARK,
    )
  }

  private fun drawFloppyEar(
    c: PixelCanvas,
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    angleRad: Float,
    baseColor: Int,
    shadeColor: Int,
    waveAmp: Float,
  ) {
    c.fillRotatedEllipse(cx - 0.5f, cy + 0.8f, rx * 1.02f, ry * 0.98f, angleRad, shadeColor)
    c.fillRotatedEllipse(cx, cy, rx, ry, angleRad, baseColor)
    val tipX = cx - kotlin.math.sin(angleRad) * ry * 0.58f
    val tipY = cy + kotlin.math.cos(angleRad) * ry * 0.58f
    c.fillCircle(tipX - 1.3f, tipY + 0.3f, rx * (0.56f + waveAmp * 0.08f), shadeColor)
    c.fillCircle(tipX + 0.9f, tipY + 0.1f, rx * (0.54f + waveAmp * 0.06f), baseColor)
    c.fillRotatedEllipseIfFilled(cx - 0.6f, cy - ry * 0.38f, rx * 0.52f, ry * 0.34f, angleRad, FUR_HI)
  }

  private fun drawEye(
    c: PixelCanvas,
    cx: Float,
    cy: Float,
    r: Float,
    style: EyeStyle,
    gazeX: Float,
    sadBrows: Boolean,
  ) {
    val ix = cx.roundToInt()
    val iy = cy.roundToInt()
    when (style) {
      EyeStyle.NORMAL -> {
        c.fillEllipse(cx, cy, r, r * 1.08f, EYE)
        c.fillCircle(cx - 0.65f + gazeX, cy - 0.95f, 0.85f, SHINE)
        c.setPixel((cx + 0.85f + gazeX).roundToInt(), (cy + 0.95f).roundToInt(), SHINE)
        c.setPixel(ix - 1, iy - 4, FUR_DARK)
        c.setPixel(ix, iy - 4, FUR_DARK)
      }
      EyeStyle.WIDE_BEG -> {
        c.fillEllipse(cx, cy, r * 1.12f, r * 1.22f, EYE)
        c.fillCircle(cx - 0.6f + gazeX, cy - 1.0f, 1.05f, SHINE)
        c.setPixel((cx + 0.9f + gazeX).roundToInt(), (cy + 1.0f).roundToInt(), SHINE)
        c.setPixel(ix - 2, iy - 4, FUR_DARK)
        c.setPixel(ix - 1, iy - 5, FUR_DARK)
        c.setPixel(ix, iy - 5, FUR_DARK)
      }
      EyeStyle.HAPPY_ARC -> {
        c.drawLine(ix - 2, iy + 1, ix, iy - 1, INK)
        c.drawLine(ix, iy - 1, ix + 2, iy + 1, INK)
        c.drawLine(ix - 2, iy, ix, iy - 2, INK)
        c.drawLine(ix, iy - 2, ix + 2, iy, INK)
      }
      EyeStyle.CLOSED_HAPPY -> {
        c.setPixel(ix - 2, iy, INK)
        c.setPixel(ix - 1, iy + 1, INK)
        c.setPixel(ix, iy + 1, INK)
        c.setPixel(ix + 1, iy + 1, INK)
        c.setPixel(ix + 2, iy, INK)
      }
      EyeStyle.CLOSED_SOFT -> {
        c.drawLine(ix - 2, iy + 1, ix + 2, iy + 1, INK)
        c.setPixel(ix - 1, iy + 2, FUR_SHADE)
        c.setPixel(ix, iy + 2, FUR_SHADE)
      }
      EyeStyle.CLOSED_SLEEP_CURVE -> {
        c.setPixel(ix - 2, iy, INK)
        c.setPixel(ix - 1, iy + 1, INK)
        c.setPixel(ix, iy + 1, INK)
        c.setPixel(ix + 1, iy + 1, INK)
        c.setPixel(ix + 2, iy, INK)
      }
      EyeStyle.CLOSED_SAD -> {
        c.drawLine(ix - 2, iy + 1, ix + 1, iy + 2, INK)
        if (sadBrows) {
          c.drawLine(ix - 2, iy - 1, ix + 1, iy - 3, FUR_DARK)
        }
      }
      EyeStyle.SAD_HALF -> {
        c.fillEllipse(cx, cy + 0.9f, r * 0.94f, r * 0.56f, EYE)
        c.drawLine(ix - 2, iy, ix + 2, iy + 1, INK)
        c.setPixel(ix, iy + 1, SHINE)
        if (sadBrows) {
          c.drawLine(ix - 2, iy - 2, ix + 1, iy - 4, FUR_DARK)
        }
      }
    }
  }

  private fun drawDizzySwirl(c: PixelCanvas, cx: Int, cy: Int) {
    // Crisp airy 1px spiral icon (drawn after auto-outline so it stays super clean!)
    val pts = listOf(
      0 to 0, 1 to 0, 1 to -1, 0 to -2, -1 to -2, -2 to -1, -2 to 0,
      -2 to 1, -1 to 2, 0 to 2, 1 to 2, 2 to 1, 3 to 0, 3 to -2,
      2 to -3, 0 to -4, -2 to -3, -3 to -1,
    )
    for ((dx, dy) in pts) {
      c.setPixel(cx + dx, cy + dy, SICK_SWIRL)
    }
  }
}
