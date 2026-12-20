package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class ClearARColors(
    val isDark: Boolean,
    val glassCard: Color,
    val glassCardEmerald: Color,
    val glassCardGold: Color,
    val glassWell: Color,
    val glassBorder: Color,
    val glassSpecularTop: Color,
    val subtleText: Color,
    val mutedText: Color,
    val goldAccent: Color,
    val goldHighlight: Color,
    val emeraldAccent: Color,
    val emeraldBright: Color,
    val crimson: Color,
    val crimsonText: Color,
    val bucketCurrentBg: Color,
    val bucketCurrentText: Color,
    val bucket1To30Bg: Color,
    val bucket1To30Text: Color,
    val bucket31To60Bg: Color,
    val bucket31To60Text: Color,
    val bucket61To90Bg: Color,
    val bucket61To90Text: Color,
    val bucket90PlusBg: Color,
    val bucket90PlusText: Color,
)

private val DarkClearARColors = ClearARColors(
    isDark = true,
    glassCard = Color(0xB80E1412),
    glassCardEmerald = Color(0xCC0C2E24),
    glassCardGold = Color(0x33C8A971),
    glassWell = Color(0x14FFFFFF),
    glassBorder = Color(0x26E7CEA0),
    glassSpecularTop = Color(0x40FFFFFF),
    subtleText = ObsidianSubtle,
    mutedText = ObsidianMuted,
    goldAccent = ChampagneGold,
    goldHighlight = ChampagneSoft,
    emeraldAccent = EmeraldDeep,
    emeraldBright = EmeraldBright,
    crimson = AlertCrimson,
    crimsonText = AlertCrimsonSoft,
    bucketCurrentBg = BucketCurrentBgDark,
    bucketCurrentText = BucketCurrentTextDark,
    bucket1To30Bg = Bucket1To30BgDark,
    bucket1To30Text = Bucket1To30TextDark,
    bucket31To60Bg = Bucket31To60BgDark,
    bucket31To60Text = Bucket31To60TextDark,
    bucket61To90Bg = Bucket61To90BgDark,
    bucket61To90Text = Bucket61To90TextDark,
    bucket90PlusBg = Bucket90PlusBgDark,
    bucket90PlusText = Bucket90PlusTextDark,
)

private val LightClearARColors = ClearARColors(
    isDark = false,
    glassCard = Color(0xEBFFFFFF),
    glassCardEmerald = Color(0xFFE8F3EE),
    glassCardGold = Color(0xFFFBF4E6),
    glassWell = Color(0x120C1411),
    glassBorder = Color(0x1A0C1411),
    glassSpecularTop = Color(0xE6FFFFFF),
    subtleText = AlabasterSubtle,
    mutedText = AlabasterMuted,
    goldAccent = Color(0xFF9A773E),
    goldHighlight = ChampagneGold,
    emeraldAccent = EmeraldDeep,
    emeraldBright = Color(0xFF0A875F),
    crimson = AlertCrimson,
    crimsonText = AlertCrimson,
    bucketCurrentBg = BucketCurrentBgLight,
    bucketCurrentText = BucketCurrentHex,
    bucket1To30Bg = Bucket1To30BgLight,
    bucket1To30Text = Bucket1To30Hex,
    bucket31To60Bg = Bucket31To60BgLight,
    bucket31To60Text = Bucket31To60Hex,
    bucket61To90Bg = Bucket61To90BgLight,
    bucket61To90Text = Bucket61To90Hex,
    bucket90PlusBg = Bucket90PlusBgLight,
    bucket90PlusText = Bucket90PlusHex,
)

val LocalClearARColors = staticCompositionLocalOf { LightClearARColors }

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldBright,
    onPrimary = ObsidianVoid,
    primaryContainer = EmeraldDeep,
    onPrimaryContainer = ObsidianInk,
    secondary = ChampagneSoft,
    onSecondary = ObsidianVoid,
    secondaryContainer = ChampagneBgDark,
    onSecondaryContainer = ChampagneSoft,
    tertiary = BucketCurrentTextDark,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = ObsidianInk,
    surface = ObsidianSurface,
    onSurface = ObsidianInk,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = ObsidianMuted,
    outline = Color(0x33C8A971),
    outlineVariant = Color(0x1AFFFFFF),
    error = AlertCrimsonSoft,
    onError = ObsidianVoid,
    errorContainer = Color(0x478A2230),
    onErrorContainer = Color(0xFFFFDADE)
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoftLight,
    onPrimaryContainer = EmeraldDeep,
    secondary = ChampagneGold,
    onSecondary = ObsidianVoid,
    secondaryContainer = ChampagneBgLight,
    onSecondaryContainer = Color(0xFF5A4319),
    tertiary = BucketCurrentHex,
    onTertiary = Color.White,
    background = AlabasterCanvas,
    onBackground = AlabasterInk,
    surface = AlabasterSurface,
    onSurface = AlabasterInk,
    surfaceVariant = AlabasterWell,
    onSurfaceVariant = AlabasterMuted,
    outline = Color(0x280C1411),
    outlineVariant = Color(0x140C1411),
    error = AlertCrimson,
    onError = Color.White,
    errorContainer = Bucket61To90BgLight,
    onErrorContainer = AlertCrimson
)

private val ClearARShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

enum class GlassIntensity(val label: String, val cardAlphaDark: Float, val cardAlphaLight: Float) {
    CRISP("Crisp", 0.86f, 0.94f),
    BALANCED("Balanced", 0.72f, 0.86f),
    ULTRA("Ultra", 0.56f, 0.76f)
}

@Composable
fun ClearARTheme(
    darkTheme: Boolean = true,
    glassIntensity: GlassIntensity = GlassIntensity.BALANCED,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val baseClearAR = if (darkTheme) DarkClearARColors else LightClearARColors
    val adjustedClearAR = baseClearAR.copy(
        glassCard = baseClearAR.glassCard.copy(
            alpha = if (darkTheme) glassIntensity.cardAlphaDark else glassIntensity.cardAlphaLight
        )
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalClearARColors provides adjustedClearAR) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ClearARTypography,
            shapes = ClearARShapes,
            content = content
        )
    }
}
