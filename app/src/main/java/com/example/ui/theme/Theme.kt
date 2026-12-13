package com.example.ui.theme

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

private val DarkColorScheme = darkColorScheme(
  primary = NightCoral,
  onPrimary = NightPlumBackground,
  primaryContainer = Color(0xFF54302D),
  onPrimaryContainer = Color(0xFFFFDAD2),
  secondary = NightMint,
  onSecondary = NightPlumBackground,
  secondaryContainer = Color(0xFF234736),
  onSecondaryContainer = Color(0xFFBDF5D6),
  tertiary = NightAmber,
  onTertiary = NightPlumBackground,
  tertiaryContainer = Color(0xFF4D3B16),
  onTertiaryContainer = Color(0xFFFFE7AF),
  background = NightPlumBackground,
  onBackground = NightCreamInk,
  surface = NightPlumSurface,
  onSurface = NightCreamInk,
  surfaceVariant = NightPlumVariant,
  onSurfaceVariant = NightMutedInk,
  outline = NightOutline,
  error = Color(0xFFFF8989),
)

private val LightColorScheme = lightColorScheme(
  primary = CozyBerryCoral,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFFFE2DA),
  onPrimaryContainer = Color(0xFF5D2216),
  secondary = CozySageMint,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFD9F2E4),
  onSecondaryContainer = Color(0xFF17452D),
  tertiary = CozyAmberGold,
  onTertiary = Color.White,
  tertiaryContainer = Color(0xFFFFF0C8),
  onTertiaryContainer = Color(0xFF513804),
  background = CozyCreamBackground,
  onBackground = CozyEspressoInk,
  surface = CozyBiscuitSurface,
  onSurface = CozyEspressoInk,
  surfaceVariant = CozyBiscuitVariant,
  onSurfaceVariant = CozyMutedCocoa,
  outline = CozyOutlineTan,
  error = CozyRoseError,
)

private val PocketPalShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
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
    shapes = PocketPalShapes,
    content = content,
  )
}
