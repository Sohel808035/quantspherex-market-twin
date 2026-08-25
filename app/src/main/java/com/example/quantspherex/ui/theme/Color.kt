package com.example.quantspherex.ui.theme

import androidx.compose.ui.graphics.Color

// ── Premium Dark Luxury Theme (Apple Wallet / TradingView / Bloomberg) ────────
val PremiumBg    = Color(0xFF07111F)    // Deep midnight navy
val GlassSurface = Color(0x14FFFFFF)    // 8% white — glass fill
val GlassBorder  = Color(0x1FFFFFFF)    // 12% white — glass border
val CardSurface  = Color(0xFF0D1A2E)    // Elevated card surface
val CardVariant  = Color(0xFF0A1526)    // Secondary card surface

// ── Mint Accent Scale ─────────────────────────────────────────────────────────
val MintAccent   = Color(0xFF19E6B3)    // Primary mint (#19E6B3)
val MintBg       = Color(0x1419E6B3)    // 8% mint — badge backgrounds
val MintGlow     = Color(0x4019E6B3)    // 25% mint — glowing circles & active tabs
val MintBright   = Color(0x6619E6B3)    // 40% mint — hover states

// ── Negative Red ──────────────────────────────────────────────────────────────
val NegativeRed  = Color(0xFFFF5757)    // Loss / negative red
val NegativeBg   = Color(0x14FF5757)    // 8% red — loss backgrounds

// ── Compatibility Aliases (used across all existing screens) ──────────────────
val GrowwGreen   = MintAccent
val GrowwGreenBg = MintBg
val GrowwRed     = NegativeRed
val GrowwRedBg   = NegativeBg
val Background   = PremiumBg
val Surface      = CardSurface
val SurfaceVariant = CardVariant
val SurfaceBorder  = GlassBorder
val Primary      = MintAccent
val Success      = MintAccent
val Danger       = NegativeRed

// ── Text Scale (white-based opacity) ─────────────────────────────────────────
val TextWhite    = Color(0xFFFFFFFF)
val TextGray     = Color(0x99FFFFFF)    // 60% white — secondary text
val TextMuted    = Color(0x4DFFFFFF)    // 30% white — muted labels

// ── Legacy Tokens ─────────────────────────────────────────────────────────────
val GlassWhite       = GlassSurface
val GlassGreen       = MintBg
val OnSurfaceVariant = Color(0xFFCBD5E1)
val Outline          = GlassBorder
