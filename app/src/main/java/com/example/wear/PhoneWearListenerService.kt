package com.example.wear

import android.util.Log
import com.aistudio.pocketpal.shared.PetCareAction
import com.aistudio.pocketpal.shared.StatDecayEngine
import com.aistudio.pocketpal.shared.WearSyncContract
import com.example.R
import com.example.data.LocalPetGateway
import com.example.data.PetLocalCache
import com.example.data.PetProfile
import com.example.data.PetRepository
import com.example.widget.PocketPalWidgetUpdater
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class PhoneWearListenerService : WearableListenerService() {
  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onMessageReceived(messageEvent: MessageEvent) {
    super.onMessageReceived(messageEvent)
    val path = messageEvent.path
    val appCtx = applicationContext

    if (path == WearSyncContract.PATH_REQUEST_SYNC) {
      serviceScope.launch {
        val cache = PetLocalCache(appCtx)
        val cached = cache.readSnapshotOrNull()
        if (cached != null) {
          WearBridge.pushPetSnapshot(appCtx, cached)
        }
      }
      return
    }

    if (path == WearSyncContract.PATH_CARE_ACTION) {
      val wire = messageEvent.data.decodeToString()
      val action = PetCareAction.fromWire(wire) ?: return
      serviceScope.launch {
        try {
          val cache = PetLocalCache(appCtx)
          val uid = Firebase.auth.currentUser?.uid
          if (!uid.isNullOrBlank()) {
            val db = FirebaseFirestore.getInstance(appCtx.getString(R.string.firestore_database_id))
            val doc = db.collection("users").document(uid)
              .collection("pet").document(PetRepository.PET_DOC_ID)
              .get()
              .await()
            val profile = doc.toObject(
              PetProfile::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            if (profile != null) {
              PetRepository(appCtx).performCareAction(uid, profile, action)
              return@launch
            }
          }
          if (cache.guestTestModeFlow.first()) {
            val profile = cache.observeLocalProfile().first()
            if (profile != null) {
              LocalPetGateway(cache, appCtx).performCareAction("local_guest", profile, action)
              return@launch
            }
          }
          // Fallback update to local cache & watch if offline/unauthenticated
          val current = cache.readSnapshotOrNull() ?: return@launch
          val outcome = StatDecayEngine.applyCareAction(current, action, System.currentTimeMillis())
          cache.saveSnapshot(outcome.updated)
          WearBridge.pushPetSnapshot(appCtx, outcome.updated)
          PocketPalWidgetUpdater.refresh(appCtx)
        } catch (e: Exception) {
          Log.w("PhoneWearListener", "Failed handling watch care action: ${e.message}")
        }
      }
    }
  }

  override fun onDestroy() {
    super.onDestroy()
    serviceScope.cancel()
  }
}
