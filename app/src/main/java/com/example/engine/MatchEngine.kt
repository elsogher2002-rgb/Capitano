package com.example.engine

import com.example.data.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object MatchEngine {

    private val refPool = listOf(
        RefereeProfile("Szymon Marciniak", "Poland", 6, true),
        RefereeProfile("Ibrahim Nour El-Din", "Egypt", 7, false),
        RefereeProfile("Michael Oliver", "England", 5, true),
        RefereeProfile("Daniele Orsato", "Italy", 8, true),
        RefereeProfile("Clement Turpin", "France", 6, true),
        RefereeProfile("Mustapha Ghorbal", "Algeria", 7, true)
    )

    fun createInitialLiveMatch(
        fixture: Fixture,
        homeClub: Club,
        awayClub: Club,
        homePlayers: List<Player>,
        awayPlayers: List<Player>,
        userClubId: String,
        userTactics: TacticalPlan,
        climate: ClimateProfile,
        ballType: MatchBallType,
        forceForeignRef: Boolean = false
    ): LiveMatchState {
        val rng = Random(fixture.id.hashCode() + System.currentTimeMillis().toInt())
        val weather = when (climate) {
            ClimateProfile.HOT -> if (rng.nextInt(100) < 60) WeatherType.HEAT else WeatherType.CLEAR
            ClimateProfile.RAINY -> if (rng.nextInt(100) < 55) WeatherType.RAIN else WeatherType.CLEAR
            ClimateProfile.SNOWY -> if (rng.nextInt(100) < 45) WeatherType.SNOW else WeatherType.RAIN
            ClimateProfile.HUMID -> if (rng.nextInt(100) < 60) WeatherType.HUMID else WeatherType.RAIN
            ClimateProfile.TEMPERATE -> if (rng.nextInt(100) < 25) WeatherType.RAIN else WeatherType.CLEAR
        }

        val ref = if (forceForeignRef || fixture.isDerby || fixture.isFinal) {
            refPool.filter { it.isForeign }.random(rng)
        } else {
            refPool.random(rng)
        }

        val isUserHome = fixture.homeClubId == userClubId
        val hStarters = if (isUserHome) pickStarters(homePlayers, userTactics) else homePlayers.take(11)
        val aStarters = if (!isUserHome) pickStarters(awayPlayers, userTactics) else awayPlayers.take(11)

        val dots = buildDots(
            homePlayers = hStarters,
            awayPlayers = aStarters,
            homeFormation = if (isUserHome) userTactics.formation else Formation.F_4_3_3,
            awayFormation = if (!isUserHome) userTactics.formation else Formation.F_4_2_3_1,
            ballX = 0.5f,
            ballY = 0.5f,
            staminaMap = (hStarters + aStarters).associate { it.id to it.fitness },
            rng = rng
        )

        val initRatings = (hStarters + aStarters).associate { it.id to 6.5f }
        val initStamina = (hStarters + aStarters).associate { it.id to it.fitness }

        return LiveMatchState(
            fixtureId = fixture.id,
            competitionNameAr = fixture.competitionNameAr,
            competitionNameEn = fixture.competitionNameEn,
            stadiumName = fixture.stadiumName.ifBlank { homeClub.stadiumName },
            homeClubId = homeClub.id,
            awayClubId = awayClub.id,
            homeName = homeClub.nameEn,
            awayName = awayClub.nameEn,
            homeColorHex = homeClub.primaryColorHex,
            awayColorHex = awayClub.primaryColorHex.let { if (it == homeClub.primaryColorHex) awayClub.secondaryColorHex else it },
            isDerby = fixture.isDerby,
            isFinal = fixture.isFinal,
            isKnockout = fixture.isKnockout || fixture.isFinal,
            isUserHome = isUserHome,
            weather = weather,
            ballType = ballType,
            referee = ref,
            dots = dots,
            playerRatings = initRatings,
            playerStamina = initStamina,
            addedTimeMinutes = rng.nextInt(2, 6),
            crowdNoise = if (fixture.isDerby || fixture.isFinal) 95 else 72
        )
    }

    fun stepMatchMinute(
        state: LiveMatchState,
        homeClub: Club,
        awayClub: Club,
        homeSquad: List<Player>,
        awaySquad: List<Player>,
        userTactics: TacticalPlan,
        managerSkills: ManagerSkills,
        halfTimeBoost: Float = 1.0f,
        interactiveShootoutOnDraw: Boolean = false
    ): LiveMatchState {
        if (state.isFinished || state.isHalfTime || state.isPenaltyShootout) return state

        val nextMin = state.minute + 1
        val rng = Random(state.fixtureId.hashCode() + nextMin * 7919)

        val prevSentOff = state.events
            .filter { it.type == MatchEventType.RED_CARD || it.type == MatchEventType.VAR_RED_UPGRADE }
            .map { it.playerName }
            .toSet()
        val homeStarters = (if (state.isUserHome) pickStarters(homeSquad, userTactics) else homeSquad.take(11))
            .filter { it.name !in prevSentOff }
        val awayStarters = (if (!state.isUserHome) pickStarters(awaySquad, userTactics) else awaySquad.take(11))
            .filter { it.name !in prevSentOff }

        // Update live stamina (OSM Pressing% + Tempo% sliders drive realistic fatigue drain)
        val tempoDrainMult = 0.72f + (userTactics.tempoPct.coerceIn(10, 100) / 100f) * 0.65f
        val staminaDrainBase = (0.16f + (userTactics.pressingPct.coerceIn(10, 100) / 100f) * 0.38f) * tempoDrainMult
        val activeShout = if (nextMin <= state.shoutExpiresMinute) state.activeShout else TouchlineShout.NONE
        val updatedStamina = state.playerStamina.toMutableMap()
        val updatedRatings = state.playerRatings.toMutableMap()

        (homeStarters + awayStarters).forEach { p ->
            val currentFit = updatedStamina[p.id] ?: p.fitness
            val isUserPlayer = (p.clubId == homeClub.id && state.isUserHome) || (p.clubId == awayClub.id && !state.isUserHome)
            val shoutFactor = if (isUserPlayer && activeShout == TouchlineShout.ENCOURAGE) 0.7f else 1.0f
            val drainFactor = if (isUserPlayer) staminaDrainBase * shoutFactor else 0.28f
            val drain = if (rng.nextFloat() < drainFactor) 1 else 0
            updatedStamina[p.id] = (currentFit - drain).coerceIn(25, 100)
            if (p.id !in updatedRatings) updatedRatings[p.id] = 6.5f
        }

        val homeSentCount = state.events.count { it.isHome && (it.type == MatchEventType.RED_CARD || it.type == MatchEventType.VAR_RED_UPGRADE) }
        val awaySentCount = state.events.count { !it.isHome && (it.type == MatchEventType.RED_CARD || it.type == MatchEventType.VAR_RED_UPGRADE) }
        var homePower = avgPower(homeStarters, updatedStamina) + 3.0 - (homeSentCount * 7.5) // Home crowd boost - red card penalty
        var awayPower = avgPower(awayStarters, updatedStamina) - (awaySentCount * 7.5)

        // Realistic out-of-position synergy check for user XI
        val userOutOfPosCount = userTactics.formation.slots.indices.count { idx ->
            val pid = userTactics.starterIds.getOrNull(idx)
            val player = (if (state.isUserHome) homeStarters else awayStarters).firstOrNull { it.id == pid }
            val slotPos = userTactics.formation.slots.getOrNull(idx)
            player != null && slotPos != null && player.position != slotPos && player.secondaryPosition != slotPos
        }

        // OSM Game Plan synergy with Formation + Line Instructions + Percentage Sliders
        val gamePlanBonus = when (userTactics.gamePlan) {
            OsmGamePlan.WING_PLAY -> if (userTactics.formation == Formation.F_4_3_3 || userTactics.formation == Formation.F_3_4_3) 2.2f else 1.0f
            OsmGamePlan.PASSING_GAME -> if (userTactics.formation == Formation.F_4_4_2 || userTactics.formation == Formation.F_4_2_3_1) 2.0f else 1.2f
            OsmGamePlan.SHOOT_ON_SIGHT -> if (userTactics.formation == Formation.F_4_2_3_1 || userTactics.formation == Formation.F_4_1_4_1) 2.1f else 0.9f
            OsmGamePlan.COUNTER_ATTACK -> if (userTactics.formation == Formation.F_5_3_2 || userTactics.formation == Formation.F_3_5_2) 2.3f else 1.1f
            OsmGamePlan.LONG_BALL -> 0.8f
        }
        val lineInstBonus = (when (userTactics.forwardInstruction) {
            ForwardInstruction.ATTACK_ONLY -> 0.6f
            ForwardInstruction.SUPPORT_MIDFIELD -> 0.4f
            ForwardInstruction.DROP_DEEP -> 0.2f
        }) + (when (userTactics.midfieldInstruction) {
            MidfieldInstruction.STAY_IN_POSITION -> 0.5f
            MidfieldInstruction.PUSH_FORWARD -> 0.6f
            MidfieldInstruction.PROTECT_DEFENSE -> 0.4f
        }) + (when (userTactics.defenseInstruction) {
            DefenseInstruction.DEFEND_DEEP -> 0.6f
            DefenseInstruction.SUPPORT_MIDFIELD -> 0.4f
            DefenseInstruction.ATTACKING_FULLBACKS -> 0.5f
        })
        val tacklingPowerBonus = when (userTactics.tackling) {
            TacklingAggression.CAUTIOUS -> -0.3f
            TacklingAggression.NORMAL -> 0.4f
            TacklingAggression.AGGRESSIVE -> 1.3f
            TacklingAggression.RECKLESS -> 2.0f
        }
        val sliderAttBonus = (userTactics.stylePct - 50) * 0.035f + (userTactics.pressingPct - 50) * 0.02f
        val userStartersNow = if (state.isUserHome) homeStarters else awayStarters
        val captainPlayer = userStartersNow.firstOrNull { it.id == userTactics.captainId }
        val captainBonus = if (captainPlayer != null) {
            ((captainPlayer.mentality - 65) * 0.06f).coerceIn(0f, 1.8f)
        } else 0f

        // Tactical & Touchline Shout modifiers
        var tacticBonus = (managerSkills.tactics * 0.09f) +
            gamePlanBonus + lineInstBonus + tacklingPowerBonus + sliderAttBonus + captainBonus +
            (if (userTactics.width == WidthSetting.WIDE) 0.6f else if (userTactics.width == WidthSetting.NARROW) 0.4f else 0.2f) +
            (if (userTactics.offsideTrap) 0.7f else 0f) +
            (if (userTactics.manMarking) 0.9f else 0f) -
            (userOutOfPosCount * 0.95f)

        tacticBonus += when (state.mentality) {
            MatchMentality.ULTRA_DEFENSIVE -> -1.0f
            MatchMentality.DEFENSIVE -> 0.2f
            MatchMentality.BALANCED -> 0.6f
            MatchMentality.ATTACKING -> 1.6f
            MatchMentality.ALL_OUT -> 2.6f
        }

        tacticBonus += when (activeShout) {
            TouchlineShout.ENCOURAGE -> 1.5f
            TouchlineShout.DEMAND_MORE -> 2.1f
            TouchlineShout.TIGHTEN_UP -> 1.4f
            TouchlineShout.ALL_OUT_ATTACK -> 2.8f
            TouchlineShout.NONE -> 0f
        }

        if (state.isUserHome) homePower += tacticBonus * halfTimeBoost else awayPower += tacticBonus * halfTimeBoost

        // Adaptive Opponent AI Brain: thinks and shifts plan live based on scoreboard & time!
        var aiTacticalShiftEvent: MatchEvent? = null
        val userScoreNow = if (state.isUserHome) state.homeScore else state.awayScore
        val oppScoreNow = if (state.isUserHome) state.awayScore else state.homeScore
        val oppClubNow = if (state.isUserHome) awayClub else homeClub
        if (nextMin >= 56) {
            if (oppScoreNow < userScoreNow) {
                if (state.isUserHome) awayPower += 2.6 else homePower += 2.6
                if (nextMin == 56 || (nextMin == 74 && userScoreNow - oppScoreNow >= 2)) {
                    aiTacticalShiftEvent = MatchEvent(
                        minute = nextMin,
                        type = MatchEventType.CROWD_ROAR,
                        isHome = !state.isUserHome,
                        playerName = oppClubNow.aiManagerName,
                        textAr = "ذكاء اصطناعي: مدرب ${oppClubNow.nameAr} يغيّر خطته إلى هجومي ضاغط للعودة!",
                        textEn = "AI TACTIC SHIFT: ${oppClubNow.aiManagerName} switches ${oppClubNow.nameEn} to Attacking High Press!",
                        isHighlight = true
                    )
                }
            } else if (oppScoreNow > userScoreNow && nextMin >= 72) {
                if (state.isUserHome) homePower -= 1.2 else awayPower -= 1.2
                if (nextMin == 72) {
                    aiTacticalShiftEvent = MatchEvent(
                        minute = nextMin,
                        type = MatchEventType.CROWD_ROAR,
                        isHome = !state.isUserHome,
                        playerName = oppClubNow.aiManagerName,
                        textAr = "ذكاء اصطناعي: ${oppClubNow.nameAr} يتراجع للدفاع للحفاظ على التقدم!",
                        textEn = "AI TACTIC SHIFT: ${oppClubNow.nameEn} drops into a compact Low Block to protect the lead!",
                        isHighlight = true
                    )
                }
            }
        }

        // Weather modifiers
        if (state.weather == WeatherType.RAIN && !homeClub.winterGearPurchased) homePower -= 1.0
        if (state.weather == WeatherType.SNOW && !awayClub.winterGearPurchased) awayPower -= 1.5

        val homeShare = (homePower / (homePower + awayPower)).toFloat().coerceIn(0.28f, 0.72f)
        val momentum = (((homeShare - 0.5f) * 36f) + rng.nextInt(-3, 4)).toInt().coerceIn(-10, 10)
        val newMomentum = (state.momentumHistory + momentum).takeLast(96)

        val newBallX = (state.ballX * 0.52f + (if (rng.nextFloat() < homeShare) rng.nextFloat() * 0.45f + 0.50f else rng.nextFloat() * 0.45f + 0.05f) * 0.48f).coerceIn(0.05f, 0.95f)
        val newBallY = (0.14f + rng.nextFloat() * 0.72f)

        val newEvents = state.events.toMutableList()
        aiTacticalShiftEvent?.let { newEvents.add(it) }
        val newShotsPts = state.shotPoints.toMutableList()
        val newHeatPts = state.heatPoints.toMutableList()
        newHeatPts.add(newBallX to newBallY)

        var hScore = state.homeScore
        var aScore = state.awayScore
        var hShots = state.homeShots
        var aShots = state.awayShots
        var hSot = state.homeShotsOnTarget
        var aSot = state.awayShotsOnTarget
        var hXg = state.homeXg
        var aXg = state.awayXg
        val passBias = when (userTactics.passing) {
            PassingStyle.SHORT -> 4
            PassingStyle.MIXED -> 1
            PassingStyle.LONG -> -2
        } + when (userTactics.tempo) {
            TempoSetting.SLOW -> 2
            TempoSetting.NORMAL -> 0
            TempoSetting.FAST -> -1
        }
        val hPasses = (state.homePasses + rng.nextInt(3, 8) + if (state.isUserHome) passBias else 0).coerceAtLeast(state.homePasses + 1)
        val aPasses = (state.awayPasses + rng.nextInt(3, 8) + if (!state.isUserHome) passBias else 0).coerceAtLeast(state.awayPasses + 1)
        var hTackles = state.homeTackles + if (state.isUserHome && userTactics.manMarking && rng.nextInt(100) < 16) 1 else 0
        var aTackles = state.awayTackles + if (!state.isUserHome && userTactics.manMarking && rng.nextInt(100) < 16) 1 else 0
        var hCorners = state.homeCorners
        var aCorners = state.awayCorners
        var hFouls = state.homeFouls
        var aFouls = state.awayFouls
        var commAr = state.commentaryLineAr
        var commEn = state.commentaryLineEn
        var crowd = max(65, state.crowdNoise - 1)
        var goalBannerTimer = max(0, state.lastGoalBannerTimer - 1)
        var varBannerTimer = max(0, state.lastVarBannerTimer - 1)
        var goalScorerId = state.lastGoalScorerId
        var goalScorerName = state.lastGoalScorerName
        var goalAssistName = state.lastGoalAssistName
        var goalMinute = state.lastGoalMinute
        var goalIsHome = state.lastGoalIsHome
        var flashPromptAr = state.flashDecisionPromptAr
        var flashPromptEn = state.flashDecisionPromptEn
        var flashResolved = state.flashDecisionResolved

        if (state.weather == WeatherType.RAIN && rng.nextInt(100) < 3) {
            newEvents.add(
                MatchEvent(
                    minute = nextMin, type = MatchEventType.WEATHER_SLIP, isHome = rng.nextBoolean(),
                    playerName = "Pitch", textAr = "أرضية الملعب المبتلة تسبب انزلاقاً مثيراً للكرة!",
                    textEn = "Heavy rain causes a dramatic slip on the wet turf!"
                )
            )
        }

        val tempoTempoBonus = ((userTactics.tempoPct - 50) / 14).coerceIn(-3, 4) +
            (if (userTactics.gamePlan == OsmGamePlan.SHOOT_ON_SIGHT) 2 else 0) +
            (if (userTactics.forwardInstruction == ForwardInstruction.ATTACK_ONLY) 1 else 0)
        val attackTempoBonus = tempoTempoBonus + when {
            activeShout == TouchlineShout.ALL_OUT_ATTACK -> 6
            state.mentality == MatchMentality.ALL_OUT -> 5
            state.mentality == MatchMentality.ATTACKING -> 3
            state.mentality == MatchMentality.ULTRA_DEFENSIVE -> -4
            else -> 0
        }
        val actionThreshold = (21 + attackTempoBonus).coerceIn(13, 29)
        val actionRoll = rng.nextInt(100)

        if (actionRoll < actionThreshold) {
            val attackingHome = rng.nextFloat() < homeShare
            val attackers = if (attackingHome) homeStarters else awayStarters
            val defenders = if (attackingHome) awayStarters else homeStarters
            val shooter = attackers.filter { it.position != Position.GK }.maxByOrNull { it.shooting + rng.nextInt(25) } ?: attackers.firstOrNull()
            val assister = attackers.filter { it.id != shooter?.id && it.position != Position.GK }.randomOrNull(rng)
            val keeper = defenders.firstOrNull { it.position == Position.GK } ?: defenders.firstOrNull()

            if (shooter != null && keeper != null) {
                val shotXg = (0.045f + rng.nextFloat() * 0.145f) * state.ballType.speedBoost
                val shotX = if (attackingHome) 0.86f + rng.nextFloat() * 0.10f else 0.04f + rng.nextFloat() * 0.10f
                val shotY = 0.32f + rng.nextFloat() * 0.36f
                newShotsPts.add(shotX to shotY)

                if (attackingHome) { hShots++; hXg += shotXg } else { aShots++; aXg += shotXg }

                val isDefendingUser = attackingHome != state.isUserHome
                val defShield = if (isDefendingUser) {
                    (if (activeShout == TouchlineShout.TIGHTEN_UP || state.mentality == MatchMentality.ULTRA_DEFENSIVE) 4.0f else 0f) +
                        (if (userTactics.manMarking) 2.5f else 0f) +
                        (if (userTactics.defenseInstruction == DefenseInstruction.DEFEND_DEEP) 1.8f else 0f) +
                        (if (userTactics.midfieldInstruction == MidfieldInstruction.PROTECT_DEFENSE) 1.4f else 0f) +
                        (if (userTactics.tackling == TacklingAggression.AGGRESSIVE || userTactics.tackling == TacklingAggression.RECKLESS) 1.2f else 0f) +
                        (if (userTactics.offsideTrap) (if (rng.nextInt(100) < 72) 2.0f else -2.0f) else 0f)
                } else 0f
                // Realistic football conversion (~10-12% per shot -> ~2.5-2.8 total goals/match)
                val teamPowerEdge = (if (attackingHome) homePower - awayPower else awayPower - homePower).toFloat()
                val qualityEdge = ((shooter.shooting - keeper.overall * 0.94f) * 0.18f + teamPowerEdge * 0.22f).coerceIn(-5.5f, 6.5f)
                val goalThreshold = (10.5f + qualityEdge - defShield * 0.35f + if (nextMin >= 85) 1.4f else 0f).coerceIn(3.5f, 16.5f)
                val outcome = rng.nextInt(100)

                when {
                    outcome < goalThreshold.toInt() -> {
                        if (rng.nextInt(100) < 8) {
                            varBannerTimer = 2
                            newEvents.add(
                                MatchEvent(
                                    minute = nextMin, type = MatchEventType.VAR_DISALLOWED, isHome = attackingHome,
                                    playerName = shooter.name,
                                    textAr = "تقنية الفيديو VAR تلغي هدف ${shooter.name} بداعي التسلل!",
                                    textEn = "VAR CHECK: ${shooter.name}'s goal is DISALLOWED for offside!",
                                    x = shotX, y = shotY, isHighlight = true
                                )
                            )
                            commAr = "إثارة جنونية! الفار يلغي الهدف بعد مراجعة سريعة!"
                            commEn = "Drama! VAR overturns the goal for a razor-thin offside!"
                        } else {
                            if (attackingHome) { hScore++; hSot++ } else { aScore++; aSot++ }
                            crowd = if (nextMin >= 88) 100 else 94
                            goalBannerTimer = 4
                            updatedRatings[shooter.id] = ((updatedRatings[shooter.id] ?: 6.5f) + 1.15f).coerceAtMost(10.0f)
                            if (assister != null) {
                                updatedRatings[assister.id] = ((updatedRatings[assister.id] ?: 6.5f) + 0.65f).coerceAtMost(10.0f)
                            }
                            val isFreeKick = rng.nextInt(100) < 6
                            val fkTaker = if (isFreeKick && attackingHome == state.isUserHome) {
                                attackers.firstOrNull { it.id == userTactics.freeKickTakerId } ?: shooter
                            } else shooter
                            goalScorerId = fkTaker.id
                            goalScorerName = fkTaker.name
                            goalAssistName = assister?.name ?: ""
                            goalMinute = nextMin
                            goalIsHome = attackingHome

                            newEvents.add(
                                MatchEvent(
                                    minute = nextMin,
                                    type = if (isFreeKick) MatchEventType.FREE_KICK_GOAL else MatchEventType.GOAL,
                                    isHome = attackingHome,
                                    playerName = fkTaker.name,
                                    assistName = assister?.name,
                                    textAr = if (isFreeKick) "جووول عالمي من ركلة حرة! ${fkTaker.name} يسكنها الشباك!" else "جوووول! ${fkTaker.name} يسجل بعد تمريرة ${assister?.name ?: "رائعة"}!",
                                    textEn = if (isFreeKick) "SENSATIONAL FREE KICK! ${fkTaker.name} curls it into the top corner!" else "GOAL! ${fkTaker.name} fires home${assister?.let { " assisted by ${it.name}" } ?: ""}!",
                                    x = shotX, y = shotY, isHighlight = true
                                )
                            )
                            commAr = if (nextMin >= 88) "قاااااتلة في الدقيقة $nextMin! الملعب ينفجر فرحاً بهدف ${fkTaker.name}!" else "هدف رائع بأقدام ${fkTaker.name}!"
                            commEn = if (nextMin >= 88) "LATE DRAMA IN THE ${nextMin}TH MINUTE! ${fkTaker.name} sends the stadium wild!" else "Clinical finish by ${fkTaker.name}!"
                        }
                    }
                    outcome < (goalThreshold + 24).toInt() -> {
                        if (attackingHome) hSot++ else aSot++
                        if (rng.nextInt(100) < 42) {
                            if (attackingHome) hCorners++ else aCorners++
                        }
                        updatedRatings[keeper.id] = ((updatedRatings[keeper.id] ?: 6.5f) + 0.35f).coerceAtMost(10.0f)
                        newEvents.add(
                            MatchEvent(
                                minute = nextMin, type = MatchEventType.SAVE, isHome = attackingHome,
                                playerName = keeper.name,
                                textAr = "تصدٍ رائع من الحارس ${keeper.name} لتسديدة ${shooter.name}!",
                                textEn = "GREAT SAVE by ${keeper.name} to deny ${shooter.name}!",
                                x = shotX, y = shotY, isHighlight = true
                            )
                        )
                        commAr = "براعة كبيرة من الحارس ${keeper.name}!"
                        commEn = "Sharp reflex save from ${keeper.name}!"
                    }
                    outcome < (goalThreshold + 30).toInt() -> {
                        if (rng.nextInt(100) < 35) {
                            if (attackingHome) hCorners++ else aCorners++
                        }
                        newEvents.add(
                            MatchEvent(
                                minute = nextMin, type = MatchEventType.WOODWORK, isHome = attackingHome,
                                playerName = shooter.name,
                                textAr = "العارضة تحرم ${shooter.name} من هدف محقق!",
                                textEn = "OFF THE CROSSBAR! ${shooter.name} rattles the woodwork!",
                                x = shotX, y = shotY, isHighlight = true
                            )
                        )
                        commAr = "يا إلهي! الكرة ترتطم بالعارضة!"
                        commEn = "Inches away! That thundered off the woodwork!"
                    }
                    else -> {
                        if (attackingHome) aTackles++ else hTackles++
                        if (rng.nextInt(100) < 25) {
                            if (attackingHome) hCorners++ else aCorners++
                        }
                        defenders.filter { it.position != Position.GK }.randomOrNull(rng)?.let { def ->
                            updatedRatings[def.id] = ((updatedRatings[def.id] ?: 6.5f) + 0.18f).coerceAtMost(10.0f)
                        }
                    }
                }
            }
        } else if (actionRoll == 95 || actionRoll == 96) {
            val isHomeCorner = rng.nextFloat() < homeShare
            if (isHomeCorner) hCorners++ else aCorners++
            val attacking = if (isHomeCorner) homeStarters else awayStarters
            val defending = if (isHomeCorner) awayStarters else homeStarters
            val cornerTaker = if (isHomeCorner == state.isUserHome) {
                attacking.firstOrNull { it.id == userTactics.cornerTakerId }
                    ?: attacking.filter { it.position != Position.GK }.maxByOrNull { it.passing }
            } else {
                attacking.filter { it.position != Position.GK }.maxByOrNull { it.passing }
            }
            val headerTarget = attacking.filter { it.id != cornerTaker?.id && it.position != Position.GK }
                .maxByOrNull { it.defending + it.shooting + rng.nextInt(15) }
            val keeper = defending.firstOrNull { it.position == Position.GK }
            if (cornerTaker != null && headerTarget != null && keeper != null) {
                val routineBonus = if (isHomeCorner == state.isUserHome) {
                    when (userTactics.cornerAttackRoutine) {
                        "Near Post Crowd" -> 4
                        "Far Post Target" -> 5
                        else -> 3
                    }
                } else 2
                val chance = ((cornerTaker.passing - keeper.overall * 0.72f) * 0.14f + routineBonus + 4f).toInt().coerceIn(4, 12)
                val cx = if (isHomeCorner) 0.93f else 0.07f
                val cy = if (rng.nextBoolean()) 0.08f else 0.92f
                newShotsPts.add(cx to 0.50f)
                if (isHomeCorner) { hShots++; hXg += 0.09f } else { aShots++; aXg += 0.09f }
                if (rng.nextInt(100) < chance) {
                    if (isHomeCorner) { hScore++; hSot++ } else { aScore++; aSot++ }
                    goalBannerTimer = 4
                    crowd = if (nextMin >= 88) 100 else 95
                    updatedRatings[cornerTaker.id] = ((updatedRatings[cornerTaker.id] ?: 6.5f) + 0.7f).coerceAtMost(10.0f)
                    updatedRatings[headerTarget.id] = ((updatedRatings[headerTarget.id] ?: 6.5f) + 1.1f).coerceAtMost(10.0f)
                    goalScorerId = headerTarget.id
                    goalScorerName = headerTarget.name
                    goalAssistName = cornerTaker.name
                    goalMinute = nextMin
                    goalIsHome = isHomeCorner
                    newEvents.add(
                        MatchEvent(
                            minute = nextMin, type = MatchEventType.GOAL, isHome = isHomeCorner,
                            playerName = headerTarget.name, assistName = cornerTaker.name,
                            textAr = "جووول من ركنية! عرضية متقنة من ${cornerTaker.name} ورأسية ${headerTarget.name} في الشباك!",
                            textEn = "CORNER GOAL! ${cornerTaker.name} whips it in and ${headerTarget.name} powers home the header!",
                            x = cx, y = cy, isHighlight = true
                        )
                    )
                    commAr = "ركنية مثالية! ${cornerTaker.name} يصنع و${headerTarget.name} يضع الكرة برأسه!"
                    commEn = "Textbook set piece! ${cornerTaker.name} finds ${headerTarget.name} for the header!"
                } else {
                    newEvents.add(
                        MatchEvent(
                            minute = nextMin, type = MatchEventType.SAVE, isHome = isHomeCorner,
                            playerName = keeper.name,
                            textAr = "ركنية خطيرة نفذها ${cornerTaker.name} ويبعدها ${keeper.name} بنجاح.",
                            textEn = "Dangerous corner by ${cornerTaker.name}, claimed well by ${keeper.name}.",
                            x = cx, y = cy, isHighlight = false
                        )
                    )
                }
            }
        } else if (actionRoll == 97 && rng.nextInt(100) < 35) {
            val isHomePen = rng.nextFloat() < homeShare
            if (isHomePen) aFouls++ else hFouls++
            val teamPlayers = if (isHomePen) homeStarters else awayStarters
            val designatedTaker = if (isHomePen == state.isUserHome) {
                teamPlayers.firstOrNull { it.id == userTactics.penaltyTakerId }
            } else {
                teamPlayers.maxByOrNull { it.shooting }
            }
            val taker = designatedTaker ?: teamPlayers.maxByOrNull { it.shooting }
            if (taker != null) {
                if (isHomePen == state.isUserHome && userTactics.penaltyTakerId == null) {
                    newEvents.add(
                        MatchEvent(
                            minute = nextMin, type = MatchEventType.VAR_PENALTY, isHome = isHomePen,
                            playerName = taker.name,
                            textAr = "جدل بين اللاعبين على تسديد ركلة الجزاء لأنك لم تحدد المسدد!",
                            textEn = "Players argue over the penalty ball because no taker was assigned!",
                            isHighlight = true
                        )
                    )
                }
                val scored = rng.nextInt(100) < (74 + taker.mentality / 10)
                if (scored) {
                    if (isHomePen) { hScore++; hShots++; hSot++; hXg += 0.76f } else { aScore++; aShots++; aSot++; aXg += 0.76f }
                    goalBannerTimer = 4
                    goalScorerId = taker.id
                    goalScorerName = taker.name
                    goalAssistName = "Penalty"
                    goalMinute = nextMin
                    goalIsHome = isHomePen
                    updatedRatings[taker.id] = ((updatedRatings[taker.id] ?: 6.5f) + 0.95f).coerceAtMost(10.0f)
                    newEvents.add(
                        MatchEvent(
                            minute = nextMin, type = MatchEventType.PENALTY_SCORED, isHome = isHomePen,
                            playerName = taker.name,
                            textAr = "ركلة جزاء ناجحة! ${taker.name} يضعها بثقة في الشباك!",
                            textEn = "PENALTY SCORED! ${taker.name} sends the keeper the wrong way!",
                            isHighlight = true
                        )
                    )
                } else {
                    if (isHomePen) { hShots++; hXg += 0.76f } else { aShots++; aXg += 0.76f }
                    updatedRatings[taker.id] = ((updatedRatings[taker.id] ?: 6.5f) - 0.65f).coerceAtLeast(4.2f)
                    newEvents.add(
                        MatchEvent(
                            minute = nextMin, type = MatchEventType.PENALTY_MISSED, isHome = isHomePen,
                            playerName = taker.name,
                            textAr = "ضاعت ركلة الجزاء! ${taker.name} يهدر فرصة ذهبية!",
                            textEn = "PENALTY MISSED! ${taker.name} fails from the spot!",
                            isHighlight = true
                        )
                    )
                }
            }
        } else if (actionRoll == 98) {
            val tacklingCardMult = when (userTactics.tackling) {
                TacklingAggression.CAUTIOUS -> 3
                TacklingAggression.NORMAL -> 5
                TacklingAggression.AGGRESSIVE -> 7
                TacklingAggression.RECKLESS -> 10
            }
            val isHomeCard = rng.nextBoolean()
            val isUserCard = isHomeCard == state.isUserHome
            val cardChance = state.referee.strictness * (if (isUserCard) tacklingCardMult else 5)
            if (rng.nextInt(100) < cardChance) {
                if (isHomeCard) hFouls++ else aFouls++
                val culprit = (if (isHomeCard) homeStarters else awayStarters).filter { it.position != Position.GK }.randomOrNull(rng)
                if (culprit != null) {
                    val hadYellow = newEvents.any { it.type == MatchEventType.YELLOW_CARD && it.playerName == culprit.name }
                    val recklessExtra = if (isUserCard && userTactics.tackling == TacklingAggression.RECKLESS) 7 else if (isUserCard && userTactics.tackling == TacklingAggression.AGGRESSIVE) 3 else 0
                    val directRed = rng.nextInt(100) < (2 + state.referee.strictness / 3 + recklessExtra)
                    val isRed = hadYellow || directRed
                    val type = if (isRed) MatchEventType.VAR_RED_UPGRADE else MatchEventType.YELLOW_CARD
                    if (isRed) varBannerTimer = 2
                    updatedRatings[culprit.id] = ((updatedRatings[culprit.id] ?: 6.5f) - if (isRed) 1.5f else 0.4f).coerceAtLeast(3.2f)
                val textAr = when {
                    hadYellow -> "بطاقة صفراء ثانية! طرد ${culprit.name} بالحمراء ويلعب فريقه ناقصاً!"
                    directRed -> "الحكم يرجع للـVAR ويطرد ${culprit.name} بالبطاقة الحمراء المباشرة!"
                    else -> "بطاقة صفراء على ${culprit.name} بسبب تدخل قوي."
                }
                val textEn = when {
                    hadYellow -> "SECOND YELLOW -> RED CARD! ${culprit.name} is sent off!"
                    directRed -> "VAR RED CARD! ${culprit.name} is sent off directly!"
                    else -> "Yellow card shown to ${culprit.name}."
                }
                if (isRed) {
                    commAr = "طرد مباشر! ${culprit.name} يغادر الملعب والفريق يكمل بـ10 لاعبين!"
                    commEn = "RED CARD! ${culprit.name} leaves the pitch—down to 10 men!"
                }
                newEvents.add(
                    MatchEvent(
                        minute = nextMin, type = type, isHome = isHomeCard,
                        playerName = culprit.name,
                        textAr = textAr,
                        textEn = textEn,
                        isHighlight = isRed
                    )
                )
                }
            }
        } else if (rng.nextInt(100) < 12) {
            if (rng.nextFloat() < 0.5f) hFouls++ else aFouls++
        }

        val reachedHalfTime = nextMin == 45
        if (!flashResolved && flashPromptEn == null && nextMin in 66..74 && kotlin.math.abs(hScore - aScore) <= 1) {
            val userGoalsNow = if (state.isUserHome) hScore else aScore
            val oppGoalsNow = if (state.isUserHome) aScore else hScore
            if (userGoalsNow < oppGoalsNow) {
                flashPromptAr = "⚡ لحظة حاسمة ($nextMin'): الخصم متقدم! ما هو قرارك على الخط؟"
                flashPromptEn = "⚡ CRITICAL MOMENT ($nextMin'): Trailing by 1! Your touchline call?"
            } else if (userGoalsNow == oppGoalsNow) {
                flashPromptAr = "🔥 لحظة حاسمة ($nextMin'): التعادل مستمر والمباراة على صفيح ساخن!"
                flashPromptEn = "🔥 CRITICAL MOMENT ($nextMin'): Deadlocked! Seize the momentum?"
            } else {
                flashPromptAr = "🛡️ لحظة حاسمة ($nextMin'): تتقدم بفارق هدف والخصم يضغط بكل خطوطه!"
                flashPromptEn = "🛡️ CRITICAL MOMENT ($nextMin'): Defending a 1-goal lead under siege!"
            }
        }
        val clockEnded = nextMin >= (90 + state.addedTimeMinutes)
        var penaltySummary = state.penaltyShootoutSummary
        var enterShootout = false
        var finished = clockEnded
        if (clockEnded && (state.isFinal || state.isKnockout) && hScore == aScore) {
            if (interactiveShootoutOnDraw) {
                enterShootout = true
                finished = false
                commAr = "انتهى الوقت بالتعادل! ننتقل الآن لركلات الترجيح الحاسمة!"
                commEn = "All square at full time! It's going to a dramatic PENALTY SHOOTOUT!"
            } else {
                val hPen = rng.nextInt(3, 6)
                val aPen = if (hPen == 5) rng.nextInt(3, 5) else rng.nextInt(hPen + 1, 6)
                if (hPen > aPen) hScore++ else aScore++
                penaltySummary = "Penalties: $hPen - $aPen"
            }
        }

        val allOnPitch = homeStarters + awayStarters
        val motm = if (finished) {
            allOnPitch.maxByOrNull { updatedRatings[it.id] ?: 6.5f }?.name ?: "MVP"
        } else state.manOfTheMatch
        val worstPlayer = if (finished) {
            allOnPitch.minByOrNull { updatedRatings[it.id] ?: 6.5f }?.name ?: ""
        } else state.worstPlayerOfMatch

        val analysisAr = if (finished) buildPostMatchAnalysisAr(hScore, aScore, state.isUserHome, state.weather, (homeShare * 100).toInt()) else ""
        val analysisEn = if (finished) buildPostMatchAnalysisEn(hScore, aScore, state.isUserHome, state.weather, (homeShare * 100).toInt()) else ""

        val nowSentOff = newEvents
            .filter { it.type == MatchEventType.RED_CARD || it.type == MatchEventType.VAR_RED_UPGRADE }
            .map { it.playerName }
            .toSet()
        val updatedDots = buildDots(
            homePlayers = homeStarters.filter { it.name !in nowSentOff },
            awayPlayers = awayStarters.filter { it.name !in nowSentOff },
            homeFormation = if (state.isUserHome) userTactics.formation else Formation.F_4_3_3,
            awayFormation = if (!state.isUserHome) userTactics.formation else Formation.F_4_2_3_1,
            ballX = newBallX,
            ballY = newBallY,
            staminaMap = updatedStamina,
            rng = rng
        )

        return state.copy(
            homeScore = hScore,
            awayScore = aScore,
            minute = nextMin,
            isHalfTime = reachedHalfTime,
            isFinished = finished,
            isPenaltyShootout = enterShootout,
            homePossession = (homeShare * 100).toInt(),
            homeShots = hShots,
            awayShots = aShots,
            homeShotsOnTarget = hSot,
            awayShotsOnTarget = aSot,
            homeXg = hXg,
            awayXg = aXg,
            homePasses = hPasses,
            awayPasses = aPasses,
            homeTackles = hTackles,
            awayTackles = aTackles,
            homeCorners = hCorners,
            awayCorners = aCorners,
            homeFouls = hFouls,
            awayFouls = aFouls,
            prevBallX = state.ballX,
            prevBallY = state.ballY,
            ballX = newBallX,
            ballY = newBallY,
            dots = updatedDots,
            events = newEvents,
            shotPoints = newShotsPts,
            heatPoints = newHeatPts,
            momentumHistory = newMomentum,
            playerRatings = updatedRatings,
            playerStamina = updatedStamina,
            activeShout = activeShout,
            lastGoalBannerTimer = goalBannerTimer,
            lastVarBannerTimer = varBannerTimer,
            lastGoalScorerId = goalScorerId,
            lastGoalScorerName = goalScorerName,
            lastGoalAssistName = goalAssistName,
            lastGoalMinute = goalMinute,
            lastGoalIsHome = goalIsHome,
            flashDecisionPromptAr = flashPromptAr,
            flashDecisionPromptEn = flashPromptEn,
            flashDecisionResolved = flashResolved,
            manOfTheMatch = motm,
            worstPlayerOfMatch = worstPlayer,
            crowdNoise = crowd,
            penaltyShootoutSummary = penaltySummary,
            postMatchAnalysisAr = analysisAr,
            postMatchAnalysisEn = analysisEn,
            commentaryLineAr = commAr,
            commentaryLineEn = commEn
        )
    }

    fun takePenaltyKick(
        state: LiveMatchState,
        corner: String, // LEFT, CENTER, RIGHT
        shooterName: String,
        shooterStat: Int,
        oppGkStat: Int,
        rng: Random = Random(System.currentTimeMillis())
    ): LiveMatchState {
        if (!state.isPenaltyShootout) return state
        val keeperGuess = listOf("LEFT", "CENTER", "RIGHT").random(rng)
        val userBonus = (shooterStat - oppGkStat) * 0.6f
        val baseChance = if (corner == keeperGuess) 52f + userBonus else 86f + userBonus
        val userScored = rng.nextInt(100) < baseChance.toInt().coerceIn(35, 95)

        val aiScored = rng.nextInt(100) < 75

        val newHomeHist = if (state.isUserHome) state.penHomeHistory + userScored else state.penHomeHistory + aiScored
        val newAwayHist = if (!state.isUserHome) state.penAwayHistory + userScored else state.penAwayHistory + aiScored

        val hGoals = newHomeHist.count { it }
        val aGoals = newAwayHist.count { it }
        val roundsPlayed = newHomeHist.size
        val remaining = max(0, 5 - roundsPlayed)

        val decided = when {
            roundsPlayed < 5 -> (hGoals - aGoals > remaining) || (aGoals - hGoals > remaining)
            else -> hGoals != aGoals
        }

        val eventTextAr = if (userScored) "🎯 ركلة الترجيح #${roundsPlayed}: $shooterName يسجلها بنجاح في زاوية $corner!" else "❌ ضاعت ركلة #${roundsPlayed}: الحارس يتصدى لتسديدة $shooterName!"
        val eventTextEn = if (userScored) "🎯 Shootout #${roundsPlayed}: $shooterName buries it into the $corner!" else "❌ Shootout #${roundsPlayed}: $shooterName's kick is SAVED!"

        var finalHome = state.homeScore
        var finalAway = state.awayScore
        var summary = state.penaltyShootoutSummary
        if (decided) {
            if (hGoals > aGoals) finalHome++ else finalAway++
            summary = "Penalties: $hGoals - $aGoals"
        }

        return state.copy(
            homeScore = finalHome,
            awayScore = finalAway,
            isPenaltyShootout = !decided,
            isFinished = decided,
            penRound = roundsPlayed + 1,
            penHomeHistory = newHomeHist,
            penAwayHistory = newAwayHist,
            penaltyShootoutSummary = summary,
            manOfTheMatch = if (decided && state.manOfTheMatch.isBlank()) shooterName else state.manOfTheMatch,
            postMatchAnalysisAr = if (decided) "حُسمت الملحمة بركلات الترجيح ($hGoals - $aGoals) بعد تعادل مثير!" else state.postMatchAnalysisAr,
            postMatchAnalysisEn = if (decided) "Settled via dramatic penalty shootout ($hGoals - $aGoals)!" else state.postMatchAnalysisEn,
            commentaryLineAr = eventTextAr,
            commentaryLineEn = eventTextEn,
            events = state.events + MatchEvent(
                minute = state.minute,
                type = if (userScored) MatchEventType.PENALTY_SCORED else MatchEventType.PENALTY_MISSED,
                isHome = state.isUserHome,
                playerName = shooterName,
                textAr = eventTextAr,
                textEn = eventTextEn,
                isHighlight = true
            )
        )
    }

    fun simulateInstantMatch(
        fixture: Fixture,
        homeClub: Club,
        awayClub: Club,
        homeSquad: List<Player>,
        awaySquad: List<Player>,
        userClubId: String,
        userTactics: TacticalPlan,
        managerSkills: ManagerSkills,
        climate: ClimateProfile,
        ballType: MatchBallType
    ): LiveMatchState {
        var state = createInitialLiveMatch(fixture, homeClub, awayClub, homeSquad, awaySquad, userClubId, userTactics, climate, ballType)
        while (!state.isFinished) {
            if (state.isHalfTime) state = state.copy(isHalfTime = false)
            state = stepMatchMinute(state, homeClub, awayClub, homeSquad, awaySquad, userTactics, managerSkills, 1.0f)
        }
        return state
    }

    fun quickSimAiFixture(homeClub: Club, awayClub: Club, rng: Random): Pair<Int, Int> {
        val diff = (homeClub.reputation - awayClub.reputation) + 3
        val homeExp = (1.38 + diff * 0.022).coerceIn(0.45, 2.70)
        val awayExp = (1.08 - diff * 0.018).coerceIn(0.35, 2.35)
        return poissonGoals(homeExp, rng) to poissonGoals(awayExp, rng)
    }

    private fun poissonGoals(lambda: Double, rng: Random): Int {
        val l = kotlin.math.exp(-lambda)
        var k = 0
        var p = 1.0
        do {
            k++
            p *= rng.nextDouble()
        } while (p > l && k < 6)
        return max(0, k - 1)
    }

    private fun pickStarters(squad: List<Player>, tactics: TacticalPlan): List<Player> {
        val map = squad.associateBy { it.id }
        val chosen = tactics.starterIds.mapNotNull { map[it] }.filter { it.injuryWeeksLeft == 0 && it.suspensionMatches == 0 }.toMutableList()
        if (chosen.size < 11) {
            val existing = chosen.map { it.id }.toSet()
            val fillers = squad.filter { it.id !in existing && it.youthTier == YouthTier.FIRST_TEAM && it.injuryWeeksLeft == 0 && it.suspensionMatches == 0 }
                .sortedByDescending { it.overall }
            chosen.addAll(fillers.take(11 - chosen.size))
        }
        return chosen.take(11)
    }

    private fun avgPower(players: List<Player>, staminaMap: Map<String, Int>): Double {
        if (players.isEmpty()) return 48.0
        return players.map {
            val fit = staminaMap[it.id] ?: it.fitness
            it.overall * (0.70 + 0.30 * (fit / 100.0)) + (it.morale - 75) * 0.08 + (it.sharpness - 75) * 0.05
        }.average()
    }

    private fun buildDots(
        homePlayers: List<Player>,
        awayPlayers: List<Player>,
        homeFormation: Formation,
        awayFormation: Formation,
        ballX: Float,
        ballY: Float,
        staminaMap: Map<String, Int>,
        rng: Random
    ): List<PitchDot> {
        val dots = mutableListOf<PitchDot>()
        homePlayers.take(11).forEachIndexed { idx, p ->
            val coord = homeFormation.coords.getOrElse(idx) { 0.3f to 0.5f }
            val baseX = 1f - coord.second
            val baseY = coord.first
            val shiftX = (ballX - 0.5f) * 0.17f + (rng.nextFloat() - 0.5f) * 0.035f
            val shiftY = (ballY - 0.5f) * 0.11f + (rng.nextFloat() - 0.5f) * 0.035f
            val stam = (staminaMap[p.id] ?: p.fitness) / 100f
            dots.add(PitchDot(p.id, p.name, p.jerseyNumber, true, (baseX + shiftX).coerceIn(0.04f, 0.92f), (baseY + shiftY).coerceIn(0.08f, 0.92f), stam))
        }
        awayPlayers.take(11).forEachIndexed { idx, p ->
            val coord = awayFormation.coords.getOrElse(idx) { 0.7f to 0.5f }
            val baseX = coord.second
            val baseY = 1f - coord.first
            val shiftX = (ballX - 0.5f) * 0.17f + (rng.nextFloat() - 0.5f) * 0.035f
            val shiftY = (ballY - 0.5f) * 0.11f + (rng.nextFloat() - 0.5f) * 0.035f
            val stam = (staminaMap[p.id] ?: p.fitness) / 100f
            dots.add(PitchDot(p.id, p.name, p.jerseyNumber, false, (baseX + shiftX).coerceIn(0.08f, 0.96f), (baseY + shiftY).coerceIn(0.08f, 0.92f), stam))
        }
        return dots
    }

    private fun buildPostMatchAnalysisAr(h: Int, a: Int, userHome: Boolean, weather: WeatherType, poss: Int): String {
        val userWon = if (userHome) h > a else a > h
        val userPoss = if (userHome) poss else 100 - poss
        return when {
            userWon && userPoss >= 55 -> "سيطرة تكتيكية رائعة واستحواذ ($userPoss%) أرهق دفاع الخصم وأثمر عن فوز مستحق."
            userWon -> "انتصار ذكي بالمرتدات السريعة واستغلال أنصاف الفرص رغم تفوق الخصم في الاستحواذ."
            h == a -> "تعادل متكافئ؛ الخطوط كانت متقاربة لكننا نحتاج حسم أكبر أمام المرمى في الثلث الأخير."
            else -> "خسارة صعبة؛ المساحات خلف الأظهرة وتأثير طقس (${weather.labelAr}) استغلها الخصم. راجع الضغط الدفاعي."
        }
    }

    private fun buildPostMatchAnalysisEn(h: Int, a: Int, userHome: Boolean, weather: WeatherType, poss: Int): String {
        val userWon = if (userHome) h > a else a > h
        val userPoss = if (userHome) poss else 100 - poss
        return when {
            userWon && userPoss >= 55 -> "Dominant tactical display! $userPoss% possession stretched their backline and created high-xG chances."
            userWon -> "Clinical counter-attacking win! Absorbed pressure cleanly and punished transitions."
            h == a -> "Tightly contested draw. Midfield balance was solid, but sharper final-third finishing is needed."
            else -> "Tough defeat. Opposition exploited gaps on the flanks amid ${weather.labelEn} conditions—consider adjusting pressing height."
        }
    }
}
