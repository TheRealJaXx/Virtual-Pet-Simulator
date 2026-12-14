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
import androidx.compose.ui.graphics.Color

/**
 * 16x16 pixel grid legend:
 * '.' = transparent
 * 'O' = dark espresso outline (#2D241E)
 * 'B' = primary species body
 * 'S' = shaded body / shell / stripe
 * 'L' = belly / highlight / muzzle
 * 'C' = rosy cheek / beak / pink inner detail
 * 'E' = eye (open / closed handled dynamically)
 * 'W' = white eye shine
 * 'A' = accent (ears/crest/spots/fins/shell rim)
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

  // --- DOG (right-facing, floppy ear, collar accent, wagging tail & trotting paws) ---
  private val dogBaby0 = listOf(
    "................",
    "................",
    "................",
    ".....OOOOO......",
    "....OAAABBOO....",
    "...OAAABBBWEO...",
    "...OAAOBBLLEOO..",
    "...OBBBLLLLLO...",
    "..OOBBBBBLLOO...",
    ".OABBBBBLLBO....",
    "..OOBBBBBSSO....",
    "....OBB..BBO....",
    "....OOO..OOO....",
    "................",
    "................",
    "................",
  )

  private val dogBaby1 = listOf(
    "................",
    "................",
    ".....OOOOO......",
    "....OAAABBOO....",
    "...OAAABBBWEO...",
    "...OAAOBBLLEOO..",
    "...OBBBLLLLLO...",
    ".OOOBBBBBLLOO...",
    ".OABBBBBLLBO....",
    "...OOBBBBBSSO...",
    "....OBO..OBO....",
    "....OOO..OOO....",
    "................",
    "................",
    "................",
    "................",
  )

  private val dogTeen0 = listOf(
    "................",
    ".....OOOOO......",
    "....OAAABBOO....",
    "...OAAABBBWEO...",
    "...OAAOBBLLLEOO.",
    "...OBBBBLLLLOO..",
    "....OOCCCCOO....",
    "..OOOBBBLLLBO...",
    ".OAABBBBBLLBO...",
    "..OOBBBBBLLSO...",
    "...OBBBBSSSSO...",
    "...OOBO..OBOO...",
    "...OOBO..OBOO...",
    "...OOOO..OOOO...",
    "................",
    "................",
  )

  private val dogTeen1 = listOf(
    "................",
    "................",
    ".....OOOOO......",
    "....OAAABBOO....",
    "...OAAABBBWEO...",
    "...OAAOBBLLLEOO.",
    "...OBBBBLLLLOO..",
    ".OO.OOCCCCOO....",
    ".OAABBBBLLLBO...",
    "..OOBBBBBLLSO...",
    "...OBBBBSSSSO...",
    "....OBO..OBO....",
    "...OOBO..OBOO...",
    "...OOOO..OOOO...",
    "................",
    "................",
  )

  private val dogAdult0 = listOf(
    ".....OOOOOO.....",
    "....OAAAABBBO...",
    "...OAAAABBBWEO..",
    "...OAAAOBBLLLEOO",
    "...OBBBBBLLLLOO.",
    "....OOBCCCCBOO..",
    ".OOOOBBBBBLLBO..",
    "OAAABBBBBBLLBOO.",
    ".OOOBBBBBBLLSO..",
    "...OBBBBBSSSSO..",
    "...OOBBO..OBBOO.",
    "...OOBBO..OBBOO.",
    "...OOBBO..OBBOO.",
    "...OOOOO..OOOOO.",
    "................",
    "................",
  )

  private val dogAdult1 = listOf(
    "................",
    ".....OOOOOO.....",
    "....OAAAABBBO...",
    "...OAAAABBBWEO..",
    "...OAAAOBBLLLEOO",
    "...OBBBBBLLLLOO.",
    ".OO.OOBCCCCBOO..",
    "OAAABBBBBBLLBO..",
    ".OOOBBBBBBLLSO..",
    "...OBBBBBSSSSO..",
    "....OBBO..OBBO..",
    "...OOBBO..OBBOO.",
    "...OOOOO..OOOOO.",
    "................",
    "................",
    "................",
  )

  // --- CAT (right-facing, pointy ears, whiskers/pink nose, curled tail) ---
  private val catBaby0 = listOf(
    "................",
    "................",
    "....OO...OO.....",
    "....OAO.OAO.....",
    "....OBBOBBO.....",
    "...OBBBWEEBO....",
    "...OBCLLLCEO....",
    "..OOOBBLLLOO....",
    ".OOBBBBBLLBO....",
    ".OOBBBBBSSOO....",
    "..OOB..BBOO.....",
    "....OO..OO......",
    "................",
    "................",
    "................",
    "................",
  )

  private val catBaby1 = listOf(
    "................",
    "................",
    "....OO...OO.....",
    "....OAO.OAO.....",
    "....OBBOBBO.....",
    "...OBBBWEEBO....",
    "...OBCLLLCEO....",
    ".OOOOBBLLLOO....",
    ".OOBBBBBLLBO....",
    "..OOBBBBSSOO....",
    "...OOB..BBOO....",
    "...OOO..OOO.....",
    "................",
    "................",
    "................",
    "................",
  )

  private val catTeen0 = listOf(
    "................",
    "....OO....OO....",
    "....OAO..OAO....",
    "....OABOOBBO....",
    "...OBBBBWEEBO...",
    "...OBCCLLLCBOO..",
    "....OOBBLLLOO...",
    "..OOOBBBBLLBO...",
    ".OOBBBBBLLLBO...",
    ".OOBBBBBSSSOO...",
    "..OOBB..BBBOO...",
    "...OBO..OBO.....",
    "...OOO..OOO.....",
    "................",
    "................",
    "................",
  )

  private val catTeen1 = listOf(
    "................",
    "................",
    "....OO....OO....",
    "....OAO..OAO....",
    "....OABOOBBO....",
    "...OBBBBWEEBO...",
    "...OBCCLLLCBOO..",
    ".OO.OOBBLLLOO...",
    ".OOBBBBBBLLBO...",
    "..OOBBBBSSSOO...",
    "...OOB..BBOO....",
    "...OBO..OBO.....",
    "...OOO..OOO.....",
    "................",
    "................",
    "................",
  )

  private val catAdult0 = listOf(
    "...OO.....OO....",
    "...OAO...OAO....",
    "...OABOOOBBO....",
    "..OABBBBWEEBO...",
    "..OBBCCLLLCCBO..",
    "...OOBBBLLLOO...",
    ".OOOBBBBBLLBOO..",
    "OOBBBBBBBLLLBO..",
    "OOBBBBBBBSSSOO..",
    ".OOOBBBBSSSOO...",
    "...OBBO..OBBO...",
    "...OBBO..OBBO...",
    "...OOOO..OOOO...",
    "................",
    "................",
    "................",
  )

  private val catAdult1 = listOf(
    "................",
    "...OO.....OO....",
    "...OAO...OAO....",
    "...OABOOOBBO....",
    "..OABBBBWEEBO...",
    "..OBBCCLLLCCBO..",
    "OO.OOBBBLLLOO...",
    "OOBBBBBBBLLBOO..",
    ".OOOBBBBBSSSOO..",
    "...OBBBBSSSOO...",
    "....OBO..OBO....",
    "...OBBO..OBBO...",
    "...OOOO..OOOO...",
    "................",
    "................",
    "................",
  )

  // --- FISH (right-facing, dorsal + caudal fins, open/closed tail fan, swims in sine wave) ---
  private val fishBaby0 = listOf(
    "................",
    "................",
    "......OOO.......",
    ".....OAAAO......",
    "...OOOBBBBOO....",
    "..OAAOBBBWEEO...",
    ".OAAAOBBLLLBCO..",
    ".OAAAOBBBBLLBO..",
    "..OAAOBBSSSOO...",
    "...OOOBSSSOO....",
    "......OOOO......",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val fishBaby1 = listOf(
    "................",
    "................",
    "......OOO.......",
    ".....OAAAO......",
    "..OOOOBBBBOO....",
    "..OAAOBBBWEEO...",
    "..OAAOBBLLLBCO..",
    "..OAAOBBBBLLBO..",
    "..OOOOBBSSSOO...",
    ".....OBSSSOO....",
    "......OOOO......",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val fishTeen0 = listOf(
    "................",
    ".....OOOOO......",
    "....OAAAAAO.....",
    ".OO.OOBBBBBBOO..",
    ".OAAOOBBBBBWEEO.",
    "OAAAOOBBLLLLBCOO",
    "OAAAOOBBBLLLBOO.",
    ".OAAOOBBSSSSOO..",
    ".OO.OOBSSSOOO...",
    ".....OAAAO......",
    "......OOO.......",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val fishTeen1 = listOf(
    "................",
    ".....OOOOO......",
    "....OAAAAAO.....",
    "..OOOOBBBBBBOO..",
    ".OAAOOBBBBBWEEO.",
    ".OAAOOBBLLLLBCOO",
    ".OAAOOBBBLLLBOO.",
    "..OOOOBBSSSSOO..",
    "....OOBSSSOOO...",
    ".....OAAAO......",
    "......OOO.......",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val fishAdult0 = listOf(
    "................",
    ".....OOOOOO.....",
    "....OAAAAAAO....",
    "OO..OOBBBBBBBOO.",
    "OAAAOOBBBBBBWEEO",
    "OAAAOOBBLLLLLBCO",
    "OAAAOOBBBBLLLLOO",
    "OAAAOOBBBSSSSOO.",
    "OO..OOBBSSSOOO..",
    ".....OAAAAAO....",
    "......OOOOO.....",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val fishAdult1 = listOf(
    "................",
    ".....OOOOOO.....",
    "....OAAAAAAO....",
    ".OOOOOBBBBBBBOO.",
    ".OAAOOBBBBBBWEEO",
    ".OAAOOBBLLLLLBCO",
    ".OAAOOBBBBLLLLOO",
    ".OAAOOBBBSSSSOO.",
    ".OOOOOBBSSSOOO..",
    ".....OAAAAAO....",
    "......OOOOO.....",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  // --- MOUSE (right-facing, big round ear, pointed pink nose, long curved pink tail) ---
  private val mouseBaby0 = listOf(
    "................",
    "................",
    "....OOOO........",
    "...OACCCO.......",
    "...OACCBBBOO....",
    "...OOBBBBWEEO...",
    "....OBBLLLLBCO..",
    "..OOOBBLLLLOO...",
    ".OCCOBBBBSSO....",
    "..OOOBB..BBO....",
    "....OOO..OOO....",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val mouseBaby1 = listOf(
    "................",
    "................",
    "....OOOO........",
    "...OACCCO.......",
    "...OACCBBBOO....",
    "...OOBBBBWEEO...",
    ".OO.OBBLLLLBCO..",
    "OCCOOBBLLLLOO...",
    "..OOOBBBBSSO....",
    "....OBO..OBO....",
    "....OOO..OOO....",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val mouseTeen0 = listOf(
    "................",
    "....OOOOO.......",
    "...OACCCCO......",
    "...OACCCBBBOO...",
    "...OOBBBBBWEEO..",
    "....OBBBLLLLBCO.",
    "..OOOBBBLLLLLOO.",
    ".OCCOBBBBBSSSO..",
    ".OC.OOBB..BBOO..",
    "....OOOO..OOOO..",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val mouseTeen1 = listOf(
    "................",
    "....OOOOO.......",
    "...OACCCCO......",
    "...OACCCBBBOO...",
    "...OOBBBBBWEEO..",
    ".OO.OBBBLLLLBCO.",
    "OCCOOBBBLLLLLOO.",
    ".OC.OBBBBBSSSO..",
    "....OOBO..OBOO..",
    "....OOOO..OOOO..",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val mouseAdult0 = listOf(
    "...OOOOOO.......",
    "..OACCCCCO......",
    "..OACCCCBBBBOO..",
    "..OOBBBBBBBWEEO.",
    "...OBBBBLLLLBBCO",
    "..OOOBBBLLLLLOO.",
    ".OCCOBBBBBSSSSO.",
    "OCC.OOBBB..BBBOO",
    ".OO..OOOO..OOOO.",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val mouseAdult1 = listOf(
    "...OOOOOO.......",
    "..OACCCCCO......",
    "..OACCCCBBBBOO..",
    "..OOBBBBBBBWEEO.",
    ".OO.OBBBBLLLBBCO",
    "OCCOOBBBLLLLLOO.",
    ".OC.OBBBBBSSSSO.",
    "....OOBBO..OBBOO",
    "....OOOOO..OOOOO",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  // --- TURTLE (right-facing, domed shell, amber rim, peeking head & slow feet) ---
  private val turtleBaby0 = listOf(
    "................",
    "................",
    "................",
    "....OOOOOO......",
    "...OSSSSSSO.....",
    "..OSSSAASSSO.OOO",
    "..OSSSSSSSSOOBEO",
    ".OOAAAAAAAAOOBBO",
    "..OBBBLLBBBOOOO.",
    "...OBB..BBO.....",
    "...OOO..OOO.....",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val turtleBaby1 = listOf(
    "................",
    "................",
    "................",
    "....OOOOOO......",
    "...OSSSSSSO.....",
    "..OSSSAASSSO.OOO",
    "..OSSSSSSSSOOBEO",
    ".OOAAAAAAAAOOBBO",
    "..OBBBLLBBBOOOO.",
    "....OB..BO......",
    "....OO..OO......",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val turtleTeen0 = listOf(
    "................",
    "................",
    "....OOOOOOO.....",
    "...OSSSSSSSO....",
    "..OSSAASSAASO...",
    ".OSSSSSSSSSSSOOO",
    ".OAAAAAAAAAAAWEBO",
    ".OOLLLLLLLLLOBBO",
    "..OBBB..BBBBOOO.",
    "..OOBO..OBOO....",
    "..OOOO..OOOO....",
    "................",
    "................",
    "................",
    "................",
    "................",
  ).map { it.take(16) }

  private val turtleTeen1 = listOf(
    "................",
    "................",
    "....OOOOOOO.....",
    "...OSSSSSSSO....",
    "..OSSAASSAASO...",
    ".OSSSSSSSSSSSOOO",
    ".OAAAAAAAAAAAWEO",
    ".OOLLLLLLLLLOBBO",
    "..OBBB..BBBBOOO.",
    "...OBO..OBO.....",
    "...OOO..OOO.....",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val turtleAdult0 = listOf(
    "................",
    "...OOOOOOOOO....",
    "..OSSSSSSSSSO...",
    ".OSSAASSSSAASO..",
    ".OSSSSSSSSSSSOOO",
    "OOAAAAAAAAAAAWEO",
    ".OOLLLLLLLLLOBBO",
    "..OBBBB..BBBBOOO",
    "..OOBBO..OBBOO..",
    "..OOOOO..OOOOO..",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val turtleAdult1 = listOf(
    "................",
    "...OOOOOOOOO....",
    "..OSSSSSSSSSO...",
    ".OSSAASSSSAASO..",
    ".OSSSSSSSSSSSOOO",
    "OOAAAAAAAAAAAWEO",
    ".OOLLLLLLLLLOBBO",
    "..OBBBB..BBBBOOO",
    "...OBBO..OBBO...",
    "...OOOO..OOOO...",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  // --- BIRD (right-facing, crest, bright beak, flapping wing) ---
  private val birdBaby0 = listOf(
    "................",
    ".....OO.........",
    "....OAAO........",
    "....OBBBO.......",
    "...OBBBWEOOO....",
    "...OBBLLBAAAOO..",
    "..OOBLLLLBBO....",
    "..OBBSSSSBO.....",
    "...OOBBBBOO.....",
    ".....O..O.......",
    "....OO..OO......",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val birdBaby1 = listOf(
    "................",
    ".....OO.........",
    "....OAAO........",
    "....OBBBO.......",
    "...OBBBWEOOO....",
    "..OOBBLLBAAAOO..",
    ".OLLOBLLLBBO....",
    "..OOBSSSSBO.....",
    "...OOBBBBOO.....",
    "....OO..OO......",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val birdTeen0 = listOf(
    "................",
    "....OOO.........",
    "...OAAAO........",
    "....OBBBBO......",
    "...OBBBBWEOOO...",
    "..OOBBLLLBAAAO..",
    ".OOBLLLLLLBBO...",
    ".OOBBSSSSBBO....",
    "..OOOBBBBBOO....",
    ".....O..O.......",
    "....OO..OO......",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val birdTeen1 = listOf(
    "....OOO.........",
    "...OAAAO........",
    "....OBBBBO......",
    "..OOBBBBWEOOO...",
    ".OLLOBLLLBAAAO..",
    ".OLLLLLLLLBBO...",
    "..OOBSSSSBBO....",
    "...OOBBBBBOO....",
    "....OO..OO......",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val birdAdult0 = listOf(
    "...OOOO.........",
    "..OAAAAO........",
    "...OBBBBBO......",
    "..OBBBBBWEOOOO..",
    ".OOBBLLLLBAAAAO.",
    "OOBLLLLLLLBBOO..",
    ".OOBBSSSSSBBO...",
    "..OOOBBBBBBOO...",
    ".....O...O......",
    "....OO...OO.....",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val birdAdult1 = listOf(
    "...OOOO.........",
    "..OAAAAO........",
    ".O.OBBBBBO......",
    "OLLOBBBBWEOOOO..",
    "OLLLLLLLLBAAAAO.",
    ".OOBLLLLLLBBOO..",
    "..OOBSSSSSBBO...",
    "...OOBBBBBBOO...",
    "....OO...OO.....",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  // --- RABBIT (right-facing, tall bunny ears, rosy nose, fluffy cotton tail, hopping frames) ---
  private val rabbitBaby0 = listOf(
    "................",
    "....OO...OO.....",
    "....OCO.OCO.....",
    "....OCO.OCO.....",
    "....OBBOBBO.....",
    "...OBBBWEEO.....",
    "...OBCLLLBO.....",
    "..OOBBBBBBO.....",
    ".OLLOBBBLLBO....",
    ".OLLOBBBSSOO....",
    "..OOOBB..BBO....",
    ".....OO..OO.....",
    "................",
    "................",
    "................",
    "................",
  )

  private val rabbitBaby1 = listOf(
    "....OO...OO.....",
    "....OCO.OCO.....",
    "....OCO.OCO.....",
    "....OBBOBBO.....",
    "...OBBBWEEO.....",
    "...OBCLLLBO.....",
    "..OOBBBBBBO.....",
    ".OLLOBBBLLBO....",
    ".OLLOBBBSSOO....",
    "..OOOBO..OBO....",
    "....OOO..OOO....",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val rabbitTeen0 = listOf(
    "...OO....OO.....",
    "...OCO..OCO.....",
    "...OCO..OCO.....",
    "...OBO..OBO.....",
    "...OBBOOOBBO....",
    "..OBBBBWEEBO....",
    "..OBCCLLLCBO....",
    ".OOOBBBBBBOO....",
    "OLLOBBBBLLBO....",
    "OLLOBBBBSSSO....",
    ".OOOBB..BBBO....",
    "....OO..OOO.....",
    "................",
    "................",
    "................",
    "................",
  )

  private val rabbitTeen1 = listOf(
    "...OO....OO.....",
    "...OCO..OCO.....",
    "...OCO..OCO.....",
    "...OBBOOOBBO....",
    "..OBBBBWEEBO....",
    "..OBCCLLLCBO....",
    ".OOOBBBBBBOO....",
    "OLLOBBBBLLBO....",
    "OLLOBBBBSSSO....",
    ".OOOBBO..OBO....",
    "...OOOO..OOO....",
    "................",
    "................",
    "................",
    "................",
    "................",
  )

  private val rabbitAdult0 = listOf(
    "...OO....OO.....",
    "...OCCO.OCCO....",
    "...OCCO.OCCO....",
    "...OBBO.OBBO....",
    "...OBBBOOBBBO...",
    "..OBBBBBWEEBO...",
    "..OBBCCLLLCCBO..",
    ".OOOBBBBBBBOO...",
    "OLLOBBBBBLLBO...",
    "OLLOBBBBBSSSO...",
    ".OOOBBB..BBBBO..",
    "....OOO..OOOO...",
    "................",
    "................",
    "................",
    "................",
  )

  private val rabbitAdult1 = listOf(
    "...OO....OO.....",
    "...OCCO.OCCO....",
    "...OCCO.OCCO....",
    "...OBBBOOBBBO...",
    "..OBBBBBWEEBO...",
    "..OBBCCLLLCCBO..",
    ".OOOBBBBBBBOO...",
    "OLLOBBBBBLLBO...",
    "OLLOBBBBBSSSO...",
    ".OOOBBBO..OBBO..",
    "...OOOOO..OOOO..",
    "................",
    "................",
    "................",
    "................",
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
        EvolutionStage.BABY -> if (idx == 0) dogBaby0 else dogBaby1
        EvolutionStage.TEEN -> if (idx == 0) dogTeen0 else dogTeen1
        EvolutionStage.ADULT -> if (idx == 0) dogAdult0 else dogAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.CAT -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) catBaby0 else catBaby1
        EvolutionStage.TEEN -> if (idx == 0) catTeen0 else catTeen1
        EvolutionStage.ADULT -> if (idx == 0) catAdult0 else catAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.FISH -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) fishBaby0 else fishBaby1
        EvolutionStage.TEEN -> if (idx == 0) fishTeen0 else fishTeen1
        EvolutionStage.ADULT -> if (idx == 0) fishAdult0 else fishAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.MOUSE -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) mouseBaby0 else mouseBaby1
        EvolutionStage.TEEN -> if (idx == 0) mouseTeen0 else mouseTeen1
        EvolutionStage.ADULT -> if (idx == 0) mouseAdult0 else mouseAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.TURTLE -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) turtleBaby0 else turtleBaby1
        EvolutionStage.TEEN -> if (idx == 0) turtleTeen0 else turtleTeen1
        EvolutionStage.ADULT -> if (idx == 0) turtleAdult0 else turtleAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.BIRD -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) birdBaby0 else birdBaby1
        EvolutionStage.TEEN -> if (idx == 0) birdTeen0 else birdTeen1
        EvolutionStage.ADULT -> if (idx == 0) birdAdult0 else birdAdult1
        EvolutionStage.EGG -> eggFrame0
      }
      PetSpecies.RABBIT -> when (stage) {
        EvolutionStage.BABY -> if (idx == 0) rabbitBaby0 else rabbitBaby1
        EvolutionStage.TEEN -> if (idx == 0) rabbitTeen0 else rabbitTeen1
        EvolutionStage.ADULT -> if (idx == 0) rabbitAdult0 else rabbitAdult1
        EvolutionStage.EGG -> eggFrame0
      }
    }
  }

  fun accessoryOverlay(accessoryId: String): List<String>? = when (accessoryId) {
    "sprout_clip" -> listOf(
      "......JJ.JJ.....",
      "......OHHO......",
      ".......OO.......",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
    )
    "tiny_beret" -> listOf(
      "......OOOOO.....",
      "....OOHHHJJOO...",
      "...OHHHHHHHHO...",
      "...OOOOOOOOOO...",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
    )
    "golden_crown" -> listOf(
      "....O..OO..O....",
      "....OHJHHJHO....",
      "....OHHHHHHO....",
      "....OOOOOOOO....",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
    )
    "star_glasses" -> listOf(
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "..OOOOO..OOOOO..",
      "..OHJHOOOOHJHO..",
      "..OOOOO..OOOOO..",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
    )
    "cozy_scarf" -> listOf(
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "...OOOOOOOOOO...",
      "...OHHJJHHHHO...",
      "....OOOHHOOO....",
      ".......OHJHO....",
      ".......OOOO.....",
      "................",
      "................",
    )
    "retro_headphones" -> listOf(
      "....OOOOOOOO....",
      "...OJJOOOOJJO...",
      "..OHO......OHO..",
      "..OHO......OHO..",
      "..OHO......OHO..",
      ".OHJHO....OHJHO.",
      ".OHJHO....OHJHO.",
      "..OOO......OOO..",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
      "................",
    )
    else -> null
  }

  private fun colorsForSpecies(species: PetSpecies): SpeciesPaletteColors = when (species) {
    PetSpecies.DOG -> SpeciesPaletteColors(
      bodyHex = 0xFFE6A95C,
      shadowHex = 0xFFC58237,
      bellyHex = 0xFFFFF5DC,
      cheekHex = 0xFFE86F68,
      accentHex = 0xFF8E542B,
    )
    PetSpecies.CAT -> SpeciesPaletteColors(
      bodyHex = 0xFFF7B7A3,
      shadowHex = 0xFFE38E77,
      bellyHex = 0xFFFFF4EC,
      cheekHex = 0xFFE86F68,
      accentHex = 0xFFC75B4B,
    )
    PetSpecies.FISH -> SpeciesPaletteColors(
      bodyHex = 0xFF57C4D8,
      shadowHex = 0xFF3996AA,
      bellyHex = 0xFFE8FAFF,
      cheekHex = 0xFFF47C6A,
      accentHex = 0xFFFF9B54,
    )
    PetSpecies.MOUSE -> SpeciesPaletteColors(
      bodyHex = 0xFFB8B4CC,
      shadowHex = 0xFF8E8AA8,
      bellyHex = 0xFFF7F5FC,
      cheekHex = 0xFFF29BB2,
      accentHex = 0xFF7B749C,
    )
    PetSpecies.TURTLE -> SpeciesPaletteColors(
      bodyHex = 0xFF82C97E,
      shadowHex = 0xFF4B7F52,
      bellyHex = 0xFFF4EFE0,
      cheekHex = 0xFFF39C8D,
      accentHex = 0xFFE5B353,
    )
    PetSpecies.BIRD -> SpeciesPaletteColors(
      bodyHex = 0xFF6EC1E4,
      shadowHex = 0xFF4798BC,
      bellyHex = 0xFFF8FCFF,
      cheekHex = 0xFFF48D7A,
      accentHex = 0xFFF09837,
    )
    PetSpecies.RABBIT -> SpeciesPaletteColors(
      bodyHex = 0xFFFFF2E2,
      shadowHex = 0xFFDFC7AF,
      bellyHex = 0xFFFFFFFF,
      cheekHex = 0xFFF39AA8,
      accentHex = 0xFFE87E90,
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
      'O' -> 0xFF2D241E
      'B' -> body
      'S' -> shadow
      'L' -> belly
      'C' -> cheek
      'A' -> accent
      'E' -> 0xFF2D241E
      'W' -> if (sleeping) body else 0xFFFFFFFF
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
    val cols = 16
    val rows = 16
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

