package com.northfield.bayscope.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color



// Brand Signature Tokens
val BayBrandAmber = Color(0xFFE07A16)
val BayBrandCyan = Color(0xFF2D7D9A)
val BaySignalGreenLight = Color(0xFF157A50)
val BaySignalGreenDark = Color(0xFF4BCE97)

// Dark Mode ("Under-Hood Bay Mode") — >= 4.5:1 WCAG AA contrast
val DarkBackground = Color(0xFF101214)
val DarkSurface = Color(0xFF101214)
val DarkSurfaceContainer = Color(0xFF181C20)
val DarkSurfaceContainerHigh = Color(0xFF22272D)
val DarkOnSurface = Color(0xFFF1F3F5)
val DarkOnSurfaceVariant = Color(0xFFAEB6BF)
val DarkPrimary = Color(0xFFE07A16)
val DarkOnPrimary = Color(0xFF101214)
val DarkPrimaryContainer = Color(0xFF4A2604)
val DarkOnPrimaryContainer = Color(0xFFFFD8B3)
val DarkSecondary = Color(0xFF4CB2D4)
val DarkOnSecondary = Color(0xFF081C24)
val DarkSecondaryContainer = Color(0xFF123847)
val DarkOnSecondaryContainer = Color(0xFFBDE9F7)
val DarkError = Color(0xFFF27066)
val DarkOnError = Color(0xFF1A0807)
val DarkOutline = Color(0xFF39414A)

// Light Mode ("Shop Manual Daylight Mode") — >= 4.5:1 WCAG AA contrast
val LightBackground = Color(0xFFF3F4F6)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceContainer = Color(0xFFEAECEF)
val LightSurfaceContainerHigh = Color(0xFFDFE3E8)
val LightOnSurface = Color(0xFF111418)
val LightOnSurfaceVariant = Color(0xFF434C57)
val LightPrimary = Color(0xFF964800)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFFFE4C8)
val LightOnPrimaryContainer = Color(0xFF3A1B00)
val LightSecondary = Color(0xFF246880)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFD0EDF7)
val LightOnSecondaryContainer = Color(0xFF0B2E3B)
val LightError = Color(0xFFB82924)
val LightOnError = Color(0xFFFFFFFF)
val LightOutline = Color(0xFFCBD2D9)

val BayScopeDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    error = DarkError,
    onError = DarkOnError,
)

val BayScopeLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    outline = LightOutline,
    error = LightError,
    onError = LightOnError,
)
