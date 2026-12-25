package com.example.data

import androidx.annotation.Keep
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PetSpecies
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
  val species: String = PetSpecies.DOG.name,
  val speciesPalette: String = SpeciesPalette.SAGE_MOSS.name,
  val stage: String = EvolutionStage.EGG.name,
  val xp: Long = 0L,
  val coins: Long = 50L,
  val hunger: Long = 75L,
  val hygiene: Long = 90L,
  val energy: Long = 85L,
  val happiness: Long = 85L,
  val health: Long = 95L,
  val education: Long = 50L,
  val music: Long = 50L,
  val sleeping: Boolean = false,
  val poopPresent: Boolean = false,
  val poopCount: Long = 0L,
  val poopCreatedAtMillis: Long = 0L,
  val lastPoopAtMillis: Long = 0L,
  val lowHungerSinceMillis: Long = 0L,
  val sick: Boolean = false,
  val sickDosesRemaining: Long = 0L,
  val equippedAccessoryId: String = "",
  val unlockedAccessories: List<String> = emptyList(),
  val equippedThemeId: String = "COTTAGE_DAY",
  val unlockedThemes: List<String> = listOf("COTTAGE_DAY"),
  val checkInStreak: Long = 0L,
  val lastCheckInEpochDay: Long = 0L,
  val sitterUntilMillis: Long = 0L,
  val sitterHiresToday: Long = 0L,
  val sitterHireEpochDay: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toSnapshot(
    bakedOffsetMillis: Long = 0L,
    birthOffsetMillis: Long = 0L,
  ): PetSnapshot {
    val now = System.currentTimeMillis()
    val createdMillis = (createdAt?.toDate()?.time ?: now) + birthOffsetMillis
    val updatedMillis = (updatedAt?.toDate()?.time ?: now) + bakedOffsetMillis
    return PetSnapshot(
      name = name.ifBlank { "Mochi" },
      species = PetSpecies.fromNameOrDefault(species),
      speciesPalette = SpeciesPalette.fromNameOrDefault(speciesPalette),
      stage = EvolutionStage.fromNameOrDefault(stage),
      xp = xp.toInt().coerceIn(0, 1_000_000),
      coins = coins.toInt().coerceIn(0, 1_000_000),
      hunger = hunger.toInt().coerceIn(0, 100),
      hygiene = hygiene.toInt().coerceIn(0, 100),
      energy = energy.toInt().coerceIn(0, 100),
      happiness = happiness.toInt().coerceIn(0, 100),
      health = health.toInt().coerceIn(0, 100),
      education = education.toInt().coerceIn(0, 100),
      music = music.toInt().coerceIn(0, 100),
      sleeping = sleeping,
      poopCount = if (poopCount <= 0L && poopPresent) 1 else poopCount.toInt().coerceIn(0, PetSnapshot.MAX_POOP_COUNT),
      poopCreatedAtMillis = poopCreatedAtMillis.coerceAtLeast(0L),
      lastPoopAtMillis = lastPoopAtMillis.coerceAtLeast(0L),
      lowHungerSinceMillis = lowHungerSinceMillis.coerceAtLeast(0L),
      sick = sick,
      sickDosesRemaining = if (sick && sickDosesRemaining <= 0L) 1 else sickDosesRemaining.toInt().coerceIn(0, PetSnapshot.MAX_SICK_DOSES),
      equippedAccessoryId = equippedAccessoryId,
      equippedThemeId = equippedThemeId.ifBlank { "COTTAGE_DAY" },
      checkInStreak = checkInStreak.toInt().coerceAtLeast(0),
      lastCheckInEpochDay = lastCheckInEpochDay.toInt().coerceAtLeast(0),
      createdAtMillis = createdMillis,
      updatedAtMillis = updatedMillis,
      sitterUntilMillis = sitterUntilMillis.coerceAtLeast(0L),
      sitterHiresToday = sitterHiresToday.toInt().coerceAtLeast(0),
      sitterHireEpochDay = sitterHireEpochDay.toInt().coerceAtLeast(0),
    )
  }

  fun toCreateMap(): Map<String, Any> = mapOf(
    "userId" to userId,
    "name" to name.trim().take(20).ifBlank { "Mochi" },
    "species" to PetSpecies.fromNameOrDefault(species).name,
    "speciesPalette" to SpeciesPalette.fromNameOrDefault(speciesPalette).name,
    "stage" to EvolutionStage.fromNameOrDefault(stage).name,
    "xp" to xp.coerceIn(0L, 1_000_000L),
    "coins" to coins.coerceIn(0L, 1_000_000L),
    "hunger" to hunger.coerceIn(0L, 100L),
    "hygiene" to hygiene.coerceIn(0L, 100L),
    "energy" to energy.coerceIn(0L, 100L),
    "happiness" to happiness.coerceIn(0L, 100L),
    "health" to health.coerceIn(0L, 100L),
    "education" to education.coerceIn(0L, 100L),
    "music" to music.coerceIn(0L, 100L),
    "sleeping" to sleeping,
    "poopPresent" to (poopCount > 0L || poopPresent),
    "poopCount" to (if (poopCount <= 0L && poopPresent) 1L else poopCount.coerceIn(0L, PetSnapshot.MAX_POOP_COUNT.toLong())),
    "poopCreatedAtMillis" to poopCreatedAtMillis.coerceAtLeast(0L),
    "lastPoopAtMillis" to lastPoopAtMillis.coerceAtLeast(0L),
    "lowHungerSinceMillis" to lowHungerSinceMillis.coerceAtLeast(0L),
    "sick" to sick,
    "sickDosesRemaining" to (if (sick && sickDosesRemaining <= 0L) 1L else sickDosesRemaining.coerceIn(0L, PetSnapshot.MAX_SICK_DOSES.toLong())),
    "equippedAccessoryId" to equippedAccessoryId.take(40),
    "unlockedAccessories" to unlockedAccessories.take(30),
    "equippedThemeId" to equippedThemeId.ifBlank { "COTTAGE_DAY" }.take(40),
    "unlockedThemes" to unlockedThemes.ifEmpty { listOf("COTTAGE_DAY") }.take(10),
    "checkInStreak" to checkInStreak.coerceIn(0L, 10_000L),
    "lastCheckInEpochDay" to lastCheckInEpochDay.coerceIn(0L, 100_000L),
    "sitterUntilMillis" to sitterUntilMillis.coerceAtLeast(0L),
    "sitterHiresToday" to sitterHiresToday.coerceIn(0L, 100L),
    "sitterHireEpochDay" to sitterHireEpochDay.coerceIn(0L, 100_000L),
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
