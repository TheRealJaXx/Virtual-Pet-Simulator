package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PixelPetSprite
import com.aistudio.pocketpal.shared.SpeciesPalette
import com.aistudio.pocketpal.shared.StatDecayEngine
import com.example.data.ActivityLogEntry
import com.example.data.PetProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun JournalScreen(
  pet: PetProfile?,
  logs: List<ActivityLogEntry>,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

  val snapshot = remember(pet) {
    pet?.let { StatDecayEngine.applyElapsedDecay(it.toSnapshot(), System.currentTimeMillis()) }
  }
  val palette = remember(pet?.speciesPalette) {
    SpeciesPalette.fromNameOrDefault(pet?.speciesPalette)
  }
  val currentStage = remember(snapshot?.stage) {
    snapshot?.stage ?: EvolutionStage.BABY
  }
  val ageDays = remember(snapshot?.createdAtMillis) { snapshot?.ageDays() ?: 0 }
  val ageLabel = if (ageDays == 1) "1 yr" else "$ageDays yrs"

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
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("stats_back_button"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Habitat")
          }
          Text("Stats & Journal", style = MaterialTheme.typography.headlineSmall)
        }
      }

      if (snapshot != null) {
        item {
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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text("${snapshot.name} • ${snapshot.stage.displayName}", style = MaterialTheme.typography.titleLarge)
                  Text(
                    text = "Age: $ageLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                  Text(
                    text = snapshot.mood.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
              }

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatsMeter("Hunger", snapshot.hunger, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                StatsMeter("Hygiene", snapshot.hygiene, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
              }
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatsMeter("Energy", snapshot.energy, MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
                StatsMeter("Happiness", snapshot.happiness, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
              }
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatsMeter("Health", snapshot.health, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                StatsMeter("Education", snapshot.education, MaterialTheme.colorScheme.tertiary, Modifier.weight(1f))
              }
              StatsMeter("Music", snapshot.music, MaterialTheme.colorScheme.primary, Modifier.fillMaxWidth())
            }
          }
        }
      }

      // Stage History (evolution timing kept hidden so pets can vary)
      item {
        Text("Stage History", style = MaterialTheme.typography.titleLarge)
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          EvolutionStage.entries.forEach { stage ->
            val unlocked = (snapshot != null) && (stage.ordinal <= currentStage.ordinal)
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
                  if (unlocked) {
                    PixelPetSprite(
                      snapshot = PetSnapshot(speciesPalette = palette, stage = stage),
                      modifier = Modifier.size(40.dp),
                    )
                  } else {
                    Text("?", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
                Text(
                  text = if (unlocked) stage.displayName else "???",
                  style = MaterialTheme.typography.labelSmall,
                  maxLines = 1,
                )
                Text(
                  text = when {
                    stage == currentStage -> "Current"
                    unlocked -> "Reached"
                    else -> "Locked"
                  },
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
private fun StatsMeter(
  label: String,
  value: Int,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  val animatedProgress by animateFloatAsState(
    targetValue = (value / 100f).coerceIn(0f, 1f),
    animationSpec = spring(),
    label = "stats_meter_$label",
  )
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text("$value%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
    }
    LinearProgressIndicator(
      progress = { animatedProgress },
      color = tint,
      trackColor = MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier
        .fillMaxWidth()
        .height(8.dp)
        .clip(RoundedCornerShape(4.dp)),
    )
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
      }
    }
  }
}
