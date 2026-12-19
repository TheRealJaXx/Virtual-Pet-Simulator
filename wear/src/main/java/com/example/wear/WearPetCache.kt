package com.example.wear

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
import com.aistudio.pocketpal.shared.WearSyncContract
import com.google.android.gms.wearable.DataMap
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.wearPetStore: DataStore<Preferences> by preferencesDataStore(name = "wear_pet_cache")

class WearPetCache(private val context: Context) {

  private object Keys {
    val HAS_SYNCED = booleanPreferencesKey("has_synced")
    val NAME = stringPreferencesKey(WearSyncContract.KEY_NAME)
    val PALETTE = stringPreferencesKey(WearSyncContract.KEY_PALETTE)
    val STAGE = stringPreferencesKey(WearSyncContract.KEY_STAGE)
    val XP = intPreferencesKey(WearSyncContract.KEY_XP)
    val COINS = intPreferencesKey(WearSyncContract.KEY_COINS)
    val HUNGER = intPreferencesKey(WearSyncContract.KEY_HUNGER)
    val HYGIENE = intPreferencesKey(WearSyncContract.KEY_HYGIENE)
    val ENERGY = intPreferencesKey(WearSyncContract.KEY_ENERGY)
    val HAPPINESS = intPreferencesKey(WearSyncContract.KEY_HAPPINESS)
    val HEALTH = intPreferencesKey(WearSyncContract.KEY_HEALTH)
    val EDUCATION = intPreferencesKey(WearSyncContract.KEY_EDUCATION)
    val MUSIC = intPreferencesKey(WearSyncContract.KEY_MUSIC)
    val SLEEPING = booleanPreferencesKey(WearSyncContract.KEY_SLEEPING)
    val POOP_PRESENT = booleanPreferencesKey(WearSyncContract.KEY_POOP_PRESENT)
    val POOP_COUNT = intPreferencesKey("poop_count")
    val POOP_CREATED_AT = longPreferencesKey(WearSyncContract.KEY_POOP_CREATED_AT)
    val LAST_POOP_AT = longPreferencesKey(WearSyncContract.KEY_LAST_POOP_AT)
    val LOW_HUNGER_SINCE = longPreferencesKey(WearSyncContract.KEY_LOW_HUNGER_SINCE)
    val SICK = booleanPreferencesKey(WearSyncContract.KEY_SICK)
    val SICK_DOSES_REMAINING = intPreferencesKey("sick_doses_remaining")
    val ACCESSORY = stringPreferencesKey(WearSyncContract.KEY_ACCESSORY)
    val THEME = stringPreferencesKey(WearSyncContract.KEY_THEME)
    val CREATED_AT = longPreferencesKey(WearSyncContract.KEY_CREATED_AT)
    val UPDATED_AT = longPreferencesKey(WearSyncContract.KEY_UPDATED_AT)
  }

  val snapshotFlow: Flow<PetSnapshot> = context.wearPetStore.data.map { prefs ->
    PetSnapshot(
      name = prefs[Keys.NAME] ?: "Mochi",
      speciesPalette = SpeciesPalette.fromNameOrDefault(prefs[Keys.PALETTE]),
      stage = EvolutionStage.fromNameOrDefault(prefs[Keys.STAGE]),
      xp = prefs[Keys.XP] ?: 20,
      coins = prefs[Keys.COINS] ?: 50,
      hunger = prefs[Keys.HUNGER] ?: 75,
      hygiene = prefs[Keys.HYGIENE] ?: 90,
      energy = prefs[Keys.ENERGY] ?: 85,
      happiness = prefs[Keys.HAPPINESS] ?: 85,
      health = prefs[Keys.HEALTH] ?: 95,
      education = prefs[Keys.EDUCATION] ?: 50,
      music = prefs[Keys.MUSIC] ?: 50,
      sleeping = prefs[Keys.SLEEPING] ?: false,
      poopCount = (prefs[Keys.POOP_COUNT] ?: -1).let { raw ->
        if (raw >= 0) raw.coerceIn(0, PetSnapshot.MAX_POOP_COUNT)
        else if (prefs[Keys.POOP_PRESENT] == true) 1 else 0
      },
      poopCreatedAtMillis = prefs[Keys.POOP_CREATED_AT] ?: 0L,
      lastPoopAtMillis = prefs[Keys.LAST_POOP_AT] ?: 0L,
      lowHungerSinceMillis = prefs[Keys.LOW_HUNGER_SINCE] ?: 0L,
      sick = prefs[Keys.SICK] ?: false,
      sickDosesRemaining = (prefs[Keys.SICK_DOSES_REMAINING] ?: -1).let { raw ->
        when {
          raw >= 0 -> raw.coerceIn(0, PetSnapshot.MAX_SICK_DOSES)
          prefs[Keys.SICK] == true -> 1
          else -> 0
        }
      },
      equippedAccessoryId = prefs[Keys.ACCESSORY] ?: "",
      equippedThemeId = prefs[Keys.THEME] ?: "COTTAGE_DAY",
      createdAtMillis = prefs[Keys.CREATED_AT] ?: 0L,
      updatedAtMillis = prefs[Keys.UPDATED_AT] ?: 0L,
    )
  }

  suspend fun saveSnapshot(snapshot: PetSnapshot) {
    context.wearPetStore.edit { prefs ->
      prefs[Keys.HAS_SYNCED] = true
      prefs[Keys.NAME] = snapshot.name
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
      prefs[Keys.CREATED_AT] = snapshot.createdAtMillis
      prefs[Keys.UPDATED_AT] = snapshot.updatedAtMillis
    }
  }

  suspend fun saveFromDataMap(dataMap: DataMap) {
    val snapshot = PetSnapshot(
      name = dataMap.getString(WearSyncContract.KEY_NAME, "Mochi"),
      speciesPalette = SpeciesPalette.fromNameOrDefault(dataMap.getString(WearSyncContract.KEY_PALETTE)),
      stage = EvolutionStage.fromNameOrDefault(dataMap.getString(WearSyncContract.KEY_STAGE)),
      xp = dataMap.getInt(WearSyncContract.KEY_XP, 0),
      coins = dataMap.getInt(WearSyncContract.KEY_COINS, 50),
      hunger = dataMap.getInt(WearSyncContract.KEY_HUNGER, 75),
      hygiene = dataMap.getInt(WearSyncContract.KEY_HYGIENE, 90),
      energy = dataMap.getInt(WearSyncContract.KEY_ENERGY, 85),
      happiness = dataMap.getInt(WearSyncContract.KEY_HAPPINESS, 85),
      health = dataMap.getInt(WearSyncContract.KEY_HEALTH, 95),
      education = dataMap.getInt(WearSyncContract.KEY_EDUCATION, 50),
      music = dataMap.getInt(WearSyncContract.KEY_MUSIC, 50),
      sleeping = dataMap.getBoolean(WearSyncContract.KEY_SLEEPING, false),
      poopCount = if (dataMap.containsKey("poop_count")) {
        dataMap.getInt("poop_count", 0).coerceIn(0, PetSnapshot.MAX_POOP_COUNT)
      } else if (dataMap.getBoolean(WearSyncContract.KEY_POOP_PRESENT, false)) {
        1
      } else {
        0
      },
      poopCreatedAtMillis = dataMap.getLong(WearSyncContract.KEY_POOP_CREATED_AT, 0L),
      lastPoopAtMillis = dataMap.getLong(WearSyncContract.KEY_LAST_POOP_AT, 0L),
      lowHungerSinceMillis = dataMap.getLong(WearSyncContract.KEY_LOW_HUNGER_SINCE, 0L),
      sick = dataMap.getBoolean(WearSyncContract.KEY_SICK, false),
      sickDosesRemaining = if (dataMap.containsKey("sick_doses_remaining")) {
        dataMap.getInt("sick_doses_remaining", 0).coerceIn(0, PetSnapshot.MAX_SICK_DOSES)
      } else if (dataMap.getBoolean(WearSyncContract.KEY_SICK, false)) {
        1
      } else {
        0
      },
      equippedAccessoryId = dataMap.getString(WearSyncContract.KEY_ACCESSORY, ""),
      equippedThemeId = dataMap.getString(WearSyncContract.KEY_THEME, "COTTAGE_DAY"),
      createdAtMillis = dataMap.getLong(WearSyncContract.KEY_CREATED_AT, 0L),
      updatedAtMillis = dataMap.getLong(WearSyncContract.KEY_UPDATED_AT, System.currentTimeMillis()),
    )
    saveSnapshot(snapshot)
  }

  suspend fun readLatest(): PetSnapshot = snapshotFlow.first()
}
