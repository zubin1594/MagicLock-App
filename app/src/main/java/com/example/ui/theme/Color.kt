package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Shared Brand Accents (Magic Lock Tactile Clay)
val RoyalNavy = Color(0xFF002555)
val BrandNavy = Color(0xFF1B3B6F)
val BrightNavyAccent = Color(0xFF3461B5)
val DarkAccentBlue = Color(0xFFACC7FF)
val SoftBlueTint = Color(0xFFD8E2FF)
val DarkBlueTint = Color(0xFF1E2F52)

val WarmBrass = Color(0xFFFDAD55)
val WarmBrassDark = Color(0xFF8A5100)
val WarmBrassOnContainer = Color(0xFF492900)
val DarkWarmBrass = Color(0xFFFFB86E)

val DeepTeal = Color(0xFF005046)
val DeepTealContainer = Color(0xFF006B5E)
val DeepTealTint = Color(0xFFD7EFEA)
val DarkTealAccent = Color(0xFF83D5C5)
val OnDeepTealContainer = Color(0xFFF3FFFB)

// Light Mode Surfaces & Crisp High-Contrast Inks
val ClayCanvas = Color(0xFFFAF9FE)
val ClayCardTop = Color(0xFFFFFFFF)
val ClayCardBottom = Color(0xFFF4F6FC)
val ClayInputSurface = Color(0xFFF0EFF6)
val ClaySurfaceContainer = Color(0xFFECEBF2)
val ClaySurfaceHigh = Color(0xFFE6E5EC)
val ClaySurfaceHighest = Color(0xFFDFDEE6)

val InkPrimary = Color(0xFF0E121D)
val InkSecondary = Color(0xFF2B3242)
val InkMuted = Color(0xFF4F576A)
val HairlineSoft = Color(0xFFC0C4D1)

// Dark Mode Clay Surfaces & High-Contrast Inks
val DarkClayCanvas = Color(0xFF121317)
val DarkClayCardTop = Color(0xFF23252D)
val DarkClayCardBottom = Color(0xFF1A1C22)
val DarkClayInputSurface = Color(0xFF262832)
val DarkClaySurfaceContainer = Color(0xFF1E1F25)
val DarkClaySurfaceHigh = Color(0xFF2B2D36)
val DarkClaySurfaceHighest = Color(0xFF343742)

val DarkInkPrimary = Color(0xFFF3F5FA)
val DarkInkSecondary = Color(0xFFC8CDD9)
val DarkInkMuted = Color(0xFF969DAE)
val DarkHairlineSoft = Color(0xFF3D4150)

// Semantic Status Tokens
val SuccessGreen = Color(0xFF006E2D)
val SuccessBright = Color(0xFF4ADE80)
val SuccessContainer = Color(0xFF7FFC97)
val DarkSuccessContainer = Color(0xFF0E4424)
val SuccessSoftBg = Color(0xFFDCFCE7)
val OnSuccessContainer = Color(0xFF002109)

val WarningAmber = Color(0xFF904D00)
val WarningContainer = Color(0xFFFFDCBD)
val DarkWarningContainer = Color(0xFF563008)
val OnWarningContainer = Color(0xFF2C1600)

val ErrorCrimson = Color(0xFFBA1A1A)
val ErrorBright = Color(0xFFFFB4AB)
val ErrorContainer = Color(0xFFFFDAD6)
val DarkErrorContainer = Color(0xFF5D1316)
val OnErrorContainer = Color(0xFF93000A)

// WhatsApp & Social Brand Accents
val WhatsAppGreen = Color(0xFF16A34A)
val WhatsAppBright = Color(0xFF4ADE80)
val WhatsAppSoft = Color(0xFFDCFCE7)
val DarkWhatsAppSoft = Color(0xFF123D24)
val InstagramRose = Color(0xFFE1306C)
val YouTubeRed = Color(0xFFDC2626)
val FacebookBlue = Color(0xFF1877F2)

@Immutable
data class ClayPalette(
    val isDark: Boolean,
    val canvas: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val inputSurface: Color,
    val inputFocused: Color,
    val dockSurface: Color,
    val divider: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val accentPrimary: Color,
    val accentPrimaryContainer: Color,
    val accentSoftBg: Color,
    val accentTeal: Color,
    val accentBrass: Color,
    val shadowAmbient: Color,
    val shadowSpot: Color,
    val innerTopHighlight: Color,
    val innerBottomBevel: Color,
    val successText: Color,
    val successPillBg: Color,
    val successPillFg: Color,
    val warningPillBg: Color,
    val warningPillFg: Color,
    val errorText: Color,
    val errorPillBg: Color,
    val errorPillFg: Color,
    val whatsAppText: Color,
    val whatsAppBg: Color
)

val LightClayPalette = ClayPalette(
    isDark = false,
    canvas = ClayCanvas,
    cardTop = ClayCardTop,
    cardBottom = ClayCardBottom,
    inputSurface = ClayInputSurface,
    inputFocused = Color.White,
    dockSurface = Color(0xFAFFFFFF),
    divider = Color(0xFFE7E8F0),
    inkPrimary = InkPrimary,
    inkSecondary = InkSecondary,
    inkMuted = InkMuted,
    accentPrimary = RoyalNavy,
    accentPrimaryContainer = BrandNavy,
    accentSoftBg = SoftBlueTint,
    accentTeal = DeepTeal,
    accentBrass = WarmBrassDark,
    shadowAmbient = RoyalNavy.copy(alpha = 0.14f),
    shadowSpot = RoyalNavy.copy(alpha = 0.18f),
    innerTopHighlight = Color.White.copy(alpha = 0.95f),
    innerBottomBevel = BrandNavy.copy(alpha = 0.06f),
    successText = SuccessGreen,
    successPillBg = SuccessContainer,
    successPillFg = OnSuccessContainer,
    warningPillBg = WarningContainer,
    warningPillFg = OnWarningContainer,
    errorText = ErrorCrimson,
    errorPillBg = ErrorContainer,
    errorPillFg = ErrorCrimson,
    whatsAppText = WhatsAppGreen,
    whatsAppBg = WhatsAppSoft
)

val DarkClayPalette = ClayPalette(
    isDark = true,
    canvas = DarkClayCanvas,
    cardTop = DarkClayCardTop,
    cardBottom = DarkClayCardBottom,
    inputSurface = DarkClayInputSurface,
    inputFocused = Color(0xFF2E313D),
    dockSurface = Color(0xF51E2028),
    divider = Color(0xFF2E313D),
    inkPrimary = DarkInkPrimary,
    inkSecondary = DarkInkSecondary,
    inkMuted = DarkInkMuted,
    accentPrimary = DarkAccentBlue,
    accentPrimaryContainer = BrightNavyAccent,
    accentSoftBg = DarkBlueTint,
    accentTeal = DarkTealAccent,
    accentBrass = DarkWarmBrass,
    shadowAmbient = Color.Black.copy(alpha = 0.55f),
    shadowSpot = Color.Black.copy(alpha = 0.65f),
    innerTopHighlight = Color.White.copy(alpha = 0.09f),
    innerBottomBevel = Color.Black.copy(alpha = 0.30f),
    successText = SuccessBright,
    successPillBg = DarkSuccessContainer,
    successPillFg = SuccessContainer,
    warningPillBg = DarkWarningContainer,
    warningPillFg = WarningContainer,
    errorText = ErrorBright,
    errorPillBg = DarkErrorContainer,
    errorPillFg = ErrorBright,
    whatsAppText = WhatsAppBright,
    whatsAppBg = DarkWhatsAppSoft
)
