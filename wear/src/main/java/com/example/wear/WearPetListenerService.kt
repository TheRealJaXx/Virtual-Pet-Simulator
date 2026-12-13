package com.example.wear

import com.aistudio.pocketpal.shared.WearSyncContract
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class WearPetListenerService : WearableListenerService() {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onDataChanged(dataEvents: DataEventBuffer) {
    val cache = WearPetCache(applicationContext)
    dataEvents.forEach { event ->
      if (event.type == DataEvent.TYPE_CHANGED &&
        event.dataItem.uri.path == WearSyncContract.PATH_PET_STATE
      ) {
        val dataMap = DataMapItem.fromDataItem(event.dataItem).dataMap
        scope.launch {
          cache.saveFromDataMap(dataMap)
        }
      }
    }
  }

  override fun onDestroy() {
    super.onDestroy()
    scope.cancel()
  }
}
