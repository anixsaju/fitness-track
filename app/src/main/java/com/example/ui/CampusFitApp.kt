package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ActivityEntry
import com.example.data.LocalDateKeys
import com.example.ui.components.ClearAllDialog
import com.example.ui.components.EditGoalDialog
import com.example.ui.components.LogActivitySheet
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WeekScreen
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.DeepGreenMuted
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.OffWhiteBackground
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusFitApp(
  viewModel: CampusFitViewModel,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()

  // Refresh the local calendar day whenever the app resumes.
  DisposableEffect(lifecycleOwner, viewModel) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshDate()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  // Schedule automatic rollover right after the next local midnight.
  LaunchedEffect(uiState.todayKey) {
    val waitMillis = LocalDateKeys.millisUntilNextMidnight()
    delay(waitMillis)
    viewModel.refreshDate()
  }

  // Allow hardware/gesture back on the Week tab to return to Today.
  BackHandler(enabled = uiState.selectedTab == AppTab.WEEK) {
    viewModel.selectTab(AppTab.TODAY)
  }

  fun handleDeleteActivity(entry: ActivityEntry) {
    val removed = viewModel.deleteActivity(entry.id) ?: return
    val typeLabel = context.getString(removed.type.labelResId)
    val message = context.getString(R.string.entry_deleted_snackbar, typeLabel, removed.minutes)
    val undoLabel = context.getString(R.string.action_undo)
    coroutineScope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      val result = snackbarHostState.showSnackbar(
        message = message,
        actionLabel = undoLabel,
        duration = SnackbarDuration.Short,
      )
      if (result == SnackbarResult.ActionPerformed) {
        viewModel.restoreActivity(removed)
      }
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 840.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = OffWhiteBackground,
      contentWindowInsets = WindowInsets.safeDrawing,
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.titleLarge,
              color = DeepGreen,
            )
          },
          actions = {
            IconButton(
              onClick = viewModel::openClearDialog,
              modifier = Modifier.testTag("clear_all_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteSweep,
                contentDescription = stringResource(R.string.action_clear_all),
                tint = DeepGreenMuted,
                modifier = Modifier.size(24.dp),
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = OffWhiteBackground,
            titleContentColor = DeepGreen,
          ),
        )
      },
      snackbarHost = {
        SnackbarHost(hostState = snackbarHostState) { data ->
          Snackbar(
            snackbarData = data,
            containerColor = DeepGreen,
            contentColor = OffWhiteBackground,
            actionColor = LimeAccent,
          )
        }
      },
      bottomBar = {
        if (!useNavigationRail) {
          ColumnBottomBar(
            selectedTab = uiState.selectedTab,
            onSelectTab = viewModel::selectTab,
          )
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useNavigationRail) {
          NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = OffWhiteBackground,
            contentColor = DeepGreen,
          ) {
            AppTab.entries.forEach { tab ->
              val isSelected = tab == uiState.selectedTab
              val label = stringResource(
                if (tab == AppTab.TODAY) R.string.nav_today else R.string.nav_week,
              )
              val icon = when (tab) {
                AppTab.TODAY -> if (isSelected) Icons.Rounded.Today else Icons.Outlined.Today
                AppTab.WEEK -> if (isSelected) Icons.Rounded.CalendarToday else Icons.Outlined.CalendarToday
              }
              NavigationRailItem(
                selected = isSelected,
                onClick = { viewModel.selectTab(tab) },
                icon = { Icon(imageVector = icon, contentDescription = null) },
                label = { Text(label) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                colors = NavigationRailItemDefaults.colors(
                  selectedIconColor = DeepGreen,
                  selectedTextColor = DeepGreen,
                  indicatorColor = LimeAccent,
                  unselectedIconColor = DeepGreenMuted,
                  unselectedTextColor = DeepGreenMuted,
                ),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          when (uiState.selectedTab) {
            AppTab.TODAY -> TodayScreen(
              uiState = uiState,
              onLogActivityClick = viewModel::openLogSheet,
              onEditGoalClick = viewModel::openGoalDialog,
              onAddWaterClick = viewModel::addWater250,
              onUndoWaterClick = viewModel::undoLastWaterToday,
              onDeleteEntry = ::handleDeleteActivity,
            )
            AppTab.WEEK -> WeekScreen(
              uiState = uiState,
              onSelectDay = viewModel::selectWeekDay,
            )
          }
        }
      }
    }
  }

  if (uiState.showLogSheet) {
    LogActivitySheet(
      onDismiss = viewModel::closeLogSheet,
      onSave = { type, minutes -> viewModel.logActivity(type, minutes) },
    )
  }

  if (uiState.showGoalDialog) {
    EditGoalDialog(
      currentGoalMinutes = uiState.dailyGoalMinutes,
      onDismiss = viewModel::closeGoalDialog,
      onSaveGoal = viewModel::updateDailyGoal,
    )
  }

  if (uiState.showClearDialog) {
    ClearAllDialog(
      onDismiss = viewModel::closeClearDialog,
      onConfirmClear = {
        viewModel.clearAllData()
        val clearedMessage = context.getString(R.string.clear_all_done)
        coroutineScope.launch {
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(clearedMessage, duration = SnackbarDuration.Short)
        }
      },
    )
  }
}

@Composable
private fun ColumnBottomBar(
  selectedTab: AppTab,
  onSelectTab: (AppTab) -> Unit,
) {
  Box {
    HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
    NavigationBar(
      containerColor = OffWhiteBackground,
      tonalElevation = 0.dp,
    ) {
      AppTab.entries.forEach { tab ->
        val isSelected = tab == selectedTab
        val label = stringResource(
          if (tab == AppTab.TODAY) R.string.nav_today else R.string.nav_week,
        )
        val icon = when (tab) {
          AppTab.TODAY -> if (isSelected) Icons.Rounded.Today else Icons.Outlined.Today
          AppTab.WEEK -> if (isSelected) Icons.Rounded.CalendarToday else Icons.Outlined.CalendarToday
        }
        NavigationBarItem(
          selected = isSelected,
          onClick = { onSelectTab(tab) },
          icon = { Icon(imageVector = icon, contentDescription = null) },
          label = {
            Text(
              text = label,
              style = MaterialTheme.typography.labelLarge,
            )
          },
          modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = DeepGreen,
            selectedTextColor = DeepGreen,
            indicatorColor = LimeAccent,
            unselectedIconColor = DeepGreenMuted,
            unselectedTextColor = DeepGreenMuted,
          ),
        )
      }
    }
  }
}
