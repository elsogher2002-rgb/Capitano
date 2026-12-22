package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.engine.CareerEngine
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.SponsorAdHelper
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.TournamentActions

@Composable
fun DashboardScreen(
    lang: AppLanguage,
    career: CareerSaveState,
    nextFixture: Fixture?,
    vm: GameViewModel,
    onNavigateToMatch: () -> Unit,
    onNavigateToJobs: () -> Unit,
    onNavigateToMarket: () -> Unit = {},
    onNavigateToExtras: () -> Unit,
    onNavigateToTactics: () -> Unit = {},
    onNavigateToSquadList: () -> Unit = {},
    onNavigateToTraining: () -> Unit = {},
    onNavigateToWorld: () -> Unit = {}
) {
    val activeClub = career.clubs.firstOrNull { it.id == career.activeClubId }
    val activeLeague = activeClub?.let { c -> career.leagues.firstOrNull { it.id == c.leagueId } }
    val manager = career.manager

    var showManagerSheet by remember { mutableStateOf(false) }
    var showInboxSheet by remember { mutableStateOf(false) }
    var showFriendlyDialog by remember { mutableStateOf(false) }
    var showPressDialog by remember { mutableStateOf(false) }
    var showAnalystDialog by remember { mutableStateOf(false) }
    var inspectStarPlayer by remember { mutableStateOf<Player?>(null) }
    val dashContext = LocalContext.current

    val homeClubNext = nextFixture?.let { f -> career.clubs.firstOrNull { it.id == f.homeClubId } }
    val awayClubNext = nextFixture?.let { f -> career.clubs.firstOrNull { it.id == f.awayClubId } }
    val oppClubNext = if (homeClubNext?.id == activeClub?.id) awayClubNext else homeClubNext
    val expiringPlayers = remember(career.players, activeClub?.id) {
        if (activeClub == null) emptyList()
        else career.players.filter {
            it.clubId == activeClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired && it.contractYearsLeft <= 1
        }.sortedByDescending { it.overall }.take(4)
    }

    if (inspectStarPlayer != null) {
        PlayerProfileDialog(
            lang = lang,
            player = inspectStarPlayer!!,
            career = career,
            vm = vm,
            onDismiss = { inspectStarPlayer = null }
        )
    }

    if (showManagerSheet) {
        ManagerProfileDialog(lang = lang, career = career, vm = vm, onDismiss = { showManagerSheet = false })
    }
    if (showInboxSheet) {
        InboxDialog(lang = lang, career = career, vm = vm, onDismiss = { showInboxSheet = false })
    }
    if (showPressDialog) {
        PressConferenceDialog(
            lang = lang,
            career = career,
            oppClub = oppClubNext,
            onAnswer = { tone ->
                vm.answerPressConference(tone, oppClubNext?.id)
                showPressDialog = false
            },
            onDismiss = { showPressDialog = false }
        )
    }
    if (showAnalystDialog && activeClub != null && oppClubNext != null && nextFixture != null) {
        DataAnalystDialog(
            lang = lang,
            career = career,
            activeClub = activeClub,
            oppClub = oppClubNext,
            fixture = nextFixture,
            onApplyCounterTactic = { counterPlan ->
                vm.updateTactics(counterPlan)
                vm.notify(
                    L10n.text(
                        lang,
                        "تم تطبيق التكتيك المضاد (${counterPlan.formation.code} • ${counterPlan.gamePlan.labelAr})",
                        "Applied counter-tactic (${counterPlan.formation.code} • ${counterPlan.gamePlan.labelEn})"
                    )
                )
                showAnalystDialog = false
            },
            onDismiss = { showAnalystDialog = false }
        )
    }
    if (showFriendlyDialog && activeClub != null) {
        FriendlyPickerDialog(
            lang = lang,
            clubs = career.clubs.filter { it.id != activeClub.id }.take(20),
            onPick = { oppId ->
                showFriendlyDialog = false
                vm.startLiveMatch(isFriendly = true, friendlyOpponentId = oppId)
                onNavigateToMatch()
            },
            onDismiss = { showFriendlyDialog = false }
        )
    }

    // Capitano Command Header + 2-Column Landscape Dashboard
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CapitanoScreenHeader(
            lang = lang,
            sectionTitle = if (activeClub != null) {
                if (lang == AppLanguage.ARABIC) activeClub.nameAr else activeClub.nameEn
            } else {
                L10n.text(lang, "مقر المدرب", "Manager Hub")
            },
            activeClub = activeClub,
            seasonNumber = career.seasonNumber,
            currentWeek = career.currentWeek
        )
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        // Left Column (56%): Manager Strip + Next Match Spotlight + Opponent Scouting + Cups Quick Launch
        LazyColumn(
            modifier = Modifier.weight(1.25f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (career.isSacked || activeClub == null) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CrimsonDim),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, CrimsonRed)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(L10n.text(lang, "أنت حالياً بدون نادٍ (مقال/مستقيل)", "Currently Unemployed"), style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Button(onClick = onNavigateToJobs, modifier = Modifier.fillMaxWidth()) {
                                Text(L10n.text(lang, "تصفح عروض الأندية والمنتخبات", "Open Jobs Hub"))
                            }
                        }
                    }
                }
            }

            item {
                val userRow = activeLeague?.standings?.firstOrNull { it.clubId == activeClub?.id }
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCard),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, if (manager.skillPoints > 0) ChampionshipGold.copy(alpha = 0.7f) else PitchBorder),
                    modifier = Modifier.fillMaxWidth().clickable { showManagerSheet = true }
                ) {
                    Column {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            ManagerAvatarPortrait(appearance = manager.appearance, size = 50.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(manager.name, style = MaterialTheme.typography.titleMedium, color = ChalkWhite, fontWeight = FontWeight.Bold)
                                    if (manager.skillPoints > 0) {
                                        Surface(color = ChampionshipGold, shape = RoundedCornerShape(6.dp)) {
                                            Text(
                                                "+${manager.skillPoints}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.Black,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    "${if (lang == AppLanguage.ARABIC) manager.license.labelAr else manager.license.labelEn} • OVR ${manager.rating}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChampionshipGold
                                )
                                if (userRow != null && userRow.form.isNotEmpty()) {
                                    FormStrip(userRow.form)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${manager.reputation}", style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily), color = EmeraldFloodlight)
                                Text(L10n.text(lang, "السمعة", "Rep"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                            }
                        }
                        if (activeClub != null) {
                            val rank = activeLeague?.standings?.indexOfFirst { it.clubId == activeClub.id }?.takeIf { it >= 0 }?.plus(1)
                            Surface(
                                color = PitchObsidian.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        L10n.text(
                                            lang,
                                            "هدف الإدارة: ${activeClub.boardExpectationAr}${rank?.let { " • #$it" } ?: ""}",
                                            "Board Goal: ${activeClub.boardExpectationEn}${rank?.let { " • #$it" } ?: ""}"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChalkWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        L10n.text(
                                            lang,
                                            "الإدارة ${activeClub.boardSatisfaction}% • الجماهير ${activeClub.fanHappiness}%",
                                            "Board ${activeClub.boardSatisfaction}% • Fans ${activeClub.fanHappiness}%"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (activeClub.boardSatisfaction >= 65) EmeraldFloodlight else ChampionshipGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (activeClub != null) {
                item {
                    val homeClub = homeClubNext
                    val awayClub = awayClubNext
                    val oppClub = oppClubNext

                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, if (nextFixture?.isDerby == true) ChampionshipGold else EmeraldFloodlight.copy(alpha = 0.65f))
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF1A4684), PitchCard, Color(0xFF0E3D2E))
                                    )
                                )
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = ChampionshipGold,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        if (nextFixture != null) (if (lang == AppLanguage.ARABIC) nextFixture.competitionNameAr else nextFixture.competitionNameEn)
                                        else L10n.text(lang, "نهاية الموسم", "End of Season"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF1F1600),
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (nextFixture?.isDerby == true) {
                                        Surface(color = CrimsonDim, shape = RoundedCornerShape(6.dp)) {
                                            Text("DERBY", style = MaterialTheme.typography.labelSmall, color = CrimsonRed, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                    }
                                    val rivalryScore = oppClub?.let { career.managerRelationships[it.id] ?: 0 } ?: 0
                                    if (rivalryScore <= -10) {
                                        Surface(color = CrimsonDim, shape = RoundedCornerShape(6.dp), border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.6f))) {
                                            Text(
                                                L10n.text(lang, "منافسة شرسة", "RIVALRY"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    if (career.pressConferenceWeekCompleted < career.currentWeek && nextFixture != null) {
                                        FilledTonalButton(
                                            onClick = { showPressDialog = true },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.minimumInteractiveComponentSize().height(34.dp).testTag("press_conference_btn")
                                        ) {
                                            Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(L10n.text(lang, "مؤتمر", "Press"), style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }

                            if (homeClub != null && awayClub != null) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        ClubKitBadge(homeClub.primaryColorHex, homeClub.secondaryColorHex, homeClub.kitPattern, homeClub.shortName, size = 46.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(if (lang == AppLanguage.ARABIC) homeClub.nameAr else homeClub.nameEn, style = MaterialTheme.typography.titleMedium, color = ChalkWhite, fontWeight = FontWeight.Bold, maxLines = 1)
                                            Text("${homeClub.reputation}", style = MaterialTheme.typography.labelSmall, color = EmeraldFloodlight)
                                        }
                                    }
                                    Text("VS", style = MaterialTheme.typography.titleLarge, color = ChampionshipGold, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 8.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End, modifier = Modifier.weight(1f)) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(if (lang == AppLanguage.ARABIC) awayClub.nameAr else awayClub.nameEn, style = MaterialTheme.typography.titleMedium, color = ChalkWhite, fontWeight = FontWeight.Bold, maxLines = 1)
                                            Text("${awayClub.reputation}", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        ClubKitBadge(awayClub.primaryColorHex, awayClub.secondaryColorHex, awayClub.kitPattern, awayClub.shortName, size = 46.dp)
                                    }
                                }
                            }

                            // Clean OSM-style ATT / MID / DEF Matchup Bars
                            if (oppClub != null) {
                                val userPlayers = remember(career.players, activeClub.id) {
                                    career.players.filter { it.clubId == activeClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
                                }
                                val oppPlayers = remember(career.players, oppClub.id) {
                                    career.players.filter { it.clubId == oppClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
                                }
                                val uAtt = userPlayers.filter { it.position.line == 3 }.sortedByDescending { it.overall }.take(3).map { it.overall }.average().let { if (it.isNaN()) activeClub.reputation else it.toInt() }
                                val uMid = userPlayers.filter { it.position.line == 2 }.sortedByDescending { it.overall }.take(3).map { it.overall }.average().let { if (it.isNaN()) activeClub.reputation else it.toInt() }
                                val uDef = userPlayers.filter { it.position.line <= 1 }.sortedByDescending { it.overall }.take(4).map { it.overall }.average().let { if (it.isNaN()) activeClub.reputation else it.toInt() }
                                val oAtt = oppPlayers.filter { it.position.line == 3 }.sortedByDescending { it.overall }.take(3).map { it.overall }.average().let { if (it.isNaN()) oppClub.reputation else it.toInt() }
                                val oMid = oppPlayers.filter { it.position.line == 2 }.sortedByDescending { it.overall }.take(3).map { it.overall }.average().let { if (it.isNaN()) oppClub.reputation else it.toInt() }
                                val oDef = oppPlayers.filter { it.position.line <= 1 }.sortedByDescending { it.overall }.take(4).map { it.overall }.average().let { if (it.isNaN()) oppClub.reputation else it.toInt() }
                                val oppDangerMen = remember(oppPlayers) {
                                    oppPlayers.sortedByDescending { it.overall * 3 + it.seasonGoals * 4 }.take(2)
                                }

                                Surface(color = PitchObsidian.copy(alpha = 0.65f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, PitchBorder)) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        BroadcastStatComparisonRow(
                                            label = "ATT",
                                            homeValue = (if (homeClub?.id == activeClub.id) uAtt else oAtt).toFloat(),
                                            awayValue = (if (awayClub?.id == activeClub.id) uAtt else oAtt).toFloat(),
                                            homeText = "${if (homeClub?.id == activeClub.id) uAtt else oAtt}",
                                            awayText = "${if (awayClub?.id == activeClub.id) uAtt else oAtt}",
                                            homeColor = Color(homeClub?.primaryColorHex ?: 0xFF22C55E),
                                            awayColor = Color(awayClub?.primaryColorHex ?: 0xFFFFC93C)
                                        )
                                        BroadcastStatComparisonRow(
                                            label = "MID",
                                            homeValue = (if (homeClub?.id == activeClub.id) uMid else oMid).toFloat(),
                                            awayValue = (if (awayClub?.id == activeClub.id) uMid else oMid).toFloat(),
                                            homeText = "${if (homeClub?.id == activeClub.id) uMid else oMid}",
                                            awayText = "${if (awayClub?.id == activeClub.id) uMid else oMid}",
                                            homeColor = Color(homeClub?.primaryColorHex ?: 0xFF22C55E),
                                            awayColor = Color(awayClub?.primaryColorHex ?: 0xFFFFC93C)
                                        )
                                        BroadcastStatComparisonRow(
                                            label = "DEF",
                                            homeValue = (if (homeClub?.id == activeClub.id) uDef else oDef).toFloat(),
                                            awayValue = (if (awayClub?.id == activeClub.id) uDef else oDef).toFloat(),
                                            homeText = "${if (homeClub?.id == activeClub.id) uDef else oDef}",
                                            awayText = "${if (awayClub?.id == activeClub.id) uDef else oDef}",
                                            homeColor = Color(homeClub?.primaryColorHex ?: 0xFF22C55E),
                                            awayColor = Color(awayClub?.primaryColorHex ?: 0xFFFFC93C)
                                        )
                                        if (oppDangerMen.isNotEmpty()) {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                items(oppDangerMen, key = { "threat_${it.id}" }) { dp ->
                                                    AssistChip(
                                                        onClick = { inspectStarPlayer = dp },
                                                        label = {
                                                            Text(
                                                                "${dp.position.code} ${dp.name.substringAfterLast(" ")} (${dp.overall})",
                                                                style = MaterialTheme.typography.labelSmall
                                                            )
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            val unavailable = remember(career.players, activeClub.id) {
                                career.players.filter {
                                    it.clubId == activeClub.id && it.youthTier == YouthTier.FIRST_TEAM && (it.injuryWeeksLeft > 0 || it.suspensionMatches > 0)
                                }
                            }
                            val starterUnavailable = remember(career.tactics.starterIds, career.players) {
                                val map = career.players.associateBy { it.id }
                                career.tactics.starterIds.mapNotNull { map[it] }.filter { it.injuryWeeksLeft > 0 || it.suspensionMatches > 0 }
                            }
                            val starterReadiness = remember(career.tactics.starterIds, career.players) {
                                val map = career.players.associateBy { it.id }
                                val list = career.tactics.starterIds.mapNotNull { map[it] }
                                if (list.isEmpty()) 75 else {
                                    val avg = list.map { (it.fitness * 0.6 + it.chemistry * 0.4).toInt() }.average().toInt()
                                    val penalty = list.count { it.injuryWeeksLeft > 0 || it.suspensionMatches > 0 } * 8
                                    (avg - penalty).coerceIn(30, 100)
                                }
                            }
                            val nextRefStrict = remember(nextFixture) {
                                if (nextFixture != null && (nextFixture.isDerby || nextFixture.isFinal)) 8 else 6
                            }
                            val tacklingRiskHigh = career.tactics.tackling == TacklingAggression.RECKLESS ||
                                (career.tactics.tackling == TacklingAggression.AGGRESSIVE && nextRefStrict >= 8)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        L10n.text(lang, "الجاهزية: $starterReadiness%", "Readiness: $starterReadiness%"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (starterReadiness >= 80) EmeraldFloodlight else if (starterReadiness >= 65) ChampionshipGold else CrimsonRed
                                    )
                                    Surface(
                                        color = if (tacklingRiskHigh) CrimsonDim else GoldContainer.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, if (tacklingRiskHigh) CrimsonRed.copy(alpha = 0.6f) else ChampionshipGold.copy(alpha = 0.35f)),
                                        modifier = Modifier.testTag("match_ref_tackling_pill")
                                    ) {
                                        Text(
                                            L10n.text(
                                                lang,
                                                "تدخل: ${career.tactics.tackling.labelAr} • حكم $nextRefStrict/10",
                                                "Tackling: ${career.tactics.tackling.labelEn} • Ref $nextRefStrict/10"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (tacklingRiskHigh) CrimsonRed else ChampionshipGold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (starterUnavailable.isNotEmpty()) {
                                    FilledTonalButton(
                                        onClick = { vm.autoPickBestXi(true) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("fix_unavailable_xi_btn")
                                    ) {
                                        Text(
                                            L10n.text(lang, "تصحيح (${starterUnavailable.size})", "Fix XI (${starterUnavailable.size})"),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                            if (unavailable.isNotEmpty()) {
                                val injCount = unavailable.count { it.injuryWeeksLeft > 0 }
                                val banCount = unavailable.count { it.suspensionMatches > 0 }
                                Surface(color = CrimsonDim.copy(alpha = 0.55f), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.5f))) {
                                    Text(
                                        L10n.text(lang, "غيابات: $injCount مصاب • $banCount موقوف", "Out: $injCount injured • $banCount banned"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        if (nextFixture != null) {
                                            vm.startLiveMatch(nextFixture)
                                            onNavigateToMatch()
                                        } else {
                                            vm.advanceToNextSeason()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldFloodlight,
                                        contentColor = Color(0xFF032110)
                                    ),
                                    modifier = Modifier.weight(1.5f).height(50.dp).testTag("play_match_btn"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        if (nextFixture != null) L10n.text(lang, "العب المباراة", "Play Match") else L10n.text(lang, "موسم جديد", "Next Season"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                if (nextFixture != null) {
                                    FilledTonalButton(
                                        onClick = { vm.quickSimCurrentOrNextMatch(); onNavigateToMatch() },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = Color(0xFF1E4C8F),
                                            contentColor = ChalkWhite
                                        ),
                                        modifier = Modifier.weight(1f).height(50.dp).testTag("sim_match_btn"),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text(L10n.text(lang, "محاكاة سريعة", "Quick Sim"), fontWeight = FontWeight.Bold, maxLines = 1)
                                    }
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (oppClubNext != null && nextFixture != null) {
                                    item {
                                        AssistChip(
                                            onClick = { showAnalystDialog = true },
                                            leadingIcon = { Icon(Icons.Default.Analytics, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(16.dp)) },
                                            label = { Text(L10n.text(lang, "محلل البيانات", "Data Analyst"), color = ChampionshipGold) },
                                            modifier = Modifier.testTag("data_analyst_btn")
                                        )
                                    }
                                }
                                item { AssistChip(onClick = { showFriendlyDialog = true }, label = { Text(L10n.text(lang, "ودي", "Friendly")) }) }
                                item { AssistChip(onClick = { vm.startCupMatch("DOMESTIC_CUP"); onNavigateToMatch() }, label = { Text(L10n.text(lang, "الكأس", "Domestic Cup")) }) }
                                item { AssistChip(onClick = { vm.startCupMatch("CONTINENTAL"); onNavigateToMatch() }, label = { Text(L10n.text(lang, "الأبطال", "Champions")) }) }
                                item { AssistChip(onClick = { vm.startCupMatch("CLUB_WC"); onNavigateToMatch() }, label = { Text(L10n.text(lang, "أندية العالم", "Club WC")) }) }
                                if (career.activeNationalTeamId != null) {
                                    item { AssistChip(onClick = { vm.startCupMatch("WORLD_CUP"); onNavigateToMatch() }, label = { Text(L10n.text(lang, "كأس العالم", "World Cup")) }) }
                                }
                            }
                        }
                    }
                }
            }

            if (activeClub != null) {
                item {
                    val upcomingList = remember(career.fixtures, activeClub.id) {
                        career.fixtures
                            .filter { !it.isPlayed && (it.homeClubId == activeClub.id || it.awayClubId == activeClub.id) }
                            .sortedBy { it.matchday }
                            .take(4)
                    }
                    if (upcomingList.isNotEmpty()) {
                        val clubMap = remember(career.clubs) { career.clubs.associateBy { it.id } }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(upcomingList, key = { it.id }) { fx ->
                                val isHomeFx = fx.homeClubId == activeClub.id
                                val opp = clubMap[if (isHomeFx) fx.awayClubId else fx.homeClubId]
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = if (fx.isDerby) CrimsonDim.copy(alpha = 0.45f) else PitchCard),
                                    border = BorderStroke(1.dp, if (fx.isDerby) ChampionshipGold else PitchBorder),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.width(156.dp)
                                ) {
                                    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (opp != null) {
                                            ClubKitBadge(opp.primaryColorHex, opp.secondaryColorHex, opp.kitPattern, opp.shortName, size = 28.dp)
                                            Spacer(Modifier.width(6.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "MD${fx.matchday} • ${if (isHomeFx) "🏠 H" else "✈️ A"}${if (fx.isDerby) " 🔥" else ""}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (fx.isDerby) ChampionshipGold else SkyCyan
                                            )
                                            Text(
                                                if (lang == AppLanguage.ARABIC) opp?.nameAr ?: "" else opp?.nameEn ?: "",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = ChalkWhite,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (activeClub != null && (career.isDeadlineDay || career.transferWindowOpen)) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (career.isDeadlineDay) CrimsonDim else PitchCardElevated),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (career.isDeadlineDay) CrimsonRed.copy(alpha = 0.7f) else EmeraldFloodlight.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth().clickable { onNavigateToMarket() }
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = if (career.isDeadlineDay) CrimsonRed else ChampionshipGold)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (career.isDeadlineDay) L10n.text(lang, "آخر يوم بالميركاتو", "Deadline Day")
                                    else L10n.text(lang, "الميركاتو مفتوح", "Window Open"),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ChalkWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    CareerEngine.formatMoney(activeClub.transferBudget),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampionshipGold
                                )
                            }
                            FilledTonalButton(onClick = onNavigateToMarket, modifier = Modifier.height(48.dp)) {
                                Text(L10n.text(lang, "السوق", "Market"))
                            }
                        }
                    }
                }
            }

            if (activeClub != null && CareerEngine.isClubLowOnFunds(activeClub)) {
                item {
                    LowFundsSponsorCard(
                        lang = lang,
                        club = activeClub,
                        onWatchSponsorAd = {
                            vm.markSponsorAdClicked(SponsorAdHelper.SOURCE_LOW_FUNDS)
                            if (!SponsorAdHelper.openSponsorAdInNewPage(dashContext)) {
                                vm.notify(L10n.text(lang, "تعذر فتح المتصفح", "Could not open browser"))
                            }
                        }
                    )
                }
            }

            // World Press Strip
            if (career.news.isNotEmpty() || career.managerMovements.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PitchBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(L10n.text(lang, "الأخبار", "Headlines"), style = MaterialTheme.typography.titleSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                            career.news.take(2).forEach { n ->
                                Text("• ${if (lang == AppLanguage.ARABIC) n.headlineAr else n.headlineEn}", style = MaterialTheme.typography.bodySmall, color = ChalkWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        // Right Column (44%): Metrics + Jobs & Inbox + Dressing Room + Standings Snapshot + Social Feed
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // OSM Signature Quick-Access Tiles Grid (2x3)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        OsmQuickActionTile(
                            title = L10n.text(lang, "التشكيلة", "Line-up"),
                            badgeText = career.tactics.formation.code,
                            icon = Icons.Default.Groups,
                            accent = EmeraldFloodlight,
                            onClick = onNavigateToTactics,
                            modifier = Modifier.weight(1f)
                        )
                        OsmQuickActionTile(
                            title = L10n.text(lang, "اللاعبون", "Squad"),
                            badgeText = L10n.text(lang, "الفريق الأول", "First Team"),
                            icon = Icons.Default.Badge,
                            accent = SkyCyan,
                            onClick = onNavigateToSquadList,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        OsmQuickActionTile(
                            title = L10n.text(lang, "التدريب", "Training"),
                            badgeText = L10n.text(lang, "تطوير النجوم", "Boost OVR"),
                            icon = Icons.Default.FitnessCenter,
                            accent = OsmDefenseAmber,
                            onClick = onNavigateToTraining,
                            modifier = Modifier.weight(1f)
                        )
                        OsmQuickActionTile(
                            title = L10n.text(lang, "الانتقالات", "Transfers"),
                            badgeText = if (career.isDeadlineDay) L10n.text(lang, "آخر يوم", "Deadline") else L10n.text(lang, "السوق مفتوح", "Market"),
                            icon = Icons.Default.SwapHoriz,
                            accent = if (career.isDeadlineDay) CrimsonRed else ChampionshipGold,
                            onClick = onNavigateToMarket,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        OsmQuickActionTile(
                            title = L10n.text(lang, "الاستاد والمالية", "Club & Stadium"),
                            badgeText = activeClub?.let { CareerEngine.formatMoney(it.transferBudget) },
                            icon = Icons.Default.Stadium,
                            accent = OsmAttackBlue,
                            onClick = onNavigateToExtras,
                            modifier = Modifier.weight(1f)
                        )
                        OsmQuickActionTile(
                            title = L10n.text(lang, "الدوري والكأس", "Standings"),
                            badgeText = activeLeague?.let { if (lang == AppLanguage.ARABIC) it.nameAr else it.nameEn },
                            icon = Icons.Default.EmojiEvents,
                            accent = ChampionshipGold,
                            onClick = onNavigateToWorld,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (activeClub != null) {
                item {
                    val rank = activeLeague?.standings?.indexOfFirst { it.clubId == activeClub.id }?.plus(1) ?: 1
                    val playedMd = (activeLeague?.currentMatchday ?: 1) - 1
                    val totalMd = activeLeague?.totalMatchdays ?: 34
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MetricPill(L10n.text(lang, "الترتيب", "Rank"), "#$rank", ChampionshipGold, Modifier.weight(1f))
                            MetricPill(L10n.text(lang, "الميزانية", "Budget"), CareerEngine.formatMoney(activeClub.transferBudget), EmeraldFloodlight, Modifier.weight(1f))
                            MetricPill(L10n.text(lang, "الإدارة", "Board"), "${activeClub.boardSatisfaction}%", SkyCyan, Modifier.weight(1f))
                            MetricPill(L10n.text(lang, "الجمهور", "Fans"), "${activeClub.fanHappiness}%", EmeraldFloodlight, Modifier.weight(1f))
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = PitchCard),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, PitchBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        L10n.text(lang, "الهدف: ${activeClub.boardExpectationAr}", "Target: ${activeClub.boardExpectationEn}"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ChampionshipGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        "$playedMd/$totalMd",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SkyCyan
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (playedMd.toFloat() / totalMd.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                    color = EmeraldFloodlight,
                                    trackColor = PitchBorder
                                )
                            }
                        }
                    }
                }
            }

            if (activeClub != null && expiringPlayers.isNotEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.55f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                L10n.text(lang, "عقود قريبة", "Expiring"),
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampionshipGold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(expiringPlayers, key = { "exp_${it.id}" }) { ep ->
                                    AssistChip(
                                        onClick = { inspectStarPlayer = ep },
                                        label = { Text("${ep.name.substringAfterLast(" ")} (${ep.overall}) • ${ep.contractYearsLeft}y") }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                val unreadCount = career.inbox.count { !it.isRead }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.4f)),
                        modifier = Modifier.weight(1f).clickable { onNavigateToJobs() }.testTag("dashboard_jobs_card")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Icon(Icons.Default.Work, contentDescription = null, tint = ChampionshipGold)
                            Text(L10n.text(lang, "عروض التدريب (${career.pendingJobOffers.size})", "Job Offers (${career.pendingJobOffers.size})"), style = MaterialTheme.typography.titleMedium, color = ChalkWhite)
                        }
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.4f)),
                        modifier = Modifier.weight(1f).clickable { showInboxSheet = true }.testTag("dashboard_inbox_card")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Icon(Icons.Default.Chat, contentDescription = null, tint = SkyCyan)
                            Text(L10n.text(lang, "الرسائل ($unreadCount)", "Inbox ($unreadCount)"), style = MaterialTheme.typography.titleMedium, color = ChalkWhite)
                        }
                    }
                }
            }

            if (activeLeague != null && activeLeague.standings.isNotEmpty()) {
                item {
                    val clubMap = remember(career.clubs) { career.clubs.associateBy { it.id } }
                    Card(colors = CardDefaults.cardColors(containerColor = PitchCard), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, PitchBorder)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (lang == AppLanguage.ARABIC) "جدول ${activeLeague.nameAr}" else "${activeLeague.nameEn} Top 4", style = MaterialTheme.typography.titleSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                            activeLeague.standings.take(4).forEachIndexed { idx, row ->
                                val c = clubMap[row.clubId]
                                val isMine = row.clubId == activeClub?.id
                                Row(modifier = Modifier.fillMaxWidth().background(if (isMine) EmeraldDim else Color.Transparent, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 4.dp)) {
                                    Text("${idx + 1}.", color = if (idx == 0) ChampionshipGold else MutedSlate, modifier = Modifier.width(22.dp))
                                    Text(if (lang == AppLanguage.ARABIC) c?.nameAr ?: "" else c?.nameEn ?: "", color = ChalkWhite, modifier = Modifier.weight(1f), maxLines = 1)
                                    Text("${row.points} pts", style = MaterialTheme.typography.labelSmall, color = EmeraldFloodlight)
                                }
                            }
                        }
                    }
                }
            }

            if (activeClub != null) {
                item {
                    val squadStars = remember(career.players, activeClub.id) {
                        career.players.filter { it.clubId == activeClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
                    }
                    val bestOvr = remember(squadStars) { squadStars.maxByOrNull { it.overall } }
                    val topScorer = remember(squadStars) { squadStars.maxByOrNull { it.seasonGoals * 3 + it.seasonAssists } }
                    val spotlight = remember(bestOvr, topScorer) { listOfNotNull(bestOvr, topScorer).distinctBy { it.id } }
                    if (spotlight.isNotEmpty()) {
                        Card(colors = CardDefaults.cardColors(containerColor = PitchCard), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, PitchBorder)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(L10n.text(lang, "نجوم الفريق", "Key Stars"), style = MaterialTheme.typography.titleSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    spotlight.forEach { star ->
                                        Surface(
                                            color = PitchCardElevated,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, PitchBorder),
                                            modifier = Modifier.weight(1f).clickable { inspectStarPlayer = star }
                                        ) {
                                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                PlayerAvatarPortrait(
                                                    player = star,
                                                    primaryClubHex = activeClub.primaryColorHex,
                                                    secondaryClubHex = activeClub.secondaryColorHex,
                                                    size = 38.dp
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(star.name.substringAfterLast(" "), style = MaterialTheme.typography.labelLarge, color = ChalkWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text("OVR ${star.overall} • ${star.seasonGoals}G ${star.seasonAssists}A", style = MaterialTheme.typography.labelSmall, color = EmeraldFloodlight)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = PitchCard), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, PitchBorder)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(L10n.text(lang, "غرفة الملابس", "Dressing Room"), style = MaterialTheme.typography.titleSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { vm.hostDressingRoomEvent("BIRTHDAY") }, modifier = Modifier.weight(1f).height(48.dp)) {
                                Text(L10n.text(lang, "حفلة", "Party"), maxLines = 1)
                            }
                            OutlinedButton(onClick = { vm.hostDressingRoomEvent("MEETING") }, modifier = Modifier.weight(1f).height(48.dp)) {
                                Text(L10n.text(lang, "اجتماع", "Bond"), maxLines = 1)
                            }
                            OutlinedButton(onClick = onNavigateToExtras, modifier = Modifier.weight(1.2f).height(48.dp)) {
                                Text(L10n.text(lang, "النادي", "Club HQ"), maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun PressConferenceDialog(
    lang: AppLanguage,
    career: CareerSaveState,
    oppClub: Club?,
    onAnswer: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val oppCoach = oppClub?.aiManagerName ?: "Rival Manager"
    val oppName = if (lang == AppLanguage.ARABIC) oppClub?.nameAr ?: "المنافس" else oppClub?.nameEn ?: "Opponent"
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(L10n.text(lang, "إغلاق", "Skip")) } },
        title = { Text(L10n.text(lang, "المؤتمر الصحفي — $oppName", "Press Conference — $oppName")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    L10n.text(
                        lang,
                        "تصريح قبل مواجهة $oppCoach:",
                        "Response to $oppCoach:"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ChalkWhite
                )
                Button(onClick = { onAnswer("MIND_GAMES") }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text(L10n.text(lang, "حرب نفسية", "Mind Games"))
                }
                OutlinedButton(onClick = { onAnswer("CONFIDENT") }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text(L10n.text(lang, "ثقة بالفريق", "Confident"))
                }
                OutlinedButton(onClick = { onAnswer("CALM") }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text(L10n.text(lang, "رد هادئ", "Respectful"))
                }
            }
        }
    )
}

@Composable
private fun ManagerProfileDialog(lang: AppLanguage, career: CareerSaveState, vm: GameViewModel, onDismiss: () -> Unit) {
    val m = career.manager
    val nextLic = when (m.license) {
        CoachingLicense.NONE -> CoachingLicense.C
        CoachingLicense.C -> CoachingLicense.B
        CoachingLicense.B -> CoachingLicense.A
        CoachingLicense.A -> CoachingLicense.PRO
        CoachingLicense.PRO -> null
    }
    val winPct = if (m.stats.matches > 0) (m.stats.wins * 100 / m.stats.matches) else 0
    val canUpgradeLic = nextLic != null && m.stats.wins >= nextLic.requiredWins && m.personalBank >= nextLic.upgradeCost

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(L10n.text(lang, "إغلاق", "Close")) } },
        title = { Text(L10n.text(lang, "ملف المدرب", "Manager Profile")) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, PitchBorder)
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ManagerAvatarPortrait(m.appearance, size = 56.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${m.name} (${m.age}y)", style = MaterialTheme.typography.titleLarge, color = ChalkWhite)
                            Text(
                                "${if (lang == AppLanguage.ARABIC) m.license.labelAr else m.license.labelEn} • OVR ${m.rating}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampionshipGold
                            )
                            Text(
                                "Rep ${m.reputation} • ${CareerEngine.formatMoney(m.personalBank)} • $winPct%",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldFloodlight
                            )
                        }
                    }
                }

                // Career Summary Metrics
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetricPill(L10n.text(lang, "مباريات", "Matches"), "${m.stats.matches}", SkyCyan, Modifier.weight(1f))
                    MetricPill(L10n.text(lang, "فوز", "Wins"), "${m.stats.wins}", EmeraldFloodlight, Modifier.weight(1f))
                    MetricPill(L10n.text(lang, "بطولات", "Trophies"), "${m.stats.trophies}", ChampionshipGold, Modifier.weight(1f))
                }

                Text(
                    L10n.text(lang, "المهارات (نقاط: ${m.skillPoints})", "Skills (Pts: ${m.skillPoints})"),
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampionshipGold
                )
                val skillsList = listOf(
                    Triple("tactics", L10n.text(lang, "التكتيك", "Tactics"), m.skills.tactics),
                    Triple("motivation", L10n.text(lang, "التحفيز", "Motivation"), m.skills.motivation),
                    Triple("management", L10n.text(lang, "الإدارة", "Management"), m.skills.management),
                    Triple("scouting", L10n.text(lang, "الكشافة", "Scouting"), m.skills.scouting)
                )
                skillsList.forEach { (key, label, value) ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(label, style = MaterialTheme.typography.bodyMedium, color = ChalkWhite)
                                Text("$value/99", style = MaterialTheme.typography.labelSmall, color = EmeraldFloodlight)
                            }
                            LinearProgressIndicator(
                                progress = { (value / 99f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                color = ChampionshipGold,
                                trackColor = PitchBorder
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = { vm.upgradeManagerSkill(key) },
                            enabled = m.skillPoints > 0 && value < 99,
                            modifier = Modifier.height(48.dp)
                        ) { Text("+3") }
                    }
                }

                // Coaching License Exam Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (canUpgradeLic) EmeraldDim else PitchCardElevated),
                    border = BorderStroke(1.dp, if (canUpgradeLic) ChampionshipGold else PitchBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (nextLic != null) {
                            Text(
                                if (lang == AppLanguage.ARABIC) nextLic.labelAr else nextLic.labelEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampionshipGold
                            )
                            Text(
                                "${m.stats.wins}/${nextLic.requiredWins}W • ${CareerEngine.formatMoney(nextLic.upgradeCost)} • Rep≤${nextLic.maxClubRep}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyCyan
                            )
                            Button(onClick = { vm.upgradeLicense() }, enabled = canUpgradeLic, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                Text(L10n.text(lang, "ترقية الرخصة", "Upgrade License"))
                            }
                        } else {
                            Text(
                                L10n.text(lang, "أعلى رخصة: Pro", "Pro License"),
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampionshipGold
                            )
                        }
                    }
                }

                if (m.cvHistory.isNotEmpty()) {
                    HorizontalDivider()
                    Text(L10n.text(lang, "📜 السيرة الذاتية حسب المواسم", "📜 Season-by-Season CV"), style = MaterialTheme.typography.titleMedium, color = SkyCyan)
                    m.cvHistory.reversed().forEach { cv ->
                        Card(colors = CardDefaults.cardColors(containerColor = PitchCard), shape = RoundedCornerShape(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("S${cv.season} • ${if (lang == AppLanguage.ARABIC) cv.clubNameAr else cv.clubNameEn}", style = MaterialTheme.typography.labelLarge, color = ChalkWhite)
                                    Text("#${cv.finalPosition} • ${cv.wins}W-${cv.draws}D-${cv.losses}L", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                }
                                Text(
                                    if (cv.trophiesWon.isEmpty()) "-" else "🏆 ${cv.trophiesWon.joinToString()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampionshipGold
                                )
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun InboxDialog(lang: AppLanguage, career: CareerSaveState, vm: GameViewModel, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(L10n.text(lang, "إغلاق", "Close")) } },
        title = { Text(L10n.text(lang, "الرسائل والصحافة", "Inbox & Press")) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                career.inbox.take(15).forEach { msg ->
                    val linkedOffer = if (msg.actionType == "JOB_OFFER" && msg.relatedId != null) {
                        career.pendingJobOffers.firstOrNull { it.id == msg.relatedId }
                    } else null
                    Card(colors = CardDefaults.cardColors(containerColor = PitchCardElevated)) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${msg.senderName} • ${if (lang == AppLanguage.ARABIC) msg.senderType.labelAr else msg.senderType.labelEn}", style = MaterialTheme.typography.labelSmall, color = EmeraldFloodlight)
                                if (linkedOffer != null) {
                                    Text("⏳ ${linkedOffer.daysRemaining}d", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                                }
                            }
                            Text(if (lang == AppLanguage.ARABIC) msg.titleAr else msg.titleEn, style = MaterialTheme.typography.titleMedium)
                            Text(if (lang == AppLanguage.ARABIC) msg.bodyAr else msg.bodyEn, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            if (msg.actionType == "RUMOR_RESPONSE") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { vm.respondToInboxAction(msg.id, "DENY") }) { Text(L10n.text(lang, "نفي", "Deny")) }
                                    OutlinedButton(onClick = { vm.respondToInboxAction(msg.id, "CONFIRM") }) { Text(L10n.text(lang, "تأكيد", "Keep Open")) }
                                }
                            } else if (linkedOffer != null) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { vm.acceptJobOffer(linkedOffer); onDismiss() }, modifier = Modifier.weight(1f)) {
                                        Text(L10n.text(lang, "قبول العرض", "Accept"))
                                    }
                                    OutlinedButton(onClick = { vm.rejectJobOffer(linkedOffer.id) }, modifier = Modifier.weight(1f)) {
                                        Text(L10n.text(lang, "رفض", "Decline"))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun FriendlyPickerDialog(lang: AppLanguage, clubs: List<Club>, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(L10n.text(lang, "إلغاء", "Cancel")) } },
        title = { Text(L10n.text(lang, "اختر خصماً للمباراة الودية", "Pick Friendly Opponent")) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                clubs.forEach { c ->
                    Card(colors = CardDefaults.cardColors(containerColor = PitchCardElevated), modifier = Modifier.fillMaxWidth().clickable { onPick(c.id) }) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            ClubKitBadge(c.primaryColorHex, c.secondaryColorHex, c.kitPattern, c.shortName, size = 32.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("${if (lang == AppLanguage.ARABIC) c.nameAr else c.nameEn} (Rep ${c.reputation})", color = ChalkWhite)
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun DataAnalystDialog(
    lang: AppLanguage,
    career: CareerSaveState,
    activeClub: Club,
    oppClub: Club,
    fixture: Fixture,
    onApplyCounterTactic: (TacticalPlan) -> Unit,
    onDismiss: () -> Unit
) {
    val oppPlayers = remember(career.players, oppClub.id) {
        career.players.filter { it.clubId == oppClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
    }
    val userPlayers = remember(career.players, activeClub.id) {
        career.players.filter { it.clubId == activeClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
    }
    val oppAtt = oppPlayers.filter { it.position.line == 3 }.sortedByDescending { it.overall }.take(3).map { it.overall }.average().let { if (it.isNaN()) oppClub.reputation else it.toInt() }
    val oppMid = oppPlayers.filter { it.position.line == 2 }.sortedByDescending { it.overall }.take(3).map { it.overall }.average().let { if (it.isNaN()) oppClub.reputation else it.toInt() }
    val oppDef = oppPlayers.filter { it.position.line <= 1 }.sortedByDescending { it.overall }.take(4).map { it.overall }.average().let { if (it.isNaN()) oppClub.reputation else it.toInt() }
    val userAvg = userPlayers.map { it.overall }.average().let { if (it.isNaN()) activeClub.reputation else it.toInt() }
    val oppAvg = ((oppAtt + oppMid + oppDef) / 3)
    val starThreat = remember(oppPlayers) { oppPlayers.maxByOrNull { it.overall * 3 + it.seasonGoals * 4 } }

    // Deterministic opponent scouting matching OSM Data Analyst
    val oppHash = kotlin.math.abs((oppClub.id + fixture.matchday.toString()).hashCode())
    val oppFormation = remember(oppHash) {
        Formation.entries[oppHash % Formation.entries.size]
    }
    val oppGamePlan = remember(oppHash, oppFormation) {
        when (oppFormation) {
            Formation.F_4_3_3, Formation.F_3_4_3 -> OsmGamePlan.WING_PLAY
            Formation.F_5_3_2, Formation.F_3_5_2 -> OsmGamePlan.COUNTER_ATTACK
            Formation.F_4_2_3_1, Formation.F_4_1_4_1 -> OsmGamePlan.SHOOT_ON_SIGHT
            Formation.F_4_4_2 -> OsmGamePlan.PASSING_GAME
        }
    }
    val refStrict = if (fixture.isDerby || fixture.isFinal) 8 else 6
    val recommendedTackling = when {
        refStrict >= 8 -> TacklingAggression.CAUTIOUS
        userAvg + 2 < oppAvg -> TacklingAggression.AGGRESSIVE
        else -> TacklingAggression.NORMAL
    }
    val counterFormation = when {
        userAvg < oppAvg - 3 -> Formation.F_5_3_2
        oppGamePlan == OsmGamePlan.WING_PLAY -> Formation.F_4_2_3_1
        oppGamePlan == OsmGamePlan.COUNTER_ATTACK -> Formation.F_4_3_3
        oppGamePlan == OsmGamePlan.PASSING_GAME -> Formation.F_4_1_4_1
        else -> Formation.F_4_3_3
    }
    val counterPlan = when {
        userAvg < oppAvg - 3 -> OsmGamePlan.COUNTER_ATTACK
        oppGamePlan == OsmGamePlan.WING_PLAY -> OsmGamePlan.SHOOT_ON_SIGHT
        oppGamePlan == OsmGamePlan.COUNTER_ATTACK -> OsmGamePlan.WING_PLAY
        else -> OsmGamePlan.PASSING_GAME
    }
    val weakLineLabel = when {
        oppDef <= oppMid && oppDef <= oppAtt -> L10n.text(lang, "الدفاع ($oppDef)", "Defense ($oppDef)")
        oppMid <= oppAtt -> L10n.text(lang, "الوسط ($oppMid)", "Midfield ($oppMid)")
        else -> L10n.text(lang, "الهجوم ($oppAtt)", "Attack ($oppAtt)")
    }
    val suggestedTactics = career.tactics.copy(
        formation = counterFormation,
        gamePlan = counterPlan,
        tackling = recommendedTackling,
        pressingPct = if (counterPlan == OsmGamePlan.COUNTER_ATTACK) 44 else 68,
        stylePct = if (counterPlan == OsmGamePlan.COUNTER_ATTACK) 36 else 64,
        tempoPct = if (counterPlan == OsmGamePlan.COUNTER_ATTACK) 74 else 62,
        forwardInstruction = if (counterPlan == OsmGamePlan.COUNTER_ATTACK) ForwardInstruction.ATTACK_ONLY else ForwardInstruction.SUPPORT_MIDFIELD,
        defenseInstruction = if (userAvg < oppAvg - 2) DefenseInstruction.DEFEND_DEEP else DefenseInstruction.SUPPORT_MIDFIELD
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchCardElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Analytics, contentDescription = null, tint = ChampionshipGold)
                Text(L10n.text(lang, "تقرير محلل البيانات", "Data Analyst Report"), color = ChampionshipGold)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ClubKitBadge(oppClub.primaryColorHex, oppClub.secondaryColorHex, oppClub.kitPattern, oppClub.shortName, size = 38.dp)
                    Column {
                        Text(if (lang == AppLanguage.ARABIC) oppClub.nameAr else oppClub.nameEn, style = MaterialTheme.typography.titleMedium, color = ChalkWhite)
                        Text(
                            L10n.text(
                                lang,
                                "التشكيلة المتوقعة: ${oppFormation.code} • ${oppGamePlan.labelAr}",
                                "Expected: ${oppFormation.code} • ${oppGamePlan.labelEn}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = SkyCyan
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetricPill("ATT", "$oppAtt", CrimsonRed, Modifier.weight(1f))
                    MetricPill("MID", "$oppMid", SkyCyan, Modifier.weight(1f))
                    MetricPill("DEF", "$oppDef", EmeraldFloodlight, Modifier.weight(1f))
                }
                Surface(color = PitchObsidian.copy(alpha = 0.7f), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, PitchBorder)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            L10n.text(lang, "نقطة الضعف: $weakLineLabel", "Weakest Line: $weakLineLabel"),
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampionshipGold
                        )
                        if (starThreat != null) {
                            Text(
                                L10n.text(
                                    lang,
                                    "أخطر لاعب: ${starThreat.name} (${starThreat.position.code} • ${starThreat.overall})",
                                    "Key Threat: ${starThreat.name} (${starThreat.position.code} • ${starThreat.overall})"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = ChalkWhite
                            )
                        }
                        Text(
                            L10n.text(lang, "صرامة الحكم: $refStrict/10", "Referee Strictness: $refStrict/10"),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (refStrict >= 8) CrimsonRed else EmeraldFloodlight
                        )
                    }
                }
                Surface(color = EmeraldDim.copy(alpha = 0.45f), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.6f))) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(L10n.text(lang, "التوصية التكتيكية المضادة", "Recommended Counter-Tactic"), style = MaterialTheme.typography.labelMedium, color = EmeraldFloodlight, fontWeight = FontWeight.Bold)
                        Text(
                            L10n.text(
                                lang,
                                "${counterFormation.code} • ${counterPlan.labelAr} • تدخل ${recommendedTackling.labelAr}",
                                "${counterFormation.code} • ${counterPlan.labelEn} • ${recommendedTackling.labelEn} tackling"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = ChalkWhite
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(L10n.text(lang, "إغلاق", "Close")) }
        },
        confirmButton = {
            Button(
                onClick = { onApplyCounterTactic(suggestedTactics) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldFloodlight, contentColor = Color(0xFF032110)),
                modifier = Modifier.testTag("apply_counter_tactic_btn")
            ) {
                Text(L10n.text(lang, "طبّق التكتيك", "Apply Counter"), fontWeight = FontWeight.Bold)
            }
        }
    )
}
