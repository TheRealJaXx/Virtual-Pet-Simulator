package com.example

import com.aistudio.pocketpal.shared.AccessoryCatalog
import com.aistudio.pocketpal.shared.AdClaimQuotaEngine
import com.aistudio.pocketpal.shared.AlbumEngine
import com.aistudio.pocketpal.shared.AlbumState
import com.aistudio.pocketpal.shared.BalanceConfig
import com.aistudio.pocketpal.shared.DailyCheckInEngine
import com.aistudio.pocketpal.shared.EconomyConfig
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.FoodCatalog
import com.aistudio.pocketpal.shared.FoodCategory
import com.aistudio.pocketpal.shared.GoalMetric
import com.aistudio.pocketpal.shared.GoalsEngine
import com.aistudio.pocketpal.shared.GoalsState
import com.aistudio.pocketpal.shared.MiniGameEngine
import com.aistudio.pocketpal.shared.MiniGameQuota
import com.aistudio.pocketpal.shared.PetBehaviorEngine
import com.aistudio.pocketpal.shared.PetBehaviorState
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.PetEmote
import com.aistudio.pocketpal.shared.PetMoodTier
import com.aistudio.pocketpal.shared.PetReactionKind
import com.aistudio.pocketpal.shared.PetRequest
import com.aistudio.pocketpal.shared.PetRequestEngine
import com.aistudio.pocketpal.shared.PetRequestKind
import com.aistudio.pocketpal.shared.PetSitterEngine
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PetSpecies
import com.aistudio.pocketpal.shared.PetPoseTransform
import com.aistudio.pocketpal.shared.PetSpeciesTraits
import com.aistudio.pocketpal.shared.DogSpriteArt
import com.aistudio.pocketpal.shared.PetSheetAnim
import com.aistudio.pocketpal.shared.PixelSpriteAtlas
import com.aistudio.pocketpal.shared.ProceduralPetAnim
import com.aistudio.pocketpal.shared.RoomThemeCatalog
import com.aistudio.pocketpal.shared.resolvePetSheetAnim
import com.aistudio.pocketpal.shared.resolveProceduralPetAnim
import com.aistudio.pocketpal.shared.SitterHireMethod
import com.aistudio.pocketpal.shared.StatDecayEngine
import com.aistudio.pocketpal.shared.TamagotchiSelection
import com.example.data.PetProfile
import com.example.notifications.PetNotificationPolicy
import com.google.firebase.Timestamp
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun careActionsAndFoodGrantZeroCoins() {
    val start = PetSnapshot(
      stage = EvolutionStage.BABY,
      coins = 40,
      hunger = 50,
      poopCount = 1,
      sick = true,
      sickDosesRemaining = 1,
      health = 35,
      education = 40,
      music = 40,
      createdAtMillis = 1_000_000L,
      updatedAtMillis = 1_000_000L,
    )
    for (action in PetCareAction.entries) {
      val outcome = StatDecayEngine.applyCareAction(start, action, 1_001_000L)
      assertEquals("Care action ${action.name} must grant 0 coins", 0, outcome.coinsGained)
      assertEquals(40, outcome.updated.coins)
    }
    val chicken = FoodCatalog.findById("chicken")!!
    assertEquals(3, chicken.priceCoins)
    val feedOutcome = StatDecayEngine.applyFoodItem(start, chicken, 1_001_000L)
    assertEquals(-3, feedOutcome.coinsGained)
    assertEquals(37, feedOutcome.updated.coins)

    val freeCracker = FoodCatalog.findById("plain_cracker")!!
    assertEquals(0, freeCracker.priceCoins)
    val freeOutcome = StatDecayEngine.applyFoodItem(start.copy(coins = 0), freeCracker, 1_001_000L)
    assertEquals(0, freeOutcome.coinsGained)
    assertEquals(0, freeOutcome.updated.coins)
    assertTrue("Free basic snack must still feed the pet at 0 coins", freeOutcome.updated.hunger > start.hunger)
  }

  @Test
  fun lightSwitchStaysAsleepEvenAtFullEnergy() {
    val start = 10_000_000_000L
    val awake = PetSnapshot(
      species = PetSpecies.FISH,
      stage = EvolutionStage.BABY,
      energy = 100,
      sleeping = false,
      lastPoopAtMillis = start,
      createdAtMillis = start,
      updatedAtMillis = start,
    )
    val sleeping = StatDecayEngine.applyCareAction(awake, PetCareAction.SLEEP, start + 1_000L).updated
    assertTrue("SLEEP must set sleeping=true", sleeping.sleeping)

    val stillSleepingAfterHours = StatDecayEngine.applyElapsedDecay(sleeping, start + 6 * 3_600_000L)
    assertTrue("Pet must stay sleeping until light is turned back on", stillSleepingAfterHours.sleeping)

    val woken = StatDecayEngine.applyCareAction(stillSleepingAfterHours, PetCareAction.WAKE, start + 7 * 3_600_000L).updated
    assertFalse("WAKE must set sleeping=false", woken.sleeping)
  }

  @Test
  fun completeEggHatchPromotesEggToBabyWithSpeciesPreserved() {
    val start = 5_000_000_000L
    val egg = PetSnapshot(
      name = "Pip",
      species = PetSpecies.RABBIT,
      stage = EvolutionStage.EGG,
      coins = 60,
      createdAtMillis = start,
      updatedAtMillis = start,
    )
    assertNotNull(egg.needRefusalReason(TamagotchiSelection.FEEDING))

    assertEquals(10_000L, PetSnapshot.EGG_WAIT_MILLIS)
    assertEquals(5_000L, PetSnapshot.EGG_HATCH_ANIM_MILLIS)
    assertTrue(PetSnapshot.EGG_EXPLOSION_MILLIS > 0L)
    val outcome = StatDecayEngine.completeEggHatch(egg, start + PetSnapshot.EGG_TOTAL_HATCH_MILLIS)
    assertEquals(EvolutionStage.BABY, outcome.updated.stage)
    assertEquals(PetSpecies.RABBIT, outcome.updated.species)
    assertEquals(0, outcome.coinsGained)
    assertEquals(60, outcome.updated.coins)
    assertEquals(100, outcome.updated.health)
    assertEquals(100, outcome.updated.energy)
    assertEquals(0, outcome.updated.hunger)
    assertEquals(0, outcome.updated.hygiene)
    assertEquals(0, outcome.updated.happiness)
    assertEquals(0, outcome.updated.education)
    assertEquals(0, outcome.updated.music)
  }

  @Test
  fun allSixteenSpeciesAndEggGridsHaveExactDimensionsAndValidTokens() {
    assertEquals(16, PetSpecies.entries.size)
    assertTrue(PetSpecies.entries.contains(PetSpecies.ALIEN))
    assertTrue(PetSpecies.entries.contains(PetSpecies.UNICORN))
    assertTrue(PetSpecies.entries.contains(PetSpecies.FROG))
    assertEquals(3, PetSnapshot.MAX_PET_SLOTS)
    assertEquals(listOf("primary", "slot_2", "slot_3"), PetSnapshot.PET_SLOT_IDS)
    val accessoryIds = AccessoryCatalog.items.map { it.id }
    assertEquals(10, accessoryIds.size)
    for (id in accessoryIds) {
      val overlay = PixelSpriteAtlas.accessoryOverlay(id)
      assertNotNull("Missing accessory overlay for $id", overlay)
      assertEquals(24, overlay!!.size)
      overlay.forEach { assertEquals(24, it.length) }
    }
    for (species in PetSpecies.entries) {
      for (stage in EvolutionStage.entries) {
        val expectedDim = if (stage == EvolutionStage.EGG) 16 else 32
        for (frame in 0..1) {
          for (crack in 0..2) {
            val grid = PixelSpriteAtlas.baseGrid(stage, frame, sleeping = false, species = species, eggCrackLevel = crack)
            assertEquals("$species $stage grid must have $expectedDim rows", expectedDim, grid.size)
            grid.forEachIndexed { idx, row ->
              assertEquals("$species $stage frame=$frame crack=$crack row=$idx must have width $expectedDim", expectedDim, row.length)
              row.forEach { ch ->
                if (ch != '.') {
                  assertNotNull(
                    "Unknown pixel token '$ch' in $species $stage",
                    PixelSpriteAtlas.resolvePixelArgb(ch, species.defaultPalette, sleeping = false, accessoryColor = 0xFFE06D53L, species = species),
                  )
                }
              }
            }
          }
        }
        if (stage != EvolutionStage.EGG) {
          val frame0 = PixelSpriteAtlas.baseGrid(stage, frame = 0, sleeping = false, species = species)
          val frame1 = PixelSpriteAtlas.baseGrid(stage, frame = 1, sleeping = false, species = species)
          assertNotEquals("$species $stage must animate between frame 0 and frame 1", frame0, frame1)
        }
      }
    }
    assertEquals(16, PixelSpriteAtlas.randomQuestionGrid.size)
    PixelSpriteAtlas.randomQuestionGrid.forEach { assertEquals(16, it.length) }
  }

  @Test
  fun everySpeciesHasTwoDistinctThemedMiniGamesAcrossEngines() {
    val allEngines = mutableSetOf<com.aistudio.pocketpal.shared.MiniGameEngine>()
    val allIds = mutableSetOf<String>()
    for (species in PetSpecies.entries) {
      val games = com.aistudio.pocketpal.shared.PetMiniGameCatalog.gamesFor(species)
      assertEquals("$species must have 2 mini-games", 2, games.size)
      assertNotEquals("$species games should use distinct engines", games[0].engine, games[1].engine)
      assertNotEquals("$species games should have distinct titles", games[0].title, games[1].title)
      for (g in games) {
        assertTrue(g.id.isNotBlank())
        assertTrue(g.title.isNotBlank())
        assertTrue(g.tagline.isNotBlank())
        assertTrue("Duplicate mini-game id ${g.id}", allIds.add(g.id))
        allEngines.add(g.engine)
      }
    }
    assertEquals(
      com.aistudio.pocketpal.shared.MiniGameEngine.entries.toSet(),
      allEngines,
    )
  }

  @Test
  fun babyNeedsLessFoodPerFeedButGetsHungryFasterThanOlderStages() {
    val start = 10_000_000_000L
    val chicken = FoodCatalog.findById("chicken")!!
    val baby = PetSnapshot(stage = EvolutionStage.BABY, hunger = 20, lastPoopAtMillis = start, createdAtMillis = start, updatedAtMillis = start)
    val teen = baby.copy(stage = EvolutionStage.TEEN)
    val adult = baby.copy(stage = EvolutionStage.ADULT)

    val babyGain = StatDecayEngine.hungerGainForStage(chicken.hungerGain, EvolutionStage.BABY)
    val teenGain = StatDecayEngine.hungerGainForStage(chicken.hungerGain, EvolutionStage.TEEN)
    val adultGain = StatDecayEngine.hungerGainForStage(chicken.hungerGain, EvolutionStage.ADULT)
    assertTrue("Baby should fill up with less food than Teen", babyGain > teenGain)
    assertTrue("Teen should fill up with less food than Adult", teenGain > adultGain)

    val afterFourHours = start + 4 * 3_600_000L
    val babyAfter = StatDecayEngine.applyElapsedDecay(baby.copy(hunger = 80), afterFourHours)
    val teenAfter = StatDecayEngine.applyElapsedDecay(teen.copy(hunger = 80), afterFourHours)
    val adultAfter = StatDecayEngine.applyElapsedDecay(adult.copy(hunger = 80), afterFourHours)
    assertTrue("Baby should get hungry faster than Teen", babyAfter.hunger < teenAfter.hunger)
    assertTrue("Teen should get hungry faster than Adult", teenAfter.hunger < adultAfter.hunger)
  }

  @Test
  fun poopSpawnsThreeToFiveTimesPerDayAndCausesSicknessAfterNinetyMinutes() {
    assertEquals(90L * 60_000L, PetSnapshot.POOP_SICK_DELAY_MILLIS)
    val start = 10_000_000_000L
    val petWithPoop = PetSnapshot(
      stage = EvolutionStage.BABY,
      hunger = 100,
      poopCount = 1,
      poopCreatedAtMillis = start,
      lastPoopAtMillis = start,
      createdAtMillis = start,
      updatedAtMillis = start,
    )
    // After 89 minutes while active -> NOT sick yet
    val atEightyNine = StatDecayEngine.applyElapsedDecay(petWithPoop, start + 89L * 60_000L)
    assertFalse("Poop < 90 minutes must not make pet sick", atEightyNine.sick)

    // After 91 minutes while active -> sick (1 dose)
    val atNinetyOne = StatDecayEngine.applyElapsedDecay(petWithPoop, start + 91L * 60_000L)
    assertTrue("Poop > 90 minutes while active should make pet sick", atNinetyOne.sick)
    assertEquals(1, atNinetyOne.sickDosesRemaining)

    // Overnight absence: user closes app right as poop spawns, sleeps 8 hours -> NOT sick from absence alone
    val afterOvernight = StatDecayEngine.applyElapsedDecay(
      snapshot = petWithPoop,
      nowMillis = start + 8 * 3_600_000L,
      lastActiveAtMillis = start,
    )
    assertFalse("Pet must not become sick purely from being away overnight", afterOvernight.sick)

    // User left poop sitting 20m while in app, then closed app overnight -> sick (20m + 90m > 90m)
    val ignoredThenAway = StatDecayEngine.applyElapsedDecay(
      snapshot = petWithPoop,
      nowMillis = start + 8 * 3_600_000L,
      lastActiveAtMillis = start + 20L * 60_000L,
    )
    assertTrue("20m in-use exposure + 90m capped absence should trigger sickness", ignoredThenAway.sick)

    // Poop spawning from scratch over 8 hours
    val cleanPet = petWithPoop.copy(poopCount = 0, poopCreatedAtMillis = 0L)
    val spawned = StatDecayEngine.applyElapsedDecay(cleanPet, start + 8 * 3_600_000L)
    assertTrue("Poop should spawn within 8 hours", spawned.poopPresent)
    assertTrue(spawned.poopCount >= 1)

    val cleaned = StatDecayEngine.applyCareAction(atNinetyOne, PetCareAction.CLEAN, start + 92L * 60_000L).updated
    assertEquals(0, cleaned.poopCount)
    assertFalse(cleaned.poopPresent)
    assertTrue("Cleaning poop alone does not cure existing sickness", cleaned.sick)

    val healed = StatDecayEngine.applyCareAction(cleaned, PetCareAction.HEALTH, start + 93L * 60_000L).updated
    assertFalse(healed.sick)
    assertEquals(0, healed.sickDosesRemaining)
    assertEquals(100, healed.health)
  }

  @Test
  fun tenTwentyMinuteIntervalsMatchSingleTwoHundredMinuteDecay() {
    val start = 20_000_000_000L
    val initial = PetSnapshot(
      stage = EvolutionStage.BABY,
      hunger = 100,
      hygiene = 100,
      happiness = 100,
      energy = 100,
      lastPoopAtMillis = start + 24L * 3_600_000L,
      createdAtMillis = start,
      updatedAtMillis = start,
    )

    var stepped = initial
    val stepMs = 20L * 60_000L
    for (i in 1..10) {
      stepped = StatDecayEngine.applyElapsedDecay(stepped, start + i * stepMs)
    }

    val single = StatDecayEngine.applyElapsedDecay(initial, start + 200L * 60_000L)

    assertEquals("Hunger drop must match across 10x20m vs 1x200m", single.hunger, stepped.hunger)
    assertEquals("Hygiene drop must match across 10x20m vs 1x200m", single.hygiene, stepped.hygiene)
    assertEquals("Happiness drop must match across 10x20m vs 1x200m", single.happiness, stepped.happiness)
    assertEquals("Energy drop must match across 10x20m vs 1x200m", single.energy, stepped.energy)

    // Verify 24h effective cap still clamps decay
    val afterTwoDays = StatDecayEngine.applyElapsedDecay(initial, start + 48L * 3_600_000L)
    val afterOneDay = StatDecayEngine.applyElapsedDecay(initial, start + 24L * 3_600_000L)
    assertEquals(afterOneDay.hygiene, afterTwoDays.hygiene)
    assertEquals(afterOneDay.happiness, afterTwoDays.happiness)
  }

  @Test
  fun dailyCheckInEscalatesOverSevenDaysAndResetsWhenDayMissed() {
    val day1 = DailyCheckInEngine.evaluate(currentStreak = 0, lastCheckInEpochDay = 0, todayEpochDay = 100)!!
    assertEquals(1, day1.dayInCycle)
    assertEquals(1, day1.newStreak)
    assertEquals(10, day1.coinsAwarded)
    assertFalse(day1.wasReset)

    // Claiming twice on the same day returns null
    assertNull(DailyCheckInEngine.evaluate(currentStreak = 1, lastCheckInEpochDay = 100, todayEpochDay = 100))

    val day2 = DailyCheckInEngine.evaluate(currentStreak = 1, lastCheckInEpochDay = 100, todayEpochDay = 101)!!
    assertEquals(2, day2.dayInCycle)
    assertEquals(15, day2.coinsAwarded)

    val day7 = DailyCheckInEngine.evaluate(currentStreak = 6, lastCheckInEpochDay = 105, todayEpochDay = 106)!!
    assertEquals(7, day7.dayInCycle)
    assertEquals(60, day7.coinsAwarded)

    // Day 8 wraps cycle back to day 1 reward while keeping streak incrementing
    val day8 = DailyCheckInEngine.evaluate(currentStreak = 7, lastCheckInEpochDay = 106, todayEpochDay = 107)!!
    assertEquals(1, day8.dayInCycle)
    assertEquals(8, day8.newStreak)
    assertEquals(10, day8.coinsAwarded)

    // Missing a day resets streak back to 1
    val reset = DailyCheckInEngine.evaluate(currentStreak = 5, lastCheckInEpochDay = 100, todayEpochDay = 102)!!
    assertEquals(1, reset.newStreak)
    assertEquals(1, reset.dayInCycle)
    assertTrue(reset.wasReset)
  }

  @Test
  fun miniGameQuotaCapsAtFivePaidPlaysPerHourWithCooldown() {
    val now = 50_000_000_000L
    val plays = listOf(
      now - 50 * 60_000L,
      now - 40 * 60_000L,
      now - 30 * 60_000L,
      now - 20 * 60_000L,
      now - 10 * 60_000L,
    )
    val capped = MiniGameQuota.status(plays, now)
    assertTrue(capped.isOnCooldown)
    assertEquals(0, capped.remainingPaidPlays)
    assertEquals(10 * 60_000L, capped.cooldownMillis)
    assertEquals("10m", MiniGameQuota.formatCooldown(capped.cooldownMillis))

    val afterOneExpires = MiniGameQuota.status(plays, now + 11 * 60_000L)
    assertFalse(afterOneExpires.isOnCooldown)
    assertEquals(1, afterOneExpires.remainingPaidPlays)
  }

  @Test
  fun foodCatalogHasExactPricesAndFreeOptionsInBothCategories() {
    assertEquals(3, FoodCatalog.findById("chicken")!!.priceCoins)
    assertEquals(3, FoodCatalog.findById("rice_ball")!!.priceCoins)
    assertEquals(6, FoodCatalog.findById("berry_tart")!!.priceCoins)
    assertEquals(3, FoodCatalog.findById("warm_milk")!!.priceCoins)
    assertEquals(5, FoodCatalog.findById("berry_juice")!!.priceCoins)
    assertEquals(5, FoodCatalog.findById("herbal_tea")!!.priceCoins)
    assertTrue(FoodCatalog.forCategory(FoodCategory.SNACKS).any { it.priceCoins == 0 })
    assertTrue(FoodCatalog.forCategory(FoodCategory.DRINKS).any { it.priceCoins == 0 })

    listOf("plain_cracker", "plain_water").forEach { id ->
      val grid = PixelSpriteAtlas.foodOrPropGrid(id)
      assertEquals(12, grid.size)
      grid.forEach { assertEquals(12, it.length) }
    }
  }

  @Test
  fun notificationPolicyEnforcesQuietHoursAndDailyCap() {
    assertTrue(PetNotificationPolicy.isQuietHours(22))
    assertTrue(PetNotificationPolicy.isQuietHours(23))
    assertTrue(PetNotificationPolicy.isQuietHours(0))
    assertTrue(PetNotificationPolicy.isQuietHours(7))
    assertFalse(PetNotificationPolicy.isQuietHours(8))
    assertFalse(PetNotificationPolicy.isQuietHours(21))

    assertTrue(PetNotificationPolicy.canSendToday(0))
    assertTrue(PetNotificationPolicy.canSendToday(2))
    assertFalse(PetNotificationPolicy.canSendToday(3))

    val now = 10_000_000L
    val readyEgg = PetSnapshot(name = "Pip", stage = EvolutionStage.EGG)
    assertNotNull(PetNotificationPolicy.evaluateAlert(readyEgg, now - PetSnapshot.EGG_TOTAL_HATCH_MILLIS, now))

    val hungryPet = PetSnapshot(name = "Pip", stage = EvolutionStage.BABY, hunger = 35)
    assertNotNull(PetNotificationPolicy.evaluateAlert(hungryPet, 0L, now))

    val happyPet = PetSnapshot(name = "Pip", stage = EvolutionStage.BABY, hunger = 80, poopCount = 0, sick = false)
    assertNull(PetNotificationPolicy.evaluateAlert(happyPet, 0L, now))
  }

  @Test
  fun lowHungerForThreeHoursTriggersSickness() {
    val start = 10_000_000_000L
    val hungryPet = PetSnapshot(
      stage = EvolutionStage.BABY,
      hunger = 30,
      lowHungerSinceMillis = start,
      lastPoopAtMillis = start + 2 * 3_600_000L,
      createdAtMillis = start,
      updatedAtMillis = start,
    )
    val beforeThreeHours = StatDecayEngine.applyElapsedDecay(hungryPet, start + 2 * 3_600_000L + 50 * 60_000L)
    assertFalse(beforeThreeHours.sick)

    val atThreeHours = StatDecayEngine.applyElapsedDecay(hungryPet, start + 3 * 3_600_000L)
    assertTrue("Hunger < 40% for 3 hours must trigger sickness", atThreeHours.sick)
  }

  @Test
  fun needRefusalReasonsPreventUnnecessaryCare() {
    val satisfiedPet = PetSnapshot(
      stage = EvolutionStage.BABY,
      hunger = 95,
      poopCount = 0,
      sick = false,
      education = 96,
      music = 96,
    )
    assertNotNull(satisfiedPet.needRefusalReason(TamagotchiSelection.FEEDING))
    assertNotNull(satisfiedPet.needRefusalReason(TamagotchiSelection.CLEANUP))
    assertNotNull(satisfiedPet.needRefusalReason(TamagotchiSelection.HEALTH))
    assertNotNull(satisfiedPet.needRefusalReason(TamagotchiSelection.EDUCATION))
    assertNotNull(satisfiedPet.needRefusalReason(TamagotchiSelection.MUSIC))
    assertNull(satisfiedPet.needRefusalReason(TamagotchiSelection.LIGHT))
    assertNull(satisfiedPet.needRefusalReason(TamagotchiSelection.PLAYING))
    assertNull(satisfiedPet.needRefusalReason(TamagotchiSelection.SHOP))
    assertNull(satisfiedPet.needRefusalReason(TamagotchiSelection.STATS))
    assertNull(satisfiedPet.needRefusalReason(TamagotchiSelection.SITTER))
    val egg = satisfiedPet.copy(stage = EvolutionStage.EGG)
    assertNotNull(egg.needRefusalReason(TamagotchiSelection.SITTER))
    assertEquals(5, TamagotchiSelection.topSlots.size)
    assertEquals(5, TamagotchiSelection.bottomSlots.size)
    assertEquals(TamagotchiSelection.SITTER, TamagotchiSelection.bottomSlots.last())
  }

  @Test
  fun resetPinValidationAndVerification() {
    assertNotNull(com.aistudio.pocketpal.shared.ResetPinCrypto.validateNewPin("123", "123"))
    assertNotNull(com.aistudio.pocketpal.shared.ResetPinCrypto.validateNewPin("123456789", "123456789"))
    assertNotNull(com.aistudio.pocketpal.shared.ResetPinCrypto.validateNewPin("12ab", "12ab"))
    assertNotNull(com.aistudio.pocketpal.shared.ResetPinCrypto.validateNewPin("1234", "4321"))
    assertNull(com.aistudio.pocketpal.shared.ResetPinCrypto.validateNewPin("2580", "2580"))

    val first = com.aistudio.pocketpal.shared.ResetPinCrypto.hashNewPin("2580")
    val second = com.aistudio.pocketpal.shared.ResetPinCrypto.hashNewPin("2580")
    assertNotEquals("Salted hashes must differ across invocations", first.saltHex, second.saltHex)
    assertNotEquals("Salted hashes must differ across invocations", first.hashHex, second.hashHex)
    assertEquals(64, first.hashHex.length)

    assertTrue(com.aistudio.pocketpal.shared.ResetPinCrypto.verifyPin("2580", first.saltHex, first.hashHex))
    assertFalse(com.aistudio.pocketpal.shared.ResetPinCrypto.verifyPin("0000", first.saltHex, first.hashHex))
    assertFalse(com.aistudio.pocketpal.shared.ResetPinCrypto.verifyPin("", first.saltHex, first.hashHex))
  }

  @Test
  fun devClockCheatDetectorMatchesExactKonamiSequence() {
    val detector = com.aistudio.pocketpal.shared.DevClockCheatDetector()
    // Extra UP at the start must still recover cleanly
    assertFalse(detector.onInput(com.aistudio.pocketpal.shared.CheatInput.SWIPE_DOWN))
    assertFalse(detector.onInput(com.aistudio.pocketpal.shared.CheatInput.SWIPE_UP))

    val exact = com.aistudio.pocketpal.shared.DevClockCheatDetector.TARGET_SEQUENCE
    exact.forEachIndexed { idx, input ->
      val result = detector.onInput(input)
      if (idx == exact.lastIndex) {
        assertTrue("Final ENTER input must unlock time travel backdoor", result)
      } else {
        assertFalse("Intermediate step $idx must not unlock", result)
      }
    }
    assertEquals(0, detector.currentProgress)

    // Wrong button before ENTER resets cleanly without unlocking
    for (i in 0 until exact.lastIndex) {
      assertFalse(detector.onInput(exact[i]))
    }
    assertFalse(detector.onInput(com.aistudio.pocketpal.shared.CheatInput.BTN_BACK))
    assertEquals(0, detector.currentProgress)
  }

  @Test
  fun sickEffectGridsAndTintAreValid() {
    val waveGrids = listOf(PixelSpriteAtlas.sickWavesFrame0, PixelSpriteAtlas.sickWavesFrame1)
    for (grid in waveGrids) {
      assertEquals(12, grid.size)
      grid.forEach { row ->
        assertEquals(12, row.length)
        row.forEach { ch ->
          if (ch != '.') assertNotNull("Unknown wave pixel '$ch'", PixelSpriteAtlas.resolveSickEffectArgb(ch))
        }
      }
    }
    assertNotEquals(waveGrids[0], waveGrids[1])

    val thermGrids = listOf(PixelSpriteAtlas.sickThermometerFrame0, PixelSpriteAtlas.sickThermometerFrame1)
    for (grid in thermGrids) {
      assertEquals(16, grid.size)
      grid.forEach { row ->
        assertEquals(12, row.length)
        row.forEach { ch ->
          if (ch != '.') assertNotNull("Unknown thermometer pixel '$ch'", PixelSpriteAtlas.resolveSickEffectArgb(ch))
        }
      }
    }
    assertNotEquals(thermGrids[0], thermGrids[1])

    val outline = 0xFF141424L
    assertEquals(outline, PixelSpriteAtlas.applySickTint(outline, 'O'))
    val body = 0xFFF49D37L
    assertNotEquals("Body color should tint subtly when sick", body, PixelSpriteAtlas.applySickTint(body, 'B'))
  }

  @Test
  fun petSitterCoversFirstThreeHoursOfEightHourAbsence() {
    val start = 30_000_000_000L
    val threeHours = 3L * 3_600_000L
    val eightHours = 8L * 3_600_000L
    val fiveHours = 5L * 3_600_000L

    val baseline = PetSnapshot(
      name = "Mochi",
      stage = EvolutionStage.BABY,
      coins = 80,
      hunger = 100,
      hygiene = 100,
      happiness = 100,
      energy = 100,
      health = 100,
      poopCount = 0,
      lastPoopAtMillis = start,
      createdAtMillis = start,
      updatedAtMillis = start,
    )

    // Hire sitter for 3 hours using coins (40c)
    val hired = PetSitterEngine.hireSitter(
      snapshot = baseline,
      method = SitterHireMethod.COINS,
      nowMillis = start,
      todayEpochDay = 500,
    ).getOrThrow()
    assertEquals(40, hired.updated.coins)
    assertEquals(-40, hired.coinsGained)
    assertEquals(start + threeHours, hired.updated.sitterUntilMillis)
    assertEquals(1, hired.updated.sitterHiresToday)
    assertTrue(hired.updated.isSitterActive(start + 1_000L))
    assertFalse(hired.updated.isSitterActive(start + threeHours))

    // After 8h absence: exact 5h of decay across hunger/hygiene/happiness/energy
    val withSitterAfter8h = StatDecayEngine.applyElapsedDecay(hired.updated, start + eightHours)
    val plainFiveHours = StatDecayEngine.applyElapsedDecay(
      baseline.copy(
        updatedAtMillis = start + threeHours,
        lastPoopAtMillis = start + threeHours,
      ),
      start + fiveHours + threeHours,
    )
    assertEquals("Hunger must match 5h uncovered decay", plainFiveHours.hunger, withSitterAfter8h.hunger)
    assertEquals("Hygiene must match 5h uncovered decay", plainFiveHours.hygiene, withSitterAfter8h.hygiene)
    assertEquals("Happiness must match 5h uncovered decay", plainFiveHours.happiness, withSitterAfter8h.happiness)
    assertEquals("Energy must match 5h uncovered decay", plainFiveHours.energy, withSitterAfter8h.energy)

    // Poop must NOT spawn or trigger poop sickness during covered 3h window
    val nearPoopPet = hired.updated.copy(lastPoopAtMillis = start - 4L * 3_600_000L)
    val endOfCovered = StatDecayEngine.applyElapsedDecay(nearPoopPet, start + threeHours)
    assertFalse("No poop should spawn during sitter coverage", endOfCovered.poopPresent)
    assertFalse("No poop sickness during sitter coverage", endOfCovered.sick)
    assertEquals(start - 3_600_000L, endOfCovered.lastPoopAtMillis)

    // Already-sick pet stays sick and health does NOT drop during covered 3h window
    val sickCovered = hired.updated.copy(sick = true, health = 40)
    val sickAfterCovered = StatDecayEngine.applyElapsedDecay(sickCovered, start + threeHours)
    assertTrue("Already-sick pet must remain sick", sickAfterCovered.sick)
    assertEquals("Health must not drop during covered 3h window", 40, sickAfterCovered.health)

    // Over 8h, already-sick pet loses health only for the 5h uncovered window (floor(5 * 3) = 15)
    val sickAfter8h = StatDecayEngine.applyElapsedDecay(sickCovered, start + eightHours)
    assertTrue("Already-sick pet stays sick after sitter leaves", sickAfter8h.sick)
    assertEquals(25, sickAfter8h.health)

    // Sleeping pet still recovers energy while sitter is active
    val sleepy = hired.updated.copy(sleeping = true, energy = 20)
    val rested = StatDecayEngine.applyElapsedDecay(sleepy, start + 2L * 3_600_000L)
    assertEquals(56, rested.energy)

    // Fractional decay preserved cleanly across sitter window split
    val splitFractional = StatDecayEngine.applyElapsedDecay(
      hired.updated.copy(
        sitterUntilMillis = start + 10L * 60_000L,
        unconsumedHygieneMs = 20L * 60_000L,
      ),
      start + 30L * 60_000L,
    )
    // Hygiene rate = 2.5/hr (24m per 1 drop). 20m leftover + 20m uncovered = 40m -> 1 drop, 16m leftover
    assertEquals(99, splitFractional.hygiene)
    assertEquals(16L * 60_000L, splitFractional.unconsumedHygieneMs)
  }

  @Test
  fun petSitterLimitsNotificationsAndSpriteAreValid() {
    val start = 40_000_000_000L
    val egg = PetSnapshot(name = "Pip", stage = EvolutionStage.EGG, coins = 100)
    assertTrue(PetSitterEngine.hireSitter(egg, SitterHireMethod.AD, start, 500).isFailure)

    val active = PetSnapshot(
      name = "Pip",
      stage = EvolutionStage.BABY,
      coins = 100,
      hunger = 10,
      poopCount = 1,
      sick = true,
      sickDosesRemaining = 1,
      sitterUntilMillis = start + PetSnapshot.SITTER_DURATION_MILLIS,
      sitterHiresToday = 1,
      sitterHireEpochDay = 500,
    )
    assertTrue("Cannot hire while sitter is active", PetSitterEngine.hireSitter(active, SitterHireMethod.AD, start + 1_000L, 500).isFailure)

    val maxed = active.copy(sitterUntilMillis = 0L, sitterHiresToday = 3, sitterHireEpochDay = 500)
    assertTrue("Daily cap of 3 hires enforced", PetSitterEngine.hireSitter(maxed, SitterHireMethod.AD, start, 500).isFailure)
    assertTrue("Cap resets on next local calendar day", PetSitterEngine.hireSitter(maxed, SitterHireMethod.AD, start, 501).isSuccess)

    // Notifications suppressed while sitter active
    assertNull(PetNotificationPolicy.evaluateAlert(active, 0L, start + 1_000L))
    // Ending-soon reminder scheduled 15 minutes before expiry
    assertEquals(
      PetSnapshot.SITTER_DURATION_MILLIS - PetSnapshot.SITTER_REMINDER_BEFORE_EXPIRY_MILLIS,
      PetNotificationPolicy.sitterEndingSoonDelayMillis(active.sitterUntilMillis, start),
    )
    assertNull(PetNotificationPolicy.sitterEndingSoonDelayMillis(active.sitterUntilMillis, active.sitterUntilMillis - 5 * 60_000L))

    // Pixel sitter sprite grid is strictly 12x12
    val sitterGrid = PixelSpriteAtlas.foodOrPropGrid("pet_sitter")
    assertEquals(12, sitterGrid.size)
    sitterGrid.forEach { assertEquals(12, it.length) }
  }

  @Test
  fun dailyAdCoinClaimCapBlocksFourthClaimAndResetsNextDay() {
    assertEquals(3, EconomyConfig.AD_COIN_DAILY_LIMIT)
    val day = 1_200

    val initial = AdClaimQuotaEngine.status(claimsUsed = 0, storedEpochDay = day, todayEpochDay = day)
    assertEquals(3, initial.remainingClaimsToday)
    assertTrue(initial.canClaimToday)

    val claim1 = AdClaimQuotaEngine.recordClaim(0, day, day)!!
    assertEquals(1, claim1.claimsUsedToday)
    assertEquals(2, claim1.remainingClaimsToday)

    val claim2 = AdClaimQuotaEngine.recordClaim(claim1.claimsUsedToday, claim1.epochDay, day)!!
    val claim3 = AdClaimQuotaEngine.recordClaim(claim2.claimsUsedToday, claim2.epochDay, day)!!
    assertEquals(3, claim3.claimsUsedToday)
    assertEquals(0, claim3.remainingClaimsToday)
    assertFalse(claim3.canClaimToday)

    // 4th claim on the same day must be rejected
    assertNull(AdClaimQuotaEngine.recordClaim(claim3.claimsUsedToday, claim3.epochDay, day))

    // Next local calendar day resets cleanly
    val nextDay = AdClaimQuotaEngine.status(claim3.claimsUsedToday, claim3.epochDay, day + 1)
    assertEquals(0, nextDay.claimsUsedToday)
    assertEquals(3, nextDay.remainingClaimsToday)
    assertTrue(AdClaimQuotaEngine.recordClaim(claim3.claimsUsedToday, claim3.epochDay, day + 1) != null)
  }

  @Test
  fun goalsGenerateProgressClaimAndResetByDayAndWeek() {
    val monday = 20_000
    val fresh = GoalsEngine.refreshIfNeeded(GoalsState(), todayEpochDay = monday)
    assertEquals(3, fresh.dailyGoals.size)
    assertNotNull(fresh.weeklyGoal)
    fresh.dailyGoals.forEach { g ->
      assertTrue("Daily reward ${g.rewardCoins} must be in 15..30", g.rewardCoins in 15..30)
    }
    assertEquals(100, fresh.weeklyGoal!!.rewardCoins)

    // Progress a matching metric to completion and claim once
    val firstDaily = fresh.dailyGoals.first()
    val progressed = when (firstDaily.metric) {
      GoalMetric.MINIGAME_ENGINE_SCORE -> GoalsEngine.recordEvent(
        fresh,
        monday,
        firstDaily.metric,
        amount = firstDaily.target,
        engineName = firstDaily.engineName,
        isHighScore = true,
      )
      else -> GoalsEngine.recordEvent(
        fresh,
        monday,
        firstDaily.metric,
        amount = firstDaily.target,
      )
    }
    val readyGoal = progressed.dailyGoals.first { it.id == firstDaily.id }
    assertTrue(readyGoal.canClaim)

    val (afterClaim, claimed) = GoalsEngine.claimGoal(progressed, monday, firstDaily.id)
    assertNotNull(claimed)
    assertEquals(firstDaily.rewardCoins, claimed!!.rewardCoins)
    assertTrue(afterClaim.dailyGoals.first { it.id == firstDaily.id }.claimed)

    // Cannot claim twice
    val (_, secondAttempt) = GoalsEngine.claimGoal(afterClaim, monday, firstDaily.id)
    assertNull(secondAttempt)

    // Next day resets daily goals while keeping the same weekly goal when within the same week
    val nextDay = monday + 1
    val afterNextDay = GoalsEngine.refreshIfNeeded(afterClaim, nextDay)
    assertNotEquals(afterClaim.dailyGoals.map { it.id }, afterNextDay.dailyGoals.map { it.id })
    if (GoalsEngine.localEpochWeek(nextDay) == GoalsEngine.localEpochWeek(monday)) {
      assertEquals(afterClaim.weeklyGoal?.id, afterNextDay.weeklyGoal?.id)
    }

    // Seven days later resets the weekly goal as well
    val nextWeek = GoalsEngine.refreshIfNeeded(afterClaim, monday + 7)
    assertNotEquals(afterClaim.weeklyGoal?.id, nextWeek.weeklyGoal?.id)
  }

  @Test
  fun petRequestIntervalsExpiryAndMatchingWork() {
    for (seed in 1L..20L) {
      val interval = PetRequestEngine.nextIntervalMillis(seed)
      assertTrue("Interval $interval must be >= 2h", interval >= EconomyConfig.REQUEST_MIN_INTERVAL_MILLIS)
      assertTrue("Interval $interval must be <= 4h", interval <= EconomyConfig.REQUEST_MAX_INTERVAL_MILLIS)
    }

    val now = 100_000_000L
    val foodReq = PetRequest(
      id = "r1",
      kind = PetRequestKind.FOOD,
      foodId = "chicken",
      createdAtMillis = now,
      expiresAtMillis = now + EconomyConfig.REQUEST_DURATION_MILLIS,
    )
    assertTrue(foodReq.isActive(now + 1_000L))
    assertFalse(foodReq.isActive(now + EconomyConfig.REQUEST_DURATION_MILLIS))
    assertTrue(PetRequestEngine.matchesFood(foodReq, FoodCatalog.findById("chicken")!!, now + 10_000L))
    assertFalse(PetRequestEngine.matchesFood(foodReq, FoodCatalog.findById("warm_milk")!!, now + 10_000L))
    assertFalse(PetRequestEngine.matchesFood(foodReq, FoodCatalog.findById("chicken")!!, now + EconomyConfig.REQUEST_DURATION_MILLIS))

    val playReq = PetRequest("r2", PetRequestKind.PLAY, createdAtMillis = now, expiresAtMillis = now + EconomyConfig.REQUEST_DURATION_MILLIS)
    assertTrue(PetRequestEngine.matchesMiniGameFinish(playReq, now + 5_000L))
    assertTrue(PetRequestEngine.matchesCareAction(playReq, PetCareAction.PLAY, now + 5_000L))

    val studyReq = PetRequest("r3", PetRequestKind.EDUCATION, createdAtMillis = now, expiresAtMillis = now + EconomyConfig.REQUEST_DURATION_MILLIS)
    assertTrue(PetRequestEngine.matchesCareAction(studyReq, PetCareAction.EDUCATION, now + 5_000L))
    assertFalse(PetRequestEngine.matchesCareAction(studyReq, PetCareAction.MUSIC, now + 5_000L))
  }

  @Test
  fun albumRecordsStagesRetiresAdultPetsAndListsNewShopItems() {
    val empty = AlbumState()
    assertFalse(empty.hasEverOwned(PetSpecies.FOX))

    val teenRecorded = AlbumEngine.recordStage(empty, PetSpecies.FOX, EvolutionStage.TEEN)
    assertTrue(teenRecorded.hasEverOwned(PetSpecies.FOX))
    assertTrue(teenRecorded.hasReachedStage(PetSpecies.FOX, EvolutionStage.BABY))
    assertTrue(teenRecorded.hasReachedStage(PetSpecies.FOX, EvolutionStage.TEEN))
    assertFalse(teenRecorded.hasReachedStage(PetSpecies.FOX, EvolutionStage.ADULT))

    val retired = AlbumEngine.retireAdultPet(
      state = teenRecorded,
      name = "Maple",
      species = PetSpecies.FOX,
      palette = PetSpecies.FOX.defaultPalette,
      equippedAccessoryId = "wizard_hat",
      keepAccessory = true,
      nowMillis = 123_456L,
    )
    assertTrue(retired.hasReachedStage(PetSpecies.FOX, EvolutionStage.ADULT))
    assertEquals(1, retired.retiredPets.size)
    assertEquals("Maple", retired.retiredPets.first().name)
    assertEquals("wizard_hat", retired.retiredPets.first().keptAccessoryId)
    assertTrue("wizard_hat" in retired.unlockedAccessories)

    val retiredNoKeep = AlbumEngine.retireAdultPet(
      state = empty,
      name = "Fern",
      species = PetSpecies.FROG,
      palette = PetSpecies.FROG.defaultPalette,
      equippedAccessoryId = "royal_cape",
      keepAccessory = false,
      nowMillis = 234_567L,
    )
    assertEquals("", retiredNoKeep.retiredPets.first().keptAccessoryId)
    assertFalse("royal_cape" in retiredNoKeep.unlockedAccessories)

    // Verify new shop items match EconomyConfig prices
    assertEquals(300, AccessoryCatalog.findById("flower_bow")!!.priceCoins)
    assertEquals(450, AccessoryCatalog.findById("wizard_hat")!!.priceCoins)
    assertEquals(600, AccessoryCatalog.findById("angel_halo")!!.priceCoins)
    assertEquals(800, AccessoryCatalog.findById("royal_cape")!!.priceCoins)
    assertEquals(400, RoomThemeCatalog.findById("LANTERN_GARDEN").priceCoins)
    assertEquals(650, RoomThemeCatalog.findById("CLOUD_SANCTUARY").priceCoins)
  }

  @Test
  fun stageHungerRatesReachHungryThresholdAtExpectedHours() {
    val start = 50_000_000_000L
    val hour = BalanceConfig.MILLIS_PER_HOUR

    val baby = PetSnapshot(
      stage = EvolutionStage.BABY,
      hunger = 100,
      lastPoopAtMillis = start + 24L * hour,
      createdAtMillis = start,
      updatedAtMillis = start,
    )
    val teen = baby.copy(stage = EvolutionStage.TEEN)
    val adult = baby.copy(stage = EvolutionStage.ADULT)

    assertEquals(10.0f, BalanceConfig.HUNGER_DECAY_BABY_PER_HOUR, 0.001f)
    assertEquals(8.0f, BalanceConfig.HUNGER_DECAY_TEEN_PER_HOUR, 0.001f)
    assertEquals(6.0f, BalanceConfig.HUNGER_DECAY_ADULT_PER_HOUR, 0.001f)

    // At exactly 6h / 7.5h / 10h hunger is 40; shortly past each threshold hunger drops < 40.
    assertEquals(40, StatDecayEngine.applyElapsedDecay(baby, start + 6L * hour).hunger)
    assertTrue(StatDecayEngine.applyElapsedDecay(baby, start + (6L * hour) + 6L * BalanceConfig.MILLIS_PER_MINUTE).hunger < 40)

    assertEquals(40, StatDecayEngine.applyElapsedDecay(teen, start + (7L * hour) + 30L * BalanceConfig.MILLIS_PER_MINUTE).hunger)
    assertTrue(StatDecayEngine.applyElapsedDecay(teen, start + (7L * hour) + 38L * BalanceConfig.MILLIS_PER_MINUTE).hunger < 40)

    assertEquals(40, StatDecayEngine.applyElapsedDecay(adult, start + 10L * hour).hunger)
    assertTrue(StatDecayEngine.applyElapsedDecay(adult, start + (10L * hour) + 10L * BalanceConfig.MILLIS_PER_MINUTE).hunger < 40)

    // Free foods intentionally restore far less hunger than paid snacks/drinks.
    val freeFoods = FoodCatalog.items.filter { it.priceCoins == 0 }
    val paidFoods = FoodCatalog.items.filter { it.priceCoins > 0 }
    assertTrue(freeFoods.isNotEmpty() && paidFoods.isNotEmpty())
    for (food in freeFoods) {
      assertTrue("Free food ${food.id} hungerGain ${food.hungerGain} should be <= 12", food.hungerGain <= 12)
    }
    for (food in paidFoods) {
      assertTrue("Paid food ${food.id} hungerGain ${food.hungerGain} should be 28..42", food.hungerGain in 28..42)
    }
  }

  @Test
  fun sleepingHungerDecayIsSixtyPercentOfAwakeRate() {
    val start = 60_000_000_000L
    val fourHours = 4L * BalanceConfig.MILLIS_PER_HOUR

    val awakeBaby = PetSnapshot(
      stage = EvolutionStage.BABY,
      hunger = 100,
      sleeping = false,
      lastPoopAtMillis = start + 24L * BalanceConfig.MILLIS_PER_HOUR,
      createdAtMillis = start,
      updatedAtMillis = start,
    )
    val sleepingBaby = awakeBaby.copy(sleeping = true)

    val awakeDrop = 100 - StatDecayEngine.applyElapsedDecay(awakeBaby, start + fourHours).hunger
    val sleepDrop = 100 - StatDecayEngine.applyElapsedDecay(sleepingBaby, start + fourHours).hunger

    assertEquals(40, awakeDrop)
    assertEquals(24, sleepDrop)
    assertEquals(
      BalanceConfig.SLEEP_HUNGER_DECAY_MULTIPLIER,
      sleepDrop.toDouble() / awakeDrop.toDouble(),
      0.001,
    )
  }

  @Test
  fun sevenDayAbsenceCapsAtFourPoopsAndThreeMedicineDoses() {
    val start = 70_000_000_000L
    val sevenDays = 7L * BalanceConfig.MILLIS_PER_DAY
    val initial = PetSnapshot(
      stage = EvolutionStage.BABY,
      hunger = 100,
      hygiene = 100,
      happiness = 80,
      energy = 100,
      health = 100,
      poopCount = 0,
      sick = false,
      sickDosesRemaining = 0,
      lastPoopAtMillis = start,
      createdAtMillis = start,
      updatedAtMillis = start,
    )

    val after7Days = StatDecayEngine.applyElapsedDecay(initial, start + sevenDays)
    assertEquals("7-day absence must produce exactly 4 poops", 4, after7Days.poopCount)
    assertTrue(after7Days.poopPresent)
    assertTrue("7-day absence must make pet sick", after7Days.sick)
    assertEquals("7-day absence must escalate to 3 medicine doses", 3, after7Days.sickDosesRemaining)
    assertTrue("Hygiene must be capped at <= 40 with 4 poops", after7Days.hygiene <= 40)

    // Exactly 4 CLEAN actions clear all poops; happiness bonus only on first clear.
    var cur = after7Days
    val happinessBeforeClean = cur.happiness
    var t = start + sevenDays
    for (step in 1..4) {
      t += 1_500L
      cur = StatDecayEngine.applyCareAction(
        snapshot = cur,
        action = PetCareAction.CLEAN,
        nowMillis = t,
        awardCleanHappiness = (step == 1),
      ).updated
      assertEquals("After clean #$step poopCount must be ${4 - step}", 4 - step, cur.poopCount)
      if (step < 4) {
        assertTrue("Hygiene must not jump to 100 until all poops are cleared", cur.hygiene < 100)
      }
    }
    assertEquals(0, cur.poopCount)
    assertEquals(100, cur.hygiene)
    assertEquals(happinessBeforeClean + BalanceConfig.CLEAN_HAPPINESS_BONUS, cur.happiness)

    // Cleaning did not cure sickness.
    assertTrue(cur.sick)
    assertEquals(3, cur.sickDosesRemaining)

    // Exactly 3 HEALTH actions cure the pet and restore health to 100.
    for (dose in 1..3) {
      t += 1_500L
      cur = StatDecayEngine.applyCareAction(
        snapshot = cur,
        action = PetCareAction.HEALTH,
        nowMillis = t,
      ).updated
      assertEquals("After dose #$dose remaining must be ${3 - dose}", 3 - dose, cur.sickDosesRemaining)
      if (dose < 3) {
        assertTrue("Pet must stay sick until final dose", cur.sick)
      }
    }
    assertFalse("Pet must be cured after exactly 3 doses", cur.sick)
    assertEquals(0, cur.sickDosesRemaining)
    assertEquals(100, cur.health)
  }

  @Test
  fun widgetMenuHasExactlyFourOptionsAndWrapsCleanly() {
    val options = com.example.widget.WidgetMenuOption.entries
    assertEquals(
      listOf(
        com.example.widget.WidgetMenuOption.FOOD,
        com.example.widget.WidgetMenuOption.MEDICINE,
        com.example.widget.WidgetMenuOption.CLEANUP,
        com.example.widget.WidgetMenuOption.LIGHT,
      ),
      options,
    )
    assertEquals(1, com.example.widget.WidgetMenuOption.nextIndex(0))
    assertEquals(0, com.example.widget.WidgetMenuOption.nextIndex(3))
    assertEquals(3, com.example.widget.WidgetMenuOption.previousIndex(0))
    assertEquals(2, com.example.widget.WidgetMenuOption.previousIndex(3))
    assertEquals(
      com.example.widget.WidgetMenuOption.FOOD,
      com.example.widget.WidgetMenuOption.fromIndex(-4),
    )
    assertEquals(
      com.example.widget.WidgetMenuOption.LIGHT,
      com.example.widget.WidgetMenuOption.fromIndex(7),
    )
  }

  @Test
  fun newlyAdoptedSecondPetStaysAgeZeroUnderTimeWarp() {
    val realNow = 1_750_000_000_000L
    val tenDaysMillis = 10L * BalanceConfig.MILLIS_PER_DAY
    val virtualNow = realNow + tenDaysMillis

    val firstPetProfile = PetProfile(
      docId = "slot_1",
      name = "Mochi",
      stage = EvolutionStage.ADULT.name,
      createdAt = Timestamp(java.util.Date(realNow)),
      updatedAt = Timestamp(java.util.Date(realNow)),
    )
    val secondPetProfile = PetProfile(
      docId = "slot_2",
      name = "Pip",
      stage = EvolutionStage.BABY.name,
      createdAt = Timestamp(java.util.Date(realNow)),
      updatedAt = Timestamp(java.util.Date(realNow)),
    )

    // Pet #1 was born before the time warp (birthOffsetMillis = 0).
    val firstSnapshot = firstPetProfile.toSnapshot(bakedOffsetMillis = 0L, birthOffsetMillis = 0L)
    // Pet #2 was adopted during the +10d time warp (birthOffsetMillis = tenDaysMillis).
    val secondSnapshot = secondPetProfile.toSnapshot(bakedOffsetMillis = 0L, birthOffsetMillis = tenDaysMillis)

    assertEquals(10, firstSnapshot.ageDays(virtualNow))
    assertEquals(0, secondSnapshot.ageDays(virtualNow))
  }

  @Test
  fun freeFoodItemsFillMuchSlowerThanPaidItems() {
    val start = 80_000_000_000L
    val hungryAdult = PetSnapshot(
      stage = EvolutionStage.ADULT,
      hunger = 0,
      coins = 50,
      createdAtMillis = start,
      updatedAtMillis = start,
    )

    val cracker = FoodCatalog.findById("plain_cracker")!!
    val water = FoodCatalog.findById("plain_water")!!
    val chicken = FoodCatalog.findById("chicken")!!
    val warmMilk = FoodCatalog.findById("warm_milk")!!

    val crackerGain = StatDecayEngine.applyFoodItem(hungryAdult, cracker, start + 1_000L).updated.hunger
    val waterGain = StatDecayEngine.applyFoodItem(hungryAdult, water, start + 1_000L).updated.hunger
    val chickenGain = StatDecayEngine.applyFoodItem(hungryAdult, chicken, start + 1_000L).updated.hunger
    val milkGain = StatDecayEngine.applyFoodItem(hungryAdult, warmMilk, start + 1_000L).updated.hunger

    assertTrue("Cracker ($crackerGain) must fill less than half of chicken ($chickenGain)", crackerGain * 2 < chickenGain)
    assertTrue("Water ($waterGain) must fill less than half of warm milk ($milkGain)", waterGain * 2 < milkGain)
  }

  @Test
  fun activePetRequestUnlocksMenuEvenWhenStatIsFull() {
    val now = 90_000_000_000L
    val fullPet = PetSnapshot(
      stage = EvolutionStage.ADULT,
      hunger = 100,
      hygiene = 100,
      energy = 100,
      happiness = 100,
      health = 100,
      education = 100,
      music = 100,
      poopCount = 0,
      sick = false,
      sleeping = false,
      createdAtMillis = now,
      updatedAtMillis = now,
    )

    val foodRequest = PetRequest(
      id = "req_food",
      kind = PetRequestKind.FOOD,
      foodId = "berry_juice",
      createdAtMillis = now,
      expiresAtMillis = now + EconomyConfig.REQUEST_DURATION_MILLIS,
    )
    val studyRequest = PetRequest(
      id = "req_study",
      kind = PetRequestKind.EDUCATION,
      createdAtMillis = now,
      expiresAtMillis = now + EconomyConfig.REQUEST_DURATION_MILLIS,
    )
    val musicRequest = PetRequest(
      id = "req_music",
      kind = PetRequestKind.MUSIC,
      createdAtMillis = now,
      expiresAtMillis = now + EconomyConfig.REQUEST_DURATION_MILLIS,
    )

    // Without a request, full stats block access.
    assertNotNull(fullPet.needRefusalReason(TamagotchiSelection.FEEDING))
    assertNotNull(fullPet.needRefusalReason(TamagotchiSelection.EDUCATION))
    assertNotNull(fullPet.needRefusalReason(TamagotchiSelection.MUSIC))

    // With an active matching request, access is allowed even when completely full.
    assertNull(fullPet.needRefusalReason(TamagotchiSelection.FEEDING, foodRequest, now + 5_000L))
    assertNotNull(fullPet.needRefusalReason(TamagotchiSelection.EDUCATION, foodRequest, now + 5_000L))
    assertNull(fullPet.needRefusalReason(TamagotchiSelection.EDUCATION, studyRequest, now + 5_000L))
    assertNull(fullPet.needRefusalReason(TamagotchiSelection.MUSIC, musicRequest, now + 5_000L))

    // Once the request expires, normal full-stat refusal applies again.
    assertNotNull(
      fullPet.needRefusalReason(
        TamagotchiSelection.FEEDING,
        foodRequest,
        now + EconomyConfig.REQUEST_DURATION_MILLIS,
      ),
    )
  }

  @Test
  fun sickAndSleepingPetsNeverPerformEnergeticBehaviors() {
    val sickPet = PetSnapshot(
      species = PetSpecies.DOG,
      stage = EvolutionStage.TEEN,
      sick = true,
      sleeping = false,
      happiness = 90,
      energy = 90,
    )
    assertEquals(PetMoodTier.SICK, PetBehaviorEngine.moodTier(sickPet))
    for (i in 0 until 50) {
      val roll = i / 50f
      val decision = PetBehaviorEngine.selectNextBehavior(sickPet, PetBehaviorState.IDLE_WALK, roll, 0.5f)
      assertFalse(
        "Sick pet must not pick energetic state ${decision.state}",
        decision.state in PetBehaviorEngine.energeticStates,
      )
    }
    val sickGreeting = PetBehaviorEngine.greetingDecision(sickPet, 60_000L)
    assertNotNull(sickGreeting)
    assertFalse(sickGreeting!!.state in PetBehaviorEngine.energeticStates)
    val sickReaction = PetBehaviorEngine.reactionDecision(sickPet, PetReactionKind.TAP)
    assertNotNull(sickReaction)
    assertFalse(sickReaction!!.state in PetBehaviorEngine.energeticStates)

    val sleepingPet = sickPet.copy(sick = false, sleeping = true)
    assertEquals(PetMoodTier.SLEEPING, PetBehaviorEngine.moodTier(sleepingPet))
    for (i in 0 until 20) {
      val decision = PetBehaviorEngine.selectNextBehavior(sleepingPet, PetBehaviorState.SLEEPING, i / 20f)
      assertEquals(PetBehaviorState.SLEEPING, decision.state)
      assertEquals(PetEmote.SLEEP_ZZZ, decision.emote)
    }
    assertNull(PetBehaviorEngine.greetingDecision(sleepingPet, 60_000L))
    val sleepPose = PetBehaviorEngine.computePose(
      state = PetBehaviorState.SLEEPING,
      progress = 0.25f,
      species = PetSpecies.CAT,
      stage = EvolutionStage.ADULT,
      mood = PetMoodTier.SLEEPING,
      lookRight = true,
    )
    assertTrue(sleepPose.eyesClosed)
    assertEquals(0f, sleepPose.rotationDeg, 0.001f)
  }

  @Test
  fun happyPetsAreMoreEnergeticAndSpeciesTraitsStayDistinct() {
    val happyTeen = PetSnapshot(
      species = PetSpecies.DOG,
      stage = EvolutionStage.TEEN,
      happiness = 95,
      energy = 90,
      sick = false,
      sleeping = false,
    )
    val unhappyAdult = happyTeen.copy(
      stage = EvolutionStage.ADULT,
      happiness = 20,
      energy = 30,
    )

    var happyPlayCount = 0
    var unhappyPlayCount = 0
    for (i in 0 until 100) {
      val roll = i / 100f
      if (PetBehaviorEngine.selectNextBehavior(happyTeen, PetBehaviorState.IDLE_WALK, roll).state == PetBehaviorState.PLAYING) {
        happyPlayCount++
      }
      if (PetBehaviorEngine.selectNextBehavior(unhappyAdult, PetBehaviorState.IDLE_WALK, roll).state == PetBehaviorState.PLAYING) {
        unhappyPlayCount++
      }
    }
    assertTrue("Happy teen ($happyPlayCount) must play more often than unhappy adult ($unhappyPlayCount)", happyPlayCount > unhappyPlayCount)

    // Fish cannot scratch; turtle moves slower than mouse.
    val fish = happyTeen.copy(species = PetSpecies.FISH)
    assertFalse(PetSpeciesTraits.forSpecies(PetSpecies.FISH).canScratch)
    for (i in 0 until 50) {
      val decision = PetBehaviorEngine.selectNextBehavior(fish, PetBehaviorState.IDLE_WALK, i / 50f)
      assertNotEquals("Fish must not scratch", PetBehaviorState.SCRATCHING, decision.state)
    }
    assertTrue(
      PetSpeciesTraits.forSpecies(PetSpecies.TURTLE).walkDurationMs >
        PetSpeciesTraits.forSpecies(PetSpecies.MOUSE).walkDurationMs,
    )
  }

  @Test
  fun allSpeciesHaveValidEyeBoxesWithin32x32Grid() {
    for (species in PetSpecies.entries) {
      for (stage in listOf(EvolutionStage.BABY, EvolutionStage.TEEN, EvolutionStage.ADULT)) {
        val boxes = PetSpeciesTraits.eyeBoxes(species, stage)
        assertTrue("Expected eye boxes for $species $stage", boxes.isNotEmpty())
        for (box in boxes) {
          assertTrue("$species $stage r0=${box.r0} out of bounds", box.r0 in 0..31)
          assertTrue("$species $stage r1=${box.r1} out of bounds", box.r1 in box.r0..31)
          assertTrue("$species $stage c0=${box.c0} out of bounds", box.c0 in 0..31)
          assertTrue("$species $stage c1=${box.c1} out of bounds", box.c1 in box.c0..31)
        }
      }
    }
  }

  @Test
  fun blendPoseInterpolatesSmoothlyBetweenBehaviors() {
    val start = PetPoseTransform(scaleX = 1.0f, scaleY = 1.0f, rotationDeg = 0f, translationYDp = 0f)
    val end = PetPoseTransform(scaleX = 1.08f, scaleY = 0.92f, rotationDeg = 8f, translationYDp = -10f)
    val mid = PetBehaviorEngine.blendPose(start, end, 0.5f)
    assertEquals(1.04f, mid.scaleX, 0.001f)
    assertEquals(0.96f, mid.scaleY, 0.001f)
    assertEquals(4f, mid.rotationDeg, 0.001f)
    assertEquals(-5f, mid.translationYDp, 0.001f)
  }

  @Test
  fun resolvePetSheetAnimMapsAllDogStates() {
    val base = PetSnapshot(species = PetSpecies.DOG, stage = EvolutionStage.ADULT, hunger = 80)
    assertEquals(PetSheetAnim.WALK, resolvePetSheetAnim(base, PetBehaviorState.IDLE_WALK, false, isMoving = true))
    assertEquals(PetSheetAnim.IDLE_SITTING, resolvePetSheetAnim(base, PetBehaviorState.IDLE_WALK, false, isMoving = false))
    assertEquals(PetSheetAnim.IDLE_SITTING, resolvePetSheetAnim(base, PetBehaviorState.LOOKING_AROUND, false))
    assertEquals(PetSheetAnim.IDLE_SITTING, resolvePetSheetAnim(base, PetBehaviorState.STRETCHING, false))
    assertEquals(PetSheetAnim.IDLE_SITTING, resolvePetSheetAnim(base, PetBehaviorState.SCRATCHING, false))
    assertEquals(PetSheetAnim.IDLE_SITTING, resolvePetSheetAnim(base, null, false))
    assertEquals(PetSheetAnim.HUNGRY, resolvePetSheetAnim(base.copy(hunger = 25), PetBehaviorState.IDLE_WALK, false))
    assertEquals(PetSheetAnim.IDLE_SITTING, resolvePetSheetAnim(base, PetBehaviorState.SITTING, false))
    assertEquals(PetSheetAnim.IDLE_SITTING, resolvePetSheetAnim(base, PetBehaviorState.BLINKING, false))
    assertEquals(PetSheetAnim.HAPPY_JUMP, resolvePetSheetAnim(base, PetBehaviorState.PLAYING, false))
    assertEquals(PetSheetAnim.HAPPY_JUMP, resolvePetSheetAnim(base, PetBehaviorState.IDLE_WALK, true))
    assertEquals(PetSheetAnim.SICK, resolvePetSheetAnim(base.copy(sick = true), PetBehaviorState.PLAYING, true))
    assertEquals(PetSheetAnim.SICK, resolvePetSheetAnim(base.copy(sleeping = true), PetBehaviorState.SLEEPING, false))
    assertEquals(4, PetSheetAnim.WALK.frameSequence.size)
    // Verify smooth ping-pong sequences (no endpoint duplication)
    assertTrue(
      intArrayOf(0, 1, 2, 3, 4, 5, 4, 3, 2, 1).contentEquals(
        com.aistudio.pocketpal.shared.pingPongSequence(6)
      )
    )
    assertTrue(
      intArrayOf(0, 1, 2, 3, 2, 1).contentEquals(
        com.aistudio.pocketpal.shared.pingPongSequence(4)
      )
    )
    assertTrue(
      intArrayOf(0, 1, 2, 1).contentEquals(PetSheetAnim.SICK.frameSequence)
    )
    // Happy Jump has 3 drawn frames bounced smoothly (0, 1, 2, 1)
    assertTrue(PetSheetAnim.HAPPY_JUMP.frameSequence.all { it in 0..2 })
    // Sick pets must never select IDLE_WALK or flip facing direction
    val sickPet = base.copy(sick = true)
    for (i in 0..20) {
      val roll = i / 21f
      val decision = PetBehaviorEngine.selectNextBehavior(sickPet, PetBehaviorState.SITTING, roll, roll)
      assertNotEquals(PetBehaviorState.IDLE_WALK, decision.state)
      assertFalse(decision.state in PetBehaviorEngine.energeticStates)
      assertNull(decision.lookRight)
    }
  }

  @Test
  fun retroBabyDogSpriteSheetsAreExactCrispMonochrome32x32() {
    val walkFile = java.io.File("src/main/res/drawable-nodpi/pet_dog_baby_walk.png")
    assertTrue("Missing pet_dog_baby_walk.png at ${walkFile.absolutePath}", walkFile.exists())
    val walkImg = javax.imageio.ImageIO.read(walkFile)
    assertEquals(128, walkImg.width)
    assertEquals(32, walkImg.height)
    for (c in 0 until 4) {
      var blackPx = 0
      for (y in 0 until 32) {
        for (x in 0 until 32) {
          val argb = walkImg.getRGB(c * 32 + x, y)
          val a = (argb ushr 24) and 0xFF
          assertTrue("Walk frame $c must be pure 1-bit alpha (got $a)", a == 0 || a == 255)
          if (a == 255) blackPx++
        }
      }
      assertTrue("Walk frame $c must contain crisp puppy pixels ($blackPx)", blackPx > 150)
    }

    val selectFile = java.io.File("src/main/res/drawable-nodpi/pet_dog_baby_select.png")
    assertTrue("Missing pet_dog_baby_select.png at ${selectFile.absolutePath}", selectFile.exists())
    val selectImg = javax.imageio.ImageIO.read(selectFile)
    assertEquals(64, selectImg.width)
    assertEquals(32, selectImg.height)
    for (c in 0 until 2) {
      var blackPx = 0
      for (y in 0 until 32) {
        for (x in 0 until 32) {
          val argb = selectImg.getRGB(c * 32 + x, y)
          val a = (argb ushr 24) and 0xFF
          assertTrue("Select frame $c must be pure 1-bit alpha (got $a)", a == 0 || a == 255)
          if (a == 255) blackPx++
        }
      }
      assertTrue("Select frame $c must contain crisp puppy pixels ($blackPx)", blackPx > 150)
    }
  }

  @Test
  fun dogSpriteArtRendersUnclippedConsistentFrames() {
    assertEquals(listOf(PetSpecies.DOG), PetSpecies.availableEntries)
    assertEquals(PetSpecies.DOG, PetSpecies.fromNameOrDefault("CAT"))
    assertEquals(PetSpecies.DOG, PetSpecies.fromNameOrDefault("UNKNOWN"))

    val stages = listOf(EvolutionStage.BABY, EvolutionStage.TEEN, EvolutionStage.ADULT)
    val anims = ProceduralPetAnim.entries
    val s = DogSpriteArt.SIZE
    for (stage in stages) {
      for (anim in anims) {
        val frames = mutableListOf<IntArray>()
        for (f in 0..3) {
          val px = DogSpriteArt.renderFrame(
            stage = stage,
            anim = anim,
            frame = f,
            sick = anim == ProceduralPetAnim.SICK,
            showEmote = anim == ProceduralPetAnim.SICK,
          )
          assertEquals(s * s, px.size)
          var opaque = 0
          for (y in 0 until s) {
            for (x in 0 until s) {
              if (px[y * s + x] != 0) {
                opaque++
                assertTrue("$stage $anim f$f clipped at top (y=$y)", y >= 1)
                assertTrue("$stage $anim f$f clipped at bottom (y=$y)", y <= s - 2)
                assertTrue("$stage $anim f$f clipped at left (x=$x)", x >= 1)
                assertTrue("$stage $anim f$f clipped at right (x=$x)", x <= s - 2)
              }
            }
          }
          assertTrue("$stage $anim f$f has too few pixels ($opaque)", opaque > 400)
          frames.add(px)
        }
        // Ensure frames actually animate (frame 0 != frame 2 for every animation)
        assertFalse("$stage $anim frames 0 and 2 should differ", frames[0].contentEquals(frames[2]))
      }
    }
    // Verify Adult renders distinctly from Teen (bandana + feathered curled tail) and Baby
    val babySit = DogSpriteArt.renderFrame(EvolutionStage.BABY, ProceduralPetAnim.IDLE_SITTING, 0)
    val teenSit = DogSpriteArt.renderFrame(EvolutionStage.TEEN, ProceduralPetAnim.IDLE_SITTING, 0)
    val adultSit = DogSpriteArt.renderFrame(EvolutionStage.ADULT, ProceduralPetAnim.IDLE_SITTING, 0)
    assertFalse("Baby and Teen should differ", babySit.contentEquals(teenSit))
    assertFalse("Teen and Adult should differ", teenSit.contentEquals(adultSit))

    // Check procedural anim resolver mappings
    val dog = PetSnapshot(species = PetSpecies.DOG, stage = EvolutionStage.ADULT, hunger = 80)
    assertEquals(ProceduralPetAnim.WALK, resolveProceduralPetAnim(dog, PetBehaviorState.IDLE_WALK, false))
    assertEquals(ProceduralPetAnim.HUNGRY, resolveProceduralPetAnim(dog.copy(hunger = 20), PetBehaviorState.IDLE_WALK, false))
    assertEquals(ProceduralPetAnim.HAPPY_JUMP, resolveProceduralPetAnim(dog, PetBehaviorState.PLAYING, false))
    assertEquals(ProceduralPetAnim.IDLE_SITTING, resolveProceduralPetAnim(dog, PetBehaviorState.SITTING, false))
    assertEquals(ProceduralPetAnim.SICK, resolveProceduralPetAnim(dog.copy(sick = true), PetBehaviorState.IDLE_WALK, true))
    assertEquals(ProceduralPetAnim.SLEEPING, resolveProceduralPetAnim(dog.copy(sleeping = true), PetBehaviorState.SLEEPING, false))
  }
}


