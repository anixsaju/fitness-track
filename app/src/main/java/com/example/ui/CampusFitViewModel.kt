package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.ActivityEntry
import com.example.data.ActivityType
import com.example.data.CampusFitData
import com.example.data.CampusFitRepository
import com.example.data.LocalDateKeys
import com.example.data.MAX_MINUTES
import com.example.data.MIN_MINUTES
import com.example.data.WATER_STEP_ML
import com.example.data.WaterEntry
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CampusFitViewModel(
  private val repository: CampusFitRepository,
  private val todayProvider: () -> String = { LocalDateKeys.todayKey() },
  private val nowMillisProvider: () -> Long = { System.currentTimeMillis() },
) : ViewModel() {

  private var storedData: CampusFitData = repository.load()
  private var currentTodayKey: String = todayProvider()
  private var currentTab: AppTab = AppTab.TODAY
  private var currentSelectedWeekDateKey: String = currentTodayKey
  private var showLogSheet: Boolean = false
  private var showGoalDialog: Boolean = false
  private var showClearDialog: Boolean = false

  private val _uiState = MutableStateFlow(buildUiState())
  val uiState: StateFlow<CampusFitUiState> = _uiState.asStateFlow()

  fun selectTab(tab: AppTab) {
    refreshDateIfNeeded()
    if (currentTab != tab) {
      currentTab = tab
      emitState()
    }
  }

  fun selectWeekDay(dateKey: String) {
    refreshDateIfNeeded()
    val validKeys = LocalDateKeys.lastSevenDayKeys(currentTodayKey)
    if (dateKey in validKeys && currentSelectedWeekDateKey != dateKey) {
      currentSelectedWeekDateKey = dateKey
      emitState()
    }
  }

  fun openLogSheet() {
    refreshDateIfNeeded()
    showLogSheet = true
    emitState()
  }

  fun closeLogSheet() {
    showLogSheet = false
    emitState()
  }

  fun openGoalDialog() {
    showGoalDialog = true
    emitState()
  }

  fun closeGoalDialog() {
    showGoalDialog = false
    emitState()
  }

  fun openClearDialog() {
    showClearDialog = true
    emitState()
  }

  fun closeClearDialog() {
    showClearDialog = false
    emitState()
  }

  /**
   * Adds a new activity for today and closes the sheet. Returns true when saved.
   */
  fun logActivity(type: ActivityType, minutes: Int): Boolean {
    if (minutes !in MIN_MINUTES..MAX_MINUTES) return false
    refreshDateIfNeeded()
    val newEntry = ActivityEntry(
      id = UUID.randomUUID().toString(),
      dateKey = currentTodayKey,
      type = type,
      minutes = minutes,
      createdAtMillis = nowMillisProvider(),
    )
    storedData = storedData.copy(
      activityEntries = storedData.activityEntries + newEntry,
    )
    repository.save(storedData)
    showLogSheet = false
    emitState()
    return true
  }

  /**
   * Deletes an activity entry by ID and returns the removed entry so the UI can offer Undo.
   */
  fun deleteActivity(entryId: String): ActivityEntry? {
    val target = storedData.activityEntries.firstOrNull { it.id == entryId } ?: return null
    storedData = storedData.copy(
      activityEntries = storedData.activityEntries.filterNot { it.id == entryId },
    )
    repository.save(storedData)
    emitState()
    return target
  }

  /**
   * Restores a previously deleted activity entry (used by Snackbar Undo).
   */
  fun restoreActivity(entry: ActivityEntry) {
    if (storedData.activityEntries.any { it.id == entry.id }) return
    storedData = storedData.copy(
      activityEntries = storedData.activityEntries + entry,
    )
    repository.save(storedData)
    emitState()
  }

  /**
   * Adds a 250 mL water entry for today.
   */
  fun addWater250() {
    refreshDateIfNeeded()
    val entry = WaterEntry(
      id = UUID.randomUUID().toString(),
      dateKey = currentTodayKey,
      amountMl = WATER_STEP_ML,
      createdAtMillis = nowMillisProvider(),
    )
    storedData = storedData.copy(
      waterEntries = storedData.waterEntries + entry,
    )
    repository.save(storedData)
    emitState()
  }

  /**
   * Removes the most recent water entry logged today.
   * Returns true if a drink was removed.
   */
  fun undoLastWaterToday(): Boolean {
    refreshDateIfNeeded()
    val removedIndex = storedData.waterEntries
      .withIndex()
      .filter { it.value.dateKey == currentTodayKey }
      .maxWithOrNull(compareBy({ it.value.createdAtMillis }, { it.index }))
      ?.index ?: return false
    val updated = storedData.waterEntries.toMutableList().apply { removeAt(removedIndex) }
    storedData = storedData.copy(waterEntries = updated)
    repository.save(storedData)
    emitState()
    return true
  }

  fun updateDailyGoal(minutes: Int): Boolean {
    if (minutes !in MIN_MINUTES..MAX_MINUTES) return false
    storedData = storedData.copy(dailyGoalMinutes = minutes)
    repository.save(storedData)
    showGoalDialog = false
    emitState()
    return true
  }

  fun clearAllData() {
    storedData = repository.clear()
    currentTodayKey = todayProvider()
    currentSelectedWeekDateKey = currentTodayKey
    showClearDialog = false
    emitState()
  }

  /**
   * Checks if the local calendar day has rolled over (e.g., at midnight or on app resume).
   * If the date changed, updates [currentTodayKey] and keeps the Week selection valid.
   */
  fun refreshDate() {
    if (refreshDateIfNeeded()) {
      emitState()
    }
  }

  private fun refreshDateIfNeeded(): Boolean {
    val latestToday = todayProvider()
    if (latestToday == currentTodayKey) return false
    val previousToday = currentTodayKey
    currentTodayKey = latestToday
    val validKeys = LocalDateKeys.lastSevenDayKeys(latestToday)
    if (currentSelectedWeekDateKey == previousToday || currentSelectedWeekDateKey !in validKeys) {
      currentSelectedWeekDateKey = latestToday
    }
    return true
  }

  private fun emitState() {
    _uiState.value = buildUiState()
  }

  private fun buildUiState(): CampusFitUiState = CampusFitUiState.fromData(
    data = storedData,
    todayKey = currentTodayKey,
    selectedTab = currentTab,
    selectedWeekDateKey = currentSelectedWeekDateKey,
    showLogSheet = showLogSheet,
    showGoalDialog = showGoalDialog,
    showClearDialog = showClearDialog,
  )

  companion object {
    fun factory(repository: CampusFitRepository): ViewModelProvider.Factory {
      return object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return CampusFitViewModel(repository = repository) as T
        }
      }
    }
  }
}
