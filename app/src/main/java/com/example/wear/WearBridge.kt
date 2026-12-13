package com.example.wear

import android.content.Context
import android.util.Log
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.WearSyncContract
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.AvailabilityException
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

object WearBridge {
  private const val TAG = "WearBridge"

  suspend fun isWearableAvailable(context: Context): Boolean {
    val dataClient = Wearable.getDataClient(context.applicationContext)
    return try {
      GoogleApiAvailability.getInstance()
        .checkApiAvailability(dataClient)
        .await()
      true
    } catch (e: CancellationException) {
      throw e
    } catch (_: AvailabilityException) {
      false
    } catch (_: Exception) {
      false
    }
  }

  suspend fun pushPetSnapshot(context: Context, snapshot: PetSnapshot): Boolean {
    return try {
      if (!isWearableAvailable(context)) return false
      val dataClient = Wearable.getDataClient(context.applicationContext)
      val request = PutDataMapRequest.create(WearSyncContract.PATH_PET_STATE).apply {
        dataMap.putString(WearSyncContract.KEY_NAME, snapshot.name)
        dataMap.putString(WearSyncContract.KEY_PALETTE, snapshot.speciesPalette.name)
        dataMap.putString(WearSyncContract.KEY_STAGE, snapshot.stage.name)
        dataMap.putInt(WearSyncContract.KEY_XP, snapshot.xp)
        dataMap.putInt(WearSyncContract.KEY_COINS, snapshot.coins)
        dataMap.putInt(WearSyncContract.KEY_HUNGER, snapshot.hunger)
        dataMap.putInt(WearSyncContract.KEY_HYGIENE, snapshot.hygiene)
        dataMap.putInt(WearSyncContract.KEY_ENERGY, snapshot.energy)
        dataMap.putInt(WearSyncContract.KEY_HAPPINESS, snapshot.happiness)
        dataMap.putBoolean(WearSyncContract.KEY_SLEEPING, snapshot.sleeping)
        dataMap.putString(WearSyncContract.KEY_ACCESSORY, snapshot.equippedAccessoryId)
        dataMap.putString(WearSyncContract.KEY_THEME, snapshot.equippedThemeId)
        dataMap.putLong(WearSyncContract.KEY_UPDATED_AT, System.currentTimeMillis())
      }.asPutDataRequest().setUrgent()
      dataClient.putDataItem(request).await()
      true
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.w(TAG, "Unable to sync pet snapshot to Wear OS: ${e.message}")
      false
    }
  }
}
