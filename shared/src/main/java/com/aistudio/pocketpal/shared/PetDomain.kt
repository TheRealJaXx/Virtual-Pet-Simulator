package com.aistudio.pocketpal.shared

import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

enum class PetSpecies(
  val displayName: String,
  val defaultPalette: SpeciesPalette,
) {
  DOG("Dog", SpeciesPalette.CREAM_HONEY),
  CAT("Cat", SpeciesPalette.BERRY_PEACH),
  FISH("Fish", SpeciesPalette.SAGE_MOSS),
  MOUSE("Mouse", SpeciesPalette.LAVENDER_MIST),
  TURTLE("Turtle", SpeciesPalette.SAGE_MOSS),
  BIRD("Bird", SpeciesPalette.CREAM_HONEY),
  RABBIT("Rabbit", SpeciesPalette.BERRY_PEACH),
  ALIEN("Alien", SpeciesPalette.SAGE_MOSS),
  HAMSTER("Hamster", SpeciesPalette.CREAM_HONEY),
  FERRET("Ferret", SpeciesPalette.CREAM_HONEY),
  HEDGEHOG("Hedgehog", SpeciesPalette.SAGE_MOSS),
  DINOSAUR("Dinosaur", SpeciesPalette.SAGE_MOSS),
  UNICORN("Unicorn", SpeciesPalette.LAVENDER_MIST),
  PENGUIN("Penguin", SpeciesPalette.LAVENDER_MIST),
  FOX("Fox", SpeciesPalette.BERRY_PEACH),
  FROG("Frog", SpeciesPalette.SAGE_MOSS);

  companion object {
    /**
     * Active adoptable/visible species for the current build (Dog-only while rebuilding sprites in Kotlin).
     */
    val availableEntries: List<PetSpecies> = listOf(DOG)

    fun fromNameOrDefault(raw: String?): PetSpecies = DOG
  }
}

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
  val ageThresholdDays: Int,
) {
  EGG("Cozy Egg", "Warm your egg to hatch!", 0),
  BABY("Baby", "Curious pocket buddy", 0),
  TEEN("Teen", "Playful & lively companion", 7),
  ADULT("Adult", "Wise cozy companion", 11);

  fun nextStage(): EvolutionStage? = when (this) {
    EGG -> BABY
    BABY -> TEEN
    TEEN -> ADULT
    ADULT -> null
  }

  companion object {
    const val TEEN_AGE_DAYS = 7
    const val ADULT_AGE_DAYS = 11

    fun fromNameOrDefault(raw: String?): EvolutionStage =
      entries.firstOrNull { it.name == raw } ?: EGG

    fun stageForAge(ageDays: Int, currentStage: EvolutionStage): EvolutionStage {
      if (currentStage == EGG) return EGG
      val ageBased = when {
        ageDays >= ADULT_AGE_DAYS -> ADULT
        ageDays >= TEEN_AGE_DAYS -> TEEN
        else -> BABY
      }
      return if (ageBased.ordinal > currentStage.ordinal) ageBased else currentStage
    }
  }
}

enum class TamagotchiSelection(val label: String) {
  FEEDING("Feeding"),
  LIGHT("Light"),
  PLAYING("Playing"),
  EDUCATION("Education"),
  MUSIC("Music"),
  HEALTH("Health"),
  CLEANUP("Cleanup"),
  STATS("Stats"),
  SHOP("Shop"),
  SITTER("Sitter");

  companion object {
    val topSlots: List<TamagotchiSelection?> = listOf(FEEDING, LIGHT, PLAYING, EDUCATION, MUSIC)
    val bottomSlots: List<TamagotchiSelection?> = listOf(HEALTH, CLEANUP, STATS, SHOP, SITTER)
    val orderedUsable: List<TamagotchiSelection> = (topSlots + bottomSlots).filterNotNull()
  }
}

enum class FoodCategory(val label: String) {
  SNACKS("Snacks"),
  DRINKS("Drinks"),
}

data class FoodItem(
  val id: String,
  val name: String,
  val category: FoodCategory,
  val hungerGain: Int,
  val happinessGain: Int,
  val energyGain: Int = 0,
  val healthGain: Int = 0,
  val priceCoins: Int = 0,
  val previewColorHex: Long,
)

object FoodCatalog {
  val items: List<FoodItem> = listOf(
    FoodItem(
      id = "plain_cracker",
      name = "Cracker",
      category = FoodCategory.SNACKS,
      hungerGain = BalanceConfig.FOOD_HUNGER_PLAIN_CRACKER,
      happinessGain = 2,
      priceCoins = 0,
      previewColorHex = 0xFFE6C999,
    ),
    FoodItem(
      id = "chicken",
      name = "Chicken",
      category = FoodCategory.SNACKS,
      hungerGain = BalanceConfig.FOOD_HUNGER_CHICKEN,
      happinessGain = 10,
      energyGain = 4,
      priceCoins = 3,
      previewColorHex = 0xFFD9823B,
    ),
    FoodItem(
      id = "rice_ball",
      name = "Rice Ball",
      category = FoodCategory.SNACKS,
      hungerGain = BalanceConfig.FOOD_HUNGER_RICE_BALL,
      happinessGain = 6,
      energyGain = 4,
      priceCoins = 3,
      previewColorHex = 0xFFF5F1E6,
    ),
    FoodItem(
      id = "berry_tart",
      name = "Berry Tart",
      category = FoodCategory.SNACKS,
      hungerGain = BalanceConfig.FOOD_HUNGER_BERRY_TART,
      happinessGain = 16,
      priceCoins = 6,
      previewColorHex = 0xFFE06D53,
    ),
    FoodItem(
      id = "plain_water",
      name = "Water",
      category = FoodCategory.DRINKS,
      hungerGain = BalanceConfig.FOOD_HUNGER_PLAIN_WATER,
      happinessGain = 2,
      energyGain = 4,
      priceCoins = 0,
      previewColorHex = 0xFF9AD9F5,
    ),
    FoodItem(
      id = "warm_milk",
      name = "Warm Milk",
      category = FoodCategory.DRINKS,
      hungerGain = BalanceConfig.FOOD_HUNGER_WARM_MILK,
      happinessGain = 8,
      energyGain = 14,
      priceCoins = 3,
      previewColorHex = 0xFFFFFBF2,
    ),
    FoodItem(
      id = "berry_juice",
      name = "Berry Juice",
      category = FoodCategory.DRINKS,
      hungerGain = BalanceConfig.FOOD_HUNGER_BERRY_JUICE,
      happinessGain = 18,
      energyGain = 6,
      priceCoins = 5,
      previewColorHex = 0xFFE85D75,
    ),
    FoodItem(
      id = "herbal_tea",
      name = "Herbal Tea",
      category = FoodCategory.DRINKS,
      hungerGain = BalanceConfig.FOOD_HUNGER_HERBAL_TEA,
      happinessGain = 8,
      energyGain = 10,
      healthGain = 14,
      priceCoins = 5,
      previewColorHex = 0xFF66A87A,
    ),
  )

  fun forCategory(category: FoodCategory): List<FoodItem> =
    items.filter { it.category == category }

  fun findById(id: String): FoodItem? = items.firstOrNull { it.id == id }
}

enum class PetMood(val label: String, val badgeText: String) {
  SLEEPING("Snoozing", "Zzz"),
  UNWELL("Sick!", "Needs Meds"),
  MESSY("Poop Mess", "Needs Clean"),
  HUNGRY("Peckish", "Hungry"),
  TIRED("Sleepy", "Tired"),
  ECSTATIC("Thriving", "Joyful"),
  HAPPY("Cozy", "Happy"),
  CHILL("Calm", "Okay"),
}

enum class PetCareAction(val wireName: String, val label: String) {
  FEED("FEED", "Feed"),
  CLEAN("CLEAN", "Cleanup"),
  PLAY("PLAY", "Play"),
  EDUCATION("EDUCATION", "Study"),
  MUSIC("MUSIC", "Music"),
  HEALTH("HEALTH", "Health"),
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
    AccessoryItem(
      id = "flower_bow",
      name = "Daisy Bow",
      description = "Crisp petal bow with a sunny center.",
      priceCoins = EconomyConfig.ACC_PRICE_FLOWER_BOW,
      previewColorHex = 0xFFF48FB1,
    ),
    AccessoryItem(
      id = "wizard_hat",
      name = "Star Wizard",
      description = "Pointed indigo hat stitched with gold stars.",
      priceCoins = EconomyConfig.ACC_PRICE_WIZARD_HAT,
      previewColorHex = 0xFF5C4DB1,
    ),
    AccessoryItem(
      id = "angel_halo",
      name = "Cloud Halo",
      description = "Warm floating ring of golden pixel light.",
      priceCoins = EconomyConfig.ACC_PRICE_ANGEL_HALO,
      previewColorHex = 0xFFFFE066,
    ),
    AccessoryItem(
      id = "royal_cape",
      name = "Royal Cape",
      description = "Plush crimson mantle with a gold clasp.",
      priceCoins = EconomyConfig.ACC_PRICE_ROYAL_CAPE,
      previewColorHex = 0xFFB71C1C,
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
      name = "Classic Olive LCD",
      description = "Authentic monochrome handheld dot-matrix screen.",
      priceCoins = 0,
      lcdBgHex = 0xFFC7D3B4,
      lcdFloorHex = 0xFFAEBC9A,
      lcdAccentHex = 0xFF1D2418,
    ),
    RoomTheme(
      id = "PASTEL_MEADOW",
      name = "Pocket Gray",
      description = "Crisp silver-gray monochrome LCD finish.",
      priceCoins = 50,
      lcdBgHex = 0xFFD9DCD5,
      lcdFloorHex = 0xFFBFC4BA,
      lcdAccentHex = 0xFF1E201C,
    ),
    RoomTheme(
      id = "SAKURA_NOOK",
      name = "Warm Paper",
      description = "High-contrast warm parchment mono LCD.",
      priceCoins = 85,
      lcdBgHex = 0xFFE5E0D3,
      lcdFloorHex = 0xFFCBC4B4,
      lcdAccentHex = 0xFF231F19,
    ),
    RoomTheme(
      id = "STARLIGHT_LOFT",
      name = "Night Inverted",
      description = "Dark backlit monochrome slate screen.",
      priceCoins = 120,
      lcdBgHex = 0xFF1D221B,
      lcdFloorHex = 0xFF2A3127,
      lcdAccentHex = 0xFFC7D3B4,
    ),
    RoomTheme(
      id = "LANTERN_GARDEN",
      name = "Moss LCD",
      description = "Deep retro sage-green monochrome backlight.",
      priceCoins = EconomyConfig.THEME_PRICE_LANTERN_GARDEN,
      lcdBgHex = 0xFF9EB08E,
      lcdFloorHex = 0xFF839673,
      lcdAccentHex = 0xFF172013,
    ),
    RoomTheme(
      id = "CLOUD_SANCTUARY",
      name = "Pearl Mono",
      description = "Bright alabaster monochrome pocket display.",
      priceCoins = EconomyConfig.THEME_PRICE_CLOUD_SANCTUARY,
      lcdBgHex = 0xFFEAECE7,
      lcdFloorHex = 0xFFCFD3CB,
      lcdAccentHex = 0xFF171915,
    ),
  )

  fun findById(id: String): RoomTheme =
    themes.firstOrNull { it.id == id } ?: themes.first()
}

data class PetSnapshot(
  val name: String = "Mochi",
  val species: PetSpecies = PetSpecies.DOG,
  val speciesPalette: SpeciesPalette = SpeciesPalette.SAGE_MOSS,
  val stage: EvolutionStage = EvolutionStage.EGG,
  val xp: Int = 0,
  val coins: Int = 50,
  val hunger: Int = 75,
  val hygiene: Int = 90,
  val energy: Int = 85,
  val happiness: Int = 85,
  val health: Int = 95,
  val education: Int = 50,
  val music: Int = 50,
  val sleeping: Boolean = false,
  val poopCount: Int = 0,
  val poopCreatedAtMillis: Long = 0L,
  val lastPoopAtMillis: Long = 0L,
  val lowHungerSinceMillis: Long = 0L,
  val sick: Boolean = false,
  val sickDosesRemaining: Int = 0,
  val equippedAccessoryId: String = "",
  val equippedThemeId: String = "COTTAGE_DAY",
  val checkInStreak: Int = 0,
  val lastCheckInEpochDay: Int = 0,
  val createdAtMillis: Long = 0L,
  val updatedAtMillis: Long = 0L,
  val unconsumedHungerMs: Long = 0L,
  val unconsumedHygieneMs: Long = 0L,
  val unconsumedHappinessMs: Long = 0L,
  val unconsumedEnergyMs: Long = 0L,
  val sitterUntilMillis: Long = 0L,
  val sitterHiresToday: Int = 0,
  val sitterHireEpochDay: Int = 0,
) {
  /** Derived backward-compatibility flag for Wear & legacy callers. */
  val poopPresent: Boolean
    get() = poopCount > 0

  fun isSitterActive(nowMillis: Long): Boolean = sitterUntilMillis > nowMillis

  fun sitterRemainingMillis(nowMillis: Long): Long =
    (sitterUntilMillis - nowMillis).coerceAtLeast(0L)

  fun sitterHiresUsedToday(todayEpochDay: Int): Int =
    if (sitterHireEpochDay == todayEpochDay) sitterHiresToday.coerceAtLeast(0) else 0

  fun canHireSitterToday(nowMillis: Long, todayEpochDay: Int): Boolean =
    stage != EvolutionStage.EGG &&
      !isSitterActive(nowMillis) &&
      sitterHiresUsedToday(todayEpochDay) < SITTER_MAX_HIRES_PER_DAY

  val mood: PetMood
    get() = when {
      sleeping -> PetMood.SLEEPING
      sick || health < 35 -> PetMood.UNWELL
      poopPresent || hygiene < 35 -> PetMood.MESSY
      hunger < 40 -> PetMood.HUNGRY
      energy < 25 -> PetMood.TIRED
      hunger >= 75 && hygiene >= 75 && energy >= 70 && happiness >= 80 && health >= 70 -> PetMood.ECSTATIC
      (hunger + hygiene + energy + happiness) / 4 >= 55 -> PetMood.HAPPY
      else -> PetMood.CHILL
    }

  fun ageDays(nowMillis: Long = System.currentTimeMillis()): Int {
    if (createdAtMillis <= 0L || nowMillis <= createdAtMillis) return 0
    return ((nowMillis - createdAtMillis) / MILLIS_PER_DAY).toInt().coerceAtLeast(0)
  }

  fun ageYears(nowMillis: Long = System.currentTimeMillis()): Int = ageDays(nowMillis)

  fun needRefusalReason(
    selection: TamagotchiSelection,
    activeRequest: PetRequest? = null,
    nowMillis: Long = 0L,
  ): String? {
    if (stage == EvolutionStage.EGG &&
      selection != TamagotchiSelection.SHOP &&
      selection != TamagotchiSelection.STATS
    ) {
      return "$name is still hatching!"
    }
    if (sleeping &&
      selection != TamagotchiSelection.LIGHT &&
      selection != TamagotchiSelection.SHOP &&
      selection != TamagotchiSelection.STATS &&
      selection != TamagotchiSelection.SITTER
    ) {
      return "$name is sleeping!"
    }
    val liveRequest = activeRequest?.takeIf { nowMillis <= 0L || it.isActive(nowMillis) }
    return when (selection) {
      TamagotchiSelection.FEEDING -> when {
        liveRequest?.kind == PetRequestKind.FOOD -> null
        hunger >= 90 -> "$name isn't hungry!"
        else -> null
      }
      TamagotchiSelection.CLEANUP -> if (!poopPresent) "No poop to clean!" else null
      TamagotchiSelection.HEALTH -> if (!sick) "$name isn't sick!" else null
      TamagotchiSelection.EDUCATION -> when {
        liveRequest?.kind == PetRequestKind.EDUCATION -> null
        education >= 95 -> "$name studied enough!"
        else -> null
      }
      TamagotchiSelection.MUSIC -> when {
        liveRequest?.kind == PetRequestKind.MUSIC -> null
        music >= 95 -> "$name had enough music!"
        else -> null
      }
      TamagotchiSelection.LIGHT,
      TamagotchiSelection.PLAYING,
      TamagotchiSelection.SHOP,
      TamagotchiSelection.STATS,
      TamagotchiSelection.SITTER -> null
    }
  }

  companion object {
    const val MAX_PET_SLOTS = 3
    val PET_SLOT_IDS: List<String> = listOf("primary", "slot_2", "slot_3")
    const val MILLIS_PER_DAY = BalanceConfig.MILLIS_PER_DAY
    const val MAX_DECAY_ELAPSED_MILLIS = BalanceConfig.MAX_DECAY_ELAPSED_MILLIS
    const val MAX_POOP_COUNT = BalanceConfig.MAX_POOP_COUNT
    const val POOP_SICK_DELAY_MILLIS = BalanceConfig.POOP_SICK_DELAY_MILLIS
    const val LOW_HUNGER_SICK_DELAY_MILLIS = BalanceConfig.LOW_HUNGER_SICK_DELAY_MILLIS
    const val MAX_SICK_DOSES = BalanceConfig.MAX_SICK_DOSES
    const val EGG_WAIT_MILLIS = BalanceConfig.EGG_WAIT_MILLIS
    const val EGG_HATCH_ANIM_MILLIS = BalanceConfig.EGG_HATCH_ANIM_MILLIS
    const val EGG_EXPLOSION_MILLIS = BalanceConfig.EGG_EXPLOSION_MILLIS
    const val EGG_TOTAL_HATCH_MILLIS = EGG_WAIT_MILLIS + EGG_HATCH_ANIM_MILLIS + EGG_EXPLOSION_MILLIS
    const val SITTER_DURATION_MILLIS = BalanceConfig.SITTER_DURATION_MILLIS
    const val SITTER_COST_COINS = BalanceConfig.SITTER_COST_COINS
    const val SITTER_MAX_HIRES_PER_DAY = BalanceConfig.SITTER_MAX_HIRES_PER_DAY
    const val SITTER_REMINDER_BEFORE_EXPIRY_MILLIS = BalanceConfig.SITTER_REMINDER_BEFORE_EXPIRY_MILLIS
  }
}

data class CareActionOutcome(
  val updated: PetSnapshot,
  val coinsGained: Int,
  val evolvedTo: EvolutionStage?,
  val logTitle: String,
)

object StatDecayEngine {
  private data class StatAdvance(
    val nextValue: Int,
    val leftoverMs: Long,
  )

  private fun advanceDropStat(
    currentValue: Int,
    ratePerHour: Double,
    rawElapsedMs: Long,
    unconsumedMs: Long,
    minVal: Int,
  ): StatAdvance {
    if (ratePerHour <= 0.0 || currentValue <= minVal) {
      return StatAdvance(nextValue = currentValue.coerceAtLeast(minVal), leftoverMs = 0L)
    }
    val totalElapsedMs = min(
      (rawElapsedMs + unconsumedMs).coerceAtLeast(0L),
      PetSnapshot.MAX_DECAY_ELAPSED_MILLIS,
    )
    val floatDrop = (totalElapsedMs / 3_600_000.0) * ratePerHour
    val wholeDrop = floor(floatDrop + 1e-9).toInt().coerceAtLeast(0)
    val appliedDrop = min(wholeDrop, (currentValue - minVal).coerceAtLeast(0))
    val nextValue = max(minVal, currentValue - appliedDrop)
    val consumedMs = when {
      nextValue <= minVal -> totalElapsedMs
      appliedDrop > 0 -> (appliedDrop / ratePerHour * 3_600_000.0).roundToLong().coerceIn(0L, totalElapsedMs)
      else -> 0L
    }
    return StatAdvance(
      nextValue = nextValue,
      leftoverMs = (totalElapsedMs - consumedMs).coerceAtLeast(0L),
    )
  }

  private fun advanceGainStat(
    currentValue: Int,
    ratePerHour: Double,
    rawElapsedMs: Long,
    unconsumedMs: Long,
    maxVal: Int,
  ): StatAdvance {
    if (ratePerHour <= 0.0 || currentValue >= maxVal) {
      return StatAdvance(nextValue = currentValue.coerceAtMost(maxVal), leftoverMs = 0L)
    }
    val totalElapsedMs = min(
      (rawElapsedMs + unconsumedMs).coerceAtLeast(0L),
      PetSnapshot.MAX_DECAY_ELAPSED_MILLIS,
    )
    val floatGain = (totalElapsedMs / 3_600_000.0) * ratePerHour
    val wholeGain = floor(floatGain + 1e-9).toInt().coerceAtLeast(0)
    val appliedGain = min(wholeGain, (maxVal - currentValue).coerceAtLeast(0))
    val nextValue = min(maxVal, currentValue + appliedGain)
    val consumedMs = when {
      nextValue >= maxVal -> totalElapsedMs
      appliedGain > 0 -> (appliedGain / ratePerHour * 3_600_000.0).roundToLong().coerceIn(0L, totalElapsedMs)
      else -> 0L
    }
    return StatAdvance(
      nextValue = nextValue,
      leftoverMs = (totalElapsedMs - consumedMs).coerceAtLeast(0L),
    )
  }

  /**
   * Applies elapsed stat decay without losing fractional decay on frequent interactions,
   * splits any active Pet Sitter window at sitterUntilMillis, applies 1-year-per-day
   * aging/evolution, multi-poop spawning (5–7h awake, max 4), hygiene capping, and
   * sickness severity escalation (1..3 doses).
   */
  fun applyElapsedDecay(
    snapshot: PetSnapshot,
    nowMillis: Long,
    lastActiveAtMillis: Long = 0L,
  ): PetSnapshot {
    val ageDays = snapshot.ageDays(nowMillis)
    val agedStage = EvolutionStage.stageForAge(ageDays, snapshot.stage)
    if (agedStage == EvolutionStage.EGG) {
      return snapshot
    }

    val updatedAt = snapshot.updatedAtMillis
    val rawStart = if (updatedAt > 0L && nowMillis > updatedAt) updatedAt else nowMillis

    // Split the elapsed window at sitterUntilMillis when a sitter covers part or all of it.
    if (snapshot.sitterUntilMillis > rawStart) {
      val coveredEnd = min(nowMillis, snapshot.sitterUntilMillis)
      val coveredMs = (coveredEnd - rawStart).coerceAtLeast(0L)
      val energyAdv = if (snapshot.sleeping && coveredMs > 0L) {
        advanceGainStat(
          currentValue = snapshot.energy,
          ratePerHour = BalanceConfig.SLEEP_ENERGY_RECOVERY_PER_HOUR,
          rawElapsedMs = coveredMs,
          unconsumedMs = snapshot.unconsumedEnergyMs,
          maxVal = 100,
        )
      } else {
        StatAdvance(nextValue = snapshot.energy, leftoverMs = snapshot.unconsumedEnergyMs)
      }
      val poopAnchor = snapshot.lastPoopAtMillis.takeIf { it > 0L }
        ?: snapshot.createdAtMillis.takeIf { it > 0L }
        ?: rawStart
      val advancedLastPoopAt = if (coveredMs > 0L) poopAnchor + coveredMs else snapshot.lastPoopAtMillis
      val advancedLowHungerSince = if (snapshot.lowHungerSinceMillis > 0L && coveredMs > 0L) {
        snapshot.lowHungerSinceMillis + coveredMs
      } else {
        snapshot.lowHungerSinceMillis
      }
      val coveredSnapshot = snapshot.copy(
        stage = EvolutionStage.stageForAge(snapshot.ageDays(coveredEnd), snapshot.stage),
        energy = energyAdv.nextValue,
        poopCount = 0,
        poopCreatedAtMillis = 0L,
        lastPoopAtMillis = advancedLastPoopAt,
        lowHungerSinceMillis = advancedLowHungerSince,
        updatedAtMillis = if (coveredMs > 0L) coveredEnd else snapshot.updatedAtMillis,
        unconsumedEnergyMs = energyAdv.leftoverMs,
      )
      if (coveredEnd >= nowMillis) {
        return coveredSnapshot.copy(stage = agedStage)
      }
      val uncoveredLastActive = if (lastActiveAtMillis > 0L) {
        max(lastActiveAtMillis, coveredEnd)
      } else {
        0L
      }
      return applyUncoveredDecay(
        snapshot = coveredSnapshot,
        nowMillis = nowMillis,
        lastActiveAtMillis = uncoveredLastActive,
        agedStage = agedStage,
      )
    }

    return applyUncoveredDecay(
      snapshot = snapshot,
      nowMillis = nowMillis,
      lastActiveAtMillis = lastActiveAtMillis,
      agedStage = agedStage,
    )
  }

  private fun applyUncoveredDecay(
    snapshot: PetSnapshot,
    nowMillis: Long,
    lastActiveAtMillis: Long,
    agedStage: EvolutionStage,
  ): PetSnapshot {
    val updatedAt = snapshot.updatedAtMillis
    val rawElapsedMs = if (updatedAt > 0L && nowMillis > updatedAt) {
      (nowMillis - updatedAt).coerceAtLeast(0L)
    } else {
      0L
    }
    val effectiveHours = min(rawElapsedMs / BalanceConfig.MILLIS_PER_HOUR.toDouble(), 24.0).toFloat()

    val awakeHungerRate = hungerDecayPerHourForStage(snapshot.stage).toDouble()
    val hungerPerHour = if (snapshot.sleeping) {
      awakeHungerRate * BalanceConfig.SLEEP_HUNGER_DECAY_MULTIPLIER
    } else {
      awakeHungerRate
    }
    val hungerAdv = advanceDropStat(
      currentValue = snapshot.hunger,
      ratePerHour = hungerPerHour,
      rawElapsedMs = rawElapsedMs,
      unconsumedMs = snapshot.unconsumedHungerMs,
      minVal = 0,
    )
    val hygieneAdv = advanceDropStat(
      currentValue = snapshot.hygiene,
      ratePerHour = BalanceConfig.HYGIENE_DECAY_PER_HOUR,
      rawElapsedMs = rawElapsedMs,
      unconsumedMs = snapshot.unconsumedHygieneMs,
      minVal = BalanceConfig.MIN_HYGIENE,
    )
    val happinessAdv = advanceDropStat(
      currentValue = snapshot.happiness,
      ratePerHour = BalanceConfig.HAPPINESS_DECAY_PER_HOUR,
      rawElapsedMs = rawElapsedMs,
      unconsumedMs = snapshot.unconsumedHappinessMs,
      minVal = BalanceConfig.MIN_HAPPINESS,
    )
    val energyAdv = if (snapshot.sleeping) {
      advanceGainStat(
        currentValue = snapshot.energy,
        ratePerHour = BalanceConfig.SLEEP_ENERGY_RECOVERY_PER_HOUR,
        rawElapsedMs = rawElapsedMs,
        unconsumedMs = snapshot.unconsumedEnergyMs,
        maxVal = 100,
      )
    } else {
      advanceDropStat(
        currentValue = snapshot.energy,
        ratePerHour = BalanceConfig.ENERGY_DECAY_PER_HOUR,
        rawElapsedMs = rawElapsedMs,
        unconsumedMs = snapshot.unconsumedEnergyMs,
        minVal = BalanceConfig.MIN_ENERGY,
      )
    }

    // Spawn 1 new poop every 5–7 hours of virtual time while awake, up to MAX_POOP_COUNT (4).
    var newPoopCount = snapshot.poopCount.coerceIn(0, BalanceConfig.MAX_POOP_COUNT)
    var newPoopCreatedAt = if (newPoopCount > 0) snapshot.poopCreatedAtMillis else 0L
    var newLastPoopAt = snapshot.lastPoopAtMillis
    if (!snapshot.sleeping && newPoopCount < BalanceConfig.MAX_POOP_COUNT) {
      val jitterSpan = (BalanceConfig.POOP_MAX_INTERVAL_MINUTES - BalanceConfig.POOP_MIN_INTERVAL_MINUTES + 1)
        .coerceAtLeast(1)
      var anchor = snapshot.lastPoopAtMillis.takeIf { it > 0L }
        ?: snapshot.createdAtMillis.takeIf { it > 0L }
        ?: updatedAt.takeIf { it > 0L }
        ?: nowMillis
      while (newPoopCount < BalanceConfig.MAX_POOP_COUNT) {
        val jitterMinutes = ((anchor / BalanceConfig.MILLIS_PER_MINUTE + snapshot.hunger + snapshot.energy) % jitterSpan.toLong())
          .toInt()
          .coerceAtLeast(0)
        val intervalMillis = (BalanceConfig.POOP_MIN_INTERVAL_MINUTES.toLong() + jitterMinutes) *
          BalanceConfig.MILLIS_PER_MINUTE
        if (nowMillis - anchor < intervalMillis) {
          break
        }
        val spawnAt = (anchor + intervalMillis).coerceAtMost(nowMillis)
        newPoopCount++
        if (newPoopCreatedAt <= 0L) {
          newPoopCreatedAt = spawnAt
        }
        anchor = spawnAt
        newLastPoopAt = spawnAt
      }
    }
    if (!snapshot.sleeping && newPoopCount >= BalanceConfig.MAX_POOP_COUNT && nowMillis > newLastPoopAt) {
      newLastPoopAt = nowMillis
    }

    val hygieneCap = maxHygieneForPoopCount(newPoopCount)
    val newHunger = hungerAdv.nextValue
    val newHygiene = min(hygieneAdv.nextValue, hygieneCap)
    val newEnergy = energyAdv.nextValue
    val newHappiness = happinessAdv.nextValue

    // Track hunger < LOW_HUNGER_THRESHOLD duration
    val newLowHungerSince = when {
      newHunger >= BalanceConfig.LOW_HUNGER_THRESHOLD -> 0L
      snapshot.lowHungerSinceMillis > 0L -> snapshot.lowHungerSinceMillis
      snapshot.hunger < BalanceConfig.LOW_HUNGER_THRESHOLD -> updatedAt.takeIf { it > 0L } ?: nowMillis
      updatedAt > 0L && snapshot.hunger > newHunger -> {
        val thresholdPlusOne = BalanceConfig.LOW_HUNGER_THRESHOLD - 1
        val fraction = ((snapshot.hunger - thresholdPlusOne).toFloat() / (snapshot.hunger - newHunger).toFloat()).coerceIn(0f, 1f)
        updatedAt + ((nowMillis - updatedAt) * fraction).toLong()
      }
      else -> nowMillis
    }

    // Poop sickness delay is 90 minutes. When lastActiveAtMillis is provided, count only
    // time the app was in use plus at most 90 minutes of absence so sleeping overnight alone
    // never makes the pet sick. Strict '>' guarantees 0 in-use + 90m capped absence != sick.
    val effectivePoopExposureMs = if (newPoopCount > 0 && newPoopCreatedAt > 0L) {
      if (lastActiveAtMillis > 0L && lastActiveAtMillis < nowMillis) {
        val inUseBeforeAbsence = (lastActiveAtMillis - newPoopCreatedAt).coerceAtLeast(0L)
        val absenceStart = max(newPoopCreatedAt, lastActiveAtMillis)
        val cappedAbsence = (nowMillis - absenceStart)
          .coerceAtLeast(0L)
          .coerceAtMost(BalanceConfig.POOP_SICK_DELAY_MILLIS)
        inUseBeforeAbsence + cappedAbsence
      } else {
        (nowMillis - newPoopCreatedAt).coerceAtLeast(0L)
      }
    } else {
      0L
    }

    val sickFromPoop = newPoopCount > 0 && newPoopCreatedAt > 0L &&
      effectivePoopExposureMs > BalanceConfig.POOP_SICK_DELAY_MILLIS
    val sickFromHunger = newHunger < BalanceConfig.LOW_HUNGER_THRESHOLD && newLowHungerSince > 0L &&
      (nowMillis - newLowHungerSince) >= BalanceConfig.LOW_HUNGER_SICK_DELAY_MILLIS
    val newSick = snapshot.sick || sickFromPoop || sickFromHunger

    val newSickDoses = if (newSick) {
      var earliestOnsetMs = Long.MAX_VALUE
      if (sickFromPoop && newPoopCreatedAt > 0L) {
        earliestOnsetMs = min(earliestOnsetMs, newPoopCreatedAt + BalanceConfig.POOP_SICK_DELAY_MILLIS)
      }
      if (sickFromHunger && newLowHungerSince > 0L) {
        earliestOnsetMs = min(earliestOnsetMs, newLowHungerSince + BalanceConfig.LOW_HUNGER_SICK_DELAY_MILLIS)
      }
      val nowDurationMs = if (earliestOnsetMs != Long.MAX_VALUE) {
        (nowMillis - earliestOnsetMs).coerceAtLeast(0L)
      } else {
        0L
      }
      if (!snapshot.sick) {
        val initialDoses = when {
          nowDurationMs >= BalanceConfig.SICK_DOSE_3_AFTER_MILLIS -> 3
          nowDurationMs >= BalanceConfig.SICK_DOSE_2_AFTER_MILLIS -> 2
          else -> 1
        }
        initialDoses.coerceIn(1, BalanceConfig.MAX_SICK_DOSES)
      } else {
        val baseDoses = snapshot.sickDosesRemaining.coerceIn(1, BalanceConfig.MAX_SICK_DOSES)
        val prevDurationMs = if (earliestOnsetMs != Long.MAX_VALUE && updatedAt > 0L) {
          (updatedAt - earliestOnsetMs).coerceAtLeast(0L)
        } else {
          nowDurationMs
        }
        val crossedTier3 = prevDurationMs < BalanceConfig.SICK_DOSE_3_AFTER_MILLIS &&
          nowDurationMs >= BalanceConfig.SICK_DOSE_3_AFTER_MILLIS
        val crossedTier2 = prevDurationMs < BalanceConfig.SICK_DOSE_2_AFTER_MILLIS &&
          nowDurationMs >= BalanceConfig.SICK_DOSE_2_AFTER_MILLIS
        when {
          crossedTier3 -> maxOf(baseDoses, 3)
          crossedTier2 -> maxOf(baseDoses, 2)
          else -> baseDoses
        }.coerceIn(1, BalanceConfig.MAX_SICK_DOSES)
      }
    } else {
      0
    }

    val healthDrop = if (newSick && !snapshot.sick) {
      BalanceConfig.SICK_INITIAL_HEALTH_DROP
    } else if (newSick && rawElapsedMs > 0L) {
      (effectiveHours * BalanceConfig.SICK_HEALTH_DROP_PER_HOUR).toInt()
    } else {
      0
    }
    val newHealth = if (newSick) {
      min(BalanceConfig.SICK_MAX_INITIAL_HEALTH, max(BalanceConfig.SICK_MIN_HEALTH, snapshot.health - healthDrop))
    } else {
      snapshot.health
    }

    return snapshot.copy(
      stage = agedStage,
      hunger = newHunger,
      hygiene = newHygiene,
      energy = newEnergy,
      happiness = newHappiness,
      health = newHealth,
      poopCount = newPoopCount,
      poopCreatedAtMillis = newPoopCreatedAt,
      lastPoopAtMillis = newLastPoopAt,
      lowHungerSinceMillis = newLowHungerSince,
      sick = newSick,
      sickDosesRemaining = newSickDoses,
      sleeping = snapshot.sleeping,
      updatedAtMillis = if (rawElapsedMs > 0L) nowMillis else snapshot.updatedAtMillis,
      unconsumedHungerMs = hungerAdv.leftoverMs,
      unconsumedHygieneMs = hygieneAdv.leftoverMs,
      unconsumedHappinessMs = happinessAdv.leftoverMs,
      unconsumedEnergyMs = energyAdv.leftoverMs,
    )
  }

  fun maxHygieneForPoopCount(poopCount: Int): Int {
    val clamped = poopCount.coerceIn(0, BalanceConfig.MAX_POOP_COUNT)
    return (100 - BalanceConfig.HYGIENE_PENALTY_PER_POOP * clamped).coerceIn(0, 100)
  }

  fun hungerDecayPerHourForStage(stage: EvolutionStage): Float = when (stage) {
    EvolutionStage.EGG -> 0f
    EvolutionStage.BABY -> BalanceConfig.HUNGER_DECAY_BABY_PER_HOUR
    EvolutionStage.TEEN -> BalanceConfig.HUNGER_DECAY_TEEN_PER_HOUR
    EvolutionStage.ADULT -> BalanceConfig.HUNGER_DECAY_ADULT_PER_HOUR
  }

  fun hungerGainForStage(baseGain: Int, stage: EvolutionStage): Int {
    val multiplier = when (stage) {
      EvolutionStage.EGG, EvolutionStage.BABY -> BalanceConfig.FOOD_MULT_BABY
      EvolutionStage.TEEN -> BalanceConfig.FOOD_MULT_TEEN
      EvolutionStage.ADULT -> BalanceConfig.FOOD_MULT_ADULT
    }
    return (baseGain * multiplier).toInt().coerceAtLeast(1)
  }

  fun completeEggHatch(
    snapshot: PetSnapshot,
    nowMillis: Long,
  ): CareActionOutcome {
    val baby = snapshot.copy(
      stage = EvolutionStage.BABY,
      hunger = 0,
      hygiene = 0,
      energy = 100,
      happiness = 0,
      health = 100,
      education = 0,
      music = 0,
      poopCount = 0,
      poopCreatedAtMillis = 0L,
      lastPoopAtMillis = nowMillis,
      lowHungerSinceMillis = nowMillis,
      sick = false,
      sickDosesRemaining = 0,
      sleeping = false,
      updatedAtMillis = nowMillis,
      unconsumedHungerMs = 0L,
      unconsumedHygieneMs = 0L,
      unconsumedHappinessMs = 0L,
      unconsumedEnergyMs = 0L,
    )
    return CareActionOutcome(
      updated = baby,
      coinsGained = 0,
      evolvedTo = null,
      logTitle = "${snapshot.name} the ${snapshot.species.displayName} hatched!",
    )
  }

  fun applyFoodItem(
    snapshot: PetSnapshot,
    food: FoodItem,
    nowMillis: Long,
    lastActiveAtMillis: Long = 0L,
  ): CareActionOutcome {
    val base = applyElapsedDecay(snapshot, nowMillis, lastActiveAtMillis)
    val scaledHungerGain = hungerGainForStage(food.hungerGain, base.stage)
    val nextHunger = min(100, base.hunger + scaledHungerGain)
    val nextCoins = (base.coins - food.priceCoins.coerceAtLeast(0)).coerceAtLeast(0)
    val next = base.copy(
      coins = nextCoins,
      hunger = nextHunger,
      happiness = min(100, base.happiness + food.happinessGain),
      energy = min(100, base.energy + food.energyGain),
      health = if (base.sick) base.health else min(100, base.health + food.healthGain),
      lowHungerSinceMillis = if (nextHunger < BalanceConfig.LOW_HUNGER_THRESHOLD) base.lowHungerSinceMillis else 0L,
      sleeping = false,
      unconsumedEnergyMs = if (base.sleeping) 0L else base.unconsumedEnergyMs,
    )
    val nextStage = EvolutionStage.stageForAge(next.ageDays(nowMillis), next.stage)
    val evolvedTo = if (nextStage != snapshot.stage) nextStage else null
    val verb = if (food.category == FoodCategory.DRINKS) "Served" else "Fed"
    val finalSnapshot = next.copy(
      stage = nextStage,
      updatedAtMillis = nowMillis,
    )
    return CareActionOutcome(
      updated = finalSnapshot,
      coinsGained = -food.priceCoins.coerceAtLeast(0),
      evolvedTo = evolvedTo,
      logTitle = "$verb ${base.name} ${food.name}",
    )
  }

  fun applyCareAction(
    snapshot: PetSnapshot,
    action: PetCareAction,
    nowMillis: Long,
    lastActiveAtMillis: Long = 0L,
    awardCleanHappiness: Boolean = true,
  ): CareActionOutcome {
    val base = applyElapsedDecay(snapshot, nowMillis, lastActiveAtMillis)
    var next = base
    var title = ""

    when (action) {
      PetCareAction.FEED -> {
        val nextHunger = min(100, base.hunger + 26)
        next = base.copy(
          hunger = nextHunger,
          happiness = min(100, base.happiness + 8),
          lowHungerSinceMillis = if (nextHunger < BalanceConfig.LOW_HUNGER_THRESHOLD) base.lowHungerSinceMillis else 0L,
          sleeping = false,
          unconsumedEnergyMs = if (base.sleeping) 0L else base.unconsumedEnergyMs,
        )
        title = "Fed ${base.name} a tasty snack"
      }

      PetCareAction.CLEAN -> {
        val nextPoopCount = (base.poopCount - 1).coerceAtLeast(0)
        val nextPoopCreatedAt = if (nextPoopCount == 0) 0L else base.poopCreatedAtMillis
        val hygieneCap = maxHygieneForPoopCount(nextPoopCount)
        val nextHygiene = if (nextPoopCount == 0) {
          100
        } else {
          min(hygieneCap, base.hygiene + BalanceConfig.HYGIENE_PENALTY_PER_POOP)
        }
        val happinessBonus = if (awardCleanHappiness && base.poopCount > 0) {
          BalanceConfig.CLEAN_HAPPINESS_BONUS
        } else {
          0
        }
        next = base.copy(
          hygiene = nextHygiene,
          happiness = min(100, base.happiness + happinessBonus),
          poopCount = nextPoopCount,
          poopCreatedAtMillis = nextPoopCreatedAt,
          lastPoopAtMillis = if (base.poopCount >= BalanceConfig.MAX_POOP_COUNT) nowMillis else base.lastPoopAtMillis,
          sleeping = false,
          unconsumedHygieneMs = if (nextPoopCount == 0) 0L else base.unconsumedHygieneMs,
          unconsumedEnergyMs = if (base.sleeping) 0L else base.unconsumedEnergyMs,
        )
        title = if (nextPoopCount == 0) {
          "Mopped up & cleaned ${base.name}'s room"
        } else {
          "Cleaned 1 mess (${nextPoopCount}/${BalanceConfig.MAX_POOP_COUNT} left)"
        }
      }

      PetCareAction.PLAY -> {
        next = base.copy(
          happiness = min(100, base.happiness + 20),
          energy = max(0, base.energy - 8),
          hunger = max(0, base.hunger - 4),
          sleeping = false,
        )
        title = "Played with ${base.name}"
      }

      PetCareAction.EDUCATION -> {
        next = base.copy(
          education = min(100, base.education + 20),
          happiness = min(100, base.happiness + 6),
          energy = max(0, base.energy - 6),
          sleeping = false,
        )
        title = "Studied pocket lessons with ${base.name}"
      }

      PetCareAction.MUSIC -> {
        next = base.copy(
          music = min(100, base.music + 20),
          happiness = min(100, base.happiness + 15),
          energy = max(0, base.energy - 4),
          sleeping = false,
        )
        title = "Sang & jammed with ${base.name}"
      }

      PetCareAction.HEALTH -> {
        if (base.sick) {
          val currentDoses = base.sickDosesRemaining.coerceIn(1, BalanceConfig.MAX_SICK_DOSES)
          val remainingDoses = (currentDoses - 1).coerceAtLeast(0)
          if (remainingDoses == 0) {
            next = base.copy(
              health = 100,
              sick = false,
              sickDosesRemaining = 0,
              lowHungerSinceMillis = if (base.hunger < BalanceConfig.LOW_HUNGER_THRESHOLD) nowMillis else 0L,
              poopCreatedAtMillis = if (base.poopCount > 0) nowMillis else 0L,
              energy = min(100, base.energy + BalanceConfig.HEALTH_ENERGY_BONUS),
              sleeping = false,
            )
            title = "Cured ${base.name} with final dose!"
          } else {
            next = base.copy(
              health = min(100, base.health + BalanceConfig.HEALTH_PER_DOSE),
              sick = true,
              sickDosesRemaining = remainingDoses,
              energy = min(100, base.energy + BalanceConfig.HEALTH_ENERGY_BONUS),
              sleeping = false,
            )
            title = "Gave ${base.name} medicine ($remainingDoses/${BalanceConfig.MAX_SICK_DOSES} left)"
          }
        } else {
          next = base.copy(
            health = 100,
            sick = false,
            sickDosesRemaining = 0,
            energy = min(100, base.energy + BalanceConfig.HEALTH_ENERGY_BONUS),
            sleeping = false,
          )
          title = "Checked ${base.name}'s health"
        }
      }

      PetCareAction.SLEEP -> {
        next = base.copy(
          sleeping = true,
          unconsumedEnergyMs = if (!base.sleeping) 0L else base.unconsumedEnergyMs,
        )
        title = "${base.name} tucked in for a cozy nap"
      }

      PetCareAction.WAKE -> {
        next = base.copy(
          sleeping = false,
          happiness = min(100, base.happiness + 6),
          unconsumedEnergyMs = if (base.sleeping) 0L else base.unconsumedEnergyMs,
        )
        title = "${base.name} woke up refreshed!"
      }
    }

    val nextStage = EvolutionStage.stageForAge(next.ageDays(nowMillis), next.stage)
    val evolvedTo = if (nextStage != snapshot.stage) nextStage else null

    val finalSnapshot = next.copy(
      stage = nextStage,
      updatedAtMillis = nowMillis,
    )

    return CareActionOutcome(
      updated = finalSnapshot,
      coinsGained = 0,
      evolvedTo = evolvedTo,
      logTitle = title,
    )
  }
}

enum class CheatInput {
  SWIPE_UP,
  SWIPE_DOWN,
  SWIPE_LEFT,
  SWIPE_RIGHT,
  BTN_BACK,
  BTN_LEFT,
  BTN_RIGHT,
  BTN_ENTER,
}

class DevClockCheatDetector {
  private var matchedLength: Int = 0

  val currentProgress: Int
    get() = matchedLength

  fun reset() {
    matchedLength = 0
  }

  fun onInput(input: CheatInput): Boolean {
    if (TARGET_SEQUENCE[matchedLength] == input) {
      matchedLength++
      if (matchedLength == TARGET_SEQUENCE.size) {
        matchedLength = 0
        return true
      }
      return false
    }

    // Fallback to longest matching prefix ending with `input`
    for (candidateLen in matchedLength downTo 1) {
      if (TARGET_SEQUENCE[candidateLen - 1] == input) {
        var prefixMatches = true
        for (i in 0 until (candidateLen - 1)) {
          val targetIdx = matchedLength - (candidateLen - 1) + i
          if (TARGET_SEQUENCE[i] != TARGET_SEQUENCE[targetIdx]) {
            prefixMatches = false
            break
          }
        }
        if (prefixMatches) {
          matchedLength = candidateLen
          return false
        }
      }
    }
    matchedLength = 0
    return false
  }

  companion object {
    val TARGET_SEQUENCE: List<CheatInput> = listOf(
      CheatInput.SWIPE_UP,
      CheatInput.SWIPE_UP,
      CheatInput.SWIPE_DOWN,
      CheatInput.SWIPE_DOWN,
      CheatInput.SWIPE_LEFT,
      CheatInput.SWIPE_RIGHT,
      CheatInput.SWIPE_LEFT,
      CheatInput.SWIPE_RIGHT,
      CheatInput.BTN_LEFT,
      CheatInput.BTN_RIGHT,
      CheatInput.BTN_ENTER,
    )
  }
}

enum class MiniGameEngine {
  CATCHER,
  TIMING_HOP,
  SPOT_TAP,
  MEMORY_MATCH,
}

data class PetMiniGameSpec(
  val id: String,
  val title: String,
  val tagline: String,
  val engine: MiniGameEngine,
  val targetColorHex: Long,
  val goldColorHex: Long,
  val hazardColorHex: Long,
  val speedScale: Float = 1.0f,
)

object PetMiniGameCatalog {
  fun gamesFor(species: PetSpecies): List<PetMiniGameSpec> = when (species) {
    PetSpecies.DOG -> listOf(
      PetMiniGameSpec("dog_fetch", "Bone Fetch", "Catch biscuits & bones, dodge boots!", MiniGameEngine.CATCHER, 0xFFD99B52, 0xFFF2B705, 0xFF5D4037, 1.0f),
      PetMiniGameSpec("dog_tricks", "Puppy Tricks", "Match toy & treat pairs in fewest flips!", MiniGameEngine.MEMORY_MATCH, 0xFFD99B52, 0xFFF2B705, 0xFF5D4037, 1.0f),
    )
    PetSpecies.CAT -> listOf(
      PetMiniGameSpec("cat_pounce", "Rooftop Pounce", "Tap or Enter to leap gaps & snag fish!", MiniGameEngine.TIMING_HOP, 0xFFF49D37, 0xFF5CD6FF, 0xFF3E3530, 1.05f),
      PetMiniGameSpec("cat_yarn", "Yarn Snag", "Catch wool balls & sardines, avoid splashes!", MiniGameEngine.CATCHER, 0xFFF49D37, 0xFFF57CA6, 0xFF2E86EB, 1.05f),
    )
    PetSpecies.FISH -> listOf(
      PetMiniGameSpec("fish_bubbles", "Bubble Pop", "Pop glowing pearls fast, dodge urchins!", MiniGameEngine.SPOT_TAP, 0xFF4FC3F7, 0xFFFFD230, 0xFF49238C, 1.0f),
      PetMiniGameSpec("fish_reef", "Reef Swim", "Swim over coral spikes & collect shells!", MiniGameEngine.TIMING_HOP, 0xFFFF7A18, 0xFF5CD6FF, 0xFF8C522B, 0.95f),
    )
    PetSpecies.MOUSE -> listOf(
      PetMiniGameSpec("mouse_cheese", "Cheese Scamper", "Snag cheese wedges fast, skip traps!", MiniGameEngine.SPOT_TAP, 0xFFFFD230, 0xFFF29A22, 0xFF6C6985, 1.15f),
      PetMiniGameSpec("mouse_pantry", "Pantry Pair", "Match secret pantry snacks!", MiniGameEngine.MEMORY_MATCH, 0xFFFFD230, 0xFFF57CA6, 0xFF6C6985, 1.0f),
    )
    PetSpecies.TURTLE -> listOf(
      PetMiniGameSpec("turtle_wave", "Wave Rider", "Hop over sharp coral & ride the tide!", MiniGameEngine.TIMING_HOP, 0xFF6CC24A, 0xFFFFD230, 0xFFE63D2E, 0.85f),
      PetMiniGameSpec("turtle_tide", "Tidepool Pair", "Match shells, pearls & sea stars!", MiniGameEngine.MEMORY_MATCH, 0xFF48942B, 0xFF5CD6FF, 0xFF8C522B, 1.0f),
    )
    PetSpecies.BIRD -> listOf(
      PetMiniGameSpec("bird_sky", "Sky Swoop", "Flap above branches & catch star seeds!", MiniGameEngine.TIMING_HOP, 0xFFFFD93D, 0xFF5CD6FF, 0xFF8C522B, 1.15f),
      PetMiniGameSpec("bird_berry", "Berry Swoop", "Catch falling berries, dodge pinecones!", MiniGameEngine.CATCHER, 0xFFE63D2E, 0xFFFFD230, 0xFF8C522B, 1.10f),
    )
    PetSpecies.RABBIT -> listOf(
      PetMiniGameSpec("rabbit_hurdle", "Carrot Hurdle", "Leap garden fences & snatch carrots!", MiniGameEngine.TIMING_HOP, 0xFFF29A22, 0xFFF57CA6, 0xFF48942B, 1.10f),
      PetMiniGameSpec("rabbit_clover", "Clover Harvest", "Catch fresh veggies, dodge garden stones!", MiniGameEngine.CATCHER, 0xFF78D638, 0xFFF29A22, 0xFF6C6985, 1.0f),
    )
    PetSpecies.ALIEN -> listOf(
      PetMiniGameSpec("alien_zap", "Cosmic Zap", "Tap warp stars fast, avoid black holes!", MiniGameEngine.SPOT_TAP, 0xFF78D638, 0xFF854CE6, 0xFF141424, 1.15f),
      PetMiniGameSpec("alien_signal", "Star Signal", "Decode matching alien glyph pairs!", MiniGameEngine.MEMORY_MATCH, 0xFF854CE6, 0xFF5CD6FF, 0xFF141424, 1.0f),
    )
    PetSpecies.HAMSTER -> listOf(
      PetMiniGameSpec("hamster_seeds", "Sunflower Catch", "Catch crunchy seeds, dodge hot peppers!", MiniGameEngine.CATCHER, 0xFFF29A22, 0xFFFFD230, 0xFFE63D2E, 1.08f),
      PetMiniGameSpec("hamster_wheel", "Wheel Sprint", "Hop over wheel hurdles & collect nuts!", MiniGameEngine.TIMING_HOP, 0xFFD18F4E, 0xFFFFD230, 0xFFA82124, 1.15f),
    )
    PetSpecies.FERRET -> listOf(
      PetMiniGameSpec("ferret_burrow", "Burrow Pop", "Tag shiny tunnel treasures fast!", MiniGameEngine.SPOT_TAP, 0xFFD18F4E, 0xFF5CD6FF, 0xFF3E3530, 1.18f),
      PetMiniGameSpec("ferret_hoard", "Treasure Hoard", "Pair up secret burrow trinkets!", MiniGameEngine.MEMORY_MATCH, 0xFF8C522B, 0xFFFFD230, 0xFF3E3530, 1.0f),
    )
    PetSpecies.HEDGEHOG -> listOf(
      PetMiniGameSpec("hedgehog_beetle", "Beetle Forage", "Tap meadow beetles, skip spiky thistles!", MiniGameEngine.SPOT_TAP, 0xFF78D638, 0xFFFFD230, 0xFFA82124, 1.02f),
      PetMiniGameSpec("hedgehog_leaf", "Woodland Match", "Match cozy acorns, leaves & mushrooms!", MiniGameEngine.MEMORY_MATCH, 0xFF8C522B, 0xFF78D638, 0xFF3E3530, 1.0f),
    )
    PetSpecies.DINOSAUR -> listOf(
      PetMiniGameSpec("dino_lava", "Lava Leap", "Jump steaming geysers & grab dino leaves!", MiniGameEngine.TIMING_HOP, 0xFF78D638, 0xFFFFD230, 0xFFE63D2E, 1.05f),
      PetMiniGameSpec("dino_meteor", "Meteor Snack", "Catch golden ferns, dodge hot meteors!", MiniGameEngine.CATCHER, 0xFF48942B, 0xFFFFD230, 0xFFE63D2E, 1.12f),
    )
    PetSpecies.UNICORN -> listOf(
      PetMiniGameSpec("unicorn_rainbow", "Rainbow Dash", "Prance over storm clouds & catch crystals!", MiniGameEngine.TIMING_HOP, 0xFFF57CA6, 0xFF5CD6FF, 0xFF49238C, 1.10f),
      PetMiniGameSpec("unicorn_prism", "Prism Match", "Match pastel moons & rainbow gems!", MiniGameEngine.MEMORY_MATCH, 0xFFF57CA6, 0xFF5CD6FF, 0xFF49238C, 1.0f),
    )
    PetSpecies.PENGUIN -> listOf(
      PetMiniGameSpec("penguin_slide", "Glacier Slide", "Jump icy cracks & scoop cold fish!", MiniGameEngine.TIMING_HOP, 0xFF5CD6FF, 0xFFF29A22, 0xFF2E86EB, 1.12f),
      PetMiniGameSpec("penguin_dive", "Fish Dive", "Catch silver sprats, dodge snowballs!", MiniGameEngine.CATCHER, 0xFF2E86EB, 0xFFFFD230, 0xFF6C6985, 1.05f),
    )
    PetSpecies.FOX -> listOf(
      PetMiniGameSpec("fox_pounce", "Snow Pounce", "Tap rustling snow drifts for treats!", MiniGameEngine.SPOT_TAP, 0xFFF29A22, 0xFFFFD230, 0xFF49238C, 1.15f),
      PetMiniGameSpec("fox_berry", "Berry Dash", "Gather forest berries, avoid prickly burrs!", MiniGameEngine.CATCHER, 0xFFE63D2E, 0xFFFFD230, 0xFF8C522B, 1.10f),
    )
    PetSpecies.FROG -> listOf(
      PetMiniGameSpec("frog_lily", "Lily Pad Leap", "Time mega-hops over rocks for fireflies!", MiniGameEngine.TIMING_HOP, 0xFF78D638, 0xFFFFD230, 0xFF6C6985, 1.06f),
      PetMiniGameSpec("frog_chorus", "Pond Chorus", "Match singing pond tiles in fewest flips!", MiniGameEngine.MEMORY_MATCH, 0xFF48942B, 0xFFFFD230, 0xFF6C6985, 1.0f),
    )
  }
}

data class DailyCheckInReward(
  val dayInCycle: Int,
  val newStreak: Int,
  val coinsAwarded: Int,
  val epochDay: Int,
  val wasReset: Boolean,
)

object DailyCheckInEngine {
  val REWARD_CYCLE: List<Int> = listOf(10, 15, 20, 25, 30, 40, 60)

  fun localEpochDay(nowMillis: Long, tzOffsetMillis: Long): Int {
    val adjusted = nowMillis + tzOffsetMillis
    return floor(adjusted.toDouble() / PetSnapshot.MILLIS_PER_DAY.toDouble()).toInt().coerceAtLeast(0)
  }

  fun evaluate(
    currentStreak: Int,
    lastCheckInEpochDay: Int,
    todayEpochDay: Int,
  ): DailyCheckInReward? {
    if (lastCheckInEpochDay >= todayEpochDay && lastCheckInEpochDay > 0) {
      return null
    }
    val continued = lastCheckInEpochDay > 0 && lastCheckInEpochDay == todayEpochDay - 1
    val newStreak = if (continued) currentStreak.coerceAtLeast(0) + 1 else 1
    val dayInCycle = ((newStreak - 1) % REWARD_CYCLE.size) + 1
    return DailyCheckInReward(
      dayInCycle = dayInCycle,
      newStreak = newStreak,
      coinsAwarded = REWARD_CYCLE[dayInCycle - 1],
      epochDay = todayEpochDay,
      wasReset = lastCheckInEpochDay > 0 && !continued,
    )
  }
}

data class MiniGameQuotaStatus(
  val playsUsedInWindow: Int,
  val remainingPaidPlays: Int,
  val cooldownMillis: Long,
) {
  val isOnCooldown: Boolean
    get() = remainingPaidPlays <= 0
}

object MiniGameQuota {
  const val MAX_PAID_PLAYS_PER_HOUR = 5
  const val WINDOW_MILLIS = 3_600_000L

  fun prune(timestamps: List<Long>, nowMillis: Long): List<Long> {
    val cutoff = nowMillis - WINDOW_MILLIS
    return timestamps.filter { it > cutoff && it <= nowMillis + 60_000L }.sorted()
  }

  fun status(timestamps: List<Long>, nowMillis: Long): MiniGameQuotaStatus {
    val active = prune(timestamps, nowMillis)
    val used = active.size
    val remaining = (MAX_PAID_PLAYS_PER_HOUR - used).coerceAtLeast(0)
    val cooldown = if (remaining == 0 && active.isNotEmpty()) {
      val expireIndex = (active.size - MAX_PAID_PLAYS_PER_HOUR).coerceAtLeast(0)
      (active[expireIndex] + WINDOW_MILLIS - nowMillis).coerceAtLeast(0L)
    } else {
      0L
    }
    return MiniGameQuotaStatus(
      playsUsedInWindow = used,
      remainingPaidPlays = remaining,
      cooldownMillis = cooldown,
    )
  }

  fun formatCooldown(cooldownMillis: Long): String {
    if (cooldownMillis <= 0L) return "Ready"
    val totalMinutes = ((cooldownMillis + 59_999L) / 60_000L).coerceAtLeast(1L)
    return if (totalMinutes >= 60L) "1h" else "${totalMinutes}m"
  }
}

enum class SitterHireMethod(val wireName: String, val label: String) {
  AD("AD", "Watch Ad"),
  COINS("COINS", "${PetSnapshot.SITTER_COST_COINS} Coins"),
}

object PetSitterEngine {
  fun formatRemaining(remainingMillis: Long): String {
    if (remainingMillis <= 0L) return "0m left"
    val totalMinutes = ((remainingMillis + 59_999L) / 60_000L).coerceAtLeast(1L)
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return when {
      hours > 0L && minutes > 0L -> "${hours}h ${minutes}m left"
      hours > 0L -> "${hours}h 0m left"
      else -> "${minutes}m left"
    }
  }

  fun hireSitter(
    snapshot: PetSnapshot,
    method: SitterHireMethod,
    nowMillis: Long,
    todayEpochDay: Int,
    lastActiveAtMillis: Long = 0L,
  ): Result<CareActionOutcome> {
    if (snapshot.stage == EvolutionStage.EGG) {
      return Result.failure(IllegalStateException("${snapshot.name} is still hatching!"))
    }
    if (snapshot.isSitterActive(nowMillis)) {
      return Result.failure(
        IllegalStateException("A sitter is already watching ${snapshot.name} (${formatRemaining(snapshot.sitterRemainingMillis(nowMillis))}).")
      )
    }
    val usedToday = snapshot.sitterHiresUsedToday(todayEpochDay)
    if (usedToday >= PetSnapshot.SITTER_MAX_HIRES_PER_DAY) {
      return Result.failure(
        IllegalStateException("Daily sitter limit reached (${PetSnapshot.SITTER_MAX_HIRES_PER_DAY}/day) for ${snapshot.name}.")
      )
    }
    val coinCost = if (method == SitterHireMethod.COINS) PetSnapshot.SITTER_COST_COINS else 0
    if (coinCost > 0 && snapshot.coins < coinCost) {
      val diff = coinCost - snapshot.coins
      return Result.failure(
        IllegalStateException("Need $diff more coin${if (diff == 1) "" else "s"} to hire a sitter!")
      )
    }

    val base = StatDecayEngine.applyElapsedDecay(snapshot, nowMillis, lastActiveAtMillis)
    val updated = base.copy(
      coins = (base.coins - coinCost).coerceAtLeast(0),
      poopCount = 0,
      poopCreatedAtMillis = 0L,
      lastPoopAtMillis = nowMillis,
      sitterUntilMillis = nowMillis + PetSnapshot.SITTER_DURATION_MILLIS,
      sitterHiresToday = usedToday + 1,
      sitterHireEpochDay = todayEpochDay,
      updatedAtMillis = nowMillis,
    )
    val label = if (method == SitterHireMethod.AD) {
      "Hired sitter for ${base.name} (Ad)"
    } else {
      "Hired sitter for ${base.name} (-${coinCost}c)"
    }
    return Result.success(
      CareActionOutcome(
        updated = updated,
        coinsGained = -coinCost,
        evolvedTo = null,
        logTitle = label.take(80),
      )
    )
  }
}
