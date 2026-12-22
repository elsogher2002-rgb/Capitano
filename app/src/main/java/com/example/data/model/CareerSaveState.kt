package com.example.data.model

import com.squareup.moshi.JsonClass

enum class GameMode(val labelAr: String, val labelEn: String) {
    CAREER("المسيرة الكاملة (من الصفر)", "Full Career Mode"),
    CREATE_CLUB("اصنع ناديك الخاص", "Create Your Club"),
    FANTASY_DRAFT("مسودة الأحلام Fantasy Draft", "Fantasy Draft"),
    CHALLENGE("طور التحديات والإنقاذ", "Challenge Scenarios"),
    HISTORIC_REPLAY("إعادة الماتشات التاريخية", "Historic Match Replay"),
    PASS_AND_PLAY("تحدي الأصدقاء / العائلة (نفس الجهاز)", "Local Pass & Play")
}

@JsonClass(generateAdapter = true)
data class StaffMember(
    val id: String,
    val name: String,
    val role: StaffRole,
    val rating: Int,
    val weeklyWage: Long,
    val nationality: String,
    val isAcademyGraduate: Boolean = false,
    val formerPlayer: Boolean = false
)

enum class StaffRole(val labelAr: String, val labelEn: String) {
    ASSISTANT("مساعد مدرب", "Assistant Manager"),
    GK_COACH("مدرب حراس مرمى", "Goalkeeper Coach"),
    FITNESS_COACH("مدرب لياقة بدنية", "Fitness Coach"),
    SET_PIECE_COACH("مدرب كرات ثابتة", "Set-Piece Coach"),
    DOCTOR("طبيب النادي", "Club Doctor"),
    NUTRITIONIST("أخصائي تغذية", "Nutritionist"),
    PSYCHOLOGIST("دكتور نفسي", "Sports Psychologist"),
    PERFORMANCE_ANALYST("محلل أداء", "Performance Analyst")
}

@JsonClass(generateAdapter = true)
data class Scout(
    val id: String,
    val name: String,
    val continent: Continent,
    val judgingAbility: Int,
    val judgingPotential: Int,
    val targetAttribute: String = "WONDERKID",
    val trackingPlayerId: String? = null,
    val weeksRemaining: Int = 0
)

@JsonClass(generateAdapter = true)
data class TransferOffer(
    val id: String,
    val playerId: String,
    val playerName: String,
    val fromClubId: String,
    val toClubId: String,
    val fee: Long,
    val installments: Long = 0L,
    val performanceBonus: Long = 0L,
    val sellOnPercent: Int = 0,
    val buyBackPrice: Long = 0L,
    val swapPlayerId: String? = null,
    val loanBackSeason: Boolean = false,
    val isIncomingToUser: Boolean = false,
    val status: String = "PENDING" // PENDING, ACCEPTED, REJECTED
)

@JsonClass(generateAdapter = true)
data class LoanDeal(
    val id: String,
    val playerId: String,
    val playerName: String,
    val fromClubId: String,
    val toClubId: String,
    val optionToBuyFee: Long = 0L,
    val mustPlayStarter: Boolean = true,
    val cannotPlayAgainstParent: Boolean = true,
    val seasonsLeft: Int = 1
)

enum class MessageSenderType(val labelAr: String, val labelEn: String) {
    PLAYER("لاعب", "Player"),
    AGENT("وكيل لاعبين", "Agent"),
    BOARD("مجلس الإدارة", "Board"),
    ANALYST("محلل أداء", "Analyst"),
    RIVAL_MANAGER("مدرب منافس", "Manager"),
    MEDIA("صحافة", "Press")
}

@JsonClass(generateAdapter = true)
data class InboxMessage(
    val id: String,
    val senderName: String,
    val senderType: MessageSenderType,
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val week: Int,
    val isRead: Boolean = false,
    val actionType: String = "NONE", // RUMOR_RESPONSE, DRESSING_ROOM_DISPUTE, WAGE_REQUEST, REFEREE_CRITICISM, SPONSOR_OFFER
    val relatedId: String? = null
)

@JsonClass(generateAdapter = true)
data class NewsArticle(
    val id: String,
    val week: Int,
    val season: Int,
    val headlineAr: String,
    val headlineEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val category: String = "GENERAL"
)

@JsonClass(generateAdapter = true)
data class SocialPost(
    val id: String,
    val handle: String,
    val authorName: String,
    val textAr: String,
    val textEn: String,
    val likes: Int,
    val isPositive: Boolean = true,
    val week: Int
)

@JsonClass(generateAdapter = true)
data class SponsorOffer(
    val id: String,
    val companyName: String,
    val incomePerSeason: Long,
    val years: Int,
    val bonusRequirementAr: String,
    val bonusRequirementEn: String,
    val tier: Int
)

@JsonClass(generateAdapter = true)
data class WeeklyTrainingPlan(
    val focus: String = "BALANCED", // ATTACK, DEFENSE, FITNESS, RECOVERY, SET_PIECES
    val intensity: Int = 2, // 1=Light, 2=Normal, 3=Heavy
    val cancelledDueToWeather: Boolean = false,
    val closedCampActive: Boolean = false
)

@JsonClass(generateAdapter = true)
data class Achievement(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
    val unlocked: Boolean = false,
    val unlockedSeason: Int? = null
)

@JsonClass(generateAdapter = true)
data class DailyChallenge(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val rewardCash: Long,
    val rewardRep: Int,
    val completed: Boolean = false,
    val isWeekly: Boolean = false
)

@JsonClass(generateAdapter = true)
data class PredictionMatch(
    val id: String,
    val homeName: String,
    val awayName: String,
    val predictedOutcome: String? = null, // HOME, DRAW, AWAY
    val actualOutcome: String? = null,
    val settled: Boolean = false
)

@JsonClass(generateAdapter = true)
data class DocumentaryMoment(
    val season: Int,
    val titleAr: String,
    val titleEn: String,
    val detailAr: String,
    val detailEn: String
)

@JsonClass(generateAdapter = true)
data class SeasonAward(
    val season: Int,
    val leagueName: String,
    val bestManager: String,
    val bestPlayer: String,
    val topScorer: String,
    val bestGoalkeeper: String,
    val goldenBoy: String,
    val teamOfSeasonSummary: String
)

@JsonClass(generateAdapter = true)
data class CareerSaveState(
    val slotId: Int = 1,
    val slotName: String = "Career 1",
    val lastSavedMillis: Long = System.currentTimeMillis(),
    val gameMode: GameMode = GameMode.CAREER,
    val starterCandidateClubIds: List<String> = emptyList(),
    val hasSelectedStarterClub: Boolean = false,
    val manager: ManagerProfile,
    val activeClubId: String = "",
    val activeNationalTeamId: String? = null,
    val seasonNumber: Int = 1,
    val currentWeek: Int = 1,
    val transferWindowOpen: Boolean = true,
    val isDeadlineDay: Boolean = false,
    val leagues: List<League> = emptyList(),
    val clubs: List<Club> = emptyList(),
    val players: List<Player> = emptyList(),
    val nationalTeams: List<NationalTeam> = emptyList(),
    val fixtures: List<Fixture> = emptyList(),
    val tactics: TacticalPlan = TacticalPlan(),
    val savedTactics: List<TacticalPlan> = emptyList(),
    val staff: List<StaffMember> = emptyList(),
    val scouts: List<Scout> = emptyList(),
    val shortlistPlayerIds: List<String> = emptyList(),
    val inbox: List<InboxMessage> = emptyList(),
    val news: List<NewsArticle> = emptyList(),
    val socialFeed: List<SocialPost> = emptyList(),
    val pendingJobOffers: List<JobOffer> = emptyList(),
    val managerMovements: List<ManagerTransferNews> = emptyList(),
    val transferOffers: List<TransferOffer> = emptyList(),
    val loanDeals: List<LoanDeal> = emptyList(),
    val sponsorOffers: List<SponsorOffer> = emptyList(),
    val weeklyTraining: WeeklyTrainingPlan = WeeklyTrainingPlan(),
    val achievements: List<Achievement> = emptyList(),
    val dailyChallenges: List<DailyChallenge> = emptyList(),
    val predictions: List<PredictionMatch> = emptyList(),
    val predictionPoints: Int = 0,
    val documentaryMoments: List<DocumentaryMoment> = emptyList(),
    val seasonAwards: List<SeasonAward> = emptyList(),
    val hallOfFame: List<HallOfFameEntry> = emptyList(),
    val managerRelationships: Map<String, Int> = emptyMap(), // otherClubId -> -100..+100
    val coachAcademyGraduates: List<StaffMember> = emptyList(),
    val activeBallType: MatchBallType = MatchBallType.LEAGUE_PRO,
    val preSeasonTourRegion: String? = null,
    val preSeasonCompleted: Boolean = false,
    val domesticCupStage: String = "Quarter-Final",
    val continentalCupStage: String = "Group Stage",
    val clubWorldCupStage: String = "32-Team Groups",
    val worldCupStage: String = "48-Team Qualifiers",
    val antiCheatToken: Long = 774921L,
    val quizScore: Int = 0,
    val isSacked: Boolean = false,
    val retiredCelebrationShown: Boolean = false,
    val secondManagerSlotId: String? = null,
    val pressConferenceWeekCompleted: Int = 0,
    val weeksAtCurrentClub: Int = 0,
    val offersReceivedThisSeason: Int = 0,
    val offerCooldownUntilWeek: Int = 0,
    val rejectedClubIdsThisSeason: List<String> = emptyList(),
    val megaClubOfferedInCareer: Boolean = false,
    val scoutReportPlayerIds: List<String> = emptyList()
)
