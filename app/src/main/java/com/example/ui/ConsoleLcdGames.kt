package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.filled.Bolt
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
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.pocketpal.shared.BalanceConfig
import com.aistudio.pocketpal.shared.MiniGameEngine
import com.aistudio.pocketpal.shared.MiniGameQuota
import com.aistudio.pocketpal.shared.MiniGameQuotaStatus
import com.aistudio.pocketpal.shared.PetMiniGameCatalog
import com.aistudio.pocketpal.shared.PetMiniGameSpec
import com.aistudio.pocketpal.shared.PetSitterEngine
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PetSpecies
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

@Composable
internal fun StatsViewerLcd(
  snapshot: PetSnapshot,
  ageLabel: String,
  page: Int,
  effectiveNowMillis: Long = System.currentTimeMillis(),
  onPrevPage: () -> Unit,
  onNextPage: () -> Unit,
) {
  val safePage = page.coerceIn(0, 3)
  val sitterActive = snapshot.isSitterActive(effectiveNowMillis)
  val sitterLabel = if (sitterActive) {
    "Sitter: ${PetSitterEngine.formatRemaining(snapshot.sitterRemainingMillis(effectiveNowMillis))}"
  } else {
    "Sitter: None"
  }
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
      IconButton(onClick = onPrevPage) {
        Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous stats page", modifier = Modifier.size(22.dp))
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
      IconButton(onClick = onNextPage) {
        Icon(Icons.Filled.ChevronRight, contentDescription = "Next stats page", modifier = Modifier.size(22.dp))
      }
    }

    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      when (safePage) {
        0 -> {
          LcdStatBarRow(label = "Hunger", value = snapshot.hunger)
          LcdStatBarRow(label = "Energy", value = snapshot.energy)
        }
        1 -> {
          LcdStatBarRow(label = "Hygiene", value = snapshot.hygiene)
          LcdStatBarRow(label = "Health", value = snapshot.health)
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("stats_poop_medicine_row"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Poop ${snapshot.poopCount.coerceIn(0, BalanceConfig.MAX_POOP_COUNT)}/${BalanceConfig.MAX_POOP_COUNT}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (snapshot.poopCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "Medicine ${snapshot.sickDosesRemaining.coerceIn(0, BalanceConfig.MAX_SICK_DOSES)}/${BalanceConfig.MAX_SICK_DOSES}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (snapshot.sick) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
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

    if (sitterActive || safePage == 3) {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (sitterActive) {
          MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.95f)
        } else {
          MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
        },
        modifier = Modifier.testTag("stats_sitter_status"),
      ) {
        Text(
          text = sitterLabel,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = if (sitterActive) FontWeight.Bold else FontWeight.Normal,
          color = if (sitterActive) {
            MaterialTheme.colorScheme.onSecondaryContainer
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
        )
      }
    } else {
      Spacer(Modifier.height(2.dp))
    }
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

private fun engineIcon(engine: MiniGameEngine): ImageVector = when (engine) {
  MiniGameEngine.CATCHER -> Icons.Filled.Cookie
  MiniGameEngine.TIMING_HOP -> Icons.Filled.Bolt
  MiniGameEngine.SPOT_TAP -> Icons.Filled.TouchApp
  MiniGameEngine.MEMORY_MATCH -> Icons.Filled.GridView
}

private fun engineShortLabel(engine: MiniGameEngine): String = when (engine) {
  MiniGameEngine.CATCHER -> "Catcher"
  MiniGameEngine.TIMING_HOP -> "Hop & Dash"
  MiniGameEngine.SPOT_TAP -> "Quick Tap"
  MiniGameEngine.MEMORY_MATCH -> "Memory"
}

@Composable
internal fun GameMenuLcd(
  species: PetSpecies,
  focusedIndex: Int,
  quotaStatus: MiniGameQuotaStatus = MiniGameQuotaStatus(0, MiniGameQuota.MAX_PAID_PLAYS_PER_HOUR, 0L),
  onSelectGame: (Int, PetMiniGameSpec) -> Unit,
) {
  val games = remember(species) { PetMiniGameCatalog.gamesFor(species) }
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(10.dp)
      .testTag("lcd_game_menu"),
    verticalArrangement = Arrangement.SpaceBetween,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      shape = RoundedCornerShape(8.dp),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
    ) {
      Text(
        text = "${species.displayName.uppercase()} • Pick Mini-Game",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      games.forEachIndexed { idx, spec ->
        val focused = idx == focusedIndex
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (focused) {
            MaterialTheme.colorScheme.primaryContainer
          } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
          },
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(14.dp))
            .border(
              width = if (focused) 2.5.dp else 1.dp,
              color = if (focused) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
              shape = RoundedCornerShape(14.dp),
            )
            .clickable { onSelectGame(idx, spec) }
            .testTag("lcd_game_option_$idx"),
        ) {
          Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = engineIcon(spec.engine),
              contentDescription = spec.title,
              tint = Color(spec.targetColorHex),
              modifier = Modifier.size(30.dp),
            )
            Text(
              text = spec.title,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = if (focused) FontWeight.Bold else FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = engineShortLabel(spec.engine),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
            )
            Text(
              text = spec.tagline,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(8.dp),
      color = if (quotaStatus.isOnCooldown) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.92f)
      } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
      },
      modifier = Modifier.testTag("lcd_game_quota_badge"),
    ) {
      val badgeText = if (quotaStatus.isOnCooldown) {
        val wait = MiniGameQuota.formatCooldown(quotaStatus.cooldownMillis)
        "FUN MODE • Coins in $wait"
      } else {
        "COIN PLAYS: ${quotaStatus.remainingPaidPlays}/${MiniGameQuota.MAX_PAID_PLAYS_PER_HOUR} this hr"
      }
      Text(
        text = badgeText,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = if (quotaStatus.isOnCooldown) {
          MaterialTheme.colorScheme.onErrorContainer
        } else {
          MaterialTheme.colorScheme.primary
        },
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
      )
    }
  }
}

@Composable
internal fun SpeciesMiniGameLcd(
  spec: PetMiniGameSpec,
  basketX: Float,
  onDragBasket: (Float) -> Unit,
  hopTrigger: Int,
  focusedCellIndex: Int,
  actionTrigger: Int,
  adReady: Boolean = false,
  adClaimsRemaining: Int = 0,
  onWatchAdForDouble: (onEarned: () -> Unit) -> Unit = {},
  onFinish: (score: Int, coins: Int, doubledWithAd: Boolean) -> Unit,
) {
  when (spec.engine) {
    MiniGameEngine.CATCHER -> SnackCatchLcd(
      spec = spec,
      basketX = basketX,
      onDragBasket = onDragBasket,
      collectTrigger = actionTrigger,
      adReady = adReady,
      adClaimsRemaining = adClaimsRemaining,
      onWatchAdForDouble = onWatchAdForDouble,
      onFinish = onFinish,
    )
    MiniGameEngine.TIMING_HOP -> TimingHopLcd(
      spec = spec,
      hopTrigger = hopTrigger,
      collectTrigger = actionTrigger,
      adReady = adReady,
      adClaimsRemaining = adClaimsRemaining,
      onWatchAdForDouble = onWatchAdForDouble,
      onFinish = onFinish,
    )
    MiniGameEngine.SPOT_TAP -> SpotTapLcd(
      spec = spec,
      focusedIndex = focusedCellIndex,
      tapTrigger = actionTrigger,
      adReady = adReady,
      adClaimsRemaining = adClaimsRemaining,
      onWatchAdForDouble = onWatchAdForDouble,
      onFinish = onFinish,
    )
    MiniGameEngine.MEMORY_MATCH -> PixelMemoryLcd(
      spec = spec,
      focusedIndex = focusedCellIndex,
      flipTrigger = actionTrigger,
      adReady = adReady,
      adClaimsRemaining = adClaimsRemaining,
      onWatchAdForDouble = onWatchAdForDouble,
      onFinish = onFinish,
    )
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
  spec: PetMiniGameSpec = PetMiniGameCatalog.gamesFor(PetSpecies.DOG).first(),
  basketX: Float,
  onDragBasket: (Float) -> Unit,
  collectTrigger: Int,
  adReady: Boolean = false,
  adClaimsRemaining: Int = 0,
  onWatchAdForDouble: (onEarned: () -> Unit) -> Unit = {},
  onFinish: (score: Int, coins: Int, doubledWithAd: Boolean) -> Unit,
) {
  val durationMillis = 20_000L
  var score by remember(spec.id) { mutableIntStateOf(0) }
  var remainingMillis by remember(spec.id) { mutableLongStateOf(durationMillis) }
  var finished by remember(spec.id) { mutableStateOf(false) }
  var doubledWithAd by remember(spec.id) { mutableStateOf(false) }
  var snacks by remember(spec.id) { mutableStateOf<List<LcdFallingSnack>>(emptyList()) }
  var currentBasketX by remember { mutableStateOf(basketX) }
  currentBasketX = basketX

  val timeLeftSec = ((remainingMillis + 999L) / 1000L).toInt().coerceIn(0, 20)
  val timerFraction = (remainingMillis.toFloat() / durationMillis.toFloat()).coerceIn(0f, 1f)

  LaunchedEffect(spec.id) {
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
      val spawnEvery = (14f / spec.speedScale).toInt().coerceIn(9, 18)
      val spawned = if (tick % spawnEvery == 0) {
        val roll = Random.nextFloat()
        snacks + LcdFallingSnack(
          id = nextId++,
          xFraction = Random.nextFloat().coerceIn(0.10f, 0.90f),
          yFraction = 0.05f,
          speed = (0.017f + Random.nextFloat() * 0.011f) * spec.speedScale,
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
      onFinish(score, coinsEarned, doubledWithAd)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(8.dp)
      .testTag("lcd_snack_catch"),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    LcdMiniGameHud(title = spec.title, timeLeftSec = timeLeftSec, score = score)

    if (!finished) {
      LinearProgressIndicator(
        progress = { timerFraction },
        color = if (timeLeftSec <= 5) MaterialTheme.colorScheme.error else Color(spec.targetColorHex),
        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
        modifier = Modifier
          .fillMaxWidth()
          .height(5.dp)
          .clip(RoundedCornerShape(3.dp)),
      )

      val basketColor = MaterialTheme.colorScheme.primary
      val berryColor = Color(spec.targetColorHex)
      val goldColor = Color(spec.goldColorHex)
      val burntColor = Color(spec.hazardColorHex)

      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .pointerInput(spec.id) {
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
      LcdGameFinishedCard(
        headline = "Time's Up! Score: $score",
        coinsEarned = coinsEarned,
        doubled = doubledWithAd,
        canWatchAd = !doubledWithAd && coinsEarned > 0 && adReady && adClaimsRemaining > 0,
        onWatchAd = { onWatchAdForDouble { doubledWithAd = true } },
        onCollect = { onFinish(score, coinsEarned, doubledWithAd) },
      )
    }
  }
}

private data class HopObject(
  val id: Int,
  val xFraction: Float,
  val isReward: Boolean,
  val isGold: Boolean,
)

@Composable
internal fun TimingHopLcd(
  spec: PetMiniGameSpec,
  hopTrigger: Int,
  collectTrigger: Int,
  adReady: Boolean = false,
  adClaimsRemaining: Int = 0,
  onWatchAdForDouble: (onEarned: () -> Unit) -> Unit = {},
  onFinish: (score: Int, coins: Int, doubledWithAd: Boolean) -> Unit,
) {
  val durationMillis = 20_000L
  var score by remember(spec.id) { mutableIntStateOf(0) }
  var remainingMillis by remember(spec.id) { mutableLongStateOf(durationMillis) }
  var finished by remember(spec.id) { mutableStateOf(false) }
  var doubledWithAd by remember(spec.id) { mutableStateOf(false) }
  var playerHeight by remember(spec.id) { mutableFloatStateOf(0f) } // 0 = ground, up to 1.0 = peak jump
  var velocityY by remember(spec.id) { mutableFloatStateOf(0f) }
  var objects by remember(spec.id) { mutableStateOf<List<HopObject>>(emptyList()) }

  val triggerHop: () -> Unit = {
    if (!finished && playerHeight <= 0.08f) {
      velocityY = 0.088f
    }
  }

  LaunchedEffect(hopTrigger, actionTriggerKey(actionTrigger = collectTrigger, finished = finished)) {
    if (!finished && (hopTrigger > 0 || collectTrigger > 0)) {
      triggerHop()
    }
  }

  val coinsEarned = (score * 2).coerceIn(0, 40)
  LaunchedEffect(collectTrigger, finished) {
    if (finished && collectTrigger > 0) {
      onFinish(score, coinsEarned, doubledWithAd)
    }
  }

  val timeLeftSec = ((remainingMillis + 999L) / 1000L).toInt().coerceIn(0, 20)
  val timerFraction = (remainingMillis.toFloat() / durationMillis.toFloat()).coerceIn(0f, 1f)

  LaunchedEffect(spec.id) {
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

      // Jump physics
      if (playerHeight > 0f || velocityY > 0f) {
        playerHeight += velocityY
        velocityY -= 0.0068f
        if (playerHeight <= 0f) {
          playerHeight = 0f
          velocityY = 0f
        }
      }

      val spawnEvery = (22f / spec.speedScale).toInt().coerceIn(14, 28)
      val spawned = if (tick % spawnEvery == 0) {
        val roll = Random.nextFloat()
        objects + HopObject(
          id = nextId++,
          xFraction = 1.04f,
          isReward = roll > 0.45f,
          isGold = roll > 0.85f,
        )
      } else {
        objects
      }

      val kept = mutableListOf<HopObject>()
      val stepX = 0.022f * spec.speedScale
      for (obj in spawned) {
        val nx = obj.xFraction - stepX
        val inPlayerCol = abs(nx - 0.20f) < 0.065f
        if (inPlayerCol) {
          if (obj.isReward) {
            // Collect star in the air OR slightly above ground
            if (playerHeight >= 0.20f) {
              score += if (obj.isGold) 3 else 2
              continue
            }
          } else {
            // Ground obstacle hits if player is low
            if (playerHeight < 0.28f) {
              score = (score - 1).coerceAtLeast(0)
              continue
            }
          }
        }
        if (nx <= 0.02f && !obj.isReward) {
          // Successfully cleared obstacle
          score += 1
        } else if (nx > 0.02f) {
          kept.add(obj.copy(xFraction = nx))
        }
      }
      objects = kept
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(8.dp)
      .testTag("lcd_timing_hop"),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    LcdMiniGameHud(title = spec.title, timeLeftSec = timeLeftSec, score = score)

    if (!finished) {
      LinearProgressIndicator(
        progress = { timerFraction },
        color = if (timeLeftSec <= 5) MaterialTheme.colorScheme.error else Color(spec.targetColorHex),
        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
        modifier = Modifier
          .fillMaxWidth()
          .height(5.dp)
          .clip(RoundedCornerShape(3.dp)),
      )

      val runnerColor = Color(spec.targetColorHex)
      val goldColor = Color(spec.goldColorHex)
      val hazardColor = Color(spec.hazardColorHex)
      val trackColor = MaterialTheme.colorScheme.outline

      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .pointerInput(spec.id) {
            detectTapGestures { triggerHop() }
          },
      ) {
        val groundY = size.height * 0.84f
        drawLine(
          color = trackColor,
          start = Offset(0f, groundY + 14f),
          end = Offset(size.width, groundY + 14f),
          strokeWidth = 4f,
        )

        // Runner sprite block
        val py = groundY - playerHeight.coerceIn(0f, 1.1f) * (size.height * 0.56f)
        val px = size.width * 0.20f
        drawRoundRect(
          color = Color(0xFF141424),
          topLeft = Offset(px - 18f, py - 18f),
          size = Size(36f, 36f),
          cornerRadius = CornerRadius(10f, 10f),
        )
        drawRoundRect(
          color = runnerColor,
          topLeft = Offset(px - 14f, py - 14f),
          size = Size(28f, 28f),
          cornerRadius = CornerRadius(8f, 8f),
        )

        objects.forEach { obj ->
          val ox = obj.xFraction * size.width
          if (obj.isReward) {
            val oy = size.height * 0.36f
            drawRoundRect(
              color = if (obj.isGold) goldColor else runnerColor,
              topLeft = Offset(ox - 12f, oy - 12f),
              size = Size(24f, 24f),
              cornerRadius = CornerRadius(12f, 12f),
            )
          } else {
            val oy = groundY - 4f
            drawRoundRect(
              color = hazardColor,
              topLeft = Offset(ox - 12f, oy - 16f),
              size = Size(24f, 32f),
              cornerRadius = CornerRadius(5f, 5f),
            )
          }
        }
      }

      Text(
        text = "Tap screen or press Left / Right / Enter to jump!",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
    } else {
      LcdGameFinishedCard(
        headline = "Run Complete! Score: $score",
        coinsEarned = coinsEarned,
        doubled = doubledWithAd,
        canWatchAd = !doubledWithAd && coinsEarned > 0 && adReady && adClaimsRemaining > 0,
        onWatchAd = { onWatchAdForDouble { doubledWithAd = true } },
        onCollect = { onFinish(score, coinsEarned, doubledWithAd) },
      )
    }
  }
}

private fun actionTriggerKey(actionTrigger: Int, finished: Boolean): Int =
  if (finished) -1 else actionTrigger

private enum class SpotCellKind { EMPTY, TARGET, GOLD, HAZARD }

@Composable
internal fun SpotTapLcd(
  spec: PetMiniGameSpec,
  focusedIndex: Int,
  tapTrigger: Int,
  adReady: Boolean = false,
  adClaimsRemaining: Int = 0,
  onWatchAdForDouble: (onEarned: () -> Unit) -> Unit = {},
  onFinish: (score: Int, coins: Int, doubledWithAd: Boolean) -> Unit,
) {
  val durationMillis = 20_000L
  var score by remember(spec.id) { mutableIntStateOf(0) }
  var remainingMillis by remember(spec.id) { mutableLongStateOf(durationMillis) }
  var finished by remember(spec.id) { mutableStateOf(false) }
  var doubledWithAd by remember(spec.id) { mutableStateOf(false) }
  var cells by remember(spec.id) { mutableStateOf(List(9) { SpotCellKind.EMPTY }) }

  val coinsEarned = (score * 2).coerceIn(0, 40)
  val safeFocused = focusedIndex.coerceIn(0, 8)

  val tapCell: (Int) -> Unit = { idx ->
    if (!finished && idx in cells.indices) {
      when (cells[idx]) {
        SpotCellKind.TARGET -> {
          score += 1
          cells = cells.toMutableList().apply { this[idx] = SpotCellKind.EMPTY }
        }
        SpotCellKind.GOLD -> {
          score += 3
          cells = cells.toMutableList().apply { this[idx] = SpotCellKind.EMPTY }
        }
        SpotCellKind.HAZARD -> {
          score = (score - 2).coerceAtLeast(0)
          cells = cells.toMutableList().apply { this[idx] = SpotCellKind.EMPTY }
        }
        SpotCellKind.EMPTY -> Unit
      }
    }
  }

  LaunchedEffect(tapTrigger, finished) {
    if (tapTrigger > 0) {
      if (finished) {
        onFinish(score, coinsEarned, doubledWithAd)
      } else {
        tapCell(safeFocused)
      }
    }
  }

  val timeLeftSec = ((remainingMillis + 999L) / 1000L).toInt().coerceIn(0, 20)
  val timerFraction = (remainingMillis.toFloat() / durationMillis.toFloat()).coerceIn(0f, 1f)

  LaunchedEffect(spec.id) {
    val startTime = System.currentTimeMillis()
    val stepDelay = (580L / spec.speedScale).toLong().coerceIn(360L, 750L)
    while (true) {
      val elapsed = System.currentTimeMillis() - startTime
      val left = (durationMillis - elapsed).coerceAtLeast(0L)
      remainingMillis = left
      if (left <= 0L) {
        finished = true
        break
      }
      val activeSlots = (0 until 9).shuffled().take(3)
      val nextCells = MutableList(9) { SpotCellKind.EMPTY }
      activeSlots.forEachIndexed { idx, slot ->
        val roll = Random.nextFloat()
        nextCells[slot] = when {
          idx == 2 && roll < 0.55f -> SpotCellKind.HAZARD
          roll > 0.78f -> SpotCellKind.GOLD
          else -> SpotCellKind.TARGET
        }
      }
      cells = nextCells
      delay(stepDelay)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(8.dp)
      .testTag("lcd_spot_tap"),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    LcdMiniGameHud(title = spec.title, timeLeftSec = timeLeftSec, score = score)

    if (!finished) {
      LinearProgressIndicator(
        progress = { timerFraction },
        color = if (timeLeftSec <= 5) MaterialTheme.colorScheme.error else Color(spec.targetColorHex),
        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
        modifier = Modifier
          .fillMaxWidth()
          .height(5.dp)
          .clip(RoundedCornerShape(3.dp)),
      )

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
            for (col in 0 until 3) {
              val idx = row * 3 + col
              val kind = cells[idx]
              val isFocused = idx == safeFocused
              val bgColor = when (kind) {
                SpotCellKind.EMPTY -> MaterialTheme.colorScheme.surface.copy(alpha = 0.80f)
                SpotCellKind.TARGET -> Color(spec.targetColorHex).copy(alpha = 0.25f)
                SpotCellKind.GOLD -> Color(spec.goldColorHex).copy(alpha = 0.30f)
                SpotCellKind.HAZARD -> Color(spec.hazardColorHex).copy(alpha = 0.22f)
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = bgColor,
                modifier = Modifier
                  .weight(1f)
                  .fillMaxSize()
                  .clip(RoundedCornerShape(10.dp))
                  .border(
                    width = if (isFocused) 2.5.dp else 1.dp,
                    color = if (isFocused) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(10.dp),
                  )
                  .clickable { tapCell(idx) },
              ) {
                Box(contentAlignment = Alignment.Center) {
                  when (kind) {
                    SpotCellKind.TARGET -> Icon(
                      imageVector = Icons.Filled.Star,
                      contentDescription = "Target",
                      tint = Color(spec.targetColorHex),
                      modifier = Modifier.size(22.dp),
                    )
                    SpotCellKind.GOLD -> Icon(
                      imageVector = Icons.Filled.SportsScore,
                      contentDescription = "Bonus target",
                      tint = Color(spec.goldColorHex),
                      modifier = Modifier.size(24.dp),
                    )
                    SpotCellKind.HAZARD -> Text(
                      text = "X",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = Color(spec.hazardColorHex),
                    )
                    SpotCellKind.EMPTY -> Unit
                  }
                }
              }
            }
          }
        }
      }
    } else {
      LcdGameFinishedCard(
        headline = "Forage Done! Score: $score",
        coinsEarned = coinsEarned,
        doubled = doubledWithAd,
        canWatchAd = !doubledWithAd && coinsEarned > 0 && adReady && adClaimsRemaining > 0,
        onWatchAd = { onWatchAdForDouble { doubledWithAd = true } },
        onCollect = { onFinish(score, coinsEarned, doubledWithAd) },
      )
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
  spec: PetMiniGameSpec = PetMiniGameCatalog.gamesFor(PetSpecies.UNICORN).last(),
  focusedIndex: Int,
  flipTrigger: Int,
  adReady: Boolean = false,
  adClaimsRemaining: Int = 0,
  onWatchAdForDouble: (onEarned: () -> Unit) -> Unit = {},
  onFinish: (score: Int, coins: Int, doubledWithAd: Boolean) -> Unit,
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

  var tiles by remember(spec.id) {
    mutableStateOf(
      (0 until 6).flatMap { listOf(it, it) }
        .shuffled()
        .mapIndexed { idx, sym -> LcdMemoryTile(index = idx, symbolId = sym) }
    )
  }
  var selectedIndices by remember(spec.id) { mutableStateOf<List<Int>>(emptyList()) }
  var moves by remember(spec.id) { mutableIntStateOf(0) }
  var locked by remember(spec.id) { mutableStateOf(false) }
  var doubledWithAd by remember(spec.id) { mutableStateOf(false) }

  val allMatched = tiles.all { it.matched }
  val scoreValue = (30 - moves).coerceAtLeast(1)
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
        onFinish(scoreValue, coinsEarned, doubledWithAd)
      } else {
        flipTile(focusedIndex)
      }
    }
  }

  LaunchedEffect(selectedIndices) {
    if (selectedIndices.size == 2) {
      locked = true
      delay(480L)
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
          text = spec.title,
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
                      Color(spec.targetColorHex)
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
      LcdGameFinishedCard(
        headline = "All Matched! ($moves moves)",
        coinsEarned = coinsEarned,
        doubled = doubledWithAd,
        canWatchAd = !doubledWithAd && coinsEarned > 0 && adReady && adClaimsRemaining > 0,
        onWatchAd = { onWatchAdForDouble { doubledWithAd = true } },
        onCollect = { onFinish(scoreValue, coinsEarned, doubledWithAd) },
      )
    }
  }
}

@Composable
private fun LcdMiniGameHud(
  title: String,
  timeLeftSec: Int,
  score: Int,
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
        text = "$title • ${timeLeftSec}s",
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
}

@Composable
private fun LcdGameFinishedCard(
  headline: String,
  coinsEarned: Int,
  doubled: Boolean = false,
  canWatchAd: Boolean = false,
  onWatchAd: () -> Unit = {},
  onCollect: () -> Unit,
) {
  val shownCoins = if (doubled) coinsEarned * 2 else coinsEarned
  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
      ) {
        Text(
          text = headline,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
        )
        Text(
          text = if (doubled) "+$shownCoins Coins (2x!)" else "+$shownCoins Coins",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.secondary,
          fontWeight = FontWeight.Bold,
        )
        if (canWatchAd) {
          androidx.compose.material3.FilledTonalButton(
            onClick = onWatchAd,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            modifier = Modifier.testTag("lcd_game_watch_ad_double"),
          ) {
            Text("Watch ad for 2x coins", style = MaterialTheme.typography.labelMedium)
          }
        }
        Button(
          onClick = onCollect,
          contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
          modifier = Modifier.testTag("lcd_game_collect_button"),
        ) {
          Text("Collect", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}
