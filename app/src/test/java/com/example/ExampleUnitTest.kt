package com.example

import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.FoodCatalog
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.PetSpecies
import com.aistudio.pocketpal.shared.PixelSpriteAtlas
import com.aistudio.pocketpal.shared.StatDecayEngine
import com.aistudio.pocketpal.shared.TamagotchiSelection
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun careActionsAndFoodGrantZeroCoins() {
    val start = PetSnapshot(
      stage = EvolutionStage.BABY,
      coins = 40,
      hunger = 50,
      poopPresent = true,
      sick = true,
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
    val food = FoodCatalog.findById("chicken")!!
    val feedOutcome = StatDecayEngine.applyFoodItem(start, food, 1_001_000L)
    assertEquals(0, feedOutcome.coinsGained)
    assertEquals(40, feedOutcome.updated.coins)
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
    val accessoryIds = listOf(
      "sprout_clip", "tiny_beret", "golden_crown",
      "star_glasses", "cozy_scarf", "retro_headphones",
    )
    for (id in accessoryIds) {
      val overlay = PixelSpriteAtlas.accessoryOverlay(id)
      assertNotNull(overlay)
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
  fun poopSpawnsThreeToFiveTimesPerDayAndCausesSicknessAfterTwentyMinutes() {
    val start = 10_000_000_000L
    val pet = PetSnapshot(
      stage = EvolutionStage.BABY,
      hunger = 80,
      poopPresent = false,
      lastPoopAtMillis = start,
      createdAtMillis = start,
      updatedAtMillis = start,
    )
    val afterEightHours = StatDecayEngine.applyElapsedDecay(pet, start + 8 * 3_600_000L)
    assertTrue("Poop should spawn within 8 hours", afterEightHours.poopPresent)
    assertTrue("Poop left >20 minutes should make pet sick", afterEightHours.sick)

    val cleaned = StatDecayEngine.applyCareAction(afterEightHours, PetCareAction.CLEAN, start + 8 * 3_600_000L + 1000L).updated
    assertFalse(cleaned.poopPresent)
    assertTrue("Cleaning poop alone does not cure existing sickness", cleaned.sick)

    val healed = StatDecayEngine.applyCareAction(cleaned, PetCareAction.HEALTH, start + 8 * 3_600_000L + 2000L).updated
    assertFalse(healed.sick)
    assertEquals(100, healed.health)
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
      poopPresent = false,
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
    assertEquals(5, TamagotchiSelection.topSlots.size)
    assertEquals(5, TamagotchiSelection.bottomSlots.size)
    assertNull(TamagotchiSelection.bottomSlots.last())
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
}
