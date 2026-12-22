package com.example.data.model

import com.squareup.moshi.JsonClass

enum class Continent(val labelAr: String, val labelEn: String) {
    AFRICA("أفريقيا", "Africa"),
    EUROPE("أوروبا", "Europe"),
    ASIA("آسيا", "Asia"),
    SOUTH_AMERICA("أمريكا الجنوبية", "South America"),
    NORTH_AMERICA("أمريكا الشمالية", "North America")
}

enum class KitPattern(val labelAr: String, val labelEn: String) {
    SOLID("لون موحد", "Solid"),
    VERTICAL_STRIPES("مقلم طولي", "Vertical Stripes"),
    HOOPS("مقلم عرضي", "Horizontal Hoops"),
    DIAGONAL_SASH("وشاح مائل", "Diagonal Sash"),
    HALVES("نصفين", "Halves")
}

enum class AiManagerStyle(val labelAr: String, val labelEn: String) {
    ATTACKING("هجومي كاسح", "All-Out Attack"),
    DEFENSIVE("دفاع منظم", "Low-Block Counter"),
    POSSESSION("استحواذ وتيكي تاكا", "Possession Control"),
    GEGENPRESS("ضغط عالي شرس", "Gegenpressing"),
    BALANCED("تكتيكي متوازن", "Balanced Pragmatist")
}

enum class ClimateProfile(val labelAr: String, val labelEn: String) {
    HOT("حار وجاف", "Hot & Dry"),
    RAINY("ممطر وغائم", "Rainy & Wet"),
    SNOWY("بارد ومثلج", "Cold & Snowy"),
    HUMID("رطب ودافئ", "Humid & Tropical"),
    TEMPERATE("معتدل", "Temperate")
}

@JsonClass(generateAdapter = true)
data class StandingRow(
    val clubId: String,
    val played: Int = 0,
    val won: Int = 0,
    val drawn: Int = 0,
    val lost: Int = 0,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0,
    val points: Int = 0,
    val form: List<String> = emptyList() // "W", "D", "L"
) {
    val goalDifference: Int get() = goalsFor - goalsAgainst
}

@JsonClass(generateAdapter = true)
data class League(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val country: String,
    val continent: Continent,
    val tier: Int, // 1, 2, 3
    val reputation: Int, // 20..95
    val foreignPlayerLimit: Int,
    val prizeFirst: Long,
    val prizePerRank: Long,
    val promotionSpots: Int,
    val relegationSpots: Int,
    val promotedToLeagueId: String? = null,
    val relegatedToLeagueId: String? = null,
    val cupNameAr: String,
    val cupNameEn: String,
    val superCupNameAr: String,
    val superCupNameEn: String,
    val climate: ClimateProfile = ClimateProfile.TEMPERATE,
    val clubIds: List<String> = emptyList(),
    val standings: List<StandingRow> = emptyList(),
    val currentMatchday: Int = 1,
    val totalMatchdays: Int = 18,
    val mostTitlesClub: String = "",
    val allTimeTopScorer: String = "",
    val mostTitlesManager: String = ""
)

@JsonClass(generateAdapter = true)
data class TrophyRecord(
    val nameAr: String,
    val nameEn: String,
    val season: Int,
    val competitionType: String
)

@JsonClass(generateAdapter = true)
data class Club(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val shortName: String,
    val leagueId: String,
    val country: String,
    val continent: Continent,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val kitPattern: KitPattern = KitPattern.SOLID,
    val customCrestIndex: Int = 0,
    val stadiumName: String,
    val stadiumCity: String,
    val stadiumCapacity: Int,
    val pitchCondition: Int = 90,
    val reputation: Int, // 18..98
    val transferBudget: Long,
    val wageBudget: Long,
    val cashBalance: Long,
    val ffpDebt: Long = 0L,
    val ffpWarning: Boolean = false,
    val boardExpectationAr: String,
    val boardExpectationEn: String,
    val boardSatisfaction: Int = 72,
    val fanHappiness: Int = 75,
    val ticketPrice: Int = 25,
    val sponsorName: String = "Local Sports Co",
    val sponsorIncomePerSeason: Long = 150_000L,
    val sponsorYearsLeft: Int = 1,
    val stadiumLevel: Int = 1,
    val trainingLevel: Int = 1,
    val medicalLevel: Int = 1,
    val rehabLevel: Int = 1,
    val academyLevel: Int = 1,
    val sportsCityLevel: Int = 0, // Mall, hotel, museum passive income
    val adBoardsCount: Int = 4,
    val privateJetOwned: Boolean = false,
    val feederClubId: String? = null,
    val parentClubId: String? = null,
    val derbyRivalId: String? = null,
    val anthemTitle: String = "Champions March",
    val specialFinalKit: Boolean = false,
    val museumTrophies: List<TrophyRecord> = emptyList(),
    val stadiumStatues: List<String> = emptyList(),
    val aiManagerName: String = "Coach AI",
    val aiManagerStyle: AiManagerStyle = AiManagerStyle.BALANCED,
    val academyRegionUnlocked: List<String> = emptyList(),
    val trainingCampRegion: String? = null,
    val winterGearPurchased: Boolean = false
)

@JsonClass(generateAdapter = true)
data class NationalTeam(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val confederation: Continent,
    val fifaRank: Int,
    val overallRating: Int,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val squadPlayerIds: List<String> = emptyList(),
    val chemistry: Int = 72,
    val managerName: String = "National Coach",
    val isUserManaged: Boolean = false
)

@JsonClass(generateAdapter = true)
data class Fixture(
    val id: String,
    val competitionId: String,
    val competitionNameAr: String,
    val competitionNameEn: String,
    val roundLabel: String,
    val matchday: Int,
    val homeClubId: String,
    val awayClubId: String,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val isPlayed: Boolean = false,
    val isDerby: Boolean = false,
    val isKnockout: Boolean = false,
    val isFinal: Boolean = false,
    val isNationalMatch: Boolean = false,
    val isYouthMatch: Boolean = false,
    val stadiumName: String = ""
)
