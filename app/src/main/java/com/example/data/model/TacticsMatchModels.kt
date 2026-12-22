package com.example.data.model

import com.squareup.moshi.JsonClass

enum class Formation(
    val code: String,
    val slots: List<Position>,
    val coords: List<Pair<Float, Float>> // Normalized 0..1 (x across width, y from GK=0.90 to ST=0.12)
) {
    F_4_3_3(
        "4-3-3",
        listOf(Position.GK, Position.LB, Position.CB, Position.CB, Position.RB, Position.CDM, Position.CM, Position.CM, Position.LW, Position.ST, Position.RW),
        listOf(0.5f to 0.90f, 0.16f to 0.72f, 0.38f to 0.75f, 0.62f to 0.75f, 0.84f to 0.72f, 0.50f to 0.56f, 0.30f to 0.44f, 0.70f to 0.44f, 0.18f to 0.22f, 0.50f to 0.14f, 0.82f to 0.22f)
    ),
    F_4_4_2(
        "4-4-2",
        listOf(Position.GK, Position.LB, Position.CB, Position.CB, Position.RB, Position.LW, Position.CM, Position.CM, Position.RW, Position.ST, Position.ST),
        listOf(0.5f to 0.90f, 0.16f to 0.73f, 0.38f to 0.76f, 0.62f to 0.76f, 0.84f to 0.73f, 0.16f to 0.48f, 0.38f to 0.50f, 0.62f to 0.50f, 0.84f to 0.48f, 0.37f to 0.18f, 0.63f to 0.18f)
    ),
    F_4_2_3_1(
        "4-2-3-1",
        listOf(Position.GK, Position.LB, Position.CB, Position.CB, Position.RB, Position.CDM, Position.CDM, Position.LW, Position.CAM, Position.RW, Position.ST),
        listOf(0.5f to 0.90f, 0.16f to 0.73f, 0.38f to 0.76f, 0.62f to 0.76f, 0.84f to 0.73f, 0.36f to 0.57f, 0.64f to 0.57f, 0.18f to 0.34f, 0.50f to 0.35f, 0.82f to 0.34f, 0.50f to 0.14f)
    ),
    F_3_5_2(
        "3-5-2",
        listOf(Position.GK, Position.CB, Position.CB, Position.CB, Position.LB, Position.CDM, Position.CM, Position.CAM, Position.RB, Position.ST, Position.ST),
        listOf(0.5f to 0.90f, 0.26f to 0.75f, 0.50f to 0.77f, 0.74f to 0.75f, 0.12f to 0.52f, 0.36f to 0.56f, 0.64f to 0.54f, 0.50f to 0.37f, 0.88f to 0.52f, 0.37f to 0.16f, 0.63f to 0.16f)
    ),
    F_5_3_2(
        "5-3-2",
        listOf(Position.GK, Position.LB, Position.CB, Position.CB, Position.CB, Position.RB, Position.CM, Position.CDM, Position.CM, Position.ST, Position.ST),
        listOf(0.5f to 0.90f, 0.12f to 0.66f, 0.30f to 0.76f, 0.50f to 0.78f, 0.70f to 0.76f, 0.88f to 0.66f, 0.28f to 0.48f, 0.50f to 0.53f, 0.72f to 0.48f, 0.37f to 0.17f, 0.63f to 0.17f)
    ),
    F_3_4_3(
        "3-4-3",
        listOf(Position.GK, Position.CB, Position.CB, Position.CB, Position.LB, Position.CM, Position.CM, Position.RB, Position.LW, Position.ST, Position.RW),
        listOf(0.5f to 0.90f, 0.26f to 0.75f, 0.50f to 0.77f, 0.74f to 0.75f, 0.14f to 0.50f, 0.38f to 0.53f, 0.62f to 0.53f, 0.86f to 0.50f, 0.18f to 0.22f, 0.50f to 0.14f, 0.82f to 0.22f)
    ),
    F_4_1_4_1(
        "4-1-4-1",
        listOf(Position.GK, Position.LB, Position.CB, Position.CB, Position.RB, Position.CDM, Position.LW, Position.CM, Position.CM, Position.RW, Position.ST),
        listOf(0.5f to 0.90f, 0.16f to 0.73f, 0.38f to 0.76f, 0.62f to 0.76f, 0.84f to 0.73f, 0.50f to 0.60f, 0.16f to 0.39f, 0.38f to 0.42f, 0.62f to 0.42f, 0.84f to 0.39f, 0.50f to 0.14f)
    )
}

enum class PressingIntensity(val labelAr: String, val labelEn: String) {
    LOW("ضغط منخفض", "Low Block"),
    MEDIUM("ضغط متوسط", "Balanced Press"),
    HIGH("ضغط عالي", "High Press"),
    GEGENPRESS("ضغط عكسي فوري", "Gegenpress")
}

enum class PlayingStyle(val labelAr: String, val labelEn: String) {
    POSSESSION("استحواذ وتمرير", "Possession"),
    BALANCED("متوازن", "Balanced"),
    COUNTER("هجمات مرتدة", "Counter-Attack"),
    DIRECT("لعب مباشر وسريع", "Direct Vertical")
}

enum class TempoSetting(val labelAr: String, val labelEn: String) {
    SLOW("بطيء وهادئ", "Slow Control"),
    NORMAL("إيقاع طبيعي", "Normal Tempo"),
    FAST("سريع وخاطف", "High Tempo")
}

enum class WidthSetting(val labelAr: String, val labelEn: String) {
    NARROW("ضيق من العمق", "Narrow Central"),
    BALANCED("متوازن", "Balanced Width"),
    WIDE("واسع على الأطراف", "Wide Flanks")
}

enum class PassingStyle(val labelAr: String, val labelEn: String) {
    SHORT("تمريرات قصيرة", "Short Passing"),
    MIXED("متنوع", "Mixed"),
    LONG("كرات طويلة", "Long Balls")
}

enum class OsmGamePlan(val labelAr: String, val labelEn: String) {
    WING_PLAY("لعب على الأطراف", "Wing Play"),
    PASSING_GAME("لعبة التمريرات", "Passing Game"),
    SHOOT_ON_SIGHT("تسديد من بعيد", "Shoot on Sight"),
    COUNTER_ATTACK("هجمة مرتدة", "Counter-Attack"),
    LONG_BALL("كرات طويلة", "Long Ball")
}

enum class ForwardInstruction(val labelAr: String, val labelEn: String) {
    ATTACK_ONLY("هجوم فقط", "Attack Only"),
    SUPPORT_MIDFIELD("دعم الوسط", "Support Midfield"),
    DROP_DEEP("تراجع عميق", "Drop Deep")
}

enum class MidfieldInstruction(val labelAr: String, val labelEn: String) {
    STAY_IN_POSITION("ثبات في المركز", "Stay in Position"),
    PUSH_FORWARD("اندفاع للهجوم", "Push Forward"),
    PROTECT_DEFENSE("مساندة الدفاع", "Protect Defense")
}

enum class DefenseInstruction(val labelAr: String, val labelEn: String) {
    DEFEND_DEEP("دفاع عميق", "Defend Deep"),
    SUPPORT_MIDFIELD("مساندة الوسط", "Support Midfield"),
    ATTACKING_FULLBACKS("تقدم الأظهرة", "Attacking Fullbacks")
}

enum class TacklingAggression(val labelAr: String, val labelEn: String) {
    CAUTIOUS("حذر", "Cautious"),
    NORMAL("عادي", "Normal"),
    AGGRESSIVE("قوي", "Aggressive"),
    RECKLESS("عنيف", "Reckless")
}

@JsonClass(generateAdapter = true)
data class TacticalPlan(
    val id: String = "default",
    val name: String = "الخطة الأساسية",
    val formation: Formation = Formation.F_4_3_3,
    val pressing: PressingIntensity = PressingIntensity.MEDIUM,
    val style: PlayingStyle = PlayingStyle.BALANCED,
    val tempo: TempoSetting = TempoSetting.NORMAL,
    val width: WidthSetting = WidthSetting.BALANCED,
    val passing: PassingStyle = PassingStyle.MIXED,
    val offsideTrap: Boolean = false,
    val manMarking: Boolean = false,
    val gamePlan: OsmGamePlan = OsmGamePlan.PASSING_GAME,
    val forwardInstruction: ForwardInstruction = ForwardInstruction.ATTACK_ONLY,
    val midfieldInstruction: MidfieldInstruction = MidfieldInstruction.STAY_IN_POSITION,
    val defenseInstruction: DefenseInstruction = DefenseInstruction.DEFEND_DEEP,
    val tackling: TacklingAggression = TacklingAggression.NORMAL,
    val pressingPct: Int = 62,
    val stylePct: Int = 58,
    val tempoPct: Int = 60,
    val cornerAttackRoutine: String = "Near Post Crowd",
    val cornerDefenseRoutine: String = "Zonal + 2 Posts",
    val throwInRoutine: String = "Quick Short",
    val freeKickTakerId: String? = null,
    val penaltyTakerId: String? = null,
    val cornerTakerId: String? = null,
    val captainId: String? = null,
    val starterIds: List<String> = emptyList(),
    val benchIds: List<String> = emptyList(),
    val slotRoles: Map<String, PlayerRole> = emptyMap() // Key = slot index string "0".."10"
)

enum class WeatherType(val labelAr: String, val labelEn: String) {
    CLEAR("صحو ومثالي", "Clear Floodlit Night"),
    RAIN("أمطار غزيرة وانزلاق", "Heavy Rain & Slick Turf"),
    HEAT("حرارة شديدة", "Scorching Heat"),
    SNOW("ثلوج وبرد قارس", "Snow & Freezing Pitch"),
    HUMID("رطوبة عالية", "High Humidity")
}

enum class CameraViewMode(val labelAr: String, val labelEn: String) {
    VIEW_2D("كاميرا تكتيكية 2D", "2D Tactical Broadcast"),
    VIEW_3D("منظور ثلاثي الأبعاد 3D", "3D Broadcast Angle"),
    VIEW_VR("واقع افتراضي VR (جانب الخط)", "VR Touchline / Stands")
}

enum class CommentatorStyle(val labelAr: String, val labelEn: String) {
    ARABIC_HYPE("معلق عربي ناري", "Arabic Hype"),
    TACTICAL("محلل تكتيكي", "Tactical Analyst"),
    BRITISH_CLASSIC("معلق كلاسيكي", "Classic Broadcast"),
    MUTED("صامت", "Muted")
}

enum class MatchBallType(val labelAr: String, val labelEn: String, val speedBoost: Float) {
    LEAGUE_PRO("كرة الدوري الرسمية", "League Official Ball", 1.0f),
    CHAMPIONS_STAR("كرة دوري الأبطال", "Champions Star Ball", 1.05f),
    WORLD_CUP_GOLD("الكرة الذهبية العالمية", "World Finals Gold Ball", 1.08f)
}

enum class TouchlineShout(val labelAr: String, val labelEn: String) {
    NONE("بدون تعليمات", "None"),
    ENCOURAGE("🔥 تشجيع اللاعبين", "🔥 Encourage"),
    DEMAND_MORE("⚡ ضغط وهجوم", "⚡ Demand More"),
    TIGHTEN_UP("🛡️ إغلاق الدفاع", "🛡️ Tighten Up"),
    ALL_OUT_ATTACK("⚔️ هجوم كاسح", "⚔️ Push Forward")
}

enum class MatchMentality(val labelAr: String, val labelEn: String) {
    ULTRA_DEFENSIVE("دفاعي بحت", "Park the Bus"),
    DEFENSIVE("متحفظ", "Cautious"),
    BALANCED("متوازن", "Balanced"),
    ATTACKING("هجومي", "Attacking"),
    ALL_OUT("هجوم شامل", "Overload")
}

enum class MatchEventType {
    GOAL, MISS, WOODWORK, SAVE, YELLOW_CARD, RED_CARD,
    VAR_DISALLOWED, VAR_PENALTY, VAR_RED_UPGRADE,
    PENALTY_SCORED, PENALTY_MISSED, FREE_KICK_GOAL,
    INJURY, SUBSTITUTION, WEATHER_SLIP, CROWD_ROAR
}

@JsonClass(generateAdapter = true)
data class MatchEvent(
    val minute: Int,
    val type: MatchEventType,
    val isHome: Boolean,
    val playerName: String,
    val assistName: String? = null,
    val textAr: String,
    val textEn: String,
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val isHighlight: Boolean = false
)

@JsonClass(generateAdapter = true)
data class PitchDot(
    val playerId: String,
    val name: String,
    val jerseyNumber: Int,
    val isHome: Boolean,
    val x: Float,
    val y: Float,
    val stamina: Float = 1f
)

@JsonClass(generateAdapter = true)
data class RefereeProfile(
    val name: String,
    val nationality: String,
    val strictness: Int, // 1..10
    val isForeign: Boolean = false
)

@JsonClass(generateAdapter = true)
data class LiveMatchState(
    val fixtureId: String,
    val competitionNameAr: String,
    val competitionNameEn: String,
    val stadiumName: String,
    val homeClubId: String,
    val awayClubId: String,
    val homeName: String,
    val awayName: String,
    val homeColorHex: Long,
    val awayColorHex: Long,
    val homeScore: Int = 0,
    val awayScore: Int = 0,
    val minute: Int = 0,
    val isHalfTime: Boolean = false,
    val isFinished: Boolean = false,
    val isDerby: Boolean = false,
    val isFinal: Boolean = false,
    val isKnockout: Boolean = false,
    val isUserHome: Boolean = true,
    val weather: WeatherType = WeatherType.CLEAR,
    val ballType: MatchBallType = MatchBallType.LEAGUE_PRO,
    val referee: RefereeProfile = RefereeProfile("S. Marciniak", "Poland", 6, true),
    val homePossession: Int = 50,
    val homeShots: Int = 0,
    val awayShots: Int = 0,
    val homeShotsOnTarget: Int = 0,
    val awayShotsOnTarget: Int = 0,
    val homeXg: Float = 0f,
    val awayXg: Float = 0f,
    val homePasses: Int = 0,
    val awayPasses: Int = 0,
    val homeTackles: Int = 0,
    val awayTackles: Int = 0,
    val homeCorners: Int = 0,
    val awayCorners: Int = 0,
    val homeFouls: Int = 0,
    val awayFouls: Int = 0,
    val ballX: Float = 0.5f,
    val ballY: Float = 0.5f,
    val prevBallX: Float = 0.5f,
    val prevBallY: Float = 0.5f,
    val dots: List<PitchDot> = emptyList(),
    val events: List<MatchEvent> = emptyList(),
    val shotPoints: List<Pair<Float, Float>> = emptyList(),
    val heatPoints: List<Pair<Float, Float>> = emptyList(),
    val momentumHistory: List<Int> = emptyList(),
    val playerRatings: Map<String, Float> = emptyMap(),
    val playerStamina: Map<String, Int> = emptyMap(),
    val activeShout: TouchlineShout = TouchlineShout.NONE,
    val shoutExpiresMinute: Int = 0,
    val mentality: MatchMentality = MatchMentality.BALANCED,
    val addedTimeMinutes: Int = 3,
    val lastGoalBannerTimer: Int = 0,
    val lastVarBannerTimer: Int = 0,
    val lastGoalScorerId: String = "",
    val lastGoalScorerName: String = "",
    val lastGoalAssistName: String = "",
    val lastGoalMinute: Int = 0,
    val lastGoalIsHome: Boolean = true,
    val flashDecisionPromptAr: String? = null,
    val flashDecisionPromptEn: String? = null,
    val flashDecisionResolved: Boolean = false,
    val manOfTheMatch: String = "",
    val worstPlayerOfMatch: String = "",
    val crowdNoise: Int = 70,
    val subsUsed: Int = 0,
    val isPenaltyShootout: Boolean = false,
    val penRound: Int = 1,
    val penHomeHistory: List<Boolean> = emptyList(),
    val penAwayHistory: List<Boolean> = emptyList(),
    val penaltyShootoutSummary: String? = null,
    val postMatchAnalysisAr: String = "",
    val postMatchAnalysisEn: String = "",
    val commentaryLineAr: String = "صافرة البداية تنطلق الآن وسط أجواء جماهيرية حماسية!",
    val commentaryLineEn: String = "Kick-off! An electric stadium atmosphere greets both sides!"
)
