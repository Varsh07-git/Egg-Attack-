package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GameColorScheme = lightColorScheme(
    primary = EggYellowPrimary,
    onPrimary = TextDark,
    primaryContainer = EggYellowContainer,
    onPrimaryContainer = TextDark,
    secondary = PrankOrange,
    onSecondary = Color.White,
    tertiary = BossRed,
    onTertiary = Color.White,
    background = SkyBlueBackground,
    onBackground = TextDark,
    surface = CartoonCardBackground,
    onSurface = TextDark,
    outline = CartoonBorderColor
)

@Composable
fun EggAttackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GameColorScheme,
        typography = Typography,
        content = content
    )
}
