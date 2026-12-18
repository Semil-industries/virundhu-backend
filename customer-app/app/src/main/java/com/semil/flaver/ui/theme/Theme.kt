package com.semil.flaver.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** Amethyst brand ramp — the only brand hue in the app. */
object Amethyst {
    val A900 = Color(0xFF24103D)
    val A800 = Color(0xFF4B1E7A)
    val A600 = Color(0xFF7038A5)
    val A400 = Color(0xFFA56DE2)
    val A200 = Color(0xFFD6B6F5)
    val A50 = Color(0xFFF3E8FF)
}

@Immutable
data class FlaverColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val text: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val border: Color,
    val brand: Color,
    val brandSoft: Color,
    val onBrand: Color,
    val ink: Color,
    val onInk: Color,
    val success: Color,
    val successSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val headerTint: Color,
)

/** Swiggy-style light theme: pure white canvas, neutral greys, purple only as the accent. */
val LightFlaver = FlaverColors(
    isDark = false,
    bg = Color.White,
    surface = Color.White,
    surfaceAlt = Color(0xFFF5F2F9),
    text = Color(0xFF1A1424),
    textSecondary = Color(0xFF5E5869),
    textMuted = Color(0xFF938C9E),
    border = Color(0xFFECE8F1),
    brand = Amethyst.A600,
    brandSoft = Amethyst.A50,
    onBrand = Color.White,
    ink = Amethyst.A900,
    onInk = Color.White,
    success = Color(0xFF1E9A4F),
    successSoft = Color(0xFFE3F6EA),
    danger = Color(0xFFD93A30),
    dangerSoft = Color(0xFFFDE6E3),
    warning = Color(0xFFB7791F),
    warningSoft = Color(0xFFFFF6DE),
    headerTint = Color(0xFFF6EEFF),
)

val DarkFlaver = FlaverColors(
    isDark = true,
    bg = Color(0xFF110A1B),
    surface = Color(0xFF1C1429),
    surfaceAlt = Color(0xFF261C35),
    text = Color(0xFFF4EFFA),
    textSecondary = Color(0xFFBDB3CB),
    textMuted = Color(0xFF8E849E),
    border = Color(0xFF2F253F),
    brand = Amethyst.A400,
    brandSoft = Color(0xFF2E1D45),
    onBrand = Color(0xFF14091F),
    ink = Color(0xFF2A1A40),
    onInk = Color.White,
    success = Color(0xFF4CC27E),
    successSoft = Color(0xFF173224),
    danger = Color(0xFFFF6B5F),
    dangerSoft = Color(0xFF3A1B1A),
    warning = Color(0xFFE5B04F),
    warningSoft = Color(0xFF3A2E17),
    headerTint = Color(0xFF24163A),
)

val LocalFlaver = staticCompositionLocalOf { LightFlaver }

object Flaver {
    val colors: FlaverColors @Composable get() = LocalFlaver.current
}

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun jakarta(w: Int) = androidx.compose.ui.text.font.Font(
    com.semil.flaver.R.font.plus_jakarta_sans, FontWeight(w),
    variationSettings = androidx.compose.ui.text.font.FontVariation.Settings(androidx.compose.ui.text.font.FontVariation.weight(w)),
)

/** Bundled so OEM system fonts (vivo, Xiaomi, Samsung themes) can't replace it. */
private val Sans = FontFamily(jakarta(400), jakarta(500), jakarta(600), jakarta(700), jakarta(800))

val FlaverType = Typography(
    displaySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.03).em),
    headlineMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.025).em),
    headlineSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.02).em),
    titleLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 24.sp, letterSpacing = (-0.015).em),
    titleMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 21.sp, letterSpacing = (-0.01).em),
    titleSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 19.sp),
    bodyLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 21.sp),
    bodyMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
    bodySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, lineHeight = 13.sp, letterSpacing = 0.08.em),
)

@Composable
fun FlaverTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val c = if (darkTheme) DarkFlaver else LightFlaver
    val scheme = if (darkTheme) darkColorScheme(
        primary = c.brand, onPrimary = c.onBrand, background = c.bg, surface = c.surface,
        onBackground = c.text, onSurface = c.text, outline = c.border,
    ) else lightColorScheme(
        primary = c.brand, onPrimary = c.onBrand, background = c.bg, surface = c.surface,
        onBackground = c.text, onSurface = c.text, outline = c.border,
    )
    CompositionLocalProvider(LocalFlaver provides c) {
        MaterialTheme(colorScheme = scheme, typography = FlaverType, content = content)
    }
}

/** Accent set used to re-colour a screen for a mood or a mode (Food / Takeaway / Cloud kitchen). */
@Immutable
data class Tint(val accent: Color, val soft: Color, val wash: Color, val deep: Color)

val FoodTint = Tint(Amethyst.A600, Amethyst.A50, Color(0xFFF6EEFF), Amethyst.A800)
val TakeawayTint = Tint(Color(0xFFE0712B), Color(0xFFFFEEDF), Color(0xFFFFF3E8), Color(0xFF9A4310))
val CloudTint = Tint(Color(0xFF138A7E), Color(0xFFDDF4F1), Color(0xFFEAF8F6), Color(0xFF0B5A52))

/** Mood colours: spicy = soft red, comfort = calm sky blue, fresh = leafy green, sweet = rose. */
fun moodTint(id: String): Tint = when (id) {
    "spicy" -> Tint(Color(0xFFD9453B), Color(0xFFFFE6E2), Color(0xFFFFF1EE), Color(0xFF8E2018))
    "comfort" -> Tint(Color(0xFF2F8FD8), Color(0xFFE2F1FD), Color(0xFFEEF7FF), Color(0xFF145A91))
    "fresh" -> Tint(Color(0xFF3E9B3A), Color(0xFFE6F5DF), Color(0xFFF3FBEA), Color(0xFF1F5E1C))
    "sweet" -> Tint(Color(0xFFD14A86), Color(0xFFFDE4F0), Color(0xFFFFF0F6), Color(0xFF8A2257))
    else -> FoodTint
}

/** Re-colours everything inside [content] that reads Flaver.colors.brand / brandSoft / headerTint. */
@Composable
fun Tinted(t: Tint, content: @Composable () -> Unit) {
    val base = LocalFlaver.current
    val c = if (base.isDark) base.copy(brand = t.accent, headerTint = t.deep.copy(alpha = 0.35f).compositeOverDark())
            else base.copy(brand = t.accent, brandSoft = t.soft, headerTint = t.wash)
    CompositionLocalProvider(LocalFlaver provides c) {
        MaterialTheme(colorScheme = MaterialTheme.colorScheme.copy(primary = t.accent), typography = MaterialTheme.typography, content = content)
    }
}

private fun Color.compositeOverDark(): Color = androidx.compose.ui.graphics.lerp(Color(0xFF110A1B), this.copy(alpha = 1f), this.alpha)
