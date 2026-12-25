package com.aistudio.pocketpal.shared

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sin

/**
 * Contextual idle & reactive states driving PocketPal's living companion animation system.
 */
enum class PetBehaviorState {
  IDLE_WALK,
  LOOKING_AROUND,
  BLINKING,
  STRETCHING,
  SITTING,
  SCRATCHING,
  SLEEPING,
  PLAYING,
  CURIOUS,
  REACTING,
  GREETING,
}

enum class PetMoodTier {
  SICK,
  SLEEPING,
  LOW_ENERGY,
  UNHAPPY,
  NEUTRAL,
  HAPPY,
}

enum class PetReactionKind {
  TAP,
  SOUND,
  CARE_COMPLETE,
  REQUEST_APPEARED,
}

enum class PetEmote {
  NONE,
  CURIOUS_QUESTION,
  ALERT_EXCLAIM,
  HAPPY_SPARKLE,
  HEART,
  SCRATCH_LINES,
  SLEEP_ZZZ,
  SOUND_WAVE,
}

enum class MovementStyle {
  WALK,
  HOP,
  SWIM,
  FLY,
  FLOAT,
  WADDLE,
  SCURRY,
}

/**
 * Per-frame GPU-friendly transform & pixel eye state produced by [PetBehaviorEngine].
 * Designed for zero-allocation recomputation on low-end Android devices.
 */
data class PetPoseTransform(
  val scaleX: Float = 1f,
  val scaleY: Float = 1f,
  val rotationDeg: Float = 0f,
  val translationXDp: Float = 0f,
  val translationYDp: Float = 0f,
  val eyesClosed: Boolean = false,
  val eyeGazeX: Int = 0, // -1 left, 0 center, +1 right
  val frameDurationMultiplier: Float = 1f,
  val emote: PetEmote = PetEmote.NONE,
  val emoteProgress: Float = 0f,
)

data class PetBehaviorDecision(
  val state: PetBehaviorState,
  val durationMillis: Long,
  val lookRight: Boolean? = null,
  val emote: PetEmote = PetEmote.NONE,
)

/**
 * Bounding rectangle of a verified eye inside a 32x32 species sprite grid.
 */
data class SpriteEyeBox(
  val r0: Int,
  val r1: Int,
  val c0: Int,
  val c1: Int,
  val lidChar: Char,
)

data class SpeciesBehaviorTraits(
  val walkDurationMs: Int,
  val frameDurationMs: Int,
  val movementStyle: MovementStyle,
  val canScratch: Boolean,
  val frame1RowShift: Int = 0,
  val playWeight: Float = 1.0f,
  val sitWeight: Float = 1.0f,
  val stretchWeight: Float = 1.0f,
  val curiousWeight: Float = 1.0f,
  val scratchWeight: Float = 1.0f,
  val lookAroundWeight: Float = 1.0f,
  val blinkWeight: Float = 1.0f,
)

object PetSpeciesTraits {
  fun forSpecies(species: PetSpecies): SpeciesBehaviorTraits = when (species) {
    PetSpecies.DOG -> SpeciesBehaviorTraits(
      walkDurationMs = 4200,
      frameDurationMs = 420,
      movementStyle = MovementStyle.WALK,
      canScratch = true,
      playWeight = 1.6f,
      stretchWeight = 1.2f,
      scratchWeight = 1.2f,
      curiousWeight = 1.3f,
    )
    PetSpecies.CAT -> SpeciesBehaviorTraits(
      walkDurationMs = 5200,
      frameDurationMs = 620,
      movementStyle = MovementStyle.WALK,
      canScratch = true,
      sitWeight = 1.6f,
      stretchWeight = 1.7f,
      scratchWeight = 1.3f,
      lookAroundWeight = 1.3f,
    )
    PetSpecies.FISH -> SpeciesBehaviorTraits(
      walkDurationMs = 4800,
      frameDurationMs = 440,
      movementStyle = MovementStyle.SWIM,
      canScratch = false,
      frame1RowShift = -1,
      playWeight = 1.2f,
      curiousWeight = 1.4f,
      lookAroundWeight = 1.5f,
      sitWeight = 0.7f,
      stretchWeight = 0.7f,
      scratchWeight = 0f,
    )
    PetSpecies.MOUSE -> SpeciesBehaviorTraits(
      walkDurationMs = 3200,
      frameDurationMs = 300,
      movementStyle = MovementStyle.SCURRY,
      canScratch = true,
      curiousWeight = 1.6f,
      lookAroundWeight = 1.5f,
      scratchWeight = 1.3f,
      sitWeight = 0.8f,
    )
    PetSpecies.TURTLE -> SpeciesBehaviorTraits(
      walkDurationMs = 8200,
      frameDurationMs = 900,
      movementStyle = MovementStyle.WADDLE,
      canScratch = false,
      sitWeight = 1.8f,
      blinkWeight = 1.6f,
      lookAroundWeight = 1.4f,
      playWeight = 0.6f,
      stretchWeight = 1.1f,
      scratchWeight = 0f,
    )
    PetSpecies.BIRD -> SpeciesBehaviorTraits(
      walkDurationMs = 4000,
      frameDurationMs = 340,
      movementStyle = MovementStyle.FLY,
      canScratch = true,
      frame1RowShift = -1,
      curiousWeight = 1.6f,
      lookAroundWeight = 1.7f,
      playWeight = 1.3f,
      scratchWeight = 1.1f,
    )
    PetSpecies.RABBIT -> SpeciesBehaviorTraits(
      walkDurationMs = 4600,
      frameDurationMs = 480,
      movementStyle = MovementStyle.HOP,
      canScratch = true,
      frame1RowShift = -1,
      playWeight = 1.5f,
      curiousWeight = 1.5f,
      lookAroundWeight = 1.4f,
      scratchWeight = 1.2f,
    )
    PetSpecies.ALIEN -> SpeciesBehaviorTraits(
      walkDurationMs = 4400,
      frameDurationMs = 380,
      movementStyle = MovementStyle.FLOAT,
      canScratch = false,
      curiousWeight = 1.9f,
      lookAroundWeight = 1.6f,
      playWeight = 1.2f,
      stretchWeight = 1.1f,
      scratchWeight = 0f,
    )
    PetSpecies.HAMSTER -> SpeciesBehaviorTraits(
      walkDurationMs = 3400,
      frameDurationMs = 290,
      movementStyle = MovementStyle.SCURRY,
      canScratch = true,
      playWeight = 1.4f,
      scratchWeight = 1.5f,
      sitWeight = 1.2f,
      curiousWeight = 1.3f,
    )
    PetSpecies.FERRET -> SpeciesBehaviorTraits(
      walkDurationMs = 3600,
      frameDurationMs = 320,
      movementStyle = MovementStyle.SCURRY,
      canScratch = true,
      playWeight = 1.7f,
      stretchWeight = 1.6f,
      curiousWeight = 1.5f,
      scratchWeight = 1.1f,
    )
    PetSpecies.HEDGEHOG -> SpeciesBehaviorTraits(
      walkDurationMs = 5800,
      frameDurationMs = 520,
      movementStyle = MovementStyle.WADDLE,
      canScratch = true,
      sitWeight = 1.5f,
      curiousWeight = 1.3f,
      blinkWeight = 1.4f,
      scratchWeight = 1.2f,
      playWeight = 0.8f,
    )
    PetSpecies.DINOSAUR -> SpeciesBehaviorTraits(
      walkDurationMs = 5000,
      frameDurationMs = 480,
      movementStyle = MovementStyle.WALK,
      canScratch = true,
      playWeight = 1.3f,
      stretchWeight = 1.4f,
      lookAroundWeight = 1.2f,
      sitWeight = 1.1f,
    )
    PetSpecies.UNICORN -> SpeciesBehaviorTraits(
      walkDurationMs = 4200,
      frameDurationMs = 390,
      movementStyle = MovementStyle.HOP,
      canScratch = false,
      playWeight = 1.5f,
      stretchWeight = 1.5f,
      curiousWeight = 1.3f,
      lookAroundWeight = 1.4f,
      scratchWeight = 0f,
    )
    PetSpecies.PENGUIN -> SpeciesBehaviorTraits(
      walkDurationMs = 5400,
      frameDurationMs = 460,
      movementStyle = MovementStyle.WADDLE,
      canScratch = false,
      playWeight = 1.4f,
      lookAroundWeight = 1.4f,
      sitWeight = 1.3f,
      curiousWeight = 1.3f,
      scratchWeight = 0f,
    )
    PetSpecies.FOX -> SpeciesBehaviorTraits(
      walkDurationMs = 3900,
      frameDurationMs = 350,
      movementStyle = MovementStyle.WALK,
      canScratch = true,
      playWeight = 1.5f,
      curiousWeight = 1.6f,
      stretchWeight = 1.4f,
      scratchWeight = 1.1f,
    )
    PetSpecies.FROG -> SpeciesBehaviorTraits(
      walkDurationMs = 4600,
      frameDurationMs = 430,
      movementStyle = MovementStyle.HOP,
      canScratch = false,
      playWeight = 1.3f,
      sitWeight = 1.7f,
      blinkWeight = 1.6f,
      curiousWeight = 1.3f,
      scratchWeight = 0f,
    )
  }

  /**
   * Per-species vertical bob/hop/swim/fly trajectory in dp along a walk cycle.
   */
  fun verticalOffsetDp(species: PetSpecies, walkFraction: Float): Float {
    val phase = walkFraction * (2f * PI.toFloat())
    return when (species) {
      PetSpecies.DOG -> -abs(sin(phase * 3.0f)) * 5.5f
      PetSpecies.CAT -> -abs(sin(phase * 2.0f)) * 2.5f
      PetSpecies.FISH -> -20f + sin(phase * 2.5f) * 9.5f
      PetSpecies.MOUSE -> -abs(sin(phase * 5.0f)) * 2.2f
      PetSpecies.TURTLE -> -abs(sin(phase * 1.5f)) * 1.2f
      PetSpecies.BIRD -> -24f - abs(sin(phase * 3.5f)) * 9.0f
      PetSpecies.RABBIT -> -abs(sin(phase * 2.5f)).pow(0.75f) * 16.0f
      PetSpecies.ALIEN -> -10f + sin(phase * 3.0f) * 6.5f
      PetSpecies.HAMSTER -> -abs(sin(phase * 4.5f)) * 2.5f
      PetSpecies.FERRET -> -abs(sin(phase * 3.5f)) * 6.0f
      PetSpecies.HEDGEHOG -> -abs(sin(phase * 2.5f)) * 1.8f
      PetSpecies.DINOSAUR -> -abs(sin(phase * 2.0f)) * 4.0f
      PetSpecies.UNICORN -> -abs(sin(phase * 3.0f)).pow(0.85f) * 8.5f
      PetSpecies.PENGUIN -> -abs(sin(phase * 2.5f)) * 3.0f
      PetSpecies.FOX -> -abs(sin(phase * 3.5f)) * 5.0f
      PetSpecies.FROG -> -abs(sin(phase * 2.0f)).pow(0.70f) * 18.0f
    }
  }

  /**
   * Verified face eye bounding boxes inside each 32x32 frame0 sprite grid.
   * For sprites where frame1 shifts vertically by 1 row, [SpriteEyeBox.r0]/[SpriteEyeBox.r1]
   * are shifted by [SpeciesBehaviorTraits.frame1RowShift] at draw time.
   */
  fun eyeBoxes(species: PetSpecies, stage: EvolutionStage): List<SpriteEyeBox> = when (species) {
    PetSpecies.CAT -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(18, 21, 15, 17, 'Y'), SpriteEyeBox(18, 20, 23, 25, 'Y'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(14, 16, 17, 19, 'Y'), SpriteEyeBox(14, 16, 25, 27, 'Y'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(9, 10, 18, 20, 'Y'), SpriteEyeBox(9, 10, 26, 27, 'Y'))
      EvolutionStage.EGG -> emptyList()
    }
    PetSpecies.DOG -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(20, 23, 15, 17, 'w'), SpriteEyeBox(20, 23, 20, 23, 'w'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(13, 16, 16, 19, 'N'), SpriteEyeBox(14, 16, 24, 26, 'w'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(10, 12, 23, 25, 'W'), SpriteEyeBox(10, 12, 28, 29, 'W'))
      EvolutionStage.EGG -> emptyList()
    }
    PetSpecies.MOUSE -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(20, 23, 16, 18, 'F'), SpriteEyeBox(20, 22, 23, 24, 'F'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(16, 19, 19, 21, 'F'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(12, 15, 20, 22, 'F'))
      EvolutionStage.EGG -> emptyList()
    }
    PetSpecies.FISH -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(19, 23, 21, 24, 'Y'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(19, 23, 22, 25, 'Y'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(17, 20, 24, 27, 'Y'))
      EvolutionStage.EGG -> emptyList()
    }
    PetSpecies.BIRD -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(17, 20, 18, 21, 'Y'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(10, 14, 20, 23, 'Y'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(10, 12, 22, 25, 'W'))
      EvolutionStage.EGG -> emptyList()
    }
    PetSpecies.TURTLE -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(20, 23, 16, 17, 'g'), SpriteEyeBox(19, 21, 22, 23, 'G'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(16, 19, 22, 25, 'G'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(14, 15, 23, 25, 'G'))
      EvolutionStage.EGG -> emptyList()
    }
    PetSpecies.RABBIT -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(20, 22, 18, 19, 'W'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(16, 18, 20, 22, 'W'), SpriteEyeBox(16, 18, 27, 28, 'W'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(12, 14, 20, 22, 'W'), SpriteEyeBox(12, 13, 27, 28, 'W'))
      EvolutionStage.EGG -> emptyList()
    }
    PetSpecies.ALIEN -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(18, 21, 10, 15, 'G'), SpriteEyeBox(18, 21, 22, 26, 'G'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(12, 16, 14, 18, 'G'), SpriteEyeBox(12, 16, 24, 27, 'G'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(8, 12, 16, 21, 'G'), SpriteEyeBox(8, 12, 25, 29, 'G'))
      EvolutionStage.EGG -> emptyList()
    }
    PetSpecies.HAMSTER -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(18, 20, 14, 17, 'Y'), SpriteEyeBox(18, 20, 22, 25, 'Y'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(15, 18, 14, 17, 'Y'), SpriteEyeBox(14, 17, 23, 25, 'Y'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(10, 13, 13, 16, 'Y'), SpriteEyeBox(10, 12, 22, 24, 'Y'))
      EvolutionStage.EGG -> emptyList()
    }
    PetSpecies.FERRET -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(18, 20, 19, 21, 'n'), SpriteEyeBox(18, 20, 25, 28, 'W'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(14, 16, 20, 22, 'n'), SpriteEyeBox(13, 16, 26, 28, 'W'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(8, 11, 20, 22, 'n'), SpriteEyeBox(8, 12, 26, 28, 'W'))
      EvolutionStage.EGG -> emptyList()
    }
    PetSpecies.HEDGEHOG -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(14, 16, 24, 26, 'w'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(13, 15, 23, 26, 'w'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(12, 14, 19, 21, 'w'))
      EvolutionStage.EGG -> emptyList()
    }
    PetSpecies.DINOSAUR -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(17, 20, 18, 21, 'G'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(13, 16, 19, 21, 'G'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(11, 13, 18, 21, 'G'))
      EvolutionStage.EGG -> emptyList()
    }
    PetSpecies.UNICORN -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(18, 21, 19, 21, 'W'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(14, 16, 20, 22, 'W'), SpriteEyeBox(13, 15, 26, 27, 'W'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(12, 13, 22, 24, 'W'))
      EvolutionStage.EGG -> emptyList()
    }
    PetSpecies.PENGUIN -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(16, 18, 17, 19, 'W'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(11, 14, 18, 20, 'W'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(8, 11, 17, 19, 'W'), SpriteEyeBox(8, 9, 21, 23, 'W'))
      EvolutionStage.EGG -> emptyList()
    }
    PetSpecies.FOX -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(19, 21, 14, 16, 'y'), SpriteEyeBox(17, 19, 19, 20, 'y'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(13, 15, 19, 21, 'y'), SpriteEyeBox(13, 15, 25, 27, 'y'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(10, 12, 20, 22, 'y'), SpriteEyeBox(11, 12, 26, 27, 'y'))
      EvolutionStage.EGG -> emptyList()
    }
    PetSpecies.FROG -> when (stage) {
      EvolutionStage.BABY -> listOf(SpriteEyeBox(13, 17, 14, 17, 'G'), SpriteEyeBox(12, 15, 23, 26, 'G'))
      EvolutionStage.TEEN -> listOf(SpriteEyeBox(9, 13, 13, 16, 'G'), SpriteEyeBox(7, 11, 23, 26, 'G'))
      EvolutionStage.ADULT -> listOf(SpriteEyeBox(8, 12, 13, 17, 'G'), SpriteEyeBox(6, 10, 24, 27, 'G'))
      EvolutionStage.EGG -> emptyList()
    }
  }
}

object PetBehaviorEngine {
  const val MIN_AWAY_FOR_GREETING_MILLIS: Long = 20_000L

  val energeticStates: Set<PetBehaviorState> = setOf(
    PetBehaviorState.PLAYING,
    PetBehaviorState.STRETCHING,
    PetBehaviorState.SCRATCHING,
    PetBehaviorState.GREETING,
  )

  fun moodTier(snapshot: PetSnapshot): PetMoodTier = when {
    snapshot.sleeping -> PetMoodTier.SLEEPING
    snapshot.sick -> PetMoodTier.SICK
    snapshot.energy < 25 -> PetMoodTier.LOW_ENERGY
    snapshot.happiness < 40 -> PetMoodTier.UNHAPPY
    snapshot.happiness >= 75 && snapshot.energy >= 45 -> PetMoodTier.HAPPY
    else -> PetMoodTier.NEUTRAL
  }

  /**
   * Selects the next contextual idle behavior based on pet condition, evolution stage, and species traits.
   */
  fun selectNextBehavior(
    snapshot: PetSnapshot,
    previous: PetBehaviorState,
    randomRoll: Float,
    secondRoll: Float = 0.5f,
  ): PetBehaviorDecision {
    if (snapshot.stage == EvolutionStage.EGG) {
      return PetBehaviorDecision(PetBehaviorState.SITTING, durationMillis = 3_000L)
    }

    val mood = moodTier(snapshot)
    if (mood == PetMoodTier.SLEEPING) {
      return PetBehaviorDecision(
        state = PetBehaviorState.SLEEPING,
        durationMillis = 3_600L,
        emote = PetEmote.SLEEP_ZZZ,
      )
    }

    val traits = PetSpeciesTraits.forSpecies(snapshot.species)
    val stageScale = when (snapshot.stage) {
      EvolutionStage.BABY -> 0.85f
      EvolutionStage.TEEN -> 0.95f
      EvolutionStage.ADULT -> 1.15f
      EvolutionStage.EGG -> 1.0f
    }

    val candidates = mutableListOf<Pair<PetBehaviorState, Float>>()
    when (mood) {
      PetMoodTier.SICK -> {
        // Sick pets must NEVER perform energetic animations or wander around the screen.
        candidates += PetBehaviorState.SITTING to 4.5f
        candidates += PetBehaviorState.BLINKING to 2.2f
        candidates += PetBehaviorState.LOOKING_AROUND to 1.0f
      }
      PetMoodTier.LOW_ENERGY -> {
        candidates += PetBehaviorState.SITTING to 3.4f * traits.sitWeight
        candidates += PetBehaviorState.BLINKING to 2.2f * traits.blinkWeight
        candidates += PetBehaviorState.LOOKING_AROUND to 1.4f * traits.lookAroundWeight
        candidates += PetBehaviorState.STRETCHING to 1.0f * traits.stretchWeight
        candidates += PetBehaviorState.IDLE_WALK to 1.1f
      }
      PetMoodTier.UNHAPPY -> {
        candidates += PetBehaviorState.SITTING to 3.0f * traits.sitWeight
        candidates += PetBehaviorState.LOOKING_AROUND to 1.8f * traits.lookAroundWeight
        candidates += PetBehaviorState.BLINKING to 1.7f * traits.blinkWeight
        candidates += PetBehaviorState.IDLE_WALK to 1.6f
        candidates += PetBehaviorState.CURIOUS to 0.7f * traits.curiousWeight
        if (traits.canScratch) {
          candidates += PetBehaviorState.SCRATCHING to 0.6f * traits.scratchWeight
        }
      }
      PetMoodTier.HAPPY -> {
        val babyCuriosity = if (snapshot.stage == EvolutionStage.BABY) 1.35f else 1.0f
        val teenPlay = if (snapshot.stage == EvolutionStage.TEEN) 1.35f else 1.0f
        val adultCalm = if (snapshot.stage == EvolutionStage.ADULT) 1.25f else 1.0f
        candidates += PetBehaviorState.IDLE_WALK to 3.0f
        candidates += PetBehaviorState.PLAYING to 2.6f * traits.playWeight * teenPlay
        candidates += PetBehaviorState.CURIOUS to 1.8f * traits.curiousWeight * babyCuriosity
        candidates += PetBehaviorState.STRETCHING to 1.4f * traits.stretchWeight
        candidates += PetBehaviorState.LOOKING_AROUND to 1.5f * traits.lookAroundWeight
        candidates += PetBehaviorState.BLINKING to 1.3f * traits.blinkWeight
        candidates += PetBehaviorState.SITTING to 1.0f * traits.sitWeight * adultCalm
        if (traits.canScratch) {
          candidates += PetBehaviorState.SCRATCHING to 1.1f * traits.scratchWeight
        }
      }
      PetMoodTier.NEUTRAL -> {
        val babyCuriosity = if (snapshot.stage == EvolutionStage.BABY) 1.3f else 1.0f
        val adultSit = if (snapshot.stage == EvolutionStage.ADULT) 1.3f else 1.0f
        candidates += PetBehaviorState.IDLE_WALK to 3.2f
        candidates += PetBehaviorState.LOOKING_AROUND to 1.8f * traits.lookAroundWeight
        candidates += PetBehaviorState.BLINKING to 1.8f * traits.blinkWeight
        candidates += PetBehaviorState.SITTING to 1.6f * traits.sitWeight * adultSit
        candidates += PetBehaviorState.STRETCHING to 1.2f * traits.stretchWeight
        candidates += PetBehaviorState.CURIOUS to 1.3f * traits.curiousWeight * babyCuriosity
        candidates += PetBehaviorState.PLAYING to 0.9f * traits.playWeight
        if (traits.canScratch) {
          candidates += PetBehaviorState.SCRATCHING to 1.0f * traits.scratchWeight
        }
      }
      PetMoodTier.SLEEPING -> Unit
    }

    // Avoid repeating the same non-walk behavior back-to-back so idle feels alive.
    val adjusted = candidates.map { (state, weight) ->
      val factor = if (state == previous && state != PetBehaviorState.IDLE_WALK) 0.25f else 1.0f
      state to (weight * factor)
    }

    val total = adjusted.sumOf { it.second.toDouble() }.toFloat().coerceAtLeast(0.001f)
    var target = randomRoll.coerceIn(0f, 0.9999f) * total
    var chosen = adjusted.last().first
    for ((state, weight) in adjusted) {
      target -= weight
      if (target <= 0f) {
        chosen = state
        break
      }
    }

    val baseDuration = when (chosen) {
      PetBehaviorState.IDLE_WALK -> if (mood == PetMoodTier.SICK) 3_600L else if (mood == PetMoodTier.HAPPY) 3_200L else 3_800L
      PetBehaviorState.LOOKING_AROUND -> 2_200L
      PetBehaviorState.BLINKING -> if (mood == PetMoodTier.SICK) 1_100L else 750L
      PetBehaviorState.STRETCHING -> 2_000L
      PetBehaviorState.SITTING -> if (mood == PetMoodTier.SICK) 4_200L else 3_000L
      PetBehaviorState.SCRATCHING -> 1_850L
      PetBehaviorState.PLAYING -> if (mood == PetMoodTier.HAPPY) 2_100L else 1_750L
      PetBehaviorState.CURIOUS -> 2_100L
      PetBehaviorState.REACTING -> 1_250L
      PetBehaviorState.GREETING -> 1_900L
      PetBehaviorState.SLEEPING -> 3_600L
    }

    val emote = when (chosen) {
      PetBehaviorState.PLAYING -> if (mood == PetMoodTier.HAPPY) PetEmote.HAPPY_SPARKLE else PetEmote.NONE
      PetBehaviorState.CURIOUS -> PetEmote.CURIOUS_QUESTION
      PetBehaviorState.SCRATCHING -> PetEmote.SCRATCH_LINES
      PetBehaviorState.SLEEPING -> PetEmote.SLEEP_ZZZ
      else -> PetEmote.NONE
    }

    val lookRight = if (mood == PetMoodTier.SICK) {
      null
    } else {
      when (chosen) {
        PetBehaviorState.LOOKING_AROUND -> secondRoll >= 0.5f
        PetBehaviorState.IDLE_WALK -> secondRoll >= 0.5f
        else -> null
      }
    }

    return PetBehaviorDecision(
      state = chosen,
      durationMillis = (baseDuration * stageScale).toLong().coerceIn(550L, 6_000L),
      lookRight = lookRight,
      emote = emote,
    )
  }

  /**
   * Produces a greeting behavior when the player returns to the app or switches slots.
   */
  fun greetingDecision(
    snapshot: PetSnapshot,
    awayDurationMillis: Long,
  ): PetBehaviorDecision? {
    if (snapshot.stage == EvolutionStage.EGG) return null
    if (awayDurationMillis < MIN_AWAY_FOR_GREETING_MILLIS) return null
    return when (moodTier(snapshot)) {
      PetMoodTier.SLEEPING -> null
      PetMoodTier.SICK -> PetBehaviorDecision(
        state = PetBehaviorState.BLINKING,
        durationMillis = 1_400L,
        emote = PetEmote.CURIOUS_QUESTION,
      )
      PetMoodTier.HAPPY -> PetBehaviorDecision(
        state = PetBehaviorState.GREETING,
        durationMillis = if (snapshot.stage == EvolutionStage.TEEN) 2_200L else 2_000L,
        emote = PetEmote.HEART,
      )
      PetMoodTier.LOW_ENERGY -> PetBehaviorDecision(
        state = PetBehaviorState.LOOKING_AROUND,
        durationMillis = 1_800L,
        emote = PetEmote.HEART,
      )
      else -> PetBehaviorDecision(
        state = PetBehaviorState.GREETING,
        durationMillis = 1_800L,
        emote = PetEmote.HAPPY_SPARKLE,
      )
    }
  }

  /**
   * Produces a contextual reaction to taps, sounds, completed care, or a new pet want.
   */
  fun reactionDecision(
    snapshot: PetSnapshot,
    kind: PetReactionKind,
  ): PetBehaviorDecision? {
    if (snapshot.stage == EvolutionStage.EGG) return null
    val mood = moodTier(snapshot)
    if (mood == PetMoodTier.SLEEPING) {
      return when (kind) {
        PetReactionKind.TAP, PetReactionKind.SOUND -> PetBehaviorDecision(
          state = PetBehaviorState.SLEEPING,
          durationMillis = 1_200L,
          emote = PetEmote.SLEEP_ZZZ,
        )
        else -> null
      }
    }
    if (mood == PetMoodTier.SICK) {
      return when (kind) {
        PetReactionKind.CARE_COMPLETE -> PetBehaviorDecision(
          state = PetBehaviorState.BLINKING,
          durationMillis = 1_300L,
          emote = PetEmote.HEART,
        )
        PetReactionKind.TAP, PetReactionKind.SOUND, PetReactionKind.REQUEST_APPEARED -> PetBehaviorDecision(
          state = PetBehaviorState.BLINKING,
          durationMillis = 1_100L,
          emote = PetEmote.CURIOUS_QUESTION,
        )
      }
    }

    return when (kind) {
      PetReactionKind.TAP -> PetBehaviorDecision(
        state = PetBehaviorState.REACTING,
        durationMillis = 1_150L,
        emote = if (mood == PetMoodTier.HAPPY) PetEmote.HEART else PetEmote.HAPPY_SPARKLE,
      )
      PetReactionKind.SOUND -> PetBehaviorDecision(
        state = PetBehaviorState.CURIOUS,
        durationMillis = 1_250L,
        emote = PetEmote.SOUND_WAVE,
      )
      PetReactionKind.CARE_COMPLETE -> PetBehaviorDecision(
        state = PetBehaviorState.PLAYING,
        durationMillis = 1_800L,
        emote = PetEmote.HEART,
      )
      PetReactionKind.REQUEST_APPEARED -> PetBehaviorDecision(
        state = PetBehaviorState.CURIOUS,
        durationMillis = 1_900L,
        emote = PetEmote.CURIOUS_QUESTION,
      )
    }
  }

  private fun smoothStep(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return x * x * (3f - 2f * x)
  }

  private fun easeInOutSine(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return (1f - kotlin.math.cos(x * PI.toFloat())) * 0.5f
  }

  private fun easeOutBack(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    val c1 = 1.70158f
    val c3 = c1 + 1f
    val xm1 = x - 1f
    return 1f + c3 * xm1 * xm1 * xm1 + c1 * xm1 * xm1
  }

  /**
   * Computes a smooth parabolic hop envelope (0 at takeoff/landing, 1 at apex)
   * along with an anticipation/landing squash factor.
   */
  private fun parabolicHop(phase: Float): Pair<Float, Float> {
    val t = phase.coerceIn(0f, 1f)
    return when {
      t < 0.14f -> {
        // Brief crouch anticipation
        val c = smoothStep(t / 0.14f)
        0f to (c * 0.085f)
      }
      t < 0.82f -> {
        // Smooth gravity parabola in air
        val u = (t - 0.14f) / 0.68f
        val height = 4f * u * (1f - u)
        val stretch = -height * 0.075f
        height to stretch
      }
      else -> {
        // Soft cushioned landing squash returning smoothly to neutral
        val l = (t - 0.82f) / 0.18f
        val rebound = sin(l * PI.toFloat())
        0f to (rebound * 0.095f)
      }
    }
  }

  /**
   * Exponentially blends [current] toward [target] for seamless transitions between behaviors.
   */
  fun blendPose(
    current: PetPoseTransform,
    target: PetPoseTransform,
    alpha: Float,
  ): PetPoseTransform {
    val a = alpha.coerceIn(0f, 1f)
    return PetPoseTransform(
      scaleX = current.scaleX + (target.scaleX - current.scaleX) * a,
      scaleY = current.scaleY + (target.scaleY - current.scaleY) * a,
      rotationDeg = current.rotationDeg + (target.rotationDeg - current.rotationDeg) * a,
      translationXDp = current.translationXDp + (target.translationXDp - current.translationXDp) * a,
      translationYDp = current.translationYDp + (target.translationYDp - current.translationYDp) * a,
      eyesClosed = target.eyesClosed,
      eyeGazeX = target.eyeGazeX,
      frameDurationMultiplier = target.frameDurationMultiplier,
      emote = target.emote,
      emoteProgress = target.emoteProgress,
    )
  }

  /**
   * Computes a lightweight, bottom-anchored, smoothly eased procedural pose transform
   * for the given state & progress (0..1).
   */
  fun computePose(
    state: PetBehaviorState,
    progress: Float,
    species: PetSpecies,
    stage: EvolutionStage,
    mood: PetMoodTier,
    lookRight: Boolean,
  ): PetPoseTransform {
    val p = progress.coerceIn(0f, 1f)
    val dir = if (lookRight) 1f else -1f
    val energyAmp = when (mood) {
      PetMoodTier.HAPPY -> 1.22f
      PetMoodTier.NEUTRAL -> 1.0f
      PetMoodTier.UNHAPPY -> 0.72f
      PetMoodTier.LOW_ENERGY -> 0.6f
      PetMoodTier.SICK -> 0.32f
      PetMoodTier.SLEEPING -> 0.5f
    }
    val stageAmp = when (stage) {
      EvolutionStage.BABY -> 1.08f
      EvolutionStage.TEEN -> 1.14f
      EvolutionStage.ADULT -> 0.94f
      EvolutionStage.EGG -> 1.0f
    }
    val amp = energyAmp * stageAmp
    val wave = sin(p * PI.toFloat())
    val doubleWave = sin(p * 2f * PI.toFloat())
    val quadWave = sin(p * 4f * PI.toFloat())

    val traits = PetSpeciesTraits.forSpecies(species)
    val isFloating = traits.movementStyle == MovementStyle.SWIM ||
      traits.movementStyle == MovementStyle.FLY ||
      traits.movementStyle == MovementStyle.FLOAT

    return when (state) {
      PetBehaviorState.IDLE_WALK -> {
        val subtleBreath = doubleWave * 0.014f
        val blinkWindow = mood != PetMoodTier.SICK && p in 0.87f..0.95f
        val gentleSway = if (mood == PetMoodTier.SICK) 0f else sin(p * 2f * PI.toFloat()) * 1.4f * amp
        PetPoseTransform(
          scaleX = 1f - subtleBreath * 0.75f,
          scaleY = 1f + subtleBreath,
          rotationDeg = gentleSway,
          eyesClosed = blinkWindow,
          frameDurationMultiplier = when (mood) {
            PetMoodTier.SICK -> 1.75f
            PetMoodTier.HAPPY -> 0.80f
            PetMoodTier.LOW_ENERGY -> 1.35f
            else -> 1.0f
          },
        )
      }

      PetBehaviorState.BLINKING -> {
        // Natural quick shut & smooth open; healthy happy pets occasionally double-blink.
        val closed = when {
          mood == PetMoodTier.SICK -> p in 0.14f..0.80f
          mood == PetMoodTier.HAPPY -> (p in 0.14f..0.34f) || (p in 0.56f..0.76f)
          else -> p in 0.20f..0.64f
        }
        val droop = (if (mood == PetMoodTier.SICK) 0.032f else 0.020f) * smoothStep(wave)
        PetPoseTransform(
          scaleX = 1f + droop * 0.75f,
          scaleY = 1f - droop,
          eyesClosed = closed,
          frameDurationMultiplier = if (mood == PetMoodTier.SICK) 1.85f else 1.25f,
        )
      }

      PetBehaviorState.LOOKING_AROUND -> {
        val gaze = when {
          p < 0.26f -> 0
          p < 0.54f -> -1
          p < 0.82f -> 1
          else -> 0
        }
        val lookCurve = when {
          p < 0.25f -> 0f
          p < 0.50f -> -easeInOutSine((p - 0.25f) / 0.25f)
          p < 0.78f -> -1f + 2f * easeInOutSine((p - 0.50f) / 0.28f)
          else -> 1f - easeInOutSine((p - 0.78f) / 0.22f)
        }
        val tilt = lookCurve * (if (mood == PetMoodTier.SICK) 1.6f else 4.8f) * amp
        val blinkBrief = p in 0.49f..0.55f
        val lift = abs(lookCurve) * (if (mood == PetMoodTier.SICK) 0f else 1.2f)
        PetPoseTransform(
          scaleX = 1f + 0.015f * abs(lookCurve),
          scaleY = 1f - 0.012f * abs(lookCurve),
          rotationDeg = tilt,
          translationYDp = -lift,
          eyeGazeX = gaze,
          eyesClosed = blinkBrief,
          frameDurationMultiplier = if (mood == PetMoodTier.SICK) 1.8f else 1.35f,
        )
      }

      PetBehaviorState.SITTING -> {
        val settle = when {
          p < 0.20f -> smoothStep(p / 0.20f)
          p > 0.82f -> smoothStep((1f - p) / 0.18f)
          else -> 1f
        }
        val breath = sin(p * 2f * PI.toFloat()) * (if (mood == PetMoodTier.SICK) 0.026f else 0.020f)
        val slump = if (mood == PetMoodTier.SICK) 0.082f else 0.058f
        val slowBlink = p in 0.44f..0.62f
        PetPoseTransform(
          scaleX = 1f + slump * settle - breath * 0.7f,
          scaleY = 1f - slump * settle + breath,
          translationYDp = if (mood == PetMoodTier.SICK) 0f else (if (isFloating) 3.2f else 1.6f) * settle,
          eyesClosed = slowBlink,
          frameDurationMultiplier = if (mood == PetMoodTier.SICK) 2.0f else 1.65f,
        )
      }

      PetBehaviorState.STRETCHING -> {
        // Anticipation crouch -> smooth full upward arc -> cozy settle
        val stretchAmt = when {
          p < 0.22f -> -smoothStep(p / 0.22f) * 0.075f
          p < 0.68f -> {
            val u = (p - 0.22f) / 0.46f
            sin(u * PI.toFloat()) * 0.135f * amp
          }
          else -> {
            val r = (p - 0.68f) / 0.32f
            -sin(r * PI.toFloat()) * 0.028f
          }
        }
        val leanPhase = if (p in 0.22f..0.68f) sin(((p - 0.22f) / 0.46f) * PI.toFloat()) else 0f
        PetPoseTransform(
          scaleX = (1f - stretchAmt * 0.72f).coerceIn(0.86f, 1.12f),
          scaleY = (1f + stretchAmt).coerceIn(0.88f, 1.17f),
          rotationDeg = dir * 4.0f * leanPhase * amp,
          translationYDp = -leanPhase * 2.4f,
          eyesClosed = p in 0.32f..0.62f,
          frameDurationMultiplier = 1.45f,
        )
      }

      PetBehaviorState.SCRATCHING -> {
        val env = when {
          p < 0.15f -> smoothStep(p / 0.15f)
          p > 0.85f -> smoothStep((1f - p) / 0.15f)
          else -> 1f
        }
        val wiggle = sin(p * 6f * PI.toFloat()) * 5.6f * amp * env
        val bob = abs(sin(p * 6f * PI.toFloat())) * 2.4f * env
        PetPoseTransform(
          scaleX = 1f + 0.032f * env,
          scaleY = 1f - 0.042f * env,
          rotationDeg = dir * wiggle,
          translationYDp = -bob,
          eyesClosed = p in 0.18f..0.76f,
          frameDurationMultiplier = 0.65f,
          emote = PetEmote.SCRATCH_LINES,
          emoteProgress = p,
        )
      }

      PetBehaviorState.PLAYING -> {
        val playAmp = if (mood == PetMoodTier.SICK) 0f else amp
        // Two smooth parabolic hops with crouch anticipation & cushioned landing squash
        val hopPhase = (p * 2f) % 1f
        val (hopHeightNorm, squash) = parabolicHop(hopPhase)
        val hopHeightDp = if (isFloating) 11.5f else 14.5f
        val swayDir = if (p < 0.5f) 1f else -1f
        PetPoseTransform(
          scaleX = (1f + squash * playAmp).coerceIn(0.89f, 1.14f),
          scaleY = (1f - squash * playAmp).coerceIn(0.87f, 1.15f),
          rotationDeg = sin(p * 2f * PI.toFloat()) * 5.5f * playAmp,
          translationXDp = swayDir * sin(hopPhase * PI.toFloat()) * 6.5f * playAmp,
          translationYDp = -hopHeightNorm * hopHeightDp * playAmp,
          frameDurationMultiplier = 0.62f,
          emote = if (mood == PetMoodTier.HAPPY) PetEmote.HAPPY_SPARKLE else PetEmote.NONE,
          emoteProgress = p,
        )
      }

      PetBehaviorState.CURIOUS -> {
        val tiltIn = when {
          p < 0.24f -> easeOutBack(p / 0.24f)
          p > 0.80f -> smoothStep((1f - p) / 0.20f)
          else -> 1f
        }
        val curiosityLift = sin(p * PI.toFloat()) * 2.8f * amp
        val sickFactor = if (mood == PetMoodTier.SICK) 0.35f else 1f
        PetPoseTransform(
          scaleX = 1f - 0.025f * tiltIn * sickFactor,
          scaleY = 1f + 0.036f * tiltIn * sickFactor,
          rotationDeg = dir * 9.2f * tiltIn * sickFactor,
          translationYDp = -curiosityLift,
          eyeGazeX = if (lookRight) 1 else -1,
          frameDurationMultiplier = 1.25f,
          emote = PetEmote.CURIOUS_QUESTION,
          emoteProgress = p,
        )
      }

      PetBehaviorState.REACTING -> {
        val reactAmp = if (mood == PetMoodTier.SICK) 0.14f else amp
        val (hopNorm, squash) = parabolicHop(p)
        PetPoseTransform(
          scaleX = (1f + squash * reactAmp).coerceIn(0.90f, 1.14f),
          scaleY = (1f - squash * reactAmp).coerceIn(0.88f, 1.14f),
          rotationDeg = sin(p * 3f * PI.toFloat()) * 4.8f * reactAmp,
          translationYDp = -hopNorm * 11.5f * reactAmp,
          frameDurationMultiplier = 0.65f,
          emote = if (mood == PetMoodTier.HAPPY) PetEmote.HEART else PetEmote.ALERT_EXCLAIM,
          emoteProgress = p,
        )
      }

      PetBehaviorState.GREETING -> {
        val greetAmp = if (mood == PetMoodTier.SICK) 0.15f else amp
        val hopPhase = (p * 2f) % 1f
        val (hopNorm, squash) = parabolicHop(hopPhase)
        PetPoseTransform(
          scaleX = (1f + squash * greetAmp).coerceIn(0.90f, 1.14f),
          scaleY = (1f - squash * greetAmp).coerceIn(0.88f, 1.15f),
          rotationDeg = sin(p * 2f * PI.toFloat()) * 6.5f * greetAmp,
          translationYDp = -hopNorm * 12.5f * greetAmp,
          frameDurationMultiplier = 0.58f,
          emote = if (mood == PetMoodTier.HAPPY) PetEmote.HEART else PetEmote.HAPPY_SPARKLE,
          emoteProgress = p,
        )
      }

      PetBehaviorState.SLEEPING -> {
        // Deep, peaceful slow sinusoidal inhale/exhale cycle
        val breath = (1f - kotlin.math.cos(p * 2f * PI.toFloat())) * 0.5f
        val expand = (breath - 0.5f) * 0.048f
        PetPoseTransform(
          scaleX = 1.032f - expand * 0.72f,
          scaleY = 0.94f + expand,
          translationYDp = 1.6f - breath * 0.7f,
          eyesClosed = true,
          frameDurationMultiplier = 2.4f,
          emote = PetEmote.SLEEP_ZZZ,
          emoteProgress = p,
        )
      }
    }
  }
}
