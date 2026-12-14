package com.example.drawingo.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Base colors for Porcelain Gloss (Pure White) & Obsidian Glass (Dark)
val ObsidianBlack = Color(0xFF0E1017)
val MidnightIndigo = Color(0xFF171A24)
val CloudWhite = Color(0xFFFFFFFF)

// Pure White Porcelain Light Tokens
val PorcelainBase = Color(0xFFFFFFFF)
val PorcelainElevated = Color(0xFFFFFFFF)
val AlabasterWell = Color(0xFFF4F6FA)
val MistSurface = Color(0xFFEBEEF5)
val PorcelainBorder = Color(0xFFE3E7F0)
val PorcelainRimStrong = Color(0xFF8B8691)
val InkPrimary = Color(0xFF161924)
val InkMuted = Color(0xFF595D68) // 6.6:1 contrast on #FFFFFF (WCAG AA/AAA)

// Primary Iris Jewel Gloss Gradient Tokens
val IrisGlossTop = Color(0xFF7C5CC4)
val IrisGlossMid = Color(0xFF6342AD)
val IrisGlossBottom = Color(0xFF4E3194)
val IrisSoftTop = Color(0xFFF6F2FE)
val IrisSoftBottom = Color(0xFFE5DAFA)
val IrisRim = Color(0xFFB9A2E8)

// Dark Obsidian Glass Tokens
val ObsidianWell = Color(0xFF212534)
val ObsidianBorder = Color(0xFF2E3447)
val ObsidianInkMuted = Color(0xFFC7CEE0)
val IrisDarkTop = Color(0xFF8F6EE0)
val IrisDarkMid = Color(0xFF6E4BBF)
val IrisDarkBottom = Color(0xFF5837A3)

// Semantic Gloss Tokens
val JadeGlossTop = Color(0xFF22B573)
val JadeGlossBottom = Color(0xFF138A55)
val AmberSoft = Color(0xFFFFF6E5)
val AmberInk = Color(0xFF9A5500)
val CoralGlossTop = Color(0xFFE5484D)
val CoralGlossBottom = Color(0xFFC62A2F)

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
