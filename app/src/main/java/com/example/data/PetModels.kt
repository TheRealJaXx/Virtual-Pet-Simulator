package com.example.data

import androidx.annotation.Keep
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.SpeciesPalette
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class PetProfile(
  @DocumentId val docId: String = "",
  val userId: String = "",
  val name: String = "Mochi",
  val speciesPalette: String = SpeciesPalette.SAGE_MOSS.name,
  val stage: String = EvolutionStage.EGG.name,
  val xp: Long = 0L,
  val coins: Long = 50L,
  val hunger: Long = 85L,
  val hygiene: Long = 90L,
  val energy: Long = 85L,
  val happiness: Long = 85L,
  val sleeping: Boolean = false,
  val equippedAccessoryId: String = "",
  val unlockedAccessories: List<String> = emptyList(),
  val equippedThemeId: String = "COTTAGE_DAY",
  val unlockedThemes: List<String> = listOf("COTTAGE_DAY"),
  val checkInStreak: Long = 0L,
  val lastCheckInEpochDay: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toSnapshot(): PetSnapshot {
    val updatedMillis = updatedAt?.toDate()?.time ?: System.currentTimeMillis()
    return PetSnapshot(
      name = name.ifBlank { "Mochi" },
      speciesPalette = SpeciesPalette.fromNameOrDefault(speciesPalette),
      stage = EvolutionStage.fromNameOrDefault(stage),
      xp = xp.toInt().coerceIn(0, 1_000_000),
      coins = coins.toInt().coerceIn(0, 1_000_000),
      hunger = hunger.toInt().coerceIn(0, 100),
      hygiene = hygiene.toInt().coerceIn(0, 100),
      energy = energy.toInt().coerceIn(0, 100),
      happiness = happiness.toInt().coerceIn(0, 100),
      sleeping = sleeping,
      equippedAccessoryId = equippedAccessoryId,
      equippedThemeId = equippedThemeId.ifBlank { "COTTAGE_DAY" },
      checkInStreak = checkInStreak.toInt().coerceAtLeast(0),
      lastCheckInEpochDay = lastCheckInEpochDay.toInt().coerceAtLeast(0),
      updatedAtMillis = updatedMillis,
    )
  }

  fun toCreateMap(): Map<String, Any> = mapOf(
    "userId" to userId,
    "name" to name.trim().take(20).ifBlank { "Mochi" },
    "speciesPalette" to SpeciesPalette.fromNameOrDefault(speciesPalette).name,
    "stage" to EvolutionStage.fromNameOrDefault(stage).name,
    "xp" to xp.coerceIn(0L, 1_000_000L),
    "coins" to coins.coerceIn(0L, 1_000_000L),
    "hunger" to hunger.coerceIn(0L, 100L),
    "hygiene" to hygiene.coerceIn(0L, 100L),
    "energy" to energy.coerceIn(0L, 100L),
    "happiness" to happiness.coerceIn(0L, 100L),
    "sleeping" to sleeping,
    "equippedAccessoryId" to equippedAccessoryId.take(40),
    "unlockedAccessories" to unlockedAccessories.take(30),
    "equippedThemeId" to equippedThemeId.ifBlank { "COTTAGE_DAY" }.take(40),
    "unlockedThemes" to unlockedThemes.ifEmpty { listOf("COTTAGE_DAY") }.take(10),
    "checkInStreak" to checkInStreak.coerceIn(0L, 10_000L),
    "lastCheckInEpochDay" to lastCheckInEpochDay.coerceIn(0L, 100_000L),
    "createdAt" to FieldValue.serverTimestamp(),
    "updatedAt" to FieldValue.serverTimestamp(),
  )
}

@Keep
@IgnoreExtraProperties
data class ActivityLogEntry(
  @DocumentId val id: String = "",
  val userId: String = "",
  val actionType: String = "FEED",
  val title: String = "",
  val coinsDelta: Long = 0L,
  val xpDelta: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
)
