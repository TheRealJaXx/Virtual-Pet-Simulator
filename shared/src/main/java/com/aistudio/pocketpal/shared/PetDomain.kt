package com.aistudio.pocketpal.shared

import kotlin.math.max
import kotlin.math.min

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
  ALIEN("Alien", SpeciesPalette.SAGE_MOSS);

  companion object {
    fun fromNameOrDefault(raw: String?): PetSpecies =
      entries.firstOrNull { it.name == raw } ?: CAT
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
  SHOP("Shop");

  companion object {
    val topSlots: List<TamagotchiSelection?> = listOf(FEEDING, LIGHT, PLAYING, EDUCATION, MUSIC)
    val bottomSlots: List<TamagotchiSelection?> = listOf(HEALTH, CLEANUP, STATS, SHOP, null)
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
  val previewColorHex: Long,
)

object FoodCatalog {
  val items: List<FoodItem> = listOf(
    FoodItem(
      id = "chicken",
      name = "Chicken",
      category = FoodCategory.SNACKS,
      hungerGain = 30,
      happinessGain = 10,
      energyGain = 4,
      previewColorHex = 0xFFD9823B,
    ),
    FoodItem(
      id = "rice_ball",
      name = "Rice Ball",
      category = FoodCategory.SNACKS,
      hungerGain = 24,
      happinessGain = 6,
      energyGain = 4,
      previewColorHex = 0xFFF5F1E6,
    ),
    FoodItem(
      id = "berry_tart",
      name = "Berry Tart",
      category = FoodCategory.SNACKS,
      hungerGain = 18,
      happinessGain = 16,
      previewColorHex = 0xFFE06D53,
    ),
    FoodItem(
      id = "warm_milk",
      name = "Warm Milk",
      category = FoodCategory.DRINKS,
      hungerGain = 16,
      happinessGain = 8,
      energyGain = 14,
      previewColorHex = 0xFFFFFBF2,
    ),
    FoodItem(
      id = "berry_juice",
      name = "Berry Juice",
      category = FoodCategory.DRINKS,
      hungerGain = 12,
      happinessGain = 18,
      energyGain = 6,
      previewColorHex = 0xFFE85D75,
    ),
    FoodItem(
      id = "herbal_tea",
      name = "Herbal Tea",
      category = FoodCategory.DRINKS,
      hungerGain = 10,
      happinessGain = 8,
      energyGain = 10,
      healthGain = 14,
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
  val species: PetSpecies = PetSpecies.CAT,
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
  val poopPresent: Boolean = false,
  val poopCreatedAtMillis: Long = 0L,
  val lastPoopAtMillis: Long = 0L,
  val lowHungerSinceMillis: Long = 0L,
  val sick: Boolean = false,
  val equippedAccessoryId: String = "",
  val equippedThemeId: String = "COTTAGE_DAY",
  val checkInStreak: Int = 0,
  val lastCheckInEpochDay: Int = 0,
  val createdAtMillis: Long = 0L,
  val updatedAtMillis: Long = 0L,
) {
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

  fun needRefusalReason(selection: TamagotchiSelection): String? {
    if (stage == EvolutionStage.EGG &&
      selection != TamagotchiSelection.SHOP &&
      selection != TamagotchiSelection.STATS
    ) {
      return "$name is still hatching!"
    }
    if (sleeping &&
      selection != TamagotchiSelection.LIGHT &&
      selection != TamagotchiSelection.SHOP &&
      selection != TamagotchiSelection.STATS
    ) {
      return "$name is sleeping!"
    }
    return when (selection) {
      TamagotchiSelection.FEEDING -> if (hunger >= 90) "$name isn't hungry!" else null
      TamagotchiSelection.CLEANUP -> if (!poopPresent) "No poop to clean!" else null
      TamagotchiSelection.HEALTH -> if (!sick) "$name isn't sick!" else null
      TamagotchiSelection.EDUCATION -> if (education >= 95) "$name studied enough!" else null
      TamagotchiSelection.MUSIC -> if (music >= 95) "$name had enough music!" else null
      TamagotchiSelection.LIGHT,
      TamagotchiSelection.PLAYING,
      TamagotchiSelection.SHOP,
      TamagotchiSelection.STATS -> null
    }
  }

  companion object {
    const val MILLIS_PER_DAY = 86_400_000L
    const val POOP_SICK_DELAY_MILLIS = 20L * 60_000L
    const val LOW_HUNGER_SICK_DELAY_MILLIS = 3L * 3_600_000L
    const val EGG_WAIT_MILLIS = 10_000L
    const val EGG_HATCH_ANIM_MILLIS = 5_000L
    const val EGG_EXPLOSION_MILLIS = 1_200L
    const val EGG_TOTAL_HATCH_MILLIS = EGG_WAIT_MILLIS + EGG_HATCH_ANIM_MILLIS + EGG_EXPLOSION_MILLIS
  }
}

data class CareActionOutcome(
  val updated: PetSnapshot,
  val coinsGained: Int,
  val evolvedTo: EvolutionStage?,
  val logTitle: String,
)

object StatDecayEngine {
  /**
   * Applies elapsed stat decay, 1-year-per-day aging/evolution, 3–5x/day poop spawning,
   * and sickness triggers (poop > 20m or hunger < 40% for 3 hours).
   */
  fun applyElapsedDecay(snapshot: PetSnapshot, nowMillis: Long): PetSnapshot {
    val ageDays = snapshot.ageDays(nowMillis)
    val agedStage = EvolutionStage.stageForAge(ageDays, snapshot.stage)
    if (agedStage == EvolutionStage.EGG) {
      return snapshot
    }

    val updatedAt = snapshot.updatedAtMillis
    val elapsedMinutes = if (updatedAt > 0L && nowMillis > updatedAt) {
      ((nowMillis - updatedAt) / 60_000L).toInt()
    } else {
      0
    }

    val effectiveHours = min(elapsedMinutes / 60f, 24f)
    val hungerPerHour = hungerDecayPerHourForStage(snapshot.stage)
    val hungerDrop = if (elapsedMinutes >= 5) (effectiveHours * hungerPerHour).toInt() else 0
    val hygieneDrop = if (elapsedMinutes >= 5) (effectiveHours * 2.5f).toInt() else 0
    val happinessDrop = if (elapsedMinutes >= 5) (effectiveHours * 2.5f).toInt() else 0

    val newHunger = max(0, snapshot.hunger - hungerDrop)
    val newHygiene = max(10, snapshot.hygiene - hygieneDrop)
    val newEnergy = if (elapsedMinutes >= 5) {
      if (snapshot.sleeping) {
        min(100, snapshot.energy + (effectiveHours * 18f).toInt())
      } else {
        max(10, snapshot.energy - (effectiveHours * 3f).toInt())
      }
    } else {
      snapshot.energy
    }
    val newHappiness = max(15, snapshot.happiness - happinessDrop)

    // Schedule poop roughly 3-5 times per day (every 4.8h to 7.2h while awake)
    var newPoopPresent = snapshot.poopPresent
    var newPoopCreatedAt = snapshot.poopCreatedAtMillis
    var newLastPoopAt = snapshot.lastPoopAtMillis
    if (!newPoopPresent && !snapshot.sleeping) {
      val anchor = snapshot.lastPoopAtMillis.takeIf { it > 0L }
        ?: snapshot.createdAtMillis.takeIf { it > 0L }
        ?: updatedAt.takeIf { it > 0L }
        ?: nowMillis
      val jitterMinutes = ((anchor / 60_000L + snapshot.hunger + snapshot.energy) % 145L).toInt().coerceAtLeast(0)
      val intervalMillis = (288L + jitterMinutes) * 60_000L
      if (nowMillis - anchor >= intervalMillis) {
        newPoopPresent = true
        newPoopCreatedAt = (anchor + intervalMillis).coerceAtMost(nowMillis)
        newLastPoopAt = newPoopCreatedAt
      }
    }

    // Track hunger < 40% duration
    val newLowHungerSince = when {
      newHunger >= 40 -> 0L
      snapshot.lowHungerSinceMillis > 0L -> snapshot.lowHungerSinceMillis
      snapshot.hunger < 40 -> updatedAt.takeIf { it > 0L } ?: nowMillis
      updatedAt > 0L && snapshot.hunger > newHunger -> {
        val fraction = ((snapshot.hunger - 39).toFloat() / (snapshot.hunger - newHunger).toFloat()).coerceIn(0f, 1f)
        updatedAt + ((nowMillis - updatedAt) * fraction).toLong()
      }
      else -> nowMillis
    }

    // Trigger sickness if poop sat > 20m OR hunger stayed < 40% for 3h
    val sickFromPoop = newPoopPresent && newPoopCreatedAt > 0L &&
      (nowMillis - newPoopCreatedAt) >= PetSnapshot.POOP_SICK_DELAY_MILLIS
    val sickFromHunger = newHunger < 40 && newLowHungerSince > 0L &&
      (nowMillis - newLowHungerSince) >= PetSnapshot.LOW_HUNGER_SICK_DELAY_MILLIS
    val newSick = snapshot.sick || sickFromPoop || sickFromHunger

    val healthDrop = if (newSick && !snapshot.sick) 45 else if (newSick && elapsedMinutes >= 5) (effectiveHours * 3f).toInt() else 0
    val newHealth = if (newSick) {
      min(45, max(15, snapshot.health - healthDrop))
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
      poopPresent = newPoopPresent,
      poopCreatedAtMillis = newPoopCreatedAt,
      lastPoopAtMillis = newLastPoopAt,
      lowHungerSinceMillis = newLowHungerSince,
      sick = newSick,
      sleeping = snapshot.sleeping,
      updatedAtMillis = if (elapsedMinutes >= 5) nowMillis else snapshot.updatedAtMillis,
    )
  }

  fun hungerDecayPerHourForStage(stage: EvolutionStage): Float = when (stage) {
    EvolutionStage.EGG -> 0f
    EvolutionStage.BABY -> 6.5f
    EvolutionStage.TEEN -> 4.0f
    EvolutionStage.ADULT -> 2.2f
  }

  fun hungerGainForStage(baseGain: Int, stage: EvolutionStage): Int {
    val multiplier = when (stage) {
      EvolutionStage.EGG, EvolutionStage.BABY -> 1.6f
      EvolutionStage.TEEN -> 1.0f
      EvolutionStage.ADULT -> 0.65f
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
      poopPresent = false,
      poopCreatedAtMillis = 0L,
      lastPoopAtMillis = nowMillis,
      lowHungerSinceMillis = nowMillis,
      sick = false,
      sleeping = false,
      updatedAtMillis = nowMillis,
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
  ): CareActionOutcome {
    val base = applyElapsedDecay(snapshot, nowMillis)
    val scaledHungerGain = hungerGainForStage(food.hungerGain, base.stage)
    val nextHunger = min(100, base.hunger + scaledHungerGain)
    val next = base.copy(
      hunger = nextHunger,
      happiness = min(100, base.happiness + food.happinessGain),
      energy = min(100, base.energy + food.energyGain),
      health = if (base.sick) base.health else min(100, base.health + food.healthGain),
      lowHungerSinceMillis = if (nextHunger < 40) base.lowHungerSinceMillis else 0L,
      sleeping = false,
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
      coinsGained = 0,
      evolvedTo = evolvedTo,
      logTitle = "$verb ${base.name} ${food.name}",
    )
  }

  fun applyCareAction(
    snapshot: PetSnapshot,
    action: PetCareAction,
    nowMillis: Long,
  ): CareActionOutcome {
    val base = applyElapsedDecay(snapshot, nowMillis)
    var next = base
    var title = ""

    when (action) {
      PetCareAction.FEED -> {
        val nextHunger = min(100, base.hunger + 26)
        next = base.copy(
          hunger = nextHunger,
          happiness = min(100, base.happiness + 8),
          lowHungerSinceMillis = if (nextHunger < 40) base.lowHungerSinceMillis else 0L,
          sleeping = false,
        )
        title = "Fed ${base.name} a tasty snack"
      }

      PetCareAction.CLEAN -> {
        next = base.copy(
          hygiene = 100,
          happiness = min(100, base.happiness + 10),
          poopPresent = false,
          poopCreatedAtMillis = 0L,
          sleeping = false,
        )
        title = "Mopped up & cleaned ${base.name}'s room"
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
        next = base.copy(
          health = 100,
          sick = false,
          energy = min(100, base.energy + 10),
          sleeping = false,
        )
        title = "Gave ${base.name} a healing injection"
      }

      PetCareAction.SLEEP -> {
        next = base.copy(
          sleeping = true,
        )
        title = "${base.name} tucked in for a cozy nap"
      }

      PetCareAction.WAKE -> {
        next = base.copy(
          sleeping = false,
          happiness = min(100, base.happiness + 6),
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
