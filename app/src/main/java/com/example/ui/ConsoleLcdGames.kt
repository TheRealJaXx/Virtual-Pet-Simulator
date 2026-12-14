package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aistudio.pocketpal.shared.PetSnapshot
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

@Composable
internal fun StatsViewerLcd(
  snapshot: PetSnapshot,
  ageLabel: String,
  page: Int,
  onPrevPage: () -> Unit,
  onNextPage: () -> Unit,
) {
  val safePage = page.coerceIn(0, 3)
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(12.dp)
      .testTag("lcd_stats_viewer"),
    verticalArrangement = Arrangement.SpaceBetween,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onPrevPage, modifier = Modifier.size(32.dp)) {
        Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous stats page")
      }
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
      ) {
        Text(
          text = "STATS ${safePage + 1}/4",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
        )
      }
      IconButton(onClick = onNextPage, modifier = Modifier.size(32.dp)) {
        Icon(Icons.Filled.ChevronRight, contentDescription = "Next stats page")
      }
    }

    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      when (safePage) {
        0 -> {
          LcdStatBarRow(label = "Hunger", value = snapshot.hunger)
          LcdStatBarRow(label = "Energy", value = snapshot.energy)
        }
        1 -> {
          LcdStatBarRow(label = "Hygiene", value = snapshot.hygiene)
          LcdStatBarRow(label = "Health", value = snapshot.health)
        }
        2 -> {
          LcdStatBarRow(label = "Happiness", value = snapshot.happiness)
          LcdStatBarRow(label = "Education", value = snapshot.education)
        }
        else -> {
          LcdStatBarRow(label = "Music", value = snapshot.music)
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Age & Stage",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "$ageLabel • ${snapshot.stage.displayName}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    }

    Spacer(Modifier.height(2.dp))
  }
}

@Composable
private fun LcdStatBarRow(
  label: String,
  value: Int,
) {
  val clamped = value.coerceIn(0, 100)
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "$clamped%",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      LinearProgressIndicator(
        progress = { clamped / 100f },
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
          .fillMaxWidth()
          .height(9.dp)
          .clip(RoundedCornerShape(4.dp)),
      )
    }
  }
}

@Composable
internal fun GameMenuLcd(
  focusedIndex: Int,
  onSelectSnackCatch: () -> Unit,
  onSelectMemory: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(12.dp)
      .testTag("lcd_game_menu"),
    verticalArrangement = Arrangement.SpaceBetween,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      shape = RoundedCornerShape(8.dp),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
    ) {
      Text(
        text = "PLAY • Pick a Mini-Game",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val games = listOf(
        Triple("Snack Catch", Icons.Filled.Cookie, onSelectSnackCatch),
        Triple("Memory", Icons.Filled.GridView, onSelectMemory),
      )
      games.forEachIndexed { idx, (title, icon, onClick) ->
        val focused = idx == focusedIndex
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (focused) {
            MaterialTheme.colorScheme.primaryContainer
          } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
          },
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(14.dp))
            .border(
              width = if (focused) 2.5.dp else 1.dp,
              color = if (focused) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
              shape = RoundedCornerShape(14.dp),
            )
            .clickable { onClick() }
            .testTag("lcd_game_option_$idx"),
        ) {
          Column(
            modifier = Modifier.padding(vertical = 18.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = icon,
              contentDescription = title,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(34.dp),
            )
            Text(
              text = title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = if (focused) FontWeight.Bold else FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
          }
        }
      }
    }

    Spacer(Modifier.height(4.dp))
  }
}

private data class LcdFallingSnack(
  val id: Int,
  val xFraction: Float,
  val yFraction: Float,
  val speed: Float,
  val isBurnt: Boolean,
  val isGolden: Boolean,
)

@Composable
internal fun SnackCatchLcd(
  basketX: Float,
  onDragBasket: (Float) -> Unit,
  collectTrigger: Int,
  onFinish: (coins: Int) -> Unit,
) {
  val durationMillis = 20_000L
  var score by remember { mutableIntStateOf(0) }
  var remainingMillis by remember { mutableLongStateOf(durationMillis) }
  var finished by remember { mutableStateOf(false) }
  var snacks by remember { mutableStateOf<List<LcdFallingSnack>>(emptyList()) }
  var currentBasketX by remember { mutableStateOf(basketX) }
  currentBasketX = basketX

  val timeLeftSec = ((remainingMillis + 999L) / 1000L).toInt().coerceIn(0, 20)
  val timerFraction = (remainingMillis.toFloat() / durationMillis.toFloat()).coerceIn(0f, 1f)

  LaunchedEffect(Unit) {
    val startTime = System.currentTimeMillis()
    var nextId = 1
    var tick = 0
    while (true) {
      val elapsed = System.currentTimeMillis() - startTime
      val left = (durationMillis - elapsed).coerceAtLeast(0L)
      remainingMillis = left
      if (left <= 0L) {
        finished = true
        break
      }
      delay(33L)
      tick++
      val spawned = if (tick % 14 == 0) {
        val roll = Random.nextFloat()
        snacks + LcdFallingSnack(
          id = nextId++,
          xFraction = Random.nextFloat().coerceIn(0.10f, 0.90f),
          yFraction = 0.05f,
          speed = 0.017f + Random.nextFloat() * 0.011f,
          isBurnt = roll < 0.22f,
          isGolden = roll > 0.84f,
        )
      } else {
        snacks
      }

      val remaining = mutableListOf<LcdFallingSnack>()
      for (item in spawned) {
        val ny = item.yFraction + item.speed
        val hitBasket = ny in 0.78f..0.93f && abs(item.xFraction - currentBasketX) < 0.14f
        if (hitBasket) {
          score = (score + when {
            item.isBurnt -> -2
            item.isGolden -> 3
            else -> 1
          }).coerceAtLeast(0)
        } else if (ny < 0.98f) {
          remaining.add(item.copy(yFraction = ny))
        }
      }
      snacks = remaining
    }
  }

  val coinsEarned = (score * 2).coerceIn(0, 40)
  LaunchedEffect(collectTrigger, finished) {
    if (finished && collectTrigger > 0) {
      onFinish(coinsEarned)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(8.dp)
      .testTag("lcd_snack_catch"),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (timeLeftSec <= 5) {
          MaterialTheme.colorScheme.errorContainer
        } else {
          MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        },
      ) {
        Text(
          text = "Time ${timeLeftSec}s",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = if (timeLeftSec <= 5) {
            MaterialTheme.colorScheme.onErrorContainer
          } else {
            MaterialTheme.colorScheme.onSurface
          },
          modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .testTag("snack_catch_timer"),
        )
      }
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
      ) {
        Text(
          text = "Score: $score",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }
    }

    if (!finished) {
      LinearProgressIndicator(
        progress = { timerFraction },
        color = if (timeLeftSec <= 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
        modifier = Modifier
          .fillMaxWidth()
          .height(5.dp)
          .clip(RoundedCornerShape(3.dp)),
      )

      val basketColor = MaterialTheme.colorScheme.primary
      val berryColor = Color(0xFFE06D53)
      val goldColor = Color(0xFFF2B705)
      val burntColor = Color(0xFF3E3530)

      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .pointerInput(Unit) {
            detectHorizontalDragGestures { _, dragAmount ->
              if (size.width > 0) {
                onDragBasket((currentBasketX + dragAmount / size.width).coerceIn(0.12f, 0.88f))
              }
            }
          },
      ) {
        snacks.forEach { snack ->
          val cx = snack.xFraction * size.width
          val cy = snack.yFraction * size.height
          val c = when {
            snack.isBurnt -> burntColor
            snack.isGolden -> goldColor
            else -> berryColor
          }
          drawRoundRect(
            color = c,
            topLeft = Offset(cx - 12f, cy - 12f),
            size = Size(24f, 24f),
            cornerRadius = CornerRadius(6f, 6f),
          )
        }

        val basketW = size.width * 0.22f
        val basketH = 22f
        val bx = (currentBasketX * size.width) - basketW / 2f
        val by = size.height * 0.84f
        drawRoundRect(
          color = basketColor,
          topLeft = Offset(bx, by),
          size = Size(basketW, basketH),
          cornerRadius = CornerRadius(8f, 8f),
        )
      }
    } else {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "Time's Up! Score: $score",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "+$coinsEarned Coins",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.secondary,
              fontWeight = FontWeight.Bold,
            )
            Button(
              onClick = { onFinish(coinsEarned) },
              contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
              modifier = Modifier.testTag("lcd_game_collect_button"),
            ) {
              Text("Collect", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    }
  }
}

private data class LcdMemoryTile(
  val index: Int,
  val symbolId: Int,
  val revealed: Boolean = false,
  val matched: Boolean = false,
)

@Composable
internal fun PixelMemoryLcd(
  focusedIndex: Int,
  flipTrigger: Int,
  onFinish: (coins: Int) -> Unit,
) {
  val icons = remember {
    listOf(
      Icons.Filled.Favorite,
      Icons.Filled.Star,
      Icons.Filled.Cookie,
      Icons.Filled.Spa,
      Icons.Filled.Cake,
      Icons.Filled.LocalCafe,
    )
  }

  var tiles by remember {
    mutableStateOf(
      (0 until 6).flatMap { listOf(it, it) }
        .shuffled()
        .mapIndexed { idx, sym -> LcdMemoryTile(index = idx, symbolId = sym) }
    )
  }
  var selectedIndices by remember { mutableStateOf<List<Int>>(emptyList()) }
  var moves by remember { mutableIntStateOf(0) }
  var locked by remember { mutableStateOf(false) }

  val allMatched = tiles.all { it.matched }
  val coinsEarned = (30 - moves).coerceIn(6, 30)

  val flipTile: (Int) -> Unit = { idx ->
    if (!locked && !allMatched) {
      val target = tiles.getOrNull(idx)
      if (target != null && !target.revealed && !target.matched) {
        tiles = tiles.map {
          if (it.index == idx) it.copy(revealed = true) else it
        }
        val nextSel = selectedIndices + idx
        selectedIndices = nextSel
        if (nextSel.size == 2) moves++
      }
    }
  }

  LaunchedEffect(flipTrigger) {
    if (flipTrigger > 0) {
      if (allMatched) {
        onFinish(coinsEarned)
      } else {
        flipTile(focusedIndex)
      }
    }
  }

  LaunchedEffect(selectedIndices) {
    if (selectedIndices.size == 2) {
      locked = true
      delay(500L)
      val (a, b) = selectedIndices
      val tileA = tiles[a]
      val tileB = tiles[b]
      tiles = if (tileA.symbolId == tileB.symbolId) {
        tiles.map {
          if (it.index == a || it.index == b) it.copy(matched = true, revealed = true) else it
        }
      } else {
        tiles.map {
          if (it.index == a || it.index == b) it.copy(revealed = false) else it
        }
      }
      selectedIndices = emptyList()
      locked = false
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(8.dp)
      .testTag("lcd_pixel_memory"),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
      ) {
        Text(
          text = "Memory",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
      ) {
        Text(
          text = "Moves: $moves",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }
    }

    if (!allMatched) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        for (row in 0 until 3) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            for (col in 0 until 4) {
              val idx = row * 4 + col
              val tile = tiles[idx]
              val isFaceUp = tile.revealed || tile.matched
              val isFocused = idx == focusedIndex
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = when {
                  tile.matched -> MaterialTheme.colorScheme.secondaryContainer
                  isFaceUp -> MaterialTheme.colorScheme.primaryContainer
                  else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
                },
                modifier = Modifier
                  .weight(1f)
                  .fillMaxSize()
                  .clip(RoundedCornerShape(10.dp))
                  .border(
                    width = if (isFocused) 2.5.dp else 1.dp,
                    color = if (isFocused) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(10.dp),
                  )
                  .clickable(enabled = !locked && !isFaceUp) { flipTile(idx) },
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = if (isFaceUp) icons[tile.symbolId] else Icons.Filled.QuestionMark,
                    contentDescription = if (isFaceUp) "Revealed card" else "Hidden card",
                    tint = if (tile.matched) {
                      MaterialTheme.colorScheme.secondary
                    } else if (isFaceUp) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(22.dp),
                  )
                }
              }
            }
          }
        }
      }
    } else {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "All Matched! ($moves moves)",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "+$coinsEarned Coins",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.secondary,
              fontWeight = FontWeight.Bold,
            )
            Button(
              onClick = { onFinish(coinsEarned) },
              contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
              modifier = Modifier.testTag("lcd_game_collect_button"),
            ) {
              Text("Collect", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    }
  }
}
