package com.example.data

import com.aistudio.pocketpal.shared.AlbumRetiredPet
import com.aistudio.pocketpal.shared.AlbumState
import com.aistudio.pocketpal.shared.EconomyConfig
import com.aistudio.pocketpal.shared.GoalItem
import com.aistudio.pocketpal.shared.GoalMetric
import com.aistudio.pocketpal.shared.GoalPeriod
import com.aistudio.pocketpal.shared.GoalsState
import com.aistudio.pocketpal.shared.PetRequest
import com.aistudio.pocketpal.shared.PetRequestKind
import com.aistudio.pocketpal.shared.PetSpecies
import com.aistudio.pocketpal.shared.SpeciesPalette
import com.google.firebase.firestore.FieldValue
import org.json.JSONArray
import org.json.JSONObject

data class EconomyState(
  val adClaimsToday: Int = 0,
  val adClaimEpochDay: Int = 0,
  val pendingBonusCoins: Int = 0,
  val goals: GoalsState = GoalsState(),
  val album: AlbumState = AlbumState(),
)

data class PetRequestSlotState(
  val activeRequest: PetRequest? = null,
  val nextRequestAtMillis: Long = 0L,
)

object EconomyCodec {
  fun encodeGoal(g: GoalItem): JSONObject = JSONObject().apply {
    put("id", g.id)
    put("title", g.title)
    put("period", g.period.wireName)
    put("metric", g.metric.wireName)
    put("target", g.target)
    put("progress", g.progress)
    put("reward", g.rewardCoins)
    put("claimed", g.claimed)
    put("engine", g.engineName)
  }

  fun decodeGoal(obj: JSONObject?): GoalItem? {
    if (obj == null) return null
    val id = obj.optString("id").ifBlank { return null }
    val title = obj.optString("title").ifBlank { return null }
    return GoalItem(
      id = id,
      title = title,
      period = GoalPeriod.fromWire(obj.optString("period")),
      metric = GoalMetric.fromWire(obj.optString("metric")),
      target = obj.optInt("target", 1).coerceAtLeast(1),
      progress = obj.optInt("progress", 0).coerceAtLeast(0),
      rewardCoins = obj.optInt("reward", EconomyConfig.DAILY_GOAL_REWARD_MIN).coerceAtLeast(0),
      claimed = obj.optBoolean("claimed", false),
      engineName = obj.optString("engine", ""),
    )
  }

  fun encodeDailyGoals(list: List<GoalItem>): String {
    val arr = JSONArray()
    list.forEach { arr.put(encodeGoal(it)) }
    return arr.toString().take(3900)
  }

  fun decodeDailyGoals(raw: String?): List<GoalItem> {
    if (raw.isNullOrBlank()) return emptyList()
    return try {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          decodeGoal(arr.optJSONObject(i))?.let { add(it) }
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun encodeWeeklyGoal(goal: GoalItem?): String =
    goal?.let { encodeGoal(it).toString().take(1900) } ?: ""

  fun decodeWeeklyGoal(raw: String?): GoalItem? {
    if (raw.isNullOrBlank()) return null
    return try {
      decodeGoal(JSONObject(raw))
    } catch (_: Exception) {
      null
    }
  }

  fun encodeAlbumStages(stages: Map<String, Set<String>>): String {
    val root = JSONObject()
    stages.forEach { (species, reached) ->
      if (reached.isNotEmpty()) {
        val arr = JSONArray()
        reached.sorted().forEach { arr.put(it) }
        root.put(species, arr)
      }
    }
    return root.toString().take(3900)
  }

  fun decodeAlbumStages(raw: String?): Map<String, Set<String>> {
    if (raw.isNullOrBlank()) return emptyMap()
    return try {
      val root = JSONObject(raw)
      val out = linkedMapOf<String, Set<String>>()
      val keys = root.keys()
      while (keys.hasNext()) {
        val key = keys.next()
        val arr = root.optJSONArray(key) ?: continue
        val set = linkedSetOf<String>()
        for (i in 0 until arr.length()) {
          val v = arr.optString(i)
          if (v.isNotBlank()) set.add(v)
        }
        if (set.isNotEmpty()) out[key] = set
      }
      out
    } catch (_: Exception) {
      emptyMap()
    }
  }

  fun encodeRetiredPets(list: List<AlbumRetiredPet>): String {
    val arr = JSONArray()
    list.take(EconomyConfig.MAX_RETIRED_PETS_SAVED).forEach { pet ->
      arr.put(
        JSONObject().apply {
          put("id", pet.id)
          put("name", pet.name.take(20))
          put("species", pet.species.name)
          put("palette", pet.palette.name)
          put("at", pet.retiredAtMillis)
          put("acc", pet.keptAccessoryId.take(40))
        }
      )
    }
    return arr.toString().take(15_900)
  }

  fun decodeRetiredPets(raw: String?): List<AlbumRetiredPet> {
    if (raw.isNullOrBlank()) return emptyList()
    return try {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val id = obj.optString("id").ifBlank { "ret_$i" }
          val name = obj.optString("name", "PocketPal").ifBlank { "PocketPal" }
          add(
            AlbumRetiredPet(
              id = id,
              name = name,
              species = PetSpecies.fromNameOrDefault(obj.optString("species")),
              palette = SpeciesPalette.fromNameOrDefault(obj.optString("palette")),
              retiredAtMillis = obj.optLong("at", 0L).coerceAtLeast(0L),
              keptAccessoryId = obj.optString("acc", ""),
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun encodeRequest(req: PetRequest?): JSONObject? {
    if (req == null) return null
    return JSONObject().apply {
      put("id", req.id)
      put("kind", req.kind.wireName)
      put("foodId", req.foodId)
      put("createdAt", req.createdAtMillis)
      put("expiresAt", req.expiresAtMillis)
    }
  }

  fun decodeRequest(obj: JSONObject?): PetRequest? {
    if (obj == null) return null
    val kind = PetRequestKind.fromWire(obj.optString("kind")) ?: return null
    val created = obj.optLong("createdAt", 0L)
    val expires = obj.optLong("expiresAt", 0L)
    if (created <= 0L || expires <= created) return null
    return PetRequest(
      id = obj.optString("id", "req_$created"),
      kind = kind,
      foodId = obj.optString("foodId", ""),
      createdAtMillis = created,
      expiresAtMillis = expires,
    )
  }

  fun toFirestoreMap(userId: String, state: EconomyState): Map<String, Any> = mapOf(
    "userId" to userId,
    "adClaimsToday" to state.adClaimsToday.coerceIn(0, 100).toLong(),
    "adClaimEpochDay" to state.adClaimEpochDay.coerceIn(0, 100_000).toLong(),
    "pendingBonusCoins" to state.pendingBonusCoins.coerceIn(0, 100_000).toLong(),
    "goalsEpochDay" to state.goals.epochDay.coerceIn(0, 100_000).toLong(),
    "goalsEpochWeek" to state.goals.epochWeek.coerceIn(0, 20_000).toLong(),
    "dailyGoalsJson" to encodeDailyGoals(state.goals.dailyGoals),
    "weeklyGoalJson" to encodeWeeklyGoal(state.goals.weeklyGoal),
    "albumStagesJson" to encodeAlbumStages(state.album.speciesStages),
    "albumAccessories" to state.album.unlockedAccessories.sorted().take(EconomyConfig.MAX_UNLOCKED_ACCESSORIES),
    "albumThemes" to state.album.unlockedThemes.sorted().ifEmpty { listOf("COTTAGE_DAY") }.take(EconomyConfig.MAX_UNLOCKED_THEMES),
    "retiredPetsJson" to encodeRetiredPets(state.album.retiredPets),
    "updatedAt" to FieldValue.serverTimestamp(),
  )

  fun fromFirestoreFields(data: Map<String, Any?>?): EconomyState {
    if (data == null) return EconomyState()
    val dailyRaw = data["dailyGoalsJson"] as? String
    val weeklyRaw = data["weeklyGoalJson"] as? String
    val stagesRaw = data["albumStagesJson"] as? String
    val retiredRaw = data["retiredPetsJson"] as? String
    val accList = (data["albumAccessories"] as? List<*>)?.mapNotNull { it as? String }?.filter { it.isNotBlank() }.orEmpty()
    val themeList = (data["albumThemes"] as? List<*>)?.mapNotNull { it as? String }?.filter { it.isNotBlank() }.orEmpty()
    return EconomyState(
      adClaimsToday = ((data["adClaimsToday"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
      adClaimEpochDay = ((data["adClaimEpochDay"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
      pendingBonusCoins = ((data["pendingBonusCoins"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
      goals = GoalsState(
        epochDay = ((data["goalsEpochDay"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
        epochWeek = ((data["goalsEpochWeek"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
        dailyGoals = decodeDailyGoals(dailyRaw),
        weeklyGoal = decodeWeeklyGoal(weeklyRaw),
      ),
      album = AlbumState(
        speciesStages = decodeAlbumStages(stagesRaw),
        unlockedAccessories = accList.toSet(),
        unlockedThemes = themeList.ifEmpty { listOf("COTTAGE_DAY") }.toSet(),
        retiredPets = decodeRetiredPets(retiredRaw),
      ),
    )
  }

  fun toJsonString(state: EconomyState): String = JSONObject().apply {
    put("adClaimsToday", state.adClaimsToday)
    put("adClaimEpochDay", state.adClaimEpochDay)
    put("pendingBonusCoins", state.pendingBonusCoins)
    put("goalsEpochDay", state.goals.epochDay)
    put("goalsEpochWeek", state.goals.epochWeek)
    put("dailyGoalsJson", encodeDailyGoals(state.goals.dailyGoals))
    put("weeklyGoalJson", encodeWeeklyGoal(state.goals.weeklyGoal))
    put("albumStagesJson", encodeAlbumStages(state.album.speciesStages))
    put("albumAccessories", JSONArray(state.album.unlockedAccessories.sorted()))
    put("albumThemes", JSONArray(state.album.unlockedThemes.sorted()))
    put("retiredPetsJson", encodeRetiredPets(state.album.retiredPets))
  }.toString()

  fun fromJsonString(raw: String?): EconomyState {
    if (raw.isNullOrBlank()) return EconomyState()
    return try {
      val obj = JSONObject(raw)
      val accArr = obj.optJSONArray("albumAccessories")
      val acc = if (accArr != null) {
        List(accArr.length()) { accArr.optString(it) }.filter { it.isNotBlank() }.toSet()
      } else emptySet()
      val themeArr = obj.optJSONArray("albumThemes")
      val themes = if (themeArr != null) {
        List(themeArr.length()) { themeArr.optString(it) }.filter { it.isNotBlank() }.toSet()
      } else setOf("COTTAGE_DAY")
      EconomyState(
        adClaimsToday = obj.optInt("adClaimsToday", 0).coerceAtLeast(0),
        adClaimEpochDay = obj.optInt("adClaimEpochDay", 0).coerceAtLeast(0),
        pendingBonusCoins = obj.optInt("pendingBonusCoins", 0).coerceAtLeast(0),
        goals = GoalsState(
          epochDay = obj.optInt("goalsEpochDay", 0).coerceAtLeast(0),
          epochWeek = obj.optInt("goalsEpochWeek", 0).coerceAtLeast(0),
          dailyGoals = decodeDailyGoals(obj.optString("dailyGoalsJson")),
          weeklyGoal = decodeWeeklyGoal(obj.optString("weeklyGoalJson")),
        ),
        album = AlbumState(
          speciesStages = decodeAlbumStages(obj.optString("albumStagesJson")),
          unlockedAccessories = acc,
          unlockedThemes = themes.ifEmpty { setOf("COTTAGE_DAY") },
          retiredPets = decodeRetiredPets(obj.optString("retiredPetsJson")),
        ),
      )
    } catch (_: Exception) {
      EconomyState()
    }
  }
}
