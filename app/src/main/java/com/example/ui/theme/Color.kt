package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Sleek Obsidian Stadium Dark Palette (FotMob / eFootball / FC Mobile aesthetic)
val PitchObsidian = Color(0xFF070B12)       // Deep Stadium Obsidian backdrop
val PitchSurface = Color(0xFF0D1420)        // Calm midnight slate surface (bars / rails)
val PitchCard = Color(0xFF131C2B)           // Soft elevated card surface
val PitchCardElevated = Color(0xFF1A263A)   // Highlighted tonal card surface
val PitchBorder = Color(0xFF23324A)         // Ultra-subtle hairline divider

val EmeraldFloodlight = Color(0xFF00E676)   // Crisp Electric Pitch Green CTA
val EmeraldDim = Color(0xFF0A2E1E)          // Subtle turf tint container
val ChampionshipGold = Color(0xFFF5C542)    // Trophy Gold (stars, target, OVR, badges)
val GoldContainer = Color(0xFF2D240B)       // Warm muted gold container
val CrimsonRed = Color(0xFFFF4D5A)          // Modern alert / red card / derby coral
val CrimsonDim = Color(0xFF33131B)          // Subtle alert tint container
val SkyCyan = Color(0xFF38BDF8)             // Clean sky cyan accent (info / tactics)
val SkyDim = Color(0xFF0E2B42)              // Muted sky container

val ChalkWhite = Color(0xFFF8FAFC)          // Crisp high-contrast primary text
val MutedSlate = Color(0xFF94A3B8)          // Balanced slate secondary text

// Position Line Accent Colors
val OsmAttackBlue = Color(0xFF60A5FA)
val OsmMidfieldGreen = Color(0xFF34D399)
val OsmDefenseAmber = Color(0xFFFBBF24)
val OsmKeeperOrange = Color(0xFFFB923C)

// Rich Broadcast Pitch Turf Colors
val OsmTurfLight = Color(0xFF228B4E)
val OsmTurfDark = Color(0xFF1B7340)

enum class AppVisualTheme(
    val id: String,
    val labelEn: String,
    val labelAr: String,
    val primary: Color,
    val secondary: Color,
    val background: Color,
    val surface: Color
) {
    EMERALD_NIGHT("emerald", "Stadium Dark", "ليالي الملعب", EmeraldFloodlight, ChampionshipGold, PitchObsidian, PitchSurface),
    ROYAL_GOLD("royal_gold", "Champions Gold", "الذهب الملكي", ChampionshipGold, EmeraldFloodlight, Color(0xFF090C12), Color(0xFF121824)),
    MIDNIGHT_BLUE("midnight", "European Night", "ليالي الأبطال", SkyCyan, ChampionshipGold, Color(0xFF060B16), Color(0xFF0C1527)),
    CLASSIC_TURF("classic", "Classic Turf", "أخضر الملاعب", Color(0xFF4ADE80), ChampionshipGold, Color(0xFF06130D), Color(0xFF0C2217))
}
