package com.aistudio.pocketpal.shared

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * High-precision integer-grid pixel-art canvas used by procedural Kotlin species renderers.
 * Produces pure ARGB IntArrays (no Android framework dependency) so sprites are crisp,
 * tiny in APK size, 100% consistent across frames, and directly testable on JVM.
 */
internal class PixelCanvas(val width: Int, val height: Int) {
  val pixels = IntArray(width * height)

  fun setPixel(x: Int, y: Int, argb: Int) {
    if (x in 0 until width && y in 0 until height) {
      pixels[y * width + x] = argb
    }
  }

  fun getPixel(x: Int, y: Int): Int {
    return if (x in 0 until width && y in 0 until height) pixels[y * width + x] else 0
  }

  fun fillEllipse(cx: Float, cy: Float, rx: Float, ry: Float, argb: Int) {
    if (rx <= 0f || ry <= 0f) return
    val x0 = max(0, floor(cx - rx - 0.5f).toInt())
    val x1 = min(width - 1, (cx + rx + 0.5f).toInt())
    val y0 = max(0, floor(cy - ry - 0.5f).toInt())
    val y1 = min(height - 1, (cy + ry + 0.5f).toInt())
    val rx2 = rx * rx
    val ry2 = ry * ry
    for (y in y0..y1) {
      val dy = (y + 0.5f) - cy
      val ny = (dy * dy) / ry2
      for (x in x0..x1) {
        val dx = (x + 0.5f) - cx
        if ((dx * dx) / rx2 + ny <= 1.0f) {
          pixels[y * width + x] = argb
        }
      }
    }
  }

  fun fillCircle(cx: Float, cy: Float, r: Float, argb: Int) = fillEllipse(cx, cy, r, r, argb)

  fun fillEllipseIfFilled(cx: Float, cy: Float, rx: Float, ry: Float, argb: Int) {
    if (rx <= 0f || ry <= 0f) return
    val x0 = max(0, floor(cx - rx - 0.5f).toInt())
    val x1 = min(width - 1, (cx + rx + 0.5f).toInt())
    val y0 = max(0, floor(cy - ry - 0.5f).toInt())
    val y1 = min(height - 1, (cy + ry + 0.5f).toInt())
    val rx2 = rx * rx
    val ry2 = ry * ry
    for (y in y0..y1) {
      val dy = (y + 0.5f) - cy
      val ny = (dy * dy) / ry2
      for (x in x0..x1) {
        val idx = y * width + x
        if (pixels[idx] == 0) continue
        val dx = (x + 0.5f) - cx
        if ((dx * dx) / rx2 + ny <= 1.0f) {
          pixels[idx] = argb
        }
      }
    }
  }

  fun fillRect(x0: Int, y0: Int, x1: Int, y1: Int, argb: Int) {
    val lx = max(0, min(x0, x1))
    val rx = min(width - 1, max(x0, x1))
    val ty = max(0, min(y0, y1))
    val by = min(height - 1, max(y0, y1))
    for (y in ty..by) {
      val row = y * width
      for (x in lx..rx) {
        pixels[row + x] = argb
      }
    }
  }

  fun fillTriangle(
    x0: Float, y0: Float,
    x1: Float, y1: Float,
    x2: Float, y2: Float,
    argb: Int,
  ) {
    val minX = max(0, floor(minOf(x0, x1, x2)).toInt())
    val maxX = min(width - 1, maxOf(x0, x1, x2).roundToInt())
    val minY = max(0, floor(minOf(y0, y1, y2)).toInt())
    val maxY = min(height - 1, maxOf(y0, y1, y2).roundToInt())
    val area = edge(x0, y0, x1, y1, x2, y2)
    if (abs(area) < 0.001f) return
    val sign = if (area > 0f) 1f else -1f
    for (y in minY..maxY) {
      val py = y + 0.5f
      for (x in minX..maxX) {
        val px = x + 0.5f
        val w0 = edge(x1, y1, x2, y2, px, py) * sign
        val w1 = edge(x2, y2, x0, y0, px, py) * sign
        val w2 = edge(x0, y0, x1, y1, px, py) * sign
        if (w0 >= -0.25f && w1 >= -0.25f && w2 >= -0.25f) {
          pixels[y * width + x] = argb
        }
      }
    }
  }

  private fun edge(ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float): Float {
    return (cx - ax) * (by - ay) - (cy - ay) * (bx - ax)
  }

  fun drawCapsule(x0: Float, y0: Float, x1: Float, y1: Float, radius: Float, argb: Int) {
    val dx = x1 - x0
    val dy = y1 - y0
    val len = sqrt(dx * dx + dy * dy)
    val steps = max(1, (len * 2.5f).roundToInt())
    for (i in 0..steps) {
      val t = i.toFloat() / steps
      fillCircle(x0 + dx * t, y0 + dy * t, radius, argb)
    }
  }

  fun drawLine(x0: Int, y0: Int, x1: Int, y1: Int, argb: Int) {
    var cx = x0
    var cy = y0
    val dx = abs(x1 - x0)
    val sx = if (x0 < x1) 1 else -1
    val dy = -abs(y1 - y0)
    val sy = if (y0 < y1) 1 else -1
    var err = dx + dy
    while (true) {
      setPixel(cx, cy, argb)
      if (cx == x1 && cy == y1) break
      val e2 = 2 * err
      if (e2 >= dy) { err += dy; cx += sx }
      if (e2 <= dx) { err += dx; cy += sy }
    }
  }

  /**
   * Traces a crisp, uniform 1-pixel ink outline around every opaque pixel using 4-connectivity.
   */
  fun applyAutoOutline(outlineArgb: Int) {
    val copy = pixels.clone()
    for (y in 0 until height) {
      val row = y * width
      for (x in 0 until width) {
        if (copy[row + x] != 0) continue
        val touchesFilled =
          (x > 0 && copy[row + x - 1] != 0) ||
            (x + 1 < width && copy[row + x + 1] != 0) ||
            (y > 0 && copy[row - width + x] != 0) ||
            (y + 1 < height && copy[row + width + x] != 0)
        if (touchesFilled) {
          pixels[row + x] = outlineArgb
        }
      }
    }
  }

  /**
   * Gently shades/cools non-outline pixels when a pet is sick so it looks tired and unwell.
   */
  fun applySickTint(outlineArgb: Int) {
    for (i in pixels.indices) {
      val c = pixels[i]
      if (c == 0 || c == outlineArgb) continue
      val a = (c ushr 24) and 0xFF
      val r = (c ushr 16) and 0xFF
      val g = (c ushr 8) and 0xFF
      val b = c and 0xFF
      val lum = (r * 0.299f + g * 0.587f + b * 0.114f)
      val nr = ((r * 0.62f + lum * 0.34f) * 0.94f).roundToInt().coerceIn(0, 255)
      val ng = ((g * 0.62f + lum * 0.35f) * 0.96f).roundToInt().coerceIn(0, 255)
      val nb = ((b * 0.62f + lum * 0.32f) * 0.98f + 4f).roundToInt().coerceIn(0, 255)
      pixels[i] = (a shl 24) or (nr shl 16) or (ng shl 8) or nb
    }
  }

  fun toSilhouette(silhouetteArgb: Int) {
    for (i in pixels.indices) {
      if (pixels[i] != 0) {
        pixels[i] = silhouetteArgb
      }
    }
  }

  fun flipHorizontal() {
    for (y in 0 until height) {
      val row = y * width
      var l = 0
      var r = width - 1
      while (l < r) {
        val tmp = pixels[row + l]
        pixels[row + l] = pixels[row + r]
        pixels[row + r] = tmp
        l++
        r--
      }
    }
  }

  /**
   * Draws a small pixel-art line/stripe strictly inside already-painted pixels.
   */
  fun drawStripeIfFilled(x0: Float, y0: Float, x1: Float, y1: Float, radius: Float, argb: Int) {
    val dx = x1 - x0
    val dy = y1 - y0
    val len = sqrt(dx * dx + dy * dy)
    val steps = max(1, (len * 2.5f).roundToInt())
    for (i in 0..steps) {
      val t = i.toFloat() / steps
      fillEllipseIfFilled(x0 + dx * t, y0 + dy * t, radius, radius, argb)
    }
  }

  /**
   * Helper to render a multi-segment bezier-like striped tail seamlessly.
   */
  fun drawStripedTail(
    pts: List<Pair<Float, Float>>,
    baseRadius: Float,
    tipRadius: Float,
    furColor: Int,
    shadeColor: Int,
    stripeColor: Int,
    tipColor: Int,
  ) {
    if (pts.size < 2) return
    val totalSegs = pts.size - 1
    for (s in 0 until totalSegs) {
      val (ax, ay) = pts[s]
      val (bx, by) = pts[s + 1]
      val steps = 8
      for (i in 0..steps) {
        val globalT = (s + i.toFloat() / steps) / totalSegs
        val x = ax + (bx - ax) * (i.toFloat() / steps)
        val y = ay + (by - ay) * (i.toFloat() / steps)
        val r = baseRadius + (tipRadius - baseRadius) * globalT
        val color = when {
          globalT > 0.80f -> tipColor
          (globalT in 0.24f..0.38f) || (globalT in 0.54f..0.68f) -> stripeColor
          globalT < 0.14f -> shadeColor
          else -> furColor
        }
        fillCircle(x, y, r, color)
      }
    }
  }

  fun cropCheckBottomBaseline(targetBottomY: Int) {
    var maxY = -1
    for (y in height - 1 downTo 0) {
      val row = y * width
      if ((0 until width).any { pixels[row + it] != 0 }) {
        maxY = y
        break
      }
    }
    if (maxY < 0 || maxY == targetBottomY) return
    val shift = targetBottomY - maxY
    if (shift == 0) return
    val shifted = IntArray(width * height)
    for (y in 0 until height) {
      val ny = y + shift
      if (ny in 0 until height) {
        System.arraycopy(pixels, y * width, shifted, ny * width, width)
      }
    }
    System.arraycopy(shifted, 0, pixels, 0, pixels.size)
  }

  /**
   * Computes a gentle pixel highlight along the upper edge of warm fur pixels.
   */
  fun applyTopWarmHighlight(targetArgb: Int, highlightArgb: Int) {
    for (y in 1 until height) {
      val row = y * width
      val prev = (y - 1) * width
      for (x in 0 until width) {
        if (pixels[row + x] == targetArgb && pixels[prev + x] == 0) {
          pixels[row + x] = highlightArgb
        }
      }
    }
  }

  /**
   * Draws an angled ellipse for natural floppy ears, dynamic legs, and head tilts.
   */
  fun fillRotatedEllipse(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    angleRad: Float,
    argb: Int,
  ) {
    if (rx <= 0f || ry <= 0f) return
    val cosA = kotlin.math.cos(angleRad)
    val sinA = kotlin.math.sin(angleRad)
    val bound = max(rx, ry) + 1.5f
    val x0 = max(0, floor(cx - bound).toInt())
    val x1 = min(width - 1, (cx + bound).roundToInt())
    val y0 = max(0, floor(cy - bound).toInt())
    val y1 = min(height - 1, (cy + bound).roundToInt())
    val rx2 = rx * rx
    val ry2 = ry * ry
    for (y in y0..y1) {
      val dy = (y + 0.5f) - cy
      for (x in x0..x1) {
        val dx = (x + 0.5f) - cx
        val lx = dx * cosA + dy * sinA
        val ly = -dx * sinA + dy * cosA
        if ((lx * lx) / rx2 + (ly * ly) / ry2 <= 1.0f) {
          pixels[y * width + x] = argb
        }
      }
    }
  }

  /**
   * Draws an angled ellipse strictly inside already-painted pixels (great for fur patches & shading).
   */
  fun fillRotatedEllipseIfFilled(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    angleRad: Float,
    argb: Int,
  ) {
    if (rx <= 0f || ry <= 0f) return
    val cosA = kotlin.math.cos(angleRad)
    val sinA = kotlin.math.sin(angleRad)
    val bound = max(rx, ry) + 1.5f
    val x0 = max(0, floor(cx - bound).toInt())
    val x1 = min(width - 1, (cx + bound).roundToInt())
    val y0 = max(0, floor(cy - bound).toInt())
    val y1 = min(height - 1, (cy + bound).roundToInt())
    val rx2 = rx * rx
    val ry2 = ry * ry
    for (y in y0..y1) {
      val dy = (y + 0.5f) - cy
      val row = y * width
      for (x in x0..x1) {
        if (pixels[row + x] == 0) continue
        val dx = (x + 0.5f) - cx
        val lx = dx * cosA + dy * sinA
        val ly = -dx * sinA + dy * cosA
        if ((lx * lx) / rx2 + (ly * ly) / ry2 <= 1.0f) {
          pixels[row + x] = argb
        }
      }
    }
  }

  /**
   * Draws a soft feathered dog tail along control points with optional cream/white fluffy tip
   * and underside shading.
   */
  fun drawFeatheredTail(
    pts: List<Pair<Float, Float>>,
    baseRadius: Float,
    midRadius: Float,
    tipRadius: Float,
    furColor: Int,
    shadeColor: Int,
    tipColor: Int,
    tipStartT: Float = 0.62f,
    featherDrops: Int = 0,
  ) {
    if (pts.size < 2) return
    val totalSegs = pts.size - 1
    // First pass: dark underside silhouette/shade offset slightly down-left
    for (s in 0 until totalSegs) {
      val (ax, ay) = pts[s]
      val (bx, by) = pts[s + 1]
      val steps = 10
      for (i in 0..steps) {
        val localT = i.toFloat() / steps
        val gt = (s + localT) / totalSegs
        val x = ax + (bx - ax) * localT
        val y = ay + (by - ay) * localT
        val r = tailRadius(gt, baseRadius, midRadius, tipRadius)
        fillCircle(x, y + 0.8f, r, if (gt >= tipStartT) tipColor else shadeColor)
      }
    }
    // Second pass: main fur & crisp cream/white tip
    for (s in 0 until totalSegs) {
      val (ax, ay) = pts[s]
      val (bx, by) = pts[s + 1]
      val steps = 10
      for (i in 0..steps) {
        val localT = i.toFloat() / steps
        val gt = (s + localT) / totalSegs
        val x = ax + (bx - ax) * localT
        val y = ay + (by - ay) * localT
        val r = tailRadius(gt, baseRadius, midRadius, tipRadius)
        val col = if (gt >= tipStartT) tipColor else furColor
        fillCircle(x, y - 0.1f, r, col)
        // Optional fluffy feather tufts along the outer curve for Adult spaniel tail
        if (featherDrops > 0 && gt in 0.35f..0.90f && i % featherDrops == 0) {
          val tuftCol = if (gt >= tipStartT - 0.08f) tipColor else furColor
          fillCircle(x - r * 0.65f, y + r * 0.15f, r * 0.58f, tuftCol)
        }
      }
    }
  }

  private fun tailRadius(t: Float, r0: Float, rMid: Float, r1: Float): Float {
    return if (t <= 0.5f) {
      r0 + (rMid - r0) * (t * 2f)
    } else {
      rMid + (r1 - rMid) * ((t - 0.5f) * 2f)
    }
  }

  /**
   * Paints a crisp 1px inner dark separator line only where a pixel of colorA borders colorB.
   * Useful for cleanly defining floppy ears against the white cheek or collar against chest!
   */
  fun strokeBoundary(targetArgb: Int, neighborArgb: Int, strokeArgb: Int) {
    val copy = pixels.clone()
    for (y in 1 until height - 1) {
      val row = y * width
      for (x in 1 until width - 1) {
        if (copy[row + x] != targetArgb) continue
        if (copy[row + x - 1] == neighborArgb ||
          copy[row + x + 1] == neighborArgb ||
          copy[row - width + x] == neighborArgb ||
          copy[row + width + x] == neighborArgb
        ) {
          pixels[row + x] = strokeArgb
        }
      }
    }
  }

  /**
   * Applies a crisp warm sick-day tone that slightly softens vibrancy without turning the coat blue.
   */
  fun applyWarmSickTint(outlineArgb: Int) {
    for (i in pixels.indices) {
      val c = pixels[i]
      if (c == 0 || c == outlineArgb) continue
      val a = (c ushr 24) and 0xFF
      val r = (c ushr 16) and 0xFF
      val g = (c ushr 8) and 0xFF
      val b = c and 0xFF
      val lum = (r * 0.299f + g * 0.587f + b * 0.114f)
      val nr = ((r * 0.58f + lum * 0.42f) * 0.96f).roundToInt().coerceIn(0, 255)
      val ng = ((g * 0.58f + lum * 0.42f) * 0.97f).roundToInt().coerceIn(0, 255)
      val nb = ((b * 0.56f + lum * 0.44f) * 0.93f).roundToInt().coerceIn(0, 255)
      pixels[i] = (a shl 24) or (nr shl 16) or (ng shl 8) or nb
    }
  }
}

/**
 * Unified animation states for procedural Kotlin species sprites.
 */
enum class ProceduralPetAnim {
  WALK,
  HAPPY_JUMP,
  HUNGRY,
  SICK,
  IDLE_SITTING,
  SLEEPING,
}
