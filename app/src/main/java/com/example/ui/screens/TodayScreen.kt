package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.ui.CampusFitUiState
import com.example.ui.components.ActivityEntryRow
import com.example.ui.components.ActivityProgressRing
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.DeepGreenMuted
import com.example.ui.theme.DeepGreenSubtle
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeSoftTint
import com.example.ui.theme.OffWhiteBackground
import com.example.ui.theme.SoftSageSurface

@Composable
fun TodayScreen(
  uiState: CampusFitUiState,
  onLogActivityClick: () -> Unit,
  onEditGoalClick: () -> Unit,
  onAddWaterClick: () -> Unit,
  onUndoWaterClick: () -> Unit,
  onDeleteEntry: (ActivityEntry) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .testTag("today_screen_list"),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Date header
      item(key = "today_header") {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.today_eyebrow),
            style = MaterialTheme.typography.labelLarge,
            color = DeepGreenSubtle,
          )
          Text(
            text = uiState.todayHeaderLabel,
            style = MaterialTheme.typography.headlineLarge,
            color = DeepGreen,
            modifier = Modifier.testTag("today_date_label"),
          )
        }
      }

      // Hero progress ring card
      item(key = "hero_ring_card") {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          color = CardWhite,
          border = BorderStroke(1.dp, HairlineBorder),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            ActivityProgressRing(
              activeMinutes = uiState.todayActiveMinutes,
              goalMinutes = uiState.dailyGoalMinutes,
              ringProgress = uiState.todayRingProgress,
              actualPercent = uiState.todayGoalPercent,
            )

            // Status pills row: percentage / goal reached + remaining
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (uiState.isGoalReached) LimeAccent else SoftSageSurface,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  if (uiState.isGoalReached) {
                    Icon(
                      imageVector = Icons.Rounded.CheckCircle,
                      contentDescription = null,
                      tint = DeepGreen,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                  Text(
                    text = if (uiState.isGoalReached) {
                      "${stringResource(R.string.today_goal_reached)} · ${uiState.todayGoalPercent}%"
                    } else {
                      stringResource(R.string.today_goal_percent, uiState.todayGoalPercent)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepGreen,
                    modifier = Modifier.testTag("today_percent_badge"),
                  )
                }
              }

              if (!uiState.isGoalReached) {
                Text(
                  text = stringResource(R.string.today_remaining_format, uiState.remainingMinutes),
                  style = MaterialTheme.typography.labelLarge,
                  color = DeepGreenMuted,
                )
              }
            }

            // Editable goal control (>= 48dp touch target)
            val editGoalCd = stringResource(R.string.today_edit_goal_cd, uiState.dailyGoalMinutes)
            Surface(
              onClick = onEditGoalClick,
              shape = RoundedCornerShape(14.dp),
              color = OffWhiteBackground,
              border = BorderStroke(1.dp, HairlineBorder),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .semantics { contentDescription = editGoalCd }
                .testTag("edit_goal_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = stringResource(R.string.today_goal_format, uiState.dailyGoalMinutes),
                  style = MaterialTheme.typography.labelLarge,
                  color = DeepGreen,
                )
                Icon(
                  imageVector = Icons.Outlined.Edit,
                  contentDescription = null,
                  tint = DeepGreenMuted,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }

      // Prominent Log activity CTA
      item(key = "log_activity_cta") {
        Button(
          onClick = onLogActivityClick,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag("log_activity_button"),
          shape = RoundedCornerShape(18.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = LimeAccent,
            contentColor = DeepGreen,
          ),
          border = BorderStroke(1.dp, DeepGreen.copy(alpha = 0.14f)),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.action_log_activity),
            style = MaterialTheme.typography.titleMedium,
          )
        }
      }

      // Hydration card
      item(key = "hydration_card") {
        WaterCard(
          waterMl = uiState.todayWaterMl,
          waterCount = uiState.todayWaterCount,
          canUndo = uiState.canUndoWaterToday,
          onAddWaterClick = onAddWaterClick,
          onUndoWaterClick = onUndoWaterClick,
        )
      }

      // Logged today header
      item(key = "entries_header") {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.today_entries_title),
            style = MaterialTheme.typography.titleLarge,
            color = DeepGreen,
          )
          if (uiState.todayEntries.isNotEmpty()) {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = LimeSoftTint,
            ) {
              Text(
                text = uiState.todayEntries.size.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = DeepGreen,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }
      }

      // Entries or empty state
      if (uiState.todayEntries.isEmpty()) {
        item(key = "entries_empty") {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("today_entries_empty"),
            shape = RoundedCornerShape(18.dp),
            color = SoftSageSurface,
            border = BorderStroke(1.dp, HairlineBorder),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = stringResource(R.string.today_entries_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = DeepGreen,
              )
              Text(
                text = stringResource(R.string.today_entries_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = DeepGreenMuted,
              )
            }
          }
        }
      } else {
        items(
          items = uiState.todayEntries,
          key = { it.id },
        ) { entry ->
          ActivityEntryRow(
            entry = entry,
            onDelete = { onDeleteEntry(entry) },
          )
        }
      }

      item(key = "bottom_spacer") {
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun WaterCard(
  waterMl: Int,
  waterCount: Int,
  canUndo: Boolean,
  onAddWaterClick: () -> Unit,
  onUndoWaterClick: () -> Unit,
) {
  val addWaterCd = stringResource(R.string.water_add_250_cd)
  val undoWaterCd = stringResource(R.string.water_undo_cd)

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = SoftSageSurface,
    border = BorderStroke(1.dp, HairlineBorder),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CardWhite),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.WaterDrop,
            contentDescription = null,
            tint = DeepGreen,
            modifier = Modifier.size(24.dp),
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.water_section_title),
            style = MaterialTheme.typography.labelLarge,
            color = DeepGreenMuted,
          )
          Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = waterMl.toString(),
              style = MaterialTheme.typography.displayMedium,
              color = DeepGreen,
              modifier = Modifier.testTag("water_total_ml_value"),
            )
            Text(
              text = stringResource(R.string.water_ml_unit),
              style = MaterialTheme.typography.titleMedium,
              color = DeepGreenMuted,
              modifier = Modifier.padding(bottom = 7.dp),
            )
          }
          Text(
            text = when (waterCount) {
              0 -> stringResource(R.string.water_empty_hint)
              1 -> stringResource(R.string.water_glass_singular)
              else -> stringResource(R.string.water_glass_plural, waterCount)
            },
            style = MaterialTheme.typography.bodySmall,
            color = DeepGreenSubtle,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onAddWaterClick,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .semantics { contentDescription = addWaterCd }
            .testTag("water_add_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = DeepGreen,
            contentColor = OffWhiteBackground,
          ),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = LimeAccent,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.water_add_250),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        OutlinedButton(
          onClick = onUndoWaterClick,
          enabled = canUndo,
          modifier = Modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = undoWaterCd }
            .testTag("water_undo_button"),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(
            width = 1.dp,
            color = if (canUndo) DeepGreen else HairlineBorder,
          ),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Undo,
            contentDescription = null,
            tint = if (canUndo) DeepGreen else DeepGreenSubtle,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.water_undo),
            style = MaterialTheme.typography.labelLarge,
            color = if (canUndo) DeepGreen else DeepGreenSubtle,
          )
        }
      }
    }
  }
}
