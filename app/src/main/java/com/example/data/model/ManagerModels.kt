package com.example.data.model

import com.squareup.moshi.JsonClass

enum class CoachingLicense(
    val level: Int,
    val labelAr: String,
    val labelEn: String,
    val maxClubRep: Int,
    val upgradeCost: Long,
    val requiredWins: Int
) {
    NONE(0, "مدرب مبتدئ (بدون رخصة)", "Grassroots (No License)", 42, 0L, 0),
    C(1, "الرخصة التدريبية C", "UEFA / CAF C License", 56, 15_000L, 5),
    B(2, "الرخصة التدريبية B", "UEFA / CAF B License", 70, 45_000L, 18),
    A(3, "الرخصة التدريبية A", "UEFA / CAF A License", 84, 120_000L, 40),
    PRO(4, "رخصة المحترفين Pro", "Pro Continental License", 100, 300_000L, 75)
}

enum class CelebrationStyle(val labelAr: String, val labelEn: String) {
    KNEE_SLIDE("انزلاق على الركبة", "Knee Slide"),
    FIST_PUMP("قبضة حماسية للجمهور", "Triple Fist Pump"),
    CALM_SALUTE("تحية هادئة", "Calm Tactical Salute"),
    RUN_TO_CORNER("جري جنوني للجمهور", "Touchline Sprint")
}

enum class AngerStyle(val labelAr: String, val labelEn: String) {
    WATER_BOTTLE("ركل زجاجة المياه", "Kick Water Bottle"),
    TOUCHLINE_SHOUT("صراخ على الخط", "Touchline Roar"),
    SILENT_STARE("نظرة غاضبة صامتة", "Ice-Cold Stare"),
    CLIPBOARD_THROW("إلقاء لوحة التكتيك", "Throw Tactics Board")
}

enum class OutfitStyle(val labelAr: String, val labelEn: String) {
    CLASSIC_SUIT("بدلة رسمية سوداء", "Classic Black Suit"),
    SPORT_TRACKSUIT("تريننج رياضي", "Technical Tracksuit"),
    TURTLENECK_COAT("بالطو وبلوفر", "Touchline Overcoat"),
    POLO_CASUAL("تيشيرت بولو أنيق", "Matchday Polo")
}

enum class HairStyle(val labelAr: String, val labelEn: String) {
    SHORT_FADE("شعر قصير عصري", "Short Fade"),
    CLASSIC_SIDE("تسريحة كلاسيك", "Classic Side Part"),
    BUZZ_CUT("حلاقة قصيرة جداً", "Buzz Cut"),
    BALD_TACTICIAN("أصلع (ستايل التكتيكي)", "Bald Mastermind"),
    CURLY("شعر كيرلي", "Curly Volume")
}

enum class ManagerPhilosophy(val labelAr: String, val labelEn: String, val bonusAr: String, val bonusEn: String) {
    TACTICIAN("عقلية تكتيكية", "Tactical Brain", "+8 تكتيك", "+8 Tactics"),
    MOTIVATOR("محفّز وقائد", "Charismatic Leader", "+8 تحفيز", "+8 Motivation"),
    SCOUT("صائد المواهب", "Talent Spotter", "+8 كشافين", "+8 Scouting"),
    BALANCED("مدرب شامل", "Balanced Boss", "+2 كل المهارات", "+2 All Skills")
}

@JsonClass(generateAdapter = true)
data class ManagerAppearance(
    val skinToneIndex: Int = 2,
    val hairStyle: HairStyle = HairStyle.SHORT_FADE,
    val hairColorHex: Long = 0xFF1F1A17,
    val outfitStyle: OutfitStyle = OutfitStyle.CLASSIC_SUIT,
    val suitColorHex: Long = 0xFF141E2B,
    val celebrationStyle: CelebrationStyle = CelebrationStyle.FIST_PUMP,
    val angerStyle: AngerStyle = AngerStyle.TOUCHLINE_SHOUT,
    val customAvatarUri: String? = null
)

@JsonClass(generateAdapter = true)
data class ManagerSkills(
    val tactics: Int = 35,
    val motivation: Int = 35,
    val management: Int = 35,
    val scouting: Int = 35
)

@JsonClass(generateAdapter = true)
data class CvEntry(
    val season: Int,
    val clubId: String,
    val clubNameAr: String,
    val clubNameEn: String,
    val leagueNameAr: String,
    val leagueNameEn: String,
    val matches: Int,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val finalPosition: Int,
    val trophiesWon: List<String> = emptyList(),
    val noteAr: String = "",
    val noteEn: String = ""
)

@JsonClass(generateAdapter = true)
data class ManagerCareerStats(
    val matches: Int = 0,
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0,
    val goalsFor: Int = 0,
    val goalsAgainst: Int = 0,
    val trophies: Int = 0,
    val derbyWins: Int = 0,
    val currentWinStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val biggestWinMargin: Int = 0,
    val biggestWinScore: String = "-",
    val worldCupsWon: Int = 0,
    val continentalCupsWon: Int = 0
)

@JsonClass(generateAdapter = true)
data class ManagerProfile(
    val id: String,
    val name: String,
    val age: Int = 34,
    val nationality: String,
    val appearance: ManagerAppearance = ManagerAppearance(),
    val reputation: Int = 0, // Starts at 0!
    val rating: Int = 45, // 1..99
    val license: CoachingLicense = CoachingLicense.NONE,
    val skills: ManagerSkills = ManagerSkills(),
    val personalBank: Long = 25_000L,
    val weeklySalary: Long = 800L,
    val contractYearsLeft: Int = 2,
    val releaseClause: Long = 50_000L,
    val languagesSpoken: List<String> = listOf("Arabic", "English"),
    val titlesUnlocked: List<String> = emptyList(),
    val charityName: String = "",
    val charityDonated: Long = 0L,
    val charityKidsHelped: Int = 0,
    val skillPoints: Int = 2,
    val stats: ManagerCareerStats = ManagerCareerStats(),
    val cvHistory: List<CvEntry> = emptyList(),
    val isRetired: Boolean = false,
    val touchlineBanMatches: Int = 0,
    val familyProfileName: String = "Player 1"
)

@JsonClass(generateAdapter = true)
data class HallOfFameEntry(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val nationality: String,
    val trophies: Int,
    val wins: Int,
    val reputation: Int,
    val isUser: Boolean = false,
    val era: String = "Modern"
)

@JsonClass(generateAdapter = true)
data class JobOffer(
    val id: String,
    val clubId: String,
    val clubNameAr: String,
    val clubNameEn: String,
    val leagueNameAr: String,
    val leagueNameEn: String,
    val country: String,
    val clubReputation: Int,
    val weeklySalary: Long,
    val transferBudget: Long,
    val wageBudget: Long,
    val boardGoalAr: String,
    val boardGoalEn: String,
    val contractYears: Int,
    val requiredLicense: CoachingLicense,
    val isNationalTeam: Boolean = false,
    val isVacantApplication: Boolean = false,
    val expiresWeek: Int = 0,
    val daysRemaining: Int = 3,
    val triggerReasonAr: String = "",
    val triggerReasonEn: String = ""
)

@JsonClass(generateAdapter = true)
data class ManagerTransferNews(
    val id: String,
    val week: Int,
    val season: Int,
    val managerName: String,
    val fromClub: String,
    val toClub: String,
    val headlineAr: String,
    val headlineEn: String
)
