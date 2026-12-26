package com.example.viewmodel

import com.example.data.model.*
import com.example.data.world.WorldGenerator
import com.example.engine.CareerEngine
import kotlin.math.max
import kotlin.random.Random

object GameActions {

    fun upgradeManagerSkill(state: CareerSaveState, skillKey: String): CareerSaveState {
        if (state.manager.skillPoints <= 0) return state
        val s = state.manager.skills
        val updated = when (skillKey) {
            "tactics" -> s.copy(tactics = (s.tactics + 3).coerceAtMost(99))
            "motivation" -> s.copy(motivation = (s.motivation + 3).coerceAtMost(99))
            "management" -> s.copy(management = (s.management + 3).coerceAtMost(99))
            else -> s.copy(scouting = (s.scouting + 3).coerceAtMost(99))
        }
        return state.copy(
            manager = state.manager.copy(
                skills = updated,
                skillPoints = state.manager.skillPoints - 1,
                rating = (state.manager.rating + 1).coerceAtMost(99)
            )
        )
    }

    fun upgradeCoachingLicense(state: CareerSaveState): Pair<CareerSaveState, String?> {
        val next = when (state.manager.license) {
            CoachingLicense.NONE -> CoachingLicense.C
            CoachingLicense.C -> CoachingLicense.B
            CoachingLicense.B -> CoachingLicense.A
            CoachingLicense.A -> CoachingLicense.PRO
            CoachingLicense.PRO -> return state to "Already Pro License!"
        }
        if (state.manager.stats.wins < next.requiredWins) {
            return state to "Need ${next.requiredWins} career wins (currently ${state.manager.stats.wins})"
        }
        if (state.manager.personalBank < next.upgradeCost) {
            return state to "Need ${CareerEngine.formatMoney(next.upgradeCost)} in personal bank"
        }
        val ach = if (next == CoachingLicense.PRO) {
            state.achievements.map { if (it.id == "ach_4") it.copy(unlocked = true, unlockedSeason = state.seasonNumber) else it }
        } else state.achievements

        return state.copy(
            manager = state.manager.copy(
                license = next,
                personalBank = state.manager.personalBank - next.upgradeCost,
                reputation = (state.manager.reputation + 150).coerceAtMost(10000),
                rating = (state.manager.rating + 4).coerceAtMost(99)
            ),
            achievements = ach
        ) to null
    }

    fun acceptJobOffer(state: CareerSaveState, offer: JobOffer): CareerSaveState {
        if (offer.isNationalTeam) {
            val nts = state.nationalTeams.map {
                if (it.id == offer.clubId) it.copy(isUserManaged = true, managerName = state.manager.name) else it.copy(isUserManaged = false)
            }
            return state.copy(
                activeNationalTeamId = offer.clubId,
                nationalTeams = nts,
                pendingJobOffers = state.pendingJobOffers.filterNot { it.id == offer.id },
                inbox = state.inbox.map { msg ->
                    if (msg.actionType == "JOB_OFFER" && msg.relatedId == offer.id) msg.copy(isRead = true, actionType = "DONE") else msg
                },
                news = listOf(
                    NewsArticle("nt_${offer.clubId}", state.currentWeek, state.seasonNumber,
                        "${state.manager.name} مدرباً لـ${offer.clubNameAr}!",
                        "${state.manager.name} Named Head Coach of ${offer.clubNameEn}!",
                        "تعاقد رسمي لتدريب المنتخب بجانب مسيرتك.", "Official appointment to lead the national side.")
                ) + state.news
            )
        }

        val newClub = state.clubs.firstOrNull { it.id == offer.clubId } ?: return state
        val newTactics = WorldGenerator.buildBestTacticsForClub(newClub.id, state.players)
        val cvEntry = if (state.activeClubId.isNotBlank()) {
            val oldClub = state.clubs.firstOrNull { it.id == state.activeClubId }
            val oldLeague = oldClub?.let { oc -> state.leagues.firstOrNull { it.id == oc.leagueId } }
            oldClub?.let {
                CvEntry(state.seasonNumber, it.id, it.nameAr, it.nameEn, oldLeague?.nameAr ?: "", oldLeague?.nameEn ?: "",
                    state.manager.stats.matches, state.manager.stats.wins, state.manager.stats.draws, state.manager.stats.losses, 1, emptyList(), "Transferred mid-career")
            }
        } else null

        return state.copy(
            activeClubId = newClub.id,
            hasSelectedStarterClub = true,
            isSacked = false,
            weeksAtCurrentClub = 0,
            tactics = newTactics,
            pendingJobOffers = emptyList(),
            inbox = state.inbox.map { msg ->
                if (msg.actionType == "JOB_OFFER") msg.copy(isRead = true, actionType = "DONE") else msg
            },
            manager = state.manager.copy(
                weeklySalary = offer.weeklySalary,
                contractYearsLeft = offer.contractYears,
                releaseClause = offer.weeklySalary * 40L,
                cvHistory = if (cvEntry != null) state.manager.cvHistory + cvEntry else state.manager.cvHistory
            ),
            news = listOf(
                NewsArticle("move_${newClub.id}_${state.currentWeek}", state.currentWeek, state.seasonNumber,
                    "رسمياً: ${state.manager.name} يتولى قيادة ${newClub.nameAr}!",
                    "OFFICIAL: ${state.manager.name} Takes Over at ${newClub.nameEn}!",
                    "صفقة مدوية براتب أسبوعي ${CareerEngine.formatMoney(offer.weeklySalary)}.",
                    "Major managerial move with ${CareerEngine.formatMoney(offer.transferBudget)} transfer warchest.")
            ) + state.news
        )
    }

    fun resignFromClub(state: CareerSaveState): CareerSaveState {
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return state
        val league = state.leagues.firstOrNull { it.id == club.leagueId }
        val finalPos = league?.standings
            ?.sortedWith(compareByDescending<StandingRow> { it.points }.thenByDescending { it.goalDifference }.thenByDescending { it.goalsFor })
            ?.indexOfFirst { it.clubId == club.id }
            ?.takeIf { it >= 0 }?.plus(1) ?: 1

        val cvEntry = CvEntry(
            season = state.seasonNumber,
            clubId = club.id,
            clubNameAr = club.nameAr,
            clubNameEn = club.nameEn,
            leagueNameAr = league?.nameAr ?: "",
            leagueNameEn = league?.nameEn ?: "",
            matches = state.manager.stats.matches,
            wins = state.manager.stats.wins,
            draws = state.manager.stats.draws,
            losses = state.manager.stats.losses,
            finalPosition = finalPos,
            trophiesWon = emptyList(),
            noteAr = "استقالة",
            noteEn = "Resigned"
        )

        val newsItem = NewsArticle(
            id = "resign_${club.id}_s${state.seasonNumber}_w${state.currentWeek}",
            week = state.currentWeek,
            season = state.seasonNumber,
            headlineAr = "عاجل: ${state.manager.name} يقدم استقالته من تدريب ${club.nameAr}!",
            headlineEn = "BREAKING: ${state.manager.name} Resigns as ${club.nameEn} Manager!",
            bodyAr = "المدرب أصبح حراً الآن ومستعد لتلقي عروض الأندية حول العالم.",
            bodyEn = "The manager is now a free agent and open to new offers across world football.",
            category = "MANAGER"
        )

        val inboxItem = InboxMessage(
            id = "msg_resign_${state.seasonNumber}_${state.currentWeek}",
            senderName = "إدارة ${club.nameAr}",
            senderType = MessageSenderType.BOARD,
            titleAr = "تم قبول استقالتك من ${club.nameAr}",
            titleEn = "Resignation Accepted by ${club.nameEn}",
            bodyAr = "نتمنى لك التوفيق في خطوتك القادمة. يمكنك اختيار نادٍ جديد الآن من قسم الوظائف.",
            bodyEn = "We wish you the best in your next chapter. Review new club offers in the Jobs Hub.",
            week = state.currentWeek
        )

        val clearedState = state.copy(
            activeClubId = "",
            isSacked = false,
            weeksAtCurrentClub = 0,
            pendingJobOffers = emptyList(),
            offerCooldownUntilWeek = 0,
            manager = state.manager.copy(
                weeklySalary = 0L,
                contractYearsLeft = 0,
                releaseClause = 0L,
                cvHistory = state.manager.cvHistory + cvEntry
            ),
            news = (listOf(newsItem) + state.news).take(40),
            inbox = (listOf(inboxItem) + state.inbox).take(35)
        )

        return CareerEngine.evaluateJobOffers(
            state = clearedState,
            trigger = CareerEngine.JobOfferTrigger.WINTER_WINDOW,
            bypassStartAndTenure = true
        )
    }

    fun rejectJobOffer(state: CareerSaveState, offerId: String): CareerSaveState {
        val offer = state.pendingJobOffers.firstOrNull { it.id == offerId }
        val blocked = if (offer != null) (state.rejectedClubIdsThisSeason + offer.clubId).distinct() else state.rejectedClubIdsThisSeason
        return state.copy(
            pendingJobOffers = state.pendingJobOffers.filterNot { it.id == offerId },
            rejectedClubIdsThisSeason = blocked,
            offerCooldownUntilWeek = max(state.offerCooldownUntilWeek, state.currentWeek + 7),
            inbox = state.inbox.map { msg ->
                if (msg.actionType == "JOB_OFFER" && msg.relatedId == offerId) {
                    msg.copy(isRead = true, actionType = "JOB_OFFER_DECLINED")
                } else msg
            }
        )
    }

    sealed class ClubBidOutcome {
        data class Accepted(val agreedFee: Long, val messageAr: String, val messageEn: String) : ClubBidOutcome()
        data class CounterOffer(val demandedFee: Long, val messageAr: String, val messageEn: String) : ClubBidOutcome()
        data class Rejected(val reasonAr: String, val reasonEn: String) : ClubBidOutcome()
    }

    data class PlayerContractDemand(
        val demandedWage: Long,
        val minClubRepRequired: Int,
        val isReputationOk: Boolean,
        val isBudgetOk: Boolean,
        val blockerAr: String? = null,
        val blockerEn: String? = null
    )

    fun evaluateClubBid(
        state: CareerSaveState,
        playerId: String,
        offerFee: Long,
        swapPlayerId: String? = null,
        isLoan: Boolean = false
    ): ClubBidOutcome {
        val club = state.clubs.firstOrNull { it.id == state.activeClubId }
            ?: return ClubBidOutcome.Rejected("لا يوجد نادٍ نشط", "No active club")
        val league = state.leagues.firstOrNull { it.id == club.leagueId }
        val target = state.players.firstOrNull { it.id == playerId }
            ?: return ClubBidOutcome.Rejected("اللاعب غير موجود", "Player not found")

        val squadCount = state.players.count { it.clubId == club.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
        if (squadCount >= 32) {
            return ClubBidOutcome.Rejected(
                "قائمة الفريق ممتلئة (32/32) — بع لاعباً أولاً لإتاحة مكان.",
                "Squad is full (32/32) — sell a player first."
            )
        }
        if (target.isForeign && league != null) {
            val currentForeign = state.players.count { it.clubId == club.id && it.isForeign && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
            if (currentForeign >= league.foreignPlayerLimit) {
                return ClubBidOutcome.Rejected(
                    "اكتمل عدد اللاعبين الأجانب (${league.foreignPlayerLimit}/${league.foreignPlayerLimit}) في ${league.nameAr}.",
                    "Foreign limit reached (${league.foreignPlayerLimit} max in ${league.nameEn})."
                )
            }
        }
        if (target.clubId == "FREE_AGENT") {
            return ClubBidOutcome.Accepted(
                0L,
                "اللاعب حر بدون نادٍ ($0 رسوم انتقال) — تفاوض مباشرة على الراتب والعقد!",
                "Free Agent ($0 fee) — proceed directly to personal contract & wage talks!"
            )
        }
        if (!state.transferWindowOpen && !target.isLegendCard) {
            return ClubBidOutcome.Rejected(
                "نافذة الانتقالات مغلقة حالياً (الصيفية: أغسطس W1–W4 • الشتوية: يناير W16–W19) — التعاقد مع الأحرار متاح طوال العام.",
                "Transfer window is closed (Summer: Aug W1–W4, Winter: Jan W16–W19) — Free Agents remain available year-round."
            )
        }
        if (!isLoan && offerFee > club.transferBudget) {
            return ClubBidOutcome.Rejected(
                "ميزانية الانتقالات لا تكفي (المتاح ${CareerEngine.formatMoney(club.transferBudget)}).",
                "Insufficient transfer budget (available ${CareerEngine.formatMoney(club.transferBudget)})."
            )
        }
        val seller = state.clubs.firstOrNull { it.id == target.clubId }
        if (isLoan) {
            return if (target.overall >= 83 && club.reputation < 72) {
                ClubBidOutcome.Rejected(
                    "يرفض ${seller?.nameAr ?: "النادي"} إعارة نجم كبير لنادٍ سمعته أقل من المطلوب.",
                    "${seller?.nameEn ?: "Club"} refuses to loan an elite star to a lower-reputation side."
                )
            } else {
                ClubBidOutcome.Accepted(
                    0L,
                    "وافق ${seller?.nameAr ?: "النادي"} على الإعارة! تفاوض الآن مع اللاعب على الراتب.",
                    "${seller?.nameEn ?: "Club"} agreed to a loan! Now negotiate wages with the player."
                )
            }
        }

        val swapPlayer = swapPlayerId?.let { id -> state.players.firstOrNull { it.id == id } }
        val swapVal = swapPlayer?.marketValue ?: 0L
        val mult = when {
            target.isLegendCard -> 1.0
            target.wantsTransfer || target.isTransferListed -> 0.85
            target.contractYearsLeft <= 1 -> 0.90
            (seller?.reputation ?: 50) >= 85 && target.overall >= 85 -> 1.25
            else -> 1.08
        }
        val askingTotal = max(15_000L, ((target.marketValue * mult).toLong() / 5_000L) * 5_000L)
        val effectiveOffer = offerFee + swapVal

        return when {
            effectiveOffer < (askingTotal * 0.52).toLong() -> ClubBidOutcome.Rejected(
                "رفض قاطع من ${seller?.nameAr ?: "النادي"}: العرض بعيد جداً عن تقييمهم (${CareerEngine.formatMoney(askingTotal)}).",
                "${seller?.nameEn ?: "Seller"} flatly rejected: bid is far below their ${CareerEngine.formatMoney(askingTotal)} valuation."
            )
            effectiveOffer >= askingTotal -> ClubBidOutcome.Accepted(
                offerFee,
                "قبل نادي ${seller?.nameAr ?: "البائع"} العرض (${CareerEngine.formatMoney(offerFee)})! انتقل للتفاوض مع اللاعب.",
                "${seller?.nameEn ?: "Seller"} accepted your ${CareerEngine.formatMoney(offerFee)} bid! Proceed to player talks."
            )
            else -> {
                val neededCash = max(10_000L, askingTotal - swapVal)
                ClubBidOutcome.CounterOffer(
                    neededCash,
                    "نادي ${seller?.nameAr ?: "البائع"} يطلب ${CareerEngine.formatMoney(neededCash)} لإتمام الموافقة.",
                    "${seller?.nameEn ?: "Seller"} counters and demands ${CareerEngine.formatMoney(neededCash)}."
                )
            }
        }
    }

    fun computePlayerContractDemand(
        state: CareerSaveState,
        player: Player,
        club: Club
    ): PlayerContractDemand {
        var minRep = when {
            player.overall >= 88 -> 78
            player.overall >= 84 -> 70
            player.overall >= 79 -> 58
            player.overall >= 73 -> 44
            player.overall >= 66 -> 30
            else -> 15
        }
        if (player.clubId == "FREE_AGENT" || player.wantsTransfer || player.isTransferListed) {
            minRep = (minRep - 8).coerceAtLeast(15)
        }
        val baseExpected = max(player.weeklyWage, CareerEngine.calculateExpectedWeeklyWage(player.overall, player.age))
        val agentMult = when (player.agentType) {
            AgentType.GREEDY -> 1.18
            AgentType.TROUBLEMAKER -> 1.10
            AgentType.RESPECTFUL -> 1.0
        }
        val repStretch = if (club.reputation < minRep + 6) 1.15 else 1.0
        val demanded = max(350L, (((baseExpected * agentMult * repStretch).toLong()) / 100L) * 100L)

        val repOk = player.isLegendCard || club.reputation >= minRep
        val budgetOk = demanded <= club.wageBudget

        val blockerAr = when {
            !repOk -> "اللاعب يرفض الانضمام حالياً: طموحه يتطلب نادياً بسمعة $minRep+ (ناديك ${club.reputation})."
            !budgetOk -> "اللاعب يطلب ${CareerEngine.formatMoney(demanded)}/أسبوع وميزانية الرواتب المتاحة ${CareerEngine.formatMoney(club.wageBudget)}/أسبوع فقط!"
            else -> null
        }
        val blockerEn = when {
            !repOk -> "Player refuses move: expects a club with $minRep+ reputation (yours is ${club.reputation})."
            !budgetOk -> "Player demands ${CareerEngine.formatMoney(demanded)}/w but available wage budget is only ${CareerEngine.formatMoney(club.wageBudget)}/w!"
            else -> null
        }
        return PlayerContractDemand(
            demandedWage = demanded,
            minClubRepRequired = minRep,
            isReputationOk = repOk,
            isBudgetOk = budgetOk,
            blockerAr = blockerAr,
            blockerEn = blockerEn
        )
    }

    fun signPlayerTransfer(
        state: CareerSaveState,
        playerId: String,
        offerFee: Long,
        offeredWage: Long,
        contractYears: Int,
        sellOnPercent: Int,
        buyBackPrice: Long,
        swapPlayerId: String? = null,
        isLoan: Boolean = false,
        loanBack: Boolean = false
    ): Pair<CareerSaveState, String?> {
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return state to "No active club"
        val league = state.leagues.firstOrNull { it.id == club.leagueId }
        val target = state.players.firstOrNull { it.id == playerId } ?: return state to "Player not found"

        // Foreign player limit & squad cap check
        val squadCount = state.players.count { it.clubId == club.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
        if (squadCount >= 32) {
            return state to "Squad full (32 max) — sell a player first!"
        }
        if (target.isForeign && league != null) {
            val currentForeign = state.players.count { it.clubId == club.id && it.isForeign && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
            if (currentForeign >= league.foreignPlayerLimit) {
                return state to "Foreign limit reached (${league.foreignPlayerLimit} max in ${league.nameEn})!"
            }
        }

        val swapPlayer = swapPlayerId?.let { id -> state.players.firstOrNull { it.id == id } }
        val effectiveFee = if (target.clubId == "FREE_AGENT" || isLoan) 0L else offerFee
        if (effectiveFee > club.transferBudget) {
            return state to "Insufficient transfer budget (${CareerEngine.formatMoney(club.transferBudget)})"
        }

        if (!state.transferWindowOpen && target.clubId != "FREE_AGENT" && !target.isLegendCard) {
            return state to "Transfer window is closed! Wait for Summer (Aug W1–W4) or January (W16–W19), or sign a Free Agent."
        }

        // Club acceptance verification
        if (!isLoan && target.clubId != "FREE_AGENT" && target.clubId != "LEGENDS_POOL") {
            val bidRes = evaluateClubBid(state, playerId, effectiveFee, swapPlayerId, isLoan = false)
            if (bidRes is ClubBidOutcome.Rejected) return state to bidRes.reasonEn
            if (bidRes is ClubBidOutcome.CounterOffer) {
                return state to "Offer rejected! Seller demands ${CareerEngine.formatMoney(bidRes.demandedFee)}"
            }
        }

        // Player prestige & wage demand verification
        val demand = computePlayerContractDemand(state, target, club)
        if (!demand.isReputationOk) {
            return state to (demand.blockerEn ?: "Club reputation too low for this player!")
        }
        if (offeredWage > club.wageBudget) {
            return state to "Exceeds weekly wage budget (${CareerEngine.formatMoney(club.wageBudget)}/w left)!"
        }
        val minAcceptedWage = (demand.demandedWage * 0.92).toLong()
        if (offeredWage < minAcceptedWage) {
            return state to "Agent rejected wage! Demands at least ${CareerEngine.formatMoney(demand.demandedWage)}/w"
        }

        // FFP check
        val newFfpDebt = if (effectiveFee > club.cashBalance) club.ffpDebt + (effectiveFee - club.cashBalance) else club.ffpDebt
        val ffpAlert = newFfpDebt > club.transferBudget * 2 + 5_000_000L

        val updatedPlayers = state.players.map { p ->
            when {
                p.id == target.id -> p.copy(
                    clubId = if (loanBack) target.clubId else club.id,
                    loanedFromClubId = if (isLoan) target.clubId else if (loanBack) club.id else null,
                    weeklyWage = max(400L, offeredWage),
                    contractYearsLeft = contractYears,
                    sellOnPercent = sellOnPercent,
                    buyBackPrice = buyBackPrice,
                    youthTier = YouthTier.FIRST_TEAM,
                    clubHistory = (p.clubHistory + club.nameEn).distinct(),
                    morale = 90,
                    wantsTransfer = false,
                    isTransferListed = false,
                    happinessReasonAr = "سعيد بالانضمام والتحدي الجديد",
                    happinessReasonEn = "Excited to join the new project"
                )
                swapPlayer != null && p.id == swapPlayer.id -> p.copy(
                    clubId = target.clubId,
                    clubHistory = (p.clubHistory + (state.clubs.firstOrNull { it.id == target.clubId }?.nameEn ?: "Club")).distinct()
                )
                else -> p
            }
        }

        val swapWageSaved = swapPlayer?.weeklyWage ?: 0L
        val updatedClubs = state.clubs.map { c ->
            when (c.id) {
                club.id -> c.copy(
                    transferBudget = (c.transferBudget - effectiveFee).coerceAtLeast(0L),
                    wageBudget = (c.wageBudget - offeredWage + swapWageSaved).coerceAtLeast(0L),
                    cashBalance = (c.cashBalance - effectiveFee),
                    ffpDebt = newFfpDebt,
                    ffpWarning = ffpAlert,
                    fanHappiness = (c.fanHappiness + if (target.overall >= 78) 6 else 2).coerceAtMost(100)
                )
                target.clubId -> c.copy(
                    transferBudget = c.transferBudget + effectiveFee,
                    cashBalance = c.cashBalance + effectiveFee
                )
                else -> c
            }
        }

        return state.copy(
            clubs = updatedClubs,
            players = updatedPlayers,
            shortlistPlayerIds = state.shortlistPlayerIds - target.id,
            news = listOf(
                NewsArticle(
                    "tr_${target.id}_${state.currentWeek}", state.currentWeek, state.seasonNumber,
                    "صفقة رسمية: ${target.name} ينضم إلى ${club.nameAr}!",
                    "DONE DEAL: ${club.nameEn} Signs ${target.name}!",
                    "تم التوقيع مقابل ${CareerEngine.formatMoney(effectiveFee)} براتب ${CareerEngine.formatMoney(offeredWage)}/أسبوع.",
                    "Completed for ${CareerEngine.formatMoney(effectiveFee)} on a $contractYears-year contract (${CareerEngine.formatMoney(offeredWage)}/w)."
                )
            ) + state.news
        ) to null
    }

    fun sellPlayer(state: CareerSaveState, playerId: String): CareerSaveState {
        if (!state.transferWindowOpen) return state
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return state
        val player = state.players.firstOrNull { it.id == playerId && it.clubId == club.id } ?: return state
        val buyer = state.clubs.filter { it.id != club.id && it.reputation >= 45 }.randomOrNull() ?: return state
        val price = max(25_000L, player.marketValue)
        return state.copy(
            clubs = state.clubs.map { c ->
                if (c.id == club.id) c.copy(
                    transferBudget = c.transferBudget + price,
                    wageBudget = c.wageBudget + player.weeklyWage,
                    cashBalance = c.cashBalance + price
                ) else c
            },
            players = state.players.map { p ->
                if (p.id == player.id) p.copy(clubId = buyer.id, clubHistory = p.clubHistory + buyer.nameEn) else p
            },
            tactics = state.tactics.copy(
                starterIds = state.tactics.starterIds.filterNot { it == playerId },
                benchIds = state.tactics.benchIds.filterNot { it == playerId }
            ),
            news = listOf(
                NewsArticle("sell_${player.id}", state.currentWeek, state.seasonNumber,
                    "رحيل ${player.name} إلى ${buyer.nameAr} مقابل ${CareerEngine.formatMoney(price)}",
                    "${player.name} Sold to ${buyer.nameEn} for ${CareerEngine.formatMoney(price)}",
                    "انتعشت خزينة النادي وميزانية الرواتب بالصفقة.", "Club finances and wage room boosted by outgoing sale.")
            ) + state.news
        )
    }

    fun upgradeFacility(state: CareerSaveState, facilityType: String): Pair<CareerSaveState, String?> {
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return state to "No club"
        val currentLevel = when (facilityType) {
            "stadium" -> club.stadiumLevel
            "training" -> club.trainingLevel
            "medical" -> club.medicalLevel
            "rehab" -> club.rehabLevel
            "academy" -> club.academyLevel
            "city" -> club.sportsCityLevel
            else -> 1
        }
        if (currentLevel >= 5) return state to "Already at maximum Level 5!"
        val cost = (currentLevel + 1) * 450_000L
        if (club.cashBalance < cost) return state to "Need ${CareerEngine.formatMoney(cost)} in club cash balance"

        val updatedClub = when (facilityType) {
            "stadium" -> club.copy(stadiumLevel = club.stadiumLevel + 1, stadiumCapacity = club.stadiumCapacity + 8000, cashBalance = club.cashBalance - cost)
            "training" -> club.copy(trainingLevel = club.trainingLevel + 1, cashBalance = club.cashBalance - cost)
            "medical" -> club.copy(medicalLevel = club.medicalLevel + 1, cashBalance = club.cashBalance - cost)
            "rehab" -> club.copy(rehabLevel = club.rehabLevel + 1, cashBalance = club.cashBalance - cost)
            "academy" -> club.copy(academyLevel = club.academyLevel + 1, cashBalance = club.cashBalance - cost)
            "city" -> club.copy(sportsCityLevel = club.sportsCityLevel + 1, cashBalance = club.cashBalance - cost)
            else -> club
        }
        return state.copy(clubs = state.clubs.map { if (it.id == club.id) updatedClub else it }) to null
    }

    fun promoteYouthPlayer(state: CareerSaveState, playerId: String): CareerSaveState {
        return state.copy(
            players = state.players.map { p ->
                if (p.id == playerId) p.copy(youthTier = YouthTier.FIRST_TEAM, morale = 92) else p
            }
        )
    }

    fun applyWeeklyTraining(state: CareerSaveState, focus: String, intensity: Int): CareerSaveState {
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return state
        val boost = if (intensity == 3) 2 else 1
        val updatedPlayers = state.players.map { p ->
            if (p.clubId == club.id && !p.isRetired) {
                when (focus) {
                    "ATTACK" -> p.copy(shooting = (p.shooting + boost).coerceAtMost(99), sharpness = (p.sharpness + 3).coerceAtMost(100), fitness = (p.fitness - intensity * 3).coerceIn(40, 100))
                    "DEFENSE" -> p.copy(defending = (p.defending + boost).coerceAtMost(99), sharpness = (p.sharpness + 3).coerceAtMost(100), fitness = (p.fitness - intensity * 3).coerceIn(40, 100))
                    "FITNESS" -> p.copy(physical = (p.physical + boost).coerceAtMost(99), pace = (p.pace + 1).coerceAtMost(99), sharpness = (p.sharpness + 2).coerceAtMost(100))
                    "SET_PIECES" -> p.copy(passing = (p.passing + 1).coerceAtMost(99), shooting = (p.shooting + 1).coerceAtMost(99), sharpness = (p.sharpness + 4).coerceAtMost(100))
                    "RECOVERY" -> p.copy(fitness = (p.fitness + 18).coerceAtMost(100), morale = (p.morale + 4).coerceAtMost(100))
                    else -> p.copy(passing = (p.passing + 1).coerceAtMost(99), sharpness = (p.sharpness + 2).coerceAtMost(100))
                }
            } else p
        }
        return state.copy(
            players = updatedPlayers,
            weeklyTraining = state.weeklyTraining.copy(focus = focus, intensity = intensity)
        )
    }

    fun runClosedTrainingCamp(state: CareerSaveState): Pair<CareerSaveState, String> {
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return state to "No active club"
        val key = "camp_s${state.seasonNumber}_w${state.currentWeek}"
        if (state.weeklyTraining.closedCampActive || state.news.any { it.id == key }) {
            return state to "Closed training camp already completed this week!"
        }
        val cost = 45_000L
        if (club.cashBalance < cost) {
            return state to "Need ${CareerEngine.formatMoney(cost)} club cash to host a closed camp!"
        }
        val updated = state.copy(
            clubs = state.clubs.map {
                if (it.id == club.id) it.copy(cashBalance = it.cashBalance - cost) else it
            },
            players = state.players.map { p ->
                if (p.clubId == club.id && p.youthTier == YouthTier.FIRST_TEAM && !p.isRetired) {
                    p.copy(
                        sharpness = (p.sharpness + 6).coerceAtMost(100),
                        chemistry = (p.chemistry + 5).coerceAtMost(100),
                        morale = (p.morale + 5).coerceAtMost(100)
                    )
                } else p
            },
            weeklyTraining = state.weeklyTraining.copy(closedCampActive = true),
            news = listOf(
                NewsArticle(
                    key, state.currentWeek, state.seasonNumber,
                    "معسكر مغلق في ${club.nameAr} رفع الجاهزية والانسجام!",
                    "${club.nameEn} Complete Closed Training Camp Ahead of Matchday!",
                    "تركيز بدني وتكتيكي عالٍ من جميع اللاعبين.",
                    "Players sharpened focus, chemistry, and match sharpness.",
                    category = "TRAINING"
                )
            ) + state.news
        )
        return updated to "Closed camp complete! (+6 Sharpness, +5 Chemistry, +5 Morale)"
    }

    fun runSecretTraining(state: CareerSaveState): Pair<CareerSaveState, String> {
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return state to "No active club"
        val key = "secret_s${state.seasonNumber}_w${state.currentWeek}"
        if (state.news.any { it.id == key }) {
            return state to "Secret training already held this week!"
        }
        val cost = 25_000L
        if (club.cashBalance < cost) {
            return state to "Need ${CareerEngine.formatMoney(cost)} club cash for Secret Training!"
        }
        val updated = state.copy(
            clubs = state.clubs.map {
                if (it.id == club.id) it.copy(cashBalance = it.cashBalance - cost) else it
            },
            players = state.players.map { p ->
                if (p.clubId == club.id && p.youthTier == YouthTier.FIRST_TEAM && !p.isRetired) {
                    p.copy(
                        morale = (p.morale + 7).coerceAtMost(100),
                        chemistry = (p.chemistry + 5).coerceAtMost(100),
                        sharpness = (p.sharpness + 4).coerceAtMost(100)
                    )
                } else p
            },
            news = listOf(
                NewsArticle(
                    key, state.currentWeek, state.seasonNumber,
                    "تدريب سري خلف الأبواب المغلقة في ${club.nameAr}!",
                    "${club.nameEn} Hold Secret Training Behind Closed Doors!",
                    "تم إخفاء التكتيك عن المنافسين مع رفع المعنويات والانسجام.",
                    "Tactics concealed from scouts while morale and chemistry soared.",
                    category = "TRAINING"
                )
            ) + state.news
        )
        return updated to "Secret Training done! (+7 Morale, +5 Chemistry, +4 Sharpness)"
    }

    fun runPhysioRecovery(state: CareerSaveState): Pair<CareerSaveState, String> {
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return state to "No active club"
        val key = "physio_s${state.seasonNumber}_w${state.currentWeek}"
        if (state.news.any { it.id == key }) {
            return state to "Physio recovery already completed this week!"
        }
        val cost = 18_000L
        if (club.cashBalance < cost) {
            return state to "Need ${CareerEngine.formatMoney(cost)} club cash for Physio Recovery!"
        }
        val updated = state.copy(
            clubs = state.clubs.map {
                if (it.id == club.id) it.copy(cashBalance = it.cashBalance - cost) else it
            },
            players = state.players.map { p ->
                if (p.clubId == club.id && p.youthTier == YouthTier.FIRST_TEAM && !p.isRetired) {
                    p.copy(fitness = (p.fitness + 22).coerceAtMost(100))
                } else p
            },
            news = listOf(
                NewsArticle(
                    key, state.currentWeek, state.seasonNumber,
                    "جلسة استشفاء طبي سريعة في ${club.nameAr}!",
                    "${club.nameEn} Complete Express Physio Recovery!",
                    "استعاد اللاعبون طاقتهم وجاهزيتهم البدنية قبل المباراة.",
                    "Squad energy restored (+22% Fitness) ahead of kickoff.",
                    category = "TRAINING"
                )
            ) + state.news
        )
        return updated to "Physio Recovery done! (+22% Squad Fitness)"
    }

    fun runPreSeasonTour(state: CareerSaveState, region: String): CareerSaveState {
        if (state.preSeasonCompleted) return state
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return state
        val bonus = when (region) {
            "USA" -> 1_200_000L
            "Asia" -> 950_000L
            else -> 750_000L
        }
        return state.copy(
            preSeasonTourRegion = region,
            preSeasonCompleted = true,
            clubs = state.clubs.map {
                if (it.id == club.id) it.copy(
                    cashBalance = it.cashBalance + bonus,
                    transferBudget = it.transferBudget + bonus / 2,
                    fanHappiness = (it.fanHappiness + 5).coerceAtMost(100)
                ) else it
            },
            players = state.players.map {
                if (it.clubId == club.id) it.copy(sharpness = 95, fitness = 98, morale = (it.morale + 6).coerceAtMost(100)) else it
            }
        )
    }

    fun autoPickBestXi(state: CareerSaveState, prioritizeFitness: Boolean): CareerSaveState {
        val allFirstTeam = state.players.filter {
            it.clubId == state.activeClubId && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired
        }
        val fitEligible = allFirstTeam.filter { it.injuryWeeksLeft == 0 && it.suspensionMatches == 0 }
        val squad = if (fitEligible.size >= 11) {
            fitEligible
        } else {
            fitEligible + allFirstTeam.filter { it !in fitEligible }.take(11 - fitEligible.size)
        }
        if (squad.isEmpty()) return state
        val remaining = squad.toMutableList()
        val chosen = mutableListOf<String>()

        fun scoreFor(p: Player, slotPos: Position): Double {
            val fitBonus = if (prioritizeFitness) p.fitness * 0.45 else p.fitness * 0.12
            val posMatch = when {
                p.position == slotPos -> 18.0
                p.secondaryPosition == slotPos -> 11.0
                p.position.line == slotPos.line -> 6.0
                else -> -10.0
            }
            return p.overall + fitBonus + posMatch
        }

        for (slotPos in state.tactics.formation.slots) {
            val best = remaining.maxByOrNull { scoreFor(it, slotPos) } ?: break
            chosen.add(best.id)
            remaining.remove(best)
        }
        val bench = remaining.sortedByDescending { it.overall }.take(7).map { it.id }
        val starters = chosen.mapNotNull { id -> squad.firstOrNull { it.id == id } }
        val penTaker = starters.maxByOrNull { it.shooting }?.id
        val fkTaker = starters.maxByOrNull { it.passing + it.shooting }?.id
        val cornerTaker = starters.maxByOrNull { it.passing }?.id
        val captain = starters.maxByOrNull { it.mentality + it.age }?.id

        return state.copy(
            tactics = state.tactics.copy(
                starterIds = chosen,
                benchIds = bench,
                penaltyTakerId = penTaker ?: state.tactics.penaltyTakerId,
                freeKickTakerId = fkTaker ?: state.tactics.freeKickTakerId,
                cornerTakerId = cornerTaker ?: state.tactics.cornerTakerId,
                captainId = captain ?: state.tactics.captainId
            )
        )
    }

    fun renewPlayerContract(state: CareerSaveState, playerId: String, newWage: Long, years: Int): Pair<CareerSaveState, String?> {
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return state to "No active club"
        val player = state.players.firstOrNull { it.id == playerId && it.clubId == club.id } ?: return state to "Player not found"
        val minAccepted = (player.weeklyWage * 0.95).toLong()
        if (newWage < minAccepted) {
            return state to "Agent rejected offer! Demands at least ${CareerEngine.formatMoney(minAccepted)}/w"
        }
        val diff = (newWage - player.weeklyWage).coerceAtLeast(0L)
        if (diff > club.wageBudget) {
            return state to "Not enough weekly wage budget!"
        }
        return state.copy(
            clubs = state.clubs.map { c ->
                if (c.id == club.id) c.copy(wageBudget = (c.wageBudget - diff).coerceAtLeast(500L)) else c
            },
            players = state.players.map { p ->
                if (p.id == playerId) p.copy(weeklyWage = newWage, contractYearsLeft = years.coerceIn(1, 6), morale = (p.morale + 10).coerceAtMost(100), wantsWageRaise = false) else p
            }
        ) to null
    }

    fun respondToIncomingOffer(state: CareerSaveState, offerId: String, action: String): Pair<CareerSaveState, String> {
        val offer = state.transferOffers.firstOrNull { it.id == offerId } ?: return state to "Offer expired"
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return state to "No club"
        val buyer = state.clubs.firstOrNull { it.id == offer.fromClubId }
        val player = state.players.firstOrNull { it.id == offer.playerId }

        return when (action) {
            "ACCEPT" -> {
                val soldWage = player?.weeklyWage ?: 0L
                val updated = state.copy(
                    clubs = state.clubs.map { c ->
                        if (c.id == club.id) c.copy(
                            transferBudget = c.transferBudget + offer.fee,
                            wageBudget = c.wageBudget + soldWage,
                            cashBalance = c.cashBalance + offer.fee
                        ) else c
                    },
                    players = state.players.map { p ->
                        if (p.id == offer.playerId) p.copy(clubId = offer.fromClubId, clubHistory = p.clubHistory + (buyer?.nameEn ?: "Club")) else p
                    },
                    tactics = state.tactics.copy(
                        starterIds = state.tactics.starterIds.filterNot { it == offer.playerId },
                        benchIds = state.tactics.benchIds.filterNot { it == offer.playerId }
                    ),
                    transferOffers = state.transferOffers.filterNot { it.id == offerId },
                    news = listOf(
                        NewsArticle(
                            "sold_${offer.id}", state.currentWeek, state.seasonNumber,
                            "بيع رسمي: ${offer.playerName} إلى ${buyer?.nameAr ?: "نادٍ آخر"} مقابل ${CareerEngine.formatMoney(offer.fee)}",
                            "SOLD: ${offer.playerName} joins ${buyer?.nameEn ?: "Club"} for ${CareerEngine.formatMoney(offer.fee)}",
                            "النادي يوافق على العرض الرسمي.", "Accepted incoming bid."
                        )
                    ) + state.news
                )
                updated to "Sold ${offer.playerName} for ${CareerEngine.formatMoney(offer.fee)}!"
            }
            "NEGOTIATE" -> {
                val rng = Random(offerId.hashCode() + state.currentWeek)
                if (rng.nextInt(100) < 62) {
                    val raised = (offer.fee * 1.22).toLong()
                    val updated = state.copy(
                        transferOffers = state.transferOffers.map { if (it.id == offerId) it.copy(fee = raised) else it }
                    )
                    updated to "Counter-offer accepted! New bid: ${CareerEngine.formatMoney(raised)}"
                } else {
                    val updated = state.copy(transferOffers = state.transferOffers.filterNot { it.id == offerId })
                    updated to "${buyer?.nameEn ?: "Buyer"} walked away from negotiations!"
                }
            }
            else -> {
                val updated = state.copy(
                    transferOffers = state.transferOffers.filterNot { it.id == offerId },
                    players = state.players.map { p ->
                        if (p.id == player?.id) p.copy(morale = (p.morale - 3).coerceAtLeast(30)) else p
                    }
                )
                updated to "Offer rejected. ${offer.playerName} stays!"
            }
        }
    }

    fun answerPressConference(state: CareerSaveState, tone: String, rivalClubId: String?): CareerSaveState {
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return state
        val (moraleDelta, fanDelta, boardDelta, repDelta, relDelta, quoteAr, quoteEn) = when (tone) {
            "RESPECT_FANS" -> PressOutcome(5, 11, 6, 30, 6,
                "${state.manager.name}: جماهير ${club.nameAr} هي قلب النادي، وسنقاتل لإسعادهم في كل دقيقة!",
                "${state.manager.name}: Our supporters are the soul of ${club.nameEn}—we fight for every single one of them!")
            "MIND_GAMES" -> PressOutcome(6, 5, 1, 35, -18,
                "${state.manager.name}: نعلم نقاط ضعف المنافس وسنفرض أسلوبنا من الدقيقة الأولى!",
                "${state.manager.name}: We know their weaknesses and we're coming for all 3 points!")
            "CONFIDENT" -> PressOutcome(4, 5, 5, 25, 0,
                "${state.manager.name}: أثق تماماً في لاعبي فريقي وجاهزيتنا للمواجهة.",
                "${state.manager.name}: I have total faith in my squad's preparation and hunger.")
            "ANGRY_FANS" -> PressOutcome(-8, -14, -9, -20, -10,
                "${state.manager.name}: على الجمهور التوقف عن الانتقاد غير العادل! الضغط لا يساعد أحداً!",
                "${state.manager.name}: Supporters need to stop complaining! Unfair criticism only hurts the locker room!")
            else -> PressOutcome(2, 3, 6, 15, 10,
                "${state.manager.name}: نحترم كل خصم والحديث الحقيقي سيكون داخل المستطيل الأخضر.",
                "${state.manager.name}: We respect our opponents—we will do our talking on the pitch.")
        }

        val isPositiveTone = tone != "ANGRY_FANS"
        val updatedRel = if (rivalClubId != null) {
            state.managerRelationships + (rivalClubId to ((state.managerRelationships[rivalClubId] ?: 0) + relDelta).coerceIn(-100, 100))
        } else state.managerRelationships

        val fanReplyPost = SocialPost(
            id = "fan_react_${state.currentWeek}",
            handle = if (isPositiveTone) "@Ultras_${club.shortName}" else "@AngryFans_${club.shortName}",
            authorName = if (isPositiveTone) "صوت الجماهير" else "رد فعل غاضب",
            textAr = if (isPositiveTone) {
                "كلمات محترمة من ${state.manager.name}! كل المدرجات خلفك في المباراة القادمة 👏🔥"
            } else {
                "تصريح مرفوض من ${state.manager.name}! احترم جماهير ${club.nameAr} اللي دايماً في ضهر النادي 😡"
            },
            textEn = if (isPositiveTone) {
                "Class response from ${state.manager.name}! The stands are 100% behind you next match 👏🔥"
            } else {
                "Unacceptable comments from ${state.manager.name}! Respect the ${club.nameEn} supporters 😡"
            },
            likes = if (isPositiveTone) 5100 else 6400,
            isPositive = isPositiveTone,
            week = state.currentWeek
        )

        return state.copy(
            pressConferenceWeekCompleted = state.currentWeek,
            managerRelationships = updatedRel,
            manager = state.manager.copy(reputation = (state.manager.reputation + repDelta).coerceAtLeast(50).coerceAtMost(10000)),
            clubs = state.clubs.map { c ->
                if (c.id == club.id) c.copy(
                    fanHappiness = (c.fanHappiness + fanDelta).coerceIn(0, 100),
                    boardSatisfaction = (c.boardSatisfaction + boardDelta).coerceIn(0, 100)
                ) else c
            },
            players = state.players.map { p ->
                if (p.clubId == club.id && p.youthTier == YouthTier.FIRST_TEAM) {
                    p.copy(morale = (p.morale + moraleDelta).coerceIn(15, 100))
                } else p
            },
            socialFeed = (listOf(
                fanReplyPost,
                SocialPost(
                    id = "press_${state.currentWeek}",
                    handle = "@PressZone_Live",
                    authorName = "Matchday Press",
                    textAr = quoteAr,
                    textEn = quoteEn,
                    likes = (2400 + kotlin.math.abs(repDelta) * 40),
                    isPositive = isPositiveTone,
                    week = state.currentWeek
                )
            ) + state.socialFeed).take(25)
        )
    }

    fun talkToPlayer(state: CareerSaveState, playerId: String, talkType: String): Pair<CareerSaveState, String> {
        val player = state.players.firstOrNull { it.id == playerId } ?: return state to "Player not found"
        val (moraleDelta, chemDelta, mentDelta, msg) = when (talkType) {
            "PRAISE" -> listOf(9, 4, 1, "Praised ${player.name}'s form (+Morale & Chemistry)")
            "PROMISE_TIME" -> listOf(10, 2, 0, "Promised ${player.name} key minutes (+10 Morale)")
            else -> listOf(-2, 0, 5, "Challenged ${player.name}'s mentality (+5 Mentality)")
        }
        val mD = moraleDelta as Int
        val cD = chemDelta as Int
        val mnD = mentDelta as Int
        val updated = state.copy(
            players = state.players.map { p ->
                if (p.id == playerId) p.copy(
                    morale = (p.morale + mD).coerceIn(20, 100),
                    chemistry = (p.chemistry + cD).coerceIn(20, 100),
                    mentality = (p.mentality + mnD).coerceIn(30, 99)
                ) else p
            }
        )
        return updated to (msg as String)
    }

    private data class PressOutcome(
        val morale: Int,
        val fan: Int,
        val board: Int,
        val rep: Int,
        val rel: Int,
        val quoteAr: String,
        val quoteEn: String
    )

    fun requestBoardAction(state: CareerSaveState, actionType: String): Pair<CareerSaveState, String> {
        val club = state.clubs.firstOrNull { it.id == state.activeClubId }
            ?: return state to "No active club"
        val cooldownKey = "board_s${state.seasonNumber}_w${state.currentWeek}"
        if (state.news.any { it.id.startsWith(cooldownKey) }) {
            return state to "Board only holds one formal meeting per week — check back next week!"
        }
        val streak = state.manager.stats.currentWinStreak
        return when (actionType) {
            "FUNDS" -> {
                if (club.boardSatisfaction >= 62 || streak >= 3) {
                    val injection = maxOf(250_000L, club.reputation * 20_000L)
                    val updated = state.copy(
                        clubs = state.clubs.map {
                            if (it.id == club.id) it.copy(
                                transferBudget = it.transferBudget + injection,
                                cashBalance = it.cashBalance + injection,
                                boardSatisfaction = (it.boardSatisfaction - 3).coerceAtLeast(35)
                            ) else it
                        },
                        news = listOf(
                            NewsArticle(
                                "${cooldownKey}_funds", state.currentWeek, state.seasonNumber,
                                "مجلس ${club.nameAr} يضخ ${CareerEngine.formatMoney(injection)} في ميزانية الصفقات!",
                                "${club.nameEn} Board Approves ${CareerEngine.formatMoney(injection)} Transfer Boost!",
                                "الإدارة تثق في مشروع المدرب ${state.manager.name}.",
                                "Directors back ${state.manager.name} with fresh market firepower.",
                                category = "BOARD"
                            )
                        ) + state.news
                    )
                    updated to "Board approved +${CareerEngine.formatMoney(injection)} transfer funds!"
                } else {
                    val updated = state.copy(
                        clubs = state.clubs.map {
                            if (it.id == club.id) it.copy(boardSatisfaction = (it.boardSatisfaction - 2).coerceAtLeast(20)) else it
                        },
                        news = listOf(
                            NewsArticle(
                                "${cooldownKey}_deny", state.currentWeek, state.seasonNumber,
                                "مجلس ${club.nameAr} يرفض طلب زيادة الميزانية حالياً",
                                "${club.nameEn} Board Declines Extra Funds Request",
                                "طالبت الإدارة بتحسين النتائج ورفع الرضا عن الأداء أولاً.",
                                "The board wants stronger league momentum before releasing more cash.",
                                category = "BOARD"
                            )
                        ) + state.news
                    )
                    updated to "Board declined (need 62%+ confidence or 3-win streak)."
                }
            }
            "WAGES" -> {
                if (club.boardSatisfaction >= 56) {
                    val wageBoost = maxOf(10_000L, club.reputation * 750L)
                    val updated = state.copy(
                        clubs = state.clubs.map {
                            if (it.id == club.id) it.copy(
                                wageBudget = it.wageBudget + wageBoost,
                                boardSatisfaction = (it.boardSatisfaction - 2).coerceAtLeast(35)
                            ) else it
                        },
                        news = listOf(
                            NewsArticle(
                                "${cooldownKey}_wages", state.currentWeek, state.seasonNumber,
                                "توسيع سقف الرواتب في ${club.nameAr} (+${CareerEngine.formatMoney(wageBoost)}/أسبوع)",
                                "${club.nameEn} Increases Weekly Wage Cap by ${CareerEngine.formatMoney(wageBoost)}",
                                "خطوة للحفاظ على نجوم الفريق وتجديد العقود.",
                                "Extra payroll room unlocked for contract renewals and signings.",
                                category = "BOARD"
                            )
                        ) + state.news
                    )
                    updated to "Approved +${CareerEngine.formatMoney(wageBoost)}/w wage budget!"
                } else {
                    state to "Board confidence too low (need 56%+) for a wage cap raise."
                }
            }
            "YOUTH_GEM" -> {
                val cost = 120_000L
                if (club.cashBalance < cost) {
                    return state to "Need ${CareerEngine.formatMoney(cost)} club cash to fund special youth scouting!"
                }
                val rng = Random(System.currentTimeMillis())
                val firstNames = listOf("Adam", "Youssef", "Ziad", "Karim", "Lucas", "Mateo", "Leo", "Rayan", "Omar", "Noah")
                val lastNames = listOf("Mansour", "Gaber", "Silva", "Moreau", "Rossi", "Tarek", "Nabil", "Costa", "Haddad", "Vega")
                val gemPos = listOf(Position.CAM, Position.ST, Position.LW, Position.CM, Position.CB).random(rng)
                val baseOvr = (54 + club.academyLevel * 3 + rng.nextInt(5)).coerceIn(54, 72)
                val pot = (79 + club.academyLevel * 2 + rng.nextInt(7)).coerceIn(80, 93)
                val gemName = "${firstNames.random(rng)} ${lastNames.random(rng)}"
                val nat = state.players.firstOrNull { it.clubId == club.id }?.nationality ?: state.manager.nationality
                val newGem = Player(
                    id = "gem_${System.currentTimeMillis()}_${rng.nextInt(999)}",
                    name = gemName,
                    age = 16 + rng.nextInt(2),
                    nationality = nat,
                    position = gemPos,
                    overall = baseOvr,
                    potential = pot,
                    pace = (baseOvr + 7).coerceAtMost(88),
                    shooting = (baseOvr + 2).coerceAtMost(85),
                    passing = (baseOvr + 4).coerceAtMost(86),
                    defending = if (gemPos == Position.CB) baseOvr + 5 else 42,
                    physical = (baseOvr - 2).coerceAtLeast(45),
                    mentality = 74,
                    clubId = club.id,
                    youthTier = YouthTier.U19,
                    weeklyWage = 900L,
                    contractYearsLeft = 4,
                    marketValue = CareerEngine.recalculateMarketValue(baseOvr, pot, 16, 4, avgRating = 7.0f, seasonGoals = 0, injuryWeeksLeft = 0),
                    isWonderkid = true,
                    skinToneIndex = rng.nextInt(5),
                    hairStyleIndex = rng.nextInt(5),
                    happinessReasonAr = "فخور بالانضمام إلى أكاديمية النادي",
                    happinessReasonEn = "Excited to break through at the academy"
                )
                val updated = state.copy(
                    clubs = state.clubs.map {
                        if (it.id == club.id) it.copy(cashBalance = it.cashBalance - cost) else it
                    },
                    players = state.players + newGem,
                    news = listOf(
                        NewsArticle(
                            "${cooldownKey}_gem", state.currentWeek, state.seasonNumber,
                            "اكتشاف موهبة نادرة: $gemName (${gemPos.code} • POT $pot) ينضم لأكاديمية ${club.nameAr}!",
                            "Wonderkid Signed: $gemName (${gemPos.code} • POT $pot) Joins ${club.nameEn} Academy!",
                            "صفقة استثمارية رائعة لمستقبل النادي.",
                            "Special youth recruitment unearthed an exciting homegrown prodigy.",
                            category = "YOUTH"
                        )
                    ) + state.news
                )
                updated to "Scouted academy wonderkid $gemName (POT $pot)!"
            }
            else -> {
                if (club.boardSatisfaction >= 50 || streak >= 2) {
                    val updated = state.copy(
                        clubs = state.clubs.map {
                            if (it.id == club.id) it.copy(
                                boardSatisfaction = (it.boardSatisfaction + 7).coerceAtMost(100),
                                fanHappiness = (it.fanHappiness + 5).coerceAtMost(100)
                            ) else it
                        },
                        manager = state.manager.copy(reputation = (state.manager.reputation + 15).coerceAtMost(10000)),
                        news = listOf(
                            NewsArticle(
                                "${cooldownKey}_back", state.currentWeek, state.seasonNumber,
                                "بيان دعم رسمي من إدارة ${club.nameAr} للمدرب ${state.manager.name}",
                                "${club.nameEn} Board Issues Public Vote of Confidence in ${state.manager.name}",
                                "استقرار فني وجماهيري كبير قبل المباريات المقبلة.",
                                "Public backing energizes supporters and the dressing room.",
                                category = "BOARD"
                            )
                        ) + state.news
                    )
                    updated to "Board issued public backing (+7% Board, +5% Fans)!"
                } else {
                    state to "Win matches first to earn a public vote of confidence."
                }
            }
        }
    }

    private data class SpeechOutcome(
        val morale: Int,
        val chem: Int,
        val fit: Int,
        val titleAr: String,
        val titleEn: String,
        val msg: String
    )

    fun giveTeamDressingSpeech(state: CareerSaveState, speechType: String): Pair<CareerSaveState, String> {
        val club = state.clubs.firstOrNull { it.id == state.activeClubId }
            ?: return state to "No active club"
        val key = "speech_s${state.seasonNumber}_w${state.currentWeek}"
        if (state.news.any { it.id == key }) {
            return state to "You already addressed the full squad this week!"
        }
        val outcome = when (speechType) {
            "FIRE_UP" -> SpeechOutcome(8, 2, -2,
                "خطاب ناري من ${state.manager.name} يشعل حماس لاعبي ${club.nameAr}",
                "${state.manager.name} Delivers Fiery Dressing Room Speech",
                "Squad fired up! (+8 Morale, +2 Chemistry)")
            "UNITE" -> SpeechOutcome(4, 7, 0,
                "جلسة وحدة وانسجام داخل غرفة ملابس ${club.nameAr}",
                "${club.nameEn} Hold Team Bonding Session",
                "Team unity boosted! (+4 Morale, +7 Chemistry)")
            else -> SpeechOutcome(3, 1, 8,
                "${state.manager.name} يمنح اللاعبين حصة استشفاء وراحة ذهنية",
                "${state.manager.name} Runs Recovery & Mental Reset Session",
                "Squad refreshed! (+8 Fitness, +3 Morale)")
        }
        val updated = state.copy(
            players = state.players.map { p ->
                if (p.clubId == club.id && p.youthTier == YouthTier.FIRST_TEAM && !p.isRetired) {
                    p.copy(
                        morale = (p.morale + outcome.morale).coerceIn(20, 100),
                        chemistry = (p.chemistry + outcome.chem).coerceIn(20, 100),
                        fitness = (p.fitness + outcome.fit).coerceIn(25, 100)
                    )
                } else p
            },
            news = listOf(
                NewsArticle(
                    key, state.currentWeek, state.seasonNumber,
                    outcome.titleAr, outcome.titleEn,
                    "رد فعل إيجابي قوي من نجوم الفريق.",
                    "Players responded strongly inside the dressing room."
                )
            ) + state.news
        )
        return updated to outcome.msg
    }

    fun dispatchScout(
        state: CareerSaveState,
        continent: Continent,
        focus: String
    ): Pair<CareerSaveState, List<Player>> {
        val club = state.clubs.firstOrNull { it.id == state.activeClubId }
        val clubMap = state.clubs.associateBy { it.id }
        val judgingAbility = (58 + state.manager.skills.scouting / 2).coerceIn(55, 96)
        val judgingPotential = (62 + state.manager.skills.scouting / 2).coerceIn(60, 98)

        val candidates = state.players.filter { p ->
            !p.isRetired &&
                p.clubId != state.activeClubId &&
                p.clubId != "LEGENDS_POOL" &&
                (clubMap[p.clubId]?.continent == continent || p.clubId == "FREE_AGENT")
        }

        val discovered = candidates
            .sortedByDescending { p ->
                val budgetBonus = if (club != null && p.marketValue <= maxOf(club.transferBudget * 2, 500_000L)) 18 else 0
                val wonderBonus = if (p.isWonderkid || p.age <= 21) 16 else 0
                val focusBonus = when (focus) {
                    "FREE" -> if (p.clubId == "FREE_AGENT" || p.contractYearsLeft <= 1) 25 else 0
                    "ATTACK" -> if (p.position.line == 3) 14 else 0
                    "DEFENSE" -> if (p.position.line <= 1) 14 else 0
                    else -> wonderBonus
                }
                p.potential + budgetBonus + focusBonus - (if (p.id in state.scoutReportPlayerIds) 12 else 0)
            }
            .take(4)

        val scout = Scout(
            id = "sc_${System.currentTimeMillis()}",
            name = "Chief Scout (${continent.labelEn})",
            continent = continent,
            judgingAbility = judgingAbility,
            judgingPotential = judgingPotential,
            targetAttribute = focus,
            trackingPlayerId = discovered.firstOrNull()?.id,
            weeksRemaining = 0
        )

        val mergedReports = (discovered.map { it.id } + state.scoutReportPlayerIds).distinct().take(12)
        val namesSummary = if (discovered.isEmpty()) {
            "No standout players found"
        } else {
            discovered.joinToString(" • ") { "${it.name} (${it.position.code} ${it.overall}→${it.potential})" }
        }
        val reportMsg = InboxMessage(
            id = "scout_rep_${state.currentWeek}_${continent.name}",
            senderName = "كشاف ${continent.labelAr}",
            senderType = MessageSenderType.ANALYST,
            titleAr = "📋 تقرير كشافين جديد من ${continent.labelAr} (${discovered.size} لاعبين)",
            titleEn = "📋 New Scouting Dossier: ${continent.labelEn} (${discovered.size} Targets)",
            bodyAr = namesSummary,
            bodyEn = namesSummary,
            week = state.currentWeek
        )

        return state.copy(
            scouts = (state.scouts + scout).takeLast(6),
            scoutReportPlayerIds = mergedReports,
            inbox = (listOf(reportMsg) + state.inbox).take(35)
        ) to discovered
    }

    fun applySponsorAdReward(
        state: CareerSaveState,
        source: String,
        grantCount: Int = 1
    ): Pair<CareerSaveState, Long> {
        val count = grantCount.coerceAtLeast(1)
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return state to 0L
        val payout = CareerEngine.computeSponsorGrant(club) * count
        val isPostMatch = source == "POST_MATCH"
        val updatedClubs = state.clubs.map { c ->
            if (c.id == club.id) {
                val newCash = c.cashBalance + payout
                c.copy(
                    transferBudget = c.transferBudget + payout,
                    cashBalance = newCash,
                    ffpWarning = if (newCash > 0L) false else c.ffpWarning
                )
            } else c
        }
        val updatedPlayers = if (isPostMatch) {
            state.players.map { p ->
                if (p.clubId == club.id && p.youthTier == YouthTier.FIRST_TEAM && !p.isRetired) {
                    p.copy(
                        fitness = (p.fitness + 6).coerceAtMost(100),
                        morale = (p.morale + 4).coerceAtMost(100)
                    )
                } else p
            }
        } else state.players

        val article = NewsArticle(
            id = "spon_${source}_${state.seasonNumber}_${state.currentWeek}_${System.currentTimeMillis()}",
            week = state.currentWeek,
            season = state.seasonNumber,
            headlineAr = "💼 رعاية فورية: ${club.nameAr} يحصل على منحة ${CareerEngine.formatMoney(payout)}!",
            headlineEn = "💼 Official Sponsor Grant: ${club.nameEn} Receives ${CareerEngine.formatMoney(payout)}!",
            bodyAr = if (isPostMatch) {
                "دعم استثنائي للخزينة واستشفاء فوري للاعبين (+6 لياقة، +4 معنويات)."
            } else {
                "تم ضخ المنحة مباشرة في ميزانية الانتقالات وخزينة النادي."
            },
            bodyEn = if (isPostMatch) {
                "Fresh sponsor cash boost plus instant post-match squad recovery (+6 Fitness, +4 Morale)."
            } else {
                "Sponsor funds injected directly into transfer budget & club cash balance."
            },
            category = "SPONSOR"
        )

        return state.copy(
            clubs = updatedClubs,
            players = updatedPlayers,
            news = (listOf(article) + state.news).take(40)
        ) to payout
    }

    fun applyPostMatchRecovery(state: CareerSaveState): CareerSaveState {
        val clubId = state.activeClubId
        if (clubId.isBlank()) return state
        return state.copy(
            players = state.players.map { p ->
                if (p.clubId == clubId && p.youthTier == YouthTier.FIRST_TEAM && !p.isRetired) {
                    p.copy(
                        fitness = (p.fitness + 6).coerceAtMost(100),
                        morale = (p.morale + 4).coerceAtMost(100)
                    )
                } else p
            }
        )
    }
}
