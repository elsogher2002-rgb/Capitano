package com.example.viewmodel

import com.example.data.model.*
import com.example.engine.MatchEngine
import kotlin.random.Random

data class HistoricScenario(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val homeClubId: String,
    val awayClubId: String,
    val startMinute: Int,
    val homeScore: Int,
    val awayScore: Int,
    val stadium: String
)

object TournamentActions {

    val historicScenarios = listOf(
        HistoricScenario(
            "hist_wc22", "نهائي كأس العالم 2022: الأرجنتين × فرنسا", "2022 World Cup Final: Argentina vs France",
            "es_fcb", "fr_psg", 0, 0, 0, "Lusail Iconic Stadium"
        ),
        HistoricScenario(
            "hist_cairo20", "نهائي القرن 2020: الأهلي × الزمالك", "2020 CAF Final: Al Ahly vs Zamalek",
            "eg_ahly", "eg_zamalek", 0, 0, 0, "Cairo International Stadium"
        ),
        HistoricScenario(
            "hist_cl_classico", "كلاسيكو أوروبا: ريال مدريد × برشلونة", "El Clásico Champions Final: Real Madrid vs Barcelona",
            "es_rma", "es_fcb", 0, 0, 0, "Wembley Stadium"
        )
    )

    fun currentStageFor(state: CareerSaveState, cupType: String): String {
        val raw = when (cupType) {
            "DOMESTIC_CUP" -> state.domesticCupStage
            "CONTINENTAL" -> state.continentalCupStage
            "CLUB_WC" -> state.clubWorldCupStage
            "WORLD_CUP" -> state.worldCupStage
            else -> "Final"
        }
        return when (raw) {
            "Quarter-Final", "Semi-Final", "Final" -> raw
            else -> "Quarter-Final"
        }
    }

    fun stageLabelAr(stage: String): String = when (stage) {
        "Quarter-Final" -> "ربع النهائي"
        "Semi-Final" -> "نصف النهائي"
        else -> "النهائي الكبير"
    }

    private fun updateStage(state: CareerSaveState, cupType: String, nextStage: String): CareerSaveState = when (cupType) {
        "DOMESTIC_CUP" -> state.copy(domesticCupStage = nextStage)
        "CONTINENTAL" -> state.copy(continentalCupStage = nextStage)
        "CLUB_WC" -> state.copy(clubWorldCupStage = nextStage)
        "WORLD_CUP" -> state.copy(worldCupStage = nextStage)
        else -> state
    }

    fun createCupFixtureForUser(state: CareerSaveState, cupType: String): Fixture? {
        val userClub = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return null
        val rng = Random(state.currentWeek * 31 + cupType.hashCode() + state.seasonNumber * 7)
        val stage = currentStageFor(state, cupType)
        val pool = when (cupType) {
            "DOMESTIC_CUP" -> state.clubs.filter { it.country == userClub.country && it.id != userClub.id }
            "CONTINENTAL" -> state.clubs.filter { it.continent == userClub.continent && it.reputation >= 65 && it.id != userClub.id }
            "CLUB_WC" -> state.clubs.filter { it.reputation >= 75 && it.id != userClub.id }
            "WORLD_CUP" -> state.clubs.filter { it.reputation >= 78 && it.id != userClub.id }
            else -> state.clubs.filter { it.id != userClub.id }
        }.ifEmpty { state.clubs.filter { it.id != userClub.id } }

        val rankedPool = pool.sortedByDescending { it.reputation }
        val opp = when (stage) {
            "Final" -> rankedPool.take(4).randomOrNull(rng)
            "Semi-Final" -> rankedPool.take(8).randomOrNull(rng)
            else -> pool.randomOrNull(rng)
        } ?: state.clubs.firstOrNull { it.id != userClub.id } ?: return null

        val stageAr = stageLabelAr(stage)
        val (nameAr, nameEn) = when (cupType) {
            "DOMESTIC_CUP" -> "الكأس المحلي • $stageAr" to "Domestic Cup • $stage"
            "CONTINENTAL" -> "دوري الأبطال القاري • $stageAr" to "Champions League • $stage"
            "CLUB_WC" -> "كأس العالم للأندية • $stageAr" to "FIFA Club World Cup • $stage"
            "WORLD_CUP" -> "كأس العالم للمنتخبات • $stageAr" to "FIFA World Cup • $stage"
            else -> "دوري أبطال الشباب" to "Youth Champions Cup"
        }

        return Fixture(
            id = "cup_${cupType}_${state.seasonNumber}_${state.currentWeek}_${rng.nextInt(999)}",
            competitionId = cupType,
            competitionNameAr = nameAr,
            competitionNameEn = nameEn,
            roundLabel = stage,
            matchday = state.currentWeek,
            homeClubId = userClub.id,
            awayClubId = opp.id,
            isDerby = false,
            isKnockout = true,
            isFinal = stage == "Final",
            isNationalMatch = cupType == "WORLD_CUP",
            isYouthMatch = cupType == "YOUTH_CUP",
            stadiumName = if (stage == "Final" && (cupType == "CLUB_WC" || cupType == "WORLD_CUP")) {
                "MetLife / Lusail Arena"
            } else {
                userClub.stadiumName
            }
        )
    }

    fun applyCupWinBonus(state: CareerSaveState, cupType: String, won: Boolean): CareerSaveState {
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return state
        val stage = currentStageFor(state, cupType)
        val (prize, repBoost, trophyAr, trophyEn) = when (cupType) {
            "DOMESTIC_CUP" -> listOf(1_200_000L, 180, "الكأس المحلي", "Domestic Cup")
            "CONTINENTAL" -> listOf(6_500_000L, 520, "دوري الأبطال القاري", "Continental Champions League")
            "CLUB_WC" -> listOf(12_000_000L, 750, "كأس العالم للأندية", "FIFA Club World Cup")
            "WORLD_CUP" -> listOf(15_000_000L, 1200, "كأس العالم", "FIFA World Cup")
            else -> listOf(250_000L, 80, "كأس الشباب", "Youth Champions Cup")
        }
        val prizeL = prize as Long
        val repI = repBoost as Int
        val tAr = trophyAr as String
        val tEn = trophyEn as String

        if (!won) {
            val resetState = updateStage(state, cupType, "Quarter-Final")
            return resetState.copy(
                news = listOf(
                    NewsArticle(
                        id = "cup_out_${cupType}_${state.currentWeek}",
                        week = state.currentWeek,
                        season = state.seasonNumber,
                        headlineAr = "وداع $tAr من ${stageLabelAr(stage)}",
                        headlineEn = "${club.nameEn} Eliminated in $tEn $stage",
                        bodyAr = "انتهى مشوار ${club.nameAr} بعد الخسارة في دور ${stageLabelAr(stage)}.",
                        bodyEn = "${club.nameEn}'s cup run ended in the $stage.",
                        category = "CUP"
                    )
                ) + resetState.news.take(39)
            )
        }

        if (stage != "Final") {
            val nextStage = if (stage == "Quarter-Final") "Semi-Final" else "Final"
            val stageCash = if (stage == "Quarter-Final") (prizeL * 0.20).toLong() else (prizeL * 0.35).toLong()
            val stageRep = if (stage == "Quarter-Final") 35 else 65
            val advanced = updateStage(state, cupType, nextStage)
            return advanced.copy(
                manager = advanced.manager.copy(
                    reputation = (advanced.manager.reputation + stageRep).coerceAtMost(10000)
                ),
                clubs = advanced.clubs.map { c ->
                    if (c.id == club.id) c.copy(
                        cashBalance = c.cashBalance + stageCash,
                        transferBudget = c.transferBudget + stageCash / 3,
                        fanHappiness = (c.fanHappiness + 4).coerceAtMost(100)
                    ) else c
                },
                news = listOf(
                    NewsArticle(
                        id = "cup_adv_${cupType}_${state.currentWeek}",
                        week = state.currentWeek,
                        season = state.seasonNumber,
                        headlineAr = "🔥 ${club.nameAr} يتأهل إلى ${stageLabelAr(nextStage)} في $tAr!",
                        headlineEn = "🔥 ${club.nameEn} Reach $tEn $nextStage!",
                        bodyAr = "فوز مثير يمنح النادي مكافأة تأهل ويرفع حماس الجماهير.",
                        bodyEn = "Victory books a $nextStage clash and earns a knockout round bonus!",
                        category = "CUP"
                    )
                ) + advanced.news.take(39)
            )
        }

        val ach = state.achievements.map { a ->
            when {
                a.id == "ach_5" && cupType == "CONTINENTAL" -> a.copy(unlocked = true, unlockedSeason = state.seasonNumber)
                a.id == "ach_6" && cupType == "WORLD_CUP" -> a.copy(unlocked = true, unlockedSeason = state.seasonNumber)
                else -> a
            }
        }

        val resetNext = updateStage(state, cupType, "Quarter-Final")
        val afterTrophy = resetNext.copy(
            manager = resetNext.manager.copy(
                reputation = (resetNext.manager.reputation + repI).coerceAtMost(10000),
                stats = resetNext.manager.stats.copy(
                    trophies = resetNext.manager.stats.trophies + 1,
                    worldCupsWon = resetNext.manager.stats.worldCupsWon + if (cupType == "WORLD_CUP") 1 else 0,
                    continentalCupsWon = resetNext.manager.stats.continentalCupsWon + if (cupType == "CONTINENTAL") 1 else 0
                )
            ),
            clubs = resetNext.clubs.map { c ->
                if (c.id == club.id) {
                    c.copy(
                        cashBalance = c.cashBalance + prizeL,
                        transferBudget = c.transferBudget + prizeL / 2,
                        museumTrophies = c.museumTrophies + TrophyRecord(tAr, tEn, resetNext.seasonNumber, cupType),
                        stadiumStatues = if (cupType == "WORLD_CUP") (c.stadiumStatues + resetNext.manager.name).distinct() else c.stadiumStatues
                    )
                } else c
            },
            achievements = ach,
            documentaryMoments = resetNext.documentaryMoments + DocumentaryMoment(
                season = resetNext.seasonNumber,
                titleAr = "التتويج بـ$tAr!",
                titleEn = "Champions of $tEn!",
                detailAr = "ليلة تاريخية لن تُنسى مع ${club.nameAr}.",
                detailEn = "Historic trophy night with ${club.nameEn}."
            )
        )
        return com.example.engine.CareerEngine.evaluateJobOffers(
            state = afterTrophy,
            trigger = com.example.engine.CareerEngine.JobOfferTrigger.TROPHY_WON
        )
    }

    fun draftStarIntoClub(state: CareerSaveState, playerId: String): CareerSaveState {
        val clubId = state.activeClubId.ifBlank { return state }
        return state.copy(
            players = state.players.map { p ->
                if (p.id == playerId) p.copy(clubId = clubId, youthTier = YouthTier.FIRST_TEAM, morale = 95, isLegendCard = p.isLegendCard) else p
            }
        )
    }

    fun buildOpponentScoutingReport(state: CareerSaveState, oppClub: Club?): Pair<String, String> {
        if (oppClub == null) return "لا توجد بيانات خصم" to "No opponent selected"
        val oppPlayers = state.players.filter { it.clubId == oppClub.id && it.youthTier == YouthTier.FIRST_TEAM }
        val danger = oppPlayers.maxByOrNull { it.shooting + it.pace }
        val styleAr = oppClub.aiManagerStyle.labelAr
        val styleEn = oppClub.aiManagerStyle.labelEn
        val ar = "مدرب الخصم (${oppClub.aiManagerName}) يعتمد أسلوب ($styleAr). أخطر لاعب: ${danger?.name ?: "المهاجم"} (${danger?.overall ?: 70}). نقطة الضعف: المساحات خلف الأظهرة عند الضغط العالي."
        val en = "Opponent coach (${oppClub.aiManagerName}) favors $styleEn. Key threat: ${danger?.name ?: "Striker"} (${danger?.overall ?: 70}). Weakness: Vulnerable to fast switches behind fullbacks."
        return ar to en
    }
}
