package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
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

@Composable
fun EditGoalDialog(
  currentGoalMinutes: Int,
  onDismiss: () -> Unit,
  onSaveGoal: (Int) -> Boolean,
) {
  var goalText by remember(currentGoalMinutes) { mutableStateOf(currentGoalMinutes.toString()) }
  var errorResId by remember { mutableStateOf<Int?>(null) }

  fun submit() {
    when (val result = MinutesValidator.validate(goalText)) {
      is MinutesValidationResult.Invalid -> {
        errorResId = result.errorResId
      }
      is MinutesValidationResult.Valid -> {
        errorResId = null
        val saved = onSaveGoal(result.minutes)
        if (!saved) {
          errorResId = R.string.error_minutes_range
        }
      }
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = OffWhiteBackground,
    titleContentColor = DeepGreen,
    textContentColor = DeepGreenMuted,
    shape = RoundedCornerShape(24.dp),
    title = {
      Text(
        text = stringResource(R.string.goal_dialog_title),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = stringResource(R.string.goal_dialog_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = DeepGreenMuted,
        )
        OutlinedTextField(
          value = goalText,
          onValueChange = { next ->
            goalText = next
            if (errorResId != null) errorResId = null
          },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("goal_input"),
          label = { Text(stringResource(R.string.goal_input_label)) },
          singleLine = true,
          isError = errorResId != null,
          supportingText = errorResId?.let { resId ->
            {
              Text(
                text = stringResource(resId),
                color = ErrorRed,
                modifier = Modifier.testTag("goal_error_text"),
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
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("goal_cancel_button"),
      ) {
        Text(
          text = stringResource(R.string.clear_dialog_cancel),
          color = DeepGreenMuted,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { submit() },
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("goal_save_button"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = LimeAccent,
          contentColor = DeepGreen,
        ),
      ) {
        Text(
          text = stringResource(R.string.goal_save),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    },
  )
}

@Composable
fun ClearAllDialog(
  onDismiss: () -> Unit,
  onConfirmClear: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = OffWhiteBackground,
    titleContentColor = DeepGreen,
    textContentColor = DeepGreenMuted,
    shape = RoundedCornerShape(24.dp),
    title = {
      Text(
        text = stringResource(R.string.clear_dialog_title),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Text(
        text = stringResource(R.string.clear_dialog_message),
        style = MaterialTheme.typography.bodyMedium,
        color = DeepGreenMuted,
      )
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("clear_cancel_button"),
      ) {
        Text(
          text = stringResource(R.string.clear_dialog_cancel),
          color = DeepGreenMuted,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onConfirmClear,
        modifier = Modifier
          .heightIn(min = 48.dp)
          .testTag("clear_confirm_button"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = ErrorRed,
          contentColor = CardWhite,
        ),
      ) {
        Text(
          text = stringResource(R.string.clear_dialog_confirm),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    },
  )
}
