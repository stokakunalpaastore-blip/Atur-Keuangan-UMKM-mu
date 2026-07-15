package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = PurpleAccent,
    secondary = DeepPurpleStart,
    tertiary = SavingsGold,
    background = SophisticatedBg,
    surface = SophisticatedCard,
    onPrimary = DeepPurpleEnd,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = SophisticatedPrimaryText,
    onSurface = SophisticatedPrimaryText,
    outline = SophisticatedBorder,
    error = ExpenseRed
)

private val LightColorScheme = darkColorScheme(
    primary = PurpleAccent,
    secondary = DeepPurpleStart,
    tertiary = SavingsGold,
    background = SophisticatedBg,
    surface = SophisticatedCard,
    onPrimary = DeepPurpleEnd,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = SophisticatedPrimaryText,
    onSurface = SophisticatedPrimaryText,
    outline = SophisticatedBorder,
    error = ExpenseRed
)


@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep dynamic color support but customize fallbacks beautifully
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
        content = content
    )
}
