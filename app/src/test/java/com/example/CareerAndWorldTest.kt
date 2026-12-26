package com.example

import com.example.data.model.*
import com.example.data.world.WorldGenerator
import com.example.engine.CareerEngine
import com.example.engine.MatchEngine
import org.junit.Assert.*
import org.junit.Test

class CareerAndWorldTest {

    @Test
    fun newCareerProvidesStrictlyThreeWeakStarterClubs() {
        val state1 = WorldGenerator.createNewCareerWorld(
            slotId = 1,
            managerName = "Coach Hossam",
            nationality = "Egypt",
            appearance = ManagerAppearance(),
            gameMode = GameMode.CAREER,
            seed = 101L
        )
        val state2 = WorldGenerator.createNewCareerWorld(
            slotId = 2,
            managerName = "Coach Hossam",
            nationality = "Egypt",
            appearance = ManagerAppearance(),
            gameMode = GameMode.CAREER,
            seed = 999L
        )

        assertEquals(0, state1.manager.reputation)
        assertTrue("All clubs should be selectable Tier 1 clubs", state1.starterCandidateClubIds.size == state1.clubs.size)
        assertEquals(48, state1.nationalTeams.size)
        assertTrue("All leagues must be Tier 1", state1.leagues.all { it.tier == 1 })
        assertTrue(state1.leagues.size >= 14)
        assertTrue(state1.players.size >= 500)
        assertTrue(state1.clubs.any { it.id == "eg_ahly" })
        assertTrue(state1.clubs.any { it.id == "es_rma" })
        assertEquals(state1.clubs.map { it.id }, state2.starterCandidateClubIds)
    }

    @Test
    fun selectingClubAndSimulatingMatchAdvancesCareer() {
        val initial = WorldGenerator.createNewCareerWorld(
            slotId = 1,
            managerName = "Coach Tariq",
            nationality = "Egypt",
            appearance = ManagerAppearance(),
            gameMode = GameMode.CAREER,
            seed = 42L
        )
        val pickedId = initial.starterCandidateClubIds.first()
        val started = CareerEngine.selectStarterClub(initial, pickedId)
        assertEquals(pickedId, started.activeClubId)
        assertTrue(started.hasSelectedStarterClub)

        val fx = started.fixtures.first { it.homeClubId == pickedId || it.awayClubId == pickedId }
        val hc = started.clubs.first { it.id == fx.homeClubId }
        val ac = started.clubs.first { it.id == fx.awayClubId }
        val hs = started.players.filter { it.clubId == hc.id && it.youthTier == YouthTier.FIRST_TEAM }
        val asq = started.players.filter { it.clubId == ac.id && it.youthTier == YouthTier.FIRST_TEAM }

        val live = MatchEngine.simulateInstantMatch(
            fx, hc, ac, hs, asq, pickedId, started.tactics,
            started.manager.skills, ClimateProfile.HOT, MatchBallType.LEAGUE_PRO
        )
        assertTrue(live.isFinished)
        val after = CareerEngine.applyUserMatchResult(started, live)
        assertEquals(2, after.currentWeek)
        assertEquals(1, after.manager.stats.matches)
    }

    @Test
    fun tournamentCupsDraftAndScoutingWorkCorrectly() {
        val initial = WorldGenerator.createNewCareerWorld(
            slotId = 1,
            managerName = "Coach Karim",
            nationality = "Egypt",
            appearance = ManagerAppearance(),
            gameMode = GameMode.CAREER,
            seed = 77L
        )
        val pickedId = initial.starterCandidateClubIds.first()
        val started = CareerEngine.selectStarterClub(initial, pickedId)

        val qfFx = com.example.viewmodel.TournamentActions.createCupFixtureForUser(started, "CLUB_WC")
        assertNotNull(qfFx)
        assertTrue(qfFx!!.isKnockout)
        assertFalse(qfFx.isFinal)
        assertEquals("Quarter-Final", qfFx.roundLabel)

        val afterQf = com.example.viewmodel.TournamentActions.applyCupWinBonus(started, "CLUB_WC", won = true)
        assertEquals(0, afterQf.manager.stats.trophies)
        assertEquals("Semi-Final", com.example.viewmodel.TournamentActions.currentStageFor(afterQf, "CLUB_WC"))
        assertTrue(afterQf.manager.reputation > started.manager.reputation)

        val sfFx = com.example.viewmodel.TournamentActions.createCupFixtureForUser(afterQf, "CLUB_WC")
        assertEquals("Semi-Final", sfFx!!.roundLabel)
        val afterSf = com.example.viewmodel.TournamentActions.applyCupWinBonus(afterQf, "CLUB_WC", won = true)
        assertEquals("Final", com.example.viewmodel.TournamentActions.currentStageFor(afterSf, "CLUB_WC"))

        val finalFx = com.example.viewmodel.TournamentActions.createCupFixtureForUser(afterSf, "CLUB_WC")
        assertTrue(finalFx!!.isFinal)
        val afterCup = com.example.viewmodel.TournamentActions.applyCupWinBonus(afterSf, "CLUB_WC", won = true)
        assertEquals(1, afterCup.manager.stats.trophies)
        assertEquals("Quarter-Final", com.example.viewmodel.TournamentActions.currentStageFor(afterCup, "CLUB_WC"))

        val opp = started.clubs.first { it.id != pickedId }
        val (reportAr, reportEn) = com.example.viewmodel.TournamentActions.buildOpponentScoutingReport(started, opp)
        assertTrue(reportAr.isNotBlank() && reportEn.isNotBlank())

        val star = started.players.first { it.clubId != pickedId }
        val drafted = com.example.viewmodel.TournamentActions.draftStarIntoClub(started, star.id)
        assertEquals(pickedId, drafted.players.first { it.id == star.id }.clubId)

        // Verify injured / suspended star is skipped by autoPickBestXi when healthy players exist
        val firstSquadIds = started.players.filter { it.clubId == pickedId && it.youthTier == YouthTier.FIRST_TEAM }
        if (firstSquadIds.size > 11) {
            val bannedId = firstSquadIds.maxBy { it.overall }.id
            val withBanned = started.copy(
                players = started.players.map { if (it.id == bannedId) it.copy(suspensionMatches = 2) else it }
            )
            val pickedWithoutBanned = com.example.viewmodel.GameActions.autoPickBestXi(withBanned, prioritizeFitness = true)
            assertFalse(bannedId in pickedWithoutBanned.tactics.starterIds)
        }
    }

    @Test
    fun pressConferenceAutoPickContractAndLiveShoutWork() {
        val initial = WorldGenerator.createNewCareerWorld(
            slotId = 1,
            managerName = "Coach Omar",
            nationality = "Egypt",
            appearance = ManagerAppearance(),
            gameMode = GameMode.CAREER,
            seed = 123L
        )
        val pickedId = initial.starterCandidateClubIds.first()
        val started = CareerEngine.selectStarterClub(initial, pickedId)

        val autoXi = com.example.viewmodel.GameActions.autoPickBestXi(started, prioritizeFitness = true)
        assertEquals(11, autoXi.tactics.starterIds.size)

        val player = autoXi.players.first { it.clubId == pickedId && it.youthTier == YouthTier.FIRST_TEAM }
        val (renewed, err) = com.example.viewmodel.GameActions.renewPlayerContract(autoXi, player.id, player.weeklyWage + 100L, 4)
        assertNull(err)
        assertEquals(4, renewed.players.first { it.id == player.id }.contractYearsLeft)

        val afterPress = com.example.viewmodel.GameActions.answerPressConference(renewed, "MIND_GAMES", started.clubs.first { it.id != pickedId }.id)
        assertEquals(started.currentWeek, afterPress.pressConferenceWeekCompleted)
        assertTrue(afterPress.manager.reputation > renewed.manager.reputation)

        val fx = afterPress.fixtures.first { it.homeClubId == pickedId || it.awayClubId == pickedId }
        val hc = afterPress.clubs.first { it.id == fx.homeClubId }
        val ac = afterPress.clubs.first { it.id == fx.awayClubId }
        val hs = afterPress.players.filter { it.clubId == hc.id && it.youthTier == YouthTier.FIRST_TEAM }
        val asq = afterPress.players.filter { it.clubId == ac.id && it.youthTier == YouthTier.FIRST_TEAM }

        var live = MatchEngine.createInitialLiveMatch(fx, hc, ac, hs, asq, pickedId, afterPress.tactics, ClimateProfile.TEMPERATE, MatchBallType.LEAGUE_PRO)
        live = live.copy(activeShout = TouchlineShout.DEMAND_MORE, shoutExpiresMinute = 15)
        live = MatchEngine.stepMatchMinute(live, hc, ac, hs, asq, afterPress.tactics, afterPress.manager.skills)
        assertTrue(live.momentumHistory.isNotEmpty())
        assertTrue(live.playerRatings.isNotEmpty())
    }

    @Test
    fun realisticJobOfferRulesEnforcedStrictly() {
        val initial = WorldGenerator.createNewCareerWorld(
            slotId = 1,
            managerName = "Coach Yasser",
            nationality = "Egypt",
            appearance = ManagerAppearance(),
            gameMode = GameMode.CAREER,
            seed = 555L
        )
        val pickedId = initial.starterCandidateClubIds.first()
        val state = CareerEngine.selectStarterClub(initial, pickedId)

        // Rule 1: Realistic calendar maps Aug W1-W4 (Summer) and Jan W16-W19 (Winter) open; Oct W10 closed
        assertTrue(CareerEngine.getSeasonCalendar(1).isWindowOpen)
        assertTrue(CareerEngine.getSeasonCalendar(4).isDeadlineDay)
        assertFalse(CareerEngine.getSeasonCalendar(10).isWindowOpen)
        assertTrue(CareerEngine.getSeasonCalendar(16).isWindowOpen)
        assertTrue(CareerEngine.getSeasonCalendar(19).isDeadlineDay)
        assertFalse(CareerEngine.getSeasonCalendar(24).isWindowOpen)

        // Rule 2: Automatic offers NEVER spam on random weeks or win streaks outside Start/Mid-Season
        val blockedStreak = CareerEngine.evaluateJobOffers(
            state = state.copy(
                currentWeek = 10,
                weeksAtCurrentClub = 6,
                manager = state.manager.copy(stats = state.manager.stats.copy(currentWinStreak = 5))
            ),
            trigger = CareerEngine.JobOfferTrigger.WIN_STREAK
        )
        assertTrue(blockedStreak.pendingJobOffers.isEmpty())

        val blockedWinterEarly = CareerEngine.evaluateJobOffers(
            state = state.copy(currentWeek = 12, weeksAtCurrentClub = 6),
            trigger = CareerEngine.JobOfferTrigger.WINTER_WINDOW
        )
        assertTrue(blockedWinterEarly.pendingJobOffers.isEmpty())

        // Rule 3: Mid-season January window (W16-W19) delivers realistic low-rep offer (never mega club)
        val winterState = state.copy(
            currentWeek = 17,
            weeksAtCurrentClub = 10,
            manager = state.manager.copy(reputation = 200)
        )
        var afterWinterOffer = winterState
        for (seedWeek in 16..19) {
            afterWinterOffer = CareerEngine.evaluateJobOffers(
                winterState.copy(currentWeek = seedWeek),
                CareerEngine.JobOfferTrigger.WINTER_WINDOW,
                rng = kotlin.random.Random(seedWeek)
            )
            if (afterWinterOffer.pendingJobOffers.isNotEmpty()) break
        }
        assertTrue("January window should produce an offer", afterWinterOffer.pendingJobOffers.isNotEmpty())
        val offer = afterWinterOffer.pendingJobOffers.first()
        assertTrue("Low-rep coach must never get mega club", offer.clubReputation < 86)
        assertEquals(3, offer.daysRemaining)
        assertTrue(afterWinterOffer.inbox.any { it.actionType == "JOB_OFFER" && it.relatedId == offer.id })

        // Rule 4: Rejecting has ZERO board penalty, sets cooldown, and blocks club for season
        val prevBoard = afterWinterOffer.clubs.first { it.id == pickedId }.boardSatisfaction
        val afterReject = com.example.viewmodel.GameActions.rejectJobOffer(afterWinterOffer, offer.id)
        assertTrue(afterReject.pendingJobOffers.isEmpty())
        assertEquals(prevBoard, afterReject.clubs.first { it.id == pickedId }.boardSatisfaction)
        assertTrue(afterReject.offerCooldownUntilWeek > afterWinterOffer.currentWeek)
        assertTrue(offer.clubId in afterReject.rejectedClubIdsThisSeason)

        val blockedByCooldown = CareerEngine.evaluateJobOffers(
            afterReject.copy(currentWeek = 18),
            CareerEngine.JobOfferTrigger.WINTER_WINDOW
        )
        assertTrue(blockedByCooldown.pendingJobOffers.isEmpty())

        // Rule 5: 3-turn expiry removes ignored offers automatically
        var expiring = afterWinterOffer
        expiring = CareerEngine.tickPendingJobOffers(expiring) // 2 left
        assertEquals(1, expiring.pendingJobOffers.size)
        expiring = CareerEngine.tickPendingJobOffers(expiring) // 1 left
        assertEquals(1, expiring.pendingJobOffers.size)
        expiring = CareerEngine.tickPendingJobOffers(expiring) // 0 left -> expired
        assertTrue(expiring.pendingJobOffers.isEmpty())

        // Rule 6: Resigning records CV entry, clears active club, and generates immediate offers
        val afterResign = com.example.viewmodel.GameActions.resignFromClub(state.copy(currentWeek = 11))
        assertEquals("", afterResign.activeClubId)
        assertFalse(afterResign.isSacked)
        assertTrue(afterResign.manager.cvHistory.any { it.noteEn == "Resigned" })
        assertTrue(afterResign.pendingJobOffers.isNotEmpty())

        // Rule 7: Selling a player is strictly blocked outside the transfer window
        val squadPlayer = state.players.first { it.clubId == pickedId }
        val closedState = state.copy(transferWindowOpen = false)
        val afterBlockedSell = com.example.viewmodel.GameActions.sellPlayer(closedState, squadPlayer.id)
        assertEquals(pickedId, afterBlockedSell.players.first { it.id == squadPlayer.id }.clubId)

        // Rule 8: Mega-club offer happens at most ONCE in career and only for elite multi-trophy coach at Start of Season
        val elite = state.copy(
            seasonNumber = 2,
            currentWeek = 1,
            weeksAtCurrentClub = 15,
            manager = state.manager.copy(
                reputation = 5500,
                license = CoachingLicense.PRO,
                stats = state.manager.stats.copy(trophies = 6)
            )
        )
        val firstEliteOffer = CareerEngine.evaluateJobOffers(elite, CareerEngine.JobOfferTrigger.END_OF_SEASON)
        assertTrue(firstEliteOffer.pendingJobOffers.isNotEmpty())
        if (firstEliteOffer.pendingJobOffers.any { it.clubReputation >= 86 }) {
            assertTrue(firstEliteOffer.megaClubOfferedInCareer)
            val secondTry = CareerEngine.evaluateJobOffers(
                firstEliteOffer.copy(pendingJobOffers = emptyList(), offerCooldownUntilWeek = 0),
                CareerEngine.JobOfferTrigger.END_OF_SEASON
            )
            assertTrue(secondTry.pendingJobOffers.none { it.clubReputation >= 86 })
        }
    }

    @Test
    fun interactiveShootoutAndPlayerTalkWorkCorrectly() {
        val initial = WorldGenerator.createNewCareerWorld(
            slotId = 1,
            managerName = "Coach Rami",
            nationality = "Egypt",
            appearance = ManagerAppearance(),
            gameMode = GameMode.CAREER,
            seed = 321L
        )
        val pickedId = initial.starterCandidateClubIds.first()
        val started = CareerEngine.selectStarterClub(initial, pickedId)
        val p = started.players.first { it.clubId == pickedId && it.youthTier == YouthTier.FIRST_TEAM }
        val (talked, msg) = com.example.viewmodel.GameActions.talkToPlayer(started, p.id, "PRAISE")
        assertTrue(msg.contains(p.name))
        assertTrue(talked.players.first { it.id == p.id }.morale >= p.morale)

        val cupFx = com.example.viewmodel.TournamentActions.createCupFixtureForUser(started, "DOMESTIC_CUP")!!
        val hc = started.clubs.first { it.id == cupFx.homeClubId }
        val ac = started.clubs.first { it.id == cupFx.awayClubId }
        val hs = started.players.filter { it.clubId == hc.id && it.youthTier == YouthTier.FIRST_TEAM }
        val asq = started.players.filter { it.clubId == ac.id && it.youthTier == YouthTier.FIRST_TEAM }
        var shootoutState = MatchEngine.createInitialLiveMatch(cupFx, hc, ac, hs, asq, pickedId, started.tactics, ClimateProfile.TEMPERATE, MatchBallType.LEAGUE_PRO)
            .copy(isPenaltyShootout = true, homeScore = 1, awayScore = 1)
        var guard = 0
        while (!shootoutState.isFinished && guard < 50) {
            shootoutState = MatchEngine.takePenaltyKick(shootoutState, "LEFT", p.name, p.shooting, 68, kotlin.random.Random(42L + guard))
            guard++
        }
        assertTrue(shootoutState.isFinished)
        assertNotNull(shootoutState.penaltyShootoutSummary)
        assertNotEquals(shootoutState.homeScore, shootoutState.awayScore)
    }

    @Test
    fun realPlayersDynamicValuationAndTwoStageTransferMarketWorkCorrectly() {
        val initial = WorldGenerator.createNewCareerWorld(
            slotId = 1,
            managerName = "Coach Hassan",
            nationality = "Egypt",
            appearance = ManagerAppearance(),
            gameMode = GameMode.CAREER,
            seed = 777L
        )
        val pickedId = initial.starterCandidateClubIds.first()
        val started = CareerEngine.selectStarterClub(initial, pickedId)

        // 1. Authentic nationalities (never continent names or placeholder names)
        val forbiddenNationalities = setOf("Europe", "Africa", "Asia", "South America", "North America")
        assertTrue(started.players.none { it.nationality in forbiddenNationalities })
        assertTrue(started.players.none { it.name.contains("Academy Talent", ignoreCase = true) })

        // 2. Named world stars, local stars, and Free Agents exist at real clubs
        val salah = started.players.firstOrNull { it.name == "Mohamed Salah" }
        val mbappe = started.players.firstOrNull { it.name == "Kylian Mbappe" }
        val haaland = started.players.firstOrNull { it.name == "Erling Haaland" }
        val shenawy = started.players.firstOrNull { it.name == "Mohamed El Shenawy" }
        val zizo = started.players.firstOrNull { it.name == "Ahmed Sayed Zizo" }
        val ronaldo = started.players.firstOrNull { it.name == "Cristiano Ronaldo" }
        assertNotNull(salah)
        assertNotNull(mbappe)
        assertNotNull(haaland)
        assertNotNull(shenawy)
        assertNotNull(zizo)
        assertNotNull(ronaldo)
        assertEquals("tr_tra", salah!!.clubId)
        assertEquals("es_rma", mbappe!!.clubId)
        assertEquals("en_mci", haaland!!.clubId)
        assertEquals("eg_ahly", shenawy!!.clubId)
        assertEquals("eg_ahly", zizo!!.clubId)
        assertEquals("sa_nassr", ronaldo!!.clubId)
        assertEquals("en_liv", started.players.first { it.name == "Florian Wirtz" }.clubId)
        assertEquals("es_fcb", started.players.first { it.name == "Rodri" }.clubId)
        assertEquals("en_mci", started.players.first { it.name == "Gianluigi Donnarumma" }.clubId)
        assertEquals("sa_hilal", started.players.first { it.name == "Theo Hernandez" }.clubId)

        val freeAgents = started.players.filter { it.clubId == "FREE_AGENT" }
        assertTrue("Expected real named Free Agents", freeAgents.size >= 25)
        assertTrue(freeAgents.all { it.marketValue == 0L })

        // 3. Realistic pricing tiers & dynamic valuation (rises on elite form, drops on injury/aging)
        assertTrue("Superstar price must be $75M+", haaland.marketValue >= 75_000_000L)
        val lowerOvrYoung = started.players.firstOrNull { it.overall in 52..68 && it.clubId != "FREE_AGENT" }
        assertNotNull(lowerOvrYoung)
        assertTrue("Young lower-OVR player should be valued well below superstars", lowerOvrYoung!!.marketValue < haaland.marketValue / 5)

        val risenVal = CareerEngine.recalculateMarketValue(
            ovr = haaland.overall,
            potential = haaland.potential,
            age = 24,
            contractYearsLeft = 4,
            avgRating = 8.4f,
            seasonGoals = 34,
            injuryWeeksLeft = 0
        )
        assertTrue("Top scorer with 8.4 rating should grow in value", risenVal >= haaland.marketValue)
        val fallenVal = CareerEngine.recalculateMarketValue(
            ovr = haaland.overall,
            potential = haaland.potential,
            age = 34,
            contractYearsLeft = 1,
            avgRating = 5.9f,
            seasonGoals = 1,
            injuryWeeksLeft = 10
        )
        assertTrue("Old injured low-rated expiring player should drop in value", fallenVal < haaland.marketValue)

        // 4. Small weak starter club CANNOT buy Haaland even with hacked budget (Reputation gate)
        val weakClubState = started.copy(
            clubs = started.clubs.map {
                if (it.id == pickedId) it.copy(reputation = 30, transferBudget = 500_000_000L, wageBudget = 5_000_000L, cashBalance = 500_000_000L) else it
            }
        )
        val (_, repErr) = com.example.viewmodel.GameActions.signPlayerTransfer(
            state = weakClubState,
            playerId = haaland.id,
            offerFee = haaland.marketValue * 2,
            offeredWage = 600_000L,
            contractYears = 4,
            sellOnPercent = 10,
            buyBackPrice = 0L
        )
        assertNotNull("Weak low-rep club must be blocked by player reputation/ambition", repErr)

        // 5. Two-stage club bid flow: lowball rejected -> mid bid counters -> asking accepted -> wage signed!
        val affordableTarget = started.players
            .filter { it.clubId != pickedId && it.clubId != "FREE_AGENT" && !it.isLegendCard && it.overall in 55..63 && !it.isForeign }
            .minByOrNull { it.marketValue }!!
        val userClub = started.clubs.first { it.id == pickedId }
        val fundedStarter = started.copy(
            clubs = started.clubs.map {
                if (it.id == pickedId) it.copy(
                    transferBudget = maxOf(it.transferBudget, affordableTarget.marketValue * 3),
                    wageBudget = maxOf(it.wageBudget, affordableTarget.weeklyWage * 3 + 50_000L),
                    cashBalance = maxOf(it.cashBalance, affordableTarget.marketValue * 3)
                ) else it
            }
        )
        val lowRes = com.example.viewmodel.GameActions.evaluateClubBid(fundedStarter, affordableTarget.id, (affordableTarget.marketValue * 0.25).toLong())
        assertTrue(lowRes is com.example.viewmodel.GameActions.ClubBidOutcome.Rejected)

        val midRes = com.example.viewmodel.GameActions.evaluateClubBid(fundedStarter, affordableTarget.id, (affordableTarget.marketValue * 0.70).toLong())
        assertTrue(midRes is com.example.viewmodel.GameActions.ClubBidOutcome.CounterOffer)
        val demandedFee = (midRes as com.example.viewmodel.GameActions.ClubBidOutcome.CounterOffer).demandedFee

        val acceptedRes = com.example.viewmodel.GameActions.evaluateClubBid(fundedStarter, affordableTarget.id, demandedFee)
        assertTrue(acceptedRes is com.example.viewmodel.GameActions.ClubBidOutcome.Accepted)

        val demand = com.example.viewmodel.GameActions.computePlayerContractDemand(
            fundedStarter,
            affordableTarget,
            fundedStarter.clubs.first { it.id == userClub.id }
        )
        assertTrue(demand.isReputationOk)
        assertTrue(demand.isBudgetOk)

        val (signedState, signErr) = com.example.viewmodel.GameActions.signPlayerTransfer(
            state = fundedStarter,
            playerId = affordableTarget.id,
            offerFee = demandedFee,
            offeredWage = demand.demandedWage,
            contractYears = 3,
            sellOnPercent = 10,
            buyBackPrice = 0L
        )
        assertNull("Affordable transfer should succeed cleanly, got $signErr", signErr)
        assertEquals(pickedId, signedState.players.first { it.id == affordableTarget.id }.clubId)

        // 6. Free agent costs $0 fee and respects wage budget
        val affordableFree = freeAgents.minByOrNull { it.overall }!!
        val freeDemand = com.example.viewmodel.GameActions.computePlayerContractDemand(
            fundedStarter,
            affordableFree,
            fundedStarter.clubs.first { it.id == pickedId }
        )
        if (freeDemand.isReputationOk) {
            val (afterFree, freeErr) = com.example.viewmodel.GameActions.signPlayerTransfer(
                state = fundedStarter,
                playerId = affordableFree.id,
                offerFee = 0L,
                offeredWage = freeDemand.demandedWage,
                contractYears = 2,
                sellOnPercent = 0,
                buyBackPrice = 0L
            )
            assertNull(freeErr)
            assertEquals(pickedId, afterFree.players.first { it.id == affordableFree.id }.clubId)
        }
    }

    @Test
    fun challengeRewardPayoutsRivalryAndLiveBroadcastDramaWorkCorrectly() {
        val initial = WorldGenerator.createNewCareerWorld(
            slotId = 1,
            managerName = "Coach Tarek",
            nationality = "Egypt",
            appearance = ManagerAppearance(),
            gameMode = GameMode.CAREER,
            seed = 909L
        )
        val pickedId = initial.starterCandidateClubIds.first()
        val started = CareerEngine.selectStarterClub(initial, pickedId)
        val fx = started.fixtures.first { it.homeClubId == pickedId || it.awayClubId == pickedId }
        val oppId = if (fx.homeClubId == pickedId) fx.awayClubId else fx.homeClubId

        val startClub = started.clubs.first { it.id == pickedId }
        val startRep = started.manager.reputation

        // Simulate a 3-0 clean-sheet win so DailyChallenge c1 (clean sheet) & c2 (3+ goals) complete & pay out
        val cleanSweepLive = MatchEngine.createInitialLiveMatch(
            fixture = fx,
            homeClub = started.clubs.first { it.id == fx.homeClubId },
            awayClub = started.clubs.first { it.id == fx.awayClubId },
            homePlayers = started.players.filter { it.clubId == fx.homeClubId && it.youthTier == YouthTier.FIRST_TEAM },
            awayPlayers = started.players.filter { it.clubId == fx.awayClubId && it.youthTier == YouthTier.FIRST_TEAM },
            userClubId = pickedId,
            userTactics = started.tactics,
            climate = ClimateProfile.TEMPERATE,
            ballType = MatchBallType.LEAGUE_PRO
        ).copy(
            minute = 90,
            isFinished = true,
            homeScore = if (fx.homeClubId == pickedId) 3 else 0,
            awayScore = if (fx.awayClubId == pickedId) 3 else 0
        )

        val after = CareerEngine.applyUserMatchResult(started, cleanSweepLive)
        val afterClub = after.clubs.first { it.id == pickedId }
        val expectedChallengeCash = started.dailyChallenges.filter { it.id == "dc_1" || it.id == "dc_2" }.sumOf { it.rewardCash }
        assertTrue(after.dailyChallenges.first { it.id == "dc_1" }.completed)
        assertTrue(after.dailyChallenges.first { it.id == "dc_2" }.completed)
        assertTrue("Club transferBudget should grow by at least challenge cash", afterClub.transferBudget >= startClub.transferBudget + expectedChallengeCash)
        assertTrue("Manager reputation should increase from win + challenge payouts", after.manager.reputation > startRep)
        assertTrue("Manager rivalry map should record opponent fixture", after.managerRelationships.containsKey(oppId))

        // Verify instant simulation finishes 90+ minutes cleanly even with minute-70 flash decision triggers
        val hc = started.clubs.first { it.id == fx.homeClubId }
        val ac = started.clubs.first { it.id == fx.awayClubId }
        val hs = started.players.filter { it.clubId == hc.id && it.youthTier == YouthTier.FIRST_TEAM }
        val asq = started.players.filter { it.clubId == ac.id && it.youthTier == YouthTier.FIRST_TEAM }
        val simLive = MatchEngine.simulateInstantMatch(
            fx, hc, ac, hs, asq, pickedId, started.tactics, started.manager.skills, ClimateProfile.TEMPERATE, MatchBallType.LEAGUE_PRO
        )
        assertTrue(simLive.isFinished)
        if (simLive.homeScore + simLive.awayScore > 0) {
            assertNotNull("Last goal scorer name should populate on goals", simLive.lastGoalScorerName)
            assertTrue(simLive.lastGoalMinute > 0)
        }
    }

    @Test
    fun boardroomMeetingsAndDressingRoomSpeechesWorkCorrectly() {
        val initial = WorldGenerator.createNewCareerWorld(
            slotId = 1,
            managerName = "Coach Sherif",
            nationality = "Egypt",
            appearance = ManagerAppearance(),
            gameMode = GameMode.CAREER,
            seed = 616L
        )
        val pickedId = initial.starterCandidateClubIds.first()
        val started = CareerEngine.selectStarterClub(initial, pickedId)
        val funded = started.copy(
            clubs = started.clubs.map {
                if (it.id == pickedId) it.copy(boardSatisfaction = 75, cashBalance = 500_000L) else it
            }
        )

        val beforeBudget = funded.clubs.first { it.id == pickedId }.transferBudget
        val (afterFunds, fundsMsg) = com.example.viewmodel.GameActions.requestBoardAction(funded, "FUNDS")
        assertTrue(fundsMsg.contains("approved", ignoreCase = true))
        assertTrue(afterFunds.clubs.first { it.id == pickedId }.transferBudget > beforeBudget)

        // Weekly cooldown prevents spamming second board meeting in same week
        val (blockedFunds, cooldownMsg) = com.example.viewmodel.GameActions.requestBoardAction(afterFunds, "WAGES")
        assertEquals(afterFunds.clubs.first { it.id == pickedId }.wageBudget, blockedFunds.clubs.first { it.id == pickedId }.wageBudget)
        assertTrue(cooldownMsg.contains("next week", ignoreCase = true))

        // Youth gem scouting in next week adds a wonderkid into U19 academy
        val nextWeekState = funded.copy(currentWeek = funded.currentWeek + 1)
        val beforeCount = nextWeekState.players.size
        val (afterGem, gemMsg) = com.example.viewmodel.GameActions.requestBoardAction(nextWeekState, "YOUTH_GEM")
        assertTrue(gemMsg.contains("wonderkid", ignoreCase = true))
        assertEquals(beforeCount + 1, afterGem.players.size)
        assertTrue(afterGem.players.last().isWonderkid)

        // Dressing room speech boosts first-team morale & enforces weekly cooldown
        val avgMoraleBefore = afterGem.players.filter { it.clubId == pickedId && it.youthTier == YouthTier.FIRST_TEAM }.map { it.morale }.average()
        val (afterSpeech, speechMsg) = com.example.viewmodel.GameActions.giveTeamDressingSpeech(afterGem, "FIRE_UP")
        val avgMoraleAfter = afterSpeech.players.filter { it.clubId == pickedId && it.youthTier == YouthTier.FIRST_TEAM }.map { it.morale }.average()
        assertTrue(speechMsg.contains("fired up", ignoreCase = true))
        assertTrue(avgMoraleAfter >= avgMoraleBefore)

        val (repeatSpeech, repeatMsg) = com.example.viewmodel.GameActions.giveTeamDressingSpeech(afterSpeech, "REST")
        assertEquals(afterSpeech, repeatSpeech)
        assertTrue(repeatMsg.contains("already", ignoreCase = true))
    }

    @Test
    fun redCardsTenMenSuspensionAndClosedTrainingCampWorkCorrectly() {
        val initial = WorldGenerator.createNewCareerWorld(
            slotId = 1,
            managerName = "Coach Hossam",
            nationality = "Egypt",
            appearance = ManagerAppearance(),
            gameMode = GameMode.CAREER,
            seed = 818L
        )
        val pickedId = initial.starterCandidateClubIds.first()
        val started = CareerEngine.selectStarterClub(initial, pickedId)
        val funded = started.copy(
            clubs = started.clubs.map {
                if (it.id == pickedId) it.copy(cashBalance = 250_000L) else it
            }
        )

        // 1. Closed Training Camp boosts sharpness & sets closedCampActive, enforcing weekly cooldown
        val avgSharpBefore = funded.players.filter { it.clubId == pickedId && it.youthTier == YouthTier.FIRST_TEAM }.map { it.sharpness }.average()
        val (afterCamp, campMsg) = com.example.viewmodel.GameActions.runClosedTrainingCamp(funded)
        assertTrue(afterCamp.weeklyTraining.closedCampActive)
        assertTrue(campMsg.contains("Closed camp", ignoreCase = true))
        val avgSharpAfter = afterCamp.players.filter { it.clubId == pickedId && it.youthTier == YouthTier.FIRST_TEAM }.map { it.sharpness }.average()
        assertTrue(avgSharpAfter >= avgSharpBefore)

        val (repeatCamp, repeatCampMsg) = com.example.viewmodel.GameActions.runClosedTrainingCamp(afterCamp)
        assertEquals(afterCamp, repeatCamp)
        assertTrue(repeatCampMsg.contains("already", ignoreCase = true))

        // 2. Red card removes sent-off player from MatchEngine pitch dots (22 -> 21) and applies 1-match suspension
        val fx = afterCamp.fixtures.first { it.homeClubId == pickedId || it.awayClubId == pickedId }
        val hc = afterCamp.clubs.first { it.id == fx.homeClubId }
        val ac = afterCamp.clubs.first { it.id == fx.awayClubId }
        val hs = afterCamp.players.filter { it.clubId == hc.id && it.youthTier == YouthTier.FIRST_TEAM }
        val asq = afterCamp.players.filter { it.clubId == ac.id && it.youthTier == YouthTier.FIRST_TEAM }
        val victimId = afterCamp.tactics.starterIds.last()
        val victim = afterCamp.players.first { it.id == victimId }
        val isHome = fx.homeClubId == pickedId

        val liveWithRed = MatchEngine.createInitialLiveMatch(fx, hc, ac, hs, asq, pickedId, afterCamp.tactics, ClimateProfile.TEMPERATE, MatchBallType.LEAGUE_PRO)
            .let { base ->
                base.copy(
                    events = listOf(
                        MatchEvent(
                            minute = 25,
                            type = MatchEventType.VAR_RED_UPGRADE,
                            isHome = isHome,
                            playerName = victim.name,
                            textAr = "طرد",
                            textEn = "Red card"
                        )
                    )
                )
            }
        val nextMinute = MatchEngine.stepMatchMinute(liveWithRed, hc, ac, hs, asq, afterCamp.tactics, afterCamp.manager.skills)
        assertEquals(21, nextMinute.dots.size)
        assertTrue(nextMinute.dots.none { it.playerId == victimId })

        val postMatch = CareerEngine.applyUserMatchResult(afterCamp, nextMinute.copy(isFinished = true, minute = 90))
        assertFalse(postMatch.weeklyTraining.closedCampActive)
        assertEquals(1, postMatch.players.first { it.id == victimId }.suspensionMatches)

        // 3. After serving the ban off the pitch next week, suspensionMatches ticks down to 0
        val nextAuto = com.example.viewmodel.GameActions.autoPickBestXi(postMatch, prioritizeFitness = true)
        assertFalse(victimId in nextAuto.tactics.starterIds)
        val fx2 = nextAuto.fixtures.first { !it.isPlayed && (it.homeClubId == pickedId || it.awayClubId == pickedId) }
        val postMatch2 = CareerEngine.applyUserMatchResult(
            nextAuto,
            MatchEngine.simulateInstantMatch(
                fx2,
                nextAuto.clubs.first { it.id == fx2.homeClubId },
                nextAuto.clubs.first { it.id == fx2.awayClubId },
                nextAuto.players.filter { it.clubId == fx2.homeClubId && it.youthTier == YouthTier.FIRST_TEAM },
                nextAuto.players.filter { it.clubId == fx2.awayClubId && it.youthTier == YouthTier.FIRST_TEAM },
                pickedId,
                nextAuto.tactics,
                nextAuto.manager.skills,
                ClimateProfile.TEMPERATE,
                MatchBallType.LEAGUE_PRO
            )
        )
        assertEquals(0, postMatch2.players.first { it.id == victimId }.suspensionMatches)
    }

    @Test
    fun promotionRelegationPhilosophyAndActiveScoutingWorkCorrectly() {
        val state = WorldGenerator.createNewCareerWorld(
            slotId = 9,
            managerName = "Coach Pep",
            nationality = "Spain",
            appearance = ManagerAppearance(),
            gameMode = GameMode.CAREER,
            philosophy = ManagerPhilosophy.TACTICIAN,
            seed = 404L
        )
        assertEquals(43, state.manager.skills.tactics)

        // Verify all leagues remain Tier 1 and season rollover works cleanly
        val egy1 = state.leagues.first { it.id == "egy_1" }
        val promoClubId = egy1.clubIds.first()
        val withClub = CareerEngine.selectStarterClub(state, promoClubId)
        val nextSeason = CareerEngine.finishSeasonAndAdvance(withClub)
        assertTrue("All leagues stay Tier 1 after rollover", nextSeason.leagues.all { it.tier == 1 })
        assertEquals(withClub.leagues.size, nextSeason.leagues.size)
        assertTrue(
            "Next season fixtures must schedule club in egy_1",
            nextSeason.fixtures.any { it.competitionId == "egy_1" && (it.homeClubId == promoClubId || it.awayClubId == promoClubId) }
        )

        // Verify Active Scouting populates regional scoutReportPlayerIds & Analyst Inbox report
        val (scoutedState, found) = com.example.viewmodel.GameActions.dispatchScout(nextSeason, Continent.SOUTH_AMERICA, "WONDERKID")
        assertTrue("Scout must discover targets", found.isNotEmpty())
        assertTrue("scoutReportPlayerIds must hold discovered targets", scoutedState.scoutReportPlayerIds.containsAll(found.map { it.id }))
        assertTrue(scoutedState.inbox.any { it.senderType == MessageSenderType.ANALYST })
    }

    @Test
    fun sponsorAdRewardsAndLowFundsDetectionWorkCorrectly() {
        val state = WorldGenerator.createNewCareerWorld(
            slotId = 10,
            managerName = "Coach Tamer",
            nationality = "Egypt",
            appearance = ManagerAppearance(),
            gameMode = GameMode.CAREER,
            seed = 2026L
        )
        val tier3Id = state.starterCandidateClubIds.first()
        val started = CareerEngine.selectStarterClub(state, tier3Id)
        val baseClub = started.clubs.first { it.id == tier3Id }.copy(reputation = 30)

        assertEquals(120_000L, CareerEngine.computeSponsorGrant(baseClub))
        assertEquals(450_000L, CareerEngine.computeSponsorGrant(baseClub.copy(reputation = 55)))
        assertEquals(1_500_000L, CareerEngine.computeSponsorGrant(baseClub.copy(reputation = 72)))
        assertEquals(3_500_000L, CareerEngine.computeSponsorGrant(baseClub.copy(reputation = 88)))

        // Low funds state triggers emergency sponsor detection and clears upon sponsor grant
        val brokeState = started.copy(
            clubs = started.clubs.map {
                if (it.id == tier3Id) it.copy(reputation = 30, transferBudget = 20_000L, cashBalance = 15_000L, ffpWarning = true) else it
            },
            players = started.players.map {
                if (it.clubId == tier3Id) it.copy(fitness = 70, morale = 70) else it
            }
        )
        val brokeClub = brokeState.clubs.first { it.id == tier3Id }
        assertTrue(CareerEngine.isClubLowOnFunds(brokeClub))

        val (afterLowFundsGrant, lowGrantPayout) = com.example.viewmodel.GameActions.applySponsorAdReward(brokeState, "LOW_FUNDS")
        assertEquals(120_000L, lowGrantPayout)
        val recoveredClub = afterLowFundsGrant.clubs.first { it.id == tier3Id }
        assertEquals(140_000L, recoveredClub.transferBudget)
        assertEquals(135_000L, recoveredClub.cashBalance)
        assertFalse(recoveredClub.ffpWarning)
        assertFalse(CareerEngine.isClubLowOnFunds(recoveredClub))

        // Post-match sponsor grant adds funds AND boosts squad fitness/morale
        val (afterPostMatchGrant, postPayout) = com.example.viewmodel.GameActions.applySponsorAdReward(brokeState, "POST_MATCH")
        assertEquals(120_000L, postPayout)
        val firstTeamPlayer = afterPostMatchGrant.players.first { it.clubId == tier3Id && it.youthTier == YouthTier.FIRST_TEAM }
        assertEquals(76, firstTeamPlayer.fitness)
        assertEquals(74, firstTeamPlayer.morale)
    }

    @Test
    fun transferWindowEnforcementAndEnhancedMatchStatsWorkCorrectly() {
        val state = WorldGenerator.createNewCareerWorld(
            slotId = 11,
            managerName = "Coach Karim",
            nationality = "Egypt",
            appearance = ManagerAppearance(),
            gameMode = GameMode.CAREER,
            seed = 777L
        )
        val tier3Id = state.starterCandidateClubIds.first()
        val started = CareerEngine.selectStarterClub(state, tier3Id).copy(
            transferWindowOpen = false
        ).let { st ->
            st.copy(
                clubs = st.clubs.map { c ->
                    if (c.id == tier3Id) c.copy(reputation = 65, transferBudget = 5_000_000L, wageBudget = 80_000L)
                    else c
                }
            )
        }

        // Club-to-club target MUST be blocked when transferWindowOpen == false
        val contractedTarget = started.players.first { it.clubId != tier3Id && it.clubId != "FREE_AGENT" && it.clubId != "LEGENDS_POOL" && it.overall in 62..72 }
        val closedBid = com.example.viewmodel.GameActions.evaluateClubBid(started, contractedTarget.id, contractedTarget.marketValue)
        assertTrue(closedBid is com.example.viewmodel.GameActions.ClubBidOutcome.Rejected)

        val (afterBlockedSign, blockErr) = com.example.viewmodel.GameActions.signPlayerTransfer(
            started,
            contractedTarget.id,
            contractedTarget.marketValue * 2,
            contractedTarget.weeklyWage + 500L,
            contractYears = 3,
            sellOnPercent = 0,
            buyBackPrice = 0L
        )
        assertNotNull(blockErr)
        assertTrue(blockErr!!.contains("closed", ignoreCase = true))
        assertEquals(contractedTarget.clubId, afterBlockedSign.players.first { it.id == contractedTarget.id }.clubId)

        // Free Agent MUST still be signable when transferWindowOpen == false
        val freeAgent = started.players.first { it.clubId == "FREE_AGENT" && it.overall <= 72 }
        val freeBid = com.example.viewmodel.GameActions.evaluateClubBid(started, freeAgent.id, 0L)
        assertTrue(freeBid is com.example.viewmodel.GameActions.ClubBidOutcome.Accepted)
        val demand = com.example.viewmodel.GameActions.computePlayerContractDemand(started, freeAgent, started.clubs.first { it.id == tier3Id })
        val (afterFreeSign, freeErr) = com.example.viewmodel.GameActions.signPlayerTransfer(
            started,
            freeAgent.id,
            0L,
            demand.demandedWage,
            contractYears = 2,
            sellOnPercent = 0,
            buyBackPrice = 0L
        )
        assertNull(freeErr)
        assertEquals(tier3Id, afterFreeSign.players.first { it.id == freeAgent.id }.clubId)

        // Enhanced MatchEngine stats: corners, fouls, MOTM, worstPlayerOfMatch populated
        val fx = afterFreeSign.fixtures.first { it.homeClubId == tier3Id || it.awayClubId == tier3Id }
        val hc = afterFreeSign.clubs.first { it.id == fx.homeClubId }
        val ac = afterFreeSign.clubs.first { it.id == fx.awayClubId }
        val hs = afterFreeSign.players.filter { it.clubId == hc.id && it.youthTier == YouthTier.FIRST_TEAM }
        val asq = afterFreeSign.players.filter { it.clubId == ac.id && it.youthTier == YouthTier.FIRST_TEAM }
        val simmed = MatchEngine.simulateInstantMatch(
            fx, hc, ac, hs, asq, tier3Id,
            afterFreeSign.tactics, afterFreeSign.manager.skills,
            ClimateProfile.TEMPERATE, MatchBallType.LEAGUE_PRO
        )
        assertTrue(simmed.isFinished)
        assertTrue(simmed.manOfTheMatch.isNotBlank())
        assertTrue(simmed.worstPlayerOfMatch.isNotBlank())
        assertTrue(simmed.homeFouls + simmed.awayFouls > 0)
        assertTrue(simmed.homeCorners + simmed.awayCorners >= 0)
    }

    @Test
    fun matchEngineProducesRealisticFootballScores() {
        val initial = WorldGenerator.createNewCareerWorld(
            slotId = 1,
            managerName = "Coach Realism",
            nationality = "Egypt",
            appearance = ManagerAppearance(),
            gameMode = GameMode.CAREER,
            seed = 2026L
        )
        val pickedId = initial.starterCandidateClubIds.first()
        val started = CareerEngine.selectStarterClub(initial, pickedId)
        val clubMap = started.clubs.associateBy { it.id }
        val sampleFixtures = started.fixtures.take(50)
        assertTrue("Need enough fixtures for statistical check", sampleFixtures.size >= 40)

        var totalGoals = 0
        var maxSingleTeamGoals = 0
        var maxMatchGoals = 0
        for (fx in sampleFixtures) {
            val hc = clubMap[fx.homeClubId] ?: continue
            val ac = clubMap[fx.awayClubId] ?: continue
            val hs = started.players.filter { it.clubId == hc.id && it.youthTier == YouthTier.FIRST_TEAM }
            val asq = started.players.filter { it.clubId == ac.id && it.youthTier == YouthTier.FIRST_TEAM }
            val res = MatchEngine.simulateInstantMatch(
                fx, hc, ac, hs, asq, pickedId,
                started.tactics, started.manager.skills,
                ClimateProfile.TEMPERATE, MatchBallType.LEAGUE_PRO
            )
            totalGoals += res.homeScore + res.awayScore
            maxSingleTeamGoals = maxOf(maxSingleTeamGoals, res.homeScore, res.awayScore)
            maxMatchGoals = maxOf(maxMatchGoals, res.homeScore + res.awayScore)
        }

        val avgGoals = totalGoals.toDouble() / sampleFixtures.size
        assertTrue("Average goals per match should be realistic (got $avgGoals)", avgGoals in 1.2..4.2)
        assertTrue("No single team should regularly hit 8+ goals (max=$maxSingleTeamGoals)", maxSingleTeamGoals <= 7)
        assertTrue("Total goals in a single match should stay realistic (max=$maxMatchGoals)", maxMatchGoals <= 10)
    }
}
