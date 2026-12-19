package com.aistudio.pocketpal.shared

/**
 * Centralized economy and progression tuning constants for PocketPal.
 * Adjust values here to rebalance ads, shop pricing, pet requests, goals, and album rewards.
 */
object EconomyConfig {
  // Rewarded ad placements (shared cap across ALL ad-coin claims per local calendar day)
  const val AD_COIN_DAILY_LIMIT = 3
  const val SHOP_AD_COINS_REWARD = 50
  const val SHOP_AD_HUNGER_BONUS = 12
  const val SHOP_AD_HAPPINESS_BONUS = 12
  const val MINIGAME_AD_COIN_MULTIPLIER = 2

  // New shop item prices
  const val ACC_PRICE_FLOWER_BOW = 300
  const val ACC_PRICE_WIZARD_HAT = 450
  const val ACC_PRICE_ANGEL_HALO = 600
  const val ACC_PRICE_ROYAL_CAPE = 800

  const val THEME_PRICE_LANTERN_GARDEN = 400
  const val THEME_PRICE_CLOUD_SANCTUARY = 650

  // Pet request pacing and rewards (virtual time)
  const val REQUEST_MIN_INTERVAL_MILLIS = 2L * 3_600_000L
  const val REQUEST_MAX_INTERVAL_MILLIS = 4L * 3_600_000L
  const val REQUEST_DURATION_MILLIS = 15L * 60_000L
  const val REQUEST_REWARD_COINS = 10
  const val REQUEST_HAPPINESS_BONUS = 15

  // Daily and weekly goals
  const val DAILY_GOAL_COUNT = 3
  const val WEEKLY_GOAL_COUNT = 1
  const val DAILY_GOAL_REWARD_MIN = 15
  const val DAILY_GOAL_REWARD_MAX = 30
  const val WEEKLY_GOAL_REWARD = 100

  // Daily goal targets & rewards
  const val DAILY_FEED_TARGET = 3
  const val DAILY_FEED_REWARD = 15
  const val DAILY_MINIGAME_TARGET = 2
  const val DAILY_MINIGAME_REWARD = 20
  const val DAILY_SCORE_TARGET = 12
  const val DAILY_SCORE_REWARD = 25
  const val DAILY_CLEAN_TARGET = 2
  const val DAILY_CLEAN_REWARD = 20
  const val DAILY_HATCH_TARGET = 1
  const val DAILY_HATCH_REWARD = 30

  // Weekly goal targets
  const val WEEKLY_FEED_TARGET = 15
  const val WEEKLY_MINIGAME_TARGET = 8
  const val WEEKLY_SCORE_TARGET = 20
  const val WEEKLY_CLEAN_TARGET = 6
  const val WEEKLY_HATCH_TARGET = 1

  // Album & retirement
  const val RETIRE_BONUS_COINS = 100
  const val MAX_RETIRED_PETS_SAVED = 60
  const val MAX_UNLOCKED_ACCESSORIES = 30
  const val MAX_UNLOCKED_THEMES = 20
}
