package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.data.LocalDateKeys
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.DeepGreenMuted
import com.example.ui.theme.DeepGreenSubtle
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.SoftSageSurface

@Composable
fun ActivityEntryRow(
  entry: ActivityEntry,
  onDelete: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  val typeLabel = stringResource(entry.type.labelResId)
  val formattedTime = LocalDateKeys.formatTime(entry.createdAtMillis)

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("entry_row_${entry.id}"),
    shape = RoundedCornerShape(16.dp),
    color = CardWhite,
    border = BorderStroke(1.dp, HairlineBorder),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = if (onDelete != null) 4.dp else 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(SoftSageSurface),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = entry.type.iconVector(),
          contentDescription = null,
          tint = DeepGreen,
          modifier = Modifier.size(22.dp),
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = typeLabel,
          style = MaterialTheme.typography.titleMedium,
          color = DeepGreen,
        )
        Text(
          text = formattedTime,
          style = MaterialTheme.typography.bodySmall,
          color = DeepGreenSubtle,
        )
      }

      Text(
        text = stringResource(R.string.entry_minutes_format, entry.minutes),
        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
        color = DeepGreen,
      )

      if (onDelete != null) {
        IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag("delete_entry_${entry.type.storageKey.lowercase()}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = stringResource(R.string.entry_delete_cd, typeLabel, entry.minutes),
            tint = DeepGreenMuted,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
  }
}
