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
    val SLEEPING = booleanPreferencesKey(WearSyncContract.KEY_SLEEPING)
    val ACCESSORY = stringPreferencesKey(WearSyncContract.KEY_ACCESSORY)
    val THEME = stringPreferencesKey(WearSyncContract.KEY_THEME)
    val UPDATED_AT = longPreferencesKey(WearSyncContract.KEY_UPDATED_AT)
  }

  val snapshotFlow: Flow<PetSnapshot> = context.wearPetStore.data.map { prefs ->
    PetSnapshot(
      name = prefs[Keys.NAME] ?: "Mochi",
      speciesPalette = SpeciesPalette.fromNameOrDefault(prefs[Keys.PALETTE]),
      stage = EvolutionStage.fromNameOrDefault(prefs[Keys.STAGE]),
      xp = prefs[Keys.XP] ?: 20,
      coins = prefs[Keys.COINS] ?: 50,
      hunger = prefs[Keys.HUNGER] ?: 85,
      hygiene = prefs[Keys.HYGIENE] ?: 90,
      energy = prefs[Keys.ENERGY] ?: 85,
      happiness = prefs[Keys.HAPPINESS] ?: 85,
      sleeping = prefs[Keys.SLEEPING] ?: false,
      equippedAccessoryId = prefs[Keys.ACCESSORY] ?: "",
      equippedThemeId = prefs[Keys.THEME] ?: "COTTAGE_DAY",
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
      prefs[Keys.SLEEPING] = snapshot.sleeping
      prefs[Keys.ACCESSORY] = snapshot.equippedAccessoryId
      prefs[Keys.THEME] = snapshot.equippedThemeId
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
      hunger = dataMap.getInt(WearSyncContract.KEY_HUNGER, 85),
      hygiene = dataMap.getInt(WearSyncContract.KEY_HYGIENE, 90),
      energy = dataMap.getInt(WearSyncContract.KEY_ENERGY, 85),
      happiness = dataMap.getInt(WearSyncContract.KEY_HAPPINESS, 85),
      sleeping = dataMap.getBoolean(WearSyncContract.KEY_SLEEPING, false),
      equippedAccessoryId = dataMap.getString(WearSyncContract.KEY_ACCESSORY, ""),
      equippedThemeId = dataMap.getString(WearSyncContract.KEY_THEME, "COTTAGE_DAY"),
      updatedAtMillis = dataMap.getLong(WearSyncContract.KEY_UPDATED_AT, System.currentTimeMillis()),
    )
    saveSnapshot(snapshot)
  }

  suspend fun readLatest(): PetSnapshot = snapshotFlow.first()
}
