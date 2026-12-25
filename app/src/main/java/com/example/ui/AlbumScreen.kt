package com.example.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.pocketpal.shared.AccessoryCatalog
import com.aistudio.pocketpal.shared.AlbumState
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PetSpecies
import com.aistudio.pocketpal.shared.PixelAccessoryIcon
import com.aistudio.pocketpal.shared.PixelPetSprite
import com.aistudio.pocketpal.shared.RoomThemeCatalog

@Composable
fun AlbumScreen(
  album: AlbumState,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

  val activeSpecies = remember { PetSpecies.availableEntries }
  val ownedSpeciesCount = activeSpecies.count { album.hasEverOwned(it) }
  val ownedAccCount = AccessoryCatalog.items.count { it.id in album.unlockedAccessories }
  val ownedThemeCount = RoomThemeCatalog.themes.count { it.id in album.unlockedThemes || it.priceCoins == 0 }

  Column(
    modifier = Modifier.fillMaxSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier
        .weight(1f)
        .widthIn(max = 600.dp)
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("album_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Column(modifier = Modifier.weight(1f)) {
          Text("PocketPal Album", style = MaterialTheme.typography.headlineSmall)
          Text(
            text = "$ownedSpeciesCount/${activeSpecies.size} species • $ownedAccCount/${AccessoryCatalog.items.size} items • $ownedThemeCount/${RoomThemeCatalog.themes.size} rooms",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Active Species Collection Grid
      Text("Species Collection", style = MaterialTheme.typography.titleLarge)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        activeSpecies.chunked(2).forEach { pair ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            pair.forEach { species ->
              val owned = album.hasEverOwned(species)
              val hasBaby = album.hasReachedStage(species, EvolutionStage.BABY)
              val hasTeen = album.hasReachedStage(species, EvolutionStage.TEEN)
              val hasAdult = album.hasReachedStage(species, EvolutionStage.ADULT)
              val displayStage = when {
                hasAdult -> EvolutionStage.ADULT
                hasTeen -> EvolutionStage.TEEN
                else -> EvolutionStage.BABY
              }
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                  containerColor = if (owned) {
                    MaterialTheme.colorScheme.surface
                  } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                  }
                ),
                modifier = Modifier
                  .weight(1f)
                  .border(
                    width = 1.dp,
                    color = if (owned) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp),
                  )
                  .testTag("album_species_${species.name}"),
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(56.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(MaterialTheme.colorScheme.background.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    PixelPetSprite(
                      snapshot = PetSnapshot(
                        species = species,
                        speciesPalette = species.defaultPalette,
                        stage = displayStage,
                      ),
                      silhouette = !owned,
                      silhouetteColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                      isSelectScreen = true,
                      monochromeLcd = true,
                      modifier = Modifier.size(48.dp),
                    )
                  }
                  Text(
                    text = if (owned) species.displayName else "???",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                  )
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    StageTickChip("B", hasBaby)
                    StageTickChip("T", hasTeen)
                    StageTickChip("A", hasAdult)
                  }
                }
              }
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
          }
        }
      }

      // Retired Adult Pets Hall of Fame
      if (album.retiredPets.isNotEmpty()) {
        Text("Retired Friends", style = MaterialTheme.typography.titleLarge)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          album.retiredPets.forEach { retired ->
            val keptAcc = AccessoryCatalog.findById(retired.keptAccessoryId)
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                PixelPetSprite(
                  snapshot = PetSnapshot(
                    name = retired.name,
                    species = retired.species,
                    speciesPalette = retired.palette,
                    stage = EvolutionStage.ADULT,
                    equippedAccessoryId = retired.keptAccessoryId,
                  ),
                  frameDurationMillis = 1200,
                  isSelectScreen = true,
                  monochromeLcd = true,
                  modifier = Modifier.size(46.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = retired.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "${retired.species.displayName} • Adult",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (keptAcc != null) {
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                  ) {
                    Text(
                      text = keptAcc.name,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSecondaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Accessories Collection
      Text("Accessories ($ownedAccCount/${AccessoryCatalog.items.size})", style = MaterialTheme.typography.titleLarge)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AccessoryCatalog.items.forEach { item ->
          val owned = item.id in album.unlockedAccessories
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center,
              ) {
                PixelAccessoryIcon(
                  accessoryId = item.id,
                  accentColorHex = if (owned) item.previewColorHex else 0xFF7B8090,
                  modifier = Modifier.size(30.dp),
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                  text = "${item.priceCoins}c",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              OwnershipBadge(owned = owned)
            }
          }
        }
      }

      // Room Themes Collection
      Text("Room Themes ($ownedThemeCount/${RoomThemeCatalog.themes.size})", style = MaterialTheme.typography.titleLarge)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        RoomThemeCatalog.themes.forEach { theme ->
          val owned = theme.id in album.unlockedThemes || theme.priceCoins == 0
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(38.dp)
                  .clip(CircleShape)
                  .background(Color(theme.lcdBgHex))
                  .border(1.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(theme.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                  text = if (theme.priceCoins == 0) "Starter theme" else "${theme.priceCoins}c",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              OwnershipBadge(owned = owned)
            }
          }
        }
      }

      Spacer(Modifier.height(8.dp))
    }
  }
}

@Composable
private fun StageTickChip(label: String, reached: Boolean) {
  Surface(
    shape = RoundedCornerShape(6.dp),
    color = if (reached) {
      MaterialTheme.colorScheme.secondaryContainer
    } else {
      MaterialTheme.colorScheme.surfaceVariant
    },
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      if (reached) {
        Icon(
          Icons.Filled.Check,
          contentDescription = "$label reached",
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(11.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal,
        color = if (reached) {
          MaterialTheme.colorScheme.onSecondaryContainer
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        },
      )
    }
  }
}

@Composable
private fun OwnershipBadge(owned: Boolean) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (owned) {
      MaterialTheme.colorScheme.secondaryContainer
    } else {
      MaterialTheme.colorScheme.surfaceVariant
    },
  ) {
    Text(
      text = if (owned) "Owned" else "Not owned",
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = if (owned) {
        MaterialTheme.colorScheme.onSecondaryContainer
      } else {
        MaterialTheme.colorScheme.onSurfaceVariant
      },
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}
