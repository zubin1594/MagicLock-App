package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Complete Dark Mode Neo-Brutalism Palette
val ObsidianBg = Color(0xFF09090B)
val CharcoalSurface = Color(0xFF141418)
val CharcoalHigh = Color(0xFF1B1B21)
val ModalOpaqueBg = Color(0xFF0D0D10)
val BrutalBorder = Color(0xFF27272A)
val BrutalBorderStrong = Color(0xFF3F3F46)
val BrutalBackdropScrim = Color(0xD9000000) // rgba(0,0,0,0.85)

// Primary Accents
val GlossyRed = Color(0xFFFF2438)
val GlossyRedTop = Color(0xFFFF4757)
val GlossyRedBottom = Color(0xFFD90429)
val GlossyRedSoft = Color(0xFF2A0D12)

val BrandTeal = Color(0xFF00635D)
val BrandTealDark = Color(0xFF004541)
val BrandTealLight = Color(0xFF0E8A82)
val NeonAqua = Color(0xFF2ED1C6)
val NeonAquaBright = Color(0xFF00F5D4)
val NeonAquaSoft = Color(0xFF0C2624)

// Text Hierarchy (Dark Mode Only)
val PureWhite = Color(0xFFFFFFFF)
val CoolGrey = Color(0xFFA1A1AA)
val MutedGrey = Color(0xFF71717A)

// Semantic Status (High-Contrast Brutalist Dark)
val StatusOkBg = Color(0xFF0A2922)
val StatusOkFg = Color(0xFF00F5D4)
val StatusWarnBg = Color(0xFF2B2006)
val StatusWarnFg = Color(0xFFFBBF24)
val StatusAlertBg = Color(0xFF2F0C12)
val StatusAlertFg = Color(0xFFFF2438)
val StatusInfoBg = Color(0xFF0C1E33)
val StatusInfoFg = Color(0xFF38BDF8)

// Social / Brand Utility Colors
val WhatsAppGreen = Color(0xFF22C55E)
val InstagramRose = Color(0xFFE11D48)
val YouTubeRed = Color(0xFFFF2438)
val FacebookBlue = Color(0xFF3B82F6)
val SlateTeal = Color(0xFF4D8187)

// Compatibility aliases mapped strictly to Dark Mode Neo-Brutalism tokens
val CanvasBg = ObsidianBg
val CardWhite = CharcoalSurface
val CardBorder = BrutalBorder
val SurfaceMuted = CharcoalHigh
val InkPrimary = PureWhite
val InkSecondary = CoolGrey
val AccentAqua = NeonAqua
val EmeraldMint = NeonAquaBright
val EmeraldMintSoft = NeonAquaSoft
val RoyalBlue = Color(0xFF38BDF8)
val ElectricViolet = NeonAqua
val ElectricVioletSoft = NeonAquaSoft
val VibrantIndigo = BrandTeal
val VibrantIndigoSoft = Color(0xFF0E2926)
val SunsetCoral = GlossyRed
val SunsetCoralSoft = GlossyRedSoft
val BerryRose = GlossyRed
val SkyCyan = NeonAqua
val StatusUrgentBg = StatusAlertBg
val StatusUrgentFg = StatusAlertFg
val StatusPaidBg = StatusOkBg
val StatusPaidFg = StatusOkFg
val StatusRenewedBg = StatusInfoBg
val StatusRenewedFg = StatusInfoFg
val StatusPendingBg = StatusWarnBg
val StatusPendingFg = StatusWarnFg
val StatusPartialBg = Color(0xFF1E1B3A)
val StatusPartialFg = Color(0xFFA78BFA)
val StatusHighBg = GlossyRedSoft
val StatusHighFg = GlossyRed

val MultiAccentPalette = listOf(
    NeonAqua,
    GlossyRed,
    Color(0xFF38BDF8),
    Color(0xFFFBBF24),
    Color(0xFFA78BFA),
    BrandTealLight
)
