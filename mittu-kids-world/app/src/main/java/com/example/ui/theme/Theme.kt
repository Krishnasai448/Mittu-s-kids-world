package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.core.model.AppLanguage

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }

private val MittuColorScheme = lightColorScheme(
    primary = SkyBluePrimary,
    onPrimary = Color.White,
    primaryContainer = SkyBlueLight,
    onPrimaryContainer = SkyBlueDeep,
    secondary = SunshineAmber,
    onSecondary = Color.White,
    secondaryContainer = SunshineSoft,
    onSecondaryContainer = CocoaInk,
    tertiary = MeadowGreen,
    onTertiary = Color.White,
    tertiaryContainer = MeadowSoft,
    onTertiaryContainer = MeadowDeep,
    background = CreamBackground,
    onBackground = CocoaInk,
    surface = CreamSurface,
    onSurface = CocoaInk,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = CocoaMuted,
    outline = WarmOutline,
    error = CoralJoy,
    onError = Color.White,
    errorContainer = CoralSoft,
    onErrorContainer = CocoaInk
)

private val MittuShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun MittuKidsTheme(
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalAppLanguage provides language) {
        MaterialTheme(
            colorScheme = MittuColorScheme,
            typography = buildTypography(language),
            shapes = MittuShapes,
            content = content
        )
    }
}
