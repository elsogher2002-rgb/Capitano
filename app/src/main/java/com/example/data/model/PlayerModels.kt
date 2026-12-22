package com.example.data.model

import com.squareup.moshi.JsonClass

enum class Position(val code: String, val labelAr: String, val line: Int) {
    GK("GK", "حارس", 0),
    CB("CB", "قلب دفاع", 1),
    LB("LB", "ظهير أيسر", 1),
    RB("RB", "ظهير أيمن", 1),
    CDM("CDM", "ارتكاز", 2),
    CM("CM", "وسط", 2),
    CAM("CAM", "صانع لعب", 2),
    LW("LW", "جناح أيسر", 3),
    RW("RW", "جناح أيمن", 3),
    ST("ST", "مهاجم", 3)
}

enum class PlayerRole(val labelAr: String, val labelEn: String) {
    SWEEPER_KEEPER("حارس ليبرو", "Sweeper Keeper"),
    BALL_PLAYING_CB("مدافع باني لعب", "Ball-Playing CB"),
    STOPPER("مدافع قاطع كرات", "No-Nonsense Stopper"),
    LIBERO("ليبرو حر", "Libero"),
    WING_BACK("ظهير هجومي", "Attacking Wing-Back"),
    INVERTED_FULLBACK("ظهير معكوس", "Inverted Fullback"),
    ANCHOR_MAN("ارتكاز دفاعي", "Anchor Man"),
    BOX_TO_BOX("بوكس تو بوكس", "Box-to-Box"),
    DEEP_PLAYMAKER("صانع لعب متأخر", "Deep-Lying Playmaker"),
    ADVANCED_PLAYMAKER("صانع لعب متقدم", "Advanced Playmaker"),
    INVERTED_WINGER("جناح معكوس", "Inverted Winger"),
    POACHER("قناص أهداف", "Poacher"),
    TARGET_MAN("مهاجم محطة", "Target Man"),
    FALSE_NINE("مهاجم وهمي", "False Nine"),
    COMPLETE_FORWARD("مهاجم شامل", "Complete Forward")
}

enum class PlayerPersonality(val labelAr: String, val labelEn: String) {
    LEADER("قائد بالفطرة", "Natural Leader"),
    CALM("هادي ومتزن", "Calm & Composed"),
    FIERY("عصبي ومقاتل", "Fiery Competitor"),
    REBEL("مشاكس ومتمرد", "Maverick Rebel"),
    PROFESSIONAL("محترف منضبط", "Model Professional"),
    JOKESTER("مرح وخفيف الظل", "Dressing Room Jokester")
}

enum class PlayerTrait(val labelAr: String, val labelEn: String) {
    SKILLFUL("مهاري", "Flair & Skillful"),
    POACHER("قناص", "Clinical Finisher"),
    DEFENSIVE_ROCK("صخرة دفاعية", "Defensive Rock"),
    CAPTAIN_MATERIAL("قائد", "Captain Material"),
    SET_PIECE_MASTER("ملك الكرات الثابتة", "Set-Piece Specialist"),
    WONDERKID("موهبة خارقة", "Wonderkid"),
    LEGEND("أسطورة", "Iconic Legend"),
    CROWD_FAVORITE("معشوق الجماهير", "Crowd Favorite")
}

enum class InjuryType(val labelAr: String, val labelEn: String, val baseWeeks: Int) {
    NONE("سليم", "Fit", 0),
    HAMSTRING_STRAIN("شد في الخلفية", "Hamstring Strain", 2),
    MUSCLE_TEAR("تمزق عضلي", "Muscle Tear", 4),
    ANKLE_FRACTURE("كسر في الكاحل", "Ankle Fracture", 8),
    ACL_TEAR("رباط صليبي", "ACL Tear", 20),
    CHRONIC_KNEE("إصابة مزمنة بالركبة", "Chronic Knee Issue", 5),
    MENTAL_BURNOUT("إرهاق نفسي وضغط", "Mental Burnout", 2)
}

enum class CardTier(val labelAr: String, val labelEn: String, val badgeHex: Long) {
    BRONZE("برونزي", "Bronze", 0xFFCD7F32),
    SILVER("فضي", "Silver", 0xFFC0C9D4),
    GOLD("ذهبي", "Gold", 0xFFF5B82E),
    LEGEND_ICON("أسطوري", "Icon Legend", 0xFF38BDF8)
}

enum class DietPlan(val labelAr: String, val labelEn: String) {
    BALANCED("نظام متوازن", "Balanced Pro Diet"),
    FAT_LOSS("تخسيس ورشاقة", "Lean Fat-Loss"),
    MUSCLE_GAIN("بناء عضلي وقوة", "Strength & Bulk")
}

enum class TrainingFocus(val labelAr: String, val labelEn: String) {
    BALANCED("تطوير شامل", "Balanced Growth"),
    PACE("سرعة وانطلاق", "Pace & Sprint"),
    SHOOTING("إنهاء وتسديد", "Finishing & Shots"),
    PASSING("تمرير ورؤية", "Passing & Vision"),
    DEFENDING("دفاع وتغطية", "Tackling & Marking"),
    PHYSICAL("قوة وتحمل", "Stamina & Strength"),
    NEW_POSITION("تدريب مركز جديد", "New Position Mastery")
}

enum class AgentType(val labelAr: String, val labelEn: String) {
    RESPECTFUL("محترم ومتعاون", "Respectful Partner"),
    GREEDY("طماع ويطلب عمولة", "Hardball Negotiator"),
    TROUBLEMAKER("صانع أزمات", "Media Troublemaker")
}

enum class YouthTier(val labelAr: String, val labelEn: String) {
    FIRST_TEAM("الفريق الأول", "First Team"),
    U21("تحت 21 سنة", "U21 Squad"),
    U19("تحت 19 سنة", "U19 Squad"),
    U17("تحت 17 سنة", "U17 Squad")
}

enum class PostRetirementRole(val labelAr: String, val labelEn: String) {
    NONE("لاعب نشط", "Active Player"),
    MANAGER("مدرب جديد", "Head Coach"),
    ASSISTANT("مساعد مدرب", "Assistant Coach"),
    SCOUT("كشاف مواهب", "Talent Scout"),
    TV_ANALYST("محلل تلفزيوني", "TV Pundit")
}

@JsonClass(generateAdapter = true)
data class Player(
    val id: String,
    val name: String,
    val nationality: String,
    val age: Int,
    val heightCm: Int = 180,
    val weightKg: Int = 75,
    val preferredFoot: String = "RIGHT", // RIGHT or LEFT
    val position: Position,
    val secondaryPosition: Position? = null,
    val overall: Int,
    val potential: Int,
    val pace: Int,
    val shooting: Int,
    val passing: Int,
    val defending: Int,
    val physical: Int,
    val mentality: Int,
    val morale: Int = 78,
    val fitness: Int = 95,
    val sharpness: Int = 82,
    val chemistry: Int = 76,
    val jerseyNumber: Int = 10,
    val clubId: String,
    val loanedFromClubId: String? = null,
    val loanCanPlayAgainstParent: Boolean = true,
    val youthTier: YouthTier = YouthTier.FIRST_TEAM,
    val weeklyWage: Long,
    val contractYearsLeft: Int,
    val marketValue: Long,
    val releaseClause: Long = 0L,
    val sellOnPercent: Int = 0,
    val buyBackPrice: Long = 0L,
    val goalBonus: Long = 500L,
    val cleanSheetBonus: Long = 400L,
    val appearanceBonus: Long = 200L,
    val titleBonus: Long = 5000L,
    val isForeign: Boolean = false,
    val registeredInLeague: Boolean = true,
    val languageFluency: Int = 85,
    val personality: PlayerPersonality = PlayerPersonality.PROFESSIONAL,
    val traits: List<PlayerTrait> = emptyList(),
    val injuryType: InjuryType = InjuryType.NONE,
    val injuryWeeksLeft: Int = 0,
    val isChronicInjury: Boolean = false,
    val yellowCards: Int = 0,
    val suspensionMatches: Int = 0,
    val agentName: String = "Global Sports Agency",
    val agentType: AgentType = AgentType.RESPECTFUL,
    val shoeSponsor: String = "Apex Cleats",
    val wetGroundBoots: Boolean = false,
    val dietPlan: DietPlan = DietPlan.BALANCED,
    val sleepDiscipline: Int = 85,
    val trainingFocus: TrainingFocus = TrainingFocus.BALANCED,
    val mentoringByPlayerId: String? = null,
    val careerGoals: Int = 0,
    val careerAssists: Int = 0,
    val careerApps: Int = 0,
    val seasonGoals: Int = 0,
    val seasonAssists: Int = 0,
    val seasonApps: Int = 0,
    val seasonCleanSheets: Int = 0,
    val averageMatchRating: Float = 6.8f,
    val fanFollowers: Int = 5_000,
    val isWonderkid: Boolean = false,
    val isLegendCard: Boolean = false,
    val isRetired: Boolean = false,
    val postRetirementRole: PostRetirementRole = PostRetirementRole.NONE,
    val clubHistory: List<String> = emptyList(),
    val awards: List<String> = emptyList(),
    val wantsTransfer: Boolean = false,
    val wantsWageRaise: Boolean = false,
    val skinToneIndex: Int = 2,
    val hairStyleIndex: Int = 1,
    val hairColorHex: Long = 0xFF1F1A17,
    val facialHairIndex: Int = 0,
    val isTransferListed: Boolean = false,
    val marketTrend: Int = 0,
    val happinessReasonAr: String = "سعيد ومتحمس مع الفريق",
    val happinessReasonEn: String = "Happy and settled at the club",
    val lastSeasonAvgRating: Float = 6.8f
) {
    val cardTier: CardTier
        get() = when {
            isLegendCard -> CardTier.LEGEND_ICON
            overall >= 78 -> CardTier.GOLD
            overall >= 65 -> CardTier.SILVER
            else -> CardTier.BRONZE
        }
}
