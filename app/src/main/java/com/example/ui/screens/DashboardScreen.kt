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
import com.example.R
import com.example.data.model.*
import com.example.engine.CareerEngine
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.SponsorAdHelper
import com.example.viewmodel.GameViewModel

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
    onNavigateToWorld: () -> Unit = {},
    onOpenSettings: (() -> Unit)? = null
) {
    val activeClub = career.clubs.firstOrNull { it.id == career.activeClubId }
    val activeLeague = activeClub?.let { c -> career.leagues.firstOrNull { it.id == c.leagueId } }
    val manager = career.manager

    var showManagerSheet by remember { mutableStateOf(false) }
    var showInboxSheet by remember { mutableStateOf(false) }
    var showFriendlyDialog by remember { mutableStateOf(false) }
    var showPressDialog by remember { mutableStateOf(false) }
    var showAnalystDialog by remember { mutableStateOf(false) }
    var cockpitTab by remember { mutableIntStateOf(0) } // 0 = Match, 1 = Club, 2 = Cups, 3 = Pulse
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
        PreMatchStudioDialog(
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
            },
            onStartMatch = {
                showAnalystDialog = false
                vm.startLiveMatch(nextFixture)
                onNavigateToMatch()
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

    val subtleBorder = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))

    @Composable
    fun UnemployedBanner() {
        Surface(
            color = if (career.isSacked) CrimsonDim else PitchCardElevated,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, (if (career.isSacked) CrimsonRed else ChampionshipGold).copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (career.isSacked) {
                        L10n.text(lang, "أنت حالياً بدون نادٍ بعد إقالتك", "Currently Free Agent (Sacked)")
                    } else {
                        L10n.text(lang, "مدرب حر — اختر ناديك القادم", "Free Agent Manager — Pick Your Next Club")
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = ChalkWhite,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = onNavigateToJobs,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(L10n.text(lang, "تصفح عروض الأندية", "Open Jobs Hub"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    @Composable
    fun NextMatchHeroCard() {
        if (activeClub == null) return
        val homeClub = homeClubNext
        val awayClub = awayClubNext
        val oppClub = oppClubNext

        val userPlayers = remember(career.players, activeClub.id) {
            career.players.filter { it.clubId == activeClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
        }
        val oppPlayers = remember(career.players, oppClub?.id) {
            if (oppClub == null) emptyList()
            else career.players.filter { it.clubId == oppClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
        }
        val uAtt = userPlayers.filter { it.position.line == 3 }.sortedByDescending { it.overall }.take(3).map { it.overall }.average().let { if (it.isNaN()) activeClub.reputation else it.toInt() }
        val uMid = userPlayers.filter { it.position.line == 2 }.sortedByDescending { it.overall }.take(3).map { it.overall }.average().let { if (it.isNaN()) activeClub.reputation else it.toInt() }
        val uDef = userPlayers.filter { it.position.line <= 1 }.sortedByDescending { it.overall }.take(4).map { it.overall }.average().let { if (it.isNaN()) activeClub.reputation else it.toInt() }
        val oAtt = if (oppClub == null) 0 else oppPlayers.filter { it.position.line == 3 }.sortedByDescending { it.overall }.take(3).map { it.overall }.average().let { if (it.isNaN()) oppClub.reputation else it.toInt() }
        val oMid = if (oppClub == null) 0 else oppPlayers.filter { it.position.line == 2 }.sortedByDescending { it.overall }.take(3).map { it.overall }.average().let { if (it.isNaN()) oppClub.reputation else it.toInt() }
        val oDef = if (oppClub == null) 0 else oppPlayers.filter { it.position.line <= 1 }.sortedByDescending { it.overall }.take(4).map { it.overall }.average().let { if (it.isNaN()) oppClub.reputation else it.toInt() }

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

        Card(
            colors = CardDefaults.cardColors(containerColor = PitchCard),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(
                1.4.dp,
                Brush.linearGradient(
                    if (nextFixture?.isDerby == true)
                        listOf(ChampionshipGold.copy(alpha = 0.85f), CrimsonRed.copy(alpha = 0.6f))
                    else
                        listOf(EmeraldFloodlight.copy(alpha = 0.65f), ChampionshipGold.copy(alpha = 0.35f))
                )
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                CinematicPhotoBackdrop(
                    drawableRes = R.drawable.img_champions_tunnel_bg_1798276604371,
                    contentDescription = L10n.text(lang, "نفق اللاعبين الليلي للملعب", "Championship stadium tunnel backdrop"),
                    scrimTopAlpha = 0.48f,
                    scrimBottomAlpha = 0.90f,
                    tintAccent = if (nextFixture?.isDerby == true) Color(0xFF28190A) else Color(0xFF061B13),
                    modifier = Modifier.matchParentSize()
                )
                AnimatedFloodlightOverlay(
                    primaryBeamColor = if (nextFixture?.isDerby == true) CrimsonRed else EmeraldFloodlight,
                    secondaryBeamColor = ChampionshipGold,
                    modifier = Modifier.matchParentSize()
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                // Competition label + Derby tag
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = EmeraldFloodlight.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                if (nextFixture != null) (if (lang == AppLanguage.ARABIC) nextFixture.competitionNameAr else nextFixture.competitionNameEn)
                                else L10n.text(lang, "نهاية الموسم", "End of Season"),
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldFloodlight,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                        if (nextFixture?.isFinal == true) {
                            LivePulseBadge(
                                label = L10n.text(lang, "نهائي", "FINAL"),
                                dotColor = ChampionshipGold
                            )
                        } else if (nextFixture?.isDerby == true) {
                            LivePulseBadge(
                                label = L10n.text(lang, "ديربي", "DERBY"),
                                dotColor = CrimsonRed
                            )
                        }
                    }
                    Text(
                        L10n.text(lang, "الجاهزية $starterReadiness%", "Fit $starterReadiness%"),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = if (starterReadiness >= 80) EmeraldFloodlight else if (starterReadiness >= 65) ChampionshipGold else CrimsonRed,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Matchup Crests + Real Recent Form Strips
                if (homeClub != null && awayClub != null) {
                    val homeForm = remember(career.leagues, homeClub.id, homeClub.leagueId) {
                        career.leagues.firstOrNull { it.id == homeClub.leagueId }
                            ?.standings?.firstOrNull { it.clubId == homeClub.id }?.form.orEmpty()
                    }
                    val awayForm = remember(career.leagues, awayClub.id, awayClub.leagueId) {
                        career.leagues.firstOrNull { it.id == awayClub.leagueId }
                            ?.standings?.firstOrNull { it.clubId == awayClub.id }?.form.orEmpty()
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            ClubKitBadge(homeClub.primaryColorHex, homeClub.secondaryColorHex, homeClub.kitPattern, homeClub.shortName, size = 48.dp)
                            Text(
                                if (lang == AppLanguage.ARABIC) homeClub.nameAr else homeClub.nameEn,
                                style = MaterialTheme.typography.titleSmall,
                                color = ChalkWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "REP ${homeClub.reputation}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MutedSlate
                            )
                            FormStripDots(form = homeForm)
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Text(
                                "VS",
                                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = ChampionshipGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (nextFixture != null) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        "MD ${nextFixture.matchday}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = ChalkWhite,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            ClubKitBadge(awayClub.primaryColorHex, awayClub.secondaryColorHex, awayClub.kitPattern, awayClub.shortName, size = 48.dp)
                            Text(
                                if (lang == AppLanguage.ARABIC) awayClub.nameAr else awayClub.nameEn,
                                style = MaterialTheme.typography.titleSmall,
                                color = ChalkWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "REP ${awayClub.reputation}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MutedSlate
                            )
                            FormStripDots(form = awayForm)
                        }
                    }
                }

                // Clean ATT / MID / DEF Strength Comparison + Win Probability Bar
                if (oppClub != null && homeClub != null && awayClub != null) {
                    val hAtt = if (homeClub.id == activeClub.id) uAtt else oAtt
                    val aAtt = if (awayClub.id == activeClub.id) uAtt else oAtt
                    val hMid = if (homeClub.id == activeClub.id) uMid else oMid
                    val aMid = if (awayClub.id == activeClub.id) uMid else oMid
                    val hDef = if (homeClub.id == activeClub.id) uDef else oDef
                    val aDef = if (awayClub.id == activeClub.id) uDef else oDef
                    val hPower = (hAtt + hMid + hDef) / 3.0 + 3.0 // Home pitch advantage
                    val aPower = (aAtt + aMid + aDef) / 3.0
                    val diff = (hPower - aPower).coerceIn(-28.0, 28.0)
                    val drawPct = (28 - kotlin.math.abs(diff) * 0.48).toInt().coerceIn(14, 30)
                    val remain = 100 - drawPct
                    val homePct = (remain * (0.5 + diff / 72.0)).toInt().coerceIn(10, remain - 10)
                    val awayPct = (remain - homePct).coerceAtLeast(10)

                    Surface(
                        color = Color(0x66070B12),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            val hColor = Color(homeClub.primaryColorHex)
                            val aColor = Color(awayClub.primaryColorHex)
                            BroadcastStatComparisonRow(
                                label = "ATT",
                                homeValue = hAtt.toFloat(),
                                awayValue = aAtt.toFloat(),
                                homeText = "$hAtt",
                                awayText = "$aAtt",
                                homeColor = hColor,
                                awayColor = aColor
                            )
                            BroadcastStatComparisonRow(
                                label = "MID",
                                homeValue = hMid.toFloat(),
                                awayValue = aMid.toFloat(),
                                homeText = "$hMid",
                                awayText = "$aMid",
                                homeColor = hColor,
                                awayColor = aColor
                            )
                            BroadcastStatComparisonRow(
                                label = "DEF",
                                homeValue = hDef.toFloat(),
                                awayValue = aDef.toFloat(),
                                homeText = "$hDef",
                                awayText = "$aDef",
                                homeColor = hColor,
                                awayColor = aColor
                            )
                            HorizontalDivider(color = Color.White.copy(alpha = 0.07f))
                            Text(
                                L10n.text(lang, "احتمالية الفوز (مع أفضلية الأرض)", "Win Probability (incl. home edge)"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate
                            )
                            WinProbabilityBar(
                                homePct = homePct,
                                drawPct = drawPct,
                                awayPct = awayPct,
                                drawLabel = L10n.text(lang, "تعادل", "Draw"),
                                homeColor = EmeraldFloodlight,
                                awayColor = SkyCyan
                            )
                            val myStar = remember(userPlayers) { userPlayers.maxByOrNull { it.overall * 3 + it.seasonGoals * 4 } }
                            val oppStar = remember(oppPlayers) { oppPlayers.maxByOrNull { it.overall * 3 + it.seasonGoals * 4 } }
                            if (myStar != null && oppStar != null) {
                                HorizontalDivider(color = Color.White.copy(alpha = 0.07f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        modifier = Modifier.weight(1f).clickable { inspectStarPlayer = myStar }
                                    ) {
                                        Text(
                                            "${myStar.overall}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = EmeraldFloodlight,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            myStar.name.substringAfterLast(" "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChalkWhite,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        color = GoldContainer.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            L10n.text(lang, "مواجهة النجوم", "KEY DUEL"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChampionshipGold,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.End),
                                        modifier = Modifier.weight(1f).clickable { inspectStarPlayer = oppStar }
                                    ) {
                                        Text(
                                            oppStar.name.substringAfterLast(" "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChalkWhite,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${oppStar.overall}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = SkyCyan,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Compact Warning Strip (only if injured/banned or high tackling risk)
                if (starterUnavailable.isNotEmpty() || unavailable.isNotEmpty() || tacklingRiskHigh) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            if (unavailable.isNotEmpty()) {
                                val injCount = unavailable.count { it.injuryWeeksLeft > 0 }
                                val banCount = unavailable.count { it.suspensionMatches > 0 }
                                Text(
                                    L10n.text(lang, "غيابات: $injCount مصاب • $banCount موقوف", "Out: $injCount injured • $banCount banned"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrimsonRed
                                )
                            }
                            if (tacklingRiskHigh) {
                                Text(
                                    L10n.text(lang, "تحذير: تدخل عنيف مع حكم $nextRefStrict/10", "Alert: Strict ref $nextRefStrict/10"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampionshipGold,
                                    modifier = Modifier.testTag("match_ref_tackling_pill")
                                )
                            }
                        }
                        if (starterUnavailable.isNotEmpty()) {
                            FilledTonalButton(
                                onClick = { vm.autoPickBestXi(true) },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = CrimsonDim,
                                    contentColor = ChalkWhite
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp).testTag("fix_unavailable_xi_btn")
                            ) {
                                Text(L10n.text(lang, "إصلاح (${starterUnavailable.size})", "Fix (${starterUnavailable.size})"), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                } else {
                    // Subtle ref pill for testTag continuity
                    Box(modifier = Modifier.testTag("match_ref_tackling_pill"))
                }

                // Primary Play Match CTA
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            if (nextFixture != null) {
                                if (oppClubNext != null) {
                                    showAnalystDialog = true
                                } else {
                                    vm.startLiveMatch(nextFixture)
                                    onNavigateToMatch()
                                }
                            } else {
                                vm.advanceToNextSeason()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldFloodlight,
                            contentColor = Color(0xFF042112)
                        ),
                        modifier = Modifier.weight(1.45f).height(52.dp).testTag("play_match_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (nextFixture != null) L10n.text(lang, "استوديو وابدأ المباراة", "Studio & Play Match") else L10n.text(lang, "موسم جديد", "Next Season"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (nextFixture != null) {
                        OutlinedButton(
                            onClick = {
                                vm.markSponsorAdClicked(SponsorAdHelper.SOURCE_QUICK_SIM)
                                SponsorAdHelper.openSponsorAdInNewPage(dashContext)
                                vm.quickSimCurrentOrNextMatch()
                                onNavigateToMatch()
                            },
                            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = PitchCardElevated.copy(alpha = 0.88f),
                                contentColor = ChampionshipGold
                            ),
                            modifier = Modifier.weight(1.1f).height(52.dp).testTag("sim_match_btn"),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                L10n.text(lang, "محاكاة (إعلان)", "Sim (Ad)"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Optional Pre-match Press Conference (Analysis Studio is now unified inside Play Match!)
                if (nextFixture != null && career.pressConferenceWeekCompleted < career.currentWeek) {
                    FilledTonalButton(
                        onClick = { showPressDialog = true },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = SkyDim.copy(alpha = 0.78f),
                            contentColor = SkyCyan
                        ),
                        border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("press_conference_btn")
                    ) {
                        LivePulseDot(color = SkyCyan, size = 5.dp)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            L10n.text(lang, "المؤتمر الصحفي قبل المباراة", "Pre-Match Press Conference"),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
                }
            }
        }
    }

    @Composable
    fun SeasonStatusCard() {
        if (activeClub == null) return
        val rank = activeLeague?.standings?.indexOfFirst { it.clubId == activeClub.id }?.takeIf { it >= 0 }?.plus(1) ?: 1
        val playedMd = (activeLeague?.currentMatchday ?: 1) - 1
        val totalMd = activeLeague?.totalMatchdays ?: 34
        val userRow = activeLeague?.standings?.firstOrNull { it.clubId == activeClub.id }

        Surface(
            color = PitchCard,
            shape = RoundedCornerShape(18.dp),
            border = subtleBorder,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        L10n.text(lang, "الهدف: ${activeClub.boardExpectationAr}", "Target: ${activeClub.boardExpectationEn}"),
                        style = MaterialTheme.typography.titleSmall,
                        color = ChalkWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "$playedMd / $totalMd",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MutedSlate
                    )
                }
                LinearProgressIndicator(
                    progress = { (playedMd.toFloat() / totalMd.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                    color = EmeraldFloodlight,
                    trackColor = PitchObsidian
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    DashboardStatTile(L10n.text(lang, "الترتيب", "Rank"), "#$rank", ChampionshipGold, Modifier.weight(1f))
                    DashboardStatTile(L10n.text(lang, "الإدارة", "Board"), "${activeClub.boardSatisfaction}%", SkyCyan, Modifier.weight(1f))
                    DashboardStatTile(L10n.text(lang, "الجمهور", "Fans"), "${activeClub.fanHappiness}%", EmeraldFloodlight, Modifier.weight(1f))
                }
                if (userRow != null && userRow.form.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(L10n.text(lang, "آخر النتائج", "Form"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                        FormStrip(userRow.form)
                    }
                }
            }
        }
    }

    @Composable
    fun QuickActionsGrid() {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OsmQuickActionTile(
                    title = L10n.text(lang, "التدريب", "Training"),
                    badgeText = L10n.text(lang, "تطوير النجوم", "Boost OVR"),
                    icon = Icons.Default.FitnessCenter,
                    accent = OsmDefenseAmber,
                    onClick = onNavigateToTraining,
                    modifier = Modifier.weight(1f)
                )
                OsmQuickActionTile(
                    title = L10n.text(lang, "السوق", "Transfers"),
                    badgeText = if (career.isDeadlineDay) L10n.text(lang, "آخر يوم", "Deadline") else L10n.text(lang, "الميركاتو", "Market"),
                    icon = Icons.Default.SwapHoriz,
                    accent = if (career.isDeadlineDay) CrimsonRed else ChampionshipGold,
                    onClick = onNavigateToMarket,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    @Composable
    fun ManagerAndInboxCard() {
        val unreadCount = career.inbox.count { !it.isRead }
        val stats = manager.stats
        val winPct = if (stats.matches > 0) (stats.wins * 100) / stats.matches else 0
        val careerTitle = when {
            stats.trophies >= 8 || manager.reputation >= 5000 -> L10n.text(lang, "أسطورة التدريب", "Hall of Fame Legend")
            stats.trophies >= 3 || manager.reputation >= 2200 -> L10n.text(lang, "مدرب نخبة", "Elite Tactician")
            stats.matches >= 20 || manager.reputation >= 600 -> L10n.text(lang, "مدرب متمرس", "Proven Manager")
            else -> L10n.text(lang, "مدرب صاعد", "Rising Coach")
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                color = PitchCard,
                shape = RoundedCornerShape(18.dp),
                border = if (manager.skillPoints > 0) BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.65f)) else BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                onClick = { showManagerSheet = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    CinematicPhotoBackdrop(
                        drawableRes = R.drawable.img_manager_office_1798179259811,
                        contentDescription = L10n.text(lang, "مكتب المدير الفني", "Manager executive office"),
                        scrimTopAlpha = 0.56f,
                        scrimBottomAlpha = 0.90f,
                        tintAccent = Color(0xFF141824),
                        modifier = Modifier.matchParentSize()
                    )
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ManagerAvatarPortrait(appearance = manager.appearance, size = 50.dp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(manager.name, style = MaterialTheme.typography.titleSmall, color = ChalkWhite, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                    careerTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldFloodlight,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    "${if (lang == AppLanguage.ARABIC) manager.license.labelAr else manager.license.labelEn} • OVR ${manager.rating}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChalkWhite.copy(alpha = 0.72f),
                                    maxLines = 1
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "${manager.reputation}",
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = ChampionshipGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(L10n.text(lang, "السمعة", "REP"), style = MaterialTheme.typography.labelSmall, color = ChalkWhite.copy(alpha = 0.7f))
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                Triple(L10n.text(lang, "مباريات", "Matches"), "${stats.matches}", ChalkWhite),
                                Triple(L10n.text(lang, "فوز", "Wins"), "${stats.wins}", EmeraldFloodlight),
                                Triple(L10n.text(lang, "نسبة الفوز", "Win %"), "$winPct%", SkyCyan),
                                Triple(L10n.text(lang, "ألقاب", "Trophies"), "${stats.trophies}", ChampionshipGold)
                            ).forEach { (label, value, color) ->
                                Surface(
                                    color = PitchObsidian.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.8.dp, color.copy(alpha = 0.25f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            value,
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = color,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                        Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSlate, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (activeClub != null) {
                val squadList = remember(career.players, activeClub.id) {
                    career.players.filter { it.clubId == activeClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
                }
                val avgChem = remember(squadList) {
                    if (squadList.isEmpty()) 75 else squadList.map { it.chemistry }.average().toInt()
                }
                val avgFit = remember(squadList) {
                    if (squadList.isEmpty()) 85 else squadList.map { it.fitness }.average().toInt()
                }
                GlassBroadcastCard(
                    accentColor = EmeraldFloodlight,
                    cornerRadius = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProSectionHeader(
                            title = L10n.text(lang, "رادار قيادة النادي المباشر", "Live Club Pulse Radar"),
                            accentColor = ChampionshipGold,
                            badgeText = "LIVE"
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BroadcastStatGauge(
                                label = L10n.text(lang, "الإدارة", "Board"),
                                value = activeClub.boardSatisfaction,
                                size = 56.dp
                            )
                            BroadcastStatGauge(
                                label = L10n.text(lang, "الجمهور", "Fans"),
                                value = activeClub.fanHappiness,
                                size = 56.dp
                            )
                            BroadcastStatGauge(
                                label = L10n.text(lang, "الانسجام", "Chem"),
                                value = avgChem,
                                accentColor = SkyCyan,
                                size = 56.dp
                            )
                            BroadcastStatGauge(
                                label = L10n.text(lang, "اللياقة", "Fitness"),
                                value = avgFit,
                                size = 56.dp
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = PitchCard,
                    shape = RoundedCornerShape(16.dp),
                    border = subtleBorder,
                    onClick = { onNavigateToJobs() },
                    modifier = Modifier.weight(1f).testTag("dashboard_jobs_card")
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Work, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(20.dp))
                        Text(
                            L10n.text(lang, "العروض (${career.pendingJobOffers.size})", "Jobs (${career.pendingJobOffers.size})"),
                            style = MaterialTheme.typography.titleSmall,
                            color = ChalkWhite,
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    color = PitchCard,
                    shape = RoundedCornerShape(16.dp),
                    border = subtleBorder,
                    onClick = { showInboxSheet = true },
                    modifier = Modifier.weight(1f).testTag("dashboard_inbox_card")
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Chat, contentDescription = null, tint = SkyCyan, modifier = Modifier.size(20.dp))
                        Text(
                            L10n.text(lang, "الرسائل ($unreadCount)", "Inbox ($unreadCount)"),
                            style = MaterialTheme.typography.titleSmall,
                            color = ChalkWhite,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun TournamentsStrip() {
        val comps = buildList {
            add(Triple(L10n.text(lang, "ودية", "Friendly"), Icons.Default.SportsSoccer, EmeraldFloodlight) to { showFriendlyDialog = true })
            add(Triple(L10n.text(lang, "الكأس المحلي", "Domestic Cup"), Icons.Default.EmojiEvents, ChampionshipGold) to { vm.startCupMatch("DOMESTIC_CUP"); onNavigateToMatch() })
            add(Triple(L10n.text(lang, "دوري الأبطال", "Champions"), Icons.Default.Public, SkyCyan) to { vm.startCupMatch("CONTINENTAL"); onNavigateToMatch() })
            add(Triple(L10n.text(lang, "أندية العالم", "Club WC"), Icons.Default.Stadium, Color(0xFFA78BFA)) to { vm.startCupMatch("CLUB_WC"); onNavigateToMatch() })
            if (career.activeNationalTeamId != null) {
                add(Triple(L10n.text(lang, "كأس العالم", "World Cup"), Icons.Default.Flag, CrimsonRed) to { vm.startCupMatch("WORLD_CUP"); onNavigateToMatch() })
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ProSectionHeader(
                title = L10n.text(lang, "البطولات السريعة", "Competitions"),
                accentColor = ChampionshipGold,
                badgeText = "${comps.size}"
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(comps) { (meta, action) ->
                    val (label, icon, accent) = meta
                    Surface(
                        onClick = action,
                        color = PitchCardElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            Text(label, style = MaterialTheme.typography.labelLarge, color = ChalkWhite, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun UpcomingFixturesStrip() {
        if (activeClub == null) return
        val upcomingList = remember(career.fixtures, activeClub.id) {
            career.fixtures
                .filter { !it.isPlayed && (it.homeClubId == activeClub.id || it.awayClubId == activeClub.id) }
                .sortedBy { it.matchday }
                .take(5)
        }
        if (upcomingList.isEmpty()) return
        val clubMap = remember(career.clubs) { career.clubs.associateBy { it.id } }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                L10n.text(lang, "المباريات القادمة", "Upcoming"),
                style = MaterialTheme.typography.titleSmall,
                color = MutedSlate,
                fontWeight = FontWeight.Bold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(upcomingList, key = { it.id }) { fx ->
                    val isHomeFx = fx.homeClubId == activeClub.id
                    val opp = clubMap[if (isHomeFx) fx.awayClubId else fx.homeClubId]
                    Surface(
                        color = if (fx.isDerby) CrimsonDim.copy(alpha = 0.45f) else PitchCard,
                        border = BorderStroke(1.dp, if (fx.isDerby) ChampionshipGold.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.06f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.width(156.dp)
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (opp != null) {
                                ClubKitBadge(opp.primaryColorHex, opp.secondaryColorHex, opp.kitPattern, opp.shortName, size = 30.dp)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "MD${fx.matchday} • ${if (isHomeFx) "H" else "A"}${if (fx.isDerby) " ★" else ""}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = if (fx.isDerby) ChampionshipGold else MutedSlate
                                )
                                Text(
                                    if (lang == AppLanguage.ARABIC) opp?.nameAr ?: "" else opp?.nameEn ?: "",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChalkWhite,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun StandingsSnapshotCard() {
        if (activeLeague == null || activeLeague.standings.isEmpty()) return
        val clubMap = remember(career.clubs) { career.clubs.associateBy { it.id } }
        var showAllClubs by remember(activeLeague.id) { mutableStateOf(true) }
        val displayedRows = remember(activeLeague.standings, showAllClubs) {
            if (showAllClubs) activeLeague.standings else activeLeague.standings.take(6)
        }
        Surface(
            color = PitchCard,
            shape = RoundedCornerShape(18.dp),
            border = subtleBorder,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (lang == AppLanguage.ARABIC) activeLeague.nameAr else activeLeague.nameEn,
                            style = MaterialTheme.typography.titleSmall,
                            color = ChampionshipGold,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            L10n.text(
                                lang,
                                "${activeLeague.standings.size} فريق • الجولة ${activeLeague.currentMatchday}",
                                "${activeLeague.standings.size} clubs • MD ${activeLeague.currentMatchday}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = { showAllClubs = !showAllClubs },
                            color = EmeraldDim.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(0.8.dp, EmeraldFloodlight.copy(alpha = 0.4f)),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                if (showAllClubs) L10n.text(lang, "أعلى 6", "Top 6") else L10n.text(lang, "الكل (${activeLeague.standings.size})", "All (${activeLeague.standings.size})"),
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldFloodlight,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            onClick = onNavigateToWorld,
                            color = PitchCardElevated,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f)),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                L10n.text(lang, "العالم ›", "World ›"),
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyCyan,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                // Table header
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("#", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(22.dp))
                    Text(L10n.text(lang, "النادي", "Club"), style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.weight(1f))
                    Text(L10n.text(lang, "ل", "P"), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MutedSlate, modifier = Modifier.width(22.dp))
                    Text(L10n.text(lang, "ف", "W"), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MutedSlate, modifier = Modifier.width(22.dp))
                    Text(L10n.text(lang, "ت", "D"), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MutedSlate, modifier = Modifier.width(22.dp))
                    Text(L10n.text(lang, "خ", "L"), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MutedSlate, modifier = Modifier.width(22.dp))
                    Text(L10n.text(lang, "ف.أ", "GD"), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MutedSlate, modifier = Modifier.width(28.dp))
                    Text(L10n.text(lang, "ن", "Pts"), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = ChampionshipGold, fontWeight = FontWeight.Bold, modifier = Modifier.width(26.dp))
                }
                displayedRows.forEachIndexed { idx, row ->
                    val c = clubMap[row.clubId]
                    val isMine = row.clubId == activeClub?.id
                    val zoneColor = when {
                        idx == 0 -> ChampionshipGold
                        idx < activeLeague.promotionSpots || idx < 4 -> EmeraldFloodlight
                        idx >= activeLeague.standings.size - activeLeague.relegationSpots && activeLeague.relegationSpots > 0 -> CrimsonRed
                        else -> Color.Transparent
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isMine) EmeraldDim else if (idx % 2 == 1) Color.White.copy(alpha = 0.025f) else Color.Transparent),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.width(3.dp).fillMaxHeight().background(zoneColor))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${idx + 1}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = if (idx == 0) ChampionshipGold else if (zoneColor != Color.Transparent) zoneColor else MutedSlate,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(22.dp)
                            )
                            Text(
                                if (lang == AppLanguage.ARABIC) c?.nameAr ?: "" else c?.nameEn ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isMine) EmeraldFloodlight else ChalkWhite,
                                fontWeight = if (isMine) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text("${row.played}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MutedSlate, modifier = Modifier.width(22.dp))
                            Text("${row.won}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = ChalkWhite.copy(alpha = 0.85f), modifier = Modifier.width(22.dp))
                            Text("${row.drawn}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MutedSlate, modifier = Modifier.width(22.dp))
                            Text("${row.lost}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MutedSlate, modifier = Modifier.width(22.dp))
                            val gdText = if (row.goalDifference > 0) "+${row.goalDifference}" else "${row.goalDifference}"
                            Text(
                                gdText,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = if (row.goalDifference > 0) EmeraldFloodlight.copy(alpha = 0.9f) else if (row.goalDifference < 0) CrimsonRed.copy(alpha = 0.85f) else MutedSlate,
                                modifier = Modifier.width(28.dp)
                            )
                            Text(
                                "${row.points}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = if (isMine) EmeraldFloodlight else ChalkWhite,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.width(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun KeyStarsAndExtras() {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (activeClub != null) {
                val squadStars = remember(career.players, activeClub.id) {
                    career.players.filter { it.clubId == activeClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
                }
                val bestOvr = remember(squadStars) { squadStars.maxByOrNull { it.overall } }
                val topScorer = remember(squadStars) { squadStars.maxByOrNull { it.seasonGoals * 3 + it.seasonAssists } }
                val spotlight = remember(bestOvr, topScorer) { listOfNotNull(bestOvr, topScorer).distinctBy { it.id } }
                if (spotlight.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        spotlight.forEach { star ->
                            Surface(
                                color = PitchCard,
                                shape = RoundedCornerShape(16.dp),
                                border = subtleBorder,
                                onClick = { inspectStarPlayer = star },
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PlayerAvatarPortrait(
                                        player = star,
                                        primaryClubHex = activeClub.primaryColorHex,
                                        secondaryClubHex = activeClub.secondaryColorHex,
                                        size = 40.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            star.name.substringAfterLast(" "),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ChalkWhite,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "OVR ${star.overall} • ${star.seasonGoals}G",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = EmeraldFloodlight
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (activeClub != null && expiringPlayers.isNotEmpty()) {
                Surface(
                    color = PitchCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            L10n.text(lang, "عقود قريبة من الانتهاء", "Expiring Contracts"),
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampionshipGold,
                            fontWeight = FontWeight.Bold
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

            // Dressing Room
            Surface(color = PitchCard, shape = RoundedCornerShape(16.dp), border = subtleBorder, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(L10n.text(lang, "غرفة الملابس", "Dressing Room"), style = MaterialTheme.typography.titleSmall, color = ChalkWhite, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { vm.hostDressingRoomEvent("BIRTHDAY") }, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp)) {
                            Text(L10n.text(lang, "حفلة", "Party"), maxLines = 1)
                        }
                        OutlinedButton(onClick = { vm.hostDressingRoomEvent("MEETING") }, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp)) {
                            Text(L10n.text(lang, "اجتماع", "Bond"), maxLines = 1)
                        }
                        OutlinedButton(onClick = onNavigateToExtras, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp)) {
                            Text(L10n.text(lang, "النادي", "Club"), maxLines = 1)
                        }
                    }
                }
            }

            if (activeClub != null && CareerEngine.isClubLowOnFunds(activeClub)) {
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

            if (career.news.isNotEmpty()) {
                Surface(
                    color = PitchCard,
                    shape = RoundedCornerShape(16.dp),
                    border = subtleBorder,
                    onClick = { showInboxSheet = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(L10n.text(lang, "آخر الأخبار", "Headlines"), style = MaterialTheme.typography.titleSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                            Text(L10n.text(lang, "الرسائل ›", "Inbox ›"), style = MaterialTheme.typography.labelSmall, color = SkyCyan)
                        }
                        career.news.take(3).forEach { n ->
                            val badgeColor = when (n.category.uppercase()) {
                                "BOARD" -> ChampionshipGold
                                "TRAINING" -> EmeraldFloodlight
                                "SPONSOR" -> SkyCyan
                                "YOUTH" -> Color(0xFFA78BFA)
                                else -> MutedSlate
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = badgeColor.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(5.dp),
                                    border = BorderStroke(0.6.dp, badgeColor.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        n.category.ifBlank { "NEWS" }.take(6).uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = badgeColor,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    if (lang == AppLanguage.ARABIC) n.headlineAr else n.headlineEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChalkWhite.copy(alpha = 0.88f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val calendarInfo = remember(career.currentWeek) { CareerEngine.getSeasonCalendar(career.currentWeek) }
    val tickerHeadlines = remember(
        lang,
        career.currentWeek,
        career.inbox.size,
        career.inbox.firstOrNull()?.id,
        activeClub?.id,
        activeClub?.boardSatisfaction,
        activeClub?.fanHappiness,
        nextFixture?.id,
        career.manager.stats.trophies
    ) {
        buildList {
            if (nextFixture?.isFinal == true) {
                add(
                    L10n.text(
                        lang,
                        "ليلة النهائي الكبرى • ${nextFixture.competitionNameAr}",
                        "Championship Final Night • ${nextFixture.competitionNameEn}"
                    )
                )
            } else if (nextFixture?.isDerby == true) {
                add(
                    L10n.text(
                        lang,
                        "أجواء ديربي مشتعلة • الجولة ${nextFixture.matchday}",
                        "Derby Atmosphere Heating Up • Matchday ${nextFixture.matchday}"
                    )
                )
            }
            career.inbox.firstOrNull { !it.isRead }?.let { msg ->
                add(L10n.text(lang, "عاجل: ${msg.titleAr}", "Inbox: ${msg.titleEn}"))
            }
            add(L10n.text(lang, calendarInfo.windowLabelAr, calendarInfo.windowLabelEn))
            activeClub?.let { club ->
                val boardMood = when {
                    club.boardSatisfaction >= 78 -> L10n.text(lang, "ثقة الإدارة مرتفعة (${club.boardSatisfaction}%)", "Board confidence high (${club.boardSatisfaction}%)")
                    club.boardSatisfaction >= 50 -> L10n.text(lang, "الإدارة تتابع النتائج (${club.boardSatisfaction}%)", "Board monitoring results (${club.boardSatisfaction}%)")
                    else -> L10n.text(lang, "تحذير: ضغط إداري (${club.boardSatisfaction}%)", "Alert: Board pressure (${club.boardSatisfaction}%)")
                }
                add("$boardMood • ${L10n.text(lang, "الجمهور ${club.fanHappiness}%", "Fans ${club.fanHappiness}%")}")
                add(L10n.text(lang, "هدف الموسم: ${club.boardExpectationAr}", "Season target: ${club.boardExpectationEn}"))
            }
            if (career.manager.stats.trophies > 0) {
                add(
                    L10n.text(
                        lang,
                        "مسيرة كابيتانو: ${career.manager.stats.trophies} ألقاب رسمية في خزينتك",
                        "Capitano Career: ${career.manager.stats.trophies} official trophies won"
                    )
                )
            }
        }
    }
    val tickerAccent = when {
        nextFixture?.isFinal == true -> ChampionshipGold
        nextFixture?.isDerby == true -> CrimsonRed
        calendarInfo.isDeadlineDay -> CrimsonRed
        calendarInfo.isWindowOpen -> EmeraldFloodlight
        else -> SkyCyan
    }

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
            currentWeek = career.currentWeek,
            onOpenSettings = onOpenSettings
        )

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val isWide = maxWidth >= 720.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LazyColumn(modifier = Modifier.weight(1.2f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            BroadcastNewsTicker(
                                badge = L10n.text(lang, "مباشر", "LIVE"),
                                headlines = tickerHeadlines,
                                accentColor = tickerAccent,
                                modifier = Modifier.testTag("dashboard_news_ticker")
                            )
                        }
                        if (career.isSacked || activeClub == null) item { UnemployedBanner() }
                        if (activeClub != null) item { NextMatchHeroCard() }
                        item { TournamentsStrip() }
                        if (activeClub != null) item { UpcomingFixturesStrip() }
                    }
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (activeClub != null) item { SeasonStatusCard() }
                        item { QuickActionsGrid() }
                        item { ManagerAndInboxCard() }
                        item { StandingsSnapshotCard() }
                        item { KeyStarsAndExtras() }
                    }
                }
            } else {
                // Zero-Scroll Native Sports Cockpit on Phones
                val rank = activeLeague?.standings?.indexOfFirst { it.clubId == activeClub?.id }?.takeIf { it >= 0 }?.plus(1) ?: 1
                val playedMd = (activeLeague?.currentMatchday ?: 1) - 1
                val totalMd = activeLeague?.totalMatchdays ?: 34
                val userRow = activeLeague?.standings?.firstOrNull { it.clubId == activeClub?.id }

                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Pinned 4-Tile Club Telemetry Strip
                    if (activeClub != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            DashboardStatTile(L10n.text(lang, "الترتيب", "Rank"), "#$rank", ChampionshipGold, Modifier.weight(1f))
                            DashboardStatTile(L10n.text(lang, "الإدارة", "Board"), "${activeClub.boardSatisfaction}%", SkyCyan, Modifier.weight(1f))
                            DashboardStatTile(L10n.text(lang, "الجمهور", "Fans"), "${activeClub.fanHappiness}%", EmeraldFloodlight, Modifier.weight(1f))
                            DashboardStatTile(L10n.text(lang, "الجولة", "MD"), "$playedMd/$totalMd", ChalkWhite, Modifier.weight(1f))
                        }
                        if (userRow != null && userRow.form.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    L10n.text(lang, "الهدف: ${activeClub.boardExpectationAr}", "Target: ${activeClub.boardExpectationEn}"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                FormStripDots(form = userRow.form)
                            }
                        }
                    }

                    // 4-Pill Cockpit Switcher
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            0 to L10n.text(lang, "المباراة", "Match"),
                            1 to L10n.text(lang, "النادي", "Club"),
                            2 to L10n.text(lang, "البطولات", "Cups"),
                            3 to L10n.text(lang, "الأخبار", "Pulse")
                        ).forEach { (idx, label) ->
                            val selected = cockpitTab == idx
                            Surface(
                                onClick = { cockpitTab = idx },
                                color = if (selected) EmeraldDim else PitchCard,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (selected) EmeraldFloodlight else Color.White.copy(alpha = 0.08f)),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("cockpit_tab_$idx")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) EmeraldFloodlight else MutedSlate,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Fixed-Viewport Cockpit Pane (Zero Endless Scroll!)
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (cockpitTab) {
                            0 -> Column(
                                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BroadcastNewsTicker(
                                    badge = L10n.text(lang, "مباشر", "LIVE"),
                                    headlines = tickerHeadlines,
                                    accentColor = tickerAccent,
                                    modifier = Modifier.testTag("dashboard_news_ticker")
                                )
                                if (career.isSacked || activeClub == null) UnemployedBanner()
                                if (activeClub != null) NextMatchHeroCard()
                            }

                            1 -> Column(
                                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                QuickActionsGrid()
                                ManagerAndInboxCard()
                                if (activeClub != null && CareerEngine.isClubLowOnFunds(activeClub)) {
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
                                Surface(color = PitchCard, shape = RoundedCornerShape(16.dp), border = subtleBorder, modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedButton(onClick = { vm.hostDressingRoomEvent("BIRTHDAY") }, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp)) {
                                            Text(L10n.text(lang, "حفلة", "Party"), maxLines = 1)
                                        }
                                        OutlinedButton(onClick = { vm.hostDressingRoomEvent("MEETING") }, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp)) {
                                            Text(L10n.text(lang, "اجتماع", "Bond"), maxLines = 1)
                                        }
                                        OutlinedButton(onClick = onNavigateToExtras, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp)) {
                                            Text(L10n.text(lang, "المالية", "Club"), maxLines = 1)
                                        }
                                    }
                                }
                            }

                            2 -> Column(
                                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Trophy Cabinet hero banner
                                Surface(
                                    color = PitchCard,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth().height(76.dp)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        CinematicPhotoBackdrop(
                                            drawableRes = R.drawable.img_trophy_cabinet_1797296945509,
                                            contentDescription = L10n.text(lang, "خزانة البطولات", "Trophy cabinet"),
                                            scrimTopAlpha = 0.42f,
                                            scrimBottomAlpha = 0.86f,
                                            tintAccent = Color(0xFF1F1606),
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(
                                                    L10n.text(lang, "البطولات والكؤوس", "Cups & Glory"),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = ChampionshipGold,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                                val seasonStr = "${2025 + career.seasonNumber}/${((26 + career.seasonNumber) % 100).toString().padStart(2, '0')}"
                                                Text(
                                                    L10n.text(lang, "موسم $seasonStr • كل المسابقات العالمية", "Season $seasonStr • Global Knockout Stages"),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ChalkWhite.copy(alpha = 0.82f)
                                                )
                                            }
                                            Surface(
                                                color = PitchObsidian.copy(alpha = 0.72f),
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.5f))
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(16.dp))
                                                    Text(
                                                        "${manager.stats.trophies}",
                                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                                        color = ChampionshipGold,
                                                        fontWeight = FontWeight.ExtraBold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                // Clean 2-col Cup Grid (no horizontal scroll needed!)
                                val comps = buildList {
                                    add(Triple(L10n.text(lang, "مباراة ودية", "Friendly"), Icons.Default.SportsSoccer, EmeraldFloodlight) to { showFriendlyDialog = true })
                                    add(Triple(L10n.text(lang, "الكأس المحلي", "Domestic Cup"), Icons.Default.EmojiEvents, ChampionshipGold) to { vm.startCupMatch("DOMESTIC_CUP"); onNavigateToMatch() })
                                    add(Triple(L10n.text(lang, "دوري الأبطال", "Champions"), Icons.Default.Public, SkyCyan) to { vm.startCupMatch("CONTINENTAL"); onNavigateToMatch() })
                                    add(Triple(L10n.text(lang, "أندية العالم", "Club WC"), Icons.Default.Stadium, Color(0xFFA78BFA)) to { vm.startCupMatch("CLUB_WC"); onNavigateToMatch() })
                                    if (career.activeNationalTeamId != null) {
                                        add(Triple(L10n.text(lang, "كأس العالم", "World Cup"), Icons.Default.Flag, CrimsonRed) to { vm.startCupMatch("WORLD_CUP"); onNavigateToMatch() })
                                    }
                                }
                                comps.chunked(2).forEach { pair ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        pair.forEach { (meta, action) ->
                                            val (label, icon, accent) = meta
                                            Surface(
                                                onClick = action,
                                                color = PitchCardElevated,
                                                shape = RoundedCornerShape(14.dp),
                                                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                                                modifier = Modifier.weight(1f).height(54.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                                                    Text(label, style = MaterialTheme.typography.labelLarge, color = ChalkWhite, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                                if (activeClub != null) {
                                    val upcomingList = remember(career.fixtures, activeClub.id) {
                                        career.fixtures
                                            .filter { !it.isPlayed && (it.homeClubId == activeClub.id || it.awayClubId == activeClub.id) }
                                            .sortedBy { it.matchday }
                                            .take(5)
                                    }
                                    val clubMap = remember(career.clubs) { career.clubs.associateBy { it.id } }
                                    Text(
                                        L10n.text(lang, "الجدول القادم", "Next Fixtures"),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MutedSlate,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        upcomingList.forEach { fx ->
                                            val isHomeFx = fx.homeClubId == activeClub.id
                                            val opp = clubMap[if (isHomeFx) fx.awayClubId else fx.homeClubId]
                                            Surface(
                                                color = if (fx.isDerby) CrimsonDim.copy(alpha = 0.45f) else PitchCard,
                                                border = BorderStroke(1.dp, if (fx.isDerby) ChampionshipGold.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.06f)),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                                                ) {
                                                    if (opp != null) {
                                                        ClubKitBadge(opp.primaryColorHex, opp.secondaryColorHex, opp.kitPattern, opp.shortName, size = 28.dp)
                                                    }
                                                    Text(
                                                        if (lang == AppLanguage.ARABIC) opp?.nameAr ?: "" else opp?.nameEn ?: "",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = ChalkWhite,
                                                        fontWeight = FontWeight.SemiBold,
                                                        modifier = Modifier.weight(1f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        "MD${fx.matchday} • ${if (isHomeFx) "H" else "A"}${if (fx.isDerby) " ★" else ""}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                                        color = if (fx.isDerby) ChampionshipGold else MutedSlate
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            else -> Column(
                                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StandingsSnapshotCard()
                                if (activeClub != null) {
                                    val squadStars = remember(career.players, activeClub.id) {
                                        career.players.filter { it.clubId == activeClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
                                    }
                                    val bestOvr = remember(squadStars) { squadStars.maxByOrNull { it.overall } }
                                    val topScorer = remember(squadStars) { squadStars.maxByOrNull { it.seasonGoals * 3 + it.seasonAssists } }
                                    val spotlight = remember(bestOvr, topScorer) { listOfNotNull(bestOvr, topScorer).distinctBy { it.id } }
                                    if (spotlight.isNotEmpty()) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            spotlight.forEach { star ->
                                                Surface(
                                                    color = PitchCard,
                                                    shape = RoundedCornerShape(14.dp),
                                                    border = subtleBorder,
                                                    onClick = { inspectStarPlayer = star },
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Row(modifier = Modifier.padding(9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        PlayerAvatarPortrait(star, activeClub.primaryColorHex, activeClub.secondaryColorHex, size = 34.dp)
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(star.name.substringAfterLast(" "), style = MaterialTheme.typography.labelLarge, color = ChalkWhite, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                            Text("OVR ${star.overall} • ${star.seasonGoals}G", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = EmeraldFloodlight)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                if (career.news.isNotEmpty()) {
                                    Surface(
                                        color = PitchCard,
                                        shape = RoundedCornerShape(16.dp),
                                        border = subtleBorder,
                                        onClick = { showInboxSheet = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text(L10n.text(lang, "آخر الأخبار", "Headlines"), style = MaterialTheme.typography.titleSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                                                Text(L10n.text(lang, "الرسائل ›", "Inbox ›"), style = MaterialTheme.typography.labelSmall, color = SkyCyan)
                                            }
                                            career.news.take(3).forEach { n ->
                                                val badgeColor = when (n.category.uppercase()) {
                                                    "BOARD" -> ChampionshipGold
                                                    "TRAINING" -> EmeraldFloodlight
                                                    "SPONSOR" -> SkyCyan
                                                    "YOUTH" -> Color(0xFFA78BFA)
                                                    else -> MutedSlate
                                                }
                                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                                    Surface(color = badgeColor.copy(alpha = 0.16f), shape = RoundedCornerShape(5.dp), border = BorderStroke(0.6.dp, badgeColor.copy(alpha = 0.45f))) {
                                                        Text(n.category.ifBlank { "NEWS" }.take(6).uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = badgeColor, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                                    }
                                                    Text(if (lang == AppLanguage.ARABIC) n.headlineAr else n.headlineEn, style = MaterialTheme.typography.bodySmall, color = ChalkWhite.copy(alpha = 0.88f), maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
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
        }
    }
}

@Composable
private fun DashboardStatTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        color = PitchObsidian.copy(alpha = 0.65f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSlate, maxLines = 1)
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
    val activeClub = career.clubs.firstOrNull { it.id == career.activeClubId }
    val oppCoach = oppClub?.aiManagerName ?: "Rival Manager"
    val oppName = if (lang == AppLanguage.ARABIC) oppClub?.nameAr ?: "المنافس" else oppClub?.nameEn ?: "Opponent"
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        containerColor = PitchCardElevated,
        dismissButton = { TextButton(onClick = onDismiss) { Text(L10n.text(lang, "إغلاق", "Skip")) } },
        title = { Text(L10n.text(lang, "المؤتمر الصحفي — $oppName", "Press Conference — $oppName"), color = ChampionshipGold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, ChampionshipGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                ) {
                    CinematicPhotoBackdrop(
                        drawableRes = R.drawable.img_press_conference_two_1798275787748,
                        contentDescription = "Two-person football press conference",
                        scrimTopAlpha = 0.12f,
                        scrimBottomAlpha = 0.72f,
                        modifier = Modifier.fillMaxSize()
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            L10n.text(lang, "الصحافة تسألك عن $oppCoach", "Journalist asks about $oppCoach"),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(color = PitchObsidian.copy(alpha = 0.85f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                L10n.text(lang, "الجمهور ${activeClub?.fanHappiness ?: 70}%", "Fans ${activeClub?.fanHappiness ?: 70}%"),
                                style = MaterialTheme.typography.labelSmall,
                                color = if ((activeClub?.fanHappiness ?: 70) >= 60) EmeraldFloodlight else CrimsonRed,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (activeClub != null) {
                    Surface(
                        color = PitchObsidian,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.35f))
                    ) {
                        Text(
                            "🎯 ${if (lang == AppLanguage.ARABIC) activeClub.boardExpectationAr else activeClub.boardExpectationEn}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SkyCyan,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                Text(
                    L10n.text(lang, "ردك يحدد علاقتك بالجماهير والإدارة:", "Your tone directly shifts fan respect & board trust:"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate
                )
                Button(
                    onClick = { onAnswer("RESPECT_FANS") },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldFloodlight, contentColor = Color(0xFF042112)),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(L10n.text(lang, "احترام الجمهور وشكرهم (+احترام عالٍ)", "Respect & Thank Fans (+High Respect)"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                FilledTonalButton(onClick = { onAnswer("CONFIDENT") }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text(L10n.text(lang, "ثقة بالفريق واللاعبين (+معنويات)", "Back the Squad (+Morale)"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(onClick = { onAnswer("MIND_GAMES") }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text(L10n.text(lang, "حرب نفسية مع الخصم (جرأة وتحدٍ)", "Mind Games vs Rival (Bold)"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = { onAnswer("ANGRY_FANS") },
                    border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonRed),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(L10n.text(lang, "انتقاد غاضب للجماهير (يُغضب الجمهور!)", "Lash Out at Fans (Angers Crowd!)"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    )
}

@Composable
private fun ManagerProfileDialog(lang: AppLanguage, career: CareerSaveState, vm: GameViewModel, onDismiss: () -> Unit) {
    val m = career.manager
    val currentClub = career.clubs.firstOrNull { it.id == career.activeClubId }
    var showResignDialog by remember { mutableStateOf(false) }
    val nextLic = when (m.license) {
        CoachingLicense.NONE -> CoachingLicense.C
        CoachingLicense.C -> CoachingLicense.B
        CoachingLicense.B -> CoachingLicense.A
        CoachingLicense.A -> CoachingLicense.PRO
        CoachingLicense.PRO -> null
    }
    val winPct = if (m.stats.matches > 0) (m.stats.wins * 100 / m.stats.matches) else 0
    val canUpgradeLic = nextLic != null && m.stats.wins >= nextLic.requiredWins && m.personalBank >= nextLic.upgradeCost

    if (showResignDialog && currentClub != null) {
        AlertDialog(
            onDismissRequest = { showResignDialog = false },
            title = { Text(L10n.text(lang, "تأكيد الاستقالة", "Confirm Resignation")) },
            text = {
                Text(
                    L10n.text(
                        lang,
                        "هل تريد تقديم استقالتك من تدريب ${currentClub.nameAr}؟ ستصلك عروض أندية جديدة فوراً في قسم الوظائف.",
                        "Resign from ${currentClub.nameEn}? You will become a free agent with immediate offers in the Jobs Hub."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResignDialog = false
                        vm.resignFromClub()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = ChalkWhite)
                ) {
                    Text(L10n.text(lang, "استقالة", "Resign"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResignDialog = false }) {
                    Text(L10n.text(lang, "إلغاء", "Cancel"))
                }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(L10n.text(lang, "إغلاق", "Close")) } },
        title = { Text(L10n.text(lang, "ملف المدرب", "Manager Profile")) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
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
                    Text(L10n.text(lang, "السيرة الذاتية حسب المواسم", "Season-by-Season CV"), style = MaterialTheme.typography.titleMedium, color = SkyCyan)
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
                if (currentClub != null) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                    OutlinedButton(
                        onClick = { showResignDialog = true },
                        border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            L10n.text(lang, "تقديم استقالة من ${currentClub.nameAr}", "Resign from ${currentClub.nameEn}"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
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
                            L10n.text(lang, "المتوقع: ${oppFormation.code} • ${oppGamePlan.labelAr}", "Expected: ${oppFormation.code} • ${oppGamePlan.labelEn}"),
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
                Surface(color = PitchObsidian.copy(alpha = 0.7f), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(L10n.text(lang, "نقطة الضعف: $weakLineLabel", "Weakest Line: $weakLineLabel"), style = MaterialTheme.typography.labelMedium, color = ChampionshipGold)
                        if (starThreat != null) {
                            Text(
                                L10n.text(lang, "أخطر لاعب: ${starThreat.name} (${starThreat.position.code} • ${starThreat.overall})", "Key Threat: ${starThreat.name} (${starThreat.position.code} • ${starThreat.overall})"),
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
                Surface(color = EmeraldDim.copy(alpha = 0.6f), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.45f))) {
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
        dismissButton = { TextButton(onClick = onDismiss) { Text(L10n.text(lang, "إغلاق", "Close")) } },
        confirmButton = {
            Button(
                onClick = { onApplyCounterTactic(suggestedTactics) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldFloodlight, contentColor = Color(0xFF042112)),
                modifier = Modifier.testTag("apply_counter_tactic_btn")
            ) {
                Text(L10n.text(lang, "طبّق التكتيك", "Apply Counter"), fontWeight = FontWeight.Bold)
            }
        }
    )
}
