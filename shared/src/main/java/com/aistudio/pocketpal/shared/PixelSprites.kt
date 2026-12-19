package com.aistudio.pocketpal.shared

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay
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
      PetSpecies.HAMSTER -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsC.hamsterBaby0 else PetSpriteGridsC.hamsterBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsC.hamsterTeen0 else PetSpriteGridsC.hamsterTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsC.hamsterAdult0 else PetSpriteGridsC.hamsterAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.FERRET -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsC.ferretBaby0 else PetSpriteGridsC.ferretBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsC.ferretTeen0 else PetSpriteGridsC.ferretTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsC.ferretAdult0 else PetSpriteGridsC.ferretAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.HEDGEHOG -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsC.hedgehogBaby0 else PetSpriteGridsC.hedgehogBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsC.hedgehogTeen0 else PetSpriteGridsC.hedgehogTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsC.hedgehogAdult0 else PetSpriteGridsC.hedgehogAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.DINOSAUR -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsC.dinosaurBaby0 else PetSpriteGridsC.dinosaurBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsC.dinosaurTeen0 else PetSpriteGridsC.dinosaurTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsC.dinosaurAdult0 else PetSpriteGridsC.dinosaurAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.UNICORN -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsD.unicornBaby0 else PetSpriteGridsD.unicornBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsD.unicornTeen0 else PetSpriteGridsD.unicornTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsD.unicornAdult0 else PetSpriteGridsD.unicornAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.PENGUIN -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsD.penguinBaby0 else PetSpriteGridsD.penguinBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsD.penguinTeen0 else PetSpriteGridsD.penguinTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsD.penguinAdult0 else PetSpriteGridsD.penguinAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.FOX -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsD.foxBaby0 else PetSpriteGridsD.foxBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsD.foxTeen0 else PetSpriteGridsD.foxTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsD.foxAdult0 else PetSpriteGridsD.foxAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.FROG -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) PetSpriteGridsD.frogBaby0 else PetSpriteGridsD.frogBaby1
        EvolutionStage.TEEN -> if (idx == 0) PetSpriteGridsD.frogTeen0 else PetSpriteGridsD.frogTeen1
        EvolutionStage.ADULT -> if (idx == 0) PetSpriteGridsD.frogAdult0 else PetSpriteGridsD.frogAdult1
        EvolutionStage.EGG -> eggFrame0
      }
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
    "flower_bow" -> listOf(
      ".......OO......OO.......",
      "......OHHO.OO.OHHO......",
      ".....OHHHOJOOJOHHHO.....",
      "......OHHOJOOJOHHO......",
      ".......OOO.OO.OOO.......",
    ) + List(19) { "........................" }
    "wizard_hat" -> listOf(
      "...........OO...........",
      "..........OHHO..........",
      ".........OHJHO..........",
      "........OHHHHHO.........",
      ".......OOHJHHOOO........",
      ".....OOHHHHHHHHHHOO.....",
      "....OOOOOOOOOOOOOOOO....",
    ) + List(17) { "........................" }
    "angel_halo" -> listOf(
      ".......OOOOOOOOOO.......",
      "......OJJHHHHHHJJO......",
      "......OHHOOOOOOHHO......",
      ".......OOOOOOOOOO.......",
    ) + List(20) { "........................" }
    "royal_cape" -> List(10) { "........................" } + listOf(
      "....OOOOOOOOOOOOOOOO....",
      "....OHHHJJOOOOJJHHHO....",
      "...OHHHHHHHOOHHHHHHHO...",
      "...OHHHHHHHHHHHHHHHHO...",
      "..OHHHHHHHHHHHHHHHHHHO..",
      "..OOOOOOOOOOOOOOOOOOOO..",
    ) + List(8) { "........................" }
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
    PetSpecies.HAMSTER -> SpeciesPaletteColors(
      bodyHex = 0xFFF49D37,
      shadowHex = 0xFFD46A1A,
      bellyHex = 0xFFFFF4DC,
      cheekHex = 0xFFF48FB1,
      accentHex = 0xFF8C522B,
    )
    PetSpecies.FERRET -> SpeciesPaletteColors(
      bodyHex = 0xFFD18F4E,
      shadowHex = 0xFF8C522B,
      bellyHex = 0xFFFFF3DC,
      cheekHex = 0xFFF48FB1,
      accentHex = 0xFF6C462F,
    )
    PetSpecies.HEDGEHOG -> SpeciesPaletteColors(
      bodyHex = 0xFF8C522B,
      shadowHex = 0xFF5D341B,
      bellyHex = 0xFFFFE5C2,
      cheekHex = 0xFFF48FB1,
      accentHex = 0xFF78D638,
    )
    PetSpecies.DINOSAUR -> SpeciesPaletteColors(
      bodyHex = 0xFF78D638,
      shadowHex = 0xFF48942B,
      bellyHex = 0xFFDDF57A,
      cheekHex = 0xFFF48FB1,
      accentHex = 0xFFE63D2E,
    )
    PetSpecies.UNICORN -> SpeciesPaletteColors(
      bodyHex = 0xFFFFF8FC,
      shadowHex = 0xFFE1CDDA,
      bellyHex = 0xFFFFFFFF,
      cheekHex = 0xFFF57CA6,
      accentHex = 0xFF5CD6FF,
    )
    PetSpecies.PENGUIN -> SpeciesPaletteColors(
      bodyHex = 0xFF50526E,
      shadowHex = 0xFF34364E,
      bellyHex = 0xFFFFFDF9,
      cheekHex = 0xFFF48FB1,
      accentHex = 0xFFE63D2E,
    )
    PetSpecies.FOX -> SpeciesPaletteColors(
      bodyHex = 0xFFF27D22,
      shadowHex = 0xFFC75214,
      bellyHex = 0xFFFFFBF2,
      cheekHex = 0xFFF48FB1,
      accentHex = 0xFF2D241E,
    )
    PetSpecies.FROG -> SpeciesPaletteColors(
      bodyHex = 0xFF78D638,
      shadowHex = 0xFF48942B,
      bellyHex = 0xFFE8F7BA,
      cheekHex = 0xFFF57CA6,
      accentHex = 0xFFFFD230,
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
      'O' -> 0xFF141424
      'B' -> body
      'S' -> shadow
      'L' -> belly
      'C' -> if (species != null) 0xFFF57CA6 else cheek
      'c' -> 0xFFC94277
      'A' -> accent
      'E' -> if (species != null && sleeping) 0xFF423E56 else 0xFF14121E
      'I' -> if (sleeping) body else 0xFFFFFFFF
      'W' -> if (species == null && sleeping) body else 0xFFFFFDF9
      'w' -> 0xFFE1CDDA
      'R' -> 0xFFE63D2E
      'r' -> 0xFFA82124
      'Y' -> 0xFFFFD230
      'y' -> 0xFFF29A22
      'U' -> 0xFF2E86EB
      'b' -> 0xFF5CD6FF
      'T' -> 0xFF4FC3F7
      'P' -> if (species != null && sleeping) 0xFF3E355A else 0xFF854CE6
      'p' -> 0xFF49238C
      'D' -> 0xFF4A258C
      'K' -> if (sleeping) body else 0xFF7B4AE2
      'Q' -> if (sleeping) 0xFF1F1A24 else 0xFF4A258C
      'V' -> 0xFF2E7D32
      'G' -> 0xFF78D638
      'g' -> 0xFF48942B
      'N' -> 0xFFD18F4E
      'n' -> 0xFF8C522B
      'F' -> 0xFFA6A4BD
      'f' -> 0xFF6C6985
      'H' -> accessoryColor
      'J' -> 0xFFFFF4D2
      'M' -> 0xFFE85D66
      else -> null
    }
  }

  /**
   * Gently desaturates and cools non-outline pixels so sick pets look tired/feverish
   * while remaining clearly recognizable across all 16 species.
   */
  fun applySickTint(argb: Long, pixelChar: Char): Long {
    if (pixelChar == 'O' || pixelChar == 'E') return argb
    val a = (argb ushr 24) and 0xFFL
    val r = ((argb ushr 16) and 0xFFL).toInt()
    val g = ((argb ushr 8) and 0xFFL).toInt()
    val b = (argb and 0xFFL).toInt()
    if (pixelChar == 'I') {
      // Slightly dimmed cool eye shine for droopy/tired look
      return (a shl 24) or (0xD2L shl 16) or (0xD4L shl 8) or 0xE6L
    }
    // Slight desaturation + subtle cool pale-lavender/green fever wash
    val lum = (0.299f * r + 0.587f * g + 0.114f * b)
    val desatR = r + (lum - r) * 0.24f
    val desatG = g + (lum - g) * 0.24f
    val desatB = b + (lum - b) * 0.24f
    val washR = (desatR * 0.86f + 196f * 0.14f).roundToInt().coerceIn(0, 255)
    val washG = (desatG * 0.86f + 210f * 0.14f).roundToInt().coerceIn(0, 255)
    val washB = (desatB * 0.86f + 202f * 0.14f).roundToInt().coerceIn(0, 255)
    return (a shl 24) or (washR.toLong() shl 16) or (washG.toLong() shl 8) or washB.toLong()
  }

  /**
   * 12x12 pixel wavy purple sick/fever lines (2 animated frames).
   */
  val sickWavesFrame0 = listOf(
    "...P...P....",
    "..PP...PP...",
    ".pP...pP....",
    ".pP...pP....",
    "..pP...pP...",
    "...pP...pP..",
    "...pP...pP..",
    "..pP...pP...",
    ".pP...pP....",
    ".pP...pP....",
    "..p....p....",
    "............",
  )

  val sickWavesFrame1 = listOf(
    "............",
    "..P....P....",
    "..pP...pP...",
    "...pP...pP..",
    "...pP...pP..",
    "..pP...pP...",
    ".pP...pP....",
    ".pP...pP....",
    "..pP...pP...",
    "...pP...pP..",
    "...p....p...",
    "............",
  )

  /**
   * 12x16 pixel fever thermometer with pulsing red alert ticks on the left.
   */
  val sickThermometerFrame0 = listOf(
    "......OOOO..",
    ".....OWWWWO.",
    ".....OWPPWO.",
    ".RR..OWPPWO.",
    "..RR.OWWSWO.",
    ".....OWRRWO.",
    ".RR..OWRLWO.",
    "RR...OWRRWO.",
    ".....OWRRWO.",
    "....OWWRLWWO",
    "....OWRRRRWO",
    "....OWRLRRWO",
    "....OORrRrOO",
    ".....OORrOO.",
    "......OOOO..",
    "............",
  )

  val sickThermometerFrame1 = listOf(
    "......OOOO..",
    ".....OWWWWO.",
    "..RR.OWPPWO.",
    "...R.OWPPWO.",
    ".....OWRLWO.",
    ".....OWRRWO.",
    "..RR.OWRLWO.",
    ".RR..OWRRWO.",
    ".....OWRRWO.",
    "....OWWRLWWO",
    "....OWRRRRWO",
    "....OWRLRRWO",
    "....OORrRrOO",
    ".....OORrOO.",
    "......OOOO..",
    "............",
  )

  fun resolveSickEffectArgb(ch: Char): Long? = when (ch) {
    '.' -> null
    'O' -> 0xFF141424
    'W' -> 0xFFFFFDF9
    'S' -> 0xFFD8DCE8
    'P' -> 0xFF6B5698
    'p' -> 0xFF53407B
    'R' -> 0xFFE63D2E
    'r' -> 0xFFB82320
    'L' -> 0xFFFF8B78
    else -> null
  }

  /**
   * 12x12 pixel art grids for food items & activity props.
   */
  fun foodOrPropGrid(propId: String): List<String> = when (propId) {
    "plain_cracker" -> listOf(
      "............",
      "..OOOOOOOO..",
      ".OYYYYYYYYO.",
      ".OYKYYYYKYO.",
      ".OYYYYYYYYO.",
      ".OYYKYYKYYO.",
      ".OYYYYYYYYO.",
      ".OYKYYYYKYO.",
      ".OYYYYYYYYO.",
      "..OOOOOOOO..",
      "............",
      "............",
    )
    "plain_water" -> listOf(
      "...OOOOOO...",
      "..OWWWWWWO..",
      "..OWGGGGWO..",
      "..OGWWWWGO..",
      "..OGGGGGGO..",
      "..OGGWGGGO..",
      "..OGGGGGGO..",
      "..OGGGGGGO..",
      "...OOOOOO...",
      "............",
      "............",
      "............",
    )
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
    "pet_sitter" -> listOf(
      "....OOOO....",
      "...OYYYYO...",
      "..OBBBBBBO..",
      "..OWOWWOWO..",
      "..OWWWWWWO..",
      "...OOWWOO...",
      "..OOTTTTOO..",
      ".OWWTWWTWWO.",
      ".OOWWWWWWOO.",
      "..OOWWWWOO..",
      "..OON..NOO..",
      "..OO....OO..",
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
  silhouette: Boolean = false,
  silhouetteColor: Color = Color(0xFF3E4452),
) {
  var animatedFrame by remember { mutableIntStateOf(0) }
  LaunchedEffect(frameDurationMillis, actionBounce, silhouette) {
    if (actionBounce || silhouette) {
      animatedFrame = 0
    } else {
      val halfPeriodMs = (frameDurationMillis / 2L).coerceAtLeast(120L)
      while (true) {
        delay(halfPeriodMs)
        animatedFrame = 1 - animatedFrame
      }
    }
  }

  val frame = if (actionBounce || silhouette) 0 else animatedFrame
  val grid = PixelSpriteAtlas.baseGrid(
    stage = snapshot.stage,
    frame = frame,
    sleeping = snapshot.sleeping,
    species = snapshot.species,
    eggCrackLevel = eggCrackLevel,
  )
  val overlay = if (!silhouette && snapshot.stage != EvolutionStage.EGG) {
    PixelSpriteAtlas.accessoryOverlay(snapshot.equippedAccessoryId)
  } else null
  val accessoryColor = AccessoryCatalog.findById(snapshot.equippedAccessoryId)?.previewColorHex
    ?: 0xFFE06D53

  val isSickVisual = !silhouette && snapshot.sick && snapshot.stage != EvolutionStage.EGG

  Canvas(modifier = modifier) {
    val rows = grid.size
    val cols = grid.firstOrNull()?.length ?: 16
    val baseCell = (size.minDimension / cols).coerceAtLeast(1f)
    // Slightly slumped/flattened posture when sick so the pet looks weak & tired.
    val cellX = if (isSickVisual) baseCell * 1.03f else baseCell
    val cellY = if (isSickVisual) baseCell * 0.90f else baseCell
    val startX = (size.width - cellX * cols) / 2f
    val yHopOffset = if (actionBounce && !isSickVisual) -baseCell * 0.8f else 0f
    val startY = (size.height - cellY * rows) + yHopOffset

    for (r in 0 until rows) {
      val rowStr = grid[r]
      val overStr = overlay?.getOrNull(r)
      for (c in 0 until cols) {
        val srcCol = if (flipHorizontal) (cols - 1 - c) else c
        val baseCh = rowStr[srcCol]
        val overCh = overStr?.getOrNull(srcCol) ?: '.'
        val chosenCh = if (overCh != '.') overCh else baseCh
        if (silhouette) {
          if (baseCh != '.') {
            drawRect(
              color = silhouetteColor,
              topLeft = Offset(startX + c * cellX, startY + r * cellY),
              size = Size(cellX + 0.5f, cellY + 0.5f),
            )
          }
        } else {
          val rawArgb = PixelSpriteAtlas.resolvePixelArgb(
            ch = chosenCh,
            palette = snapshot.speciesPalette,
            sleeping = snapshot.sleeping,
            accessoryColor = accessoryColor,
            species = snapshot.species,
          )
          if (rawArgb != null) {
            val finalArgb = if (isSickVisual) {
              PixelSpriteAtlas.applySickTint(rawArgb, chosenCh)
            } else {
              rawArgb
            }
            drawRect(
              color = Color(finalArgb),
              topLeft = Offset(startX + c * cellX, startY + r * cellY),
              size = Size(cellX + 0.5f, cellY + 0.5f),
            )
          }
        }
      }
    }
  }
}

@Composable
fun PixelAccessoryIcon(
  accessoryId: String,
  accentColorHex: Long,
  modifier: Modifier = Modifier,
) {
  val fullGrid = PixelSpriteAtlas.accessoryOverlay(accessoryId) ?: return
  val activeRows = fullGrid.withIndex().filter { (_, row) -> row.any { it != '.' } }
  if (activeRows.isEmpty()) return
  val minR = activeRows.first().index
  val maxR = activeRows.last().index
  val minC = activeRows.minOf { (_, row) -> row.indexOfFirst { it != '.' } }
  val maxC = activeRows.maxOf { (_, row) -> row.indexOfLast { it != '.' } }
  val cropH = (maxR - minR + 1).coerceAtLeast(1)
  val cropW = (maxC - minC + 1).coerceAtLeast(1)
  val dim = maxOf(cropW, cropH)

  Canvas(modifier = modifier) {
    val cell = (size.minDimension / dim.toFloat()).coerceAtLeast(1f)
    val startX = (size.width - cropW * cell) / 2f
    val startY = (size.height - cropH * cell) / 2f
    for (r in minR..maxR) {
      val rowStr = fullGrid[r]
      for (c in minC..maxC) {
        val ch = rowStr[c]
        if (ch != '.') {
          val argb = PixelSpriteAtlas.resolvePixelArgb(
            ch = ch,
            palette = SpeciesPalette.SAGE_MOSS,
            sleeping = false,
            accessoryColor = accentColorHex,
          )
          if (argb != null) {
            drawRect(
              color = Color(argb),
              topLeft = Offset(startX + (c - minC) * cell, startY + (r - minR) * cell),
              size = Size(cell + 0.5f, cell + 0.5f),
            )
          }
        }
      }
    }
  }
}

/**
 * Animated purple wavy sick/fever lines shown upper-left of a sick pet.
 */
@Composable
fun PixelSickWavyLines(
  modifier: Modifier = Modifier,
  frameDurationMillis: Int = 520,
) {
  var frame by remember { mutableIntStateOf(0) }
  LaunchedEffect(frameDurationMillis) {
    val halfMs = (frameDurationMillis / 2L).coerceAtLeast(180L)
    while (true) {
      delay(halfMs)
      frame = 1 - frame
    }
  }
  val grid = if (frame == 0) PixelSpriteAtlas.sickWavesFrame0 else PixelSpriteAtlas.sickWavesFrame1
  Canvas(modifier = modifier) {
    val rows = grid.size
    val cols = grid.firstOrNull()?.length ?: 12
    val cell = (size.minDimension / maxOf(rows, cols)).coerceAtLeast(1f)
    val startX = (size.width - cell * cols) / 2f
    val startY = (size.height - cell * rows) / 2f
    for (r in 0 until rows) {
      val rowStr = grid[r]
      for (c in 0 until cols) {
        val argb = PixelSpriteAtlas.resolveSickEffectArgb(rowStr[c])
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
 * Animated pixel-art fever thermometer with pulsing red alert ticks shown upper-right of a sick pet.
 */
@Composable
fun PixelSickThermometer(
  modifier: Modifier = Modifier,
  frameDurationMillis: Int = 620,
) {
  var frame by remember { mutableIntStateOf(0) }
  LaunchedEffect(frameDurationMillis) {
    val halfMs = (frameDurationMillis / 2L).coerceAtLeast(220L)
    while (true) {
      delay(halfMs)
      frame = 1 - frame
    }
  }
  val grid = if (frame == 0) PixelSpriteAtlas.sickThermometerFrame0 else PixelSpriteAtlas.sickThermometerFrame1
  Canvas(modifier = modifier) {
    val rows = grid.size
    val cols = grid.firstOrNull()?.length ?: 12
    val cell = (size.minDimension / rows).coerceAtLeast(1f)
    val startX = (size.width - cell * cols) / 2f
    val startY = (size.height - cell * rows) / 2f
    for (r in 0 until rows) {
      val rowStr = grid[r]
      for (c in 0 until cols) {
        val argb = PixelSpriteAtlas.resolveSickEffectArgb(rowStr[c])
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
 * Flat pixel-stepped muted teal-green ground shadow under a sick pet.
 */
@Composable
fun PixelSickGroundShadow(
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val shadowColor = Color(0xFF42A885).copy(alpha = 0.58f)
    val edgeColor = Color(0xFF42A885).copy(alpha = 0.36f)
    val h = size.height
    val w = size.width
    drawRect(
      color = edgeColor,
      topLeft = Offset(w * 0.14f, h * 0.0f),
      size = Size(w * 0.72f, h * 0.35f),
    )
    drawRect(
      color = shadowColor,
      topLeft = Offset(w * 0.04f, h * 0.30f),
      size = Size(w * 0.92f, h * 0.42f),
    )
    drawRect(
      color = edgeColor,
      topLeft = Offset(w * 0.18f, h * 0.70f),
      size = Size(w * 0.64f, h * 0.30f),
    )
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

