package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CampusFitColorScheme = lightColorScheme(
  primary = DeepGreen,
  onPrimary = OffWhiteBackground,
  primaryContainer = LimeAccent,
  onPrimaryContainer = DeepGreen,
  secondary = LimeDarkText,
  onSecondary = OffWhiteBackground,
  secondaryContainer = SoftSageSurface,
  onSecondaryContainer = DeepGreen,
  tertiary = LimeStrong,
  onTertiary = DeepGreen,
  tertiaryContainer = LimeSoftTint,
  onTertiaryContainer = DeepGreen,
  background = OffWhiteBackground,
  onBackground = DeepGreen,
  surface = OffWhiteBackground,
  onSurface = DeepGreen,
  surfaceVariant = SoftSageSurface,
  onSurfaceVariant = DeepGreenMuted,
  surfaceContainerLowest = CardWhite,
  surfaceContainerLow = OffWhiteBackground,
  surfaceContainer = SoftSageSurface,
  surfaceContainerHigh = SoftSageTrack,
  surfaceContainerHighest = SoftSageTrack,
  outline = DeepGreenSubtle,
  outlineVariant = HairlineBorder,
  error = ErrorRed,
  onError = CardWhite,
  errorContainer = ErrorContainer,
  onErrorContainer = ErrorRed,
)

private val CampusFitShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CampusFitTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = CampusFitColorScheme,
    typography = CampusFitTypography,
    shapes = CampusFitShapes,
    content = content,
  )
}
