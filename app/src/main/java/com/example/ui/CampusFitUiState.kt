package com.example.ui

import com.example.data.ActivityEntry
import com.example.data.ActivityType
import com.example.data.CampusFitData
import com.example.data.DEFAULT_DAILY_GOAL_MINUTES
import com.example.data.LocalDateKeys
import com.example.data.WaterEntry
import kotlin.math.roundToInt

enum class AppTab {
  TODAY,
  WEEK,
}

data class DaySummary(
  val dateKey: String,
  val shortWeekday: String,
  val dayNumber: String,
  val fullDateLabel: String,
  val isToday: Boolean,
  val activeMinutes: Int,
  val waterMl: Int,
  val entries: List<ActivityEntry>,
)

data class CampusFitUiState(
  val selectedTab: AppTab = AppTab.TODAY,
  val todayKey: String = LocalDateKeys.todayKey(),
  val todayHeaderLabel: String = LocalDateKeys.formatTodayHeader(LocalDateKeys.todayKey()),
  val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
  val todayEntries: List<ActivityEntry> = emptyList(),
  val todayActiveMinutes: Int = 0,
  val todayWaterMl: Int = 0,
  val todayWaterCount: Int = 0,
  val weekDays: List<DaySummary> = emptyList(),
  val selectedWeekDateKey: String = LocalDateKeys.todayKey(),
  val weeklyTotalMinutes: Int = 0,
  val weeklyTotalWaterMl: Int = 0,
  val showLogSheet: Boolean = false,
  val showGoalDialog: Boolean = false,
  val showClearDialog: Boolean = false,
) {
  /** Ring progress is capped at 100% even when actual minutes exceed the goal. */
  val todayRingProgress: Float
    get() = if (dailyGoalMinutes <= 0) 0f
    else (todayActiveMinutes.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)

  /** Actual percentage of goal reached (may exceed 100%). */
  val todayGoalPercent: Int
    get() = if (dailyGoalMinutes <= 0) 0
    else ((todayActiveMinutes.toFloat() / dailyGoalMinutes.toFloat()) * 100f).roundToInt()

  val isGoalReached: Boolean
    get() = todayActiveMinutes >= dailyGoalMinutes

  val remainingMinutes: Int
    get() = (dailyGoalMinutes - todayActiveMinutes).coerceAtLeast(0)

  val canUndoWaterToday: Boolean
    get() = todayWaterCount > 0

  val selectedDaySummary: DaySummary
    get() = weekDays.firstOrNull { it.dateKey == selectedWeekDateKey }
      ?: weekDays.lastOrNull()
      ?: DaySummary(
        dateKey = todayKey,
        shortWeekday = LocalDateKeys.formatShortWeekday(todayKey),
        dayNumber = LocalDateKeys.formatDayNumber(todayKey),
        fullDateLabel = todayHeaderLabel,
        isToday = true,
        activeMinutes = todayActiveMinutes,
        waterMl = todayWaterMl,
        entries = todayEntries,
      )

  val isWeekEmpty: Boolean
    get() = weeklyTotalMinutes == 0 && weeklyTotalWaterMl == 0

  companion object {
    fun fromData(
      data: CampusFitData,
      todayKey: String,
      selectedTab: AppTab,
      selectedWeekDateKey: String,
      showLogSheet: Boolean = false,
      showGoalDialog: Boolean = false,
      showClearDialog: Boolean = false,
    ): CampusFitUiState {
      val activitiesByDate = data.activityEntries.groupBy { it.dateKey }
      val waterByDate = data.waterEntries.groupBy { it.dateKey }

      val todayEntries = activitiesByDate[todayKey]
        .orEmpty()
        .sortedByDescending { it.createdAtMillis }
      val todayWaterEntries = waterByDate[todayKey].orEmpty()
      val todayActiveMinutes = todayEntries.sumOf { it.minutes }
      val todayWaterMl = todayWaterEntries.sumOf { it.amountMl }

      val weekKeys = LocalDateKeys.lastSevenDayKeys(todayKey)
      val weekDays = weekKeys.map { dayKey ->
        val dayEntries = activitiesByDate[dayKey]
          .orEmpty()
          .sortedByDescending { it.createdAtMillis }
        val dayWaterMl = waterByDate[dayKey].orEmpty().sumOf { it.amountMl }
        DaySummary(
          dateKey = dayKey,
          shortWeekday = LocalDateKeys.formatShortWeekday(dayKey),
          dayNumber = LocalDateKeys.formatDayNumber(dayKey),
          fullDateLabel = LocalDateKeys.formatFullDate(dayKey),
          isToday = dayKey == todayKey,
          activeMinutes = dayEntries.sumOf { it.minutes },
          waterMl = dayWaterMl,
          entries = dayEntries,
        )
      }

      val resolvedSelectedWeekKey = if (selectedWeekDateKey in weekKeys) {
        selectedWeekDateKey
      } else {
        todayKey
      }

      return CampusFitUiState(
        selectedTab = selectedTab,
        todayKey = todayKey,
        todayHeaderLabel = LocalDateKeys.formatTodayHeader(todayKey),
        dailyGoalMinutes = data.dailyGoalMinutes,
        todayEntries = todayEntries,
        todayActiveMinutes = todayActiveMinutes,
        todayWaterMl = todayWaterMl,
        todayWaterCount = todayWaterEntries.size,
        weekDays = weekDays,
        selectedWeekDateKey = resolvedSelectedWeekKey,
        weeklyTotalMinutes = weekDays.sumOf { it.activeMinutes },
        weeklyTotalWaterMl = weekDays.sumOf { it.waterMl },
        showLogSheet = showLogSheet,
        showGoalDialog = showGoalDialog,
        showClearDialog = showClearDialog,
      )
    }
  }
}

sealed interface CampusFitEvent {
  data class ActivityDeleted(val entry: ActivityEntry) : CampusFitEvent
  data object AllDataCleared : CampusFitEvent
}
