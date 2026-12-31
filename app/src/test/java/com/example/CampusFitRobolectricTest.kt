package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.ActivityType
import com.example.data.CampusFitRepository
import com.example.data.DEFAULT_DAILY_GOAL_MINUTES
import com.example.ui.CampusFitApp
import com.example.ui.CampusFitViewModel
import com.example.ui.theme.CampusFitTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class CampusFitRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var context: Context
  private lateinit var repository: CampusFitRepository

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    val prefs = context.getSharedPreferences(CampusFitRepository.PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().clear().commit()
    repository = CampusFitRepository(prefs)
  }

  @Test
  fun `walking 12 plus badminton 18 reaches 30 and deleting walk leaves 18`() {
    var fakeToday = "2026-12-31"
    var fakeNow = 1_000L
    val vm = CampusFitViewModel(
      repository = repository,
      todayProvider = { fakeToday },
      nowMillisProvider = { fakeNow++ },
    )

    assertEquals(0, vm.uiState.value.todayActiveMinutes)
    assertEquals(DEFAULT_DAILY_GOAL_MINUTES, vm.uiState.value.dailyGoalMinutes)

    assertTrue(vm.logActivity(ActivityType.WALKING, 12))
    assertEquals(12, vm.uiState.value.todayActiveMinutes)

    assertTrue(vm.logActivity(ActivityType.BADMINTON, 18))
    assertEquals(30, vm.uiState.value.todayActiveMinutes)
    assertEquals(100, vm.uiState.value.todayGoalPercent)
    assertEquals(1f, vm.uiState.value.todayRingProgress, 0.0001f)
    assertTrue(vm.uiState.value.isGoalReached)

    // Above goal shows actual total/percent while capping ring at 100%
    assertTrue(vm.logActivity(ActivityType.GYM, 15))
    assertEquals(45, vm.uiState.value.todayActiveMinutes)
    assertEquals(150, vm.uiState.value.todayGoalPercent)
    assertEquals(1f, vm.uiState.value.todayRingProgress, 0.0001f)

    val gymEntry = vm.uiState.value.todayEntries.first { it.type == ActivityType.GYM }
    vm.deleteActivity(gymEntry.id)
    assertEquals(30, vm.uiState.value.todayActiveMinutes)

    val walkEntry = vm.uiState.value.todayEntries.first { it.type == ActivityType.WALKING }
    val deletedWalk = vm.deleteActivity(walkEntry.id)!!
    assertEquals(18, vm.uiState.value.todayActiveMinutes)
    assertEquals(1, vm.uiState.value.todayEntries.size)
    assertEquals(ActivityType.BADMINTON, vm.uiState.value.todayEntries.first().type)

    // Undo restores the deleted walk entry
    vm.restoreActivity(deletedWalk)
    assertEquals(30, vm.uiState.value.todayActiveMinutes)
  }

  @Test
  fun `two water taps then undo leaves 250 mL`() {
    var fakeNow = 5_000L
    val vm = CampusFitViewModel(
      repository = repository,
      todayProvider = { "2026-12-31" },
      nowMillisProvider = { fakeNow++ },
    )

    assertEquals(0, vm.uiState.value.todayWaterMl)
    assertFalse(vm.uiState.value.canUndoWaterToday)
    assertFalse(vm.undoLastWaterToday())

    vm.addWater250()
    vm.addWater250()
    assertEquals(500, vm.uiState.value.todayWaterMl)
    assertEquals(2, vm.uiState.value.todayWaterCount)

    assertTrue(vm.undoLastWaterToday())
    assertEquals(250, vm.uiState.value.todayWaterMl)
    assertEquals(1, vm.uiState.value.todayWaterCount)

    assertTrue(vm.undoLastWaterToday())
    assertEquals(0, vm.uiState.value.todayWaterMl)
    assertFalse(vm.uiState.value.canUndoWaterToday)
  }

  @Test
  fun `data persists across relaunch and refreshes cleanly at midnight`() {
    var currentDate = "2026-12-31"
    var fakeNow = 10_000L
    val vm1 = CampusFitViewModel(
      repository = repository,
      todayProvider = { currentDate },
      nowMillisProvider = { fakeNow++ },
    )
    vm1.updateDailyGoal(45)
    vm1.logActivity(ActivityType.WALKING, 12)
    vm1.addWater250()

    // Simulate app relaunch with a brand new ViewModel instance
    val vm2 = CampusFitViewModel(
      repository = repository,
      todayProvider = { currentDate },
      nowMillisProvider = { fakeNow++ },
    )
    assertEquals(45, vm2.uiState.value.dailyGoalMinutes)
    assertEquals(12, vm2.uiState.value.todayActiveMinutes)
    assertEquals(250, vm2.uiState.value.todayWaterMl)

    // Simulate midnight rollover to 2027-01-01
    currentDate = "2027-01-01"
    vm2.refreshDate()
    assertEquals("2027-01-01", vm2.uiState.value.todayKey)
    assertEquals(0, vm2.uiState.value.todayActiveMinutes)
    assertEquals(0, vm2.uiState.value.todayWaterMl)
    // Yesterday's entries still count in the 7-day rolling week
    assertEquals(12, vm2.uiState.value.weeklyTotalMinutes)
    assertEquals(250, vm2.uiState.value.weeklyTotalWaterMl)
    assertEquals(7, vm2.uiState.value.weekDays.size)
  }

  @Test
  fun `corrupted json falls back safely to empty state`() {
    val prefs = context.getSharedPreferences(CampusFitRepository.PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putString(CampusFitRepository.KEY_STATE_JSON, "{not valid json!!!").commit()

    val loaded = repository.load()
    assertEquals(DEFAULT_DAILY_GOAL_MINUTES, loaded.dailyGoalMinutes)
    assertTrue(loaded.activityEntries.isEmpty())
    assertTrue(loaded.waterEntries.isEmpty())
  }

  @Test
  fun `compose ui flow covers activity logging deletion water undo validation week and clear all`() {
    var fakeNow = 20_000L
    val viewModel = CampusFitViewModel(
      repository = repository,
      todayProvider = { "2026-12-31" },
      nowMillisProvider = { fakeNow++ },
    )

    composeTestRule.setContent {
      CampusFitTheme {
        CampusFitApp(viewModel = viewModel)
      }
    }
    composeTestRule.waitForIdle()

    // Starts empty with Undo disabled
    composeTestRule.onNodeWithTag("today_screen_list")
      .performScrollToNode(hasTestTag("today_active_minutes_value"))
    composeTestRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("0")
    composeTestRule.onNodeWithTag("today_screen_list")
      .performScrollToNode(hasTestTag("water_add_button"))
    composeTestRule.onNodeWithTag("water_total_ml_value").assertTextEquals("0")
    composeTestRule.onNodeWithTag("water_undo_button").assertIsNotEnabled()

    // Open sheet and reject invalid input inline
    composeTestRule.onNodeWithTag("today_screen_list")
      .performScrollToNode(hasTestTag("log_activity_button"))
    composeTestRule.onNodeWithTag("log_activity_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("minutes_input").performTextInput("0")
    composeTestRule.onNodeWithTag("save_activity_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("minutes_error_text", useUnmergedTree = true).assertExists()
    composeTestRule.onNodeWithTag("minutes_error_text", useUnmergedTree = true).assertIsDisplayed()

    // Log 12 minutes walking
    composeTestRule.onNodeWithTag("activity_type_walking").performClick()
    composeTestRule.onNodeWithTag("minutes_input").performTextClearance()
    composeTestRule.onNodeWithTag("minutes_input").performTextInput("12")
    composeTestRule.onNodeWithTag("save_activity_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_screen_list")
      .performScrollToNode(hasTestTag("today_active_minutes_value"))
    composeTestRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("12")

    // Log 18 minutes badminton -> reaches 30
    composeTestRule.onNodeWithTag("today_screen_list")
      .performScrollToNode(hasTestTag("log_activity_button"))
    composeTestRule.onNodeWithTag("log_activity_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("activity_type_badminton").performClick()
    composeTestRule.onNodeWithTag("minutes_input").performTextInput("18")
    composeTestRule.onNodeWithTag("save_activity_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_screen_list")
      .performScrollToNode(hasTestTag("today_active_minutes_value"))
    composeTestRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("30")

    // Delete the walking entry -> leaves 18
    composeTestRule.onNodeWithTag("today_screen_list")
      .performScrollToNode(hasTestTag("delete_entry_walking"))
    composeTestRule.onNodeWithTag("delete_entry_walking").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("today_screen_list")
      .performScrollToNode(hasTestTag("today_active_minutes_value"))
    composeTestRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("18")

    // Two water taps then Undo -> leaves 250 mL
    composeTestRule.onNodeWithTag("today_screen_list")
      .performScrollToNode(hasTestTag("water_add_button"))
    composeTestRule.onNodeWithTag("water_add_button").performClick()
    composeTestRule.onNodeWithTag("water_add_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("water_total_ml_value").assertTextEquals("500")
    composeTestRule.onNodeWithTag("water_undo_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("water_total_ml_value").assertTextEquals("250")

    // Switch to Week tab and verify weekly total
    composeTestRule.onNodeWithTag("nav_tab_week").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("week_total_minutes_value").assertTextEquals("18")
    composeTestRule.onNodeWithTag("week_screen_list")
      .performScrollToNode(hasTestTag("selected_day_water"))
    composeTestRule.onNodeWithTag("selected_day_water").assertTextEquals("250 mL water")

    // Confirmed clear-all resets state to 0
    composeTestRule.onNodeWithTag("clear_all_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("clear_confirm_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("week_screen_list")
      .performScrollToNode(hasTestTag("week_total_minutes_value"))
    composeTestRule.onNodeWithTag("week_total_minutes_value").assertTextEquals("0")
    composeTestRule.onNodeWithTag("week_screen_list")
      .performScrollToNode(hasTestTag("week_empty_banner"))
    composeTestRule.onNodeWithTag("week_empty_banner").assertIsDisplayed()
  }
}
