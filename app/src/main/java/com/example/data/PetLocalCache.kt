package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aistudio.pocketpal.shared.EvolutionStage
import com.aistudio.pocketpal.shared.PetSnapshot
import com.aistudio.pocketpal.shared.SpeciesPalette
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date

private val Context.petCacheStore: DataStore<Preferences> by preferencesDataStore(name = "pocket_pal_cache")

class PetLocalCache(private val context: Context) {

  private object Keys {
    val HAS_PET = booleanPreferencesKey("has_pet")
    val NAME = stringPreferencesKey("pet_name")
    val PALETTE = stringPreferencesKey("pet_palette")
    val STAGE = stringPreferencesKey("pet_stage")
    val XP = intPreferencesKey("pet_xp")
    val COINS = intPreferencesKey("pet_coins")
    val HUNGER = intPreferencesKey("pet_hunger")
    val HYGIENE = intPreferencesKey("pet_hygiene")
    val ENERGY = intPreferencesKey("pet_energy")
    val HAPPINESS = intPreferencesKey("pet_happiness")
    val SLEEPING = booleanPreferencesKey("pet_sleeping")
    val ACCESSORY = stringPreferencesKey("pet_accessory")
    val THEME = stringPreferencesKey("pet_theme")
    val UNLOCKED_ACCESSORIES = stringPreferencesKey("pet_unlocked_accessories_json")
    val UNLOCKED_THEMES = stringPreferencesKey("pet_unlocked_themes_json")
    val LOGS_JSON = stringPreferencesKey("pet_local_logs_json")
    val CHECKIN_STREAK = intPreferencesKey("pet_checkin_streak")
    val CHECKIN_DAY = intPreferencesKey("pet_checkin_day")
    val CREATED_AT = longPreferencesKey("pet_created_at")
    val UPDATED_AT = longPreferencesKey("pet_updated_at")
    val REVISION = longPreferencesKey("widget_revision")
    val NIGHT_LAMP = booleanPreferencesKey("night_lamp_mode")
    val GUEST_TEST_MODE = booleanPreferencesKey("guest_test_mode")
  }

  val nightLampFlow: Flow<Boolean> = context.petCacheStore.data.map { prefs ->
    prefs[Keys.NIGHT_LAMP] ?: false
  }

  val guestTestModeFlow: Flow<Boolean> = context.petCacheStore.data.map { prefs ->
    prefs[Keys.GUEST_TEST_MODE] ?: false
  }

  suspend fun setNightLamp(enabled: Boolean) {
    context.petCacheStore.edit { prefs ->
      prefs[Keys.NIGHT_LAMP] = enabled
    }
  }

  suspend fun setGuestTestMode(enabled: Boolean) {
    context.petCacheStore.edit { prefs ->
      prefs[Keys.GUEST_TEST_MODE] = enabled
    }
  }

  suspend fun saveSnapshot(snapshot: PetSnapshot) {
    context.petCacheStore.edit { prefs ->
      prefs[Keys.HAS_PET] = true
      prefs[Keys.NAME] = snapshot.name
      prefs[Keys.PALETTE] = snapshot.speciesPalette.name
      prefs[Keys.STAGE] = snapshot.stage.name
      prefs[Keys.XP] = snapshot.xp
      prefs[Keys.COINS] = snapshot.coins
      prefs[Keys.HUNGER] = snapshot.hunger
      prefs[Keys.HYGIENE] = snapshot.hygiene
      prefs[Keys.ENERGY] = snapshot.energy
      prefs[Keys.HAPPINESS] = snapshot.happiness
      prefs[Keys.SLEEPING] = snapshot.sleeping
      prefs[Keys.ACCESSORY] = snapshot.equippedAccessoryId
      prefs[Keys.THEME] = snapshot.equippedThemeId
      prefs[Keys.CHECKIN_STREAK] = snapshot.checkInStreak
      prefs[Keys.CHECKIN_DAY] = snapshot.lastCheckInEpochDay
      prefs[Keys.UPDATED_AT] = snapshot.updatedAtMillis
      if ((prefs[Keys.CREATED_AT] ?: 0L) == 0L) {
        prefs[Keys.CREATED_AT] = System.currentTimeMillis()
      }
      prefs[Keys.REVISION] = (prefs[Keys.REVISION] ?: 0L) + 1L
    }
  }

  suspend fun saveLocalProfile(profile: PetProfile) {
    val snap = profile.toSnapshot()
    context.petCacheStore.edit { prefs ->
      prefs[Keys.HAS_PET] = true
      prefs[Keys.NAME] = snap.name
      prefs[Keys.PALETTE] = snap.speciesPalette.name
      prefs[Keys.STAGE] = snap.stage.name
      prefs[Keys.XP] = snap.xp
      prefs[Keys.COINS] = snap.coins
      prefs[Keys.HUNGER] = snap.hunger
      prefs[Keys.HYGIENE] = snap.hygiene
      prefs[Keys.ENERGY] = snap.energy
      prefs[Keys.HAPPINESS] = snap.happiness
      prefs[Keys.SLEEPING] = snap.sleeping
      prefs[Keys.ACCESSORY] = snap.equippedAccessoryId
      prefs[Keys.THEME] = snap.equippedThemeId
      prefs[Keys.UNLOCKED_ACCESSORIES] = JSONArray(profile.unlockedAccessories).toString()
      prefs[Keys.UNLOCKED_THEMES] = JSONArray(profile.unlockedThemes).toString()
      prefs[Keys.CHECKIN_STREAK] = snap.checkInStreak
      prefs[Keys.CHECKIN_DAY] = snap.lastCheckInEpochDay
      prefs[Keys.CREATED_AT] = profile.createdAt?.toDate()?.time ?: System.currentTimeMillis()
      prefs[Keys.UPDATED_AT] = snap.updatedAtMillis
      prefs[Keys.REVISION] = (prefs[Keys.REVISION] ?: 0L) + 1L
    }
  }

  fun observeLocalProfile(): Flow<PetProfile?> = context.petCacheStore.data.map { prefs ->
    if (prefs[Keys.HAS_PET] != true) null else prefs.toProfile()
  }

  suspend fun appendLocalLog(
    actionType: String,
    title: String,
    coinsDelta: Int,
    xpDelta: Int,
  ) {
    context.petCacheStore.edit { prefs ->
      val existing = parseLogs(prefs[Keys.LOGS_JSON])
      val now = System.currentTimeMillis()
      val nextObj = JSONObject().apply {
        put("id", "local_$now")
        put("actionType", actionType)
        put("title", title)
        put("coinsDelta", coinsDelta)
        put("xpDelta", xpDelta)
        put("createdAtMillis", now)
      }
      val arr = JSONArray().apply {
        put(nextObj)
        existing.take(24).forEach { entry ->
          put(
            JSONObject().apply {
              put("id", entry.id)
              put("actionType", entry.actionType)
              put("title", entry.title)
              put("coinsDelta", entry.coinsDelta)
              put("xpDelta", entry.xpDelta)
              put("createdAtMillis", entry.createdAt?.toDate()?.time ?: now)
            }
          )
        }
      }
      prefs[Keys.LOGS_JSON] = arr.toString()
    }
  }

  fun observeLocalLogs(): Flow<List<ActivityLogEntry>> = context.petCacheStore.data.map { prefs ->
    parseLogs(prefs[Keys.LOGS_JSON])
  }

  suspend fun clearSnapshot() {
    context.petCacheStore.edit { prefs ->
      val nightLamp = prefs[Keys.NIGHT_LAMP] ?: false
      val guestMode = prefs[Keys.GUEST_TEST_MODE] ?: false
      prefs.clear()
      prefs[Keys.NIGHT_LAMP] = nightLamp
      prefs[Keys.GUEST_TEST_MODE] = guestMode
      prefs[Keys.REVISION] = System.currentTimeMillis()
    }
  }

  suspend fun readSnapshotOrNull(): PetSnapshot? {
    val prefs = context.petCacheStore.data.first()
    if (prefs[Keys.HAS_PET] != true) return null
    return prefs.toSnapshot()
  }

  fun observeSnapshot(): Flow<PetSnapshot?> = context.petCacheStore.data.map { prefs ->
    if (prefs[Keys.HAS_PET] != true) null else prefs.toSnapshot()
  }

  private fun Preferences.toProfile(): PetProfile {
    val snap = toSnapshot()
    val createdMillis = this[Keys.CREATED_AT] ?: System.currentTimeMillis()
    val updatedMillis = snap.updatedAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis()
    return PetProfile(
      docId = "local_primary",
      userId = "local_guest",
      name = snap.name,
      speciesPalette = snap.speciesPalette.name,
      stage = snap.stage.name,
      xp = snap.xp.toLong(),
      coins = snap.coins.toLong(),
      hunger = snap.hunger.toLong(),
      hygiene = snap.hygiene.toLong(),
      energy = snap.energy.toLong(),
      happiness = snap.happiness.toLong(),
      sleeping = snap.sleeping,
      equippedAccessoryId = snap.equippedAccessoryId,
      unlockedAccessories = parseStringList(this[Keys.UNLOCKED_ACCESSORIES]),
      equippedThemeId = snap.equippedThemeId,
      unlockedThemes = parseStringList(this[Keys.UNLOCKED_THEMES]).ifEmpty { listOf("COTTAGE_DAY") },
      checkInStreak = snap.checkInStreak.toLong(),
      lastCheckInEpochDay = snap.lastCheckInEpochDay.toLong(),
      createdAt = Timestamp(Date(createdMillis)),
      updatedAt = Timestamp(Date(updatedMillis)),
    )
  }

  private fun Preferences.toSnapshot(): PetSnapshot = PetSnapshot(
    name = this[Keys.NAME] ?: "Mochi",
    speciesPalette = SpeciesPalette.fromNameOrDefault(this[Keys.PALETTE]),
    stage = EvolutionStage.fromNameOrDefault(this[Keys.STAGE]),
    xp = this[Keys.XP] ?: 0,
    coins = this[Keys.COINS] ?: 50,
    hunger = this[Keys.HUNGER] ?: 85,
    hygiene = this[Keys.HYGIENE] ?: 90,
    energy = this[Keys.ENERGY] ?: 85,
    happiness = this[Keys.HAPPINESS] ?: 85,
    sleeping = this[Keys.SLEEPING] ?: false,
    equippedAccessoryId = this[Keys.ACCESSORY] ?: "",
    equippedThemeId = this[Keys.THEME] ?: "COTTAGE_DAY",
    checkInStreak = this[Keys.CHECKIN_STREAK] ?: 0,
    lastCheckInEpochDay = this[Keys.CHECKIN_DAY] ?: 0,
    updatedAtMillis = this[Keys.UPDATED_AT] ?: 0L,
  )

  private fun parseStringList(raw: String?): List<String> {
    if (raw.isNullOrBlank()) return emptyList()
    return try {
      val arr = JSONArray(raw)
      List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotBlank() }
    } catch (_: Exception) {
      emptyList()
    }
  }

  private fun parseLogs(raw: String?): List<ActivityLogEntry> {
    if (raw.isNullOrBlank()) return emptyList()
    return try {
      val arr = JSONArray(raw)
      List(arr.length()) { idx ->
        val obj = arr.getJSONObject(idx)
        val ts = Timestamp(Date(obj.optLong("createdAtMillis", System.currentTimeMillis())))
        ActivityLogEntry(
          id = obj.optString("id", "local_$idx"),
          userId = "local_guest",
          actionType = obj.optString("actionType", "FEED"),
          title = obj.optString("title", ""),
          coinsDelta = obj.optLong("coinsDelta", 0L),
          xpDelta = obj.optLong("xpDelta", 0L),
          createdAt = ts,
        )
      }
    } catch (_: Exception) {
      emptyList()
    }
  }
}
