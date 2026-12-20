package com.aistudio.pocketpal.shared

/**
 * Single source of truth for all care, hunger, poop, hygiene, medicine, and sitter tuning numbers.
 */
object BalanceConfig {
  // General timing & caps
  const val MILLIS_PER_MINUTE = 60_000L
  const val MILLIS_PER_HOUR = 3_600_000L
  const val MILLIS_PER_DAY = 86_400_000L
  const val MAX_DECAY_ELAPSED_MILLIS = 24L * MILLIS_PER_HOUR

  // Hunger decay per hour (0–100 scale)
  const val HUNGER_DECAY_BABY_PER_HOUR = 10.0f
  const val HUNGER_DECAY_TEEN_PER_HOUR = 8.0f
  const val HUNGER_DECAY_ADULT_PER_HOUR = 6.0f
  const val SLEEP_HUNGER_DECAY_MULTIPLIER = 0.60

  // Other stat decay / recovery rates per hour
  const val HYGIENE_DECAY_PER_HOUR = 2.5
  const val HAPPINESS_DECAY_PER_HOUR = 2.5
  const val ENERGY_DECAY_PER_HOUR = 3.0
  const val SLEEP_ENERGY_RECOVERY_PER_HOUR = 18.0
  const val SICK_HEALTH_DROP_PER_HOUR = 3f
  const val SICK_INITIAL_HEALTH_DROP = 45
  const val SICK_MAX_INITIAL_HEALTH = 45
  const val SICK_MIN_HEALTH = 15

  const val MIN_HYGIENE = 10
  const val MIN_HAPPINESS = 15
  const val MIN_ENERGY = 10

  // Food hunger gains (base before stage scaling) — free items fill slowly, paid items fill fast
  const val FOOD_HUNGER_PLAIN_CRACKER = 10
  const val FOOD_HUNGER_CHICKEN = 42
  const val FOOD_HUNGER_RICE_BALL = 36
  const val FOOD_HUNGER_BERRY_TART = 32
  const val FOOD_HUNGER_PLAIN_WATER = 8
  const val FOOD_HUNGER_WARM_MILK = 34
  const val FOOD_HUNGER_BERRY_JUICE = 30
  const val FOOD_HUNGER_HERBAL_TEA = 28

  // Stage multipliers for food hunger restoration (Baby fills quickest, Adult needs most)
  const val FOOD_MULT_BABY = 1.45f
  const val FOOD_MULT_TEEN = 1.25f
  const val FOOD_MULT_ADULT = 1.10f

  // Poop mechanics (0..MAX_POOP_COUNT)
  const val MAX_POOP_COUNT = 4
  const val POOP_MIN_INTERVAL_MINUTES = 300 // 5 hours
  const val POOP_MAX_INTERVAL_MINUTES = 420 // 7 hours
  const val HYGIENE_PENALTY_PER_POOP = 15 // 4 poops -> max hygiene 40
  const val CLEAN_HAPPINESS_BONUS = 10 // awarded only on first clear in a session

  // Sickness & medicine severity meter (0..MAX_SICK_DOSES)
  const val POOP_SICK_DELAY_MILLIS = 90L * MILLIS_PER_MINUTE
  const val LOW_HUNGER_THRESHOLD = 40
  const val LOW_HUNGER_SICK_DELAY_MILLIS = 3L * MILLIS_PER_HOUR

  const val MAX_SICK_DOSES = 3
  const val SICK_DOSE_2_AFTER_MILLIS = 6L * MILLIS_PER_HOUR
  const val SICK_DOSE_3_AFTER_MILLIS = 24L * MILLIS_PER_HOUR
  const val HEALTH_PER_DOSE = 25
  const val HEALTH_ENERGY_BONUS = 10

  // LCD care animation timings
  const val CLEAN_ANIM_SWEEP_IN_MS = 520
  const val CLEAN_ANIM_SWEEP_OUT_MS = 500
  const val CLEAN_ANIM_FINISH_DELAY_MS = 180L
  const val HEALTH_REPEAT_WINDOW_MILLIS = 10_000L
  const val HEALTH_ANIM_INTRO_NORMAL_MS = 350L
  const val HEALTH_ANIM_STEP_NORMAL_MS = 420L
  const val HEALTH_ANIM_OUTRO_NORMAL_MS = 250L
  const val HEALTH_ANIM_INTRO_FAST_MS = 200L
  const val HEALTH_ANIM_STEP_FAST_MS = 275L
  const val HEALTH_ANIM_OUTRO_FAST_MS = 200L

  // Egg timing
  const val EGG_WAIT_MILLIS = 10_000L
  const val EGG_HATCH_ANIM_MILLIS = 5_000L
  const val EGG_EXPLOSION_MILLIS = 1_200L

  // Pet sitter
  const val SITTER_DURATION_MILLIS = 3L * MILLIS_PER_HOUR
  const val SITTER_COST_COINS = 40
  const val SITTER_MAX_HIRES_PER_DAY = 3
  const val SITTER_REMINDER_BEFORE_EXPIRY_MILLIS = 15L * MILLIS_PER_MINUTE
}
