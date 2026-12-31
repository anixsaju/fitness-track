package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.DeepGreen
import com.example.ui.theme.DeepGreenMuted
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.SoftSageTrack

@Composable
fun ActivityProgressRing(
  activeMinutes: Int,
  goalMinutes: Int,
  ringProgress: Float,
  actualPercent: Int,
  modifier: Modifier = Modifier,
) {
  val clampedTarget = ringProgress.coerceIn(0f, 1f)
  val animatedSweep by animateFloatAsState(
    targetValue = clampedTarget * 360f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioNoBouncy,
      stiffness = Spring.StiffnessMediumLow,
    ),
    label = "activity_ring_sweep",
  )
  val ringContentDescription = stringResource(
    R.string.today_ring_cd,
    activeMinutes,
    goalMinutes,
    actualPercent,
  )

  val arcColor = if (actualPercent >= 100) LimeAccent else DeepGreen
  val trackColor = SoftSageTrack

  Box(
    modifier = modifier
      .size(204.dp)
      .semantics { contentDescription = ringContentDescription }
      .testTag("today_progress_ring"),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokeWidth = 18.dp.toPx()
      val diameter = size.minDimension - strokeWidth
      val topLeft = Offset(
        x = (size.width - diameter) / 2f,
        y = (size.height - diameter) / 2f,
      )
      val arcSize = Size(diameter, diameter)

      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
      )

      if (animatedSweep > 0f) {
        // Draw a subtle dark outer border arc when bright lime fills at 100%+ for crisp contrast.
        if (actualPercent >= 100) {
          drawArc(
            color = DeepGreen,
            startAngle = -90f,
            sweepAngle = animatedSweep.coerceAtMost(360f),
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth + 3.dp.toPx(), cap = StrokeCap.Round),
          )
        }
        drawArc(
          color = arcColor,
          startAngle = -90f,
          sweepAngle = animatedSweep.coerceAtMost(360f),
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
      }
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Text(
        text = activeMinutes.toString(),
        style = MaterialTheme.typography.displayLarge,
        color = DeepGreen,
        modifier = Modifier.testTag("today_active_minutes_value"),
      )
      Text(
        text = stringResource(R.string.today_active_label),
        style = MaterialTheme.typography.labelLarge,
        color = DeepGreenMuted,
      )
    }
  }
}
