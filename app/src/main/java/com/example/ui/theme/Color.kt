package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Iconic OSM (المدرب الأفضل) Royal Navy + Action Pitch Green + Trophy Gold Palette
val PitchObsidian = Color(0xFF0A1B36)       // Deep Stadium Royal Navy backdrop
val PitchSurface = Color(0xFF0F274D)        // Rich OSM Navy surface (bars / rails)
val PitchCard = Color(0xFF153463)           // Elevated Cobalt card
val PitchCardElevated = Color(0xFF1C427A)   // Highlighted Cobalt card
val PitchBorder = Color(0xFF2B5A9E)         // Crisp steel-blue hairline border

val EmeraldFloodlight = Color(0xFF22C55E)   // Signature OSM vibrant Pitch Green CTA
val EmeraldDim = Color(0xFF104032)          // Deep turf tint container
val ChampionshipGold = Color(0xFFFFC93C)    // Bright OSM Gold (stars, target, coins, OVR)
val GoldContainer = Color(0xFF3A2F0F)       // Rich amber container
val CrimsonRed = Color(0xFFEF4444)          // Alert / Derby / Red Card coral
val CrimsonDim = Color(0xFF421827)          // Alert tint container
val SkyCyan = Color(0xFF38BDF8)             // OSM Electric Sky (tactics / info / midfield accent)
val SkyDim = Color(0xFF0F3B63)              // Deep sky container

val ChalkWhite = Color(0xFFFFFFFF)          // Crisp high-contrast white text
val MutedSlate = Color(0xFFB4C7E7)          // Soft ice-blue secondary text

// Signature OSM Position Line Colors
val OsmAttackBlue = Color(0xFF3B82F6)
val OsmMidfieldGreen = Color(0xFF22C55E)
val OsmDefenseAmber = Color(0xFFF59E0B)
val OsmKeeperOrange = Color(0xFFF97316)

// Signature OSM Pitch Turf Colors
val OsmTurfLight = Color(0xFF2E9E47)
val OsmTurfDark = Color(0xFF26873C)

enum class AppVisualTheme(
    val id: String,
    val labelEn: String,
    val labelAr: String,
    val primary: Color,
    val secondary: Color,
    val background: Color,
    val surface: Color
) {
    EMERALD_NIGHT("emerald", "Top Manager Navy", "المدرب الأفضل الأزرق", EmeraldFloodlight, ChampionshipGold, PitchObsidian, PitchSurface),
    ROYAL_GOLD("royal_gold", "Champions Gold", "الذهب الملكي", ChampionshipGold, EmeraldFloodlight, Color(0xFF0B1528), Color(0xFF132544)),
    MIDNIGHT_BLUE("midnight", "European Night", "ليالي الأبطال", SkyCyan, ChampionshipGold, Color(0xFF061329), Color(0xFF0C2247)),
    CLASSIC_TURF("classic", "Classic Turf", "أخضر الملاعب", Color(0xFF4ADE80), ChampionshipGold, Color(0xFF0A2417), Color(0xFF103824))
}
