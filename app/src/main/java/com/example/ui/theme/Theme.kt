package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = CasbahCopperAccent,
    secondary = CasbahMutedBrown,
    tertiary = SaharaGold,
    background = CasbahDarkBg,
    surface = CasbahDarkCard,
    onPrimary = CasbahDarkBg,
    onSecondary = CasbahParchment,
    onBackground = CasbahParchment,
    onSurface = CasbahParchment
  )

private val LightColorScheme =
  lightColorScheme(
    primary = CasbahCopperAccent,
    secondary = CasbahMutedBrown,
    tertiary = SaharaGold,
    background = CasbahDarkBg,
    surface = CasbahDarkCard,
    onPrimary = CasbahDarkBg,
    onSecondary = CasbahParchment,
    onBackground = CasbahParchment,
    onSurface = CasbahParchment
  )

@Composable
fun CasbahEscapeTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic color to enforce our gorgeous brand identity
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
