package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityType
import com.example.data.MinutesValidationResult
import com.example.data.MinutesValidator
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.DeepGreenMuted
import com.example.ui.theme.DeepGreenSubtle
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.OffWhiteBackground

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogActivitySheet(
  onDismiss: () -> Unit,
  onSave: (ActivityType, Int) -> Boolean,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedType by remember { mutableStateOf(ActivityType.WALKING) }
  var minutesText by remember { mutableStateOf("") }
  var errorResId by remember { mutableStateOf<Int?>(null) }
  var hasSubmitted by remember { mutableStateOf(false) }

  fun submit() {
    if (hasSubmitted) return
    when (val result = MinutesValidator.validate(minutesText)) {
      is MinutesValidationResult.Invalid -> {
        errorResId = result.errorResId
      }
      is MinutesValidationResult.Valid -> {
        errorResId = null
        hasSubmitted = true
        val saved = onSave(selectedType, result.minutes)
        if (!saved) {
          hasSubmitted = false
          errorResId = R.string.error_minutes_range
        }
      }
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = OffWhiteBackground,
    contentColor = DeepGreen,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = stringResource(R.string.sheet_log_title),
          style = MaterialTheme.typography.headlineMedium,
          color = DeepGreen,
        )
        Text(
          text = stringResource(R.string.sheet_log_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = DeepGreenMuted,
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = stringResource(R.string.sheet_type_label),
          style = MaterialTheme.typography.labelLarge,
          color = DeepGreenMuted,
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          ActivityType.entries.forEach { type ->
            val isSelected = type == selectedType
            val label = stringResource(type.labelResId)
            Surface(
              onClick = { selectedType = type },
              shape = RoundedCornerShape(14.dp),
              color = if (isSelected) DeepGreen else CardWhite,
              border = BorderStroke(
                width = 1.dp,
                color = if (isSelected) DeepGreen else HairlineBorder,
              ),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .semantics { selected = isSelected }
                .testTag("activity_type_${type.storageKey.lowercase()}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = type.iconVector(),
                  contentDescription = null,
                  tint = if (isSelected) LimeAccent else DeepGreen,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (isSelected) OffWhiteBackground else DeepGreen,
                )
              }
            }
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
          value = minutesText,
          onValueChange = { next ->
            minutesText = next
            if (errorResId != null) {
              errorResId = null
            }
          },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("minutes_input"),
          label = { Text(stringResource(R.string.sheet_minutes_label)) },
          placeholder = { Text(stringResource(R.string.sheet_minutes_placeholder)) },
          singleLine = true,
          isError = errorResId != null,
          supportingText = errorResId?.let { resId ->
            {
              Text(
                text = stringResource(resId),
                color = ErrorRed,
                modifier = Modifier.testTag("minutes_error_text"),
              )
            }
          },
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
          ),
          keyboardActions = KeyboardActions(onDone = { submit() }),
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = DeepGreen,
            unfocusedBorderColor = HairlineBorder,
            focusedLabelColor = DeepGreen,
            unfocusedLabelColor = DeepGreenSubtle,
            focusedContainerColor = CardWhite,
            unfocusedContainerColor = CardWhite,
            cursorColor = DeepGreen,
            errorBorderColor = ErrorRed,
            errorLabelColor = ErrorRed,
          ),
        )
      }

      Spacer(modifier = Modifier.height(2.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        TextButton(
          onClick = onDismiss,
          modifier = Modifier
            .heightIn(min = 52.dp)
            .testTag("log_sheet_cancel_button"),
        ) {
          Text(
            text = stringResource(R.string.sheet_cancel),
            color = DeepGreenMuted,
            style = MaterialTheme.typography.labelLarge,
          )
        }

        Button(
          onClick = { submit() },
          enabled = !hasSubmitted,
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 52.dp)
            .testTag("save_activity_button"),
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = LimeAccent,
            contentColor = DeepGreen,
          ),
        ) {
          Text(
            text = stringResource(R.string.sheet_save),
            style = MaterialTheme.typography.titleMedium,
          )
        }
      }
    }
  }
}
