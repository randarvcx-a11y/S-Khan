package com.agon.app.ui.theme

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
    primary = SkAmber,
    onPrimary = SkOnAmber,
    primaryContainer = SkAmberContainer,
    onPrimaryContainer = SkOnAmberContainer,
    secondary = SkSteelBlue,
    onSecondary = SkOnSteelBlue,
    secondaryContainer = SkSteelBlueContainer,
    onSecondaryContainer = SkOnSteelBlueContainer,
    tertiary = SkEvGreen,
    onTertiary = SkOnEvGreen,
    tertiaryContainer = SkEvGreenContainer,
    onTertiaryContainer = SkOnEvGreenContainer,
    background = SkCoal,
    onBackground = SkOnDark,
    surface = SkSteel,
    onSurface = SkOnDark,
    surfaceVariant = SkSteelRaised,
    onSurfaceVariant = SkTextDim,
    surfaceContainerHigh = SkSteelHigh,
    outline = SkLine,
    outlineVariant = SkLine,
    error = SkError,
    onError = SkOnError,
    errorContainer = SkErrorContainer,
    onErrorContainer = SkOnErrorContainer,
    inverseSurface = Color(0xFFE8EDF3),
    inverseOnSurface = Color(0xFF191C20),
)

private val LightColorScheme = lightColorScheme(
    primary = SkAmberL,
    onPrimary = SkOnAmberL,
    primaryContainer = SkAmberContainerL,
    onPrimaryContainer = SkOnAmberContainerL,
    secondary = SkSteelBlueL,
    onSecondary = SkOnSteelBlueL,
    secondaryContainer = SkSteelBlueContainerL,
    onSecondaryContainer = SkOnSteelBlueContainerL,
    tertiary = SkEvGreenL,
    onTertiary = SkOnEvGreenL,
    tertiaryContainer = SkEvGreenContainerL,
    onTertiaryContainer = SkOnEvGreenContainerL,
    background = SkBgL,
    onBackground = SkOnBgL,
    surface = SkSurfaceL,
    onSurface = SkOnBgL,
    surfaceVariant = SkSurfaceVarL,
    onSurfaceVariant = SkOnSurfaceVarL,
    outline = SkLineL,
    outlineVariant = SkLineL,
    error = SkErrorL,
    onError = SkOnErrorL,
    errorContainer = SkErrorContainerL,
    onErrorContainer = SkOnErrorContainerL,
)

@Composable
fun AgonAppTheme(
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
        content = content,
    )
}
