package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.*
import com.example.engine.CareerEngine
import com.example.localization.AppLanguage
import com.example.localization.L10n
import androidx.compose.ui.text.style.TextOverflow
import com.example.R
import com.example.ui.components.BroadcastStatComparisonRow
import com.example.ui.components.CinematicPhotoBackdrop
import com.example.ui.components.ClubKitBadge
import com.example.ui.components.HalfTimeStudioOverlay
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.LiveTacticalStudioPane
import com.example.ui.components.AnimatedFloodlightOverlay
import com.example.ui.components.MatchDramaViewport
import com.example.ui.components.PlayerAvatarPortrait
import com.example.ui.components.PostMatchStudioOverlay
import com.example.ui.components.StatBarRow
import com.example.ui.theme.*
import com.example.util.SponsorAdHelper
import com.example.viewmodel.GameViewModel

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
    val haptic = LocalHapticFeedback.current
    val postMatchAdClaimed by vm.postMatchAdClaimed.collectAsStateWithLifecycle()

    val totalGoals = live.homeScore + live.awayScore
    LaunchedEffect(totalGoals) {
        if (totalGoals > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    LaunchedEffect(live.lastVarBannerTimer > 0) {
        if (live.lastVarBannerTimer > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }
    LaunchedEffect(live.isFinished) {
        if (live.isFinished) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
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
        HalfTimeStudioOverlay(
            lang = lang,
            career = career,
            live = live,
            homeClub = homeClub,
            awayClub = awayClub,
            onMakeSub = { outId, inId -> vm.makeLiveSubstitution(outId, inId) },
            onResume = { talkType -> vm.resumeFromHalfTime(talkType) }
        )
    }

    if (live.isFinished) {
        PostMatchStudioOverlay(
            lang = lang,
            career = career,
            live = live,
            homeClub = homeClub,
            awayClub = awayClub,
            activeClub = activeClub,
            postMatchAdClaimed = postMatchAdClaimed,
            onWatchSponsorAd = {
                vm.markSponsorAdClicked(SponsorAdHelper.SOURCE_POST_MATCH)
                if (!SponsorAdHelper.openSponsorAdInNewPage(context)) {
                    vm.notify(L10n.text(lang, "تعذر فتح المتصفح", "Could not open browser"))
                }
            },
            onConfirmAndContinue = {
                vm.finishLiveMatchAndApply()
                onMatchFinished()
            }
        )
    }

    val minuteLabel = when {
        live.isFinished -> "FT"
        live.minute > 90 -> "90+${live.minute - 90}'"
        else -> "${live.minute}'"
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        val isWide = maxWidth >= 720.dp

        @Composable
        fun MatchTopCounterPane(paneModifier: Modifier) {
            Column(
                modifier = paneModifier,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Sleek Compact Match Context Header (Competition + Stadium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Text(
                            if (lang == AppLanguage.ARABIC) live.competitionNameAr else live.competitionNameEn,
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldFloodlight,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (live.isFinal) {
                            Surface(color = GoldContainer, shape = RoundedCornerShape(6.dp)) {
                                Text("FINAL", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        } else if (live.isDerby) {
                            Surface(color = CrimsonDim, shape = RoundedCornerShape(6.dp)) {
                                Text("DERBY", style = MaterialTheme.typography.labelSmall, color = CrimsonRed, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                    }
                    Text(
                        "${live.stadiumName}${if (live.minute >= 89 && !live.isFinished) " • +${live.addedTimeMinutes}'" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

            // Slim Playback & Control Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilledTonalIconButton(onClick = { vm.toggleMatchPause() }) {
                    Icon(if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause, contentDescription = "Pause", modifier = Modifier.size(20.dp))
                }
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(listOf(1, 2, 4)) { sp ->
                        FilterChip(selected = speed == sp, onClick = { vm.setMatchSpeed(sp) }, label = { Text("${sp}x") })
                    }
                    item {
                        Surface(
                            color = PitchCard,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
                        ) {
                            Text(
                                "xG ${String.format("%.1f", live.homeXg)}-${String.format("%.1f", live.awayXg)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = SkyCyan,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
                if (!live.isFinished) {
                    Button(
                        onClick = {
                            vm.markSponsorAdClicked(SponsorAdHelper.SOURCE_SKIP_MATCH)
                            SponsorAdHelper.openSponsorAdInNewPage(context)
                            vm.quickSimCurrentOrNextMatch()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = Color(0xFF1F1600)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(48.dp).testTag("skip_match_ad_btn")
                    ) {
                        Icon(Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            L10n.text(lang, "تخطي (إعلان)", "Skip (Ad)"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            // Ultra-Fast Live Match Counter & Event Ticker (Zero Lag)
            SimpleMatchCounterBoard(
                lang = lang,
                live = live,
                homeClub = homeClub,
                awayClub = awayClub,
                players = career.players,
                modifier = if (isWide) Modifier.weight(1f).fillMaxWidth() else Modifier.fillMaxWidth().heightIn(min = 212.dp)
            )

            // Razor-slim Live Momentum Strip
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(PitchObsidian)
            ) {
                val midY = size.height / 2f
                drawLine(Color.White.copy(alpha = 0.2f), Offset(0f, midY), Offset(size.width, midY), 1f)
                val history = live.momentumHistory.takeLast(45)
                if (history.isNotEmpty()) {
                    val slotW = size.width / history.size.coerceAtLeast(30)
                    history.forEachIndexed { idx, mom ->
                        val barH = (kotlin.math.abs(mom) / 10f) * (size.height * 0.46f)
                        val top = if (mom >= 0) midY - barH else midY
                        drawRect(if (mom >= 0) EmeraldFloodlight else CrimsonRed, Offset(idx * slotW, top), Size((slotW - 1.5f).coerceAtLeast(2f), barH.coerceAtLeast(2f)))
                    }
                }
            }

            // Single Clean Touchline Coaching Bar (Mentality + Active Shout + Quick Calls)
            if (!live.isFinished) {
                val shoutRemaining = (live.shoutExpiresMinute - live.minute).coerceAtLeast(0)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (live.activeShout != TouchlineShout.NONE && shoutRemaining > 0) {
                        item {
                            Surface(color = EmeraldDim, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, EmeraldFloodlight)) {
                                Text(
                                    "${if (lang == AppLanguage.ARABIC) live.activeShout.labelAr else live.activeShout.labelEn} ${shoutRemaining}'",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldFloodlight,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    items(MatchMentality.entries) { m ->
                        FilterChip(
                            selected = live.mentality == m,
                            onClick = { vm.setMatchMentality(m) },
                            label = { Text(if (lang == AppLanguage.ARABIC) m.labelAr else m.labelEn) }
                        )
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
                Surface(
                    color = PitchCard.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PitchBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = EmeraldFloodlight, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (lang == AppLanguage.ARABIC) live.commentaryLineAr else live.commentaryLineEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = ChalkWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        }

        // Details Pane (Events / Stats & Momentum / Live Ratings / Subs)
        @Composable
        fun MatchDetailsPane(paneModifier: Modifier) {
            Column(
                modifier = paneModifier,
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
                                    bottomTab = 4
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

            TabRow(
                selectedTabIndex = bottomTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = ChampionshipGold
            ) {
                Tab(selected = bottomTab == 0, onClick = { bottomTab = 0 }, text = { Text(L10n.text(lang, "أحداث", "Events"), maxLines = 1, style = MaterialTheme.typography.labelMedium) })
                Tab(selected = bottomTab == 1, onClick = { bottomTab = 1 }, text = { Text(L10n.text(lang, "استوديو", "Studio"), maxLines = 1, style = MaterialTheme.typography.labelMedium) })
                Tab(selected = bottomTab == 2, onClick = { bottomTab = 2 }, text = { Text(L10n.text(lang, "إحصاء", "Stats"), maxLines = 1, style = MaterialTheme.typography.labelMedium) })
                Tab(selected = bottomTab == 3, onClick = { bottomTab = 3 }, text = { Text(L10n.text(lang, "تقييم", "Ratings"), maxLines = 1, style = MaterialTheme.typography.labelMedium) })
                Tab(selected = bottomTab == 4, onClick = { bottomTab = 4 }, text = { Text(L10n.text(lang, "تبديل", "Subs"), maxLines = 1, style = MaterialTheme.typography.labelMedium) })
            }

            val reversedEvents = remember(live.events) { live.events.reversed() }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (bottomTab) {
                    0 -> {
                        var eventFilter by remember { mutableIntStateOf(0) }
                        val filteredEvents = remember(reversedEvents, eventFilter) {
                            when (eventFilter) {
                                1 -> reversedEvents.filter {
                                    it.type == MatchEventType.GOAL ||
                                        it.type == MatchEventType.PENALTY_SCORED ||
                                        it.type == MatchEventType.FREE_KICK_GOAL
                                }
                                2 -> reversedEvents.filter {
                                    it.type == MatchEventType.YELLOW_CARD ||
                                        it.type == MatchEventType.RED_CARD ||
                                        it.type == MatchEventType.VAR_RED_UPGRADE ||
                                        it.type == MatchEventType.VAR_DISALLOWED ||
                                        it.type == MatchEventType.INJURY
                                }
                                3 -> reversedEvents.filter { it.isHighlight }
                                else -> reversedEvents
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    0 to L10n.text(lang, "الكل (${reversedEvents.size})", "All (${reversedEvents.size})"),
                                    1 to L10n.text(lang, "أهداف", "Goals"),
                                    2 to L10n.text(lang, "كروت/VAR", "Cards/VAR"),
                                    3 to L10n.text(lang, "حاسمة", "Key")
                                ).forEach { (idx, lbl) ->
                                    item {
                                        FilterChip(
                                            selected = eventFilter == idx,
                                            onClick = { eventFilter = idx },
                                            label = { Text(lbl, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                            if (filteredEvents.isEmpty()) {
                                Surface(
                                    color = PitchCard,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Default.SportsSoccer, contentDescription = null, tint = MutedSlate, modifier = Modifier.size(28.dp))
                                        Text(
                                            L10n.text(lang, "لا توجد أحداث بهذا التصنيف بعد", "No events in this filter yet"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedSlate
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                                    items(filteredEvents) { ev ->
                                        val isGoal = ev.type == MatchEventType.GOAL || ev.type == MatchEventType.PENALTY_SCORED || ev.type == MatchEventType.FREE_KICK_GOAL
                                        val isRed = ev.type == MatchEventType.RED_CARD || ev.type == MatchEventType.VAR_RED_UPGRADE
                                        val isYellow = ev.type == MatchEventType.YELLOW_CARD
                                        val isVar = ev.type == MatchEventType.VAR_DISALLOWED || ev.type == MatchEventType.VAR_RED_UPGRADE
                                        val isInjury = ev.type == MatchEventType.INJURY
                                        val accent = when {
                                            isGoal -> ChampionshipGold
                                            isRed || isVar -> CrimsonRed
                                            isYellow -> Color(0xFFFACC15)
                                            isInjury -> Color(0xFFFB923C)
                                            ev.isHome -> EmeraldFloodlight
                                            else -> SkyCyan
                                        }
                                        val icon = when {
                                            isGoal -> Icons.Default.SportsSoccer
                                            isVar -> Icons.Default.Tv
                                            isRed || isYellow -> Icons.Default.Style
                                            isInjury -> Icons.Default.LocalHospital
                                            ev.isHighlight -> Icons.Default.Bolt
                                            else -> Icons.Default.FiberManualRecord
                                        }
                                        Surface(
                                            color = if (isGoal) GoldContainer.copy(alpha = 0.55f) else if (ev.isHighlight) PitchCardElevated else PitchCard,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(
                                                width = if (isGoal || isRed) 1.2.dp else 1.dp,
                                                color = if (isGoal || isRed || ev.isHighlight) accent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.06f)
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Team side stripe
                                                Box(
                                                    modifier = Modifier
                                                        .width(4.dp)
                                                        .fillMaxHeight()
                                                        .background(if (ev.isHome) EmeraldFloodlight else SkyCyan)
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Surface(
                                                        color = accent.copy(alpha = 0.16f),
                                                        shape = RoundedCornerShape(7.dp),
                                                        modifier = Modifier.size(30.dp)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(if (ev.isHighlight || isGoal || isYellow || isRed || isInjury) 16.dp else 8.dp))
                                                        }
                                                    }
                                                    Text(
                                                        "${ev.minute}'",
                                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                                        color = if (isGoal) ChampionshipGold else accent,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        modifier = Modifier.width(34.dp)
                                                    )
                                                    Text(
                                                        if (lang == AppLanguage.ARABIC) ev.textAr else ev.textEn,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = if (isGoal) Color.White else ChalkWhite,
                                                        fontWeight = if (isGoal || isRed) FontWeight.Bold else FontWeight.Normal,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        val userAvgStamina = remember(userStarters, live.playerStamina) {
                            if (userStarters.isEmpty()) 80
                            else userStarters.map { live.playerStamina[it.id] ?: it.fitness }.average().toInt()
                        }
                        LiveTacticalStudioPane(
                            lang = lang,
                            live = live,
                            homeClub = homeClub,
                            awayClub = awayClub,
                            userAvgStamina = userAvgStamina,
                            onQuickAction = { actionKey ->
                                when (actionKey) {
                                    "SUB" -> bottomTab = 4
                                    "CALM" -> {
                                        vm.setMatchMentality(MatchMentality.BALANCED)
                                        vm.issueTouchlineShout(TouchlineShout.TIGHTEN_UP)
                                    }
                                    "ATTACK" -> {
                                        vm.setMatchMentality(MatchMentality.ATTACKING)
                                        vm.issueTouchlineShout(TouchlineShout.DEMAND_MORE)
                                    }
                                    "DEFEND" -> {
                                        vm.setMatchMentality(MatchMentality.DEFENSIVE)
                                        vm.issueTouchlineShout(TouchlineShout.TIGHTEN_UP)
                                    }
                                    else -> vm.issueTouchlineShout(TouchlineShout.DEMAND_MORE)
                                }
                            }
                        )
                    }
                    2 -> {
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

                            // Match Momentum Timeline (labeled Home vs Away with rounded bars)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(L10n.text(lang, "مؤشر الضغط", "Match Momentum"), style = MaterialTheme.typography.labelSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("● ${homeClub?.shortName ?: "HOM"}", style = MaterialTheme.typography.labelSmall, color = EmeraldFloodlight)
                                    Text("● ${awayClub?.shortName ?: "AWY"}", style = MaterialTheme.typography.labelSmall, color = CrimsonRed)
                                }
                            }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(62.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PitchObsidian)
                                    .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(10.dp))
                            ) {
                                val mw = size.width
                                val mh = size.height
                                if (mw <= 24f || mh <= 12f) return@Canvas
                                val midY = mh / 2f
                                drawLine(Color.White.copy(alpha = 0.22f), Offset(0f, midY), Offset(mw, midY), 1.5f)
                                val list = live.momentumHistory.takeLast(60)
                                if (list.isNotEmpty()) {
                                    val barW = (mw / list.size.coerceAtLeast(30)).coerceAtLeast(3f)
                                    list.forEachIndexed { idx, mom ->
                                        val barH = ((kotlin.math.abs(mom) / 10f) * (mh * 0.44f)).coerceAtLeast(2.5f)
                                        val top = if (mom >= 0) midY - barH else midY
                                        val c = if (mom >= 0) EmeraldFloodlight else CrimsonRed
                                        drawRoundRect(
                                            color = c.copy(alpha = 0.9f),
                                            topLeft = Offset(idx * barW, top),
                                            size = Size((barW - 1.5f).coerceAtLeast(2f), barH),
                                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f)
                                        )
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
                    3 -> {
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
                                                    bottomTab = 4
                                                },
                                                colors = ButtonDefaults.textButtonColors(
                                                    contentColor = if (
                                                        stam < 58 ||
                                                            live.events.any {
                                                                it.playerName == p.name &&
                                                                    (it.type == MatchEventType.YELLOW_CARD || it.type == MatchEventType.INJURY)
                                                            }
                                                    ) CrimsonRed else SkyCyan
                                                ),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text(L10n.text(lang, "بدّل", "Sub"), fontWeight = FontWeight.Bold)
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
                                val benchAll = career.tactics.benchIds.mapNotNull { userSquad[it] }
                                val matchingBench = benchAll.filter { bp ->
                                    outgoing == null ||
                                        bp.position == outgoing.position ||
                                        bp.secondaryPosition == outgoing.position ||
                                        bp.position.line == outgoing.position.line
                                }
                                val displayBench = matchingBench.ifEmpty { benchAll }
                                    .sortedByDescending { (if (it.position == outgoing?.position) 25 else if (it.secondaryPosition == outgoing?.position) 12 else 0) + it.overall }
                                Text(
                                    L10n.text(
                                        lang,
                                        "البدلاء المتاحون لمركز ${outgoing?.position?.code ?: ""}: (${displayBench.size})",
                                        "Available ${outgoing?.position?.code ?: ""} Bench Options: (${displayBench.size})"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldFloodlight
                                )
                                displayBench.forEach { bp ->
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

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxSize().padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MatchTopCounterPane(paneModifier = Modifier.weight(1.2f).fillMaxHeight())
                MatchDetailsPane(paneModifier = Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MatchTopCounterPane(paneModifier = Modifier.fillMaxWidth())
                MatchDetailsPane(paneModifier = Modifier.weight(1f).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SimpleMatchCounterBoard(
    lang: AppLanguage,
    live: LiveMatchState,
    homeClub: Club?,
    awayClub: Club?,
    players: List<Player>,
    modifier: Modifier = Modifier
) {
    val minuteProgress = (live.minute.toFloat() / 90f).coerceIn(0f, 1f)
    val minuteDisplay = when {
        live.isFinished -> "FT"
        live.minute > 90 -> "90+${live.minute - 90}'"
        else -> "${live.minute}'"
    }
    val phaseLabel = when {
        live.isFinished -> L10n.text(lang, "نهاية المباراة", "Full Time")
        live.isPenaltyShootout -> L10n.text(lang, "ركلات الترجيح", "Penalty Shootout")
        live.isHalfTime -> L10n.text(lang, "استراحة", "Half Time")
        live.minute <= 45 -> L10n.text(lang, "الشوط الأول", "1st Half")
        live.minute <= 90 -> L10n.text(lang, "الشوط الثاني", "2nd Half")
        else -> L10n.text(lang, "الوقت بدل الضائع", "Added Time")
    }
    val latestEvent = live.events.firstOrNull()
    val homeScorers = remember(live.events) {
        live.events.filter {
            it.isHome && (it.type == MatchEventType.GOAL || it.type == MatchEventType.PENALTY_SCORED || it.type == MatchEventType.FREE_KICK_GOAL)
        }.reversed().take(4)
    }
    val awayScorers = remember(live.events) {
        live.events.filter {
            !it.isHome && (it.type == MatchEventType.GOAL || it.type == MatchEventType.PENALTY_SCORED || it.type == MatchEventType.FREE_KICK_GOAL)
        }.reversed().take(4)
    }
    val scorerPlayer = remember(live.lastGoalScorerId, players) {
        players.firstOrNull { it.id == live.lastGoalScorerId }
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PitchCard),
        border = BorderStroke(
            width = if (live.lastGoalBannerTimer > 0 || live.lastVarBannerTimer > 0) 1.8.dp else 1.2.dp,
            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                when {
                    live.lastGoalBannerTimer > 0 -> listOf(ChampionshipGold, EmeraldFloodlight, ChampionshipGold)
                    live.lastVarBannerTimer > 0 -> listOf(CrimsonRed, ChampionshipGold, CrimsonRed)
                    else -> listOf(EmeraldFloodlight.copy(alpha = 0.45f), Color.White.copy(alpha = 0.14f), SkyCyan.copy(alpha = 0.35f))
                }
            )
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            CinematicPhotoBackdrop(
                drawableRes = R.drawable.img_match_floodlights_1798179260855,
                contentDescription = "Stadium floodlights pitch",
                scrimTopAlpha = 0.50f,
                scrimBottomAlpha = 0.88f,
                modifier = Modifier.matchParentSize()
            )
            AnimatedFloodlightOverlay(
                primaryBeamColor = when {
                    live.lastGoalBannerTimer > 0 -> ChampionshipGold
                    live.lastVarBannerTimer > 0 -> CrimsonRed
                    else -> EmeraldFloodlight
                },
                secondaryBeamColor = SkyCyan,
                modifier = Modifier.matchParentSize()
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            // Top Status Row: Phase (Live Pulse when active) + Weather + Stadium
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!live.isFinished && !live.isHalfTime) {
                    LivePulseBadge(
                        label = phaseLabel,
                        dotColor = if (live.minute >= 85) CrimsonRed else EmeraldFloodlight
                    )
                } else {
                    Surface(
                        color = PitchCardElevated,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, PitchBorder)
                    ) {
                        Text(
                            phaseLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (live.isFinished) MutedSlate else ChampionshipGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    "${live.weather.name} • ${live.stadiumName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Center Big Scoreboard & Giant Clock Counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Home Club
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (homeClub != null) {
                        ClubKitBadge(homeClub.primaryColorHex, homeClub.secondaryColorHex, homeClub.kitPattern, homeClub.shortName, size = 46.dp)
                    } else {
                        Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(Color(live.homeColorHex)))
                    }
                    Text(
                        if (lang == AppLanguage.ARABIC) homeClub?.nameAr ?: live.homeName else homeClub?.nameEn ?: live.homeName,
                        style = MaterialTheme.typography.titleSmall,
                        color = ChalkWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    if (homeScorers.isNotEmpty()) {
                        Text(
                            homeScorers.joinToString(" • ") { "${it.playerName.substringAfterLast(" ")} ${it.minute}'" },
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampionshipGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Giant Score & Clock Counter (spring pop on goal!)
                val scoreScale by animateFloatAsState(
                    targetValue = if (live.lastGoalBannerTimer > 0) 1.12f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    label = "score_pop"
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        minuteDisplay,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = if (!live.isFinished && live.minute >= 85) CrimsonRed else EmeraldFloodlight
                    )
                    Surface(
                        color = PitchObsidian,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (live.lastGoalBannerTimer > 0) 2.dp else 1.5.dp,
                            color = if (live.lastGoalBannerTimer > 0) ChampionshipGold else ChampionshipGold.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier.scale(scoreScale)
                    ) {
                        Text(
                            "${live.homeScore}  :  ${live.awayScore}",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = ChampionshipGold,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                        )
                    }
                }

                // Away Club
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (awayClub != null) {
                        ClubKitBadge(awayClub.primaryColorHex, awayClub.secondaryColorHex, awayClub.kitPattern, awayClub.shortName, size = 46.dp)
                    } else {
                        Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(Color(live.awayColorHex)))
                    }
                    Text(
                        if (lang == AppLanguage.ARABIC) awayClub?.nameAr ?: live.awayName else awayClub?.nameEn ?: live.awayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = ChalkWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    if (awayScorers.isNotEmpty()) {
                        Text(
                            awayScorers.joinToString(" • ") { "${it.playerName.substringAfterLast(" ")} ${it.minute}'" },
                            style = MaterialTheme.typography.labelSmall,
                            color = SkyCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // FotMob-style Match Timeline Bar with Goal & Card Markers (0' -> 90')
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
            ) {
                val w = size.width
                val h = size.height
                if (w <= 24f || h <= 8f) return@Canvas
                val barY = h / 2f
                val barH = 6f
                // Background track
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.12f),
                    topLeft = Offset(0f, barY - barH / 2f),
                    size = Size(w, barH),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(barH / 2f, barH / 2f)
                )
                // Progress fill
                val progW = (w * minuteProgress).coerceAtLeast(0f)
                if (progW > 1f) {
                    drawRoundRect(
                        color = if (live.minute >= 85 && !live.isFinished) CrimsonRed else EmeraldFloodlight,
                        topLeft = Offset(0f, barY - barH / 2f),
                        size = Size(progW, barH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(barH / 2f, barH / 2f)
                    )
                }
                // Half-time tick
                drawLine(Color.White.copy(alpha = 0.45f), Offset(w * 0.5f, 2f), Offset(w * 0.5f, h - 2f), strokeWidth = 1.6f)
                // Key event dots (Goals, Yellow/Red cards)
                live.events.forEach { ev ->
                    val frac = (ev.minute.toFloat() / 90f).coerceIn(0.02f, 0.98f)
                    val cx = w * frac
                    when (ev.type) {
                        MatchEventType.GOAL, MatchEventType.PENALTY_SCORED, MatchEventType.FREE_KICK_GOAL -> {
                            val cy = if (ev.isHome) 3.5f else h - 3.5f
                            drawCircle(ChampionshipGold, radius = 4.6f, center = Offset(cx, cy))
                            drawCircle(Color.Black, radius = 4.6f, center = Offset(cx, cy), style = Stroke(1.2f))
                        }
                        MatchEventType.RED_CARD, MatchEventType.VAR_RED_UPGRADE -> {
                            drawCircle(CrimsonRed, radius = 3.8f, center = Offset(cx, barY))
                        }
                        MatchEventType.YELLOW_CARD -> {
                            drawCircle(ChampionshipGold.copy(alpha = 0.85f), radius = 3.0f, center = Offset(cx, barY))
                        }
                        else -> Unit
                    }
                }
            }

            // Latest Goal / VAR / Event Flash Card
            AnimatedVisibility(
                visible = live.lastGoalBannerTimer > 0,
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut()
            ) {
                Surface(
                    color = GoldContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, ChampionshipGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (scorerPlayer != null) {
                            PlayerAvatarPortrait(
                                player = scorerPlayer,
                                primaryClubHex = if (live.lastGoalIsHome) live.homeColorHex else live.awayColorHex,
                                secondaryClubHex = 0xFFF5B82E,
                                size = 38.dp
                            )
                        } else {
                            Icon(Icons.Default.SportsSoccer, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(26.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                L10n.text(lang, "⚽ جوووووول! ${live.lastGoalMinute}'", "⚽ GOOOOOAL! ${live.lastGoalMinute}'"),
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampionshipGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                live.lastGoalScorerName.ifBlank { if (live.lastGoalIsHome) live.homeName else live.awayName },
                                style = MaterialTheme.typography.titleSmall,
                                color = ChalkWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (live.lastGoalAssistName.isNotBlank()) {
                                Text(
                                    L10n.text(lang, "صناعة: ${live.lastGoalAssistName}", "Assist: ${live.lastGoalAssistName}"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SkyCyan,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Dramatic Animated Goal-Net Shot / Keeper Dive / Crossbar / Card / VAR Monitor!
            MatchDramaViewport(
                lang = lang,
                latestEvent = latestEvent,
                varBannerActive = live.lastVarBannerTimer > 0,
                modifier = Modifier.fillMaxWidth()
            )

            if (live.lastGoalBannerTimer == 0 && live.lastVarBannerTimer == 0 &&
                latestEvent?.type !in setOf(
                    MatchEventType.GOAL,
                    MatchEventType.FREE_KICK_GOAL,
                    MatchEventType.PENALTY_SCORED,
                    MatchEventType.SAVE,
                    MatchEventType.WOODWORK,
                    MatchEventType.YELLOW_CARD,
                    MatchEventType.RED_CARD,
                    MatchEventType.VAR_DISALLOWED,
                    MatchEventType.VAR_RED_UPGRADE
                )
            ) {
                Surface(
                    color = PitchCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PitchBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.SportsSoccer,
                            contentDescription = null,
                            tint = SkyCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            if (latestEvent != null) "${latestEvent.minute}' — ${if (lang == AppLanguage.ARABIC) latestEvent.textAr else latestEvent.textEn}"
                            else if (lang == AppLanguage.ARABIC) live.commentaryLineAr else live.commentaryLineEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ChalkWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Compact Live Stats Strip (Instant Readability)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CounterStatPill(L10n.text(lang, "استحواذ", "POSS"), "${live.homePossession}%-${100 - live.homePossession}%", SkyCyan, Modifier.weight(1f))
                CounterStatPill(L10n.text(lang, "تسديدات", "SHOTS"), "${live.homeShots}-${live.awayShots}", ChampionshipGold, Modifier.weight(1f))
                CounterStatPill(L10n.text(lang, "على المرمى", "ON TGT"), "${live.homeShotsOnTarget}-${live.awayShotsOnTarget}", EmeraldFloodlight, Modifier.weight(1f))
                CounterStatPill(L10n.text(lang, "ركنيات", "CORN"), "${live.homeCorners}-${live.awayCorners}", ChalkWhite, Modifier.weight(1f))
            }
        }
        }
    }
}

@Composable
private fun CounterStatPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = PitchObsidian.copy(alpha = 0.85f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, PitchBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 8.sp, color = MutedSlate, maxLines = 1)
            Text(
                value,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = color,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

