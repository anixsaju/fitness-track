package com.example.data

import androidx.annotation.StringRes
import com.example.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

const val DEFAULT_DAILY_GOAL_MINUTES = 30
const val MIN_MINUTES = 1
const val MAX_MINUTES = 1440
const val WATER_STEP_ML = 250

enum class ActivityType(
  @StringRes val labelResId: Int,
  val storageKey: String,
) {
  WALKING(R.string.activity_walking, "WALKING"),
  CYCLING(R.string.activity_cycling, "CYCLING"),
  BADMINTON(R.string.activity_badminton, "BADMINTON"),
  GYM(R.string.activity_gym, "GYM"),
  OTHER(R.string.activity_other, "OTHER");

  companion object {
    fun fromStorageKey(key: String?): ActivityType? =
      entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) }
  }
}

data class ActivityEntry(
  val id: String,
  val dateKey: String,
  val type: ActivityType,
  val minutes: Int,
  val createdAtMillis: Long,
)

data class WaterEntry(
  val id: String,
  val dateKey: String,
  val amountMl: Int = WATER_STEP_ML,
  val createdAtMillis: Long,
)

data class CampusFitData(
  val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
  val activityEntries: List<ActivityEntry> = emptyList(),
  val waterEntries: List<WaterEntry> = emptyList(),
)

sealed interface MinutesValidationResult {
  data class Valid(val minutes: Int) : MinutesValidationResult
  data class Invalid(@StringRes val errorResId: Int) : MinutesValidationResult
}

object MinutesValidator {
  fun validate(rawInput: String): MinutesValidationResult {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) {
      return MinutesValidationResult.Invalid(R.string.error_minutes_required)
    }
    if (!trimmed.all { it in '0'..'9' }) {
      return MinutesValidationResult.Invalid(R.string.error_minutes_whole)
    }
    val parsed = trimmed.toIntOrNull()
      ?: return MinutesValidationResult.Invalid(R.string.error_minutes_range)
    if (parsed < MIN_MINUTES || parsed > MAX_MINUTES) {
      return MinutesValidationResult.Invalid(R.string.error_minutes_range)
    }
    return MinutesValidationResult.Valid(parsed)
  }
}

/**
 * Local calendar day helper built on [Calendar] so it works cleanly down to API 24
 * without requiring core library desugaring.
 */
object LocalDateKeys {
  private const val KEY_PATTERN = "yyyy-MM-dd"

  fun todayKey(
    nowMillis: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val calendar = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
    return formatKey(calendar)
  }

  /**
   * Returns the last 7 local calendar day keys ending with [todayKey],
   * ordered oldest to newest.
   */
  fun lastSevenDayKeys(
    todayKey: String,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): List<String> {
    val end = parseToCalendar(todayKey, timeZone) ?: Calendar.getInstance(timeZone)
    val result = ArrayList<String>(7)
    for (offset in 6 downTo 0) {
      val day = (end.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -offset) }
      result.add(formatKey(day))
    }
    return result
  }

  /**
   * Milliseconds until just after the next local midnight (plus a small 250ms buffer
   * so the clock is reliably on the new calendar day when the delay wakes up).
   */
  fun millisUntilNextMidnight(
    nowMillis: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): Long {
    val nextMidnight = Calendar.getInstance(timeZone).apply {
      timeInMillis = nowMillis
      add(Calendar.DAY_OF_MONTH, 1)
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    return (nextMidnight.timeInMillis - nowMillis + 250L).coerceAtLeast(1_000L)
  }

  fun formatTodayHeader(
    dateKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String = formatDisplay(dateKey, "EEEE, MMM d", locale, timeZone)

  fun formatShortWeekday(
    dateKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String = formatDisplay(dateKey, "EEE", locale, timeZone)

  fun formatDayNumber(
    dateKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String = formatDisplay(dateKey, "d", locale, timeZone)

  fun formatFullDate(
    dateKey: String,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String = formatDisplay(dateKey, "EEEE, MMM d", locale, timeZone)

  fun formatTime(
    epochMillis: Long,
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.getDefault(),
  ): String {
    val formatter = SimpleDateFormat("h:mm a", locale).apply { this.timeZone = timeZone }
    return formatter.format(Calendar.getInstance(timeZone).apply { timeInMillis = epochMillis }.time)
  }

  private fun formatDisplay(
    dateKey: String,
    pattern: String,
    locale: Locale,
    timeZone: TimeZone,
  ): String {
    val calendar = parseToCalendar(dateKey, timeZone) ?: return dateKey
    val formatter = SimpleDateFormat(pattern, locale).apply { this.timeZone = timeZone }
    return formatter.format(calendar.time)
  }

  private fun formatKey(calendar: Calendar): String {
    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH) + 1
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
  }

  private fun parseToCalendar(dateKey: String, timeZone: TimeZone): Calendar? {
    val parts = dateKey.split("-")
    if (parts.size != 3) return null
    val year = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val day = parts[2].toIntOrNull() ?: return null
    if (month !in 1..12 || day !in 1..31) return null
    return Calendar.getInstance(timeZone).apply {
      isLenient = false
      clear()
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, month - 1)
      set(Calendar.DAY_OF_MONTH, day)
      set(Calendar.HOUR_OF_DAY, 12)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }.let { cal ->
      runCatching { cal.time; cal }.getOrNull()
    }
  }

  fun isValidDateKey(dateKey: String): Boolean {
    if (dateKey.length != KEY_PATTERN.length) return false
    return parseToCalendar(dateKey, TimeZone.getDefault()) != null
  }
}
