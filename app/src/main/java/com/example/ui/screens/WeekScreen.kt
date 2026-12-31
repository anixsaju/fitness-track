package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.CampusFitUiState
import com.example.ui.DaySummary
import com.example.ui.components.ActivityEntryRow
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.DeepGreenMuted
import com.example.ui.theme.DeepGreenSubtle
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeSoftTint
import com.example.ui.theme.SoftSageSurface
import com.example.ui.theme.SoftSageTrack

@Composable
fun WeekScreen(
  uiState: CampusFitUiState,
  onSelectDay: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val selectedDay = uiState.selectedDaySummary

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .testTag("week_screen_list"),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Weekly header + total
      item(key = "week_header") {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(R.string.week_eyebrow),
            style = MaterialTheme.typography.labelLarge,
            color = DeepGreenSubtle,
          )
          Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = uiState.weeklyTotalMinutes.toString(),
              style = MaterialTheme.typography.displayLarge,
              color = DeepGreen,
              modifier = Modifier.testTag("week_total_minutes_value"),
            )
            Text(
              text = stringResource(R.string.week_minutes_unit),
              style = MaterialTheme.typography.headlineMedium,
              color = DeepGreenMuted,
              modifier = Modifier.padding(bottom = 8.dp),
            )
          }
          Text(
            text = stringResource(R.string.week_water_summary, uiState.weeklyTotalWaterMl),
            style = MaterialTheme.typography.bodyMedium,
            color = DeepGreenMuted,
          )
        }
      }

      // 7-day bar chart card
      item(key = "week_chart_card") {
        WeeklyBarChartCard(
          days = uiState.weekDays,
          selectedDateKey = selectedDay.dateKey,
          goalMinutes = uiState.dailyGoalMinutes,
          onSelectDay = onSelectDay,
        )
      }

      // Empty week guidance banner
      if (uiState.isWeekEmpty) {
        item(key = "week_empty_banner") {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("week_empty_banner"),
            shape = RoundedCornerShape(18.dp),
            color = SoftSageSurface,
            border = BorderStroke(1.dp, HairlineBorder),
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = stringResource(R.string.week_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = DeepGreen,
              )
              Text(
                text = stringResource(R.string.week_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = DeepGreenMuted,
              )
            }
          }
        }
      }

      // Selected day detail header
      item(key = "selected_day_detail_card") {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("selected_day_card"),
          shape = RoundedCornerShape(22.dp),
          color = CardWhite,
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
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (selectedDay.isToday) {
                  Text(
                    text = stringResource(R.string.today_eyebrow),
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepGreenSubtle,
                  )
                }
                Text(
                  text = selectedDay.fullDateLabel,
                  style = MaterialTheme.typography.titleLarge,
                  color = DeepGreen,
                  modifier = Modifier.testTag("selected_day_title"),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = LimeSoftTint,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.DirectionsRun,
                    contentDescription = null,
                    tint = DeepGreen,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = stringResource(R.string.week_day_active_format, selectedDay.activeMinutes),
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepGreen,
                    modifier = Modifier.testTag("selected_day_minutes"),
                  )
                }
              }

              Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = SoftSageSurface,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    tint = DeepGreen,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = stringResource(R.string.week_day_water_format, selectedDay.waterMl),
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepGreen,
                    modifier = Modifier.testTag("selected_day_water"),
                  )
                }
              }
            }

            HorizontalDivider(color = HairlineBorder, thickness = 1.dp)

            if (selectedDay.entries.isEmpty()) {
              Text(
                text = stringResource(R.string.week_day_no_entries),
                style = MaterialTheme.typography.bodyMedium,
                color = DeepGreenMuted,
                modifier = Modifier.testTag("selected_day_empty_entries"),
              )
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                selectedDay.entries.forEach { entry ->
                  ActivityEntryRow(
                    entry = entry,
                    onDelete = null,
                  )
                }
              }
            }
          }
        }
      }

      item(key = "week_bottom_spacer") {
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun WeeklyBarChartCard(
  days: List<DaySummary>,
  selectedDateKey: String,
  goalMinutes: Int,
  onSelectDay: (String) -> Unit,
) {
  val maxMinutes = maxOf(
    days.maxOfOrNull { it.activeMinutes } ?: 0,
    goalMinutes,
    30,
  )
  val chartHeight = 148.dp

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = CardWhite,
    border = BorderStroke(1.dp, HairlineBorder),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.today_active_label),
          style = MaterialTheme.typography.titleMedium,
          color = DeepGreen,
        )
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = SoftSageSurface,
        ) {
          Text(
            text = stringResource(R.string.week_goal_line_label, goalMinutes),
            style = MaterialTheme.typography.labelMedium,
            color = DeepGreenMuted,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        days.forEach { day ->
          val isSelected = day.dateKey == selectedDateKey
          val selectedSuffix = if (isSelected) stringResource(R.string.week_bar_selected_suffix) else ""
          val barCd = stringResource(
            R.string.week_bar_cd,
            if (day.isToday) "${stringResource(R.string.today_eyebrow)}, ${day.fullDateLabel}" else day.fullDateLabel,
            day.activeMinutes,
            selectedSuffix,
          )
          val fraction = if (maxMinutes <= 0) 0f else (day.activeMinutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
          val barHeight = if (day.activeMinutes == 0) 6.dp else (chartHeight * fraction).coerceAtLeast(14.dp)

          val barColor = when {
            isSelected && day.activeMinutes > 0 -> LimeAccent
            day.activeMinutes >= goalMinutes -> DeepGreen
            day.activeMinutes > 0 -> DeepGreen.copy(alpha = 0.65f)
            else -> SoftSageTrack
          }

          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(14.dp))
              .background(if (isSelected) SoftSageSurface else CardWhite)
              .clickable(
                role = Role.Button,
                onClick = { onSelectDay(day.dateKey) },
              )
              .heightIn(min = 48.dp)
              .padding(vertical = 8.dp, horizontal = 2.dp)
              .semantics {
                contentDescription = barCd
                selected = isSelected
              }
              .testTag("week_bar_${day.dateKey}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
          ) {
            Text(
              text = day.activeMinutes.toString(),
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected || day.activeMinutes > 0) FontWeight.Bold else FontWeight.Medium,
                fontFeatureSettings = "tnum",
              ),
              color = if (day.activeMinutes > 0 || isSelected) DeepGreen else DeepGreenSubtle,
              maxLines = 1,
              textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight),
              contentAlignment = Alignment.BottomCenter,
            ) {
              if (isSelected && day.activeMinutes > 0) {
                Surface(
                  modifier = Modifier
                    .width(24.dp)
                    .height(barHeight),
                  shape = RoundedCornerShape(8.dp),
                  color = LimeAccent,
                  border = BorderStroke(1.5.dp, DeepGreen),
                ) {}
              } else {
                Box(
                  modifier = Modifier
                    .width(24.dp)
                    .height(barHeight)
                    .clip(RoundedCornerShape(8.dp))
                    .background(barColor),
                )
              }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
              text = day.shortWeekday.take(3),
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected || day.isToday) FontWeight.Bold else FontWeight.Medium,
              ),
              color = if (isSelected || day.isToday) DeepGreen else DeepGreenMuted,
              maxLines = 1,
            )
            Text(
              text = day.dayNumber,
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected || day.isToday) FontWeight.Bold else FontWeight.Normal,
                fontFeatureSettings = "tnum",
              ),
              color = if (isSelected || day.isToday) DeepGreen else DeepGreenSubtle,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}
