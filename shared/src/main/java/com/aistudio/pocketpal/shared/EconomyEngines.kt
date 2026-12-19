package com.aistudio.pocketpal.shared

import kotlin.random.Random

// -----------------------------------------------------------------------------
// Rewarded Ad Daily Coin Cap (shared across mini-game 2x and Shop +50)
// -----------------------------------------------------------------------------

data class AdClaimQuotaStatus(
  val claimsUsedToday: Int,
  val remainingClaimsToday: Int,
  val epochDay: Int,
) {
  val canClaimToday: Boolean
    get() = remainingClaimsToday > 0
}

object AdClaimQuotaEngine {
  fun status(
    claimsUsed: Int,
    storedEpochDay: Int,
    todayEpochDay: Int,
    dailyLimit: Int = EconomyConfig.AD_COIN_DAILY_LIMIT,
  ): AdClaimQuotaStatus {
    val effectiveUsed = if (storedEpochDay == todayEpochDay) claimsUsed.coerceAtLeast(0) else 0
    val remaining = (dailyLimit - effectiveUsed).coerceAtLeast(0)
    return AdClaimQuotaStatus(
      claimsUsedToday = effectiveUsed,
      remainingClaimsToday = remaining,
      epochDay = todayEpochDay,
    )
  }

  /**
   * Attempts to consume one daily ad-coin claim. Returns the updated quota state on success,
   * or null if the daily cap has already been reached.
   */
  fun recordClaim(
    claimsUsed: Int,
    storedEpochDay: Int,
    todayEpochDay: Int,
    dailyLimit: Int = EconomyConfig.AD_COIN_DAILY_LIMIT,
  ): AdClaimQuotaStatus? {
    val current = status(claimsUsed, storedEpochDay, todayEpochDay, dailyLimit)
    if (!current.canClaimToday) return null
    val nextUsed = current.claimsUsedToday + 1
    return AdClaimQuotaStatus(
      claimsUsedToday = nextUsed,
      remainingClaimsToday = (dailyLimit - nextUsed).coerceAtLeast(0),
      epochDay = todayEpochDay,
    )
  }
}

// -----------------------------------------------------------------------------
// Pet Requests (thought bubble every 2-4h virtual time, expires after 15m)
// -----------------------------------------------------------------------------

enum class PetRequestKind(val wireName: String) {
  FOOD("FOOD"),
  PLAY("PLAY"),
  EDUCATION("EDUCATION"),
  MUSIC("MUSIC");

  companion object {
    fun fromWire(raw: String?): PetRequestKind? =
      entries.firstOrNull { it.wireName == raw }
  }
}

data class PetRequest(
  val id: String,
  val kind: PetRequestKind,
  val foodId: String = "",
  val createdAtMillis: Long,
  val expiresAtMillis: Long,
) {
  fun isActive(nowMillis: Long): Boolean = nowMillis in createdAtMillis until expiresAtMillis

  fun remainingMillis(nowMillis: Long): Long = (expiresAtMillis - nowMillis).coerceAtLeast(0L)

  fun shortPrompt(): String = when (kind) {
    PetRequestKind.FOOD -> {
      val foodName = FoodCatalog.findById(foodId)?.name ?: "a snack"
      "Want $foodName!"
    }
    PetRequestKind.PLAY -> "Play a game!"
    PetRequestKind.EDUCATION -> "Study time!"
    PetRequestKind.MUSIC -> "Music time!"
  }
}

object PetRequestEngine {
  fun nextIntervalMillis(seed: Long): Long {
    val span = (EconomyConfig.REQUEST_MAX_INTERVAL_MILLIS - EconomyConfig.REQUEST_MIN_INTERVAL_MILLIS)
      .coerceAtLeast(1L)
    return EconomyConfig.REQUEST_MIN_INTERVAL_MILLIS + Random(seed).nextLong(span + 1L)
  }

  fun spawnRequest(
    nowMillis: Long,
    seed: Long = nowMillis,
  ): PetRequest {
    val rng = Random(seed)
    val kind = PetRequestKind.entries[rng.nextInt(PetRequestKind.entries.size)]
    val foodId = if (kind == PetRequestKind.FOOD) {
      val foods = FoodCatalog.items
      foods[rng.nextInt(foods.size)].id
    } else {
      ""
    }
    return PetRequest(
      id = "req_${nowMillis}_${kind.wireName}",
      kind = kind,
      foodId = foodId,
      createdAtMillis = nowMillis,
      expiresAtMillis = nowMillis + EconomyConfig.REQUEST_DURATION_MILLIS,
    )
  }

  fun matchesFood(request: PetRequest?, food: FoodItem, nowMillis: Long): Boolean =
    request != null &&
      request.isActive(nowMillis) &&
      request.kind == PetRequestKind.FOOD &&
      request.foodId == food.id

  fun matchesCareAction(request: PetRequest?, action: PetCareAction, nowMillis: Long): Boolean {
    if (request == null || !request.isActive(nowMillis)) return false
    return when (request.kind) {
      PetRequestKind.EDUCATION -> action == PetCareAction.EDUCATION
      PetRequestKind.MUSIC -> action == PetCareAction.MUSIC
      PetRequestKind.PLAY -> action == PetCareAction.PLAY
      PetRequestKind.FOOD -> false
    }
  }

  fun matchesMiniGameFinish(request: PetRequest?, nowMillis: Long): Boolean =
    request != null &&
      request.isActive(nowMillis) &&
      request.kind == PetRequestKind.PLAY

  fun formatRemainingShort(remainingMillis: Long): String {
    if (remainingMillis <= 0L) return "0m"
    val mins = ((remainingMillis + 59_999L) / 60_000L).coerceAtLeast(1L)
    return "${mins}m"
  }
}

// -----------------------------------------------------------------------------
// Daily & Weekly Goals
// -----------------------------------------------------------------------------

enum class GoalPeriod(val wireName: String) {
  DAILY("DAILY"),
  WEEKLY("WEEKLY");

  companion object {
    fun fromWire(raw: String?): GoalPeriod =
      entries.firstOrNull { it.wireName == raw } ?: DAILY
  }
}

enum class GoalMetric(val wireName: String) {
  FEED_COUNT("FEED_COUNT"),
  MINIGAME_FINISH_COUNT("MINIGAME_FINISH_COUNT"),
  MINIGAME_ENGINE_SCORE("MINIGAME_ENGINE_SCORE"),
  CLEAN_COUNT("CLEAN_COUNT"),
  HATCH_NEW_SPECIES("HATCH_NEW_SPECIES");

  companion object {
    fun fromWire(raw: String?): GoalMetric =
      entries.firstOrNull { it.wireName == raw } ?: FEED_COUNT
  }
}

data class GoalItem(
  val id: String,
  val title: String,
  val period: GoalPeriod,
  val metric: GoalMetric,
  val target: Int,
  val progress: Int = 0,
  val rewardCoins: Int,
  val claimed: Boolean = false,
  val engineName: String = "",
) {
  val isComplete: Boolean
    get() = progress >= target

  val canClaim: Boolean
    get() = isComplete && !claimed
}

data class GoalsState(
  val epochDay: Int = 0,
  val epochWeek: Int = 0,
  val dailyGoals: List<GoalItem> = emptyList(),
  val weeklyGoal: GoalItem? = null,
)

object GoalsEngine {
  /**
   * Local week index anchored on Monday (Unix epoch day 0 was Thursday, so +3 aligns Monday = 0).
   */
  fun localEpochWeek(epochDay: Int): Int = ((epochDay + 3).coerceAtLeast(0)) / 7

  fun engineDisplayName(engine: MiniGameEngine): String = when (engine) {
    MiniGameEngine.CATCHER -> "Catcher"
    MiniGameEngine.TIMING_HOP -> "Timing Hop"
    MiniGameEngine.SPOT_TAP -> "Spot Tap"
    MiniGameEngine.MEMORY_MATCH -> "Memory Match"
  }

  private fun buildDailyPool(epochDay: Int): List<GoalItem> {
    val engine = MiniGameEngine.entries[(epochDay.coerceAtLeast(0)) % MiniGameEngine.entries.size]
    val engineLabel = engineDisplayName(engine)
    return listOf(
      GoalItem(
        id = "d_${epochDay}_feed",
        title = "Feed your pet ${EconomyConfig.DAILY_FEED_TARGET} times",
        period = GoalPeriod.DAILY,
        metric = GoalMetric.FEED_COUNT,
        target = EconomyConfig.DAILY_FEED_TARGET,
        rewardCoins = EconomyConfig.DAILY_FEED_REWARD,
      ),
      GoalItem(
        id = "d_${epochDay}_games",
        title = "Finish ${EconomyConfig.DAILY_MINIGAME_TARGET} mini-games",
        period = GoalPeriod.DAILY,
        metric = GoalMetric.MINIGAME_FINISH_COUNT,
        target = EconomyConfig.DAILY_MINIGAME_TARGET,
        rewardCoins = EconomyConfig.DAILY_MINIGAME_REWARD,
      ),
      GoalItem(
        id = "d_${epochDay}_score",
        title = "Score ${EconomyConfig.DAILY_SCORE_TARGET}+ in $engineLabel",
        period = GoalPeriod.DAILY,
        metric = GoalMetric.MINIGAME_ENGINE_SCORE,
        target = EconomyConfig.DAILY_SCORE_TARGET,
        rewardCoins = EconomyConfig.DAILY_SCORE_REWARD,
        engineName = engine.name,
      ),
      GoalItem(
        id = "d_${epochDay}_clean",
        title = "Clean up ${EconomyConfig.DAILY_CLEAN_TARGET} times",
        period = GoalPeriod.DAILY,
        metric = GoalMetric.CLEAN_COUNT,
        target = EconomyConfig.DAILY_CLEAN_TARGET,
        rewardCoins = EconomyConfig.DAILY_CLEAN_REWARD,
      ),
      GoalItem(
        id = "d_${epochDay}_hatch",
        title = "Hatch a new species",
        period = GoalPeriod.DAILY,
        metric = GoalMetric.HATCH_NEW_SPECIES,
        target = EconomyConfig.DAILY_HATCH_TARGET,
        rewardCoins = EconomyConfig.DAILY_HATCH_REWARD,
      ),
    )
  }

  private fun buildWeeklyPool(epochWeek: Int): List<GoalItem> {
    val engine = MiniGameEngine.entries[(epochWeek.coerceAtLeast(0)) % MiniGameEngine.entries.size]
    val engineLabel = engineDisplayName(engine)
    return listOf(
      GoalItem(
        id = "w_${epochWeek}_feed",
        title = "Feed your pets ${EconomyConfig.WEEKLY_FEED_TARGET} times",
        period = GoalPeriod.WEEKLY,
        metric = GoalMetric.FEED_COUNT,
        target = EconomyConfig.WEEKLY_FEED_TARGET,
        rewardCoins = EconomyConfig.WEEKLY_GOAL_REWARD,
      ),
      GoalItem(
        id = "w_${epochWeek}_games",
        title = "Finish ${EconomyConfig.WEEKLY_MINIGAME_TARGET} mini-games",
        period = GoalPeriod.WEEKLY,
        metric = GoalMetric.MINIGAME_FINISH_COUNT,
        target = EconomyConfig.WEEKLY_MINIGAME_TARGET,
        rewardCoins = EconomyConfig.WEEKLY_GOAL_REWARD,
      ),
      GoalItem(
        id = "w_${epochWeek}_score",
        title = "Score ${EconomyConfig.WEEKLY_SCORE_TARGET}+ in $engineLabel",
        period = GoalPeriod.WEEKLY,
        metric = GoalMetric.MINIGAME_ENGINE_SCORE,
        target = EconomyConfig.WEEKLY_SCORE_TARGET,
        rewardCoins = EconomyConfig.WEEKLY_GOAL_REWARD,
        engineName = engine.name,
      ),
      GoalItem(
        id = "w_${epochWeek}_clean",
        title = "Clean up ${EconomyConfig.WEEKLY_CLEAN_TARGET} times",
        period = GoalPeriod.WEEKLY,
        metric = GoalMetric.CLEAN_COUNT,
        target = EconomyConfig.WEEKLY_CLEAN_TARGET,
        rewardCoins = EconomyConfig.WEEKLY_GOAL_REWARD,
      ),
      GoalItem(
        id = "w_${epochWeek}_hatch",
        title = "Hatch a new species this week",
        period = GoalPeriod.WEEKLY,
        metric = GoalMetric.HATCH_NEW_SPECIES,
        target = EconomyConfig.WEEKLY_HATCH_TARGET,
        rewardCoins = EconomyConfig.WEEKLY_GOAL_REWARD,
      ),
    )
  }

  fun pickDailyGoals(epochDay: Int): List<GoalItem> {
    val pool = buildDailyPool(epochDay).toMutableList()
    pool.shuffle(Random(epochDay.toLong() * 31_337L + 17L))
    return pool.take(EconomyConfig.DAILY_GOAL_COUNT)
  }

  fun pickWeeklyGoal(epochWeek: Int): GoalItem {
    val pool = buildWeeklyPool(epochWeek)
    val idx = Random(epochWeek.toLong() * 99_991L + 7L).nextInt(pool.size)
    return pool[idx]
  }

  fun refreshIfNeeded(current: GoalsState, todayEpochDay: Int): GoalsState {
    val todayWeek = localEpochWeek(todayEpochDay)
    val nextDaily = if (current.epochDay == todayEpochDay && current.dailyGoals.size == EconomyConfig.DAILY_GOAL_COUNT) {
      current.dailyGoals
    } else {
      pickDailyGoals(todayEpochDay)
    }
    val nextWeekly = if (current.epochWeek == todayWeek && current.weeklyGoal != null) {
      current.weeklyGoal
    } else {
      pickWeeklyGoal(todayWeek)
    }
    return GoalsState(
      epochDay = todayEpochDay,
      epochWeek = todayWeek,
      dailyGoals = nextDaily,
      weeklyGoal = nextWeekly,
    )
  }

  private fun updateGoal(
    goal: GoalItem,
    metric: GoalMetric,
    amount: Int,
    engineName: String,
    isHighScore: Boolean,
  ): GoalItem {
    if (goal.claimed || goal.metric != metric) return goal
    if (metric == GoalMetric.MINIGAME_ENGINE_SCORE &&
      goal.engineName.isNotEmpty() &&
      goal.engineName != engineName
    ) {
      return goal
    }
    val nextProgress = if (isHighScore) {
      maxOf(goal.progress, amount).coerceAtMost(goal.target)
    } else {
      (goal.progress + amount).coerceAtMost(goal.target)
    }
    return goal.copy(progress = nextProgress)
  }

  fun recordEvent(
    current: GoalsState,
    todayEpochDay: Int,
    metric: GoalMetric,
    amount: Int = 1,
    engineName: String = "",
    isHighScore: Boolean = false,
  ): GoalsState {
    val fresh = refreshIfNeeded(current, todayEpochDay)
    return fresh.copy(
      dailyGoals = fresh.dailyGoals.map { updateGoal(it, metric, amount, engineName, isHighScore) },
      weeklyGoal = fresh.weeklyGoal?.let { updateGoal(it, metric, amount, engineName, isHighScore) },
    )
  }

  fun claimGoal(
    current: GoalsState,
    todayEpochDay: Int,
    goalId: String,
  ): Pair<GoalsState, GoalItem?> {
    val fresh = refreshIfNeeded(current, todayEpochDay)
    var claimedGoal: GoalItem? = null
    val nextDaily = fresh.dailyGoals.map { g ->
      if (g.id == goalId && g.canClaim) {
        claimedGoal = g
        g.copy(claimed = true)
      } else {
        g
      }
    }
    val nextWeekly = fresh.weeklyGoal?.let { g ->
      if (claimedGoal == null && g.id == goalId && g.canClaim) {
        claimedGoal = g
        g.copy(claimed = true)
      } else {
        g
      }
    }
    return fresh.copy(dailyGoals = nextDaily, weeklyGoal = nextWeekly) to claimedGoal
  }
}

// -----------------------------------------------------------------------------
// Album & Retire to Album
// -----------------------------------------------------------------------------

data class AlbumRetiredPet(
  val id: String,
  val name: String,
  val species: PetSpecies,
  val palette: SpeciesPalette,
  val retiredAtMillis: Long,
  val keptAccessoryId: String = "",
)

data class AlbumState(
  val speciesStages: Map<String, Set<String>> = emptyMap(),
  val unlockedAccessories: Set<String> = emptySet(),
  val unlockedThemes: Set<String> = setOf("COTTAGE_DAY"),
  val retiredPets: List<AlbumRetiredPet> = emptyList(),
) {
  fun hasEverOwned(species: PetSpecies): Boolean =
    !speciesStages[species.name].isNullOrEmpty()

  fun hasReachedStage(species: PetSpecies, stage: EvolutionStage): Boolean =
    speciesStages[species.name]?.contains(stage.name) == true
}

object AlbumEngine {
  fun recordStage(state: AlbumState, species: PetSpecies, stage: EvolutionStage): AlbumState {
    if (stage == EvolutionStage.EGG) return state
    val currentStages = state.speciesStages[species.name].orEmpty().toMutableSet()
    var changed = currentStages.add(stage.name)
    // Reaching a higher stage implies earlier non-egg stages were reached too.
    if (stage == EvolutionStage.TEEN || stage == EvolutionStage.ADULT) {
      changed = currentStages.add(EvolutionStage.BABY.name) || changed
    }
    if (stage == EvolutionStage.ADULT) {
      changed = currentStages.add(EvolutionStage.TEEN.name) || changed
    }
    if (!changed) return state
    val nextMap = state.speciesStages.toMutableMap()
    nextMap[species.name] = currentStages
    return state.copy(speciesStages = nextMap)
  }

  fun recordAccessory(state: AlbumState, accessoryId: String): AlbumState {
    if (accessoryId.isBlank() || accessoryId in state.unlockedAccessories) return state
    return state.copy(unlockedAccessories = (state.unlockedAccessories + accessoryId).take(EconomyConfig.MAX_UNLOCKED_ACCESSORIES).toSet())
  }

  fun recordTheme(state: AlbumState, themeId: String): AlbumState {
    if (themeId.isBlank() || themeId in state.unlockedThemes) return state
    return state.copy(unlockedThemes = (state.unlockedThemes + themeId).take(EconomyConfig.MAX_UNLOCKED_THEMES).toSet())
  }

  fun retireAdultPet(
    state: AlbumState,
    name: String,
    species: PetSpecies,
    palette: SpeciesPalette,
    equippedAccessoryId: String,
    keepAccessory: Boolean,
    nowMillis: Long,
  ): AlbumState {
    val withStages = recordStage(state, species, EvolutionStage.ADULT)
    val kept = if (keepAccessory && equippedAccessoryId.isNotBlank()) equippedAccessoryId else ""
    val withAcc = if (kept.isNotBlank()) recordAccessory(withStages, kept) else withStages
    val entry = AlbumRetiredPet(
      id = "ret_${nowMillis}_${species.name}",
      name = name.trim().take(20).ifBlank { species.displayName },
      species = species,
      palette = palette,
      retiredAtMillis = nowMillis,
      keptAccessoryId = kept,
    )
    return withAcc.copy(
      retiredPets = (listOf(entry) + withAcc.retiredPets).take(EconomyConfig.MAX_RETIRED_PETS_SAVED)
    )
  }
}
