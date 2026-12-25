package com.example.ui

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.LocalPetSpriteSheetProvider
import com.aistudio.pocketpal.shared.PetSheetAnim
import com.aistudio.pocketpal.shared.PetSpecies
import com.aistudio.pocketpal.shared.PetSpriteSheetSpec
import com.example.R
import java.util.concurrent.ConcurrentHashMap

/**
 * Loads and caches bundled crisp 1-bit monochrome sprite sheets in res/drawable-nodpi.
 * Currently Baby Dog uses the user's 32x32 monochrome sheets:
 * - Walk: 4 frames (128x32), played in reversed order [3, 2, 1, 0] (4, 3, 2, 1).
 * - Select/Idle: 2 frames (64x32), played [0, 1] on the pet select screen and stationary idle poses.
 */
object PetSpriteSheetRegistry {
  private const val RETRO_CELL_PX = 32
  private val WALK_REVERSED_SEQ = intArrayOf(3, 2, 1, 0)
  private val SELECT_IDLE_SEQ = intArrayOf(0, 1)

  private val BABY_DOG_WALK_ANIMS = mapOf(
    PetSheetAnim.WALK to WALK_REVERSED_SEQ,
    PetSheetAnim.HAPPY_JUMP to SELECT_IDLE_SEQ,
    PetSheetAnim.HUNGRY to SELECT_IDLE_SEQ,
    PetSheetAnim.SICK to intArrayOf(0),
    PetSheetAnim.IDLE_SITTING to SELECT_IDLE_SEQ,
  )

  private val BABY_DOG_SELECT_ANIMS = mapOf(
    PetSheetAnim.WALK to SELECT_IDLE_SEQ,
    PetSheetAnim.HAPPY_JUMP to SELECT_IDLE_SEQ,
    PetSheetAnim.HUNGRY to SELECT_IDLE_SEQ,
    PetSheetAnim.SICK to intArrayOf(0),
    PetSheetAnim.IDLE_SITTING to SELECT_IDLE_SEQ,
  )

  private val cache = ConcurrentHashMap<Int, PetSpriteSheetSpec>()

  fun resolve(context: Context, species: PetSpecies, stage: EvolutionStage): PetSpriteSheetSpec? {
    if (species != PetSpecies.DOG || stage != EvolutionStage.BABY) return null

    return cache[R.drawable.pet_dog_baby_walk] ?: synchronized(cache) {
      cache[R.drawable.pet_dog_baby_walk] ?: run {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val walkBmp = BitmapFactory.decodeResource(context.resources, R.drawable.pet_dog_baby_walk, opts)
          ?: return@run null
        val selectBmp = BitmapFactory.decodeResource(context.resources, R.drawable.pet_dog_baby_select, opts)
          ?: return@run null

        val selectSpec = PetSpriteSheetSpec(
          bitmap = selectBmp.asImageBitmap(),
          cellWidth = RETRO_CELL_PX,
          cellHeight = RETRO_CELL_PX,
          columns = 2,
          rows = 1,
          animSequences = BABY_DOG_SELECT_ANIMS,
          sleepRow = 0,
          sleepFrameCol = 0,
          crispPixelArt = true,
          monochromeInk = true,
        )

        val walkSpec = PetSpriteSheetSpec(
          bitmap = walkBmp.asImageBitmap(),
          cellWidth = RETRO_CELL_PX,
          cellHeight = RETRO_CELL_PX,
          columns = 4,
          rows = 1,
          animSequences = BABY_DOG_WALK_ANIMS,
          sleepRow = 0,
          sleepFrameCol = 0,
          crispPixelArt = true,
          monochromeInk = true,
          selectSheet = selectSpec,
        )
        cache[R.drawable.pet_dog_baby_walk] = walkSpec
        walkSpec
      }
    }
  }
}

@Composable
fun ProvidePetSpriteSheets(content: @Composable () -> Unit) {
  val context = LocalContext.current.applicationContext
  val provider = remember(context) {
    { species: PetSpecies, stage: EvolutionStage ->
      PetSpriteSheetRegistry.resolve(context, species, stage)
    }
  }
  CompositionLocalProvider(LocalPetSpriteSheetProvider provides provider, content = content)
}
