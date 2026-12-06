package com.example.emptyandroidproject.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// Role mapping used across the screens:
//   background / surface          -> page ground
//   surfaceContainerLowest        -> cards and text fields
//   surfaceVariant                -> skeletons, switch track, bar track
//   primaryContainer / onPrimary… -> icon tiles and chips
//   outlineVariant                -> card borders
private val LightColorScheme = lightColorScheme(
  primary = Teal,
  onPrimary = Color.White,
  primaryContainer = TintLight,
  onPrimaryContainer = Teal,
  secondary = BarSecondaryLight,
  background = GroundLight,
  onBackground = InkLight,
  surface = GroundLight,
  onSurface = InkLight,
  surfaceVariant = SoftLight,
  onSurfaceVariant = MutedLight,
  surfaceContainerLowest = CardLight,
  surfaceContainerLow = CardLight,
  surfaceContainer = CardLight,
  outline = MutedLight,
  outlineVariant = LineLight,
  error = ErrorLight,
  onError = Color.White,
  errorContainer = ErrorContainerLight,
  onErrorContainer = OnErrorContainerLight,
)

private val DarkColorScheme = darkColorScheme(
  primary = Teal,
  onPrimary = Color.White,
  primaryContainer = TintDark,
  onPrimaryContainer = TealOnTintDark,
  secondary = TealOnTintDark,
  background = GroundDark,
  onBackground = InkDark,
  surface = GroundDark,
  onSurface = InkDark,
  surfaceVariant = SoftDark,
  onSurfaceVariant = MutedDark,
  surfaceContainerLowest = CardDark,
  surfaceContainerLow = CardDark,
  surfaceContainer = CardDark,
  outline = MutedDark,
  outlineVariant = LineDark,
  error = ErrorDark,
  onError = OnErrorDark,
  errorContainer = ErrorContainerDark,
  onErrorContainer = OnErrorContainerDark,
)

private val AppShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(20.dp),
)

@Composable
fun EmptyAndroidProjectTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+; off so the designed palette is used.
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      val context = LocalContext.current
      if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    darkTheme -> DarkColorScheme
    else -> LightColorScheme
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = AppShapes,
    content = content,
  )
}
