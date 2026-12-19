package com.example.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aistudio.pocketpal.shared.GoalItem
import com.aistudio.pocketpal.shared.GoalsState
import com.example.data.PetProfile

@Composable
fun GoalsScreen(
  pet: PetProfile?,
  goals: GoalsState,
  onClaimGoal: (String) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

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
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("goals_back_button"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
          Column {
            Text("Daily & Weekly Goals", style = MaterialTheme.typography.headlineSmall)
            Text(
              text = "Resets by local calendar day & week",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        if (pet != null) {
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
      }

      if (pet == null) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            "Adopt a PocketPal to start completing daily and weekly goals!",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
          )
        }
      } else {
        Text(
          text = "Daily Goals (3)",
          style = MaterialTheme.typography.titleLarge,
          modifier = Modifier.testTag("goals_daily_header"),
        )

        if (goals.dailyGoals.isEmpty()) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Loading today's goals...",
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(16.dp),
            )
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            goals.dailyGoals.forEach { goal ->
              GoalCard(
                goal = goal,
                isWeekly = false,
                onClaim = { onClaimGoal(goal.id) },
              )
            }
          }
        }

        Text(
          text = "Weekly Goal",
          style = MaterialTheme.typography.titleLarge,
          modifier = Modifier.testTag("goals_weekly_header"),
        )

        goals.weeklyGoal?.let { weekly ->
          GoalCard(
            goal = weekly,
            isWeekly = true,
            onClaim = { onClaimGoal(weekly.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun GoalCard(
  goal: GoalItem,
  isWeekly: Boolean,
  onClaim: () -> Unit,
) {
  val fraction = (goal.progress.toFloat() / goal.target.toFloat()).coerceIn(0f, 1f)
  val borderColor = when {
    goal.canClaim -> MaterialTheme.colorScheme.primary
    isWeekly -> MaterialTheme.colorScheme.tertiary
    else -> MaterialTheme.colorScheme.outline
  }
  val containerColor = when {
    goal.canClaim -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    isWeekly -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
    else -> MaterialTheme.colorScheme.surface
  }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = containerColor),
    modifier = Modifier
      .fillMaxWidth()
      .border(
        width = if (goal.canClaim || isWeekly) 2.dp else 1.dp,
        color = borderColor,
        shape = RoundedCornerShape(18.dp),
      )
      .testTag("goal_card_${goal.id}"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = if (isWeekly) Icons.Filled.EmojiEvents else Icons.Filled.Star,
            contentDescription = null,
            tint = if (isWeekly) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
          Text(
            text = goal.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
        ) {
          Text(
            text = "+${goal.rewardCoins}c",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        LinearProgressIndicator(
          progress = { fraction },
          color = if (goal.isComplete) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier
            .weight(1f)
            .height(9.dp)
            .clip(RoundedCornerShape(5.dp)),
        )
        Text(
          text = "${goal.progress.coerceAtMost(goal.target)}/${goal.target}",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      when {
        goal.claimed -> {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              Icons.Filled.CheckCircle,
              contentDescription = "Claimed",
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Claimed",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.secondary,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
        goal.canClaim -> {
          Button(
            onClick = onClaim,
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("goal_claim_${goal.id}"),
          ) {
            Icon(Icons.Filled.MonetizationOn, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Claim +${goal.rewardCoins} Coins", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}
