package com.example.drawingo.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Base colors for Atelier Liquid Ceramic (Pure White) & Obsidian Glass (Dark)
val ObsidianBlack = Color(0xFF0D0F15)
val MidnightIndigo = Color(0xFF161922)
val CloudWhite = Color(0xFFFFFFFF)

// Pure Gallery White Liquid Ceramic Light Tokens
val PorcelainBase = Color(0xFFFFFFFF)
val PorcelainElevated = Color(0xFFFFFFFF)
val AlabasterWell = Color(0xFFF3F6FB)
val MistSurface = Color(0xFFE8EDF5)
val PorcelainBorder = Color(0xFFE1E6F0)
val PorcelainRimStrong = Color(0xFFB5C0D4)
val InkPrimary = Color(0xFF12151E)
val InkMuted = Color(0xFF5A6171) // 6.2:1 contrast on #FFFFFF (WCAG AA/AAA)

// Primary Atelier Obsidian Ceramic Gloss Gradient Tokens (Light Mode Primary)
val ObsidianGlossTop = Color(0xFF363C4E)
val ObsidianGlossMid = Color(0xFF1A1E2A)
val ObsidianGlossBottom = Color(0xFF0B0D14)
val CeramicSoftTop = Color(0xFFF8FAFE)
val CeramicSoftBottom = Color(0xFFE8EEF7)
val CeramicSoftRim = Color(0xFFC7D1E2)

// Technical studio selection blue (crisp on white & stickers without generic purple)
val AtelierSelectionBlue = Color(0xFF2563EB)

// Legacy aliases preserved for source compatibility across modules
val IrisGlossTop = ObsidianGlossTop
val IrisGlossMid = ObsidianGlossMid
val IrisGlossBottom = ObsidianGlossBottom
val IrisSoftTop = CeramicSoftTop
val IrisSoftBottom = CeramicSoftBottom
val IrisRim = CeramicSoftRim

// Dark Obsidian Glass Tokens (Dark Mode Primary becomes Luminous Alabaster Ceramic)
val ObsidianWell = Color(0xFF202431)
val ObsidianBorder = Color(0xFF2E3446)
val ObsidianInkMuted = Color(0xFFC5CCE0)
val IrisDarkTop = Color(0xFFFFFFFF)
val IrisDarkMid = Color(0xFFF0F4FA)
val IrisDarkBottom = Color(0xFFDCE3F0)

// Semantic Gloss Tokens
val JadeGlossTop = Color(0xFF24BD7A)
val JadeGlossBottom = Color(0xFF128C57)
val AmberSoft = Color(0xFFFFF7E6)
val AmberInk = Color(0xFF9A5500)
val CoralGlossTop = Color(0xFFEF4D52)
val CoralGlossBottom = Color(0xFFC9282E)

// Shared studio tokens follow the active Material theme.
@get:Composable
val StudioSurface: Color get() = MaterialTheme.colorScheme.surface

@get:Composable
val StudioOutline: Color get() = MaterialTheme.colorScheme.outlineVariant

@get:Composable
val StudioRimOutline: Color get() = MaterialTheme.colorScheme.outline

@get:Composable
val StudioText: Color get() = MaterialTheme.colorScheme.onSurface

@get:Composable
val StudioMutedText: Color get() = MaterialTheme.colorScheme.onSurfaceVariant

@get:Composable
val StudioControl: Color get() = MaterialTheme.colorScheme.surfaceVariant

val StudioAccent = IrisGlossMid

@get:Composable
val StudioAccentUi: Color get() = MaterialTheme.colorScheme.primary

@get:Composable
val StudioAccentSoft: Color get() = MaterialTheme.colorScheme.primaryContainer

// Material theme aliases
val PrimaryDrawingo = IrisGlossMid
val SecondaryDrawingo = InkPrimary
val TertiaryDrawingo = InkMuted
