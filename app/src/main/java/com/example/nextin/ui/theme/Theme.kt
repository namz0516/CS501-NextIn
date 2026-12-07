package com.example.nextin.ui.theme

import android.app.Activity
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import com.example.nextin.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

@Immutable
data class NextInColors(
    val dark: Boolean,
    val background: Color,
    val surface: Color,
    val border: Color,
    val sheet: Color,
    val hairline: Color,
    val track: Color,
    val ink: Color,
    val muted: Color,
    val inverse: Color,
    val onInverse: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryText: Color,
    val primarySoft: Color,
    val success: Color,
    val onSuccess: Color,
    val successText: Color,
    val successSoft: Color,
    val grace: Color,
    val onGrace: Color,
    val graceText: Color,
    val graceSoft: Color,
    val danger: Color,
    val dangerFill: Color,
    val dangerText: Color,
    val dangerSoft: Color,
    val accentText: Color,
    val accentSoft: Color,
    val glass: Color,
    val photo: Color,
    val inputBorder: Color,
    val scrim: Color
)

val LightNextInColors = NextInColors(
    dark = false,
    background = Color(0xFFEAF4F4),
    surface = Color(0xD9FFFFFF),
    border = Color(0xFFD3E2E4),
    sheet = Color(0xFFFFFFFF),
    hairline = Color(0x140F172A),
    track = Color(0x0F0F172A),
    ink = Color(0xFF202B30),
    muted = Color(0xFF526169),
    inverse = Color(0xFF202B30),
    onInverse = Color(0xFFFFFFFF),
    primary = Color(0xFF087F8C),
    onPrimary = Color(0xFFFFFFFF),
    primaryText = Color(0xFF08717D),
    primarySoft = Color(0x1F087F8C),
    success = Color(0xFF2E9E6B),
    onSuccess = Color(0xFF06281B),
    successText = Color(0xFF1F7A50),
    successSoft = Color(0x242E9E6B),
    grace = Color(0xFFE0A63A),
    onGrace = Color(0xFF3D2A05),
    graceText = Color(0xFF875A10),
    graceSoft = Color(0x33E0A63A),
    danger = Color(0xFFC9505C),
    dangerFill = Color(0xFFB8434F),
    dangerText = Color(0xFFB8434F),
    dangerSoft = Color(0x24C9505C),
    accentText = Color(0xFFA64050),
    accentSoft = Color(0x24C65D68),
    glass = Color(0xE6FFFFFF),
    photo = Color(0xFFE4EFEE),
    inputBorder = Color(0xFFC7D2D3),
    scrim = Color(0x73202B30)
)

val DarkNextInColors = NextInColors(
    dark = true,
    background = Color(0xFF102B34),
    surface = Color(0xE01A343E),
    border = Color(0x5077B1BA),
    sheet = Color(0xFF222B30),
    hairline = Color(0x14FFFFFF),
    track = Color(0x14FFFFFF),
    ink = Color(0xFFF7F8FA),
    muted = Color(0xFFBCC8CD),
    inverse = Color(0xFFF7F8FA),
    onInverse = Color(0xFF0A0A0B),
    primary = Color(0xFF087F8C),
    onPrimary = Color(0xFFFFFFFF),
    primaryText = Color(0xFF75D0D7),
    primarySoft = Color(0x38087F8C),
    success = Color(0xFF4CC28A),
    onSuccess = Color(0xFF06281B),
    successText = Color(0xFF6DD3A0),
    successSoft = Color(0x294CC28A),
    grace = Color(0xFFF0B954),
    onGrace = Color(0xFF3D2A05),
    graceText = Color(0xFFF0B954),
    graceSoft = Color(0x29F0B954),
    danger = Color(0xFFEE8A93),
    dangerFill = Color(0xFFB8434F),
    dangerText = Color(0xFFEE8A93),
    dangerSoft = Color(0x33C9505C),
    accentText = Color(0xFFE68B94),
    accentSoft = Color(0x2EC65D68),
    glass = Color(0xE61A343E),
    photo = Color(0xFF29383D),
    inputBorder = Color(0xFF48565D),
    scrim = Color(0x99000000)
)

fun NextInColors.colourBlind(): NextInColors = if (dark) copy(
    success = Color(0xFF5B8DEB),
    onSuccess = Color(0xFF0B1830),
    successText = Color(0xFF8DB5F5),
    successSoft = Color(0x295B8DEB),
    grace = Color(0xFFF2D35B),
    onGrace = Color(0xFF3A3000),
    graceText = Color(0xFFF2D35B),
    graceSoft = Color(0x29F2D35B),
    danger = Color(0xFFF59A45),
    dangerFill = Color(0xFFA04A08),
    dangerText = Color(0xFFF59A45),
    dangerSoft = Color(0x33E8780C)
) else copy(
    success = Color(0xFF5B8DEB),
    onSuccess = Color(0xFF0B1830),
    successText = Color(0xFF2457B5),
    successSoft = Color(0x245B8DEB),
    grace = Color(0xFFE6C229),
    onGrace = Color(0xFF3A3000),
    graceText = Color(0xFF6B5A00),
    graceSoft = Color(0x33E6C229),
    danger = Color(0xFFE8780C),
    dangerFill = Color(0xFFA04A08),
    dangerText = Color(0xFFA04A08),
    dangerSoft = Color(0x24E8780C)
)

val ColourBlindOn = Color(0xFF2F6FDB)
val ColourBlindOff = Color(0xFFB85A06)
val ColourBlindOnDark = Color(0xFF6FA0F0)
val ColourBlindOffDark = Color(0xFFF59A45)

val LocalNextInColors = staticCompositionLocalOf { LightNextInColors }

object NextIn {
    val colors: NextInColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNextInColors.current
}

@OptIn(ExperimentalTextApi::class)
private fun variable(resource: Int, weight: Int) = Font(
    resource,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight))
)

val Display = FontFamily(
    variable(R.font.rubik, 500),
    variable(R.font.rubik, 600),
    variable(R.font.rubik, 700)
)

val Sans = FontFamily(
    variable(R.font.rubik, 400),
    variable(R.font.rubik, 500),
    variable(R.font.rubik, 600),
    variable(R.font.rubik, 700)
)

private fun sansTypography(): Typography {
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = Display),
        displayMedium = base.displayMedium.copy(fontFamily = Display),
        displaySmall = base.displaySmall.copy(fontFamily = Display),
        headlineLarge = base.headlineLarge.copy(fontFamily = Display),
        headlineMedium = base.headlineMedium.copy(fontFamily = Display),
        headlineSmall = base.headlineSmall.copy(fontFamily = Display),
        titleLarge = base.titleLarge.copy(fontFamily = Display),
        titleMedium = base.titleMedium.copy(fontFamily = Sans),
        titleSmall = base.titleSmall.copy(fontFamily = Sans),
        bodyLarge = base.bodyLarge.copy(fontFamily = Sans),
        bodyMedium = base.bodyMedium.copy(fontFamily = Sans),
        bodySmall = base.bodySmall.copy(fontFamily = Sans),
        labelLarge = base.labelLarge.copy(fontFamily = Sans),
        labelMedium = base.labelMedium.copy(fontFamily = Sans),
        labelSmall = base.labelSmall.copy(fontFamily = Sans)
    )
}

val DisplayXL = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 88.sp, lineHeight = 88.sp, letterSpacing = (-0.04).em)
val DisplayL = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 56.sp, lineHeight = 58.sp, letterSpacing = (-0.03).em)
val Headline = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 34.sp, letterSpacing = (-0.03).em)
val TitleL = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.02).em)
val TitleText = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp)
val BodyL = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp)
val Body = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp)
val Label = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp)
val Overline = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.08.em)

private val NextInShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

private fun scheme(c: NextInColors) = if (c.dark) {
    darkColorScheme(
        primary = c.primary, onPrimary = c.onPrimary,
        primaryContainer = c.primarySoft, onPrimaryContainer = c.primaryText,
        secondary = Color(0xFFC65D68), onSecondary = Color(0xFF171E23),
        secondaryContainer = c.accentSoft, onSecondaryContainer = c.accentText,
        background = c.background, onBackground = c.ink,
        surface = c.surface, onSurface = c.ink,
        surfaceVariant = c.track, onSurfaceVariant = c.muted,
        surfaceContainer = c.surface, surfaceContainerHigh = c.sheet, surfaceContainerLow = c.surface,
        outline = c.inputBorder, outlineVariant = c.border,
        error = c.dangerText, onError = Color.White,
        errorContainer = c.dangerSoft, onErrorContainer = c.dangerText
    )
} else {
    lightColorScheme(
        primary = c.primary, onPrimary = c.onPrimary,
        primaryContainer = c.primarySoft, onPrimaryContainer = c.primaryText,
        secondary = Color(0xFFC65D68), onSecondary = Color(0xFF171E23),
        secondaryContainer = c.accentSoft, onSecondaryContainer = c.accentText,
        background = c.background, onBackground = c.ink,
        surface = c.surface, onSurface = c.ink,
        surfaceVariant = c.track, onSurfaceVariant = c.muted,
        surfaceContainer = c.surface, surfaceContainerHigh = c.sheet, surfaceContainerLow = c.surface,
        outline = c.inputBorder, outlineVariant = c.border,
        error = c.dangerText, onError = Color.White,
        errorContainer = c.dangerSoft, onErrorContainer = c.dangerText
    )
}

@Composable
fun NextInTheme(themeMode: ThemeMode = ThemeMode.SYSTEM, colourBlind: Boolean = false, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val base = if (dark) DarkNextInColors else LightNextInColors
    val colors = if (colourBlind) base.colourBlind() else base
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(LocalNextInColors provides colors) {
        MaterialTheme(
            colorScheme = scheme(colors),
            typography = sansTypography(),
            shapes = NextInShapes,
            content = content
        )
    }
}
