package com.example.engine

import com.example.data.model.*
import com.example.data.world.WorldGenerator
import kotlin.math.abs
import kotlin.math.max
import kotlin.random.Random

object CareerEngine {

    data class SeasonCalendarInfo(
        val week: Int,
        val monthAr: String,
        val monthEn: String,
        val isWindowOpen: Boolean,
        val isDeadlineDay: Boolean,
        val windowLabelAr: String,
        val windowLabelEn: String
    )

    fun getSeasonCalendar(week: Int): SeasonCalendarInfo {
        val w = week.coerceAtLeast(1)
        val (monthAr, monthEn) = when {
            w in 1..4 -> "أغسطس" to "Aug"
            w in 5..7 -> "سبتمبر" to "Sep"
            w in 8..10 -> "أكتوبر" to "Oct"
            w in 11..13 -> "نوفمبر" to "Nov"
            w in 14..15 -> "ديسمبر" to "Dec"
            w in 16..19 -> "يناير" to "Jan"
            w in 20..22 -> "فبراير" to "Feb"
            w in 23..25 -> "مارس" to "Mar"
            w in 26..28 -> "أبريل" to "Apr"
            else -> "مايو" to "May"
        }
        val isSummer = w in 1..4
        val isWinter = w in 16..19
        val isOpen = isSummer || isWinter
        val isDeadline = w == 4 || w == 19
        val (lblAr, lblEn) = when {
            w == 4 -> "آخر يوم في ميركاتو الصيف" to "Summer Deadline Day"
            w == 19 -> "آخر يوم في ميركاتو يناير" to "January Deadline Day"
            isSummer -> "الميركاتو الصيفي مفتوح (أغسطس)" to "Summer Window Open (Aug)"
            isWinter -> "الميركاتو الشتوي مفتوح (يناير)" to "Winter Window Open (Jan)"
            w < 16 -> "الميركاتو مغلق • يفتح في يناير" to "Window Closed • Opens Jan (W16)"
            else -> "الميركاتو مغلق • يفتح في الصيف" to "Window Closed • Opens Summer (W1)"
        }
        return SeasonCalendarInfo(
            week = w,
            monthAr = monthAr,
            monthEn = monthEn,
            isWindowOpen = isOpen,
            isDeadlineDay = isDeadline,
            windowLabelAr = lblAr,
            windowLabelEn = lblEn
        )
    }

    fun selectStarterClub(state: CareerSaveState, clubId: String): CareerSaveState {
        val club = state.clubs.firstOrNull { it.id == clubId } ?: return state
        val tactics = WorldGenerator.buildBestTacticsForClub(clubId, state.players)
        val league = state.leagues.firstOrNull { it.id == club.leagueId }
        val welcomeMsg = InboxMessage(
            id = "msg_start_${club.id}",
            senderName = "رئيس نادي ${club.nameAr}",
            senderType = MessageSenderType.BOARD,
            titleAr = "أهلاً بك مدرباً لنادي ${club.nameAr}",
            titleEn = "Welcome as Head Coach of ${club.nameEn}",
            bodyAr = "نرحب بك في ${club.stadiumName}. ميزانية الانتقالات ${formatMoney(club.transferBudget)} والهدف: ${club.boardExpectationAr}.",
            bodyEn = "Welcome to ${club.stadiumName}. Transfer budget: ${formatMoney(club.transferBudget)}. Target: ${club.boardExpectationEn}.",
            week = state.currentWeek
        )
        return state.copy(
            activeClubId = clubId,
            hasSelectedStarterClub = true,
            weeksAtCurrentClub = 0,
            tactics = tactics,
            savedTactics = listOf(tactics),
            inbox = listOf(welcomeMsg) + state.inbox,
            news = listOf(
                NewsArticle(
                    id = "news_hire_${club.id}",
                    week = state.currentWeek,
                    season = state.seasonNumber,
                    headlineAr = "${club.nameAr} يعين المدرب المغمور ${state.manager.name}",
                    headlineEn = "${club.nameEn} Appoints Unknown Coach ${state.manager.name}",
                    bodyAr = "في مفاجأة لجماهير ${league?.nameAr ?: "الدوري"}، قرر النادي منح الثقة للمدرب الشاب ليبدأ مسيرته من الصفر.",
                    bodyEn = "The ${league?.nameEn ?: "league"} underdogs hand a first-ever senior job to rookie manager ${state.manager.name}."
                )
            ) + state.news
        )
    }

    fun applyUserMatchResult(state: CareerSaveState, live: LiveMatchState): CareerSaveState {
        val rng = Random(live.fixtureId.hashCode() + state.currentWeek)
        val userClub = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return state
        val userLeague = state.leagues.firstOrNull { it.id == userClub.leagueId }

        val userGoals = if (live.isUserHome) live.homeScore else live.awayScore
        val oppGoals = if (live.isUserHome) live.awayScore else live.homeScore
        val won = userGoals > oppGoals
        val draw = userGoals == oppGoals
        val lost = userGoals < oppGoals
        val cleanSheet = oppGoals == 0
        val margin = userGoals - oppGoals

        // Update fixture as played
        val updatedFixtures = state.fixtures.map { fx ->
            if (fx.id == live.fixtureId) {
                fx.copy(homeScore = live.homeScore, awayScore = live.awayScore, isPlayed = true)
            } else fx
        }.toMutableList()

        // Simulate all other fixtures of this matchday across the entire world!
        val clubMap = state.clubs.associateBy { it.id }
        val playedRoundResults = mutableListOf<Fixture>()

        for (i in updatedFixtures.indices) {
            val fx = updatedFixtures[i]
            if (!fx.isPlayed && fx.matchday == (userLeague?.currentMatchday ?: state.currentWeek)) {
                val hc = clubMap[fx.homeClubId]
                val ac = clubMap[fx.awayClubId]
                if (hc != null && ac != null) {
                    val (hg, ag) = MatchEngine.quickSimAiFixture(hc, ac, rng)
                    val done = fx.copy(homeScore = hg, awayScore = ag, isPlayed = true)
                    updatedFixtures[i] = done
                    playedRoundResults.add(done)
                }
            }
        }
        val userFx = updatedFixtures.firstOrNull { it.id == live.fixtureId }
        if (userFx != null) playedRoundResults.add(userFx)

        // Update all league standings & matchday counters
        val updatedLeagues = state.leagues.map { league ->
            val leaguePlayed = playedRoundResults.filter { it.competitionId == league.id }
            var newStandings = league.standings
            for (fx in leaguePlayed) {
                newStandings = updateStandingsRow(newStandings, fx.homeClubId, fx.awayClubId, fx.homeScore ?: 0, fx.awayScore ?: 0)
            }
            newStandings = newStandings.sortedWith(
                compareByDescending<StandingRow> { it.points }
                    .thenByDescending { it.goalDifference }
                    .thenByDescending { it.goalsFor }
            )
            league.copy(
                standings = newStandings,
                currentMatchday = (league.currentMatchday + 1).coerceAtMost(league.totalMatchdays + 1)
            )
        }

        // Update player stats, fatigue, injuries, morale
        val starterIds = state.tactics.starterIds.toSet()
        val updatedPlayers = state.players.map { p ->
            if (p.clubId == userClub.id && p.youthTier == YouthTier.FIRST_TEAM) {
                var newGoals = p.seasonGoals
                var newAssists = p.seasonAssists
                var newApps = p.seasonApps
                var newCs = p.seasonCleanSheets
                var newFit = p.fitness
                var newMorale = p.morale
                var newInj = p.injuryType
                var newInjWeeks = p.injuryWeeksLeft
                var newYellows = p.yellowCards
                var newSusp = p.suspensionMatches

                if (p.id in starterIds && p.injuryWeeksLeft == 0 && p.suspensionMatches == 0) {
                    newApps++
                    if (cleanSheet && p.position == Position.GK) newCs++
                    val goalsScored = live.events.count { it.playerName == p.name && (it.type == MatchEventType.GOAL || it.type == MatchEventType.PENALTY_SCORED || it.type == MatchEventType.FREE_KICK_GOAL) }
                    val assistsMade = live.events.count { it.assistName == p.name }
                    newGoals += goalsScored
                    newAssists += assistsMade
                    val gotRed = live.events.any { it.playerName == p.name && (it.type == MatchEventType.RED_CARD || it.type == MatchEventType.VAR_RED_UPGRADE) }
                    val gotYellow = live.events.any { it.playerName == p.name && it.type == MatchEventType.YELLOW_CARD }
                    if (gotRed) {
                        newSusp = 1
                        newMorale = (newMorale - 5).coerceIn(20, 100)
                    } else if (gotYellow) {
                        newYellows += 1
                        if (newYellows >= 5) {
                            newSusp = 1
                            newYellows = 0
                        }
                    }
                    val fatigueHit = when {
                        state.weeklyTraining.intensity == 3 -> 16
                        live.weather == WeatherType.HEAT -> 14
                        else -> 10
                    }
                    newFit = (p.fitness - fatigueHit).coerceIn(35, 100)
                    newMorale = (newMorale + if (won) 5 else if (lost) -5 else 1).coerceIn(20, 100)
                    // Small injury chance
                    if (rng.nextInt(100) < (if (p.fitness < 55) 9 else 2)) {
                        val inj = listOf(InjuryType.HAMSTRING_STRAIN, InjuryType.MUSCLE_TEAR, InjuryType.ANKLE_FRACTURE).random(rng)
                        newInj = inj
                        newInjWeeks = max(1, inj.baseWeeks - userClub.rehabLevel / 2)
                    }
                } else {
                    // Bench/reserves recover fitness; tick down injuries and suspensions
                    newFit = (p.fitness + 14).coerceAtMost(100)
                    if (p.suspensionMatches > 0) {
                        newSusp = max(0, p.suspensionMatches - 1)
                    }
                    if (p.injuryWeeksLeft > 0) {
                        newInjWeeks = max(0, p.injuryWeeksLeft - 1)
                        if (newInjWeeks == 0) newInj = InjuryType.NONE
                    } else if (p.overall >= 72 && p.id !in starterIds && p.suspensionMatches == 0 && rng.nextInt(100) < 18) {
                        newMorale = (p.morale - 4).coerceIn(20, 100)
                    }
                }

                val matchRating = live.playerRatings[p.id] ?: if (won) 7.5f else if (draw) 6.7f else 6.0f
                val newAvg = ((p.averageMatchRating * 4f + matchRating) / 5f)
                val nextVal = recalculateMarketValue(
                    ovr = p.overall,
                    potential = p.potential,
                    age = p.age,
                    contractYearsLeft = p.contractYearsLeft,
                    avgRating = newAvg,
                    seasonGoals = newGoals,
                    injuryWeeksLeft = newInjWeeks,
                    isFreeAgent = p.clubId == "FREE_AGENT",
                    isLegend = p.isLegendCard
                )
                val trend = when {
                    nextVal > (p.marketValue * 1.015).toLong() -> 1
                    nextVal < (p.marketValue * 0.985).toLong() -> -1
                    else -> p.marketTrend
                }
                val happyReason = when {
                    newSusp > 0 -> "موقوف ($newSusp مباراة)" to "Suspended ($newSusp match ban)"
                    newInjWeeks > 0 -> "مصاب (${newInj.labelAr})" to "Injured (${newInj.labelEn})"
                    newMorale >= 82 -> "في قمة السعادة والانسجام" to "Thriving in top form"
                    newMorale <= 48 -> "منزعج من قلة المشاركة أو النتائج" to "Unhappy with playing time/results"
                    else -> "مستقر ومركز في التدريبات" to "Settled and focused"
                }
                p.copy(
                    seasonGoals = newGoals,
                    seasonAssists = newAssists,
                    seasonApps = newApps,
                    seasonCleanSheets = newCs,
                    careerGoals = p.careerGoals + (newGoals - p.seasonGoals),
                    careerAssists = p.careerAssists + (newAssists - p.seasonAssists),
                    careerApps = p.careerApps + (newApps - p.seasonApps),
                    fitness = newFit,
                    morale = newMorale,
                    injuryType = newInj,
                    injuryWeeksLeft = newInjWeeks,
                    yellowCards = newYellows,
                    suspensionMatches = newSusp,
                    averageMatchRating = newAvg,
                    marketValue = nextVal,
                    marketTrend = trend,
                    wantsTransfer = newMorale <= 42 || p.wantsTransfer,
                    happinessReasonAr = happyReason.first,
                    happinessReasonEn = happyReason.second
                )
            } else if (p.clubId != userClub.id && p.youthTier == YouthTier.FIRST_TEAM && p.position == Position.ST && rng.nextInt(100) < 28) {
                val aiGoals = p.seasonGoals + 1
                val aiRating = (p.averageMatchRating + 0.08f).coerceAtMost(8.8f)
                val aiVal = recalculateMarketValue(
                    ovr = p.overall, potential = p.potential, age = p.age,
                    contractYearsLeft = p.contractYearsLeft, avgRating = aiRating,
                    seasonGoals = aiGoals, injuryWeeksLeft = p.injuryWeeksLeft,
                    isFreeAgent = p.clubId == "FREE_AGENT", isLegend = p.isLegendCard
                )
                p.copy(
                    seasonGoals = aiGoals,
                    seasonApps = p.seasonApps + 1,
                    careerGoals = p.careerGoals + 1,
                    careerApps = p.careerApps + 1,
                    averageMatchRating = aiRating,
                    marketValue = aiVal,
                    marketTrend = if (aiVal > p.marketValue) 1 else p.marketTrend
                )
            } else {
                p
            }
        }

        // Manager reputation, stats, skill points, board satisfaction, gate receipts
        val prevStats = state.manager.stats
        val newStreak = if (won) prevStats.currentWinStreak + 1 else 0
        val repDelta = when {
            won && live.isDerby -> 65
            won -> 35
            draw -> 10
            else -> -12
        }
        val newRep = (state.manager.reputation + repDelta).coerceIn(0, 10000)
        val newStats = prevStats.copy(
            matches = prevStats.matches + 1,
            wins = prevStats.wins + if (won) 1 else 0,
            draws = prevStats.draws + if (draw) 1 else 0,
            losses = prevStats.losses + if (lost) 1 else 0,
            goalsFor = prevStats.goalsFor + userGoals,
            goalsAgainst = prevStats.goalsAgainst + oppGoals,
            derbyWins = prevStats.derbyWins + if (won && live.isDerby) 1 else 0,
            currentWinStreak = newStreak,
            bestWinStreak = max(prevStats.bestWinStreak, newStreak),
            biggestWinMargin = max(prevStats.biggestWinMargin, margin),
            biggestWinScore = if (margin > prevStats.biggestWinMargin) "$userGoals-$oppGoals vs ${if (live.isUserHome) live.awayName else live.homeName}" else prevStats.biggestWinScore
        )

        val newRating = (45 + newRep / 110 + newStats.trophies * 2).coerceIn(40, 99)
        val updatedManager = state.manager.copy(
            reputation = newRep,
            rating = newRating,
            personalBank = state.manager.personalBank + state.manager.weeklySalary,
            skillPoints = state.manager.skillPoints + if (won) 1 else 0,
            stats = newStats
        )

        // Matchday ticket income + sports city passive income
        val attendance = (userClub.stadiumCapacity * (0.55f + userClub.fanHappiness / 240f)).toLong()
        val matchIncome = if (live.isUserHome) attendance * userClub.ticketPrice else 0L
        val passiveCityIncome = userClub.sportsCityLevel * 65_000L + userClub.adBoardsCount * 12_000L
        val boardDelta = when {
            won && live.isDerby -> 8
            won -> 4
            draw -> 0
            lost && live.isDerby -> -9
            else -> -5
        }
        val newSatisfaction = (userClub.boardSatisfaction + boardDelta).coerceIn(0, 100)
        val newFanHappy = (userClub.fanHappiness + boardDelta).coerceIn(0, 100)

        val updatedClubs = state.clubs.map { c ->
            if (c.id == userClub.id) {
                c.copy(
                    cashBalance = c.cashBalance + matchIncome + passiveCityIncome,
                    transferBudget = c.transferBudget + (matchIncome / 4),
                    boardSatisfaction = newSatisfaction,
                    fanHappiness = newFanHappy,
                    pitchCondition = (c.pitchCondition - if (live.weather == WeatherType.RAIN) 6 else 2).coerceIn(40, 100)
                )
            } else c
        }

        // Check if sacked!
        val isSackedNow = newSatisfaction <= 14 && state.manager.stats.matches >= 5

        val nextWeek = state.currentWeek + 1
        val nextWeeksAtClub = state.weeksAtCurrentClub + 1

        // AI manager movements (more frequent during mid-season window or crisis)
        val moveChance = if (nextWeek in 13..17) 55 else 25
        val newAiMoves = if (rng.nextInt(100) < moveChance) {
            generateAiManagerMovement(updatedClubs, nextWeek, state.seasonNumber, rng)
        } else emptyList()

        // Update daily challenges & grant rewards on newly completed challenges
        var challengeBonusCash = 0L
        var challengeBonusRep = 0
        val completedChallengeTitles = mutableListOf<Pair<String, String>>()
        val evaluatedChallenges = state.dailyChallenges.map { dc ->
            if (dc.completed) return@map dc
            val nowDone = when {
                dc.id.startsWith("dc_1") -> won && cleanSheet
                dc.id.startsWith("dc_2") -> userGoals >= 3
                dc.id.startsWith("wc_1") -> newStreak >= 3
                dc.id.startsWith("dc_win_") -> won
                dc.id.startsWith("dc_margin_") -> margin >= 2
                else -> false
            }
            if (nowDone) {
                challengeBonusCash += dc.rewardCash
                challengeBonusRep += dc.rewardRep
                completedChallengeTitles.add(dc.titleAr to dc.titleEn)
                dc.copy(completed = true)
            } else dc
        }
        val updatedChallenges = if (nextWeek % 4 == 0 && evaluatedChallenges.any { it.completed }) {
            evaluatedChallenges.mapIndexed { idx, dc ->
                if (!dc.completed) dc else when (idx) {
                    0 -> DailyChallenge("dc_win_w$nextWeek", "حقق الانتصار في المباراة القادمة", "Win your next official match", 120_000L, 40, isWeekly = false)
                    1 -> DailyChallenge("dc_margin_w$nextWeek", "فُز بفارق هدفين على الأقل", "Win by a 2+ goal margin", 220_000L, 65, isWeekly = false)
                    else -> DailyChallenge("wc_1_w$nextWeek", "سلسلة 3 انتصارات متتالية جديدة", "Build a fresh 3-match winning streak", 500_000L, 120, isWeekly = true)
                }
            }
        } else evaluatedChallenges
        val managerAfterChallenges = updatedManager.copy(
            reputation = (updatedManager.reputation + challengeBonusRep).coerceIn(0, 10000)
        )
        val clubsAfterChallenges = updatedClubs.map { c ->
            if (c.id == userClub.id && challengeBonusCash > 0L) {
                c.copy(
                    transferBudget = c.transferBudget + challengeBonusCash,
                    cashBalance = c.cashBalance + challengeBonusCash
                )
            } else c
        }
        val oppClubId = if (live.isUserHome) live.awayClubId else live.homeClubId
        val prevRel = state.managerRelationships[oppClubId] ?: 0
        val relShift = when {
            live.isDerby && won -> -10
            won -> -3
            draw -> 2
            else -> -4
        }
        val updatedRelationships = state.managerRelationships + (oppClubId to (prevRel + relShift).coerceIn(-100, 100))

        // Social media reaction & news
        val socialPost = SocialPost(
            id = "soc_${state.currentWeek}_${rng.nextInt(9999)}",
            handle = "@${userClub.shortName}_Ultra",
            authorName = "Fans Voice",
            textAr = if (won) "أداء عالمي بقيادة ${state.manager.name}! الفوز $userGoals-$oppGoals أسعد الملايين!" else "نحتاج تصحيح المسار يا كوتش، النتيجة $userGoals-$oppGoals غير مرضية.",
            textEn = if (won) "What a night under ${state.manager.name}! $userGoals-$oppGoals victory sends the fans home singing!" else "Tough $userGoals-$oppGoals result. Fans demand tactical adjustments next week.",
            likes = rng.nextInt(400, 9500),
            isPositive = won || draw,
            week = nextWeek
        )

        val extraInbox = mutableListOf<InboxMessage>()
        if (isSackedNow) {
            extraInbox.add(
                InboxMessage(
                    id = "msg_sack_${state.currentWeek}",
                    senderName = "مجلس الإدارة",
                    senderType = MessageSenderType.BOARD,
                    titleAr = "قرار إقالة رسمي",
                    titleEn = "Official Termination Notice",
                    bodyAr = "نظراً لتراجع النتائج وانخفاض رضا الإدارة، تقرر إنهاء التعاقد معك. يمكنك التقديم على عروض الأندية الجديدة فوراً.",
                    bodyEn = "Following disappointing results, the board has relieved you of your duties. Check the Jobs Hub to restart with a new club!",
                    week = nextWeek
                )
            )
        } else if (rng.nextInt(100) < 25) {
            extraInbox.add(
                InboxMessage(
                    id = "msg_rumor_${state.currentWeek}",
                    senderName = "صحفي رياضي",
                    senderType = MessageSenderType.MEDIA,
                    titleAr = "شائعة رحيلك عن النادي!",
                    titleEn = "Media Rumor: Linked With Rival Job!",
                    bodyAr = "الصحافة تتحدث أنك قد ترحل قريباً لتدريب نادٍ أكبر. ما ردك الرسمي؟",
                    bodyEn = "Press outlets claim you are eyeing a move away from the club. How do you respond?",
                    week = nextWeek,
                    actionType = "RUMOR_RESPONSE"
                )
            )
        }

        // Achievements check
        val updatedAch = state.achievements.map { a ->
            when {
                a.id == "ach_1" && won && !a.unlocked -> a.copy(unlocked = true, unlockedSeason = state.seasonNumber)
                a.id == "ach_3" && won && live.isDerby && !a.unlocked -> a.copy(unlocked = true, unlockedSeason = state.seasonNumber)
                else -> a
            }
        }

        val cal = getSeasonCalendar(nextWeek)
        val transferOpen = cal.isWindowOpen
        val deadlineDay = cal.isDeadlineDay

        // Live World AI-to-AI Transfers when window is open
        val (worldTransferPlayers, worldTransferClubs, worldTransferNews) = if (transferOpen && rng.nextInt(100) < (if (deadlineDay) 85 else 42)) {
            simulateAiWorldTransfer(updatedPlayers, clubsAfterChallenges, userClub.id, nextWeek, state.seasonNumber, deadlineDay, rng)
        } else {
            Triple(updatedPlayers, clubsAfterChallenges, emptyList())
        }

        val challengeNews = completedChallengeTitles.mapIndexed { idx, (tAr, tEn) ->
            NewsArticle(
                id = "ch_${state.currentWeek}_$idx",
                week = nextWeek,
                season = state.seasonNumber,
                headlineAr = "🏅 إنجاز مكتمل: $tAr!",
                headlineEn = "🏅 Challenge Complete: $tEn!",
                bodyAr = "حصل ناديك على مكافأة فورية ${formatMoney(challengeBonusCash)} وارتفعت سمعتك!",
                bodyEn = "Bonus unlocked: ${formatMoney(challengeBonusCash)} added to your transfer budget!",
                category = "ACHIEVEMENT"
            )
        }

        // Generate incoming AI bids for user's top/wonderkid players when transfer window is open
        val incomingOffers = if (transferOpen && !isSackedNow && rng.nextInt(100) < 65) {
            val targets = worldTransferPlayers.filter { it.clubId == userClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
                .sortedByDescending { it.overall + if (it.isWonderkid) 12 else 0 }
                .take(4)
            val bidder = worldTransferClubs.filter { it.id != userClub.id && it.reputation >= userClub.reputation }.randomOrNull(rng)
            val bidTarget = targets.randomOrNull(rng)
            if (bidder != null && bidTarget != null) {
                val bidFee = (bidTarget.marketValue * (0.95f + rng.nextFloat() * 0.35f)).toLong().coerceAtLeast(30_000L)
                listOf(
                    TransferOffer(
                        id = "in_${bidTarget.id}_w$nextWeek",
                        playerId = bidTarget.id,
                        playerName = bidTarget.name,
                        fromClubId = bidder.id,
                        toClubId = userClub.id,
                        fee = bidFee,
                        sellOnPercent = 10,
                        isIncomingToUser = true,
                        status = "PENDING"
                    )
                )
            } else emptyList()
        } else emptyList()

        val mergedIncoming = (incomingOffers + state.transferOffers.filter { it.status == "PENDING" }).distinctBy { it.playerId }.take(4)

        val baseNextState = state.copy(
            currentWeek = nextWeek,
            weeksAtCurrentClub = nextWeeksAtClub,
            transferWindowOpen = transferOpen,
            isDeadlineDay = deadlineDay,
            manager = managerAfterChallenges,
            leagues = updatedLeagues,
            clubs = worldTransferClubs,
            players = worldTransferPlayers,
            fixtures = updatedFixtures,
            transferOffers = mergedIncoming,
            managerMovements = (newAiMoves + state.managerMovements).take(15),
            managerRelationships = updatedRelationships,
            dailyChallenges = updatedChallenges,
            weeklyTraining = state.weeklyTraining.copy(closedCampActive = false),
            news = (worldTransferNews + challengeNews + state.news).take(40),
            socialFeed = (listOf(socialPost) + state.socialFeed).take(25),
            inbox = (extraInbox + state.inbox).take(35),
            achievements = updatedAch,
            isSacked = isSackedNow,
            activeClubId = if (isSackedNow) "" else state.activeClubId
        )

        // Realistic, event-driven Job Offer evaluation (with 3-day expiry tick)
        val afterTick = tickPendingJobOffers(baseNextState)
        return if (isSackedNow) {
            // Sacked managers can receive immediate rebuild offers matching their reputation
            evaluateJobOffers(
                state = afterTick,
                trigger = JobOfferTrigger.WINTER_WINDOW,
                aiMovedClubs = newAiMoves,
                bypassStartAndTenure = true,
                rng = rng
            )
        } else {
            // Realistic timing: automatic job offers ONLY arrive during Start of Season (finishSeasonAndAdvance)
            // or Mid-Season January window (Weeks 16-19). No random mid-season streak spam!
            val trigger = when {
                nextWeek in 16..19 -> JobOfferTrigger.WINTER_WINDOW
                else -> JobOfferTrigger.NONE
            }
            evaluateJobOffers(
                state = afterTick,
                trigger = trigger,
                aiMovedClubs = newAiMoves,
                rng = rng
            )
        }
    }

    fun finishSeasonAndAdvance(state: CareerSaveState): CareerSaveState {
        val rng = Random(state.seasonNumber * 997 + System.currentTimeMillis().toInt())
        val userClub = state.clubs.firstOrNull { it.id == state.activeClubId }
        val userLeague = userClub?.let { uc -> state.leagues.firstOrNull { it.id == uc.leagueId } }

        val newClubs = state.clubs.toMutableList()
        val newAwards = state.seasonAwards.toMutableList()
        val newDocs = state.documentaryMoments.toMutableList()
        val extraSeasonInbox = mutableListOf<InboxMessage>()
        var trophiesWonThisSeason = 0
        var promoRepBonus = 0
        val cvTrophies = mutableListOf<String>()

        val sortedByLeagueId = state.leagues.associate { l ->
            l.id to l.standings.sortedWith(
                compareByDescending<StandingRow> { it.points }
                    .thenByDescending { it.goalDifference }
                    .thenByDescending { it.goalsFor }
            )
        }

        // Resolve Champion Trophies, Prize Money & Season Awards for every league
        val awardedLeagues = state.leagues.map { league ->
            val sorted = sortedByLeagueId[league.id] ?: emptyList()
            val champId = sorted.firstOrNull()?.clubId
            val champClub = newClubs.firstOrNull { it.id == champId }

            if (champClub != null && champClub.id == userClub?.id) {
                trophiesWonThisSeason++
                cvTrophies.add(league.nameEn)
                newDocs.add(
                    DocumentaryMoment(
                        season = state.seasonNumber,
                        titleAr = "التتويج بلقب ${league.nameAr}",
                        titleEn = "${league.nameEn} Champions!",
                        detailAr = "رفع الكأس وسط احتفالات تاريخية لجماهير ${champClub.nameAr}.",
                        detailEn = "Lifted the trophy with ${champClub.nameEn} after an unforgettable campaign."
                    )
                )
            }

            // Prize money for user club
            if (userClub != null && userClub.leagueId == league.id) {
                val rank = sorted.indexOfFirst { it.clubId == userClub.id }.coerceAtLeast(0)
                val prize = max(50_000L, league.prizeFirst - rank * league.prizePerRank)
                val idx = newClubs.indexOfFirst { it.id == userClub.id }
                if (idx >= 0) {
                    val c = newClubs[idx]
                    newClubs[idx] = c.copy(
                        cashBalance = c.cashBalance + prize + c.sponsorIncomePerSeason,
                        transferBudget = c.transferBudget + (prize / 2),
                        museumTrophies = if (rank == 0) c.museumTrophies + TrophyRecord(league.nameAr, league.nameEn, state.seasonNumber, "LEAGUE") else c.museumTrophies
                    )
                }
            }

            val topScorer = state.players.filter { p -> p.clubId in league.clubIds }.maxByOrNull { it.seasonGoals }
            newAwards.add(
                SeasonAward(
                    season = state.seasonNumber,
                    leagueName = league.nameEn,
                    bestManager = if (champClub?.id == userClub?.id) state.manager.name else (champClub?.aiManagerName ?: "Coach"),
                    bestPlayer = state.players.filter { it.clubId in league.clubIds }.maxByOrNull { it.averageMatchRating }?.name ?: "Star",
                    topScorer = "${topScorer?.name ?: "Striker"} (${topScorer?.seasonGoals ?: 0}G)",
                    bestGoalkeeper = state.players.filter { it.clubId in league.clubIds && it.position == Position.GK }.maxByOrNull { it.seasonCleanSheets }?.name ?: "Keeper",
                    goldenBoy = state.players.filter { it.clubId in league.clubIds && it.age <= 21 }.maxByOrNull { it.overall }?.name ?: "Wonderkid",
                    teamOfSeasonSummary = "4-3-3 Elite XI led by ${champClub?.nameEn ?: "Champions"}"
                )
            )
            league
        }.toMutableList()

        // Execute Real Reciprocal Promotion & Relegation Across Connected League Tiers!
        val leagueIdxById = awardedLeagues.mapIndexed { i, l -> l.id to i }.toMap()
        val processedPairs = mutableSetOf<String>()
        for (upper in awardedLeagues.toList()) {
            val lowerId = upper.relegatedToLeagueId ?: continue
            val lowerIdx = leagueIdxById[lowerId] ?: continue
            val upperIdx = leagueIdxById[upper.id] ?: continue
            val lower = awardedLeagues[lowerIdx]
            if (lower.promotedToLeagueId != upper.id) continue
            val pairKey = "${upper.id}->${lower.id}"
            if (!processedPairs.add(pairKey)) continue

            val upperSorted = sortedByLeagueId[upper.id] ?: emptyList()
            val lowerSorted = sortedByLeagueId[lower.id] ?: emptyList()
            val swapCount = minOf(upper.relegationSpots, lower.promotionSpots, upperSorted.size / 2, lowerSorted.size / 2)
            if (swapCount <= 0) continue

            val relegatedIds = upperSorted.takeLast(swapCount).map { it.clubId }.toSet()
            val promotedIds = lowerSorted.take(swapCount).map { it.clubId }.toSet()

            awardedLeagues[upperIdx] = upper.copy(clubIds = (upper.clubIds.filterNot { it in relegatedIds } + promotedIds).distinct())
            awardedLeagues[lowerIdx] = lower.copy(clubIds = (lower.clubIds.filterNot { it in promotedIds } + relegatedIds).distinct())

            for (i in newClubs.indices) {
                val c = newClubs[i]
                when (c.id) {
                    in promotedIds -> {
                        newClubs[i] = c.copy(
                            leagueId = upper.id,
                            reputation = (c.reputation + 4).coerceAtMost(99),
                            boardExpectationAr = "تثبيت الأقدام والبقاء في ${upper.nameAr}",
                            boardExpectationEn = "Survive & consolidate in ${upper.nameEn}"
                        )
                        if (c.id == userClub?.id) {
                            promoRepBonus += 300
                            newDocs.add(
                                DocumentaryMoment(
                                    season = state.seasonNumber,
                                    titleAr = "صعود تاريخي إلى ${upper.nameAr}!",
                                    titleEn = "Historic Promotion to ${upper.nameEn}!",
                                    detailAr = "نجح ${c.nameAr} في حجز بطاقة الصعود تحت قيادة ${state.manager.name}.",
                                    detailEn = "${c.nameEn} sealed promotion up a division under ${state.manager.name}."
                                )
                            )
                            extraSeasonInbox.add(
                                InboxMessage(
                                    id = "promo_s${state.seasonNumber}",
                                    senderName = "مجلس إدارة ${c.nameAr}",
                                    senderType = MessageSenderType.BOARD,
                                    titleAr = "🎉 مبروك الصعود الرسمي إلى ${upper.nameAr}!",
                                    titleEn = "🎉 Official Promotion to ${upper.nameEn}!",
                                    bodyAr = "ارتفعت سمعة النادي وزاد اهتمام الرعاة! استعد لجدول مباريات الدرجة الأعلى.",
                                    bodyEn = "Club prestige has surged! Prepare your squad for the tougher fixtures of ${upper.nameEn}.",
                                    week = 1
                                )
                            )
                        }
                    }
                    in relegatedIds -> {
                        newClubs[i] = c.copy(
                            leagueId = lower.id,
                            reputation = (c.reputation - 3).coerceAtLeast(22),
                            boardExpectationAr = "العودة الفورية إلى ${upper.nameAr}",
                            boardExpectationEn = "Win immediate promotion back to ${upper.nameEn}"
                        )
                        if (c.id == userClub?.id) {
                            extraSeasonInbox.add(
                                InboxMessage(
                                    id = "releg_s${state.seasonNumber}",
                                    senderName = "مجلس إدارة ${c.nameAr}",
                                    senderType = MessageSenderType.BOARD,
                                    titleAr = "📉 هبوط إلى ${lower.nameAr} وبدء خطة العودة",
                                    titleEn = "📉 Relegated to ${lower.nameEn} — Rebuild Plan",
                                    bodyAr = "موسم صعب انتهى بالهبوط. هدفنا هذا الموسم القتال للعودة السريعة للدرجة الأعلى.",
                                    bodyEn = "A tough season ended in relegation. Time to regroup and fight straight back up.",
                                    week = 1
                                )
                            )
                        }
                    }
                }
            }
        }

        // Age players, grow wonderkids, retire veterans (some become Coaches/Scouts/Analysts!)
        val newStaffPool = state.coachAcademyGraduates.toMutableList()
        val updatedPlayers = state.players.map { p ->
            val newAge = p.age + 1
            val retiredNow = newAge >= 36 && rng.nextInt(100) < 55
            val growth = when {
                newAge <= 21 && p.overall < p.potential -> rng.nextInt(2, 5)
                newAge in 22..27 && p.overall < p.potential -> rng.nextInt(1, 3)
                newAge >= 32 -> -rng.nextInt(1, 3)
                else -> 0
            }
            val postRole = if (retiredNow) {
                val r = listOf(PostRetirementRole.MANAGER, PostRetirementRole.ASSISTANT, PostRetirementRole.SCOUT, PostRetirementRole.TV_ANALYST).random(rng)
                if (p.clubId == userClub?.id && (r == PostRetirementRole.ASSISTANT || r == PostRetirementRole.MANAGER)) {
                    newStaffPool.add(StaffMember("grad_${p.id}", p.name, StaffRole.ASSISTANT, (p.overall - 12).coerceIn(55, 85), 2500L, p.nationality, isAcademyGraduate = true, formerPlayer = true))
                }
                r
            } else p.postRetirementRole

            val newOvr = (p.overall + growth).coerceIn(45, 97)
            val newContract = max(0, p.contractYearsLeft - 1)
            val newVal = recalculateMarketValue(
                ovr = newOvr,
                potential = p.potential,
                age = newAge,
                contractYearsLeft = newContract,
                avgRating = p.averageMatchRating,
                seasonGoals = p.seasonGoals,
                injuryWeeksLeft = p.injuryWeeksLeft,
                isFreeAgent = p.clubId == "FREE_AGENT",
                isLegend = p.isLegendCard
            )
            val trend = when {
                newVal > p.marketValue -> 1
                newVal < p.marketValue -> -1
                else -> 0
            }

            p.copy(
                age = newAge,
                overall = newOvr,
                pace = (p.pace + growth).coerceIn(35, 97),
                shooting = (p.shooting + growth).coerceIn(25, 97),
                passing = (p.passing + growth).coerceIn(35, 97),
                defending = (p.defending + growth).coerceIn(20, 97),
                lastSeasonAvgRating = p.averageMatchRating,
                seasonGoals = 0,
                seasonAssists = 0,
                seasonApps = 0,
                seasonCleanSheets = 0,
                contractYearsLeft = newContract,
                marketValue = newVal,
                marketTrend = trend,
                isRetired = retiredNow,
                postRetirementRole = postRole
            )
        }

        // Youth Academy Annual Intake for User Club (3 new youth prospects with real regional names!)
        val usedNames = updatedPlayers.map { it.name }.toMutableSet()
        val intakePlayers = if (userClub != null) {
            (1..3).map { idx ->
                val isWonder = rng.nextInt(100) < (10 + userClub.academyLevel * 6)
                val pos = listOf(Position.CB, Position.CM, Position.ST, Position.LW, Position.GK).random(rng)
                val ovr = (48 + userClub.academyLevel * 3 + rng.nextInt(0, 6)).coerceIn(48, 72)
                val pot = if (isWonder) rng.nextInt(85, 95) else rng.nextInt(68, 84)
                val nat = com.example.data.world.RealPlayerDatabase.resolveNationality(userClub.country, userClub.continent, false, rng)
                val pName = com.example.data.world.RealPlayerDatabase.generateAuthenticName(nat, usedNames, rng)
                val portrait = com.example.data.world.RealPlayerDatabase.derivePortraitAppearance(nat, pName, 16)
                val valEst = recalculateMarketValue(ovr, pot, 16, 3, 6.8f, 0, 0, isFreeAgent = false, isLegend = false)
                Player(
                    id = "intake_s${state.seasonNumber}_$idx",
                    name = pName,
                    nationality = nat,
                    age = 16,
                    position = pos,
                    overall = ovr,
                    potential = pot,
                    pace = ovr + 4, shooting = ovr, passing = ovr + 2, defending = ovr, physical = ovr - 2, mentality = ovr,
                    clubId = userClub.id,
                    youthTier = YouthTier.U17,
                    weeklyWage = max(250L, valEst / 420L),
                    contractYearsLeft = 3,
                    marketValue = valEst,
                    isWonderkid = isWonder,
                    traits = if (isWonder) listOf(PlayerTrait.WONDERKID) else emptyList(),
                    clubHistory = listOf(userClub.nameEn),
                    skinToneIndex = portrait.skinToneIndex,
                    hairStyleIndex = portrait.hairStyleIndex,
                    hairColorHex = portrait.hairColorHex,
                    facialHairIndex = portrait.facialHairIndex
                )
            }
        } else emptyList()

        // Reset league standings & regenerate fixtures for new season (with promoted/relegated clubs!)
        val resetLeagues = awardedLeagues.map { l ->
            l.copy(
                standings = l.clubIds.map { StandingRow(it) },
                currentMatchday = 1,
                totalMatchdays = max(6, (l.clubIds.size - 1) * 2)
            )
        }
        val newFixtures = WorldGenerator.generateAllLeagueFixtures(resetLeagues, newClubs)

        // Update Manager CV & Stats
        val userSorted = userLeague?.let { sortedByLeagueId[it.id] }
        val userRank = userSorted?.indexOfFirst { it.clubId == userClub?.id }?.let { if (it >= 0) it + 1 else 1 } ?: 1
        val cvEntry = if (userClub != null && userLeague != null) {
            CvEntry(
                season = state.seasonNumber,
                clubId = userClub.id,
                clubNameAr = userClub.nameAr,
                clubNameEn = userClub.nameEn,
                leagueNameAr = userLeague.nameAr,
                leagueNameEn = userLeague.nameEn,
                matches = state.manager.stats.matches,
                wins = state.manager.stats.wins,
                draws = state.manager.stats.draws,
                losses = state.manager.stats.losses,
                finalPosition = userRank,
                trophiesWon = cvTrophies
            )
        } else null

        val updatedManager = state.manager.copy(
            age = state.manager.age + 1,
            reputation = (state.manager.reputation + trophiesWonThisSeason * 450 + promoRepBonus).coerceAtMost(10000),
            stats = state.manager.stats.copy(trophies = state.manager.stats.trophies + trophiesWonThisSeason),
            cvHistory = if (cvEntry != null) state.manager.cvHistory + cvEntry else state.manager.cvHistory
        )

        val unlockedAch = state.achievements.map { a ->
            when {
                a.id == "ach_2" && trophiesWonThisSeason > 0 -> a.copy(unlocked = true, unlockedSeason = state.seasonNumber)
                a.id == "ach_7" && updatedManager.stats.trophies >= 50 -> a.copy(unlocked = true, unlockedSeason = state.seasonNumber)
                else -> a
            }
        }

        // Reset season-scoped offer limits and evaluate end-of-season offers (highest offer window!)
        val carryCooldown = max(0, state.offerCooldownUntilWeek - state.currentWeek)
        val preOfferState = state.copy(
            seasonNumber = state.seasonNumber + 1,
            currentWeek = 1,
            transferWindowOpen = true,
            isDeadlineDay = false,
            offersReceivedThisSeason = 0,
            offerCooldownUntilWeek = carryCooldown,
            rejectedClubIdsThisSeason = emptyList(),
            manager = updatedManager,
            leagues = resetLeagues,
            clubs = newClubs,
            players = updatedPlayers + intakePlayers,
            fixtures = newFixtures,
            seasonAwards = newAwards.takeLast(20),
            documentaryMoments = newDocs,
            coachAcademyGraduates = newStaffPool,
            achievements = unlockedAch,
            preSeasonCompleted = false,
            inbox = (extraSeasonInbox + listOf(
                InboxMessage(
                    id = "msg_newseason_${state.seasonNumber + 1}",
                    senderName = "الإدارة والأكاديمية",
                    senderType = MessageSenderType.BOARD,
                    titleAr = "بداية الموسم ${state.seasonNumber + 1} ودفعة ناشئين جديدة",
                    titleEn = "Season ${state.seasonNumber + 1} Begins + Youth Intake",
                    bodyAr = "انضم 3 مواهب جدد لأكاديمية النادي! تقدر تجهز المعسكر الصيفي وتجدد عقود الرعاية الآن.",
                    bodyEn = "3 new prospects joined your academy! Plan your pre-season tour and negotiate new sponsors now.",
                    week = 1
                )
            ) + state.inbox).take(35)
        )

        return evaluateJobOffers(
            state = preOfferState,
            trigger = if (trophiesWonThisSeason > 0) JobOfferTrigger.TROPHY_WON else JobOfferTrigger.END_OF_SEASON,
            rng = rng
        )
    }

    enum class JobOfferTrigger {
        NONE,
        END_OF_SEASON,
        WINTER_WINDOW,
        WIN_STREAK,
        TROPHY_WON,
        BIG_CLUB_CRISIS
    }

    fun tickPendingJobOffers(state: CareerSaveState): CareerSaveState {
        if (state.pendingJobOffers.isEmpty()) return state
        val kept = mutableListOf<JobOffer>()
        val expiredIds = mutableSetOf<String>()
        state.pendingJobOffers.forEach { offer ->
            val rem = offer.daysRemaining - 1
            if (rem > 0) kept.add(offer.copy(daysRemaining = rem))
            else expiredIds.add(offer.id)
        }
        val updatedInbox = if (expiredIds.isEmpty()) state.inbox else state.inbox.map { msg ->
            if (msg.actionType == "JOB_OFFER" && msg.relatedId in expiredIds) {
                msg.copy(
                    actionType = "JOB_OFFER_EXPIRED",
                    isRead = true,
                    bodyAr = msg.bodyAr + " (انتهت صلاحية العرض بعد 3 أيام)",
                    bodyEn = msg.bodyEn + " (Offer expired after 3 turns)"
                )
            } else msg
        }
        return state.copy(pendingJobOffers = kept, inbox = updatedInbox)
    }

    fun evaluateJobOffers(
        state: CareerSaveState,
        trigger: JobOfferTrigger,
        aiMovedClubs: List<ManagerTransferNews> = emptyList(),
        bypassStartAndTenure: Boolean = false,
        rng: Random = Random(state.currentWeek * 131 + state.seasonNumber)
    ): CareerSaveState {
        if (trigger == JobOfferTrigger.NONE) return state

        val isStartOfSeason = trigger == JobOfferTrigger.END_OF_SEASON ||
            (trigger == JobOfferTrigger.TROPHY_WON && state.currentWeek == 1 && state.seasonNumber > 1)
        val isMidSeasonWindow = trigger == JobOfferTrigger.WINTER_WINDOW && state.currentWeek in 16..19

        // Strict Realistic Timing: automatic offers ONLY arrive at Start of Season or Mid-Season January (W16-W19).
        // bypassStartAndTenure is reserved for sacked / resigned coaches needing immediate rebuild offers.
        if (!bypassStartAndTenure && !isStartOfSeason && !isMidSeasonWindow) return state
        if (!bypassStartAndTenure && state.weeksAtCurrentClub < 3) return state
        if (state.currentWeek < state.offerCooldownUntilWeek) return state
        if (state.offersReceivedThisSeason >= 2 && !bypassStartAndTenure) return state
        if (state.pendingJobOffers.size >= 2) return state

        val maxSimultaneousRoom = (2 - state.pendingJobOffers.size).coerceAtLeast(0)
        val seasonRoom = if (bypassStartAndTenure) maxSimultaneousRoom else (2 - state.offersReceivedThisSeason).coerceAtLeast(0)
        val desiredCount = when {
            bypassStartAndTenure -> rng.nextInt(1, 3) // Immediate 1-2 rebuild offers after resigning/sacking
            trigger == JobOfferTrigger.END_OF_SEASON || trigger == JobOfferTrigger.TROPHY_WON -> rng.nextInt(1, 3)
            trigger == JobOfferTrigger.WINTER_WINDOW -> if (rng.nextInt(100) < 65) 1 else 0
            else -> 0
        }.coerceAtMost(minOf(maxSimultaneousRoom, seasonRoom))

        if (desiredCount <= 0) return state

        val manager = state.manager
        val rep = manager.reputation
        val licenseMax = manager.license.maxClubRep

        // Strictly match reputation tier; mega clubs (rep >= 86) ONLY once in entire career when elite
        val canReceiveMegaClub = !state.megaClubOfferedInCareer &&
            rep >= 4500 &&
            manager.stats.trophies >= 4 &&
            manager.license.level >= 3

        val (minClubRep, maxClubRep) = when {
            canReceiveMegaClub -> 72 to 99
            rep >= 2800 -> 70 to minOf(maxOf(licenseMax + 4, 85), 85)
            rep >= 1200 -> 64 to minOf(maxOf(licenseMax + 4, 80), 82)
            rep >= 350 -> 58 to minOf(maxOf(licenseMax + 4, 75), 76)
            else -> 50 to minOf(maxOf(licenseMax + 2, 72), 72 + rep / 25)
        }

        val activeOfferClubIds = state.pendingJobOffers.map { it.clubId }.toSet()
        val blockedIds = state.rejectedClubIdsThisSeason.toSet() + activeOfferClubIds + setOf(state.activeClubId)
        val crisisNames = aiMovedClubs.map { it.fromClub }.toSet()

        val eligibleClubs = state.clubs.filter { c ->
            c.id !in blockedIds &&
                c.reputation in minClubRep..maxClubRep &&
                (c.reputation < 86 || canReceiveMegaClub) &&
                (trigger != JobOfferTrigger.BIG_CLUB_CRISIS || c.nameEn in crisisNames || c.reputation >= 74)
        }.map { c ->
            val score = (if (c.nameEn in crisisNames) 50 else 0) + c.reputation + rng.nextInt(0, 25)
            c to score
        }.sortedByDescending { it.second }.map { it.first }

        val chosenClubs = mutableListOf<Club>()
        var megaTriggeredNow = false
        for (c in eligibleClubs) {
            if (chosenClubs.size >= desiredCount) break
            if (c.reputation >= 86) {
                if (state.megaClubOfferedInCareer || megaTriggeredNow) continue
                megaTriggeredNow = true
            }
            chosenClubs.add(c)
        }

        val leagueMap = state.leagues.associateBy { it.id }
        val (reasonAr, reasonEn) = when (trigger) {
            JobOfferTrigger.END_OF_SEASON -> "تقييم نهاية الموسم" to "End of Season Approach"
            JobOfferTrigger.WINTER_WINDOW -> "مفاوضات الانتقالات الشتوية" to "Winter Window Vacancy"
            JobOfferTrigger.WIN_STREAK -> "بعد سلسلة ${manager.stats.currentWinStreak} انتصارات متتالية" to "After ${manager.stats.currentWinStreak}-Match Win Streak"
            JobOfferTrigger.TROPHY_WON -> "بعد التتويج بالبطولة" to "Championship-Winning Pedigree"
            JobOfferTrigger.BIG_CLUB_CRISIS -> "نادٍ يمر بأزمة فنية بعد رحيل مدربه" to "Club Crisis Managerial Search"
            JobOfferTrigger.NONE -> "" to ""
        }

        val newOffers = chosenClubs.map { c ->
            val l = leagueMap[c.leagueId]
            JobOffer(
                id = "job_${c.id}_s${state.seasonNumber}_w${state.currentWeek}",
                clubId = c.id,
                clubNameAr = c.nameAr,
                clubNameEn = c.nameEn,
                leagueNameAr = l?.nameAr ?: c.country,
                leagueNameEn = l?.nameEn ?: c.country,
                country = c.country,
                clubReputation = c.reputation,
                weeklySalary = max(1400L, c.reputation.toLong() * 380L),
                transferBudget = c.transferBudget,
                wageBudget = c.wageBudget,
                boardGoalAr = c.boardExpectationAr,
                boardGoalEn = c.boardExpectationEn,
                contractYears = rng.nextInt(2, 5),
                requiredLicense = when {
                    c.reputation >= 85 -> CoachingLicense.PRO
                    c.reputation >= 70 -> CoachingLicense.A
                    c.reputation >= 55 -> CoachingLicense.B
                    c.reputation >= 40 -> CoachingLicense.C
                    else -> CoachingLicense.NONE
                },
                daysRemaining = 3,
                triggerReasonAr = reasonAr,
                triggerReasonEn = reasonEn
            )
        }.toMutableList()

        // Optional National Team offer only if room remains and rep is solid
        if (newOffers.size < desiredCount && rep >= 1400 && state.activeNationalTeamId == null && rng.nextInt(100) < 35) {
            val nt = state.nationalTeams.filter { it.id !in blockedIds && it.overallRating <= minClubRep + 35 }.randomOrNull(rng)
            if (nt != null) {
                newOffers.add(
                    JobOffer(
                        id = "job_${nt.id}_s${state.seasonNumber}_w${state.currentWeek}",
                        clubId = nt.id,
                        clubNameAr = "منتخب ${nt.nameAr}",
                        clubNameEn = "${nt.nameEn} National Team",
                        leagueNameAr = "تصفيات كأس العالم",
                        leagueNameEn = "FIFA World Cup Qualifiers",
                        country = nt.nameEn,
                        clubReputation = nt.overallRating,
                        weeklySalary = 12_500L,
                        transferBudget = 0L,
                        wageBudget = 0L,
                        boardGoalAr = "التأهل إلى كأس العالم والمنافسة على اللقب القاري",
                        boardGoalEn = "Qualify for the FIFA World Cup & Continental Finals",
                        contractYears = 4,
                        requiredLicense = CoachingLicense.B,
                        isNationalTeam = true,
                        daysRemaining = 3,
                        triggerReasonAr = reasonAr,
                        triggerReasonEn = reasonEn
                    )
                )
            }
        }

        if (newOffers.isEmpty()) return state

        val offerMessages = newOffers.map { offer ->
            val budgetLineAr = if (offer.isNationalTeam) "تدريب المنتخب الوطني بجانب ناديك" else "ميزانية الانتقالات ${formatMoney(offer.transferBudget)} • الرواتب ${formatMoney(offer.wageBudget)}"
            val budgetLineEn = if (offer.isNationalTeam) "Dual national team role" else "Transfer Budget ${formatMoney(offer.transferBudget)} • Wages ${formatMoney(offer.wageBudget)}"
            InboxMessage(
                id = "inbox_${offer.id}",
                senderName = offer.clubNameEn,
                senderType = MessageSenderType.BOARD,
                titleAr = "📩 عرض تدريب رسمي: ${offer.clubNameAr}",
                titleEn = "📩 Official Job Offer: ${offer.clubNameEn}",
                bodyAr = "$reasonAr — الراتب ${formatMoney(offer.weeklySalary)}/أسبوع • $budgetLineAr • هدف الإدارة: ${offer.boardGoalAr}. لديك 3 أيام للرد بدون أي خصم عند الرفض.",
                bodyEn = "$reasonEn — Salary ${formatMoney(offer.weeklySalary)}/w • $budgetLineEn • Board Goal: ${offer.boardGoalEn}. 3 turns to respond (no penalty if declined).",
                week = state.currentWeek,
                actionType = "JOB_OFFER",
                relatedId = offer.id
            )
        }

        return state.copy(
            pendingJobOffers = (newOffers + state.pendingJobOffers).take(2),
            offersReceivedThisSeason = state.offersReceivedThisSeason + newOffers.size,
            megaClubOfferedInCareer = state.megaClubOfferedInCareer || megaTriggeredNow,
            inbox = (offerMessages + state.inbox).take(35)
        )
    }

    private fun generateAiManagerMovement(clubs: List<Club>, week: Int, season: Int, rng: Random): List<ManagerTransferNews> {
        val bigClubs = clubs.filter { it.reputation >= 74 }.shuffled(rng)
        if (bigClubs.size < 2) return emptyList()
        val from = bigClubs[0]
        val to = bigClubs[1]
        return listOf(
            ManagerTransferNews(
                id = "mm_${week}_${rng.nextInt(999)}",
                week = week,
                season = season,
                managerName = from.aiManagerName,
                fromClub = from.nameEn,
                toClub = to.nameEn,
                headlineAr = "عاجل: ${from.aiManagerName} يرحل عن ${from.nameAr} لتولي تدريب ${to.nameAr}!",
                headlineEn = "BREAKING: ${from.aiManagerName} leaves ${from.nameEn} to take charge of ${to.nameEn}!"
            )
        )
    }

    private fun simulateAiWorldTransfer(
        players: List<Player>,
        clubs: List<Club>,
        userClubId: String,
        week: Int,
        season: Int,
        isDeadlineDay: Boolean,
        rng: Random
    ): Triple<List<Player>, List<Club>, List<NewsArticle>> {
        val buyers = clubs.filter { it.id != userClubId && it.reputation >= 70 && it.transferBudget >= 2_500_000L }
        val buyer = buyers.randomOrNull(rng) ?: return Triple(players, clubs, emptyList())
        val target = players.filter {
            it.clubId != userClubId &&
                it.clubId != buyer.id &&
                it.clubId != "LEGENDS_POOL" &&
                !it.isRetired &&
                it.youthTier == YouthTier.FIRST_TEAM &&
                it.overall in 72..86 &&
                it.marketValue in 1_200_000L..buyer.transferBudget
        }.randomOrNull(rng) ?: return Triple(players, clubs, emptyList())

        val seller = clubs.firstOrNull { it.id == target.clubId }
        val fee = if (target.clubId == "FREE_AGENT") 0L else max(800_000L, (target.marketValue * (0.95 + rng.nextDouble() * 0.25)).toLong())
        val updatedPlayers = players.map { p ->
            if (p.id == target.id) p.copy(
                clubId = buyer.id,
                contractYearsLeft = rng.nextInt(3, 6),
                clubHistory = (p.clubHistory + buyer.nameEn).distinct(),
                wantsTransfer = false,
                isTransferListed = false
            ) else p
        }
        val updatedClubs = clubs.map { c ->
            when (c.id) {
                buyer.id -> c.copy(transferBudget = (c.transferBudget - fee).coerceAtLeast(500_000L))
                seller?.id -> c.copy(transferBudget = c.transferBudget + fee)
                else -> c
            }
        }
        val prefixAr = if (isDeadlineDay) "🔥 صفقة اللحظات الأخيرة:" else "💼 انتقال عالمي رسمي:"
        val prefixEn = if (isDeadlineDay) "🔥 DEADLINE DEAL:" else "💼 DONE DEAL:"
        val sellerAr = seller?.nameAr ?: "انتقال حر"
        val sellerEn = seller?.nameEn ?: "Free Agent"
        val article = NewsArticle(
            id = "aitr_${target.id}_s${season}_w$week",
            week = week,
            season = season,
            headlineAr = "$prefixAr ${buyer.nameAr} يتعاقد مع ${target.name} (${target.overall}) مقابل ${formatMoney(fee)}!",
            headlineEn = "$prefixEn ${buyer.nameEn} signs ${target.name} (${target.overall}) for ${formatMoney(fee)}!",
            bodyAr = "انتقل النجم من $sellerAr إلى ${buyer.nameAr} لتعزيز صفوف الفريق.",
            bodyEn = "Completed move from $sellerEn to ${buyer.nameEn}.",
            category = "TRANSFER"
        )
        return Triple(updatedPlayers, updatedClubs, listOf(article))
    }

    private fun updateStandingsRow(
        standings: List<StandingRow>,
        homeId: String,
        awayId: String,
        hg: Int,
        ag: Int
    ): List<StandingRow> {
        return standings.map { row ->
            when (row.clubId) {
                homeId -> {
                    val res = if (hg > ag) "W" else if (hg == ag) "D" else "L"
                    row.copy(
                        played = row.played + 1,
                        won = row.won + if (hg > ag) 1 else 0,
                        drawn = row.drawn + if (hg == ag) 1 else 0,
                        lost = row.lost + if (hg < ag) 1 else 0,
                        goalsFor = row.goalsFor + hg,
                        goalsAgainst = row.goalsAgainst + ag,
                        points = row.points + if (hg > ag) 3 else if (hg == ag) 1 else 0,
                        form = (row.form + res).takeLast(5)
                    )
                }
                awayId -> {
                    val res = if (ag > hg) "W" else if (ag == hg) "D" else "L"
                    row.copy(
                        played = row.played + 1,
                        won = row.won + if (ag > hg) 1 else 0,
                        drawn = row.drawn + if (ag == hg) 1 else 0,
                        lost = row.lost + if (ag < hg) 1 else 0,
                        goalsFor = row.goalsFor + ag,
                        goalsAgainst = row.goalsAgainst + hg,
                        points = row.points + if (ag > hg) 3 else if (ag == hg) 1 else 0,
                        form = (row.form + res).takeLast(5)
                    )
                }
                else -> row
            }
        }
    }

    fun recalculateMarketValue(
        ovr: Int,
        potential: Int,
        age: Int,
        contractYearsLeft: Int,
        avgRating: Float,
        seasonGoals: Int,
        injuryWeeksLeft: Int,
        isFreeAgent: Boolean = false,
        isLegend: Boolean = false
    ): Long {
        if (isFreeAgent) return 0L
        val base = when {
            ovr >= 92 -> 145_000_000L + (ovr - 92) * 18_000_000L
            ovr >= 88 -> 82_000_000L + (ovr - 88) * 15_000_000L
            ovr >= 84 -> 38_000_000L + (ovr - 84) * 10_000_000L
            ovr >= 80 -> 16_000_000L + (ovr - 80) * 5_000_000L
            ovr >= 75 -> 4_500_000L + (ovr - 75) * 2_200_000L
            ovr >= 68 -> 900_000L + (ovr - 68) * 500_000L
            ovr >= 60 -> 140_000L + (ovr - 60) * 90_000L
            else -> max(15_000L, 15_000L + (ovr - 42).coerceAtLeast(0) * 6_500L)
        }
        val ageMult = when {
            isLegend -> 1.10
            age <= 20 && potential >= 86 -> 1.48
            age <= 22 && potential >= 82 -> 1.28
            age in 23..26 -> 1.12
            age in 27..29 -> 0.96
            age in 30..32 -> 0.62
            age in 33..35 -> 0.34
            else -> 0.18
        }
        val formMult = when {
            avgRating >= 7.7f -> 1.22
            avgRating >= 7.2f -> 1.09
            avgRating < 6.2f -> 0.80
            else -> 1.0
        }
        val goalMult = when {
            seasonGoals >= 15 -> 1.18
            seasonGoals >= 8 -> 1.08
            else -> 1.0
        }
        val injuryMult = when {
            injuryWeeksLeft >= 8 -> 0.72
            injuryWeeksLeft >= 1 -> 0.88
            else -> 1.0
        }
        val contractMult = if (contractYearsLeft <= 1) 0.72 else 1.0
        val computed = (base * ageMult * formMult * goalMult * injuryMult * contractMult).toLong()
        return max(15_000L, (computed / 5_000L) * 5_000L)
    }

    fun calculateExpectedWeeklyWage(ovr: Int, age: Int): Long {
        val tierWage = when {
            ovr >= 90 -> 340_000L + (ovr - 90) * 35_000L
            ovr >= 85 -> 175_000L + (ovr - 85) * 30_000L
            ovr >= 80 -> 72_000L + (ovr - 80) * 18_000L
            ovr >= 74 -> 22_000L + (ovr - 74) * 7_500L
            ovr >= 66 -> 5_500L + (ovr - 66) * 1_800L
            ovr >= 58 -> 1_600L + (ovr - 58) * 450L
            else -> max(350L, 350L + (ovr - 44).coerceAtLeast(0) * 85L)
        }
        return if (age <= 19) max(300L, (tierWage * 0.55).toLong()) else tierWage
    }

    fun lowFundsThreshold(club: Club?): Long {
        if (club == null) return 0L
        return when {
            club.reputation >= 80 -> 8_000_000L
            club.reputation >= 65 -> 2_000_000L
            club.reputation >= 40 -> 300_000L
            else -> 95_000L
        }
    }

    fun isClubLowOnFunds(club: Club?): Boolean {
        if (club == null) return false
        val threshold = lowFundsThreshold(club)
        return club.transferBudget < threshold || club.cashBalance < threshold || club.ffpWarning
    }

    fun computeSponsorGrant(club: Club?): Long {
        if (club == null) return 120_000L
        return when {
            club.reputation >= 80 -> 3_500_000L
            club.reputation >= 65 -> 1_500_000L
            club.reputation >= 39 -> 450_000L
            else -> 120_000L
        }
    }

    fun formatMoney(amount: Long): String {
        return when {
            abs(amount) >= 1_000_000L -> String.format("$%.1fM", amount / 1_000_000.0)
            abs(amount) >= 1_000L -> String.format("$%.0fK", amount / 1_000.0)
            else -> "$$amount"
        }
    }
}
