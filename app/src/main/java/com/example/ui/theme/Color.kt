package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light editorial fintech tokens
val LightBackground = Color(0xFFF7F8FA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEDF1F5)
val LightSurfaceContainerLow = Color(0xFFF1F4F8)
val LightSurfaceContainerHigh = Color(0xFFE6ECF1)
val LightOnBackground = Color(0xFF0F172A)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF475569)
val LightOutline = Color(0xFFCBD5E1)
val LightOutlineVariant = Color(0xFFE2E8F0)

val LightPrimary = Color(0xFF0B6E69)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFE2F4F1)
val LightOnPrimaryContainer = Color(0xFF053835)

val LightSecondary = Color(0xFF1F4E5F)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFDCEBF0)
val LightOnSecondaryContainer = Color(0xFF0D2B36)

val LightTertiary = Color(0xFFB45309)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFFEF3C7)
val LightOnTertiaryContainer = Color(0xFF78350F)

// Dark midnight editorial tokens
val DarkBackground = Color(0xFF0B1117)
val DarkSurface = Color(0xFF131C26)
val DarkSurfaceVariant = Color(0xFF1C2735)
val DarkSurfaceContainerLow = Color(0xFF101821)
val DarkSurfaceContainerHigh = Color(0xFF212D3C)
val DarkOnBackground = Color(0xFFE8EEF4)
val DarkOnSurface = Color(0xFFE8EEF4)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)
val DarkOutline = Color(0xFF334155)
val DarkOutlineVariant = Color(0xFF1E293B)

val DarkPrimary = Color(0xFF4FD1C5)
val DarkOnPrimary = Color(0xFF042F2E)
val DarkPrimaryContainer = Color(0xFF133635)
val DarkOnPrimaryContainer = Color(0xFFCCFBF1)

val DarkSecondary = Color(0xFF7DD3FC)
val DarkOnSecondary = Color(0xFF082F49)
val DarkSecondaryContainer = Color(0xFF163244)
val DarkOnSecondaryContainer = Color(0xFFBAE6FD)

val DarkTertiary = Color(0xFFF5B951)
val DarkOnTertiary = Color(0xFF452402)
val DarkTertiaryContainer = Color(0xFF3A280A)
val DarkOnTertiaryContainer = Color(0xFFFDE68A)

val ErrorLight = Color(0xFFB91C1C)
val ErrorContainerLight = Color(0xFFFEE2E2)
val ErrorDark = Color(0xFFFB7185)
val ErrorContainerDark = Color(0xFF45121B)

@Immutable
data class CoinPathExtendedColors(
    val gain: Color,
    val gainContainer: Color,
    val loss: Color,
    val lossContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val chartPalette: List<Color>,
    val heroScrimStart: Color,
    val heroScrimEnd: Color
)

val LightExtendedColors = CoinPathExtendedColors(
    gain = Color(0xFF0A7A53),
    gainContainer = Color(0xFFE0F5EC),
    loss = Color(0xFFC23B2B),
    lossContainer = Color(0xFFFCE9E6),
    warning = Color(0xFFB45309),
    warningContainer = Color(0xFFFEF3C7),
    chartPalette = listOf(
        Color(0xFF0B6E69),
        Color(0xFF1F4E5F),
        Color(0xFFD97706),
        Color(0xFF3B82F6),
        Color(0xFF0F766E),
        Color(0xFF64748B)
    ),
    heroScrimStart = Color(0xEE083B39),
    heroScrimEnd = Color(0x66083B39)
)

val DarkExtendedColors = CoinPathExtendedColors(
    gain = Color(0xFF34D399),
    gainContainer = Color(0xFF0D2E25),
    loss = Color(0xFFFB7185),
    lossContainer = Color(0xFF3B151D),
    warning = Color(0xFFF5B951),
    warningContainer = Color(0xFF3A280A),
    chartPalette = listOf(
        Color(0xFF4FD1C5),
        Color(0xFF38BDF8),
        Color(0xFFF5B951),
        Color(0xFF818CF8),
        Color(0xFF34D399),
        Color(0xFF94A3B8)
    ),
    heroScrimStart = Color(0xF00A1920),
    heroScrimEnd = Color(0x700A1920)
)

val LocalCoinPathColors = staticCompositionLocalOf { LightExtendedColors }
