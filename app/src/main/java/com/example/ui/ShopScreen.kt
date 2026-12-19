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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aistudio.pocketpal.shared.AccessoryCatalog
import com.aistudio.pocketpal.shared.AccessoryItem
import com.aistudio.pocketpal.shared.EconomyConfig
import com.aistudio.pocketpal.shared.PixelAccessoryIcon
import com.aistudio.pocketpal.shared.RoomTheme
import com.aistudio.pocketpal.shared.RoomThemeCatalog
import com.example.R
import com.example.ads.rememberRewardedAdController
import com.example.data.EconomyState
import com.example.data.PetProfile

@Composable
fun ShopScreen(
  pet: PetProfile?,
  economy: EconomyState = EconomyState(),
  adClaimsRemaining: Int = EconomyConfig.AD_COIN_DAILY_LIMIT,
  isBusy: Boolean,
  onBuyOrEquipAccessory: (AccessoryItem) -> Unit,
  onBuyOrEquipTheme: (RoomTheme) -> Unit,
  onRewardedAdEarned: () -> Unit,
  onOpenGoals: () -> Unit = {},
  onOpenAlbum: () -> Unit = {},
  onShowMessage: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

  val rewardedAdController = rememberRewardedAdController()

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
            "Hatch your PocketPal in Habitat first to browse the Cozy Shop!",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
          )
        }
      } else {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("shop_back_button"),
              ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Habitat")
              }
              Column {
                Text("Cozy Shop", style = MaterialTheme.typography.headlineSmall)
                Text(
                  text = "For ${pet.name}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.tertiaryContainer,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  Icons.Filled.MonetizationOn,
                  contentDescription = "Coins balance",
                  tint = MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "${pet.coins}",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
              }
            }
          }

          val hasClaimableGoal = economy.goals.dailyGoals.any { it.canClaim } ||
            (economy.goals.weeklyGoal?.canClaim == true)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            FilledTonalButton(
              onClick = onOpenGoals,
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("shop_open_goals_button"),
            ) {
              Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(if (hasClaimableGoal) "Goals • !" else "Goals", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
              onClick = onOpenAlbum,
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("shop_open_album_button"),
            ) {
              Icon(Icons.Filled.CollectionsBookmark, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Album", style = MaterialTheme.typography.labelLarge)
            }
          }

          // Optional Free-to-Play Rewarded Ad Card (+50 coins, capped daily across all placements)
          val canShowShopAd = rewardedAdController.isReady && adClaimsRemaining > 0
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  Icons.Filled.CardGiftcard,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text("Sponsor Coin Box", style = MaterialTheme.typography.titleMedium)
                  Text(
                    "$adClaimsRemaining/${EconomyConfig.AD_COIN_DAILY_LIMIT} ad claims left today",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("shop_ad_quota_label"),
                  )
                }
              }
              Text(
                if (adClaimsRemaining <= 0) {
                  "You've used all ${EconomyConfig.AD_COIN_DAILY_LIMIT} daily ad coin rewards. Resets tomorrow!"
                } else {
                  "Optional short ad to gift ${pet.name} +${EconomyConfig.SHOP_AD_COINS_REWARD} Coins & a cozy snack. Shared across Shop and mini-game 2x bonuses."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              if (canShowShopAd) {
                Button(
                  onClick = {
                    rewardedAdController.show(
                      onRewardEarned = onRewardedAdEarned,
                      onUnavailable = onShowMessage,
                    )
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("watch_rewarded_ad_button"),
                ) {
                  Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(8.dp))
                  Text(
                    "Watch ad for +${EconomyConfig.SHOP_AD_COINS_REWARD} coins",
                    style = MaterialTheme.typography.labelLarge,
                  )
                }
              }
            }
          }

          Text("Wearable Pixel Accessories", style = MaterialTheme.typography.titleLarge)

          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AccessoryCatalog.items.forEach { item ->
              val isOwned = pet.unlockedAccessories.contains(item.id) ||
                economy.album.unlockedAccessories.contains(item.id)
              val isEquipped = pet.equippedAccessoryId == item.id
              ShopItemCard(
                swatchColor = Color(item.previewColorHex),
                accessoryPreview = item,
                name = item.name,
                description = item.description,
                priceCoins = item.priceCoins,
                isOwned = isOwned,
                isEquipped = isEquipped,
                canAfford = pet.coins >= item.priceCoins,
                enabled = !isBusy,
                onClick = { onBuyOrEquipAccessory(item) },
                buttonTag = "shop_item_${item.id}",
              )
            }
          }

          Text("LCD Room Themes", style = MaterialTheme.typography.titleLarge)

          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            RoomThemeCatalog.themes.forEach { theme ->
              val isOwned = pet.unlockedThemes.contains(theme.id) ||
                economy.album.unlockedThemes.contains(theme.id) ||
                theme.priceCoins == 0
              val isEquipped = pet.equippedThemeId == theme.id
              ShopItemCard(
                swatchColor = Color(theme.lcdBgHex),
                accessoryPreview = null,
                name = theme.name,
                description = theme.description,
                priceCoins = theme.priceCoins,
                isOwned = isOwned,
                isEquipped = isEquipped,
                canAfford = pet.coins >= theme.priceCoins,
                enabled = !isBusy,
                onClick = { onBuyOrEquipTheme(theme) },
                buttonTag = "shop_theme_${theme.id}",
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ShopItemCard(
  swatchColor: Color,
  accessoryPreview: AccessoryItem?,
  name: String,
  description: String,
  priceCoins: Int,
  isOwned: Boolean,
  isEquipped: Boolean,
  canAfford: Boolean,
  enabled: Boolean,
  onClick: () -> Unit,
  buttonTag: String,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .border(
        width = if (isEquipped) 2.dp else 1.dp,
        color = if (isEquipped) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
        shape = RoundedCornerShape(18.dp),
      ),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (accessoryPreview != null) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
            .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
          contentAlignment = Alignment.Center,
        ) {
          PixelAccessoryIcon(
            accessoryId = accessoryPreview.id,
            accentColorHex = accessoryPreview.previewColorHex,
            modifier = Modifier.size(34.dp),
          )
        }
      } else {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(swatchColor)
            .border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape),
        )
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(name, style = MaterialTheme.typography.titleMedium)
        Text(
          description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      when {
        isEquipped -> {
          OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.testTag(buttonTag),
          ) {
            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("On", style = MaterialTheme.typography.labelMedium)
          }
        }
        isOwned -> {
          FilledTonalButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.testTag(buttonTag),
          ) {
            Text("Equip", style = MaterialTheme.typography.labelMedium)
          }
        }
        else -> {
          Button(
            onClick = onClick,
            enabled = enabled && canAfford,
            modifier = Modifier.testTag(buttonTag),
          ) {
            Text("$priceCoins c", style = MaterialTheme.typography.labelMedium)
          }
        }
      }
    }
  }
}
