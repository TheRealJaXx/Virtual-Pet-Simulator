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
import com.aistudio.pocketpal.shared.PetSpecies
import com.aistudio.pocketpal.shared.SaltedPinHash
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
    val SPECIES = stringPreferencesKey("pet_species")
    val PALETTE = stringPreferencesKey("pet_palette")
    val STAGE = stringPreferencesKey("pet_stage")
    val EGG_START_MILLIS = longPreferencesKey("pet_egg_start_millis")
    val XP = intPreferencesKey("pet_xp")
    val COINS = intPreferencesKey("pet_coins")
    val HUNGER = intPreferencesKey("pet_hunger")
    val HYGIENE = intPreferencesKey("pet_hygiene")
    val ENERGY = intPreferencesKey("pet_energy")
    val HAPPINESS = intPreferencesKey("pet_happiness")
    val HEALTH = intPreferencesKey("pet_health")
    val EDUCATION = intPreferencesKey("pet_education")
    val MUSIC = intPreferencesKey("pet_music")
    val SLEEPING = booleanPreferencesKey("pet_sleeping")
    val POOP_PRESENT = booleanPreferencesKey("pet_poop_present")
    val POOP_CREATED_AT = longPreferencesKey("pet_poop_created_at")
    val LAST_POOP_AT = longPreferencesKey("pet_last_poop_at")
    val LOW_HUNGER_SINCE = longPreferencesKey("pet_low_hunger_since")
    val SICK = booleanPreferencesKey("pet_sick")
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
    val LOCAL_PIN_SALT = stringPreferencesKey("local_reset_pin_salt")
    val LOCAL_PIN_HASH = stringPreferencesKey("local_reset_pin_hash")
    val DEV_TIME_OFFSET_MILLIS = longPreferencesKey("dev_time_offset_millis")
    val DEV_BAKED_OFFSET_MILLIS = longPreferencesKey("dev_baked_offset_millis")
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

  val eggStartMillisFlow: Flow<Long> = context.petCacheStore.data.map { prefs ->
    prefs[Keys.EGG_START_MILLIS] ?: 0L
  }

  suspend fun ensureEggStartMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    var resolved = nowMillis
    context.petCacheStore.edit { prefs ->
      val existing = prefs[Keys.EGG_START_MILLIS] ?: 0L
      if (existing > 0L) {
        resolved = existing
      } else {
        prefs[Keys.EGG_START_MILLIS] = nowMillis
        resolved = nowMillis
      }
    }
    return resolved
  }

  suspend fun setEggStartMillis(millis: Long) {
    context.petCacheStore.edit { prefs ->
      prefs[Keys.EGG_START_MILLIS] = millis
    }
  }

  val timeOffsetMillisFlow: Flow<Long> = context.petCacheStore.data.map { prefs ->
    prefs[Keys.DEV_TIME_OFFSET_MILLIS] ?: 0L
  }

  val bakedOffsetMillisFlow: Flow<Long> = context.petCacheStore.data.map { prefs ->
    prefs[Keys.DEV_BAKED_OFFSET_MILLIS] ?: 0L
  }

  suspend fun readTimeOffsetMillis(): Long =
    context.petCacheStore.data.first()[Keys.DEV_TIME_OFFSET_MILLIS] ?: 0L

  suspend fun readBakedOffsetMillis(): Long =
    context.petCacheStore.data.first()[Keys.DEV_BAKED_OFFSET_MILLIS] ?: 0L

  suspend fun currentVirtualTimeMillis(): Long =
    System.currentTimeMillis() + readTimeOffsetMillis()

  suspend fun advanceTimeOffset(deltaMillis: Long) {
    if (deltaMillis <= 0L) return
    context.petCacheStore.edit { prefs ->
      val current = prefs[Keys.DEV_TIME_OFFSET_MILLIS] ?: 0L
      prefs[Keys.DEV_TIME_OFFSET_MILLIS] = (current + deltaMillis).coerceAtLeast(0L)
    }
  }

  suspend fun markBakedOffsetMatchesCurrentTimeOffset() {
    context.petCacheStore.edit { prefs ->
      prefs[Keys.DEV_BAKED_OFFSET_MILLIS] = prefs[Keys.DEV_TIME_OFFSET_MILLIS] ?: 0L
    }
  }

  suspend fun resetTimeOffset() {
    context.petCacheStore.edit { prefs ->
      prefs[Keys.DEV_TIME_OFFSET_MILLIS] = 0L
      prefs[Keys.DEV_BAKED_OFFSET_MILLIS] = 0L
    }
  }

  val hasLocalResetPinFlow: Flow<Boolean> = context.petCacheStore.data.map { prefs ->
    !prefs[Keys.LOCAL_PIN_SALT].isNullOrBlank() && !prefs[Keys.LOCAL_PIN_HASH].isNullOrBlank()
  }

  suspend fun saveLocalResetPin(pinHash: SaltedPinHash) {
    context.petCacheStore.edit { prefs ->
      prefs[Keys.LOCAL_PIN_SALT] = pinHash.saltHex
      prefs[Keys.LOCAL_PIN_HASH] = pinHash.hashHex
    }
  }

  suspend fun readLocalResetPinOrNull(): SaltedPinHash? {
    val prefs = context.petCacheStore.data.first()
    val salt = prefs[Keys.LOCAL_PIN_SALT] ?: return null
    val hash = prefs[Keys.LOCAL_PIN_HASH] ?: return null
    if (salt.isBlank() || hash.isBlank()) return null
    return SaltedPinHash(saltHex = salt, hashHex = hash)
  }

  suspend fun saveSnapshot(snapshot: PetSnapshot) {
    context.petCacheStore.edit { prefs ->
      prefs[Keys.HAS_PET] = true
      prefs[Keys.NAME] = snapshot.name
      prefs[Keys.SPECIES] = snapshot.species.name
      prefs[Keys.PALETTE] = snapshot.speciesPalette.name
      prefs[Keys.STAGE] = snapshot.stage.name
      prefs[Keys.XP] = snapshot.xp
      prefs[Keys.COINS] = snapshot.coins
      prefs[Keys.HUNGER] = snapshot.hunger
      prefs[Keys.HYGIENE] = snapshot.hygiene
      prefs[Keys.ENERGY] = snapshot.energy
      prefs[Keys.HAPPINESS] = snapshot.happiness
      prefs[Keys.HEALTH] = snapshot.health
      prefs[Keys.EDUCATION] = snapshot.education
      prefs[Keys.MUSIC] = snapshot.music
      prefs[Keys.SLEEPING] = snapshot.sleeping
      prefs[Keys.POOP_PRESENT] = snapshot.poopPresent
      prefs[Keys.POOP_CREATED_AT] = snapshot.poopCreatedAtMillis
      prefs[Keys.LAST_POOP_AT] = snapshot.lastPoopAtMillis
      prefs[Keys.LOW_HUNGER_SINCE] = snapshot.lowHungerSinceMillis
      prefs[Keys.SICK] = snapshot.sick
      prefs[Keys.ACCESSORY] = snapshot.equippedAccessoryId
      prefs[Keys.THEME] = snapshot.equippedThemeId
      prefs[Keys.CHECKIN_STREAK] = snapshot.checkInStreak
      prefs[Keys.CHECKIN_DAY] = snapshot.lastCheckInEpochDay
      prefs[Keys.UPDATED_AT] = snapshot.updatedAtMillis
      if (snapshot.createdAtMillis > 0L) {
        prefs[Keys.CREATED_AT] = snapshot.createdAtMillis
      } else if ((prefs[Keys.CREATED_AT] ?: 0L) == 0L) {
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
      prefs[Keys.SPECIES] = snap.species.name
      prefs[Keys.PALETTE] = snap.speciesPalette.name
      prefs[Keys.STAGE] = snap.stage.name
      prefs[Keys.XP] = snap.xp
      prefs[Keys.COINS] = snap.coins
      prefs[Keys.HUNGER] = snap.hunger
      prefs[Keys.HYGIENE] = snap.hygiene
      prefs[Keys.ENERGY] = snap.energy
      prefs[Keys.HAPPINESS] = snap.happiness
      prefs[Keys.HEALTH] = snap.health
      prefs[Keys.EDUCATION] = snap.education
      prefs[Keys.MUSIC] = snap.music
      prefs[Keys.SLEEPING] = snap.sleeping
      prefs[Keys.POOP_PRESENT] = snap.poopPresent
      prefs[Keys.POOP_CREATED_AT] = snap.poopCreatedAtMillis
      prefs[Keys.LAST_POOP_AT] = snap.lastPoopAtMillis
      prefs[Keys.LOW_HUNGER_SINCE] = snap.lowHungerSinceMillis
      prefs[Keys.SICK] = snap.sick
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
      val pinSalt = prefs[Keys.LOCAL_PIN_SALT]
      val pinHash = prefs[Keys.LOCAL_PIN_HASH]
      prefs.clear()
      prefs[Keys.NIGHT_LAMP] = nightLamp
      prefs[Keys.GUEST_TEST_MODE] = guestMode
      if (!pinSalt.isNullOrBlank() && !pinHash.isNullOrBlank()) {
        prefs[Keys.LOCAL_PIN_SALT] = pinSalt
        prefs[Keys.LOCAL_PIN_HASH] = pinHash
      }
      prefs[Keys.DEV_TIME_OFFSET_MILLIS] = 0L
      prefs[Keys.DEV_BAKED_OFFSET_MILLIS] = 0L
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
      species = snap.species.name,
      speciesPalette = snap.speciesPalette.name,
      stage = snap.stage.name,
      xp = snap.xp.toLong(),
      coins = snap.coins.toLong(),
      hunger = snap.hunger.toLong(),
      hygiene = snap.hygiene.toLong(),
      energy = snap.energy.toLong(),
      happiness = snap.happiness.toLong(),
      health = snap.health.toLong(),
      education = snap.education.toLong(),
      music = snap.music.toLong(),
      sleeping = snap.sleeping,
      poopPresent = snap.poopPresent,
      poopCreatedAtMillis = snap.poopCreatedAtMillis,
      lastPoopAtMillis = snap.lastPoopAtMillis,
      lowHungerSinceMillis = snap.lowHungerSinceMillis,
      sick = snap.sick,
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
    species = PetSpecies.fromNameOrDefault(this[Keys.SPECIES]),
    speciesPalette = SpeciesPalette.fromNameOrDefault(this[Keys.PALETTE]),
    stage = EvolutionStage.fromNameOrDefault(this[Keys.STAGE]),
    xp = this[Keys.XP] ?: 0,
    coins = this[Keys.COINS] ?: 50,
    hunger = this[Keys.HUNGER] ?: 75,
    hygiene = this[Keys.HYGIENE] ?: 90,
    energy = this[Keys.ENERGY] ?: 85,
    happiness = this[Keys.HAPPINESS] ?: 85,
    health = this[Keys.HEALTH] ?: 95,
    education = this[Keys.EDUCATION] ?: 50,
    music = this[Keys.MUSIC] ?: 50,
    sleeping = this[Keys.SLEEPING] ?: false,
    poopPresent = this[Keys.POOP_PRESENT] ?: false,
    poopCreatedAtMillis = this[Keys.POOP_CREATED_AT] ?: 0L,
    lastPoopAtMillis = this[Keys.LAST_POOP_AT] ?: 0L,
    lowHungerSinceMillis = this[Keys.LOW_HUNGER_SINCE] ?: 0L,
    sick = this[Keys.SICK] ?: false,
    equippedAccessoryId = this[Keys.ACCESSORY] ?: "",
    equippedThemeId = this[Keys.THEME] ?: "COTTAGE_DAY",
    checkInStreak = this[Keys.CHECKIN_STREAK] ?: 0,
    lastCheckInEpochDay = this[Keys.CHECKIN_DAY] ?: 0,
    createdAtMillis = this[Keys.CREATED_AT] ?: 0L,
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
