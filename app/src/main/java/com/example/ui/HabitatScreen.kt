package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CleanHands
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PixelPetSprite
import com.aistudio.pocketpal.shared.RoomThemeCatalog
import com.aistudio.pocketpal.shared.SpeciesPalette
import com.aistudio.pocketpal.shared.StatDecayEngine
import com.example.R
import com.example.data.PetProfile
import java.util.concurrent.TimeUnit

@Composable
fun HabitatScreen(
  petState: UiState<PetProfile?>,
  actionBounce: Boolean,
  floatingPopup: String?,
  evolvedTo: EvolutionStage?,
  isBusy: Boolean,
  nightLampEnabled: Boolean,
  isGuestMode: Boolean = false,
  onToggleNightLamp: () -> Unit,
  onHatchPet: (String, SpeciesPalette) -> Unit,
  onCareAction: (PetCareAction) -> Unit,
  onClaimDailyCheckIn: () -> Unit,
  onRenamePet: (String) -> Unit,
  onDismissEvolution: () -> Unit,
  onSignOut: () -> Unit,
) {
  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    when (petState) {
      UiState.Loading -> {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Text("Waking up your PocketPal...", style = MaterialTheme.typography.titleSmall)
          }
        }
      }

      is UiState.Error -> {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
          Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text("Cloud Sync Issue", style = MaterialTheme.typography.titleLarge)
              Text(petState.message, style = MaterialTheme.typography.bodyMedium)
              OutlinedButton(onClick = onSignOut) { Text("Switch Account") }
            }
          }
        }
      }

      is UiState.Success -> {
        val pet = petState.data
        if (pet == null) {
          HatchOnboardingContent(
            isBusy = isBusy,
            isGuestMode = isGuestMode,
            onHatch = onHatchPet,
            onSignOut = onSignOut,
          )
        } else {
          val liveSnapshot = remember(pet) {
            StatDecayEngine.applyElapsedDecay(pet.toSnapshot(), System.currentTimeMillis())
          }
          ActiveHabitatContent(
            snapshot = liveSnapshot,
            actionBounce = actionBounce,
            floatingPopup = floatingPopup,
            isBusy = isBusy,
            nightLampEnabled = nightLampEnabled,
            isGuestMode = isGuestMode,
            onToggleNightLamp = onToggleNightLamp,
            onCareAction = onCareAction,
            onClaimDailyCheckIn = onClaimDailyCheckIn,
            onRenamePet = onRenamePet,
            onSignOut = onSignOut,
          )
        }
      }
    }
  }

  if (evolvedTo != null) {
    AlertDialog(
      onDismissRequest = onDismissEvolution,
      icon = {
        Icon(
          imageVector = Icons.Filled.AutoAwesome,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.tertiary,
          modifier = Modifier.size(36.dp),
        )
      },
      title = { Text("Evolution Milestone!", style = MaterialTheme.typography.headlineSmall) },
      text = {
        Text(
          "Your PocketPal grew into a ${evolvedTo.displayName}! ${evolvedTo.subtitle}",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        Button(onClick = onDismissEvolution) {
          Text("Yay!")
        }
      },
    )
  }
}

@Composable
private fun HatchOnboardingContent(
  isBusy: Boolean,
  isGuestMode: Boolean,
  onHatch: (String, SpeciesPalette) -> Unit,
  onSignOut: () -> Unit,
) {
  var petName by remember { mutableStateOf("Mochi") }
  var selectedPalette by remember { mutableStateOf(SpeciesPalette.SAGE_MOSS) }

  Column(
    modifier = Modifier
      .widthIn(max = 560.dp)
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Adopt Your PocketPal", style = MaterialTheme.typography.headlineSmall)
      IconButton(onClick = onSignOut) {
        Icon(
          Icons.AutoMirrored.Filled.Logout,
          contentDescription = if (isGuestMode) "Exit test mode" else "Sign out",
        )
      }
    }

    if (isGuestMode) {
      LocalTestModeBanner(onSignInClick = onSignOut)
    }

    val eggPreview = remember(selectedPalette) {
      PetSnapshot(
        name = petName.ifBlank { "Mochi" },
        speciesPalette = selectedPalette,
        stage = EvolutionStage.EGG,
      )
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(190.dp)
        .clip(RoundedCornerShape(24.dp))
        .background(Color(RoomThemeCatalog.themes.first().lcdBgHex))
        .border(3.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp)),
      contentAlignment = Alignment.Center,
    ) {
      PixelPetSprite(snapshot = eggPreview, modifier = Modifier.size(120.dp))
    }

    Text("Pick an Egg Palette", style = MaterialTheme.typography.titleSmall)

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      SpeciesPalette.entries.forEach { palette ->
        val selected = palette == selectedPalette
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(14.dp))
            .border(
              width = if (selected) 2.dp else 1.dp,
              color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
              shape = RoundedCornerShape(14.dp),
            )
            .clickable { selectedPalette = palette }
            .minimumInteractiveComponentSize()
            .testTag("palette_${palette.name}"),
        ) {
          Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(Color(palette.bodyHex))
                .border(1.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape),
            )
            Text(
              text = palette.displayName.split(" ").first(),
              style = MaterialTheme.typography.labelSmall,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }

    OutlinedTextField(
      value = petName,
      onValueChange = { if (it.length <= 20) petName = it },
      label = { Text("Pet Name (1-20 chars)") },
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("pet_name_input"),
    )

    Button(
      onClick = { onHatch(petName, selectedPalette) },
      enabled = !isBusy && petName.trim().isNotEmpty(),
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .testTag("hatch_button"),
    ) {
      if (isBusy) {
        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
      } else {
        Text("Hatch My PocketPal!", style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}

@Composable
private fun ActiveHabitatContent(
  snapshot: PetSnapshot,
  actionBounce: Boolean,
  floatingPopup: String?,
  isBusy: Boolean,
  nightLampEnabled: Boolean,
  isGuestMode: Boolean,
  onToggleNightLamp: () -> Unit,
  onCareAction: (PetCareAction) -> Unit,
  onClaimDailyCheckIn: () -> Unit,
  onRenamePet: (String) -> Unit,
  onSignOut: () -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  val roomTheme = remember(snapshot.equippedThemeId) {
    RoomThemeCatalog.findById(snapshot.equippedThemeId)
  }
  var showRenameDialog by remember { mutableStateOf(false) }

  val todayEpochDay = remember { TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis()).toInt() }
  val canCheckIn = snapshot.lastCheckInEpochDay != todayEpochDay

  Column(
    modifier = Modifier
      .widthIn(max = 600.dp)
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Header Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = snapshot.name,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        IconButton(
          onClick = { showRenameDialog = true },
          modifier = Modifier.size(40.dp).testTag("rename_pet_button"),
        ) {
          Icon(Icons.Filled.Edit, contentDescription = "Rename pet", modifier = Modifier.size(18.dp))
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.tertiaryContainer,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              Icons.Filled.MonetizationOn,
              contentDescription = "Coins",
              tint = MaterialTheme.colorScheme.tertiary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "${snapshot.coins}",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
          }
        }
        IconButton(
          onClick = onToggleNightLamp,
          modifier = Modifier.testTag("night_lamp_button"),
        ) {
          Icon(
            imageVector = if (nightLampEnabled) Icons.Filled.LightMode else Icons.Filled.DarkMode,
            contentDescription = "Toggle Night Lamp theme",
          )
        }
        IconButton(
          onClick = onSignOut,
          modifier = Modifier.testTag("sign_out_button"),
        ) {
          Icon(
            Icons.AutoMirrored.Filled.Logout,
            contentDescription = if (isGuestMode) "Exit test mode" else "Sign out",
          )
        }
      }
    }

    if (isGuestMode) {
      LocalTestModeBanner(onSignInClick = onSignOut)
    }

    // Handheld LCD Habitat Diorama
    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      modifier = Modifier
        .fillMaxWidth()
        .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp)),
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${snapshot.stage.displayName} • ${snapshot.xp} XP",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
          ) {
            Text(
              text = snapshot.mood.label,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }

        // Pixel LCD screen with subtle cottage art backdrop & interactive sprite
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(roomTheme.lcdBgHex))
            .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            .clickable {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              onCareAction(PetCareAction.PLAY)
            }
            .testTag("pet_habitat_canvas"),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_cozy_habitat),
            contentDescription = null,
            modifier = Modifier
              .fillMaxSize()
              .alpha(0.24f),
            contentScale = ContentScale.Crop,
          )
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(54.dp)
              .align(Alignment.BottomCenter)
              .background(Color(roomTheme.lcdFloorHex).copy(alpha = 0.85f)),
          )
          PixelPetSprite(
            snapshot = snapshot,
            actionBounce = actionBounce,
            modifier = Modifier
              .size(136.dp)
              .align(Alignment.Center),
          )
          androidx.compose.animation.AnimatedVisibility(
            visible = floatingPopup != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut(),
            modifier = Modifier
              .align(Alignment.TopCenter)
              .padding(top = 12.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.primary,
            ) {
              Text(
                text = floatingPopup.orEmpty(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }

        // Next evolution bar
        val nextStage = snapshot.stage.nextStage()
        val xpProgress by animateFloatAsState(
          targetValue = snapshot.nextStageXpProgress,
          animationSpec = spring(),
          label = "xp_progress",
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
              text = if (nextStage != null) "Next: ${nextStage.displayName}" else "Max Evolution Reached",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = if (nextStage != null) "${snapshot.xp}/${nextStage.xpThreshold} XP" else "${snapshot.xp} XP",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          LinearProgressIndicator(
            progress = { xpProgress },
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp)),
          )
        }
      }
    }

    // 4 Vital Stats Grid
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          StatMeter(
            label = "Hunger",
            value = snapshot.hunger,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
          StatMeter(
            label = "Hygiene",
            value = snapshot.hygiene,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f),
          )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          StatMeter(
            label = "Energy",
            value = snapshot.energy,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f),
          )
          StatMeter(
            label = "Happiness",
            value = snapshot.happiness,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // 4 Tactile Handheld Care Buttons
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      CareActionButton(
        icon = Icons.Filled.Fastfood,
        label = "Feed",
        enabled = !isBusy,
        onClick = {
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          onCareAction(PetCareAction.FEED)
        },
        modifier = Modifier.weight(1f).testTag("care_feed_button"),
      )
      CareActionButton(
        icon = Icons.Filled.CleanHands,
        label = "Clean",
        enabled = !isBusy,
        onClick = {
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          onCareAction(PetCareAction.CLEAN)
        },
        modifier = Modifier.weight(1f).testTag("care_clean_button"),
      )
      CareActionButton(
        icon = Icons.Filled.SportsEsports,
        label = "Play",
        enabled = !isBusy,
        onClick = {
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          onCareAction(PetCareAction.PLAY)
        },
        modifier = Modifier.weight(1f).testTag("care_play_button"),
      )
      val sleepAction = if (snapshot.sleeping) PetCareAction.WAKE else PetCareAction.SLEEP
      CareActionButton(
        icon = if (snapshot.sleeping) Icons.Filled.WbSunny else Icons.Filled.Bedtime,
        label = sleepAction.label,
        enabled = !isBusy,
        onClick = {
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          onCareAction(sleepAction)
        },
        modifier = Modifier.weight(1f).testTag("care_sleep_button"),
      )
    }

    // Inclusive Daily Cozy Check-In Card
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(
        containerColor = if (canCheckIn) {
          MaterialTheme.colorScheme.secondaryContainer
        } else {
          MaterialTheme.colorScheme.surface
        },
      ),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.CalendarToday,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
          )
          Column {
            Text(
              text = "Daily Cozy Check-In",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = if (canCheckIn) {
                "Free daily +35 Coins & Energy boost (Streak: ${snapshot.checkInStreak})"
              } else {
                "Claimed today! Streak: ${snapshot.checkInStreak} days"
              },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        Spacer(Modifier.width(8.dp))
        FilledTonalButton(
          onClick = onClaimDailyCheckIn,
          enabled = canCheckIn && !isBusy,
          modifier = Modifier.testTag("daily_checkin_button"),
        ) {
          Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text(if (canCheckIn) "Claim" else "Done")
        }
      }
    }
  }

  if (showRenameDialog) {
    var draftName by remember(snapshot.name) { mutableStateOf(snapshot.name) }
    AlertDialog(
      onDismissRequest = { showRenameDialog = false },
      title = { Text("Rename PocketPal", style = MaterialTheme.typography.titleLarge) },
      text = {
        OutlinedTextField(
          value = draftName,
          onValueChange = { if (it.length <= 20) draftName = it },
          label = { Text("New Name") },
          singleLine = true,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onRenamePet(draftName)
            showRenameDialog = false
          },
          enabled = draftName.trim().isNotEmpty(),
        ) { Text("Save") }
      },
      dismissButton = {
        TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun StatMeter(
  label: String,
  value: Int,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  val animatedProgress by animateFloatAsState(
    targetValue = (value / 100f).coerceIn(0f, 1f),
    animationSpec = spring(),
    label = "stat_$label",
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
private fun CareActionButton(
  icon: ImageVector,
  label: String,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(16.dp),
    colors = ButtonDefaults.buttonColors(
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
    ),
    modifier = modifier
      .height(68.dp)
      .minimumInteractiveComponentSize(),
    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 6.dp),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp))
      Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
  }
}

@Composable
private fun LocalTestModeBanner(
  onSignInClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.secondaryContainer,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.local_mode_badge),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.weight(1f),
      )
      TextButton(
        onClick = onSignInClick,
        modifier = Modifier.testTag("local_mode_sign_in_button"),
      ) {
        Text(stringResource(R.string.local_mode_sign_in_cta))
      }
    }
  }
}
