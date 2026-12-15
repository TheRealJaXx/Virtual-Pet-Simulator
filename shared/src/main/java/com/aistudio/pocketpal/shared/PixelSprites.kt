package com.aistudio.pocketpal.shared

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

/**
 * Pixel grid legend (16x16 for Egg/Activity circles, 24x24 for Baby/Teen/Adult species):
 * '.' = transparent
 * 'O' = dark outline (#1F1A24)
 * 'B' = primary species body
 * 'S' = shaded body / tabby stripe / spot
 * 'L' = cream highlight / plastron / light fur
 * 'C' = pink inner ear / cheek / nose / scarf
 * 'E' = dark eye pupil
 * 'I' = eye white shine (closes when sleeping)
 * 'W' = crisp white fur / muzzle / belly / stripes
 * 'R' = bright red (collar, bandana, cape, parrot)
 * 'Y' = golden yellow (bell, chick, gold clasp)
 * 'U' = cobalt blue (budgie/parrot wing)
 * 'T' = cyan highlight (budgie belly, alien core)
 * 'P' = cosmic purple (alien suit & eye)
 * 'D' = deep purple (alien suit shade & pupil)
 * 'V' = dark shell/leaf green (turtle shell)
 * 'N' = warm brown (dog ears/patches, tortoise shell)
 * 'A' = accent (beak/feet/trim)
 * 'H' = accessory primary
 * 'J' = accessory highlight/trim
 * 'M' = open mouth interior
 */
object PixelSpriteAtlas {
  private val eggFrame0 = listOf(
    "................",
    "......OOOO......",
    "....OOBBBBOO....",
    "...OBBBLLBBBO...",
    "..OBBLBLLLLBBO..",
    "..OBBBLAAABBOO..",
    ".OBBBBAABBBBBSO.",
    ".OBBBBBBBBBBBBSO",
    ".OBBLLAABBBBBSO.",
    ".OBBLLBBBBBBBSO.",
    "..OBBBBAAABBSO..",
    "..OBBBBBBBBSSO..",
    "...OBBBSSSSSO...",
    "....OOBSSSOO....",
    "......OOOO......",
    "................",
  )

  private val eggFrame1 = listOf(
    "................",
    "................",
    "......OOOO......",
    "....OOBBBBOO....",
    "...OBBBLLBBBO...",
    "..OBBLBLLLLBBO..",
    "..OBBBLAAABBOO..",
    ".OBBBBAABBBBBSO.",
    ".OBBBBBBBBBBBBSO",
    ".OBBLLAABBBBBSO.",
    ".OBBLLBBBBBBBSO.",
    "..OBBBBAAABBSO..",
    "..OBBBBBBBBSSO..",
    "...OBBBSSSSSO...",
    "....OOBSSSOO....",
    "......OOOO......",
  )

  private val eggCrack1 = listOf(
    "................",
    "......OOOO......",
    "....OOBBBBOO....",
    "...OBBBLLBBBO...",
    "..OBBLBLLLLBBO..",
    "..OBBOOBBBBOOO..",
    ".OBBBBOOOBBBBBSO",
    ".OBBBBBOBBBBOSSO",
    ".OBBLLOOOBBBBBSO",
    ".OBBLLBBOBBBBBSO",
    "..OBBBBAAABBSO..",
    "..OBBBBBBBBSSO..",
    "...OBBBSSSSSO...",
    "....OOBSSSOO....",
    "......OOOO......",
    "................",
  )

  private val eggCrack2 = listOf(
    "......OOOO......",
    "....OOBBBBOO....",
    "...OBBBLLBBBO...",
    "..OBBLBLLLLBBO..",
    "..OOOBBAAABBOO..",
    "...O..OOOOO..O..",
    ".O..OOWBBBWO..O.",
    ".OBBBBBBBBBBBBSO",
    ".OBBLOOOBBBBBBSO",
    ".OBBLLAABBBBBSO.",
    "..OBBBBAAABBSO..",
    "..OBBBBBBBBSSO..",
    "...OBBBSSSSSO...",
    "....OOBSSSOO....",
    "......OOOO......",
    "................",
  )

  val randomQuestionGrid = listOf(
    "................",
    ".....OOOOOO.....",
    "...OOBBBBBBOO...",
    "..OBBWWWWWWBBO..",
    ".OBBBWOOOOOWBBO.",
    ".OBBBWO...OWBBO.",
    ".OBBBBO..OOWBBO.",
    ".OBBBBB.OOWBBBO.",
    ".OBBBBB.OOWBBBO.",
    ".OBBBBBB..BBBBO.",
    "..OBBBBOOWBBBO..",
    "..OBBBBOOWBBBO..",
    "...OBBBBBBBBO...",
    "....OOBBBBOO....",
    ".....OOOOOO.....",
    "................",
  )


  /**
   * Universal simple circle sprite with eyes & mouth (2 frames: mouth closed, mouth open)
   * shared across every creature type during activities like eating, studying, singing, health, and cleanup.
   */
  val circleMouthClosed = listOf(
    "................",
    ".....OOOOOO.....",
    "...OOBBBBBBOO...",
    "..OBBBLLBBBBBO..",
    ".OBBBBBBBBBBBBO.",
    ".OBBEWBBBBBEWBO.",
    ".OBBEEBBBBEEBBO.",
    ".OBCBBBBBBBBCBO.",
    ".OBBBBBOOOBBBBO.",
    ".OBBBBBBBBBBBBO.",
    ".OBBBBBBBBBBBBO.",
    "..OBBBBBBBBBBO..",
    "..OOBBSSSSBBOO..",
    "...OOBSSSSBOO...",
    ".....OOOOOO.....",
    "................",
  )

  val circleMouthOpen = listOf(
    "................",
    ".....OOOOOO.....",
    "...OOBBBBBBOO...",
    "..OBBBLLBBBBBO..",
    ".OBBBBBBBBBBBBO.",
    ".OBBEWBBBBBEWBO.",
    ".OBBEEBBBBEEBBO.",
    ".OBCBBBOOOBBCBO.",
    ".OBBBBOMMMOBBBO.",
    ".OBBBBOMMMOBBBO.",
    ".OBBBBBOOOBBBBO.",
    "..OBBBBBBBBBBO..",
    "..OOBBSSSSBBOO..",
    "...OOBSSSSBOO...",
    ".....OOOOOO.....",
    "................",
  )

  val circleLookLeft = listOf(
    "................",
    ".....OOOOOO.....",
    "...OOBBBBBBOO...",
    "..OBBBLBBBBBBO..",
    ".OBBBBBBBBBBBBO.",
    ".OBEWBBBBEWBBBO.",
    ".OBEEBBBBEEBBBO.",
    ".OCBBBBBBBBCCBO.",
    ".OBBBOOOOBBBBBO.",
    ".OBBBBBBBBBBBBO.",
    ".OBBBBBBBBBBBBO.",
    "..OBBBBBBBBBBO..",
    "..OOBBSSSSBBOO..",
    "...OOBSSSSBOO...",
    ".....OOOOOO.....",
    "................",
  )

  val circleLookRight = listOf(
    "................",
    ".....OOOOOO.....",
    "...OOBBBBBBOO...",
    "..OBBBBBBLBBBO..",
    ".OBBBBBBBBBBBBO.",
    ".OBBBEWBBBBEWBO.",
    ".OBBBEEBBBBEEBO.",
    ".OBCCBBBBBBBBCO.",
    ".OBBBBBOOOOBBBO.",
    ".OBBBBBBBBBBBBO.",
    ".OBBBBBBBBBBBBO.",
    "..OBBBBBBBBBBO..",
    "..OOBBSSSSBBOO..",
    "...OOBSSSSBOO...",
    ".....OOOOOO.....",
    "................",
  )

  fun baseGrid(
    stage: EvolutionStage,
    frame: Int,
    sleeping: Boolean,
    species: PetSpecies = PetSpecies.CAT,
    eggCrackLevel: Int = 0,
  ): List<String> {
    val idx = if (sleeping) 1 else (frame % 2)
    if (stage == EvolutionStage.EGG) {
      return when {
        eggCrackLevel >= 2 -> eggCrack2
        eggCrackLevel == 1 -> eggCrack1
        idx == 0 -> eggFrame0
        else -> eggFrame1
      }
    }
    return when (species) {
      PetSpecies.DOG -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsA.dogBaby0 else PetSpriteGridsA.dogBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsA.dogTeen0 else PetSpriteGridsA.dogTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsA.dogAdult0 else PetSpriteGridsA.dogAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.CAT -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsA.catBaby0 else PetSpriteGridsA.catBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsA.catTeen0 else PetSpriteGridsA.catTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsA.catAdult0 else PetSpriteGridsA.catAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.FISH -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsA.fishBaby0 else PetSpriteGridsA.fishBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsA.fishTeen0 else PetSpriteGridsA.fishTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsA.fishAdult0 else PetSpriteGridsA.fishAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.MOUSE -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsA.mouseBaby0 else PetSpriteGridsA.mouseBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsA.mouseTeen0 else PetSpriteGridsA.mouseTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsA.mouseAdult0 else PetSpriteGridsA.mouseAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.TURTLE -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsB.turtleBaby0 else PetSpriteGridsB.turtleBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsB.turtleTeen0 else PetSpriteGridsB.turtleTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsB.turtleAdult0 else PetSpriteGridsB.turtleAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.BIRD -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsB.birdBaby0 else PetSpriteGridsB.birdBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsB.birdTeen0 else PetSpriteGridsB.birdTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsB.birdAdult0 else PetSpriteGridsB.birdAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.RABBIT -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsB.rabbitBaby0 else PetSpriteGridsB.rabbitBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsB.rabbitTeen0 else PetSpriteGridsB.rabbitTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsB.rabbitAdult0 else PetSpriteGridsB.rabbitAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.ALIEN -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsB.alienBaby0 else PetSpriteGridsB.alienBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsB.alienTeen0 else PetSpriteGridsB.alienTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsB.alienAdult0 else PetSpriteGridsB.alienAdult1
        EvolutionStage.EGG -> eggFrame0
      }
    }
  }

  /**
   * High-detail pixel-art sprite sheet drawables extracted per species and evolution stage.
   * All drawables naturally face RIGHT in 3/4 profile so mirroring when walking left turns the pet around.
   */
  fun spriteDrawableRes(species: PetSpecies, stage: EvolutionStage): Int? = when (stage) {
    EvolutionStage.EGG -> null
    EvolutionStage.BABY -> when (species) {
      PetSpecies.CAT -> R.drawable.sprite_cat_baby
      PetSpecies.DOG -> R.drawable.sprite_dog_baby
      PetSpecies.MOUSE -> R.drawable.sprite_mouse_baby
      PetSpecies.FISH -> R.drawable.sprite_fish_baby
      PetSpecies.BIRD -> R.drawable.sprite_bird_baby
      PetSpecies.TURTLE -> R.drawable.sprite_turtle_baby
      PetSpecies.RABBIT -> R.drawable.sprite_rabbit_baby
      PetSpecies.ALIEN -> R.drawable.sprite_alien_baby
    }
    EvolutionStage.TEEN -> when (species) {
      PetSpecies.CAT -> R.drawable.sprite_cat_teen
      PetSpecies.DOG -> R.drawable.sprite_dog_teen
      PetSpecies.MOUSE -> R.drawable.sprite_mouse_teen
      PetSpecies.FISH -> R.drawable.sprite_fish_teen
      PetSpecies.BIRD -> R.drawable.sprite_bird_teen
      PetSpecies.TURTLE -> R.drawable.sprite_turtle_teen
      PetSpecies.RABBIT -> R.drawable.sprite_rabbit_teen
      PetSpecies.ALIEN -> R.drawable.sprite_alien_teen
    }
    EvolutionStage.ADULT -> when (species) {
      PetSpecies.CAT -> R.drawable.sprite_cat_adult
      PetSpecies.DOG -> R.drawable.sprite_dog_adult
      PetSpecies.MOUSE -> R.drawable.sprite_mouse_adult
      PetSpecies.FISH -> R.drawable.sprite_fish_adult
      PetSpecies.BIRD -> R.drawable.sprite_bird_adult
      PetSpecies.TURTLE -> R.drawable.sprite_turtle_adult
      PetSpecies.RABBIT -> R.drawable.sprite_rabbit_adult
      PetSpecies.ALIEN -> R.drawable.sprite_alien_adult
    }
  }

  fun accessoryOverlay(accessoryId: String): List<String>? = when (accessoryId) {
    "sprout_clip" -> listOf(
      ".........JJ.JJ..........",
      ".........OHHHO..........",
      "..........OOO...........",
    ) + List(21) { "........................" }
    "tiny_beret" -> listOf(
      "........OOOOOO..........",
      "......OOHHHHJJOO........",
      ".....OHHHHHHHHHHO.......",
      ".....OOOOOOOOOOOO.......",
    ) + List(20) { "........................" }
    "golden_crown" -> listOf(
      "......O...OO...O........",
      "......OHJHHHHJHO........",
      "......OHHHHHHHHO........",
      "......OOOOOOOOOO........",
    ) + List(20) { "........................" }
    "star_glasses" -> List(7) { "........................" } + listOf(
      ".....OOOOOO..OOOOOO.....",
      ".....OHJHHOOOOHJHHO.....",
      ".....OOOOOO..OOOOOO.....",
    ) + List(14) { "........................" }
    "cozy_scarf" -> List(10) { "........................" } + listOf(
      ".....OOOOOOOOOOOO.......",
      ".....OHHHJJHHHHHO.......",
      "......OOOOOHHOOO........",
      "..........OHJHO.........",
      "..........OOOOO.........",
    ) + List(9) { "........................" }
    "retro_headphones" -> listOf(
      ".......OOOOOOOOOO.......",
      "......OJJOOOOOOJJO......",
      ".....OHO........OHO.....",
      ".....OHO........OHO.....",
      ".....OHO........OHO.....",
      "....OHJHO......OHJHO....",
      "....OHJHO......OHJHO....",
      ".....OOO........OOO.....",
    ) + List(16) { "........................" }
    else -> null
  }

  private fun colorsForSpecies(species: PetSpecies): SpeciesPaletteColors = when (species) {
    PetSpecies.DOG -> SpeciesPaletteColors(
      bodyHex = 0xFFD9A066,
      shadowHex = 0xFFB07842,
      bellyHex = 0xFFFFE5B4,
      cheekHex = 0xFFF48FB1,
      accentHex = 0xFF8D5524,
    )
    PetSpecies.CAT -> SpeciesPaletteColors(
      bodyHex = 0xFFF49D37,
      shadowHex = 0xFFD46A1A,
      bellyHex = 0xFFFFE0A3,
      cheekHex = 0xFFF48FB1,
      accentHex = 0xFFE53935,
    )
    PetSpecies.FISH -> SpeciesPaletteColors(
      bodyHex = 0xFFFF7A18,
      shadowHex = 0xFFD94B0C,
      bellyHex = 0xFFFFD166,
      cheekHex = 0xFFF48FB1,
      accentHex = 0xFFFFA94D,
    )
    PetSpecies.MOUSE -> SpeciesPaletteColors(
      bodyHex = 0xFFA6A1B8,
      shadowHex = 0xFF7B7591,
      bellyHex = 0xFFD8D5E4,
      cheekHex = 0xFFF48FB1,
      accentHex = 0xFFE53935,
    )
    PetSpecies.TURTLE -> SpeciesPaletteColors(
      bodyHex = 0xFF6CC24A,
      shadowHex = 0xFF48922E,
      bellyHex = 0xFFD7C37A,
      cheekHex = 0xFFF48FB1,
      accentHex = 0xFF2E7D32,
    )
    PetSpecies.BIRD -> SpeciesPaletteColors(
      bodyHex = 0xFFFFD93D,
      shadowHex = 0xFFE5A419,
      bellyHex = 0xFFFFF3B0,
      cheekHex = 0xFFFF9800,
      accentHex = 0xFFFF9800,
    )
    PetSpecies.RABBIT -> SpeciesPaletteColors(
      bodyHex = 0xFFFFF4F6,
      shadowHex = 0xFFE4CFD4,
      bellyHex = 0xFFFFFFFF,
      cheekHex = 0xFFF48FB1,
      accentHex = 0xFFEC609A,
    )
    PetSpecies.ALIEN -> SpeciesPaletteColors(
      bodyHex = 0xFF6FE34B,
      shadowHex = 0xFF43B02A,
      bellyHex = 0xFFB8F59E,
      cheekHex = 0xFF4A258C,
      accentHex = 0xFF7B4AE2,
    )
  }

  private data class SpeciesPaletteColors(
    val bodyHex: Long,
    val shadowHex: Long,
    val bellyHex: Long,
    val cheekHex: Long,
    val accentHex: Long,
  )

  fun resolvePixelArgb(
    ch: Char,
    palette: SpeciesPalette,
    sleeping: Boolean,
    accessoryColor: Long,
    species: PetSpecies? = null,
  ): Long? {
    val c = species?.let(::colorsForSpecies)
    val body = c?.bodyHex ?: palette.bodyHex
    val shadow = c?.shadowHex ?: palette.shadowHex
    val belly = c?.bellyHex ?: palette.bellyHex
    val cheek = c?.cheekHex ?: palette.cheekHex
    val accent = c?.accentHex ?: palette.accentHex
    return when (ch) {
      '.' -> null
      'O' -> 0xFF1F1A24
      'B' -> body
      'S' -> shadow
      'L' -> belly
      'C' -> cheek
      'A' -> accent
      'E' -> 0xFF1A161E
      'I' -> if (sleeping) body else 0xFFFFFFFF
      'W' -> if (species == null && sleeping) body else 0xFFFFFBF4
      'R' -> 0xFFE53935
      'Y' -> 0xFFFFD54F
      'U' -> 0xFF2979FF
      'T' -> 0xFF4FC3F7
      'P' -> 0xFF7B4AE2
      'D' -> 0xFF4A258C
      'K' -> if (sleeping) body else 0xFF7B4AE2
      'Q' -> if (sleeping) 0xFF1F1A24 else 0xFF4A258C
      'V' -> 0xFF2E7D32
      'N' -> 0xFF8D5524
      'H' -> accessoryColor
      'J' -> 0xFFFFF4D2
      'M' -> 0xFFE85D66
      else -> null
    }
  }

  /**
   * 12x12 pixel art grids for food items & activity props.
   */
  fun foodOrPropGrid(propId: String): List<String> = when (propId) {
    "chicken" -> listOf(
      "....OOOO....",
      "..OOKKKKOO..",
      ".OKKDDDDKKO.",
      ".OKDDDDDDKO.",
      ".OKDDDDKKOO.",
      "..OOKKKKOO..",
      "....OOOWWO..",
      ".....OOWWWO.",
      "......OOWWO.",
      ".......OOOO.",
      "............",
      "............",
    )
    "rice_ball" -> listOf(
      ".....OO.....",
      "....OWWO....",
      "...OWWWWO...",
      "..OWWWWWWO..",
      "..OWWWWWWO..",
      ".OWWWWWWWWO.",
      ".OWWNNNWWWO.",
      ".OWWNNNWWWO.",
      ".OWWNNNWWWO.",
      "..OOOOOOOO..",
      "............",
      "............",
    )
    "berry_tart" -> listOf(
      "....OOOO....",
      "...ORRRRO...",
      "..ORRYYRRO..",
      "..ORRRRRRO..",
      ".OOKKKKKKOO.",
      ".OKDDDDDDKO.",
      ".OKDDDDDDKO.",
      "..OOKKKKOO..",
      "...OOOOOO...",
      "............",
      "............",
      "............",
    )
    "warm_milk" -> listOf(
      "....OOOO....",
      "...OWWWWO...",
      "..OOWWWWOO..",
      "..OWWWWWWO..",
      "..OWNNNNWO..",
      "..OWNNNNWO..",
      "..OWWWWWWO..",
      "..OWWWWWWO..",
      "..OWWWWWWO..",
      "...OOOOOO...",
      "............",
      "............",
    )
    "berry_juice" -> listOf(
      "......OO....",
      ".....O......",
      "..OOOOOOO...",
      "..OWWWWWO...",
      "..ORRRRRO...",
      "..ORRYRRO...",
      "..ORRRRRO...",
      "..ORRRRRO...",
      "...OOOOO....",
      "............",
      "............",
      "............",
    )
    "herbal_tea" -> listOf(
      "...W...W....",
      "....W...W...",
      "..OOOOOOO...",
      ".OGGGGGGGGO.",
      ".OWWWWWWWOOO",
      ".OWWWWWWWOWO",
      ".OWWWWWWWOOO",
      "..OWWWWWWO..",
      "...OOOOOO...",
      "............",
      "............",
      "............",
    )
    "book" -> listOf(
      "............",
      ".OOOO..OOOO.",
      "OWWWWOOWWWWO",
      "OWNNWOWWNNWO",
      "OWWWWOOWWWWO",
      "OWNNWOWWNNWO",
      "OWWWWOOWWWWO",
      ".OOOOOO.OOO.",
      "............",
      "............",
      "............",
      "............",
    )
    "music_note" -> listOf(
      ".....OOOOO..",
      "....ONNNNNO.",
      "....ON...NO.",
      "....ON...NO.",
      "..OOON..OOO.",
      ".ONNNO.ONNNO",
      ".ONNNO.ONNNO",
      "..OOO...OOO.",
      "............",
      "............",
      "............",
      "............",
    )
    "health_heart" -> listOf(
      "............",
      "..OOO..OOO..",
      ".ORRROORRRO.",
      "ORRWRRRRWRRO",
      "ORRRRRRRRRRO",
      ".ORRRRRRRRO.",
      "..ORRRRRRO..",
      "...ORRRRO...",
      "....ORRO....",
      ".....OO.....",
      "............",
      "............",
    )
    "cleanup_sparkles" -> listOf(
      ".....Y......",
      "....YYY.....",
      ".....Y..GG..",
      "..Y....GWWG.",
      ".YYY...GWWG.",
      "..Y.....GG..",
      "....GG......",
      "...GWWG..Y..",
      "...GWWG.YYY.",
      "....GG...Y..",
      "............",
      "............",
    )
    "poop" -> listOf(
      ".....OO.....",
      "....OBBO....",
      "....OBKO....",
      "...OOBBOO...",
      "..OBBBBBBO..",
      "..OBBKKBBO..",
      ".OOBBBBBBOO.",
      ".OBBBBBBBBO.",
      "OBBKKKKBBBBO",
      "OBBBBBBBBBBO",
      ".OOOOOOOOOO.",
      "............",
    )
    "mop" -> listOf(
      ".....OO.....",
      ".....OK.....",
      ".....OK.....",
      ".....OK.....",
      ".....OK.....",
      "....OOOO....",
      "...OTTTTO...",
      "..OWWWWWWO..",
      ".OWWTWWTWWO.",
      ".OWWWWWWWWO.",
      "..OOOOOOOO..",
      "............",
    )
    else -> listOf(
      "....OOOO....",
      "...OYYYYO...",
      "..OYYYYYYO..",
      "...OYYYYO...",
      "....OOOO....",
      "............",
      "............",
      "............",
      "............",
      "............",
      "............",
      "............",
    )
  }

  fun resolvePropArgb(ch: Char): Long? = when (ch) {
    '.' -> null
    'O' -> 0xFF2D241E
    'K' -> 0xFFE5A443
    'D' -> 0xFFB86327
    'B' -> 0xFF8B5A2B
    'T' -> 0xFF5FB8E4
    'S' -> 0xFFC5D0DA
    'W' -> 0xFFFFFBF2
    'R' -> 0xFFE6535C
    'G' -> 0xFF5CA86A
    'Y' -> 0xFFF7C948
    'N' -> 0xFF3E4A61
    else -> null
  }
}

@Composable
fun PixelPetSprite(
  snapshot: PetSnapshot,
  modifier: Modifier = Modifier,
  actionBounce: Boolean = false,
  flipHorizontal: Boolean = false,
  eggCrackLevel: Int = 0,
  frameDurationMillis: Int = 700,
) {
  val transition = rememberInfiniteTransition(label = "pet_idle")
  val tick by transition.animateFloat(
    initialValue = 0f,
    targetValue = 2f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = frameDurationMillis, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "pet_frame",
  )

  val frame = if (actionBounce) 0 else tick.toInt() % 2
  val spriteRes = PixelSpriteAtlas.spriteDrawableRes(snapshot.species, snapshot.stage)

  if (spriteRes != null) {
    val bitmap = ImageBitmap.imageResource(id = spriteRes)
    Canvas(modifier = modifier) {
      val bmpW = bitmap.width.toFloat().coerceAtLeast(1f)
      val bmpH = bitmap.height.toFloat().coerceAtLeast(1f)
      val fitScale = minOf(size.width / bmpW, size.height / bmpH)
      val dstW = (bmpW * fitScale).roundToInt().coerceAtLeast(1)
      val dstH = (bmpH * fitScale).roundToInt().coerceAtLeast(1)
      val dstX = ((size.width - dstW) / 2f).roundToInt()
      val hopPx = when {
        snapshot.sleeping -> 0
        actionBounce -> (size.height * 0.08f).roundToInt()
        frame == 1 -> (size.height * 0.03f).roundToInt()
        else -> 0
      }
      val dstY = (size.height - dstH).roundToInt() - hopPx
      val tiltDeg = when {
        snapshot.sleeping -> 0f
        actionBounce -> -2.2f
        frame == 1 -> 1.8f
        else -> -0.8f
      }
      val sleepColorFilter = if (snapshot.sleeping) {
        ColorFilter.tint(Color(0xFFA2B3D0), BlendMode.Modulate)
      } else null

      withTransform({
        scale(
          scaleX = if (flipHorizontal) -1f else 1f,
          scaleY = if (snapshot.sleeping) 0.94f else 1f,
          pivot = Offset(size.width / 2f, size.height),
        )
        if (tiltDeg != 0f) {
          rotate(degrees = tiltDeg, pivot = Offset(size.width / 2f, size.height))
        }
      }) {
        drawImage(
          image = bitmap,
          srcOffset = IntOffset.Zero,
          srcSize = IntSize(bitmap.width, bitmap.height),
          dstOffset = IntOffset(dstX, dstY),
          dstSize = IntSize(dstW, dstH),
          alpha = if (snapshot.sleeping) 0.88f else 1f,
          colorFilter = sleepColorFilter,
          filterQuality = FilterQuality.None,
        )
      }
    }
    return
  }

  val grid = PixelSpriteAtlas.baseGrid(
    stage = snapshot.stage,
    frame = frame,
    sleeping = snapshot.sleeping,
    species = snapshot.species,
    eggCrackLevel = eggCrackLevel,
  )
  val overlay = if (snapshot.stage != EvolutionStage.EGG) {
    PixelSpriteAtlas.accessoryOverlay(snapshot.equippedAccessoryId)
  } else null
  val accessoryColor = AccessoryCatalog.findById(snapshot.equippedAccessoryId)?.previewColorHex
    ?: 0xFFE06D53

  Canvas(modifier = modifier) {
    val rows = grid.size
    val cols = grid.firstOrNull()?.length ?: 16
    val cell = (size.minDimension / cols).coerceAtLeast(1f)
    val startX = (size.width - cell * cols) / 2f
    val yHopOffset = if (actionBounce) -cell * 0.8f else 0f
    val startY = (size.height - cell * rows) / 2f + yHopOffset

    for (r in 0 until rows) {
      val rowStr = grid[r]
      val overStr = overlay?.getOrNull(r)
      for (c in 0 until cols) {
        val srcCol = if (flipHorizontal) (cols - 1 - c) else c
        val baseCh = rowStr[srcCol]
        val overCh = overStr?.getOrNull(srcCol) ?: '.'
        val chosenCh = if (overCh != '.') overCh else baseCh
        val argb = PixelSpriteAtlas.resolvePixelArgb(
          ch = chosenCh,
          palette = snapshot.speciesPalette,
          sleeping = snapshot.sleeping,
          accessoryColor = accessoryColor,
          species = snapshot.species,
        )
        if (argb != null) {
          drawRect(
            color = Color(argb),
            topLeft = Offset(startX + c * cell, startY + r * cell),
            size = Size(cell + 0.5f, cell + 0.5f),
          )
        }
      }
    }
  }
}

@Composable
fun PixelRandomEggBadge(
  modifier: Modifier = Modifier,
) {
  val grid = PixelSpriteAtlas.randomQuestionGrid
  Canvas(modifier = modifier) {
    val cols = 16
    val rows = 16
    val cell = (size.minDimension / cols).coerceAtLeast(1f)
    val startX = (size.width - cell * cols) / 2f
    val startY = (size.height - cell * rows) / 2f
    for (r in 0 until rows) {
      val rowStr = grid[r]
      for (c in 0 until cols) {
        val argb = when (rowStr[c]) {
          '.' -> null
          'O' -> 0xFF2D241E
          'B' -> 0xFFF6D98E
          'W' -> 0xFF5FB8E4
          else -> null
        }
        if (argb != null) {
          drawRect(
            color = Color(argb),
            topLeft = Offset(startX + c * cell, startY + r * cell),
            size = Size(cell + 0.5f, cell + 0.5f),
          )
        }
      }
    }
  }
}

/**
 * Simple universal circle creature sprite with eyes and mouth (mouthOpen = true / false)
 * used during all activities so animations remain light and uniform across species & stages.
 */
@Composable
fun ActivityCirclePetSprite(
  palette: SpeciesPalette,
  mouthOpen: Boolean,
  modifier: Modifier = Modifier,
) {
  val grid = if (mouthOpen) PixelSpriteAtlas.circleMouthOpen else PixelSpriteAtlas.circleMouthClosed
  Canvas(modifier = modifier) {
    val cols = 16
    val rows = 16
    val cell = (size.minDimension / cols).coerceAtLeast(1f)
    val startX = (size.width - cell * cols) / 2f
    val yOffset = if (mouthOpen) -cell * 0.35f else 0f
    val startY = (size.height - cell * rows) / 2f + yOffset

    for (r in 0 until rows) {
      val rowStr = grid[r]
      for (c in 0 until cols) {
        val argb = PixelSpriteAtlas.resolvePixelArgb(
          ch = rowStr[c],
          palette = palette,
          sleeping = false,
          accessoryColor = palette.accentHex,
        )
        if (argb != null) {
          drawRect(
            color = Color(argb),
            topLeft = Offset(startX + c * cell, startY + r * cell),
            size = Size(cell + 0.5f, cell + 0.5f),
          )
        }
      }
    }
  }
}

/**
 * Simple universal circle creature sprite shaking its head left/right ("No")
 * when a selected need is already met or medicine isn't needed.
 */
@Composable
fun ActivityCircleNoSprite(
  palette: SpeciesPalette,
  lookRight: Boolean,
  modifier: Modifier = Modifier,
) {
  val grid = if (lookRight) PixelSpriteAtlas.circleLookRight else PixelSpriteAtlas.circleLookLeft
  Canvas(modifier = modifier) {
    val cols = 16
    val rows = 16
    val cell = (size.minDimension / cols).coerceAtLeast(1f)
    val xShift = if (lookRight) cell * 0.55f else -cell * 0.55f
    val startX = (size.width - cell * cols) / 2f + xShift
    val startY = (size.height - cell * rows) / 2f

    for (r in 0 until rows) {
      val rowStr = grid[r]
      for (c in 0 until cols) {
        val argb = PixelSpriteAtlas.resolvePixelArgb(
          ch = rowStr[c],
          palette = palette,
          sleeping = false,
          accessoryColor = palette.accentHex,
        )
        if (argb != null) {
          drawRect(
            color = Color(argb),
            topLeft = Offset(startX + c * cell, startY + r * cell),
            size = Size(cell + 0.5f, cell + 0.5f),
          )
        }
      }
    }
  }
}

/**
 * 16x16 pixel syringe that empties in 4 discrete steps:
 * step = 0 (full) -> 1 (3/4) -> 2 (2/4) -> 3 (1/4) -> 4 (empty).
 */
@Composable
fun PixelSyringeSprite(
  step: Int,
  modifier: Modifier = Modifier,
) {
  val clampedStep = step.coerceIn(0, 4)
  Canvas(modifier = modifier) {
    val cols = 12
    val rows = 16
    val cell = (size.minDimension / rows).coerceAtLeast(1f)
    val startX = (size.width - cell * cols) / 2f
    val startY = (size.height - cell * rows) / 2f

    val outline = Color(0xFF2D241E)
    val silver = Color(0xFFC5D0DA)
    val glass = Color(0xFFFFFBF2)
    val serum = Color(0xFF5FB8E4)
    val stopper = Color(0xFFE6535C)

    fun px(c: Int, r: Int, color: Color) {
      drawRect(
        color = color,
        topLeft = Offset(startX + c * cell, startY + r * cell),
        size = Size(cell + 0.5f, cell + 0.5f),
      )
    }

    val topPlungerRow = 1 + clampedStep
    for (c in 3..8) px(c, topPlungerRow, outline)
    for (r in (topPlungerRow + 1)..(topPlungerRow + 4)) {
      px(5, r, silver)
      px(6, r, silver)
    }
    val stopperRow = topPlungerRow + 5
    for (c in 4..7) px(c, stopperRow, stopper)

    px(2, 6, outline)
    px(3, 6, outline)
    px(8, 6, outline)
    px(9, 6, outline)
    for (r in 7..10) {
      px(3, r, outline)
      px(8, r, outline)
      val hasSerum = r >= 7 + clampedStep
      for (c in 4..7) {
        if (r != stopperRow) {
          px(c, r, if (hasSerum) serum else glass)
        }
      }
    }
    for (c in 3..8) px(c, 11, outline)

    px(5, 12, outline)
    px(6, 12, outline)
    px(5, 13, silver)
    px(6, 13, outline)
    px(5, 14, silver)
    px(5, 15, outline)
  }
}

/**
 * Renders a 12x12 pixel-art food or activity prop.
 */
@Composable
fun PixelFoodOrPropSprite(
  propId: String,
  modifier: Modifier = Modifier,
  bitesTaken: Int = 0,
) {
  val grid = PixelSpriteAtlas.foodOrPropGrid(propId)
  Canvas(modifier = modifier) {
    if (bitesTaken >= 4) return@Canvas
    val cols = 12
    val rows = 12
    val cell = (size.minDimension / cols).coerceAtLeast(1f)
    val startX = (size.width - cell * cols) / 2f
    val startY = (size.height - cell * rows) / 2f

    for (r in 0 until rows) {
      val rowStr = grid[r]
      for (c in 0 until cols) {
        val hiddenByBite = when (bitesTaken) {
          1 -> c < 4 && r < 6
          2 -> c < 6
          3 -> c < 7 || r < 5
          else -> false
        }
        if (hiddenByBite) continue
        val argb = PixelSpriteAtlas.resolvePropArgb(rowStr[c])
        if (argb != null) {
          drawRect(
            color = Color(argb),
            topLeft = Offset(startX + c * cell, startY + r * cell),
            size = Size(cell + 0.5f, cell + 0.5f),
          )
        }
      }
    }
  }
}

/**
 * Retro pixel-art mini explosion: expanding golden/orange burst ring + flying eggshell shards
 * shown right after the hatching shake before revealing the baby PocketPal.
 */
@Composable
fun PixelEggExplosionSprite(
  progress: Float,
  modifier: Modifier = Modifier,
) {
  val p = progress.coerceIn(0f, 1f)
  Canvas(modifier = modifier) {
    val gridSize = 24
    val cell = (size.minDimension / gridSize).coerceAtLeast(1f)
    val cx = size.width / 2f
    val cy = size.height / 2f

    fun drawBlock(xPx: Float, yPx: Float, cells: Float, color: Color) {
      val s = cell * cells
      drawRect(
        color = color,
        topLeft = Offset(xPx - s / 2f, yPx - s / 2f),
        size = Size(s, s),
      )
    }

    val cream = Color(0xFFFFFBF2)
    val outline = Color(0xFF2D241E)
    val gold = Color(0xFFF6D98E)
    val burst = Color(0xFFE86F68)
    val bright = Color(0xFFFFF4C2)

    // Brief central flash & expanding pixel burst ring
    if (p < 0.55f) {
      val flashAlpha = (1f - (p / 0.55f)).coerceIn(0f, 1f)
      val coreRadius = (1.5f + p * 7.5f) * cell
      drawBlock(cx, cy, 4.2f - p * 3f, bright.copy(alpha = flashAlpha))
      val ringDirs = listOf(
        1f to 0f, -1f to 0f, 0f to 1f, 0f to -1f,
        0.7f to 0.7f, -0.7f to 0.7f, 0.7f to -0.7f, -0.7f to -0.7f,
      )
      ringDirs.forEachIndexed { idx, (dx, dy) ->
        val c = if (idx % 2 == 0) gold else burst
        drawBlock(
          cx + dx * coreRadius,
          cy + dy * coreRadius,
          1.4f,
          c.copy(alpha = flashAlpha),
        )
      }
    }

    // 8 flying eggshell fragments + outer sparkles
    val shardAlpha = (1f - ((p - 0.55f).coerceAtLeast(0f) / 0.45f)).coerceIn(0f, 1f)
    val travel = (2.2f + p * 9.5f) * cell
    val shards = listOf(
      Triple(-0.95f, -0.65f, true),
      Triple(0.95f, -0.65f, true),
      Triple(-0.85f, 0.45f, true),
      Triple(0.85f, 0.45f, true),
      Triple(0f, -1.0f, false),
      Triple(-1.05f, 0f, false),
      Triple(1.05f, 0f, false),
      Triple(0.4f, -0.95f, false),
    )
    shards.forEach { (dx, dy, isShell) ->
      val sx = cx + dx * travel
      val sy = cy + dy * travel
      if (isShell) {
        drawBlock(sx, sy, 2.0f, outline.copy(alpha = shardAlpha))
        drawBlock(sx, sy, 1.3f, cream.copy(alpha = shardAlpha))
      } else {
        drawBlock(sx, sy, 1.1f, gold.copy(alpha = shardAlpha))
      }
    }
  }
}

