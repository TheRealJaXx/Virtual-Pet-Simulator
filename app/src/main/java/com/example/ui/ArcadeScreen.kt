package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ads.CozyAdBanner
import com.example.data.PetProfile
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

private enum class ArcadeGame { MENU, SNACK_CATCH, PIXEL_MEMORY }

@Composable
fun ArcadeScreen(
  pet: PetProfile?,
  onRewardEarned: (gameName: String, coins: Int, xp: Int) -> Unit,
  onBack: () -> Unit,
) {
  var activeGame by remember { mutableStateOf(ArcadeGame.MENU) }

  BackHandler {
    if (activeGame != ArcadeGame.MENU) {
      activeGame = ArcadeGame.MENU
    } else {
      onBack()
    }
  }

  Column(
    modifier = Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier = Modifier
        .weight(1f)
        .widthIn(max = 600.dp)
        .fillMaxWidth(),
    ) {
      if (pet == null) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
          Text(
            "Hatch your PocketPal in Habitat first to unlock the Arcade!",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
          )
        }
      } else {
        when (activeGame) {
          ArcadeGame.MENU -> ArcadeMenu(
            onPlaySnackCatch = { activeGame = ArcadeGame.SNACK_CATCH },
            onPlayMemory = { activeGame = ArcadeGame.PIXEL_MEMORY },
            onBack = onBack,
          )

          ArcadeGame.SNACK_CATCH -> SnackCatchGame(
            petName = pet.name,
            onFinish = { coins, xp ->
              onRewardEarned("Snack Catch", coins, xp)
              activeGame = ArcadeGame.MENU
            },
            onBack = { activeGame = ArcadeGame.MENU },
          )

          ArcadeGame.PIXEL_MEMORY -> PixelMemoryGame(
            petName = pet.name,
            onFinish = { coins, xp ->
              onRewardEarned("Pixel Memory", coins, xp)
              activeGame = ArcadeGame.MENU
            },
            onBack = { activeGame = ArcadeGame.MENU },
          )
        }
      }
    }

    CozyAdBanner()
  }
}

@Composable
private fun ArcadeMenu(
  onPlaySnackCatch: () -> Unit,
  onPlayMemory: () -> Unit,
  onBack: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.testTag("arcade_back_button"),
      ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Habitat")
      }
      Text("Pocket Arcade", style = MaterialTheme.typography.headlineSmall)
    }
    Text(
      "Play mini-games to earn Coins for accessories & room themes.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    ArcadeGameCard(
      icon = Icons.Filled.Cookie,
      title = "Snack Catch",
      subtitle = "Slide your basket to catch falling golden berries & biscuits. Avoid burnt toast!",
      rewardHint = "Coins earned by score (+2 per pt, max 40)",
      buttonTag = "play_snack_catch_button",
      onClick = onPlaySnackCatch,
    )

    ArcadeGameCard(
      icon = Icons.Filled.GridView,
      title = "Pixel Memory",
      subtitle = "Flip cozy tiles and match all 6 pixel pairs at your own pace.",
      rewardHint = "6–30 Coins based on how few moves you take",
      buttonTag = "play_pixel_memory_button",
      onClick = onPlayMemory,
    )
  }
}

@Composable
private fun ArcadeGameCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  rewardHint: String,
  buttonTag: String,
  onClick: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.size(48.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(title, style = MaterialTheme.typography.titleLarge)
          Text(
            rewardHint,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }
      Text(
        subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Button(
        onClick = onClick,
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag(buttonTag),
      ) {
        Text("Play $title", style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}

private data class FallingSnack(
  val id: Int,
  val xFraction: Float,
  val yFraction: Float,
  val speed: Float,
  val isBurnt: Boolean,
  val isGolden: Boolean,
)

@Composable
private fun SnackCatchGame(
  petName: String,
  onFinish: (coins: Int, xp: Int) -> Unit,
  onBack: () -> Unit,
) {
  val durationMillis = 20_000L
  var basketX by remember { mutableFloatStateOf(0.5f) }
  var score by remember { mutableIntStateOf(0) }
  var remainingMillis by remember { mutableLongStateOf(durationMillis) }
  var finished by remember { mutableStateOf(false) }
  var snacks by remember { mutableStateOf<List<FallingSnack>>(emptyList()) }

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
        snacks + FallingSnack(
          id = nextId++,
          xFraction = Random.nextFloat().coerceIn(0.1f, 0.9f),
          yFraction = 0.04f,
          speed = 0.015f + Random.nextFloat() * 0.01f,
          isBurnt = roll < 0.22f,
          isGolden = roll > 0.84f,
        )
      } else {
        snacks
      }

      val remaining = mutableListOf<FallingSnack>()
      for (item in spawned) {
        val ny = item.yFraction + item.speed
        val hitBasket = ny in 0.80f..0.92f && abs(item.xFraction - basketX) < 0.13f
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

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Arcade")
        }
        Text("Snack Catch", style = MaterialTheme.typography.titleLarge)
      }
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (timeLeftSec <= 5) {
            MaterialTheme.colorScheme.errorContainer
          } else {
            MaterialTheme.colorScheme.secondaryContainer
          },
        ) {
          Text(
            text = "Time ${timeLeftSec}s",
            style = MaterialTheme.typography.labelLarge,
            color = if (timeLeftSec <= 5) {
              MaterialTheme.colorScheme.onErrorContainer
            } else {
              MaterialTheme.colorScheme.onSecondaryContainer
            },
            modifier = Modifier
              .padding(horizontal = 10.dp, vertical = 4.dp)
              .testTag("snack_catch_timer"),
          )
        }
        Text(
          text = "Score: $score",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }

    if (!finished) {
      LinearProgressIndicator(
        progress = { timerFraction },
        color = if (timeLeftSec <= 5) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
          .fillMaxWidth()
          .height(8.dp)
          .clip(RoundedCornerShape(4.dp)),
      )
      val bgColor = Color(0xFFDCE7CC)
      val basketColor = MaterialTheme.colorScheme.primary
      val berryColor = Color(0xFFE06D53)
      val goldColor = Color(0xFFF2B705)
      val burntColor = Color(0xFF3E3530)

      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .clip(RoundedCornerShape(20.dp))
          .background(bgColor)
          .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
          .pointerInput(Unit) {
            detectHorizontalDragGestures { _, dragAmount ->
              if (size.width > 0) {
                basketX = (basketX + dragAmount / size.width).coerceIn(0.12f, 0.88f)
              }
            }
          },
      ) {
        // Draw snacks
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
            topLeft = Offset(cx - 18f, cy - 18f),
            size = Size(36f, 36f),
            cornerRadius = CornerRadius(8f, 8f),
          )
        }

        // Draw catcher basket
        val basketW = size.width * 0.22f
        val basketH = 34f
        val bx = (basketX * size.width) - basketW / 2f
        val by = size.height * 0.86f
        drawRoundRect(
          color = basketColor,
          topLeft = Offset(bx, by),
          size = Size(basketW, basketH),
          cornerRadius = CornerRadius(12f, 12f),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        FilledTonalButton(
          onClick = { basketX = (basketX - 0.14f).coerceIn(0.12f, 0.88f) },
          modifier = Modifier.weight(1f).height(52.dp),
        ) {
          Icon(Icons.Filled.ChevronLeft, contentDescription = "Move left")
          Text("Left", style = MaterialTheme.typography.labelLarge)
        }
        FilledTonalButton(
          onClick = { basketX = (basketX + 0.14f).coerceIn(0.12f, 0.88f) },
          modifier = Modifier.weight(1f).height(52.dp),
        ) {
          Text("Right", style = MaterialTheme.typography.labelLarge)
          Icon(Icons.Filled.ChevronRight, contentDescription = "Move right")
        }
      }
    } else {
      val coins = (score * 2).coerceIn(0, 40)
      val xp = (4 + score).coerceIn(4, 25)
      Card(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text("Tasty Round!", style = MaterialTheme.typography.headlineSmall)
          Text(
            "$petName cheered for your $score-point catch!",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
          )
          Text(
            "+$coins Coins",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.secondary,
          )
          Button(
            onClick = { onFinish(coins, xp) },
            modifier = Modifier.fillMaxWidth().height(50.dp),
          ) {
            Text("Collect Reward", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}

private data class MemoryTile(
  val index: Int,
  val symbolId: Int,
  val revealed: Boolean = false,
  val matched: Boolean = false,
)

@Composable
private fun PixelMemoryGame(
  petName: String,
  onFinish: (coins: Int, xp: Int) -> Unit,
  onBack: () -> Unit,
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
        .mapIndexed { idx, sym -> MemoryTile(index = idx, symbolId = sym) }
    )
  }
  var selectedIndices by remember { mutableStateOf<List<Int>>(emptyList()) }
  var moves by remember { mutableIntStateOf(0) }
  var locked by remember { mutableStateOf(false) }

  LaunchedEffect(selectedIndices) {
    if (selectedIndices.size == 2) {
      locked = true
      delay(550L)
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

  val allMatched = tiles.all { it.matched }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Arcade")
        }
        Text("Pixel Memory", style = MaterialTheme.typography.titleLarge)
      }
      Text(
        text = "Moves: $moves",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
      )
    }

    if (!allMatched) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        for (row in 0 until 4) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            for (col in 0 until 3) {
              val tile = tiles[row * 3 + col]
              val isFaceUp = tile.revealed || tile.matched
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = when {
                  tile.matched -> MaterialTheme.colorScheme.secondaryContainer
                  isFaceUp -> MaterialTheme.colorScheme.primaryContainer
                  else -> MaterialTheme.colorScheme.surface
                },
                modifier = Modifier
                  .weight(1f)
                  .aspectRatio(1f)
                  .clip(RoundedCornerShape(16.dp))
                  .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                  .clickable(enabled = !locked && !isFaceUp) {
                    tiles = tiles.map {
                      if (it.index == tile.index) it.copy(revealed = true) else it
                    }
                    val nextSel = selectedIndices + tile.index
                    selectedIndices = nextSel
                    if (nextSel.size == 2) moves++
                  }
                  .minimumInteractiveComponentSize(),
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
                    modifier = Modifier.size(30.dp),
                  )
                }
              }
            }
          }
        }
      }
    } else {
      val coins = (30 - moves).coerceIn(6, 30)
      val xp = (20 - moves / 2).coerceIn(10, 22)
      Spacer(Modifier.height(16.dp))
      Card(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            Icons.Filled.Pets,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp),
          )
          Text("All Pairs Matched!", style = MaterialTheme.typography.headlineSmall)
          Text(
            "$petName loved playing Memory with you in $moves moves!",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
          )
          Text(
            "+$coins Coins",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.secondary,
          )
          Button(
            onClick = { onFinish(coins, xp) },
            modifier = Modifier.fillMaxWidth().height(50.dp),
          ) {
            Text("Collect Reward", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}
