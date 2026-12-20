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
    val POOP_COUNT = intPreferencesKey("pet_poop_count")
    val POOP_CREATED_AT = longPreferencesKey("pet_poop_created_at")
    val LAST_POOP_AT = longPreferencesKey("pet_last_poop_at")
    val LOW_HUNGER_SINCE = longPreferencesKey("pet_low_hunger_since")
    val SICK = booleanPreferencesKey("pet_sick")
    val SICK_DOSES_REMAINING = intPreferencesKey("pet_sick_doses_remaining")
    val ACCESSORY = stringPreferencesKey("pet_accessory")
    val THEME = stringPreferencesKey("pet_theme")
    val UNLOCKED_ACCESSORIES = stringPreferencesKey("pet_unlocked_accessories_json")
    val UNLOCKED_THEMES = stringPreferencesKey("pet_unlocked_themes_json")
    val PET_SLOTS_JSON = stringPreferencesKey("pet_slots_json")
    val ACTIVE_SLOT_ID = stringPreferencesKey("active_pet_slot_id")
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
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    val NOTIFICATIONS_PROMPTED = booleanPreferencesKey("notifications_prompted")
    val NOTIF_LAST_DAY = intPreferencesKey("notif_last_day")
    val NOTIF_COUNT_TODAY = intPreferencesKey("notif_count_today")
    val LAST_ACTIVE_AT_MILLIS = longPreferencesKey("last_active_at_millis")
    val MINI_GAME_PLAYS_JSON = stringPreferencesKey("mini_game_plays_json")
    val UNCONSUMED_DECAY_JSON = stringPreferencesKey("unconsumed_decay_json")
    val SITTER_UNTIL_MILLIS = longPreferencesKey("pet_sitter_until_millis")
    val SITTER_HIRES_TODAY = intPreferencesKey("pet_sitter_hires_today")
    val SITTER_HIRE_EPOCH_DAY = intPreferencesKey("pet_sitter_hire_epoch_day")
    val SITTER_EXPIRED_SEEN_JSON = stringPreferencesKey("sitter_expired_seen_json")
    val ECONOMY_STATE_JSON = stringPreferencesKey("economy_state_json")
    val PET_REQUESTS_JSON = stringPreferencesKey("pet_requests_json")
  }

  private fun eggStartKey(slotId: String): Preferences.Key<Long> =
    longPreferencesKey("pet_egg_start_millis_${normalizeSlotId(slotId)}")

  private fun birthOffsetKey(slotId: String): Preferences.Key<Long> =
    longPreferencesKey("pet_birth_offset_millis_${normalizeSlotId(slotId)}")

  val birthOffsetMillisMapFlow: Flow<Map<String, Long>> = context.petCacheStore.data.map { prefs ->
    PetSnapshot.PET_SLOT_IDS.associateWith { slotId ->
      (prefs[birthOffsetKey(slotId)] ?: 0L).coerceAtLeast(0L)
    }
  }

  suspend fun readBirthOffsetMillis(slotId: String): Long =
    (context.petCacheStore.data.first()[birthOffsetKey(slotId)] ?: 0L).coerceAtLeast(0L)

  suspend fun setBirthOffsetMillis(slotId: String, offsetMillis: Long) {
    val key = birthOffsetKey(slotId)
    context.petCacheStore.edit { prefs ->
      prefs[key] = offsetMillis.coerceAtLeast(0L)
    }
  }

  val nightLampFlow: Flow<Boolean> = context.petCacheStore.data.map { prefs ->
    prefs[Keys.NIGHT_LAMP] ?: false
  }

  val guestTestModeFlow: Flow<Boolean> = context.petCacheStore.data.map { prefs ->
    prefs[Keys.GUEST_TEST_MODE] ?: false
  }

  val activeSlotIdFlow: Flow<String> = context.petCacheStore.data.map { prefs ->
    normalizeSlotId(prefs[Keys.ACTIVE_SLOT_ID])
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

  suspend fun setActiveSlotId(slotId: String) {
    val clean = normalizeSlotId(slotId)
    context.petCacheStore.edit { prefs ->
      prefs[Keys.ACTIVE_SLOT_ID] = clean
    }
  }

  val notificationsEnabledFlow: Flow<Boolean> = context.petCacheStore.data.map { prefs ->
    prefs[Keys.NOTIFICATIONS_ENABLED] ?: true
  }

  suspend fun isNotificationsEnabled(): Boolean =
    context.petCacheStore.data.first()[Keys.NOTIFICATIONS_ENABLED] ?: true

  suspend fun setNotificationsEnabled(enabled: Boolean) {
    context.petCacheStore.edit { prefs ->
      prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
    }
  }

  suspend fun wasNotificationsPrompted(): Boolean =
    context.petCacheStore.data.first()[Keys.NOTIFICATIONS_PROMPTED] ?: false

  suspend fun markNotificationsPrompted() {
    context.petCacheStore.edit { prefs ->
      prefs[Keys.NOTIFICATIONS_PROMPTED] = true
    }
  }

  suspend fun readNotificationDailyCount(todayEpochDay: Int): Int {
    val prefs = context.petCacheStore.data.first()
    val lastDay = prefs[Keys.NOTIF_LAST_DAY] ?: 0
    return if (lastDay == todayEpochDay) (prefs[Keys.NOTIF_COUNT_TODAY] ?: 0) else 0
  }

  suspend fun recordNotificationSent(todayEpochDay: Int) {
    context.petCacheStore.edit { prefs ->
      val lastDay = prefs[Keys.NOTIF_LAST_DAY] ?: 0
      val nextCount = if (lastDay == todayEpochDay) (prefs[Keys.NOTIF_COUNT_TODAY] ?: 0) + 1 else 1
      prefs[Keys.NOTIF_LAST_DAY] = todayEpochDay
      prefs[Keys.NOTIF_COUNT_TODAY] = nextCount
    }
  }

  suspend fun readLastActiveAtMillis(): Long =
    context.petCacheStore.data.first()[Keys.LAST_ACTIVE_AT_MILLIS] ?: 0L

  suspend fun setLastActiveAtMillis(millis: Long) {
    if (millis <= 0L) return
    context.petCacheStore.edit { prefs ->
      prefs[Keys.LAST_ACTIVE_AT_MILLIS] = millis
    }
  }

  suspend fun readLastSeenExpiredSitterMillis(slotId: String): Long {
    val raw = context.petCacheStore.data.first()[Keys.SITTER_EXPIRED_SEEN_JSON] ?: return 0L
    return try {
      JSONObject(raw).optLong(normalizeSlotId(slotId), 0L).coerceAtLeast(0L)
    } catch (_: Exception) {
      0L
    }
  }

  suspend fun markExpiredSitterSeen(slotId: String, sitterUntilMillis: Long) {
    val cleanSlot = normalizeSlotId(slotId)
    context.petCacheStore.edit { prefs ->
      val root = try {
        prefs[Keys.SITTER_EXPIRED_SEEN_JSON]?.let { JSONObject(it) } ?: JSONObject()
      } catch (_: Exception) {
        JSONObject()
      }
      val existing = root.optLong(cleanSlot, 0L)
      if (sitterUntilMillis > existing) {
        root.put(cleanSlot, sitterUntilMillis)
        prefs[Keys.SITTER_EXPIRED_SEEN_JSON] = root.toString()
      }
    }
  }

  val economyStateFlow: Flow<EconomyState> = context.petCacheStore.data.map { prefs ->
    EconomyCodec.fromJsonString(prefs[Keys.ECONOMY_STATE_JSON])
  }

  suspend fun readEconomyState(): EconomyState =
    EconomyCodec.fromJsonString(context.petCacheStore.data.first()[Keys.ECONOMY_STATE_JSON])

  suspend fun saveEconomyState(state: EconomyState) {
    context.petCacheStore.edit { prefs ->
      prefs[Keys.ECONOMY_STATE_JSON] = EconomyCodec.toJsonString(state)
    }
  }

  val petRequestsFlow: Flow<Map<String, PetRequestSlotState>> = context.petCacheStore.data.map { prefs ->
    parsePetRequests(prefs[Keys.PET_REQUESTS_JSON])
  }

  suspend fun readPetRequestSlot(slotId: String): PetRequestSlotState {
    val raw = context.petCacheStore.data.first()[Keys.PET_REQUESTS_JSON]
    return parsePetRequests(raw)[normalizeSlotId(slotId)] ?: PetRequestSlotState()
  }

  suspend fun savePetRequestSlot(slotId: String, slotState: PetRequestSlotState) {
    val cleanSlot = normalizeSlotId(slotId)
    context.petCacheStore.edit { prefs ->
      val root = try {
        prefs[Keys.PET_REQUESTS_JSON]?.let { JSONObject(it) } ?: JSONObject()
      } catch (_: Exception) {
        JSONObject()
      }
      val entry = JSONObject().apply {
        put("nextAt", slotState.nextRequestAtMillis.coerceAtLeast(0L))
        EconomyCodec.encodeRequest(slotState.activeRequest)?.let { put("active", it) }
      }
      root.put(cleanSlot, entry)
      prefs[Keys.PET_REQUESTS_JSON] = root.toString()
    }
  }

  suspend fun clearPetRequestSlot(slotId: String) {
    val cleanSlot = normalizeSlotId(slotId)
    context.petCacheStore.edit { prefs ->
      val root = try {
        prefs[Keys.PET_REQUESTS_JSON]?.let { JSONObject(it) } ?: JSONObject()
      } catch (_: Exception) {
        JSONObject()
      }
      root.remove(cleanSlot)
      prefs[Keys.PET_REQUESTS_JSON] = root.toString()
    }
  }

  private fun parsePetRequests(raw: String?): Map<String, PetRequestSlotState> {
    if (raw.isNullOrBlank()) return emptyMap()
    return try {
      val root = JSONObject(raw)
      val out = linkedMapOf<String, PetRequestSlotState>()
      val keys = root.keys()
      while (keys.hasNext()) {
        val key = keys.next()
        val obj = root.optJSONObject(key) ?: continue
        out[normalizeSlotId(key)] = PetRequestSlotState(
          activeRequest = EconomyCodec.decodeRequest(obj.optJSONObject("active")),
          nextRequestAtMillis = obj.optLong("nextAt", 0L).coerceAtLeast(0L),
        )
      }
      out
    } catch (_: Exception) {
      emptyMap()
    }
  }

  data class UnconsumedDecay(
    val hungerMs: Long = 0L,
    val hygieneMs: Long = 0L,
    val happinessMs: Long = 0L,
    val energyMs: Long = 0L,
  )

  suspend fun readUnconsumedDecay(slotId: String): UnconsumedDecay {
    val raw = context.petCacheStore.data.first()[Keys.UNCONSUMED_DECAY_JSON] ?: return UnconsumedDecay()
    return try {
      val root = JSONObject(raw)
      val obj = root.optJSONObject(normalizeSlotId(slotId)) ?: return UnconsumedDecay()
      UnconsumedDecay(
        hungerMs = obj.optLong("h", 0L).coerceAtLeast(0L),
        hygieneMs = obj.optLong("y", 0L).coerceAtLeast(0L),
        happinessMs = obj.optLong("p", 0L).coerceAtLeast(0L),
        energyMs = obj.optLong("e", 0L).coerceAtLeast(0L),
      )
    } catch (_: Exception) {
      UnconsumedDecay()
    }
  }

  suspend fun saveUnconsumedDecay(slotId: String, snapshot: PetSnapshot) {
    val cleanSlot = normalizeSlotId(slotId)
    context.petCacheStore.edit { prefs ->
      val root = try {
        prefs[Keys.UNCONSUMED_DECAY_JSON]?.let { JSONObject(it) } ?: JSONObject()
      } catch (_: Exception) {
        JSONObject()
      }
      root.put(
        cleanSlot,
        JSONObject().apply {
          put("h", snapshot.unconsumedHungerMs.coerceAtLeast(0L))
          put("y", snapshot.unconsumedHygieneMs.coerceAtLeast(0L))
          put("p", snapshot.unconsumedHappinessMs.coerceAtLeast(0L))
          put("e", snapshot.unconsumedEnergyMs.coerceAtLeast(0L))
        },
      )
      prefs[Keys.UNCONSUMED_DECAY_JSON] = root.toString()
    }
  }

  suspend fun clearUnconsumedDecay(slotId: String) {
    val cleanSlot = normalizeSlotId(slotId)
    context.petCacheStore.edit { prefs ->
      val root = try {
        prefs[Keys.UNCONSUMED_DECAY_JSON]?.let { JSONObject(it) } ?: JSONObject()
      } catch (_: Exception) {
        JSONObject()
      }
      root.remove(cleanSlot)
      prefs[Keys.UNCONSUMED_DECAY_JSON] = root.toString()
    }
  }

  val miniGamePlayTimestampsFlow: Flow<Map<String, List<Long>>> = context.petCacheStore.data.map { prefs ->
    parseMiniGamePlays(prefs[Keys.MINI_GAME_PLAYS_JSON])
  }

  suspend fun readMiniGamePlayTimestamps(slotId: String): List<Long> {
    val raw = context.petCacheStore.data.first()[Keys.MINI_GAME_PLAYS_JSON]
    return parseMiniGamePlays(raw)[normalizeSlotId(slotId)].orEmpty()
  }

  suspend fun recordMiniGamePlay(slotId: String, nowMillis: Long) {
    val cleanSlot = normalizeSlotId(slotId)
    context.petCacheStore.edit { prefs ->
      val map = parseMiniGamePlays(prefs[Keys.MINI_GAME_PLAYS_JSON]).toMutableMap()
      val pruned = com.aistudio.pocketpal.shared.MiniGameQuota.prune(
        map[cleanSlot].orEmpty(),
        nowMillis,
      ).toMutableList()
      pruned.add(nowMillis)
      map[cleanSlot] = pruned
      val root = JSONObject()
      for ((k, list) in map) {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        root.put(k, arr)
      }
      prefs[Keys.MINI_GAME_PLAYS_JSON] = root.toString()
    }
  }

  private fun parseMiniGamePlays(raw: String?): Map<String, List<Long>> {
    if (raw.isNullOrBlank()) return emptyMap()
    return try {
      val root = JSONObject(raw)
      val out = linkedMapOf<String, List<Long>>()
      val keys = root.keys()
      while (keys.hasNext()) {
        val key = keys.next()
        val arr = root.optJSONArray(key) ?: continue
        out[normalizeSlotId(key)] = List(arr.length()) { idx -> arr.optLong(idx, 0L) }
          .filter { it > 0L }
      }
      out
    } catch (_: Exception) {
      emptyMap()
    }
  }

  val eggStartMillisMapFlow: Flow<Map<String, Long>> = context.petCacheStore.data.map { prefs ->
    PetSnapshot.PET_SLOT_IDS.associateWith { slotId ->
      val perSlot = prefs[eggStartKey(slotId)] ?: 0L
      if (perSlot > 0L) {
        perSlot
      } else if (slotId == PetSnapshot.PET_SLOT_IDS.first()) {
        prefs[Keys.EGG_START_MILLIS] ?: 0L
      } else {
        0L
      }
    }
  }

  suspend fun ensureEggStartMillis(
    slotId: String = PetSnapshot.PET_SLOT_IDS.first(),
    nowMillis: Long = System.currentTimeMillis(),
  ): Long {
    val cleanSlot = normalizeSlotId(slotId)
    val key = eggStartKey(cleanSlot)
    var resolved = nowMillis
    context.petCacheStore.edit { prefs ->
      val legacyPrimary = if (cleanSlot == PetSnapshot.PET_SLOT_IDS.first()) {
        prefs[Keys.EGG_START_MILLIS] ?: 0L
      } else {
        0L
      }
      val existing = (prefs[key] ?: 0L).takeIf { it > 0L } ?: legacyPrimary
      if (existing > 0L) {
        prefs[key] = existing
        resolved = existing
      } else {
        prefs[key] = nowMillis
        if (cleanSlot == PetSnapshot.PET_SLOT_IDS.first()) {
          prefs[Keys.EGG_START_MILLIS] = nowMillis
        }
        resolved = nowMillis
      }
    }
    return resolved
  }

  suspend fun setEggStartMillis(
    slotId: String = PetSnapshot.PET_SLOT_IDS.first(),
    millis: Long,
  ) {
    val cleanSlot = normalizeSlotId(slotId)
    val key = eggStartKey(cleanSlot)
    context.petCacheStore.edit { prefs ->
      prefs[key] = millis
      if (cleanSlot == PetSnapshot.PET_SLOT_IDS.first()) {
        prefs[Keys.EGG_START_MILLIS] = millis
      }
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
      for (slotId in PetSnapshot.PET_SLOT_IDS) {
        prefs[birthOffsetKey(slotId)] = 0L
      }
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
      prefs[Keys.POOP_COUNT] = snapshot.poopCount.coerceIn(0, PetSnapshot.MAX_POOP_COUNT)
      prefs[Keys.POOP_CREATED_AT] = snapshot.poopCreatedAtMillis
      prefs[Keys.LAST_POOP_AT] = snapshot.lastPoopAtMillis
      prefs[Keys.LOW_HUNGER_SINCE] = snapshot.lowHungerSinceMillis
      prefs[Keys.SICK] = snapshot.sick
      prefs[Keys.SICK_DOSES_REMAINING] = snapshot.sickDosesRemaining.coerceIn(0, PetSnapshot.MAX_SICK_DOSES)
      prefs[Keys.ACCESSORY] = snapshot.equippedAccessoryId
      prefs[Keys.THEME] = snapshot.equippedThemeId
      prefs[Keys.CHECKIN_STREAK] = snapshot.checkInStreak
      prefs[Keys.CHECKIN_DAY] = snapshot.lastCheckInEpochDay
      prefs[Keys.SITTER_UNTIL_MILLIS] = snapshot.sitterUntilMillis
      prefs[Keys.SITTER_HIRES_TODAY] = snapshot.sitterHiresToday
      prefs[Keys.SITTER_HIRE_EPOCH_DAY] = snapshot.sitterHireEpochDay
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
    val slotId = normalizeSlotId(profile.docId)
    val normalizedProfile = profile.copy(docId = slotId)
    context.petCacheStore.edit { prefs ->
      val currentMap = prefs.toSlotMap().toMutableMap()
      currentMap[slotId] = normalizedProfile
      prefs[Keys.PET_SLOTS_JSON] = encodeSlotMap(currentMap)
      prefs[Keys.HAS_PET] = currentMap.isNotEmpty()
      if (slotId == PetSnapshot.PET_SLOT_IDS.first()) {
        writePrimarySummaryKeys(prefs, normalizedProfile)
      }
      prefs[Keys.REVISION] = (prefs[Keys.REVISION] ?: 0L) + 1L
    }
  }

  suspend fun deleteLocalSlot(slotId: String) {
    val cleanSlot = normalizeSlotId(slotId)
    context.petCacheStore.edit { prefs ->
      val currentMap = prefs.toSlotMap().toMutableMap()
      currentMap.remove(cleanSlot)
      prefs[Keys.PET_SLOTS_JSON] = encodeSlotMap(currentMap)
      prefs[Keys.HAS_PET] = currentMap.isNotEmpty()
      prefs[eggStartKey(cleanSlot)] = 0L
      prefs[birthOffsetKey(cleanSlot)] = 0L
      if (cleanSlot == PetSnapshot.PET_SLOT_IDS.first()) {
        prefs[Keys.EGG_START_MILLIS] = 0L
      }
      val nextActive = PetSnapshot.PET_SLOT_IDS.firstOrNull { currentMap.containsKey(it) }
        ?: PetSnapshot.PET_SLOT_IDS.first()
      prefs[Keys.ACTIVE_SLOT_ID] = nextActive
      val primary = currentMap[PetSnapshot.PET_SLOT_IDS.first()]
      if (primary != null) {
        writePrimarySummaryKeys(prefs, primary)
      }
      prefs[Keys.REVISION] = (prefs[Keys.REVISION] ?: 0L) + 1L
    }
  }

  fun observeLocalPets(): Flow<List<PetProfile>> = context.petCacheStore.data.map { prefs ->
    prefs.toOrderedProfiles()
  }

  suspend fun readLocalPets(): List<PetProfile> =
    context.petCacheStore.data.first().toOrderedProfiles()

  fun observeLocalProfile(): Flow<PetProfile?> = observeLocalPets().map { list ->
    list.firstOrNull()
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
      val notifEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true
      val notifPrompted = prefs[Keys.NOTIFICATIONS_PROMPTED] ?: false
      val pinSalt = prefs[Keys.LOCAL_PIN_SALT]
      val pinHash = prefs[Keys.LOCAL_PIN_HASH]
      prefs.clear()
      prefs[Keys.NIGHT_LAMP] = nightLamp
      prefs[Keys.GUEST_TEST_MODE] = guestMode
      prefs[Keys.NOTIFICATIONS_ENABLED] = notifEnabled
      prefs[Keys.NOTIFICATIONS_PROMPTED] = notifPrompted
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
    val first = prefs.toOrderedProfiles().firstOrNull()
    if (first != null) {
      val birthOffset = (prefs[birthOffsetKey(first.docId)] ?: 0L).coerceAtLeast(0L)
      return first.toSnapshot(birthOffsetMillis = birthOffset)
    }
    return if (prefs[Keys.HAS_PET] == true) prefs.toLegacySnapshot() else null
  }

  suspend fun readActiveSnapshotWithSlot(): Pair<String, PetSnapshot>? {
    val prefs = context.petCacheStore.data.first()
    val activeSlot = normalizeSlotId(prefs[Keys.ACTIVE_SLOT_ID])
    val ordered = prefs.toOrderedProfiles()
    if (ordered.isNotEmpty()) {
      val chosen = ordered.firstOrNull { normalizeSlotId(it.docId) == activeSlot } ?: ordered.first()
      val chosenSlot = normalizeSlotId(chosen.docId)
      val decay = readUnconsumedDecay(chosenSlot)
      val birthOffset = (prefs[birthOffsetKey(chosenSlot)] ?: 0L).coerceAtLeast(0L)
      return chosenSlot to chosen.toSnapshot(birthOffsetMillis = birthOffset).copy(
        unconsumedHungerMs = decay.hungerMs,
        unconsumedHygieneMs = decay.hygieneMs,
        unconsumedHappinessMs = decay.happinessMs,
        unconsumedEnergyMs = decay.energyMs,
      )
    }
    if (prefs[Keys.HAS_PET] == true) {
      val decay = readUnconsumedDecay(activeSlot)
      return activeSlot to prefs.toLegacySnapshot().copy(
        unconsumedHungerMs = decay.hungerMs,
        unconsumedHygieneMs = decay.hygieneMs,
        unconsumedHappinessMs = decay.happinessMs,
        unconsumedEnergyMs = decay.energyMs,
      )
    }
    return null
  }

  fun observeSnapshot(): Flow<PetSnapshot?> = context.petCacheStore.data.map { prefs ->
    val first = prefs.toOrderedProfiles().firstOrNull()
    if (first != null) {
      val birthOffset = (prefs[birthOffsetKey(first.docId)] ?: 0L).coerceAtLeast(0L)
      first.toSnapshot(birthOffsetMillis = birthOffset)
    } else {
      if (prefs[Keys.HAS_PET] == true) prefs.toLegacySnapshot() else null
    }
  }

  private fun writePrimarySummaryKeys(
    prefs: androidx.datastore.preferences.core.MutablePreferences,
    profile: PetProfile,
  ) {
    val birthOffset = (prefs[birthOffsetKey(profile.docId)] ?: 0L).coerceAtLeast(0L)
    val snap = profile.toSnapshot(birthOffsetMillis = birthOffset)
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
    prefs[Keys.POOP_COUNT] = snap.poopCount.coerceIn(0, PetSnapshot.MAX_POOP_COUNT)
    prefs[Keys.POOP_CREATED_AT] = snap.poopCreatedAtMillis
    prefs[Keys.LAST_POOP_AT] = snap.lastPoopAtMillis
    prefs[Keys.LOW_HUNGER_SINCE] = snap.lowHungerSinceMillis
    prefs[Keys.SICK] = snap.sick
    prefs[Keys.SICK_DOSES_REMAINING] = snap.sickDosesRemaining.coerceIn(0, PetSnapshot.MAX_SICK_DOSES)
    prefs[Keys.ACCESSORY] = snap.equippedAccessoryId
    prefs[Keys.THEME] = snap.equippedThemeId
    prefs[Keys.UNLOCKED_ACCESSORIES] = JSONArray(profile.unlockedAccessories).toString()
    prefs[Keys.UNLOCKED_THEMES] = JSONArray(profile.unlockedThemes).toString()
    prefs[Keys.CHECKIN_STREAK] = snap.checkInStreak
    prefs[Keys.CHECKIN_DAY] = snap.lastCheckInEpochDay
    prefs[Keys.SITTER_UNTIL_MILLIS] = snap.sitterUntilMillis
    prefs[Keys.SITTER_HIRES_TODAY] = snap.sitterHiresToday
    prefs[Keys.SITTER_HIRE_EPOCH_DAY] = snap.sitterHireEpochDay
    prefs[Keys.CREATED_AT] = snap.createdAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis()
    prefs[Keys.UPDATED_AT] = snap.updatedAtMillis
  }

  private fun Preferences.toOrderedProfiles(): List<PetProfile> {
    val map = toSlotMap()
    val ordered = mutableListOf<PetProfile>()
    for (slotId in PetSnapshot.PET_SLOT_IDS) {
      map[slotId]?.let { ordered.add(it) }
    }
    for ((slotId, profile) in map) {
      if (slotId !in PetSnapshot.PET_SLOT_IDS) {
        ordered.add(profile)
      }
    }
    return ordered
  }

  private fun Preferences.toSlotMap(): Map<String, PetProfile> {
    val rawJson = this[Keys.PET_SLOTS_JSON]
    if (!rawJson.isNullOrBlank()) {
      val parsed = parseSlotMap(rawJson)
      if (parsed.isNotEmpty() || rawJson == "{}") {
        return parsed
      }
    }
    if (this[Keys.HAS_PET] == true) {
      val legacy = toLegacyProfile()
      return mapOf(PetSnapshot.PET_SLOT_IDS.first() to legacy)
    }
    return emptyMap()
  }

  private fun encodeSlotMap(map: Map<String, PetProfile>): String {
    val root = JSONObject()
    for (slotId in PetSnapshot.PET_SLOT_IDS) {
      val p = map[slotId] ?: continue
      root.put(slotId, profileToJson(p.copy(docId = slotId)))
    }
    return root.toString()
  }

  private fun parseSlotMap(raw: String): Map<String, PetProfile> {
    return try {
      val root = JSONObject(raw)
      val out = linkedMapOf<String, PetProfile>()
      for (slotId in PetSnapshot.PET_SLOT_IDS) {
        val obj = root.optJSONObject(slotId) ?: continue
        out[slotId] = jsonToProfile(slotId, obj)
      }
      out
    } catch (_: Exception) {
      emptyMap()
    }
  }

  private fun profileToJson(p: PetProfile): JSONObject = JSONObject().apply {
    put("docId", normalizeSlotId(p.docId))
    put("userId", p.userId)
    put("name", p.name)
    put("species", p.species)
    put("speciesPalette", p.speciesPalette)
    put("stage", p.stage)
    put("xp", p.xp)
    put("coins", p.coins)
    put("hunger", p.hunger)
    put("hygiene", p.hygiene)
    put("energy", p.energy)
    put("happiness", p.happiness)
    put("health", p.health)
    put("education", p.education)
    put("music", p.music)
    put("sleeping", p.sleeping)
    put("poopPresent", p.poopCount > 0L || p.poopPresent)
    put("poopCount", if (p.poopCount <= 0L && p.poopPresent) 1L else p.poopCount.coerceIn(0L, PetSnapshot.MAX_POOP_COUNT.toLong()))
    put("poopCreatedAtMillis", p.poopCreatedAtMillis)
    put("lastPoopAtMillis", p.lastPoopAtMillis)
    put("lowHungerSinceMillis", p.lowHungerSinceMillis)
    put("sick", p.sick)
    put("sickDosesRemaining", if (p.sick && p.sickDosesRemaining <= 0L) 1L else p.sickDosesRemaining.coerceIn(0L, PetSnapshot.MAX_SICK_DOSES.toLong()))
    put("equippedAccessoryId", p.equippedAccessoryId)
    put("unlockedAccessories", JSONArray(p.unlockedAccessories))
    put("equippedThemeId", p.equippedThemeId)
    put("unlockedThemes", JSONArray(p.unlockedThemes))
    put("checkInStreak", p.checkInStreak)
    put("lastCheckInEpochDay", p.lastCheckInEpochDay)
    put("sitterUntilMillis", p.sitterUntilMillis)
    put("sitterHiresToday", p.sitterHiresToday)
    put("sitterHireEpochDay", p.sitterHireEpochDay)
    put("createdAtMillis", p.createdAt?.toDate()?.time ?: System.currentTimeMillis())
    put("updatedAtMillis", p.updatedAt?.toDate()?.time ?: System.currentTimeMillis())
  }

  private fun jsonToProfile(slotId: String, obj: JSONObject): PetProfile {
    val now = System.currentTimeMillis()
    val createdMillis = obj.optLong("createdAtMillis", now).takeIf { it > 0L } ?: now
    val updatedMillis = obj.optLong("updatedAtMillis", now).takeIf { it > 0L } ?: now
    val unlockedAccArr = obj.optJSONArray("unlockedAccessories")
    val unlockedAcc = if (unlockedAccArr != null) {
      List(unlockedAccArr.length()) { unlockedAccArr.optString(it) }.filter { it.isNotBlank() }
    } else emptyList()
    val unlockedThemeArr = obj.optJSONArray("unlockedThemes")
    val unlockedThemes = if (unlockedThemeArr != null) {
      List(unlockedThemeArr.length()) { unlockedThemeArr.optString(it) }.filter { it.isNotBlank() }
    } else emptyList()

    return PetProfile(
      docId = slotId,
      userId = obj.optString("userId", "local_guest"),
      name = obj.optString("name", "Mochi").ifBlank { "Mochi" },
      species = PetSpecies.fromNameOrDefault(obj.optString("species")).name,
      speciesPalette = SpeciesPalette.fromNameOrDefault(obj.optString("speciesPalette")).name,
      stage = EvolutionStage.fromNameOrDefault(obj.optString("stage")).name,
      xp = obj.optLong("xp", 0L),
      coins = obj.optLong("coins", 60L),
      hunger = obj.optLong("hunger", 0L),
      hygiene = obj.optLong("hygiene", 0L),
      energy = obj.optLong("energy", 100L),
      happiness = obj.optLong("happiness", 0L),
      health = obj.optLong("health", 100L),
      education = obj.optLong("education", 0L),
      music = obj.optLong("music", 0L),
      sleeping = obj.optBoolean("sleeping", false),
      poopPresent = obj.optBoolean("poopPresent", false),
      poopCount = obj.optLong("poopCount", -1L).let { raw ->
        if (raw >= 0L) raw.coerceIn(0L, PetSnapshot.MAX_POOP_COUNT.toLong())
        else if (obj.optBoolean("poopPresent", false)) 1L else 0L
      },
      poopCreatedAtMillis = obj.optLong("poopCreatedAtMillis", 0L),
      lastPoopAtMillis = obj.optLong("lastPoopAtMillis", now),
      lowHungerSinceMillis = obj.optLong("lowHungerSinceMillis", 0L),
      sick = obj.optBoolean("sick", false),
      sickDosesRemaining = obj.optLong("sickDosesRemaining", -1L).let { raw ->
        val isSick = obj.optBoolean("sick", false)
        when {
          raw >= 0L -> raw.coerceIn(0L, PetSnapshot.MAX_SICK_DOSES.toLong())
          isSick -> 1L
          else -> 0L
        }
      },
      equippedAccessoryId = obj.optString("equippedAccessoryId", ""),
      unlockedAccessories = unlockedAcc,
      equippedThemeId = obj.optString("equippedThemeId", "COTTAGE_DAY").ifBlank { "COTTAGE_DAY" },
      unlockedThemes = unlockedThemes.ifEmpty { listOf("COTTAGE_DAY") },
      checkInStreak = obj.optLong("checkInStreak", 0L),
      lastCheckInEpochDay = obj.optLong("lastCheckInEpochDay", 0L),
      sitterUntilMillis = obj.optLong("sitterUntilMillis", 0L).coerceAtLeast(0L),
      sitterHiresToday = obj.optLong("sitterHiresToday", 0L).coerceAtLeast(0L),
      sitterHireEpochDay = obj.optLong("sitterHireEpochDay", 0L).coerceAtLeast(0L),
      createdAt = Timestamp(Date(createdMillis)),
      updatedAt = Timestamp(Date(updatedMillis)),
    )
  }

  private fun Preferences.toLegacyProfile(): PetProfile {
    val snap = toLegacySnapshot()
    val createdMillis = this[Keys.CREATED_AT] ?: System.currentTimeMillis()
    val updatedMillis = snap.updatedAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis()
    return PetProfile(
      docId = PetSnapshot.PET_SLOT_IDS.first(),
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
      poopCount = snap.poopCount.toLong(),
      poopCreatedAtMillis = snap.poopCreatedAtMillis,
      lastPoopAtMillis = snap.lastPoopAtMillis,
      lowHungerSinceMillis = snap.lowHungerSinceMillis,
      sick = snap.sick,
      sickDosesRemaining = snap.sickDosesRemaining.toLong(),
      equippedAccessoryId = snap.equippedAccessoryId,
      unlockedAccessories = parseStringList(this[Keys.UNLOCKED_ACCESSORIES]),
      equippedThemeId = snap.equippedThemeId,
      unlockedThemes = parseStringList(this[Keys.UNLOCKED_THEMES]).ifEmpty { listOf("COTTAGE_DAY") },
      checkInStreak = snap.checkInStreak.toLong(),
      lastCheckInEpochDay = snap.lastCheckInEpochDay.toLong(),
      sitterUntilMillis = snap.sitterUntilMillis,
      sitterHiresToday = snap.sitterHiresToday.toLong(),
      sitterHireEpochDay = snap.sitterHireEpochDay.toLong(),
      createdAt = Timestamp(Date(createdMillis)),
      updatedAt = Timestamp(Date(updatedMillis)),
    )
  }

  private fun Preferences.toLegacySnapshot(): PetSnapshot = PetSnapshot(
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
    poopCount = (this[Keys.POOP_COUNT] ?: -1).let { raw ->
      if (raw >= 0) raw.coerceIn(0, PetSnapshot.MAX_POOP_COUNT)
      else if (this[Keys.POOP_PRESENT] == true) 1 else 0
    },
    poopCreatedAtMillis = this[Keys.POOP_CREATED_AT] ?: 0L,
    lastPoopAtMillis = this[Keys.LAST_POOP_AT] ?: 0L,
    lowHungerSinceMillis = this[Keys.LOW_HUNGER_SINCE] ?: 0L,
    sick = this[Keys.SICK] ?: false,
    sickDosesRemaining = (this[Keys.SICK_DOSES_REMAINING] ?: -1).let { raw ->
      val isSick = this[Keys.SICK] == true
      when {
        raw >= 0 -> raw.coerceIn(0, PetSnapshot.MAX_SICK_DOSES)
        isSick -> 1
        else -> 0
      }
    },
    equippedAccessoryId = this[Keys.ACCESSORY] ?: "",
    equippedThemeId = this[Keys.THEME] ?: "COTTAGE_DAY",
    checkInStreak = this[Keys.CHECKIN_STREAK] ?: 0,
    lastCheckInEpochDay = this[Keys.CHECKIN_DAY] ?: 0,
    createdAtMillis = this[Keys.CREATED_AT] ?: 0L,
    updatedAtMillis = this[Keys.UPDATED_AT] ?: 0L,
    sitterUntilMillis = this[Keys.SITTER_UNTIL_MILLIS] ?: 0L,
    sitterHiresToday = this[Keys.SITTER_HIRES_TODAY] ?: 0,
    sitterHireEpochDay = this[Keys.SITTER_HIRE_EPOCH_DAY] ?: 0,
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

  companion object {
    fun normalizeSlotId(raw: String?): String = when (raw) {
      null, "", "local_primary" -> PetSnapshot.PET_SLOT_IDS.first()
      in PetSnapshot.PET_SLOT_IDS -> raw
      else -> raw
    }
  }
}
