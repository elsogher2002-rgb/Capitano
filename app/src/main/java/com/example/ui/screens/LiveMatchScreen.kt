package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.*
import com.example.engine.CareerEngine
import com.example.localization.AppLanguage
import com.example.localization.L10n
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.components.BroadcastStatComparisonRow
import com.example.ui.components.ClubKitBadge
import com.example.ui.components.PlayerAvatarPortrait
import com.example.ui.components.StatBarRow
import com.example.ui.theme.*
import com.example.util.SponsorAdHelper
import com.example.viewmodel.GameViewModel
import kotlin.math.hypot

@Composable
fun LiveMatchScreen(
    lang: AppLanguage,
    career: CareerSaveState,
    live: LiveMatchState,
    speed: Int,
    isPaused: Boolean,
    cameraMode: CameraViewMode,
    commentator: CommentatorStyle,
    vm: GameViewModel,
    onMatchFinished: () -> Unit
) {
    var bottomTab by remember { mutableIntStateOf(0) }
    var outSubId by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val postMatchAdClaimed by vm.postMatchAdClaimed.collectAsStateWithLifecycle()
    val activeClub = remember(career.activeClubId, career.clubs) {
        career.clubs.firstOrNull { it.id == career.activeClubId }
    }
    val homeClub = remember(live.homeClubId, career.clubs) {
        career.clubs.firstOrNull { it.id == live.homeClubId }
    }
    val awayClub = remember(live.awayClubId, career.clubs) {
        career.clubs.firstOrNull { it.id == live.awayClubId }
    }
    val oppClubId = if (live.isUserHome) live.awayClubId else live.homeClubId
    val oppClub = if (live.isUserHome) awayClub else homeClub
    val userStarters = remember(career.tactics.starterIds, career.players) {
        val map = career.players.associateBy { it.id }
        career.tactics.starterIds.mapNotNull { map[it] }.ifEmpty {
            career.players.filter { it.clubId == career.activeClubId && it.youthTier == YouthTier.FIRST_TEAM }.take(11)
        }
    }
    var selectedPenShooterId by remember(live.fixtureId, live.penRound) {
        mutableStateOf(
            career.tactics.penaltyTakerId
                ?: userStarters.maxByOrNull { it.shooting }?.id
                ?: userStarters.firstOrNull()?.id.orEmpty()
        )
    }

    if (live.isPenaltyShootout && !live.isFinished) {
        val hPens = live.penHomeHistory.count { it }
        val aPens = live.penAwayHistory.count { it }
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            containerColor = PitchCardElevated,
            title = {
                Text(
                    L10n.text(lang, "ركلات الترجيح الحاسمة (الجولة ${live.penRound})", "Penalty Shootout (Round ${live.penRound})"),
                    color = ChampionshipGold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        color = PitchObsidian,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PitchBorder)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${live.homeName}: $hPens  |  ${live.awayName}: $aPens", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(
                                live.penHomeHistory.joinToString(" ") { if (it) "●" else "×" } + "   vs   " +
                                    live.penAwayHistory.joinToString(" ") { if (it) "●" else "×" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = SkyCyan
                            )
                        }
                    }
                    Text(L10n.text(lang, "اختر اللاعب المسدد:", "Pick Penalty Taker:"), style = MaterialTheme.typography.labelLarge, color = MutedSlate)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(userStarters.take(6)) { p ->
                            FilterChip(
                                selected = selectedPenShooterId == p.id,
                                onClick = { selectedPenShooterId = p.id },
                                label = { Text("${p.name.substringAfterLast(" ")} (SH ${p.shooting})") }
                            )
                        }
                    }
                    Text(L10n.text(lang, "اختر زاوية التسديد:", "Aim Your Kick:"), style = MaterialTheme.typography.labelLarge, color = SkyCyan)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("LEFT" to L10n.text(lang, "يسار", "Left"), "CENTER" to L10n.text(lang, "منتصف", "Center"), "RIGHT" to L10n.text(lang, "يمين", "Right")).forEach { (dir, lbl) ->
                            Button(
                                onClick = { vm.takeLivePenaltyKick(selectedPenShooterId, dir) },
                                modifier = Modifier.weight(1f).height(48.dp).testTag("pen_shoot_${dir.lowercase()}")
                            ) {
                                Text(lbl, maxLines = 1)
                            }
                        }
                    }
                }
            }
        )
    }

    if (live.isHalfTime && !live.isFinished) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            containerColor = PitchCardElevated,
            title = { Text(L10n.text(lang, "استراحة ما بين الشوطين (45')", "Half-Time Dressing Room (45')"), color = ChalkWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${live.homeName} ${live.homeScore} - ${live.awayScore} ${live.awayName}",
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampionshipGold
                    )
                    Text(
                        L10n.text(
                            lang,
                            "الاستحواذ: ${live.homePossession}% - ${100 - live.homePossession}% • التسديدات: ${live.homeShots} - ${live.awayShots}",
                            "Possession: ${live.homePossession}% - ${100 - live.homePossession}% • Shots: ${live.homeShots} - ${live.awayShots}"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                    Button(onClick = { vm.resumeFromHalfTime("FIRE_UP") }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text(L10n.text(lang, "تحفيز ناري (+15% حماس)", "Fire Them Up (+15% Morale)"))
                    }
                    OutlinedButton(onClick = { vm.resumeFromHalfTime("CALM_FOCUS") }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text(L10n.text(lang, "تركيز تكتيكي وهدوء", "Calm Tactical Focus"))
                    }
                    OutlinedButton(onClick = { vm.resumeFromHalfTime("KEEP_SHAPE") }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text(L10n.text(lang, "حافظ على الانضباط الدفاعي", "Hold Defensive Shape"))
                    }
                }
            }
        )
    }

    val minuteLabel = when {
        live.isFinished -> "FT"
        live.minute > 90 -> "90+${live.minute - 90}'"
        else -> "${live.minute}'"
    }

    // Landscape Broadcast Split View
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // LEFT PANE (56%): Scoreboard + Controls + Live Broadcast Pitch + Touchline Shouts + Commentary
        Column(
            modifier = Modifier.weight(1.28f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // TV Broadcast Scoreboard HUD
            Card(
                colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, if (live.isDerby || live.isFinal) ChampionshipGold else PitchBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PitchObsidian.copy(alpha = 0.72f))
                            .padding(horizontal = 12.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (lang == AppLanguage.ARABIC) live.competitionNameAr else live.competitionNameEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = SkyCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (live.isFinal) {
                                Text("FINAL", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                            } else if (live.isDerby) {
                                Text("DERBY", style = MaterialTheme.typography.labelSmall, color = CrimsonRed, fontWeight = FontWeight.Bold)
                            }
                            if (live.minute >= 89 && !live.isFinished) {
                                Text("+${live.addedTimeMinutes}'", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                            }
                            Text(live.stadiumName, style = MaterialTheme.typography.labelSmall, color = MutedSlate, maxLines = 1)
                        }
                    }
                    val homeDisplayName = if (lang == AppLanguage.ARABIC) homeClub?.nameAr ?: live.homeName else homeClub?.nameEn ?: live.homeName
                    val awayDisplayName = if (lang == AppLanguage.ARABIC) awayClub?.nameAr ?: live.awayName else awayClub?.nameEn ?: live.awayName
                    val homeYellows = remember(live.events) { live.events.count { it.isHome && it.type == MatchEventType.YELLOW_CARD } }
                    val homeReds = remember(live.events) { live.events.count { it.isHome && (it.type == MatchEventType.RED_CARD || it.type == MatchEventType.VAR_RED_UPGRADE) } }
                    val awayYellows = remember(live.events) { live.events.count { !it.isHome && it.type == MatchEventType.YELLOW_CARD } }
                    val awayReds = remember(live.events) { live.events.count { !it.isHome && (it.type == MatchEventType.RED_CARD || it.type == MatchEventType.VAR_RED_UPGRADE) } }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            if (homeClub != null) {
                                ClubKitBadge(homeClub.primaryColorHex, homeClub.secondaryColorHex, homeClub.kitPattern, homeClub.shortName, size = 28.dp)
                            } else {
                                Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(Color(live.homeColorHex)))
                            }
                            Spacer(Modifier.width(7.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(homeDisplayName, style = MaterialTheme.typography.titleMedium, color = ChalkWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (homeYellows > 0 || homeReds > 0) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                                        repeat(homeYellows.coerceAtMost(4)) {
                                            Box(modifier = Modifier.size(width = 6.dp, height = 8.dp).clip(RoundedCornerShape(1.5.dp)).background(ChampionshipGold))
                                        }
                                        repeat(homeReds.coerceAtMost(3)) {
                                            Box(modifier = Modifier.size(width = 6.dp, height = 8.dp).clip(RoundedCornerShape(1.5.dp)).background(CrimsonRed))
                                        }
                                    }
                                }
                            }
                        }
                        Surface(
                            color = PitchObsidian,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.55f))
                        ) {
                            Text(
                                "${live.homeScore} - ${live.awayScore}",
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = ChampionshipGold,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End, modifier = Modifier.weight(1f)) {
                            Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                                Text(awayDisplayName, style = MaterialTheme.typography.titleMedium, color = ChalkWhite, textAlign = TextAlign.End, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (awayYellows > 0 || awayReds > 0) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                                        repeat(awayYellows.coerceAtMost(4)) {
                                            Box(modifier = Modifier.size(width = 6.dp, height = 8.dp).clip(RoundedCornerShape(1.5.dp)).background(ChampionshipGold))
                                        }
                                        repeat(awayReds.coerceAtMost(3)) {
                                            Box(modifier = Modifier.size(width = 6.dp, height = 8.dp).clip(RoundedCornerShape(1.5.dp)).background(CrimsonRed))
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.width(7.dp))
                            if (awayClub != null) {
                                ClubKitBadge(awayClub.primaryColorHex, awayClub.secondaryColorHex, awayClub.kitPattern, awayClub.shortName, size = 28.dp)
                            } else {
                                Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(Color(live.awayColorHex)))
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(color = GoldContainer, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                "كابيتانو",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampionshipGold,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        val isFergieTime = !live.isFinished && live.minute >= 85 && kotlin.math.abs(live.homeScore - live.awayScore) <= 1
                        Surface(
                            color = if (isFergieTime) CrimsonRed else EmeraldDim,
                            shape = RoundedCornerShape(8.dp),
                            border = if (isFergieTime) BorderStroke(1.dp, ChampionshipGold) else null
                        ) {
                            Text(
                                minuteLabel,
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = if (isFergieTime) Color.White else EmeraldFloodlight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Speed, Camera & Mentality Bar
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                item {
                    FilledTonalIconButton(onClick = { vm.toggleMatchPause() }) {
                        Icon(if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause, contentDescription = "Pause", modifier = Modifier.size(20.dp))
                    }
                }
                items(listOf(1, 2, 4)) { sp ->
                    FilterChip(selected = speed == sp, onClick = { vm.setMatchSpeed(sp) }, label = { Text("${sp}x") })
                }
                items(CameraViewMode.entries) { cam ->
                    FilterChip(selected = cameraMode == cam, onClick = { vm.setCameraMode(cam) }, label = { Text(cam.name.removePrefix("VIEW_")) })
                }
                items(MatchMentality.entries) { m ->
                    FilterChip(
                        selected = live.mentality == m,
                        onClick = { vm.setMatchMentality(m) },
                        label = { Text(if (lang == AppLanguage.ARABIC) m.labelAr else m.labelEn) }
                    )
                }
                if (!live.isFinished) {
                    item {
                        Button(
                            onClick = { vm.quickSimCurrentOrNextMatch() },
                            colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = Color.Black),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(L10n.text(lang, "إنهاء", "Skip"))
                        }
                    }
                }
            }

            // Live Broadcast Atmosphere Ticker
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val weatherLabel = when (live.weather) {
                    WeatherType.CLEAR -> L10n.text(lang, "صحو", "Clear")
                    WeatherType.RAIN -> L10n.text(lang, "ممطر", "Rain")
                    WeatherType.HEAT -> L10n.text(lang, "حار", "Heat")
                    WeatherType.SNOW -> L10n.text(lang, "ثلج", "Snow")
                    WeatherType.HUMID -> L10n.text(lang, "رطب", "Humid")
                }
                Text(
                    "$weatherLabel • xG ${String.format("%.2f", live.homeXg)}-${String.format("%.2f", live.awayXg)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SkyCyan
                )
                if (oppClub != null) {
                    Surface(color = PitchCard, shape = RoundedCornerShape(6.dp), border = BorderStroke(1.dp, PitchBorder)) {
                        Text(
                            if (lang == AppLanguage.ARABIC) oppClub.aiManagerStyle.labelAr else oppClub.aiManagerStyle.labelEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampionshipGold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { (live.crowdNoise / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = if (live.crowdNoise >= 90) ChampionshipGold else EmeraldFloodlight,
                    trackColor = PitchBorder
                )
                Text(
                    "${L10n.text(lang, "حماس", "Crowd")} ${live.crowdNoise}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (live.crowdNoise >= 90) ChampionshipGold else MutedSlate
                )
            }

            // Broadcast Live Pitch + Animated Broadcast Scorer / VAR Overlays
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                LivePitchCanvas(
                    live = live,
                    cameraMode = cameraMode,
                    isPaused = isPaused,
                    speed = speed,
                    modifier = Modifier.fillMaxSize()
                )

                val scorerPlayer = remember(live.lastGoalScorerId, career.players) {
                    career.players.firstOrNull { it.id == live.lastGoalScorerId }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = live.lastGoalBannerTimer > 0,
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp)
                ) {
                    val scorerClubColor = if (live.lastGoalIsHome) live.homeColorHex else live.awayColorHex
                    Surface(
                        color = PitchObsidian.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(16.dp),
                        shadowElevation = 12.dp,
                        border = BorderStroke(2.dp, ChampionshipGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (scorerPlayer != null) {
                                PlayerAvatarPortrait(
                                    player = scorerPlayer,
                                    primaryClubHex = scorerClubColor,
                                    secondaryClubHex = 0xFFF5B82E,
                                    size = 46.dp
                                )
                            } else {
                                Icon(Icons.Default.SportsSoccer, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(28.dp))
                            }
                            Column {
                                Text(
                                    L10n.text(lang, "جوووووول! ${live.lastGoalMinute}'", "GOOOOOAL! ${live.lastGoalMinute}'"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampionshipGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    live.lastGoalScorerName.ifBlank { if (live.lastGoalIsHome) live.homeName else live.awayName },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChalkWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                if (live.lastGoalAssistName.isNotBlank()) {
                                    Text(
                                        L10n.text(lang, "صناعة: ${live.lastGoalAssistName}", "Assist: ${live.lastGoalAssistName}"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SkyCyan
                                    )
                                }
                            }
                            Surface(color = ChampionshipGold, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    "${live.homeScore} - ${live.awayScore}",
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = Color.Black,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = live.lastVarBannerTimer > 0 && live.lastGoalBannerTimer == 0,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp)
                ) {
                    Surface(
                        color = CrimsonRed,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, Color.White)
                    ) {
                        Text(
                            L10n.text(lang, "مراجعة تقنية الفيديو VAR", "VAR REVIEW DECISION"),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Always-visible Live Pressure & Momentum Ribbon under Pitch
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(PitchObsidian)
            ) {
                val midY = size.height / 2f
                drawLine(Color.White.copy(alpha = 0.22f), Offset(0f, midY), Offset(size.width, midY), 1f)
                val history = live.momentumHistory.takeLast(45)
                if (history.isNotEmpty()) {
                    val slotW = size.width / history.size.coerceAtLeast(30)
                    history.forEachIndexed { idx, mom ->
                        val barH = (kotlin.math.abs(mom) / 10f) * (size.height * 0.44f)
                        val top = if (mom >= 0) midY - barH else midY
                        val barColor = if (mom >= 0) EmeraldFloodlight else CrimsonRed
                        drawRect(barColor, Offset(idx * slotW, top), Size((slotW - 1.5f).coerceAtLeast(2f), barH.coerceAtLeast(2f)))
                    }
                }
            }

            // Touchline Shouts Bar (Real-time Coaching with active countdown!)
            if (!live.isFinished) {
                val shoutRemaining = (live.shoutExpiresMinute - live.minute).coerceAtLeast(0)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (live.activeShout != TouchlineShout.NONE && shoutRemaining > 0) {
                        item {
                            Surface(
                                color = EmeraldDim,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, EmeraldFloodlight)
                            ) {
                                Text(
                                    "${if (lang == AppLanguage.ARABIC) live.activeShout.labelAr else live.activeShout.labelEn} • ${shoutRemaining}'",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldFloodlight,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    items(TouchlineShout.entries.filter { it != TouchlineShout.NONE }) { shout ->
                        val active = live.activeShout == shout && live.minute <= live.shoutExpiresMinute
                        AssistChip(
                            onClick = { vm.issueTouchlineShout(shout) },
                            label = { Text(if (lang == AppLanguage.ARABIC) shout.labelAr else shout.labelEn) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (active) EmeraldDim else PitchCard,
                                labelColor = if (active) EmeraldFloodlight else ChalkWhite
                            )
                        )
                    }
                }
            }

            if (commentator != CommentatorStyle.MUTED) {
                Card(colors = CardDefaults.cardColors(containerColor = PitchCard), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = EmeraldFloodlight, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (lang == AppLanguage.ARABIC) live.commentaryLineAr else live.commentaryLineEn, style = MaterialTheme.typography.bodyMedium, color = ChalkWhite, maxLines = 2)
                    }
                }
            }
        }

        // RIGHT PANE (44%): Post-Match Summary + Events / Stats & Momentum / Live Ratings / Subs
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!live.isFinished && !live.flashDecisionResolved && live.flashDecisionPromptEn != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ChampionshipGold)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            if (lang == AppLanguage.ARABIC) live.flashDecisionPromptAr ?: "" else live.flashDecisionPromptEn,
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampionshipGold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = { vm.resolveLiveFlashDecision("PRESS") },
                                modifier = Modifier.weight(1f).height(48.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text(L10n.text(lang, "ضغط عالي", "Press"), maxLines = 1, style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = { vm.resolveLiveFlashDecision("COUNTER") },
                                modifier = Modifier.weight(1f).height(48.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text(L10n.text(lang, "مرتدات", "Counter"), maxLines = 1, style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = { vm.resolveLiveFlashDecision("LOCK") },
                                modifier = Modifier.weight(1f).height(48.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text(L10n.text(lang, "تأمين", "Lock"), maxLines = 1, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            } else if (!live.isFinished) {
                val userGoals = if (live.isUserHome) live.homeScore else live.awayScore
                val oppGoals = if (live.isUserHome) live.awayScore else live.homeScore
                val tiredStarter = career.tactics.starterIds.firstOrNull { (live.playerStamina[it] ?: 100) < 58 }
                val adviceText = when {
                    tiredStarter != null && live.subsUsed < 5 -> L10n.text(lang, "بدّل اللاعبين المنهكين", "Sub tired players")
                    userGoals < oppGoals && live.minute >= 55 -> L10n.text(lang, "تأخرنا — اضغط هجومياً", "Trailing — Attack now")
                    userGoals > oppGoals && live.minute >= 75 -> L10n.text(lang, "حافظ على التقدم", "Protect the lead")
                    else -> null
                }
                if (adviceText != null) {
                    Surface(
                        color = PitchCardElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().clickable {
                            when {
                                tiredStarter != null && live.subsUsed < 5 -> {
                                    outSubId = tiredStarter
                                    bottomTab = 3
                                }
                                userGoals < oppGoals && live.minute >= 55 -> {
                                    vm.setMatchMentality(MatchMentality.ATTACKING)
                                    vm.issueTouchlineShout(TouchlineShout.DEMAND_MORE)
                                }
                                else -> {
                                    vm.setMatchMentality(MatchMentality.DEFENSIVE)
                                    vm.issueTouchlineShout(TouchlineShout.TIGHTEN_UP)
                                }
                            }
                        }
                    ) {
                        Text(adviceText, style = MaterialTheme.typography.labelLarge, color = SkyCyan, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }

            if (live.isFinished) {
                val motmPlayer = remember(live.manOfTheMatch, career.players) {
                    career.players.firstOrNull { it.name == live.manOfTheMatch }
                }
                val userWon = if (live.isUserHome) live.homeScore > live.awayScore else live.awayScore > live.homeScore
                val isDraw = live.homeScore == live.awayScore
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (userWon) ChampionshipGold else if (isDraw) SkyCyan else CrimsonRed)
                ) {
                    Column(
                        modifier = Modifier
                            .background(Brush.verticalGradient(listOf(if (userWon) EmeraldDim else PitchCardElevated, PitchSurface)))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                L10n.text(lang, "نهاية المباراة", "FULL TIME"),
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampionshipGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (userWon) L10n.text(lang, "فوز", "WIN")
                                else if (isDraw) L10n.text(lang, "تعادل", "DRAW")
                                else L10n.text(lang, "خسارة", "LOSS"),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (userWon) EmeraldFloodlight else if (isDraw) SkyCyan else CrimsonRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (motmPlayer != null) {
                                PlayerAvatarPortrait(
                                    player = motmPlayer,
                                    primaryClubHex = if (motmPlayer.clubId == live.homeClubId) live.homeColorHex else live.awayColorHex,
                                    secondaryClubHex = 0xFFF5B82E,
                                    size = 42.dp
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${L10n.text(lang, "الأفضل:", "MOTM:")} ${live.manOfTheMatch}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampionshipGold
                                )
                                if (live.worstPlayerOfMatch.isNotBlank()) {
                                    Text(
                                        "${L10n.text(lang, "الأسوأ تقييماً:", "Lowest Rated:")} ${live.worstPlayerOfMatch}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrimsonRed
                                    )
                                }
                                Text(
                                    "xG ${String.format("%.2f", live.homeXg)}-${String.format("%.2f", live.awayXg)} • ${L10n.text(lang, "استحواذ", "Poss")} ${live.homePossession}%-${100 - live.homePossession}% • ${L10n.text(lang, "ركنيات", "Corners")} ${live.homeCorners}-${live.awayCorners}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SkyCyan
                                )
                            }
                        }
                        if (live.penaltyShootoutSummary != null) Text(live.penaltyShootoutSummary, color = Color.White, style = MaterialTheme.typography.labelLarge)
                        val goalEvents = remember(live.events) {
                            live.events.filter {
                                it.type == MatchEventType.GOAL ||
                                    it.type == MatchEventType.PENALTY_SCORED ||
                                    it.type == MatchEventType.FREE_KICK_GOAL
                            }
                        }
                        if (goalEvents.isNotEmpty()) {
                            Text(
                                goalEvents.joinToString(" • ") { "${it.playerName.substringAfterLast(" ")} ${it.minute}'" },
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldFloodlight,
                                maxLines = 2
                            )
                        }
                        Text(if (lang == AppLanguage.ARABIC) live.postMatchAnalysisAr else live.postMatchAnalysisEn, style = MaterialTheme.typography.bodyMedium, color = ChalkWhite)
                        val postGrant = CareerEngine.formatMoney(CareerEngine.computeSponsorGrant(activeClub))
                        OutlinedButton(
                            onClick = {
                                vm.markSponsorAdClicked(SponsorAdHelper.SOURCE_POST_MATCH)
                                if (!SponsorAdHelper.openSponsorAdInNewPage(context)) {
                                    vm.notify(L10n.text(lang, "تعذر فتح المتصفح", "Could not open browser"))
                                }
                            },
                            enabled = !postMatchAdClaimed,
                            border = BorderStroke(1.dp, if (postMatchAdClaimed) EmeraldFloodlight else ChampionshipGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("post_match_sponsor_ad_btn")
                        ) {
                            Icon(
                                if (postMatchAdClaimed) Icons.Default.CheckCircle else Icons.Default.CardGiftcard,
                                contentDescription = null,
                                tint = if (postMatchAdClaimed) EmeraldFloodlight else ChampionshipGold
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (postMatchAdClaimed) {
                                    L10n.text(lang, "تم الاستلام", "Claimed")
                                } else {
                                    L10n.text(lang, "منحة الراعي (+$postGrant)", "Sponsor (+$postGrant)")
                                },
                                color = if (postMatchAdClaimed) EmeraldFloodlight else ChampionshipGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = {
                                vm.finishLiveMatchAndApply()
                                onMatchFinished()
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("finish_match_continue_btn")
                        ) {
                            Text(L10n.text(lang, "حفظ النتيجة والمتابعة", "Confirm & Continue"))
                        }
                    }
                }
            }

            TabRow(
                selectedTabIndex = bottomTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = ChampionshipGold
            ) {
                Tab(selected = bottomTab == 0, onClick = { bottomTab = 0 }, text = { Text(L10n.text(lang, "الأحداث", "Events"), maxLines = 1) })
                Tab(selected = bottomTab == 1, onClick = { bottomTab = 1 }, text = { Text(L10n.text(lang, "إحصائيات", "Stats"), maxLines = 1) })
                Tab(selected = bottomTab == 2, onClick = { bottomTab = 2 }, text = { Text(L10n.text(lang, "التقييم", "Ratings"), maxLines = 1) })
                Tab(selected = bottomTab == 3, onClick = { bottomTab = 3 }, text = { Text(L10n.text(lang, "تبديل", "Subs ${live.subsUsed}/5"), maxLines = 1) })
            }

            val reversedEvents = remember(live.events) { live.events.reversed() }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (bottomTab) {
                    0 -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(reversedEvents) { ev ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = if (ev.isHighlight) PitchCardElevated else PitchCard),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (ev.isHighlight) ChampionshipGold.copy(alpha = 0.45f) else PitchBorder)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("${ev.minute}'", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold, modifier = Modifier.width(34.dp))
                                        Text(if (lang == AppLanguage.ARABIC) ev.textAr else ev.textEn, style = MaterialTheme.typography.bodyMedium, color = ChalkWhite)
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        val hCol = Color(live.homeColorHex)
                        val aCol = Color(live.awayColorHex)
                        Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            BroadcastStatComparisonRow(
                                label = L10n.text(lang, "الاستحواذ", "Possession"),
                                homeValue = live.homePossession.toFloat(),
                                awayValue = (100 - live.homePossession).toFloat(),
                                homeText = "${live.homePossession}%",
                                awayText = "${100 - live.homePossession}%",
                                homeColor = hCol,
                                awayColor = aCol
                            )
                            BroadcastStatComparisonRow(
                                label = L10n.text(lang, "الأهداف المتوقعة xG", "Expected Goals xG"),
                                homeValue = live.homeXg.coerceAtLeast(0.05f),
                                awayValue = live.awayXg.coerceAtLeast(0.05f),
                                homeText = String.format("%.2f", live.homeXg),
                                awayText = String.format("%.2f", live.awayXg),
                                homeColor = hCol,
                                awayColor = aCol
                            )
                            BroadcastStatComparisonRow(
                                label = L10n.text(lang, "التسديدات (على المرمى)", "Shots (On Target)"),
                                homeValue = live.homeShots.toFloat().coerceAtLeast(0.5f),
                                awayValue = live.awayShots.toFloat().coerceAtLeast(0.5f),
                                homeText = "${live.homeShots} (${live.homeShotsOnTarget})",
                                awayText = "${live.awayShots} (${live.awayShotsOnTarget})",
                                homeColor = hCol,
                                awayColor = aCol
                            )
                            BroadcastStatComparisonRow(
                                label = L10n.text(lang, "التمريرات", "Passes"),
                                homeValue = live.homePasses.toFloat().coerceAtLeast(1f),
                                awayValue = live.awayPasses.toFloat().coerceAtLeast(1f),
                                homeText = "${live.homePasses}",
                                awayText = "${live.awayPasses}",
                                homeColor = hCol,
                                awayColor = aCol
                            )
                            BroadcastStatComparisonRow(
                                label = L10n.text(lang, "الركنيات / الأخطاء", "Corners / Fouls"),
                                homeValue = live.homeCorners.toFloat().coerceAtLeast(0.5f),
                                awayValue = live.awayCorners.toFloat().coerceAtLeast(0.5f),
                                homeText = "${live.homeCorners}C • ${live.homeFouls}F",
                                awayText = "${live.awayCorners}C • ${live.awayFouls}F",
                                homeColor = hCol,
                                awayColor = aCol
                            )
                            BroadcastStatComparisonRow(
                                label = L10n.text(lang, "الافتكاك والتدخلات", "Tackles Won"),
                                homeValue = live.homeTackles.toFloat().coerceAtLeast(0.5f),
                                awayValue = live.awayTackles.toFloat().coerceAtLeast(0.5f),
                                homeText = "${live.homeTackles}",
                                awayText = "${live.awayTackles}",
                                homeColor = hCol,
                                awayColor = aCol
                            )
                            Surface(
                                color = PitchCard,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, PitchBorder)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${L10n.text(lang, "الحكم", "Ref")}: ${live.referee.name} (${live.referee.nationality})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SkyCyan
                                    )
                                    Text(
                                        "${L10n.text(lang, "الصرامة", "Strict")} ${live.referee.strictness}/10",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (live.referee.strictness >= 7) CrimsonRed else ChampionshipGold
                                    )
                                }
                            }

                            // Match Momentum Timeline
                            Text(L10n.text(lang, "مؤشر الضغط", "Match Momentum"), style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PitchObsidian)
                            ) {
                                val midY = size.height / 2f
                                drawLine(Color.White.copy(alpha = 0.25f), Offset(0f, midY), Offset(size.width, midY), 1.5f)
                                val list = live.momentumHistory.takeLast(60)
                                if (list.isNotEmpty()) {
                                    val barW = (size.width / list.size.coerceAtLeast(30)).coerceAtLeast(3f)
                                    list.forEachIndexed { idx, mom ->
                                        val barH = (kotlin.math.abs(mom) / 10f) * (size.height * 0.44f)
                                        val top = if (mom >= 0) midY - barH else midY
                                        val c = if (mom >= 0) EmeraldFloodlight else CrimsonRed
                                        drawRect(c, Offset(idx * barW, top), Size((barW - 1f).coerceAtLeast(2f), barH.coerceAtLeast(2f)))
                                    }
                                }
                            }

                            // Tactical Heat + Shot Map with Full Pitch Markings
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(L10n.text(lang, "خريطة الحرارة والتسديد", "Heat & Shot Map"), style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                                Text(L10n.text(lang, "ذهبي: هدف • أبيض: تسديدة", "Gold: Goal • White: Shot"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                            }
                            val goalShots = remember(live.events) {
                                live.events.filter {
                                    it.type == MatchEventType.GOAL ||
                                        it.type == MatchEventType.FREE_KICK_GOAL ||
                                        it.type == MatchEventType.PENALTY_SCORED
                                }
                            }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(112.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(OsmTurfDark)
                                    .border(1.dp, PitchBorder, RoundedCornerShape(10.dp))
                            ) {
                                val mw = size.width
                                val mh = size.height
                                if (mw <= 24f || mh <= 24f) return@Canvas
                                drawRect(Color.White.copy(alpha = 0.35f), Offset(6f, 6f), Size(mw - 12f, mh - 12f), style = Stroke(1.8f))
                                drawLine(Color.White.copy(alpha = 0.35f), Offset(mw / 2f, 6f), Offset(mw / 2f, mh - 6f), 1.5f)
                                drawCircle(Color.White.copy(alpha = 0.32f), radius = mh * 0.2f, center = Offset(mw / 2f, mh / 2f), style = Stroke(1.5f))
                                drawRect(Color.White.copy(alpha = 0.30f), Offset(6f, mh * 0.24f), Size(mw * 0.13f, mh * 0.52f), style = Stroke(1.5f))
                                drawRect(Color.White.copy(alpha = 0.30f), Offset(mw - 6f - mw * 0.13f, mh * 0.24f), Size(mw * 0.13f, mh * 0.52f), style = Stroke(1.5f))
                                live.heatPoints.takeLast(70).forEach { (hx, hy) ->
                                    drawCircle(Color(0xFF86EFAC).copy(alpha = 0.18f), radius = 14f, center = Offset(hx * mw, hy * mh))
                                }
                                live.shotPoints.forEach { (sx, sy) ->
                                    drawCircle(Color.White.copy(alpha = 0.8f), radius = 3.8f, center = Offset(sx * mw, sy * mh))
                                    drawCircle(Color.Black.copy(alpha = 0.6f), radius = 3.8f, center = Offset(sx * mw, sy * mh), style = Stroke(1f))
                                }
                                goalShots.forEach { g ->
                                    val gx = (g.x * mw).coerceIn(10f, (mw - 10f).coerceAtLeast(10f))
                                    val gy = (g.y * mh).coerceIn(10f, (mh - 10f).coerceAtLeast(10f))
                                    drawCircle(ChampionshipGold.copy(alpha = 0.35f), radius = 9f, center = Offset(gx, gy))
                                    drawCircle(ChampionshipGold, radius = 5.2f, center = Offset(gx, gy))
                                    drawCircle(Color.Black, radius = 5.2f, center = Offset(gx, gy), style = Stroke(1.2f))
                                }
                            }
                        }
                    }
                    2 -> {
                        val squadMap = remember(career.players, career.activeClubId) {
                            career.players.filter { it.clubId == career.activeClubId }.associateBy { it.id }
                        }
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(career.tactics.starterIds) { sid ->
                                val p = squadMap[sid]
                                if (p != null) {
                                    val rating = live.playerRatings[p.id] ?: 6.5f
                                    val stam = live.playerStamina[p.id] ?: p.fitness
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, PitchBorder)
                                    ) {
                                        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                color = com.example.ui.components.osmPositionLineColor(p.position).copy(alpha = 0.20f),
                                                shape = RoundedCornerShape(6.dp),
                                                border = BorderStroke(1.dp, com.example.ui.components.osmPositionLineColor(p.position).copy(alpha = 0.6f))
                                            ) {
                                                Text(
                                                    p.position.code,
                                                    color = com.example.ui.components.osmPositionLineColor(p.position),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(7.dp))
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                val yellow = live.events.any { it.type == MatchEventType.YELLOW_CARD && it.playerName == p.name }
                                                val red = live.events.any { (it.type == MatchEventType.RED_CARD || it.type == MatchEventType.VAR_RED_UPGRADE) && it.playerName == p.name }
                                                val hurt = live.events.any { it.type == MatchEventType.INJURY && it.playerName == p.name }
                                                val badge = buildString {
                                                    if (yellow) append(" [YC]")
                                                    if (red) append(" [RC]")
                                                    if (hurt) append(" [INJ]")
                                                }
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text("${p.name}$badge", style = MaterialTheme.typography.bodyMedium, color = if (red) CrimsonRed else ChalkWhite, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                    Text("$stam%", style = MaterialTheme.typography.labelSmall, color = if (stam < 55) CrimsonRed else MutedSlate)
                                                }
                                                LinearProgressIndicator(
                                                    progress = { (stam / 100f).coerceIn(0f, 1f) },
                                                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                                    color = if (stam < 55) CrimsonRed else if (stam < 75) ChampionshipGold else EmeraldFloodlight,
                                                    trackColor = PitchBorder
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            val rateBg = when {
                                                rating >= 8.0f -> GoldContainer
                                                rating >= 7.2f -> EmeraldDim
                                                rating < 6.0f -> CrimsonDim
                                                else -> PitchObsidian
                                            }
                                            val rateFg = when {
                                                rating >= 8.0f -> ChampionshipGold
                                                rating >= 7.2f -> EmeraldFloodlight
                                                rating < 6.0f -> CrimsonRed
                                                else -> ChalkWhite
                                            }
                                            Surface(
                                                color = rateBg,
                                                shape = RoundedCornerShape(6.dp),
                                                border = BorderStroke(1.dp, rateFg.copy(alpha = 0.55f))
                                            ) {
                                                Text(
                                                    String.format("%.1f", rating),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = rateFg,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(4.dp))
                                            TextButton(
                                                onClick = {
                                                    outSubId = p.id
                                                    bottomTab = 3
                                                },
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text(L10n.text(lang, "بدّل", "Sub"))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        val userSquad = remember(career.players, career.activeClubId) {
                            career.players.filter { it.clubId == career.activeClubId }.associateBy { it.id }
                        }
                        Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(L10n.text(lang, "تعديل التشكيلة", "Quick Tactics"), style = MaterialTheme.typography.labelLarge, color = ChampionshipGold)
                                Surface(
                                    color = if (live.subsUsed >= 5) CrimsonDim else EmeraldDim,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        "${L10n.text(lang, "التبديلات", "Subs")}: ${live.subsUsed}/5",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (live.subsUsed >= 5) CrimsonRed else EmeraldFloodlight,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(Formation.entries) { f ->
                                    FilterChip(selected = career.tactics.formation == f, onClick = { vm.updateTactics(career.tactics.copy(formation = f)) }, label = { Text(f.code) })
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(OsmGamePlan.entries) { gp ->
                                    FilterChip(
                                        selected = career.tactics.gamePlan == gp,
                                        onClick = {
                                            val updated = when (gp) {
                                                OsmGamePlan.WING_PLAY -> career.tactics.copy(gamePlan = gp, pressingPct = 72, stylePct = 74, tempoPct = 72, style = PlayingStyle.DIRECT, passing = PassingStyle.MIXED)
                                                OsmGamePlan.PASSING_GAME -> career.tactics.copy(gamePlan = gp, pressingPct = 62, stylePct = 58, tempoPct = 60, style = PlayingStyle.POSSESSION, passing = PassingStyle.SHORT)
                                                OsmGamePlan.SHOOT_ON_SIGHT -> career.tactics.copy(gamePlan = gp, pressingPct = 64, stylePct = 52, tempoPct = 66, style = PlayingStyle.BALANCED, passing = PassingStyle.MIXED)
                                                OsmGamePlan.COUNTER_ATTACK -> career.tactics.copy(gamePlan = gp, pressingPct = 42, stylePct = 32, tempoPct = 76, style = PlayingStyle.COUNTER, passing = PassingStyle.LONG)
                                                OsmGamePlan.LONG_BALL -> career.tactics.copy(gamePlan = gp, pressingPct = 50, stylePct = 48, tempoPct = 70, style = PlayingStyle.DIRECT, passing = PassingStyle.LONG)
                                            }
                                            vm.updateTactics(updated)
                                        },
                                        label = { Text(if (lang == AppLanguage.ARABIC) gp.labelAr else gp.labelEn) }
                                    )
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(TacklingAggression.entries) { tk ->
                                    val riskCol = when (tk) {
                                        TacklingAggression.CAUTIOUS -> SkyCyan
                                        TacklingAggression.NORMAL -> EmeraldFloodlight
                                        TacklingAggression.AGGRESSIVE -> ChampionshipGold
                                        TacklingAggression.RECKLESS -> CrimsonRed
                                    }
                                    FilterChip(
                                        selected = career.tactics.tackling == tk,
                                        onClick = { vm.updateTactics(career.tactics.copy(tackling = tk)) },
                                        label = {
                                            Text(
                                                if (lang == AppLanguage.ARABIC) tk.labelAr else tk.labelEn,
                                                color = if (career.tactics.tackling == tk) riskCol else ChalkWhite
                                            )
                                        }
                                    )
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(PressingIntensity.entries) { pr ->
                                    FilterChip(
                                        selected = career.tactics.pressing == pr,
                                        onClick = { vm.updateTactics(career.tactics.copy(pressing = pr)) },
                                        label = { Text(if (lang == AppLanguage.ARABIC) pr.labelAr else pr.labelEn) }
                                    )
                                }
                                items(PlayingStyle.entries) { st ->
                                    FilterChip(
                                        selected = career.tactics.style == st,
                                        onClick = { vm.updateTactics(career.tactics.copy(style = st)) },
                                        label = { Text(if (lang == AppLanguage.ARABIC) st.labelAr else st.labelEn) }
                                    )
                                }
                            }
                            Text(
                                if (outSubId == null) L10n.text(lang, "اختر اللاعب الخارج:", "1. Pick player going off:")
                                else L10n.text(lang, "اختر البديل من الدكة:", "2. Pick substitute to bring on:"),
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyCyan
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(career.tactics.starterIds) { sid ->
                                    val p = userSquad[sid]
                                    val stam = live.playerStamina[sid] ?: p?.fitness ?: 90
                                    FilterChip(
                                        selected = outSubId == sid,
                                        onClick = { outSubId = sid },
                                        label = { Text("${p?.name?.substringAfterLast(" ") ?: sid} ($stam%)") }
                                    )
                                }
                            }
                            if (outSubId != null && live.subsUsed < 5) {
                                val outgoing = userSquad[outSubId]
                                career.tactics.benchIds
                                    .mapNotNull { userSquad[it] }
                                    .sortedByDescending { (if (it.position == outgoing?.position) 20 else 0) + it.overall }
                                    .forEach { bp ->
                                        val isSamePos = outgoing != null && (bp.position == outgoing.position || bp.secondaryPosition == outgoing.position)
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = if (isSamePos) EmeraldDim.copy(alpha = 0.45f) else PitchCard),
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, if (isSamePos) EmeraldFloodlight else PitchBorder),
                                            modifier = Modifier.fillMaxWidth().clickable {
                                                vm.makeLiveSubstitution(outSubId!!, bp.id)
                                                outSubId = null
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Text(
                                                        bp.position.code,
                                                        color = com.example.ui.components.osmPositionLineColor(bp.position),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(bp.name, color = ChalkWhite, style = MaterialTheme.typography.bodyMedium)
                                                }
                                                Text("OVR ${bp.overall} • ${bp.fitness}%", color = EmeraldFloodlight, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun LivePitchCanvas(
    live: LiveMatchState,
    cameraMode: CameraViewMode,
    isPaused: Boolean,
    speed: Int,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    // Pre-measure jersey number glyphs outside Canvas draw loop
    val jerseyLayouts = remember(textMeasurer, live.dots) {
        live.dots.map { it.jerseyNumber }.distinct().associateWith { num ->
            textMeasurer.measure(
                text = "$num",
                style = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
    val carrierDot = remember(live.dots, live.ballX, live.ballY) {
        live.dots.minByOrNull { hypot((it.x - live.ballX).toDouble(), (it.y - live.ballY).toDouble()) }
    }
    val carrierNameLayout = remember(textMeasurer, carrierDot?.name) {
        carrierDot?.name?.substringAfterLast(" ")?.take(12)?.let { short ->
            textMeasurer.measure(
                text = short,
                style = TextStyle(
                    color = ChampionshipGold,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
    }

    // Smooth ball interpolation matching speed setting so play glides realistically across turf
    val animMs = when (speed) {
        4 -> 180
        2 -> 320
        else -> 520
    }
    val smoothBallX by animateFloatAsState(
        targetValue = live.ballX,
        animationSpec = tween(durationMillis = animMs, easing = LinearEasing),
        label = "ballX"
    )
    val smoothBallY by animateFloatAsState(
        targetValue = live.ballY,
        animationSpec = tween(durationMillis = animMs, easing = LinearEasing),
        label = "ballY"
    )

    // Smooth 22-player motion: capture previous coordinates and tween 0f -> 1f on each tick
    var prevDotPos by remember { mutableStateOf<Map<String, Pair<Float, Float>>>(emptyMap()) }
    var lastDotPos by remember { mutableStateOf<Map<String, Pair<Float, Float>>>(emptyMap()) }
    val dotMoveProgress = remember { Animatable(1f) }
    val dotKey = remember(live.minute, live.dots) {
        live.minute * 31 + live.dots.hashCode()
    }
    LaunchedEffect(dotKey) {
        prevDotPos = lastDotPos
        lastDotPos = live.dots.associate { it.playerId to (it.x to it.y) }
        if (prevDotPos.isNotEmpty() && !isPaused && !live.isFinished && !live.isHalfTime) {
            dotMoveProgress.snapTo(0f)
            dotMoveProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = animMs, easing = LinearEasing)
            )
        } else {
            dotMoveProgress.snapTo(1f)
        }
    }
    val moveT = dotMoveProgress.value

    val animatePulse = !live.isFinished && !isPaused && !live.isHalfTime
    val pulseRadius: Float = if (animatePulse) {
        val pulseTransition = rememberInfiniteTransition(label = "carrierPulse")
        val animated by pulseTransition.animateFloat(
            initialValue = 13.5f,
            targetValue = 19.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 680),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseRadius"
        )
        animated
    } else {
        15.5f
    }

    fun projectPoint(nx: Float, ny: Float, w: Float, h: Float): Offset {
        return if (cameraMode == CameraViewMode.VIEW_2D) {
            Offset(nx * w, ny * h)
        } else {
            val topInsetRatio = if (cameraMode == CameraViewMode.VIEW_VR) 0.18f else 0.10f
            val leftEdge = topInsetRatio * (1f - ny) + 0.03f * ny
            val rightEdge = 1f - leftEdge
            val px = (leftEdge + nx * (rightEdge - leftEdge)) * w
            val py = (0.10f + ny * 0.84f) * h
            Offset(px, py)
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (cameraMode == CameraViewMode.VIEW_2D) OsmTurfDark else Color(0xFF061226))
            .border(1.5.dp, PitchBorder, RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 24f || h <= 24f) return@Canvas
            val homeScoredFlash = live.lastGoalBannerTimer > 0 && live.lastGoalIsHome
            val awayScoredFlash = live.lastGoalBannerTimer > 0 && !live.lastGoalIsHome

            if (cameraMode == CameraViewMode.VIEW_3D || cameraMode == CameraViewMode.VIEW_VR) {
                // Atmospheric stadium crowd/stands backdrop behind horizon
                drawRect(
                    Brush.verticalGradient(listOf(Color(0xFF07162E), Color(0xFF0B2246))),
                    Offset(0f, 0f),
                    Size(w, h * 0.14f)
                )
                // Advertising LED strip along far touchline
                val topLeft = projectPoint(0f, 0f, w, h)
                val topRight = projectPoint(1f, 0f, w, h)
                val botRight = projectPoint(1f, 1f, w, h)
                val botLeft = projectPoint(0f, 1f, w, h)
                val ledSegs = 6
                val ledPalette = listOf(ChampionshipGold, EmeraldFloodlight, SkyCyan)
                for (s in 0 until ledSegs) {
                    val x0 = topLeft.x + (topRight.x - topLeft.x) * (s.toFloat() / ledSegs)
                    val x1 = topLeft.x + (topRight.x - topLeft.x) * ((s + 1).toFloat() / ledSegs)
                    drawRect(
                        color = ledPalette[s % ledPalette.size].copy(alpha = 0.42f),
                        topLeft = Offset(x0, topLeft.y - 8f),
                        size = Size((x1 - x0 - 2f).coerceAtLeast(1f), 6f)
                    )
                }

                // Perspective mowed turf bands
                val stripes = 12
                for (i in 0 until stripes) {
                    val f0 = i.toFloat() / stripes
                    val f1 = (i + 1).toFloat() / stripes
                    val band = Path().apply {
                        val a = projectPoint(f0, 0f, w, h)
                        val b = projectPoint(f1, 0f, w, h)
                        val c = projectPoint(f1, 1f, w, h)
                        val d = projectPoint(f0, 1f, w, h)
                        moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
                    }
                    drawPath(band, if (i % 2 == 0) OsmTurfLight else OsmTurfDark)
                }
                val outerPath = Path().apply {
                    moveTo(topLeft.x, topLeft.y); lineTo(topRight.x, topRight.y)
                    lineTo(botRight.x, botRight.y); lineTo(botLeft.x, botLeft.y); close()
                }
                drawPath(outerPath, Color.White.copy(alpha = 0.68f), style = Stroke(2.4f))

                // Halfway line & perspective center oval
                drawLine(Color.White.copy(alpha = 0.62f), projectPoint(0.5f, 0f, w, h), projectPoint(0.5f, 1f, w, h), 2.2f)
                val cTop = projectPoint(0.5f, 0.30f, w, h)
                val cBot = projectPoint(0.5f, 0.70f, w, h)
                val cLeft = projectPoint(0.41f, 0.50f, w, h)
                val cRight = projectPoint(0.59f, 0.50f, w, h)
                drawOval(
                    color = Color.White.copy(alpha = 0.60f),
                    topLeft = Offset(cLeft.x, cTop.y),
                    size = Size(cRight.x - cLeft.x, cBot.y - cTop.y),
                    style = Stroke(2f)
                )
                drawCircle(Color.White.copy(alpha = 0.75f), 3.2f, projectPoint(0.5f, 0.5f, w, h))

                // Left & Right perspective penalty boxes + 6-yard boxes
                listOf(
                    listOf(0f to 0.22f, 0.14f to 0.22f, 0.14f to 0.78f, 0f to 0.78f),
                    listOf(1f to 0.22f, 0.86f to 0.22f, 0.86f to 0.78f, 1f to 0.78f),
                    listOf(0f to 0.36f, 0.055f to 0.36f, 0.055f to 0.64f, 0f to 0.64f),
                    listOf(1f to 0.36f, 0.945f to 0.36f, 0.945f to 0.64f, 1f to 0.64f)
                ).forEach { corners ->
                    val pts = corners.map { (cx, cy) -> projectPoint(cx, cy, w, h) }
                    val box = Path().apply {
                        moveTo(pts[0].x, pts[0].y); lineTo(pts[1].x, pts[1].y)
                        lineTo(pts[2].x, pts[2].y); lineTo(pts[3].x, pts[3].y)
                    }
                    drawPath(box, Color.White.copy(alpha = 0.55f), style = Stroke(2f))
                }
                // Perspective goal posts
                listOf(0f to awayScoredFlash, 1f to homeScoredFlash).forEach { (gx, flash) ->
                    val gTop = projectPoint(gx, 0.41f, w, h)
                    val gBot = projectPoint(gx, 0.59f, w, h)
                    val postColor = if (flash) ChampionshipGold else Color.White.copy(alpha = 0.9f)
                    if (flash) drawCircle(ChampionshipGold.copy(alpha = 0.30f), h * 0.22f, Offset((gTop.x + gBot.x) / 2f, (gTop.y + gBot.y) / 2f))
                    drawLine(postColor, Offset(gTop.x, gTop.y - 12f), Offset(gTop.x, gTop.y), 3f)
                    drawLine(postColor, Offset(gBot.x, gBot.y - 12f), Offset(gBot.x, gBot.y), 3f)
                    drawLine(postColor, Offset(gTop.x, gTop.y - 12f), Offset(gBot.x, gBot.y - 12f), 2.8f)
                }
            } else {
                val stripes = 12
                val sw = w / stripes
                for (i in 0 until stripes) {
                    drawRect(if (i % 2 == 0) OsmTurfLight else OsmTurfDark, Offset(i * sw, 0f), Size(sw, h))
                }
                // Sleek stadium perimeter LED strip
                drawRect(PitchObsidian, Offset(0f, 0f), Size(w, 9f))
                drawRect(PitchObsidian, Offset(0f, h - 9f), Size(w, 9f))
                val ledColors = listOf(ChampionshipGold, EmeraldFloodlight, SkyCyan, ChampionshipGold)
                ledColors.forEachIndexed { idx, c ->
                    val segW = w / ledColors.size
                    drawRect(c.copy(alpha = 0.34f), Offset(idx * segW + 8f, 2f), Size(segW - 16f, 3.5f))
                    drawRect(c.copy(alpha = 0.34f), Offset(idx * segW + 8f, h - 5.5f), Size(segW - 16f, 3.5f))
                }
                drawRect(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.09f), Color.Transparent),
                        center = Offset(w / 2f, h / 2f),
                        radius = w * 0.65f
                    )
                )
                drawRect(Color.White.copy(alpha = 0.62f), Offset(12f, 12f), Size(w - 24f, h - 24f), style = Stroke(2.4f))
                drawLine(Color.White.copy(alpha = 0.62f), Offset(w / 2f, 12f), Offset(w / 2f, h - 12f), 2f)
                drawCircle(Color.White.copy(alpha = 0.62f), radius = h * 0.20f, center = Offset(w / 2f, h / 2f), style = Stroke(2f))
                drawCircle(Color.White.copy(alpha = 0.78f), radius = 3.5f, center = Offset(w / 2f, h / 2f))
                // Corner arcs
                drawArc(Color.White.copy(alpha = 0.45f), 0f, 90f, false, Offset(2f, 2f), Size(20f, 20f), style = Stroke(1.8f))
                drawArc(Color.White.copy(alpha = 0.45f), 90f, 90f, false, Offset(w - 22f, 2f), Size(20f, 20f), style = Stroke(1.8f))
                drawArc(Color.White.copy(alpha = 0.45f), 270f, 90f, false, Offset(2f, h - 22f), Size(20f, 20f), style = Stroke(1.8f))
                drawArc(Color.White.copy(alpha = 0.45f), 180f, 90f, false, Offset(w - 22f, h - 22f), Size(20f, 20f), style = Stroke(1.8f))
                // Penalty boxes, spots, D-arcs & 6-yard boxes
                drawRect(Color.White.copy(alpha = 0.56f), Offset(12f, h * 0.24f), Size(w * 0.13f, h * 0.52f), style = Stroke(2f))
                drawRect(Color.White.copy(alpha = 0.56f), Offset(w - 12f - w * 0.13f, h * 0.24f), Size(w * 0.13f, h * 0.52f), style = Stroke(2f))
                drawCircle(Color.White.copy(alpha = 0.72f), 2.8f, Offset(12f + w * 0.095f, h * 0.5f))
                drawCircle(Color.White.copy(alpha = 0.72f), 2.8f, Offset(w - 12f - w * 0.095f, h * 0.5f))
                drawArc(Color.White.copy(alpha = 0.48f), startAngle = -72f, sweepAngle = 144f, useCenter = false, topLeft = Offset(12f + w * 0.08f, h * 0.36f), size = Size(w * 0.09f, h * 0.28f), style = Stroke(2f))
                drawArc(Color.White.copy(alpha = 0.48f), startAngle = 108f, sweepAngle = 144f, useCenter = false, topLeft = Offset(w - 12f - w * 0.17f, h * 0.36f), size = Size(w * 0.09f, h * 0.28f), style = Stroke(2f))
                drawRect(Color.White.copy(alpha = 0.45f), Offset(12f, h * 0.37f), Size(w * 0.05f, h * 0.26f), style = Stroke(1.8f))
                drawRect(Color.White.copy(alpha = 0.45f), Offset(w - 12f - w * 0.05f, h * 0.37f), Size(w * 0.05f, h * 0.26f), style = Stroke(1.8f))

                if (homeScoredFlash) {
                    drawCircle(ChampionshipGold.copy(alpha = 0.34f), radius = h * 0.26f, center = Offset(w - 12f, h * 0.5f))
                } else if (awayScoredFlash) {
                    drawCircle(ChampionshipGold.copy(alpha = 0.34f), radius = h * 0.26f, center = Offset(12f, h * 0.5f))
                }
                drawRect(if (awayScoredFlash) ChampionshipGold else Color.White.copy(alpha = 0.88f), Offset(3f, h * 0.41f), Size(9f, h * 0.18f), style = Stroke(if (awayScoredFlash) 3.5f else 2f))
                drawRect(if (homeScoredFlash) ChampionshipGold else Color.White.copy(alpha = 0.88f), Offset(w - 12f, h * 0.41f), Size(9f, h * 0.18f), style = Stroke(if (homeScoredFlash) 3.5f else 2f))
            }

            if (live.weather == WeatherType.RAIN) {
                if (live.minute >= 50) {
                    val mudColor = Color(0x3D5C3A21)
                    drawOval(mudColor, Offset(w * 0.03f, h * 0.34f), Size(w * 0.11f, h * 0.32f))
                    drawOval(mudColor, Offset(w * 0.86f, h * 0.34f), Size(w * 0.11f, h * 0.32f))
                    drawOval(mudColor.copy(alpha = 0.22f), Offset(w * 0.43f, h * 0.39f), Size(w * 0.14f, h * 0.22f))
                }
                for (i in 0..24) {
                    val rx = ((i * 53 + live.minute * 17) % 100) / 100f * w
                    val ry = ((i * 37 + live.minute * 29) % 100) / 100f * h
                    drawLine(Color(0x5593C5FD), Offset(rx, ry), Offset(rx - 7f, ry + 16f), 1.5f)
                }
            } else if (live.weather == WeatherType.SNOW) {
                for (i in 0..24) {
                    val sx = ((i * 61 + live.minute * 13) % 100) / 100f * w
                    val sy = ((i * 41 + live.minute * 19) % 100) / 100f * h
                    drawCircle(Color.White.copy(alpha = 0.55f), 3f, Offset(sx, sy))
                }
            }

            // Tapered ball trail vector
            val pBall = projectPoint(live.prevBallX, live.prevBallY, w, h)
            val cBall = projectPoint(smoothBallX, smoothBallY, w, h)
            drawLine(
                Brush.linearGradient(listOf(Color.Transparent, ChampionshipGold.copy(alpha = 0.58f)), pBall, cBall),
                pBall,
                cBall,
                strokeWidth = 4.5f
            )

            val carrierId = carrierDot?.playerId
            live.dots.forEach { dot ->
                val prev = prevDotPos[dot.playerId]
                val interpX = if (prev != null) prev.first + (dot.x - prev.first) * moveT else dot.x
                val interpY = if (prev != null) prev.second + (dot.y - prev.second) * moveT else dot.y
                val p = projectPoint(interpX, interpY, w, h)
                val color = if (dot.isHome) Color(live.homeColorHex) else Color(live.awayColorHex)
                val scale = if (cameraMode == CameraViewMode.VIEW_2D) 1f else (0.78f + interpY * 0.26f)
                val r = 11.5f * scale

                if (dot.playerId == carrierId) {
                    drawCircle(ChampionshipGold.copy(alpha = 0.72f), pulseRadius * scale, p, style = Stroke(2.4f))
                    // Subtle link line to ball
                    drawLine(ChampionshipGold.copy(alpha = 0.35f), p, cBall, strokeWidth = 1.6f)
                }
                drawCircle(Color.Black.copy(alpha = 0.44f), r, Offset(p.x, p.y + 2.5f))
                drawCircle(color, r, p)
                drawCircle(if (dot.stamina < 0.55f) CrimsonRed else Color.White, r, p, style = Stroke(1.8f))

                val numLayout = jerseyLayouts[dot.jerseyNumber]
                if (numLayout != null) {
                    drawText(
                        textLayoutResult = numLayout,
                        topLeft = Offset(p.x - numLayout.size.width / 2f, p.y - numLayout.size.height / 2f)
                    )
                }
                // Ball carrier name pill right under dot
                if (dot.playerId == carrierId && carrierNameLayout != null) {
                    val labelW = carrierNameLayout.size.width + 10f
                    val labelH = carrierNameLayout.size.height + 3f
                    val maxX = w - labelW - 4f
                    val maxY = h - labelH - 4f
                    if (maxX >= 4f && maxY >= 4f) {
                        val lx = (p.x - labelW / 2f).coerceIn(4f, maxX)
                        val ly = (p.y + r + 3f).coerceIn(4f, maxY)
                        drawRoundRect(
                            color = PitchObsidian.copy(alpha = 0.86f),
                            topLeft = Offset(lx, ly),
                            size = Size(labelW, labelH),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f)
                        )
                        drawText(
                            textLayoutResult = carrierNameLayout,
                            topLeft = Offset(lx + 5f, ly + 1.5f)
                        )
                    }
                }
            }

            // Ball with soft shadow + glow
            drawCircle(Color.Black.copy(alpha = 0.40f), 6.2f, Offset(cBall.x, cBall.y + 2.5f))
            drawCircle(ChampionshipGold.copy(alpha = 0.38f), 11.5f, cBall)
            drawCircle(Color.White, 6.2f, cBall)
            drawCircle(Color.Black, 6.2f, cBall, style = Stroke(1.4f))
        }
        Surface(
            color = PitchObsidian.copy(alpha = 0.78f),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, PitchBorder),
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
        ) {
            Text(
                "${live.weather.name} • ${cameraMode.name.removePrefix("VIEW_")} • ${live.stadiumName}",
                style = MaterialTheme.typography.labelSmall,
                color = ChampionshipGold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}
