package com.aistudio.pocketpal.shared

import kotlin.math.max
import kotlin.math.min

enum class SpeciesPalette(
  val displayName: String,
  val bodyHex: Long,
  val shadowHex: Long,
  val bellyHex: Long,
  val cheekHex: Long,
  val accentHex: Long,
) {
  SAGE_MOSS(
    displayName = "Mossy Sprout",
    bodyHex = 0xFFA6C9A2,
    shadowHex = 0xFF7CA579,
    bellyHex = 0xFFF4EFE0,
    cheekHex = 0xFFF39C8D,
    accentHex = 0xFF537E52,
  ),
  BERRY_PEACH(
    displayName = "Peach Mochi",
    bodyHex = 0xFFF7B7A3,
    shadowHex = 0xFFE38E77,
    bellyHex = 0xFFFFF4EC,
    cheekHex = 0xFFE86F68,
    accentHex = 0xFFC75B4B,
  ),
  CREAM_HONEY(
    displayName = "Butter Bun",
    bodyHex = 0xFFF6D98E,
    shadowHex = 0xFFDFB85E,
    bellyHex = 0xFFFFF9E8,
    cheekHex = 0xFFF0917A,
    accentHex = 0xFFB87F2D,
  ),
  LAVENDER_MIST(
    displayName = "Cloud Berry",
    bodyHex = 0xFFC6B7E8,
    shadowHex = 0xFF9F8CCC,
    bellyHex = 0xFFF7F3FF,
    cheekHex = 0xFFF29BB2,
    accentHex = 0xFF6B599C,
  );

  companion object {
    fun fromNameOrDefault(raw: String?): SpeciesPalette =
      entries.firstOrNull { it.name == raw } ?: SAGE_MOSS
  }
}

enum class EvolutionStage(
  val displayName: String,
  val subtitle: String,
  val xpThreshold: Int,
) {
  EGG("Cozy Egg", "Tap or care to keep warm & hatch!", 0),
  BABY("Sproutling", "Curious little pocket buddy", 20),
  TEEN("Hopper", "Playful & full of bounces", 120),
  ADULT("Guardian", "Wise, cozy pixel companion", 320);

  fun nextStage(): EvolutionStage? = when (this) {
    EGG -> BABY
    BABY -> TEEN
    TEEN -> ADULT
    ADULT -> null
  }

  companion object {
    fun fromNameOrDefault(raw: String?): EvolutionStage =
      entries.firstOrNull { it.name == raw } ?: EGG

    fun stageForXp(xp: Int, currentStage: EvolutionStage): EvolutionStage {
      if (currentStage == EGG && xp < BABY.xpThreshold) return EGG
      return when {
        xp >= ADULT.xpThreshold -> ADULT
        xp >= TEEN.xpThreshold -> TEEN
        xp >= BABY.xpThreshold -> BABY
        else -> currentStage
      }
    }
  }
}

enum class PetMood(val label: String, val badgeText: String) {
  SLEEPING("Snoozing", "Zzz"),
  ECSTATIC("Thriving", "Joyful"),
  HAPPY("Cozy", "Happy"),
  CHILL("Calm", "Okay"),
  HUNGRY("Peckish", "Hungry"),
  MESSY("Scruffy", "Needs Bath"),
  TIRED("Sleepy", "Tired"),
}

enum class PetCareAction(val wireName: String, val label: String) {
  FEED("FEED", "Feed"),
  CLEAN("CLEAN", "Clean"),
  PLAY("PLAY", "Play"),
  SLEEP("SLEEP", "Sleep"),
  WAKE("WAKE", "Wake");

  companion object {
    fun fromWire(raw: String?): PetCareAction? =
      entries.firstOrNull { it.wireName == raw }
  }
}

data class AccessoryItem(
  val id: String,
  val name: String,
  val description: String,
  val priceCoins: Int,
  val previewColorHex: Long,
)

object AccessoryCatalog {
  val items: List<AccessoryItem> = listOf(
    AccessoryItem(
      id = "sprout_clip",
      name = "Leaf Sprout",
      description = "A lucky little twin-leaf clip.",
      priceCoins = 25,
      previewColorHex = 0xFF5CA86A,
    ),
    AccessoryItem(
      id = "tiny_beret",
      name = "Berry Beret",
      description = "Warm felt artist hat in cozy coral.",
      priceCoins = 45,
      previewColorHex = 0xFFE06D53,
    ),
    AccessoryItem(
      id = "cozy_scarf",
      name = "Knit Scarf",
      description = "Soft striped scarf for chilly naps.",
      priceCoins = 60,
      previewColorHex = 0xFFD9823B,
    ),
    AccessoryItem(
      id = "star_glasses",
      name = "Pixel Shades",
      description = "Cool retro frames for arcade days.",
      priceCoins = 80,
      previewColorHex = 0xFF3E4A61,
    ),
    AccessoryItem(
      id = "retro_headphones",
      name = "Chiptune Cans",
      description = "Lo-fi pixel headphones for chill beats.",
      priceCoins = 110,
      previewColorHex = 0xFF5C7AEA,
    ),
    AccessoryItem(
      id = "golden_crown",
      name = "Pocket Crown",
      description = "Shiny pixel crown for top companions.",
      priceCoins = 160,
      previewColorHex = 0xFFF2B705,
    ),
  )

  fun findById(id: String): AccessoryItem? = items.firstOrNull { it.id == id }
}

data class RoomTheme(
  val id: String,
  val name: String,
  val description: String,
  val priceCoins: Int,
  val lcdBgHex: Long,
  val lcdFloorHex: Long,
  val lcdAccentHex: Long,
)

object RoomThemeCatalog {
  val themes: List<RoomTheme> = listOf(
    RoomTheme(
      id = "COTTAGE_DAY",
      name = "Sage LCD",
      description = "Classic sunlit cottage handheld screen.",
      priceCoins = 0,
      lcdBgHex = 0xFFDCE7CC,
      lcdFloorHex = 0xFFB8C9A3,
      lcdAccentHex = 0xFF8AA176,
    ),
    RoomTheme(
      id = "PASTEL_MEADOW",
      name = "Sky Picnic",
      description = "Breezy morning sky over clover grass.",
      priceCoins = 50,
      lcdBgHex = 0xFFD6EEF8,
      lcdFloorHex = 0xFFAAD8A8,
      lcdAccentHex = 0xFF77B47C,
    ),
    RoomTheme(
      id = "SAKURA_NOOK",
      name = "Blossom Tea",
      description = "Warm petal-pink tatami study.",
      priceCoins = 85,
      lcdBgHex = 0xFFFBE3E8,
      lcdFloorHex = 0xFFEBC0B0,
      lcdAccentHex = 0xFFD38D8D,
    ),
    RoomTheme(
      id = "STARLIGHT_LOFT",
      name = "Starlight Loft",
      description = "Cozy midnight indigo window & amber lamp.",
      priceCoins = 120,
      lcdBgHex = 0xFF282B42,
      lcdFloorHex = 0xFF3A3E5B,
      lcdAccentHex = 0xFFF0C66E,
    ),
  )

  fun findById(id: String): RoomTheme =
    themes.firstOrNull { it.id == id } ?: themes.first()
}

data class PetSnapshot(
  val name: String = "Mochi",
  val speciesPalette: SpeciesPalette = SpeciesPalette.SAGE_MOSS,
  val stage: EvolutionStage = EvolutionStage.EGG,
  val xp: Int = 0,
  val coins: Int = 50,
  val hunger: Int = 85,
  val hygiene: Int = 90,
  val energy: Int = 85,
  val happiness: Int = 85,
  val sleeping: Boolean = false,
  val equippedAccessoryId: String = "",
  val equippedThemeId: String = "COTTAGE_DAY",
  val checkInStreak: Int = 0,
  val lastCheckInEpochDay: Int = 0,
  val updatedAtMillis: Long = 0L,
) {
  val mood: PetMood
    get() = when {
      sleeping -> PetMood.SLEEPING
      hunger < 30 -> PetMood.HUNGRY
      hygiene < 30 -> PetMood.MESSY
      energy < 25 -> PetMood.TIRED
      hunger >= 75 && hygiene >= 75 && energy >= 70 && happiness >= 80 -> PetMood.ECSTATIC
      (hunger + hygiene + energy + happiness) / 4 >= 55 -> PetMood.HAPPY
      else -> PetMood.CHILL
    }

  val nextStageXpProgress: Float
    get() {
      val next = stage.nextStage() ?: return 1f
      val start = stage.xpThreshold
      val span = (next.xpThreshold - start).coerceAtLeast(1)
      return ((xp - start).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }
}

data class CareActionOutcome(
  val updated: PetSnapshot,
  val xpGained: Int,
  val coinsGained: Int,
  val evolvedTo: EvolutionStage?,
  val logTitle: String,
)

object StatDecayEngine {
  /**
   * Applies gentle, cozy time-based stat decay (or energy regeneration while sleeping)
   * using elapsed minutes since the pet was last updated.
   */
  fun applyElapsedDecay(snapshot: PetSnapshot, nowMillis: Long): PetSnapshot {
    if (snapshot.updatedAtMillis <= 0L || nowMillis <= snapshot.updatedAtMillis) {
      return snapshot
    }
    val elapsedMinutes = ((nowMillis - snapshot.updatedAtMillis) / 60_000L).toInt()
    if (elapsedMinutes < 5) return snapshot

    // Capped so returning after several days feels gentle rather than punishing
    val effectiveHours = min(elapsedMinutes / 60f, 24f)
    if (snapshot.stage == EvolutionStage.EGG) {
      return snapshot.copy(updatedAtMillis = nowMillis)
    }

    val hungerDrop = (effectiveHours * 3.5f).toInt()
    val hygieneDrop = (effectiveHours * 2.5f).toInt()
    val happinessDrop = (effectiveHours * 2.5f).toInt()
    val newEnergy = if (snapshot.sleeping) {
      min(100, snapshot.energy + (effectiveHours * 18f).toInt())
    } else {
      max(10, snapshot.energy - (effectiveHours * 3f).toInt())
    }

    return snapshot.copy(
      hunger = max(10, snapshot.hunger - hungerDrop),
      hygiene = max(10, snapshot.hygiene - hygieneDrop),
      energy = newEnergy,
      happiness = max(15, snapshot.happiness - happinessDrop),
      sleeping = if (snapshot.sleeping && newEnergy >= 100) false else snapshot.sleeping,
      updatedAtMillis = nowMillis,
    )
  }

  fun applyCareAction(
    snapshot: PetSnapshot,
    action: PetCareAction,
    nowMillis: Long,
  ): CareActionOutcome {
    val base = applyElapsedDecay(snapshot, nowMillis)
    var xpDelta = 0
    var coinDelta = 0
    var next = base
    var title = ""

    when (action) {
      PetCareAction.FEED -> {
        xpDelta = if (base.stage == EvolutionStage.EGG) 10 else 14
        coinDelta = 5
        next = base.copy(
          hunger = min(100, base.hunger + 26),
          happiness = min(100, base.happiness + 8),
          sleeping = false,
        )
        title = if (base.stage == EvolutionStage.EGG) {
          "Warmed ${base.name}'s egg gently"
        } else {
          "Fed ${base.name} a warm berry biscuit"
        }
      }

      PetCareAction.CLEAN -> {
        xpDelta = 12
        coinDelta = 5
        next = base.copy(
          hygiene = min(100, base.hygiene + 32),
          happiness = min(100, base.happiness + 6),
          sleeping = false,
        )
        title = "Brushed & bubbled ${base.name} clean"
      }

      PetCareAction.PLAY -> {
        xpDelta = if (base.stage == EvolutionStage.EGG) 10 else 18
        coinDelta = 8
        val energyCost = if (base.stage == EvolutionStage.EGG) 0 else 8
        next = base.copy(
          happiness = min(100, base.happiness + 24),
          energy = max(0, base.energy - energyCost),
          hunger = max(0, base.hunger - 4),
          sleeping = false,
        )
        title = if (base.stage == EvolutionStage.EGG) {
          "Rocked ${base.name}'s egg playfully"
        } else {
          "Played cozy bounce with ${base.name}"
        }
      }

      PetCareAction.SLEEP -> {
        xpDelta = 8
        coinDelta = 4
        next = base.copy(
          sleeping = true,
          energy = min(100, base.energy + 25),
        )
        title = "${base.name} tucked in for a cozy nap"
      }

      PetCareAction.WAKE -> {
        xpDelta = 6
        coinDelta = 2
        next = base.copy(
          sleeping = false,
          energy = min(100, base.energy + 15),
          happiness = min(100, base.happiness + 8),
        )
        title = "${base.name} woke up refreshed!"
      }
    }

    val newXp = (next.xp + xpDelta).coerceAtMost(1_000_000)
    val newCoins = (next.coins + coinDelta).coerceAtMost(1_000_000)
    val nextStage = EvolutionStage.stageForXp(newXp, next.stage)
    val evolvedTo = if (nextStage != next.stage) nextStage else null

    val finalSnapshot = next.copy(
      xp = newXp,
      coins = newCoins,
      stage = nextStage,
      updatedAtMillis = nowMillis,
    )

    return CareActionOutcome(
      updated = finalSnapshot,
      xpGained = xpDelta,
      coinsGained = coinDelta,
      evolvedTo = evolvedTo,
      logTitle = title,
    )
  }
}
