package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PixelPetSprite
import com.aistudio.pocketpal.shared.SpeciesPalette
import com.example.data.ActivityLogEntry
import com.example.data.PetProfile
import com.example.wear.WearBridge
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun JournalScreen(
  pet: PetProfile?,
  logs: List<ActivityLogEntry>,
) {
  val context = LocalContext.current
  var wearAvailable by remember { mutableStateOf<Boolean?>(null) }

  LaunchedEffect(Unit) {
    wearAvailable = WearBridge.isWearableAvailable(context)
  }

  val palette = remember(pet?.speciesPalette) {
    SpeciesPalette.fromNameOrDefault(pet?.speciesPalette)
  }
  val currentStage = remember(pet?.stage) {
    EvolutionStage.fromNameOrDefault(pet?.stage)
  }

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 600.dp)
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Text("Companion Journal", style = MaterialTheme.typography.headlineSmall)
      }

      // Multi-surface Companion Guide Card
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp)),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Filled.Watch, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Column {
                Text("Wear OS Watch Companion", style = MaterialTheme.typography.titleMedium)
                Text(
                  when (wearAvailable) {
                    true -> "Wearable Data Layer active — actions sync automatically"
                    false -> "Ready to sync once paired with a Wear OS watch"
                    null -> "Checking Wearable Data Layer..."
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Filled.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
              Column {
                Text("Home Screen Widget", style = MaterialTheme.typography.titleMedium)
                Text(
                  "Long-press your Android home screen → Widgets → PocketPal to pin quick Feed & Play controls.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      // Evolution Roadmap
      item {
        Text("Evolution Roadmap", style = MaterialTheme.typography.titleLarge)
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          EvolutionStage.entries.forEach { stage ->
            val unlocked = (pet != null) && (
              stage.ordinal <= currentStage.ordinal || pet.xp >= stage.xpThreshold
            )
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = if (unlocked) {
                MaterialTheme.colorScheme.secondaryContainer
              } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
              },
              modifier = Modifier
                .weight(1f)
                .border(
                  width = if (stage == currentStage) 2.dp else 1.dp,
                  color = if (stage == currentStage) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                  shape = RoundedCornerShape(16.dp),
                ),
            ) {
              Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface),
                  contentAlignment = Alignment.Center,
                ) {
                  PixelPetSprite(
                    snapshot = PetSnapshot(speciesPalette = palette, stage = stage),
                    modifier = Modifier.size(40.dp),
                  )
                }
                Text(stage.displayName, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                Text(
                  "${stage.xpThreshold} XP",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      // Activity History
      item {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
          Text("Recent Memories", style = MaterialTheme.typography.titleLarge)
        }
      }

      if (logs.isEmpty()) {
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                Icons.Filled.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp),
              )
              Text(
                "No memories recorded yet. Feed or play with your PocketPal to start your journal!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(items = logs, key = { it.id.ifBlank { "${it.title}_${it.createdAt}" } }) { log ->
          ActivityLogCard(log = log)
        }
      }
    }
  }
}

@Composable
private fun ActivityLogCard(log: ActivityLogEntry) {
  val dateText = remember(log.createdAt) {
    val date = log.createdAt?.toDate() ?: Date()
    SimpleDateFormat("MMM d • h:mm a", Locale.getDefault()).format(date)
  }
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(log.title, style = MaterialTheme.typography.bodyMedium)
        Text(
          dateText,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Column(horizontalAlignment = Alignment.End) {
        if (log.coinsDelta != 0L) {
          val prefix = if (log.coinsDelta > 0) "+" else ""
          Text(
            text = "${prefix}${log.coinsDelta} c",
            style = MaterialTheme.typography.labelSmall,
            color = if (log.coinsDelta > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
          )
        }
        if (log.xpDelta > 0L) {
          Text(
            text = "+${log.xpDelta} XP",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.tertiary,
          )
        }
      }
    }
  }
}
