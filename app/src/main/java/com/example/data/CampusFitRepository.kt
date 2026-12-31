package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class CampusFitRepository(
  private val prefs: SharedPreferences,
) {
  fun load(): CampusFitData {
    val rawJson = prefs.getString(KEY_STATE_JSON, null) ?: return CampusFitData()
    return deserialize(rawJson)
  }

  fun save(data: CampusFitData) {
    val json = serialize(data)
    prefs.edit().putString(KEY_STATE_JSON, json).apply()
  }

  fun clear(): CampusFitData {
    val empty = CampusFitData()
    prefs.edit().remove(KEY_STATE_JSON).apply()
    return empty
  }

  internal fun serialize(data: CampusFitData): String {
    val root = JSONObject()
    root.put(FIELD_DAILY_GOAL, data.dailyGoalMinutes.coerceIn(MIN_MINUTES, MAX_MINUTES))

    val activitiesArray = JSONArray()
    data.activityEntries.forEach { entry ->
      val obj = JSONObject().apply {
        put(FIELD_ID, entry.id)
        put(FIELD_DATE, entry.dateKey)
        put(FIELD_TYPE, entry.type.storageKey)
        put(FIELD_MINUTES, entry.minutes)
        put(FIELD_CREATED_AT, entry.createdAtMillis)
      }
      activitiesArray.put(obj)
    }
    root.put(FIELD_ACTIVITIES, activitiesArray)

    val waterArray = JSONArray()
    data.waterEntries.forEach { entry ->
      val obj = JSONObject().apply {
        put(FIELD_ID, entry.id)
        put(FIELD_DATE, entry.dateKey)
        put(FIELD_AMOUNT_ML, entry.amountMl)
        put(FIELD_CREATED_AT, entry.createdAtMillis)
      }
      waterArray.put(obj)
    }
    root.put(FIELD_WATER, waterArray)

    return root.toString()
  }

  internal fun deserialize(rawJson: String): CampusFitData {
    return try {
      val root = JSONObject(rawJson)
      val rawGoal = root.optInt(FIELD_DAILY_GOAL, DEFAULT_DAILY_GOAL_MINUTES)
      val goal = if (rawGoal in MIN_MINUTES..MAX_MINUTES) rawGoal else DEFAULT_DAILY_GOAL_MINUTES

      val activities = mutableListOf<ActivityEntry>()
      val activitiesArray = root.optJSONArray(FIELD_ACTIVITIES) ?: JSONArray()
      for (index in 0 until activitiesArray.length()) {
        val obj = activitiesArray.optJSONObject(index) ?: continue
        val id = obj.optString(FIELD_ID).takeIf { it.isNotBlank() } ?: continue
        val date = obj.optString(FIELD_DATE).takeIf { LocalDateKeys.isValidDateKey(it) } ?: continue
        val type = ActivityType.fromStorageKey(obj.optString(FIELD_TYPE)) ?: continue
        val minutes = obj.optInt(FIELD_MINUTES, -1)
        if (minutes !in MIN_MINUTES..MAX_MINUTES) continue
        val createdAt = obj.optLong(FIELD_CREATED_AT, 0L)
        activities.add(
          ActivityEntry(
            id = id,
            dateKey = date,
            type = type,
            minutes = minutes,
            createdAtMillis = createdAt,
          )
        )
      }

      val water = mutableListOf<WaterEntry>()
      val waterArray = root.optJSONArray(FIELD_WATER) ?: JSONArray()
      for (index in 0 until waterArray.length()) {
        val obj = waterArray.optJSONObject(index) ?: continue
        val id = obj.optString(FIELD_ID).takeIf { it.isNotBlank() } ?: continue
        val date = obj.optString(FIELD_DATE).takeIf { LocalDateKeys.isValidDateKey(it) } ?: continue
        val amountMl = obj.optInt(FIELD_AMOUNT_ML, -1)
        if (amountMl <= 0) continue
        val createdAt = obj.optLong(FIELD_CREATED_AT, 0L)
        water.add(
          WaterEntry(
            id = id,
            dateKey = date,
            amountMl = amountMl,
            createdAtMillis = createdAt,
          )
        )
      }

      CampusFitData(
        dailyGoalMinutes = goal,
        activityEntries = activities,
        waterEntries = water,
      )
    } catch (_: JSONException) {
      CampusFitData()
    }
  }

  companion object {
    const val PREFS_NAME = "campusfit_prefs"
    const val KEY_STATE_JSON = "campusfit_state_json"

    private const val FIELD_DAILY_GOAL = "dailyGoalMinutes"
    private const val FIELD_ACTIVITIES = "activities"
    private const val FIELD_WATER = "water"
    private const val FIELD_ID = "id"
    private const val FIELD_DATE = "date"
    private const val FIELD_TYPE = "type"
    private const val FIELD_MINUTES = "minutes"
    private const val FIELD_AMOUNT_ML = "amountMl"
    private const val FIELD_CREATED_AT = "createdAtMillis"

    fun create(context: Context): CampusFitRepository {
      val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      return CampusFitRepository(prefs)
    }
  }
}
