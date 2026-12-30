package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// =====================================================================
// SECONDARY ACCENT: FIERY ORANGE -> DARK RED BLEND (EXACT MATCH TO HTML)
// linear-gradient(135deg, #ff5514 0%, #b91c1c 58%, #7f1010 100%)
// =====================================================================
val AccentOrange = Color(0xFFFF5514)
val AccentCrimson = Color(0xFFB91C1C)
val AccentDeepRed = Color(0xFF7F1010)

val AccentGradientColors = listOf(AccentOrange, AccentCrimson, AccentDeepRed)
val AccentGradientBrush: Brush
    get() = Brush.linearGradient(colors = AccentGradientColors)

val AccentRingDark = Color(0xC7FF5514)   // rgba(255, 85, 20, 0.78)
val AccentRingLight = Color(0xC7DC2626)  // rgba(220, 38, 38, 0.78)
val AccentGlowDark = Color(0x8CFF5514)   // rgba(255, 85, 20, 0.55)
val AccentGlowLight = Color(0x73B91C1C)  // rgba(185, 28, 28, 0.45)

// High-Contrast Glossy Rainbow Sales Bar Chart Palette (exact HTML match)
data class RainbowBarColor(val color: Color, val glow: Color)

val RainbowChartPalette = listOf(
    RainbowBarColor(Color(0xFFEF4444), Color(0x8CEF4444)), // Red
    RainbowBarColor(Color(0xFFF97316), Color(0x8CF97316)), // Orange
    RainbowBarColor(Color(0xFFEAB308), Color(0x85EAB308)), // Yellow
    RainbowBarColor(Color(0xFF22C55E), Color(0x8C22C55E)), // Green
    RainbowBarColor(Color(0xFF06B6D4), Color(0x8C06B6D4)), // Cyan
    RainbowBarColor(Color(0xFF3B82F6), Color(0x8C3B82F6)), // Blue
    RainbowBarColor(Color(0xFF8B5CF6), Color(0x8C8B5CF6))  // Violet
)

// Backwards-compatible brand accent aliases mapped to the fiery orange/red monochrome system
val RoyalNavy = AccentCrimson
val BrandNavy = AccentOrange
val BrightNavyAccent = AccentOrange
val DarkAccentBlue = AccentOrange
val SoftBlueTint = Color(0x2EFF5514)
val DarkBlueTint = Color(0x33FF5514)

val WarmBrass = Color(0xFFF97316)
val WarmBrassDark = AccentCrimson
val WarmBrassOnContainer = Color(0xFFFFFFFF)
val DarkWarmBrass = AccentOrange

val DeepTeal = AccentCrimson
val DeepTealContainer = AccentOrange
val DeepTealTint = Color(0x26FF5514)
val DarkTealAccent = AccentOrange
val OnDeepTealContainer = Color.White

// =====================================================================
// MONOCHROME PITCH BLACK DARK TOKENS (ZERO BACKGROUND GRADIENTS)
// =====================================================================
val PitchBlackCanvas = Color(0xFF000000)       // --bg-solid
val DarkGlassSurface = Color(0xD10C0C0C)       // rgba(12, 12, 12, 0.82)
val DarkGlassHover = Color(0xE6141414)         // rgba(20, 20, 20, 0.90)
val DarkSheetSurface = Color(0xF50A0A0A)       // rgba(10, 10, 10, 0.96)
val DarkFrameBorder = Color(0x24FFFFFF)        // rgba(255, 255, 255, 0.14)
val DarkRimBorder = Color(0x1CFFFFFF)          // rgba(255, 255, 255, 0.11)
val DarkCornerGlint = Color(0x2EFFFFFF)        // rgba(255, 255, 255, 0.18)
val DarkPeelShadow = Color(0x14FFFFFF)         // rgba(255, 255, 255, 0.08)
val DarkTextPrimary = Color(0xFFF5F5F5)        // #f5f5f5
val DarkTextSecondary = Color(0xFFA1A1AA)      // #a1a1aa
val DarkTextMuted = Color(0xFF71717A)          // #71717a
val DarkTrackBg = Color(0x17FFFFFF)            // rgba(255, 255, 255, 0.09)

// =====================================================================
// MONOCHROME MINIMAL LIGHT TOKENS (ZERO BACKGROUND GRADIENTS)
// =====================================================================
val MinimalLightCanvas = Color(0xFFF4F5F7)     // --bg-solid
val LightGlassSurface = Color(0xC2FFFFFF)      // rgba(255, 255, 255, 0.76)
val LightGlassHover = Color(0xEBFFFFFF)        // rgba(255, 255, 255, 0.92)
val LightSheetSurface = Color(0xF5FFFFFF)      // rgba(255, 255, 255, 0.96)
val LightFrameBorder = Color(0x1F000000)       // rgba(0, 0, 0, 0.12)
val LightRimBorder = Color(0x14000000)         // rgba(0, 0, 0, 0.08)
val LightCornerGlint = Color(0xF2FFFFFF)       // rgba(255, 255, 255, 0.95)
val LightPeelShadow = Color(0x24000000)        // rgba(0, 0, 0, 0.14)
val LightTextPrimary = Color(0xFF111111)       // #111111
val LightTextSecondary = Color(0xFF52525B)     // #52525b
val LightTextMuted = Color(0xFF71717A)         // #71717a
val LightTrackBg = Color(0x14000000)           // rgba(0, 0, 0, 0.08)

// Legacy surface aliases for compatibility
val ClayCanvas = MinimalLightCanvas
val ClayCardTop = LightGlassSurface
val ClayCardBottom = LightGlassSurface
val ClayInputSurface = Color(0xFFFFFFFF)
val ClaySurfaceContainer = Color(0xFFECEEF2)
val ClaySurfaceHigh = Color(0xFFE4E6EB)
val ClaySurfaceHighest = Color(0xFFDADCE2)

val InkPrimary = LightTextPrimary
val InkSecondary = LightTextSecondary
val InkMuted = LightTextMuted
val HairlineSoft = Color(0xFFD4D4D8)

val DarkClayCanvas = PitchBlackCanvas
val DarkClayCardTop = DarkGlassSurface
val DarkClayCardBottom = DarkGlassSurface
val DarkClayInputSurface = Color(0xFF121212)
val DarkClaySurfaceContainer = Color(0xFF0E0E0E)
val DarkClaySurfaceHigh = Color(0xFF1A1A1A)
val DarkClaySurfaceHighest = Color(0xFF262626)

val DarkInkPrimary = DarkTextPrimary
val DarkInkSecondary = DarkTextSecondary
val DarkInkMuted = DarkTextMuted
val DarkHairlineSoft = Color(0xFF27272A)

// Semantic Status Tokens
val SuccessGreen = Color(0xFF16A34A)
val SuccessBright = Color(0xFF4ADE80)
val SuccessContainer = Color(0xFFDCFCE7)
val DarkSuccessContainer = Color(0xFF052E16)
val SuccessSoftBg = Color(0xFFDCFCE7)
val OnSuccessContainer = Color(0xFF14532D)

val WarningAmber = Color(0xFFEA580C)
val WarningContainer = Color(0xFFFFEDD5)
val DarkWarningContainer = Color(0xFF431407)
val OnWarningContainer = Color(0xFF7C2D12)

val ErrorCrimson = Color(0xFFDC2626)
val ErrorBright = Color(0xFFFCA5A5)
val ErrorContainer = Color(0xFFFEE2E2)
val DarkErrorContainer = Color(0xFF450A0A)
val OnErrorContainer = Color(0xFF991B1B)

// Social Brand Accents
val WhatsAppGreen = Color(0xFF16A34A)
val WhatsAppBright = Color(0xFF4ADE80)
val WhatsAppSoft = Color(0xFFDCFCE7)
val DarkWhatsAppSoft = Color(0xFF052E16)
val InstagramRose = Color(0xFFE1306C)
val YouTubeRed = Color(0xFFDC2626)
val FacebookBlue = Color(0xFF2563EB)

@Immutable
data class ClayPalette(
    val isDark: Boolean,
    val canvas: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val surfaceGlass: Color,
    val surfaceGlassHover: Color,
    val surfaceSheet: Color,
    val frameBorder: Color,
    val rimBorder: Color,
    val cornerGlint: Color,
    val peelShadow: Color,
    val trackBg: Color,
    val inputSurface: Color,
    val inputFocused: Color,
    val dockSurface: Color,
    val divider: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val accentPrimary: Color,
    val accentPrimaryContainer: Color,
    val accentRing: Color,
    val accentGlow: Color,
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
    canvas = MinimalLightCanvas,
    cardTop = LightGlassSurface,
    cardBottom = LightGlassSurface,
    surfaceGlass = LightGlassSurface,
    surfaceGlassHover = LightGlassHover,
    surfaceSheet = LightSheetSurface,
    frameBorder = LightFrameBorder,
    rimBorder = LightRimBorder,
    cornerGlint = LightCornerGlint,
    peelShadow = LightPeelShadow,
    trackBg = LightTrackBg,
    inputSurface = Color(0xC2FFFFFF),
    inputFocused = Color(0xF5FFFFFF),
    dockSurface = LightGlassSurface,
    divider = Color(0x14000000),
    inkPrimary = LightTextPrimary,
    inkSecondary = LightTextSecondary,
    inkMuted = LightTextMuted,
    accentPrimary = AccentOrange,
    accentPrimaryContainer = AccentCrimson,
    accentRing = AccentRingLight,
    accentGlow = AccentGlowLight,
    accentSoftBg = Color(0x1AFF5514),
    accentTeal = AccentCrimson,
    accentBrass = AccentOrange,
    shadowAmbient = Color(0x28000000),
    shadowSpot = Color(0x22000000),
    innerTopHighlight = Color(0xF2FFFFFF),
    innerBottomBevel = Color(0x0D000000),
    successText = SuccessGreen,
    successPillBg = SuccessContainer,
    successPillFg = OnSuccessContainer,
    warningPillBg = WarningContainer,
    warningPillFg = OnWarningContainer,
    errorText = ErrorCrimson,
    errorPillBg = ErrorContainer,
    errorPillFg = OnErrorContainer,
    whatsAppText = WhatsAppGreen,
    whatsAppBg = WhatsAppSoft
)

val DarkClayPalette = ClayPalette(
    isDark = true,
    canvas = PitchBlackCanvas,
    cardTop = DarkGlassSurface,
    cardBottom = DarkGlassSurface,
    surfaceGlass = DarkGlassSurface,
    surfaceGlassHover = DarkGlassHover,
    surfaceSheet = DarkSheetSurface,
    frameBorder = DarkFrameBorder,
    rimBorder = DarkRimBorder,
    cornerGlint = DarkCornerGlint,
    peelShadow = DarkPeelShadow,
    trackBg = DarkTrackBg,
    inputSurface = Color(0xD10C0C0C),
    inputFocused = Color(0xEB141414),
    dockSurface = DarkGlassSurface,
    divider = Color(0x1AFFFFFF),
    inkPrimary = DarkTextPrimary,
    inkSecondary = DarkTextSecondary,
    inkMuted = DarkTextMuted,
    accentPrimary = AccentOrange,
    accentPrimaryContainer = AccentCrimson,
    accentRing = AccentRingDark,
    accentGlow = AccentGlowDark,
    accentSoftBg = Color(0x26FF5514),
    accentTeal = AccentOrange,
    accentBrass = AccentOrange,
    shadowAmbient = Color(0xF2000000),
    shadowSpot = Color(0xF2000000),
    innerTopHighlight = Color(0x24FFFFFF),
    innerBottomBevel = Color(0x10FFFFFF),
    successText = SuccessBright,
    successPillBg = DarkSuccessContainer,
    successPillFg = SuccessBright,
    warningPillBg = DarkWarningContainer,
    warningPillFg = Color(0xFFFDBA74),
    errorText = ErrorBright,
    errorPillBg = DarkErrorContainer,
    errorPillFg = ErrorBright,
    whatsAppText = WhatsAppBright,
    whatsAppBg = DarkWhatsAppSoft
)
