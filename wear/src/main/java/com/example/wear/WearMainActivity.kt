package com.example.wear

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CleanHands
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.Icon
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PixelFoodOrPropSprite
import com.aistudio.pocketpal.shared.PixelPetSprite
import com.aistudio.pocketpal.shared.PixelSickGroundShadow
import com.aistudio.pocketpal.shared.PixelSickThermometer
import com.aistudio.pocketpal.shared.PixelSickWavyLines
import com.aistudio.pocketpal.shared.RoomThemeCatalog
import com.aistudio.pocketpal.shared.StatDecayEngine
import com.aistudio.pocketpal.shared.WearSyncContract
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class WearMainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent {
      MaterialTheme {
        WearPetCompanionScreen()
      }
    }
  }
}

@Composable
private fun WearPetCompanionScreen() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val cache = remember(context) { WearPetCache(context.applicationContext) }
  val rawSnapshot by cache.snapshotFlow.collectAsStateWithLifecycle(initialValue = PetSnapshot())
  val snapshot = remember(rawSnapshot) {
    StatDecayEngine.applyElapsedDecay(rawSnapshot, System.currentTimeMillis())
  }

  val listState = rememberScalingLazyListState()
  var bounce by remember { mutableStateOf(false) }
  var statusToast by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(Unit) {
    sendWearMessage(context, WearSyncContract.PATH_REQUEST_SYNC, ByteArray(0))
  }

  val handleCareAction: (PetCareAction) -> Unit = { action ->
    scope.launch {
      val current = cache.readLatest()
      val outcome = StatDecayEngine.applyCareAction(current, action, System.currentTimeMillis())
      cache.saveSnapshot(outcome.updated)
      bounce = true
      statusToast = "${action.label}!"
      sendWearMessage(context, WearSyncContract.PATH_CARE_ACTION, action.wireName.encodeToByteArray())
      delay(800L)
      bounce = false
      delay(1200L)
      statusToast = null
    }
  }

  val avgWellness = (snapshot.hunger + snapshot.hygiene + snapshot.energy + snapshot.happiness) / 400f
  val theme = remember(snapshot.equippedThemeId) {
    RoomThemeCatalog.findById(snapshot.equippedThemeId)
  }

  Scaffold(
    timeText = { TimeText() },
    vignette = { Vignette(vignettePosition = VignettePosition.TopAndBottom) },
    positionIndicator = { PositionIndicator(scalingLazyListState = listState) },
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFF1E1A24)),
    ) {
      CircularProgressIndicator(
        progress = avgWellness.coerceIn(0f, 1f),
        modifier = Modifier.fillMaxSize(),
        strokeWidth = 4.dp,
        indicatorColor = Color(0xFF4E9F76),
        trackColor = Color(0xFF372F42),
      )

      ScalingLazyColumn(
        state = listState,
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        item {
          Spacer(Modifier.height(6.dp))
          Text(
            text = "${snapshot.name} • ${snapshot.ageYears()}y • ${snapshot.mood.badgeText}",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFF8EE),
            textAlign = TextAlign.Center,
          )
        }

        item {
          Box(
            modifier = Modifier
              .size(86.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(Color(theme.lcdBgHex))
              .border(2.dp, Color(0xFFE06D53), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
          ) {
            if (snapshot.sick) {
              PixelSickGroundShadow(
                modifier = Modifier
                  .align(Alignment.BottomCenter)
                  .padding(bottom = 8.dp)
                  .size(width = 52.dp, height = 10.dp),
              )
            }
            if (snapshot.poopCount > 0) {
              Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                PixelPetSprite(
                  snapshot = snapshot,
                  actionBounce = bounce,
                  modifier = Modifier.size(54.dp),
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  if (snapshot.poopCount > 1) {
                    Text(
                      text = "x${snapshot.poopCount}",
                      fontSize = 9.sp,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFF3E2723),
                    )
                  }
                  PixelFoodOrPropSprite(
                    propId = "poop",
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            } else {
              PixelPetSprite(
                snapshot = snapshot,
                actionBounce = bounce,
                modifier = Modifier.size(68.dp),
              )
            }
            if (snapshot.sick) {
              PixelSickWavyLines(
                modifier = Modifier
                  .align(Alignment.TopStart)
                  .padding(start = 6.dp, top = 6.dp)
                  .size(20.dp),
              )
              PixelSickThermometer(
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .padding(end = 6.dp, top = 4.dp)
                  .size(width = 18.dp, height = 24.dp),
              )
            }
          }
        }

        item {
          Text(
            text = statusToast ?: "HGR ${snapshot.hunger}%  ENG ${snapshot.energy}%",
            fontSize = 11.sp,
            color = if (statusToast != null) Color(0xFF6CC296) else Color(0xFFD6C7BA),
            textAlign = TextAlign.Center,
          )
        }

        item {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            WearCareButton(
              icon = Icons.Filled.Fastfood,
              label = "Feed",
              color = Color(0xFFE06D53),
              onClick = { handleCareAction(PetCareAction.FEED) },
            )
            WearCareButton(
              icon = Icons.Filled.CleanHands,
              label = "Clean",
              color = Color(0xFF4E9F76),
              onClick = { handleCareAction(PetCareAction.CLEAN) },
            )
          }
        }

        item {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            WearCareButton(
              icon = Icons.Filled.SportsEsports,
              label = "Play",
              color = Color(0xFFD99B26),
              onClick = { handleCareAction(PetCareAction.PLAY) },
            )
            val sleepAction = if (snapshot.sleeping) PetCareAction.WAKE else PetCareAction.SLEEP
            WearCareButton(
              icon = if (snapshot.sleeping) Icons.Filled.WbSunny else Icons.Filled.Bedtime,
              label = sleepAction.label,
              color = Color(0xFF6B599C),
              onClick = { handleCareAction(sleepAction) },
            )
          }
        }

        item {
          Chip(
            onClick = {
              scope.launch {
                sendWearMessage(context, WearSyncContract.PATH_REQUEST_SYNC, ByteArray(0))
                statusToast = "Sync requested"
                delay(1200L)
                statusToast = null
              }
            },
            label = { Text("Sync Phone", fontSize = 11.sp) },
            icon = {
              Icon(Icons.Filled.Refresh, contentDescription = "Sync", modifier = Modifier.size(16.dp))
            },
            colors = ChipDefaults.secondaryChipColors(),
            modifier = Modifier.fillMaxWidth(0.85f),
          )
        }
      }
    }
  }
}

@Composable
private fun WearCareButton(
  icon: ImageVector,
  label: String,
  color: Color,
  onClick: () -> Unit,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Button(
      onClick = onClick,
      colors = ButtonDefaults.buttonColors(backgroundColor = color, contentColor = Color.White),
      modifier = Modifier.size(46.dp),
    ) {
      Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp))
    }
    Text(label, fontSize = 10.sp, color = Color(0xFFFFF8EE))
  }
}

private suspend fun sendWearMessage(
  context: android.content.Context,
  path: String,
  payload: ByteArray,
) {
  try {
    val msgClient = Wearable.getMessageClient(context.applicationContext)
    val nodeClient = Wearable.getNodeClient(context.applicationContext)
    GoogleApiAvailability.getInstance().checkApiAvailability(msgClient).await()
    val nodes = nodeClient.connectedNodes.await()
    for (node in nodes) {
      msgClient.sendMessage(node.id, path, payload).await()
    }
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Log.d("WearMain", "Phone sync deferred: ${e.message}")
  }
}
