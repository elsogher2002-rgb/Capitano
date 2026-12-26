package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.*
import com.example.engine.CareerEngine
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.ui.theme.*
import kotlin.math.abs

/**
 * Full-Screen Broadcast Half-Time Analysis Studio & Dressing Room (zero-scroll 3-tab cockpit).
 */
@Composable
fun HalfTimeStudioOverlay(
    lang: AppLanguage,
    career: CareerSaveState,
    live: LiveMatchState,
    homeClub: Club?,
    awayClub: Club?,
    onMakeSub: (outId: String, inId: String) -> Unit,
    onResume: (talkType: String) -> Unit
) {
    var studioTab by remember { mutableIntStateOf(0) } // 0 = Analysis, 1 = Players & Subs, 2 = Team Talk
    var pendingSubOutId by remember { mutableStateOf<String?>(null) }

    val userGoals = if (live.isUserHome) live.homeScore else live.awayScore
    val oppGoals = if (live.isUserHome) live.awayScore else live.homeScore
    val userPoss = if (live.isUserHome) live.homePossession else (100 - live.homePossession)
    val userXg = if (live.isUserHome) live.homeXg else live.awayXg
    val oppXg = if (live.isUserHome) live.awayXg else live.homeXg
    val userShots = if (live.isUserHome) live.homeShots else live.awayShots
    val userOnTarget = if (live.isUserHome) live.homeShotsOnTarget else live.awayShotsOnTarget
    val userYc = remember(live.events, live.isUserHome) {
        live.events.count { it.isHome == live.isUserHome && it.type == MatchEventType.YELLOW_CARD }
    }
    val oppYc = remember(live.events, live.isUserHome) {
        live.events.count { it.isHome != live.isUserHome && it.type == MatchEventType.YELLOW_CARD }
    }
    val userRc = remember(live.events, live.isUserHome) {
        live.events.count {
            it.isHome == live.isUserHome && (it.type == MatchEventType.RED_CARD || it.type == MatchEventType.VAR_RED_UPGRADE)
        }
    }
    val oppRc = remember(live.events, live.isUserHome) {
        live.events.count {
            it.isHome != live.isUserHome && (it.type == MatchEventType.RED_CARD || it.type == MatchEventType.VAR_RED_UPGRADE)
        }
    }
    val goalScorersText = remember(live.events) {
        live.events.filter {
            it.type == MatchEventType.GOAL ||
                it.type == MatchEventType.PENALTY_SCORED ||
                it.type == MatchEventType.FREE_KICK_GOAL
        }.reversed().joinToString(" • ") { "${it.playerName.substringAfterLast(" ")} ${it.minute}'" }
    }

    val squadMap = remember(career.players, career.activeClubId) {
        career.players.filter { it.clubId == career.activeClubId }.associateBy { it.id }
    }
    val starterPlayers = remember(career.tactics.starterIds, squadMap) {
        career.tactics.starterIds.mapNotNull { squadMap[it] }
    }
    val avgStamina = remember(starterPlayers, live.playerStamina) {
        if (starterPlayers.isEmpty()) 80
        else starterPlayers.map { live.playerStamina[it.id] ?: it.fitness }.average().toInt()
    }
    val topPerformers = remember(starterPlayers, live.playerRatings) {
        starterPlayers.sortedByDescending { live.playerRatings[it.id] ?: 6.5f }.take(3)
    }
    val alertPlayers = remember(starterPlayers, live.playerRatings, live.playerStamina, live.events) {
        starterPlayers.sortedBy { p ->
            val r = live.playerRatings[p.id] ?: 6.5f
            val s = live.playerStamina[p.id] ?: p.fitness
            val booked = if (live.events.any { it.type == MatchEventType.YELLOW_CARD && it.playerName == p.name }) -1.2f else 0f
            r + (s / 100f) + booked
        }.take(3)
    }

    // Dynamic analyst insights grounded in real 1st-half metrics
    val pundit1 = when {
        userGoals > oppGoals && userXg < oppXg - 0.25f -> L10n.text(
            lang,
            "نتيجة إيجابية لكن المنافس أخطر في الفرص (${String.format("%.1f", oppXg)} xG). أغلق المساحات في وسط الملعب!",
            "You lead on the scoreboard, yet concede higher xG (${String.format("%.1f", oppXg)}). Tighten midfield gaps!"
        )
        userGoals < oppGoals && userXg >= oppXg -> L10n.text(
            lang,
            "لعبنا أفضل وصنعنا خطورة عالية (${String.format("%.1f", userXg)} xG) لكن ينقصنا الهدوء في اللمسة الأخيرة.",
            "Strong first half (${String.format("%.1f", userXg)} xG) despite trailing — sharper finishing turns this around."
        )
        userPoss >= 58 -> L10n.text(
            lang,
            "سيطرة ممتازة على الاستحواذ ($userPoss%) مع $userShots تسديدات ($userOnTarget على المرمى). واصل الضغط!",
            "Dominant $userPoss% possession with $userShots shots ($userOnTarget on target). Keep applying pressure!"
        )
        else -> L10n.text(
            lang,
            "شوط أول متكافئ وتكتيكي. التفاصيل الصغيرة والكرات الثابتة ستحسم الشوط الثاني.",
            "A tight tactical opening 45'. Set pieces and transitions will decide the second half."
        )
    }
    val pundit2 = when {
        userYc >= 2 && live.referee.strictness >= 7 -> L10n.text(
            lang,
            "إنذار مبكر! لدينا $userYc بطاقات صفراء والحكم ${live.referee.name} صارم (${live.referee.strictness}/10). التزام وانضباط ضروري!",
            "Warning: $userYc yellow cards with strict referee ${live.referee.name} (${live.referee.strictness}/10). Stay disciplined!"
        )
        avgStamina < 72 -> L10n.text(
            lang,
            "متوسط اللياقة انخفض إلى $avgStamina% — جهّز دكة البدلاء لمنتصف الشوط الثاني.",
            "Squad energy dropped to $avgStamina% — consider fresh legs from the bench early."
        )
        else -> L10n.text(
            lang,
            "اللياقة ممتازة ($avgStamina%) — توقيت مثالي لتنفيذ خطاب حماسي أو مصيدة مرتدات.",
            "Fresh energy levels ($avgStamina%) — ideal moment for an aggressive press or counter trap."
        )
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false, dismissOnBackPress = false)
    ) {
        Surface(
            color = PitchObsidian,
            modifier = Modifier.fillMaxSize().safeDrawingPadding()
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                // Header Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LivePulseBadge(
                        label = L10n.text(lang, "استوديو بين الشوطين • HT 45'", "HALF-TIME STUDIO • 45'"),
                        dotColor = ChampionshipGold
                    )
                    Surface(
                        color = PitchCardElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.08f))
                    ) {
                        Text(
                            "${L10n.text(lang, "تبديلات", "Subs")} ${live.subsUsed}/5",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = SkyCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                var showLockerView by remember { mutableStateOf(false) }
                // Pinned Broadcast Scoreboard — Two-Pundit Studio (default) with quick Locker Room switch
                Surface(
                    color = PitchCardElevated,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.3.dp, ChampionshipGold.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        CinematicPhotoBackdrop(
                            drawableRes = if (showLockerView) R.drawable.img_locker_room_1798179260843 else R.drawable.img_analysis_studio_two_1798275787242,
                            contentDescription = if (showLockerView) "Locker room half-time" else "Half-time broadcast studio with two pundits",
                            scrimTopAlpha = 0.34f,
                            scrimBottomAlpha = 0.88f,
                            modifier = Modifier.matchParentSize()
                        )
                        AnimatedFloodlightOverlay(
                            primaryBeamColor = ChampionshipGold,
                            secondaryBeamColor = EmeraldFloodlight,
                            modifier = Modifier.matchParentSize()
                        )
                        Surface(
                            onClick = { showLockerView = !showLockerView },
                            color = PitchObsidian.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(0.8.dp, ChampionshipGold.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .minimumInteractiveComponentSize()
                        ) {
                            Text(
                                if (showLockerView) L10n.text(lang, "استوديو", "Studio") else L10n.text(lang, "غرفة الملابس", "Locker"),
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampionshipGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    ClubKitBadge(
                                        homeClub?.primaryColorHex ?: live.homeColorHex,
                                        homeClub?.secondaryColorHex ?: 0xFFFFFFFF,
                                        homeClub?.kitPattern ?: KitPattern.SOLID,
                                        homeClub?.shortName ?: live.homeName.take(3).uppercase(),
                                        size = 40.dp
                                    )
                                    Text(
                                        if (lang == AppLanguage.ARABIC) homeClub?.nameAr ?: live.homeName else homeClub?.nameEn ?: live.homeName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChalkWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 8.dp)) {
                                    Text(
                                        "${live.homeScore}  -  ${live.awayScore}",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = ChampionshipGold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("YC ${live.events.count { it.isHome && it.type == MatchEventType.YELLOW_CARD }}-${live.events.count { !it.isHome && it.type == MatchEventType.YELLOW_CARD }}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = ChampionshipGold.copy(alpha = 0.9f))
                                        val hRed = if (live.isUserHome) userRc else oppRc
                                        val aRed = if (live.isUserHome) oppRc else userRc
                                        if (hRed > 0 || aRed > 0) {
                                            Text("RC $hRed-$aRed", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = CrimsonRed)
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    ClubKitBadge(
                                        awayClub?.primaryColorHex ?: live.awayColorHex,
                                        awayClub?.secondaryColorHex ?: 0xFFFFFFFF,
                                        awayClub?.kitPattern ?: KitPattern.SOLID,
                                        awayClub?.shortName ?: live.awayName.take(3).uppercase(),
                                        size = 40.dp
                                    )
                                    Text(
                                        if (lang == AppLanguage.ARABIC) awayClub?.nameAr ?: live.awayName else awayClub?.nameEn ?: live.awayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChalkWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (goalScorersText.isNotBlank()) {
                                Text(
                                    goalScorersText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldFloodlight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // 3-Pill Zero-Scroll Switcher
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        0 to L10n.text(lang, "التحليل", "Analysis"),
                        1 to L10n.text(lang, "اللاعبون", "Players"),
                        2 to L10n.text(lang, "الخطاب", "Team Talk")
                    ).forEach { (idx, label) ->
                        Surface(
                            onClick = { studioTab = idx },
                            color = if (studioTab == idx) EmeraldDim else PitchCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (studioTab == idx) EmeraldFloodlight else Color.White.copy(alpha = 0.08f)),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (studioTab == idx) EmeraldFloodlight else MutedSlate,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Body Pane
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (studioTab) {
                        0 -> Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = PitchCard,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
                            ) {
                                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    val hc = Color(live.homeColorHex)
                                    val ac = Color(live.awayColorHex)
                                    BroadcastStatComparisonRow(
                                        L10n.text(lang, "الاستحواذ", "Possession"),
                                        live.homePossession.toFloat(),
                                        (100 - live.homePossession).toFloat(),
                                        "${live.homePossession}%",
                                        "${100 - live.homePossession}%",
                                        hc,
                                        ac
                                    )
                                    BroadcastStatComparisonRow(
                                        "xG",
                                        live.homeXg.coerceAtLeast(0.05f),
                                        live.awayXg.coerceAtLeast(0.05f),
                                        String.format("%.2f", live.homeXg),
                                        String.format("%.2f", live.awayXg),
                                        hc,
                                        ac
                                    )
                                    BroadcastStatComparisonRow(
                                        L10n.text(lang, "تسديدات (مرمى)", "Shots (OT)"),
                                        live.homeShots.toFloat().coerceAtLeast(0.5f),
                                        live.awayShots.toFloat().coerceAtLeast(0.5f),
                                        "${live.homeShots} (${live.homeShotsOnTarget})",
                                        "${live.awayShots} (${live.awayShotsOnTarget})",
                                        hc,
                                        ac
                                    )
                                    BroadcastStatComparisonRow(
                                        L10n.text(lang, "ركنيات", "Corners"),
                                        live.homeCorners.toFloat().coerceAtLeast(0.5f),
                                        live.awayCorners.toFloat().coerceAtLeast(0.5f),
                                        "${live.homeCorners}",
                                        "${live.awayCorners}",
                                        hc,
                                        ac
                                    )
                                }
                            }

                            // 0' -> 45' Momentum Chart
                            Surface(
                                color = PitchCard,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(L10n.text(lang, "زخم الشوط الأول (0' ← 45')", "1st Half Momentum (0' -> 45')"), style = MaterialTheme.typography.labelSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                                        Text("HT", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MutedSlate)
                                    }
                                    MomentumBarsCanvas(
                                        momentum = live.momentumHistory.take(45),
                                        modifier = Modifier.fillMaxWidth().height(54.dp)
                                    )
                                }
                            }

                            StudioPunditBubble(
                                punditName = L10n.text(lang, "الكابتن تامر — قراءة الشوط", "Alex Shaw — Half-Time Read"),
                                accent = ChampionshipGold,
                                text = pundit1
                            )
                            StudioPunditBubble(
                                punditName = L10n.text(lang, "كابتن شريف — اللياقة والانضباط", "Liam Carter — Fitness & Cards"),
                                accent = if (userYc >= 2 || avgStamina < 72) CrimsonRed else SkyCyan,
                                text = pundit2
                            )
                        }

                        1 -> Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (pendingSubOutId != null && live.subsUsed < 5) {
                                val outP = squadMap[pendingSubOutId]
                                Surface(
                                    color = EmeraldDim.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, EmeraldFloodlight),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                L10n.text(lang, "اختر بديل ${outP?.name?.substringAfterLast(" ") ?: ""}", "Pick Sub for ${outP?.name?.substringAfterLast(" ") ?: ""}"),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = EmeraldFloodlight,
                                                fontWeight = FontWeight.Bold
                                            )
                                            TextButton(onClick = { pendingSubOutId = null }, modifier = Modifier.height(48.dp)) {
                                                Text(L10n.text(lang, "إلغاء", "Cancel"), color = ChalkWhite)
                                            }
                                        }
                                        val benchCandidates = career.tactics.benchIds.mapNotNull { squadMap[it] }
                                            .sortedByDescending { (if (it.position == outP?.position) 20 else 0) + it.overall }
                                        LazyColumn(modifier = Modifier.heightIn(max = 220.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            items(benchCandidates, key = { "htb_${it.id}" }) { bp ->
                                                Surface(
                                                    color = PitchCardElevated,
                                                    shape = RoundedCornerShape(10.dp),
                                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                                                    modifier = Modifier.fillMaxWidth().clickable {
                                                        onMakeSub(pendingSubOutId!!, bp.id)
                                                        pendingSubOutId = null
                                                    }
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                            Text(bp.position.code, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = osmPositionLineColor(bp.position), fontWeight = FontWeight.Bold)
                                                            Text(bp.name, style = MaterialTheme.typography.bodySmall, color = ChalkWhite, fontWeight = FontWeight.SemiBold)
                                                        }
                                                        Text("OVR ${bp.overall} • ${bp.fitness}%", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = EmeraldFloodlight)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    L10n.text(lang, "الأفضل في الشوط الأول", "Top Performers"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampionshipGold,
                                    fontWeight = FontWeight.Bold
                                )
                                topPerformers.forEach { p ->
                                    HalfTimePlayerRow(
                                        player = p,
                                        rating = live.playerRatings[p.id] ?: 6.5f,
                                        stamina = live.playerStamina[p.id] ?: p.fitness,
                                        hasYellow = live.events.any { it.type == MatchEventType.YELLOW_CARD && it.playerName == p.name },
                                        accent = EmeraldFloodlight,
                                        canSub = live.subsUsed < 5,
                                        subLabel = L10n.text(lang, "بدّل", "Sub"),
                                        onSubClick = { pendingSubOutId = p.id }
                                    )
                                }
                                HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                                Text(
                                    L10n.text(lang, "بحاجة لانتباه / تبديل", "Fatigued / At Risk"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrimsonRed,
                                    fontWeight = FontWeight.Bold
                                )
                                alertPlayers.forEach { p ->
                                    HalfTimePlayerRow(
                                        player = p,
                                        rating = live.playerRatings[p.id] ?: 6.5f,
                                        stamina = live.playerStamina[p.id] ?: p.fitness,
                                        hasYellow = live.events.any { it.type == MatchEventType.YELLOW_CARD && it.playerName == p.name },
                                        accent = CrimsonRed,
                                        canSub = live.subsUsed < 5,
                                        subLabel = L10n.text(lang, "بدّل", "Sub"),
                                        onSubClick = { pendingSubOutId = p.id }
                                    )
                                }
                            }
                        }

                        else -> Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(
                                L10n.text(lang, "اختر خطاب غرفة الملابس لبداية الشوط الثاني:", "Choose your dressing room talk for the 2nd half:"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedSlate
                            )
                            val talks = listOf(
                                TeamTalkOption("FIRE_UP", L10n.text(lang, "تحفيز ناري", "Fire Them Up"), L10n.text(lang, "هجوم + حماس عالٍ (+16%)", "Attacking + Demand More (+16%)"), Icons.Rounded.LocalFireDepartment, CrimsonRed),
                                TeamTalkOption("COUNTER_TRAP", L10n.text(lang, "مصيدة المرتدات", "Counter Trap"), L10n.text(lang, "توازن + تحولات سريعة (+11%)", "Balanced + Quick Breaks (+11%)"), Icons.Rounded.Bolt, ChampionshipGold),
                                TeamTalkOption("CALM_FOCUS", L10n.text(lang, "تركيز وهدوء", "Calm Focus"), L10n.text(lang, "تشجيع وثبات ذهني (+9%)", "Encourage + Composure (+9%)"), Icons.Rounded.Psychology, SkyCyan),
                                TeamTalkOption("DISCIPLINE", L10n.text(lang, "انضباط وتجنب الكروت", "Discipline"), L10n.text(lang, "تضييق المساحات وحذر (+7%)", "Tighten Up + Fewer Cards (+7%)"), Icons.Rounded.Shield, EmeraldFloodlight),
                                TeamTalkOption("KEEP_SHAPE", L10n.text(lang, "تأمين الدفاع", "Hold Shape"), L10n.text(lang, "دفاع صلب وحماية النتيجة (+4%)", "Defensive Block + Control (+4%)"), Icons.Rounded.Lock, Color(0xFFA78BFA))
                            )
                            talks.forEach { t ->
                                Surface(
                                    onClick = { onResume(t.key) },
                                    color = PitchCardElevated,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, t.accent.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("ht_talk_${t.key.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(color = t.accent.copy(alpha = 0.16f), shape = CircleShape, modifier = Modifier.size(34.dp)) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(t.icon, contentDescription = null, tint = t.accent, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(t.title, style = MaterialTheme.typography.labelLarge, color = ChalkWhite, fontWeight = FontWeight.Bold)
                                            Text(t.subtitle, style = MaterialTheme.typography.labelSmall, color = t.accent)
                                        }
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = t.accent)
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Kickoff 2nd Half footer (when not on Team Talk tab)
                if (studioTab != 2) {
                    Button(
                        onClick = { studioTab = 2 },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = Color(0xFF1F1600)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(L10n.text(lang, "وجّه خطابك وابدأ الشوط الثاني", "Give Team Talk & Start 2nd Half"), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

private data class TeamTalkOption(
    val key: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
private fun HalfTimePlayerRow(
    player: Player,
    rating: Float,
    stamina: Int,
    hasYellow: Boolean,
    accent: Color,
    canSub: Boolean,
    subLabel: String,
    onSubClick: () -> Unit
) {
    Surface(
        color = PitchCard,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                player.position.code,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = osmPositionLineColor(player.position),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${player.name}${if (hasYellow) " [YC]" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ChalkWhite,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text("$stamina% FIT", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = if (stamina < 65) CrimsonRed else MutedSlate)
            }
            Surface(color = accent.copy(alpha = 0.16f), shape = RoundedCornerShape(6.dp)) {
                Text(
                    String.format("%.1f", rating),
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
            if (canSub) {
                TextButton(
                    onClick = onSubClick,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(subLabel, color = SkyCyan, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Full-Screen Broadcast Post-Match Analysis Studio (zero-scroll 3-tab cockpit).
 */
@Composable
fun PostMatchStudioOverlay(
    lang: AppLanguage,
    career: CareerSaveState,
    live: LiveMatchState,
    homeClub: Club?,
    awayClub: Club?,
    activeClub: Club?,
    postMatchAdClaimed: Boolean,
    onWatchSponsorAd: () -> Unit,
    onConfirmAndContinue: () -> Unit
) {
    var studioTab by remember { mutableIntStateOf(0) } // 0 = Verdict, 1 = Match Stats, 2 = Matchday
    val userWon = if (live.isUserHome) live.homeScore > live.awayScore else live.awayScore > live.homeScore
    val isDraw = live.homeScore == live.awayScore
    val resultAccent = when {
        userWon -> EmeraldFloodlight
        isDraw -> SkyCyan
        else -> CrimsonRed
    }
    val resultLabel = when {
        userWon -> L10n.text(lang, "انتصار", "WIN")
        isDraw -> L10n.text(lang, "تعادل", "DRAW")
        else -> L10n.text(lang, "خسارة", "LOSS")
    }
    val motmPlayer = remember(live.manOfTheMatch, career.players) {
        career.players.firstOrNull { it.name == live.manOfTheMatch }
    }
    val worstPlayer = remember(live.worstPlayerOfMatch, career.players) {
        career.players.firstOrNull { it.name == live.worstPlayerOfMatch }
    }
    val goalEvents = remember(live.events) {
        live.events.filter {
            it.type == MatchEventType.GOAL ||
                it.type == MatchEventType.PENALTY_SCORED ||
                it.type == MatchEventType.FREE_KICK_GOAL
        }.reversed()
    }
    val (leftPct, midPct, rightPct) = remember(live.heatPoints) {
        if (live.heatPoints.isEmpty()) Triple(33, 34, 33)
        else {
            val l = live.heatPoints.count { it.second < 0.34f }
            val m = live.heatPoints.count { it.second in 0.34f..0.66f }
            val total = live.heatPoints.size.coerceAtLeast(1)
            val lp = l * 100 / total
            val mp = m * 100 / total
            Triple(lp, mp, (100 - lp - mp).coerceAtLeast(0))
        }
    }
    val currentFx = remember(career.fixtures, live.fixtureId) {
        career.fixtures.firstOrNull { it.id == live.fixtureId }
    }
    val otherMdFixtures = remember(career.fixtures, currentFx, live.fixtureId) {
        if (currentFx == null) emptyList()
        else career.fixtures.filter {
            it.id != live.fixtureId && it.competitionId == currentFx.competitionId && it.matchday == currentFx.matchday
        }.take(6)
    }
    val compLeague = remember(career.leagues, currentFx, activeClub) {
        career.leagues.firstOrNull { it.id == (currentFx?.competitionId ?: activeClub?.leagueId) }
    }
    val clubMap = remember(career.clubs) { career.clubs.associateBy { it.id } }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false, dismissOnBackPress = false)
    ) {
        Surface(
            color = PitchObsidian,
            modifier = Modifier.fillMaxSize().safeDrawingPadding()
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = resultAccent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, resultAccent.copy(alpha = 0.5f))
                    ) {
                        Text(
                            L10n.text(lang, "استوديو ما بعد المباراة • FT", "POST-MATCH STUDIO • FT"),
                            style = MaterialTheme.typography.labelSmall,
                            color = resultAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        color = resultAccent,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            resultLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF04140D),
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                // Pinned Final Scoreboard with Two-Pundit Post-Match Broadcast Studio
                Surface(
                    color = PitchCardElevated,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, resultAccent.copy(alpha = 0.75f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        CinematicPhotoBackdrop(
                            drawableRes = R.drawable.img_analysis_studio_two_1798275787242,
                            contentDescription = "Post-match analysis studio with two pundits",
                            scrimTopAlpha = 0.28f,
                            scrimBottomAlpha = 0.86f,
                            tintAccent = if (userWon) EmeraldDim else PitchObsidian,
                            modifier = Modifier.matchParentSize()
                        )
                        AnimatedFloodlightOverlay(
                            primaryBeamColor = resultAccent,
                            secondaryBeamColor = ChampionshipGold,
                            modifier = Modifier.matchParentSize()
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    ClubKitBadge(
                                        homeClub?.primaryColorHex ?: live.homeColorHex,
                                        homeClub?.secondaryColorHex ?: 0xFFFFFFFF,
                                        homeClub?.kitPattern ?: KitPattern.SOLID,
                                        homeClub?.shortName ?: live.homeName.take(3).uppercase(),
                                        size = 40.dp
                                    )
                                    Text(
                                        if (lang == AppLanguage.ARABIC) homeClub?.nameAr ?: live.homeName else homeClub?.nameEn ?: live.homeName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChalkWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 8.dp)) {
                                    Text(
                                        "${live.homeScore}  -  ${live.awayScore}",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = ChampionshipGold
                                    )
                                    Text(
                                        "xG ${String.format("%.1f", live.homeXg)} - ${String.format("%.1f", live.awayXg)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = SkyCyan
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    ClubKitBadge(
                                        awayClub?.primaryColorHex ?: live.awayColorHex,
                                        awayClub?.secondaryColorHex ?: 0xFFFFFFFF,
                                        awayClub?.kitPattern ?: KitPattern.SOLID,
                                        awayClub?.shortName ?: live.awayName.take(3).uppercase(),
                                        size = 40.dp
                                    )
                                    Text(
                                        if (lang == AppLanguage.ARABIC) awayClub?.nameAr ?: live.awayName else awayClub?.nameEn ?: live.awayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ChalkWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (goalEvents.isNotEmpty()) {
                                Text(
                                    goalEvents.joinToString(" • ") { "${it.playerName.substringAfterLast(" ")} ${it.minute}'" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldFloodlight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (!live.penaltyShootoutSummary.isNullOrBlank()) {
                                Text(live.penaltyShootoutSummary, style = MaterialTheme.typography.labelSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 3-Pill Zero-Scroll Switcher
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        0 to L10n.text(lang, "الملخص", "Summary"),
                        1 to L10n.text(lang, "التحليل", "Analytics"),
                        2 to L10n.text(lang, "الجولة", "Matchday")
                    ).forEach { (idx, label) ->
                        Surface(
                            onClick = { studioTab = idx },
                            color = if (studioTab == idx) EmeraldDim else PitchCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (studioTab == idx) EmeraldFloodlight else Color.White.copy(alpha = 0.08f)),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (studioTab == idx) EmeraldFloodlight else MutedSlate,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Body
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (studioTab) {
                        0 -> Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            // MOTM & Lowest Rated Row
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Surface(
                                    color = GoldContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.55f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (motmPlayer != null) {
                                            PlayerAvatarPortrait(
                                                player = motmPlayer,
                                                primaryClubHex = if (motmPlayer.clubId == live.homeClubId) live.homeColorHex else live.awayColorHex,
                                                secondaryClubHex = 0xFFF5B82E,
                                                size = 38.dp
                                            )
                                        } else {
                                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(28.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(L10n.text(lang, "رجل المباراة", "MOTM"), style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                                            Text(
                                                live.manOfTheMatch.ifBlank { "-" }.substringAfterLast(" "),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = ChalkWhite,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (live.worstPlayerOfMatch.isNotBlank()) {
                                    Surface(
                                        color = CrimsonDim.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.4f)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (worstPlayer != null) {
                                                PlayerAvatarPortrait(
                                                    player = worstPlayer,
                                                    primaryClubHex = if (worstPlayer.clubId == live.homeClubId) live.homeColorHex else live.awayColorHex,
                                                    secondaryClubHex = 0xFFEF4444,
                                                    size = 38.dp
                                                )
                                            } else {
                                                Icon(Icons.Rounded.TrendingDown, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(24.dp))
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(L10n.text(lang, "الأقل تقييماً", "LOWEST"), style = MaterialTheme.typography.labelSmall, color = CrimsonRed)
                                                Text(
                                                    live.worstPlayerOfMatch.substringAfterLast(" "),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = ChalkWhite,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            StudioPunditBubble(
                                punditName = L10n.text(lang, "تقييم الاستوديو النهائي", "Final Studio Verdict"),
                                accent = resultAccent,
                                text = (if (lang == AppLanguage.ARABIC) live.postMatchAnalysisAr else live.postMatchAnalysisEn).ifBlank {
                                    L10n.text(lang, "مباراة مثيرة وحافلة بالأرقام واللحظات الحاسمة.", "An eventful match full of decisive moments.")
                                }
                            )

                            // Club Impact Chips
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                StudioMetricChip(
                                    L10n.text(lang, "الروح المعنوية", "Morale"),
                                    when { userWon -> "+8%"; isDraw -> "+1%"; else -> "-6%" },
                                    resultAccent,
                                    Modifier.weight(1f)
                                )
                                StudioMetricChip(
                                    L10n.text(lang, "الإدارة", "Board"),
                                    when { userWon -> "+5%"; isDraw -> "0%"; else -> "-4%" },
                                    if (userWon) EmeraldFloodlight else if (isDraw) MutedSlate else CrimsonRed,
                                    Modifier.weight(1f)
                                )
                                StudioMetricChip(
                                    L10n.text(lang, "الجماهير", "Fans"),
                                    when { userWon -> "+6%"; isDraw -> "+1%"; else -> "-5%" },
                                    ChampionshipGold,
                                    Modifier.weight(1f)
                                )
                            }

                            // Opt-in Sponsor Grant Button (preserved testTag!)
                            val postGrant = CareerEngine.formatMoney(CareerEngine.computeSponsorGrant(activeClub))
                            OutlinedButton(
                                onClick = onWatchSponsorAd,
                                enabled = !postMatchAdClaimed,
                                border = BorderStroke(1.dp, if (postMatchAdClaimed) EmeraldFloodlight else ChampionshipGold),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("post_match_sponsor_ad_btn")
                            ) {
                                Icon(
                                    if (postMatchAdClaimed) Icons.Rounded.CheckCircle else Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    tint = if (postMatchAdClaimed) EmeraldFloodlight else ChampionshipGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (postMatchAdClaimed) L10n.text(lang, "تم استلام المنحة", "Sponsor Claimed")
                                    else L10n.text(lang, "منحة الراعي (+$postGrant)", "Sponsor Bonus (+$postGrant)"),
                                    color = if (postMatchAdClaimed) EmeraldFloodlight else ChampionshipGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        1 -> Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = PitchCard,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
                            ) {
                                Column(modifier = Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    val hc = Color(live.homeColorHex)
                                    val ac = Color(live.awayColorHex)
                                    BroadcastStatComparisonRow(L10n.text(lang, "الاستحواذ", "Possession"), live.homePossession.toFloat(), (100 - live.homePossession).toFloat(), "${live.homePossession}%", "${100 - live.homePossession}%", hc, ac)
                                    BroadcastStatComparisonRow("xG", live.homeXg.coerceAtLeast(0.05f), live.awayXg.coerceAtLeast(0.05f), String.format("%.2f", live.homeXg), String.format("%.2f", live.awayXg), hc, ac)
                                    BroadcastStatComparisonRow(L10n.text(lang, "تسديدات (مرمى)", "Shots (OT)"), live.homeShots.toFloat().coerceAtLeast(0.5f), live.awayShots.toFloat().coerceAtLeast(0.5f), "${live.homeShots} (${live.homeShotsOnTarget})", "${live.awayShots} (${live.awayShotsOnTarget})", hc, ac)
                                    BroadcastStatComparisonRow(L10n.text(lang, "التمريرات", "Passes"), live.homePasses.toFloat().coerceAtLeast(1f), live.awayPasses.toFloat().coerceAtLeast(1f), "${live.homePasses}", "${live.awayPasses}", hc, ac)
                                    BroadcastStatComparisonRow(L10n.text(lang, "ركنيات / أخطاء", "Corn / Fouls"), live.homeCorners.toFloat().coerceAtLeast(0.5f), live.awayCorners.toFloat().coerceAtLeast(0.5f), "${live.homeCorners}C • ${live.homeFouls}F", "${live.awayCorners}C • ${live.awayFouls}F", hc, ac)
                                }
                            }
                            MomentumBarsCanvas(
                                momentum = live.momentumHistory.takeLast(60),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PitchCard)
                                    .padding(6.dp)
                            )
                            AttackingZonesPitchCanvas(
                                lang = lang,
                                leftPct = leftPct,
                                midPct = midPct,
                                rightPct = rightPct,
                                shotPoints = live.shotPoints,
                                homeColor = Color(homeClub?.primaryColorHex ?: live.homeColorHex),
                                awayColor = Color(awayClub?.primaryColorHex ?: live.awayColorHex),
                                modifier = Modifier.fillMaxWidth().weight(1f).heightIn(min = 90.dp)
                            )
                        }

                        else -> Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                L10n.text(lang, "نتائج نفس الجولة", "Around the Matchday"),
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampionshipGold,
                                fontWeight = FontWeight.Bold
                            )
                            if (otherMdFixtures.isEmpty()) {
                                Surface(color = PitchCard, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text(L10n.text(lang, "مباراة ودية أو إقصائية منفردة.", "Standalone cup or friendly fixture."), style = MaterialTheme.typography.bodySmall, color = MutedSlate, modifier = Modifier.padding(14.dp))
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    otherMdFixtures.chunked(2).forEach { pair ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                            pair.forEach { fx ->
                                                val hc = clubMap[fx.homeClubId]?.shortName ?: "HOM"
                                                val ac = clubMap[fx.awayClubId]?.shortName ?: "AWY"
                                                Surface(
                                                    color = PitchCard,
                                                    shape = RoundedCornerShape(10.dp),
                                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.06f)),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        if (fx.isPlayed) "$hc ${fx.homeScore}-${fx.awayScore} $ac" else "$hc vs $ac",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                                        color = ChalkWhite,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                                                    )
                                                }
                                            }
                                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            if (compLeague != null && compLeague.standings.isNotEmpty()) {
                                HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        L10n.text(lang, "جدول الدوري الكامل — ${compLeague.nameAr}", "Full Table — ${compLeague.nameEn}"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EmeraldFloodlight,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${compLeague.standings.size} ${L10n.text(lang, "نادي", "Clubs")}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = ChampionshipGold
                                    )
                                }
                                Surface(
                                    color = PitchCard,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
                                    modifier = Modifier.fillMaxWidth().weight(1f)
                                ) {
                                    Column(modifier = Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("#", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(22.dp))
                                            Text(L10n.text(lang, "النادي", "Club"), style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.weight(1f))
                                            Text("P", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                                            Text("W", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                                            Text("GD", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(30.dp), textAlign = TextAlign.Center)
                                            Text("PTS", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp), textAlign = TextAlign.End)
                                        }
                                        HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                                        LazyColumn(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
                                            items(compLeague.standings.indices.toList(), key = { "pmst_${compLeague.id}_$it" }) { idx ->
                                                val row = compLeague.standings[idx]
                                                val c = clubMap[row.clubId]
                                                val isMine = row.clubId == activeClub?.id
                                                val zoneCol = when {
                                                    idx == 0 -> ChampionshipGold
                                                    idx < compLeague.promotionSpots || idx < 4 -> EmeraldFloodlight
                                                    idx >= compLeague.standings.size - compLeague.relegationSpots && compLeague.relegationSpots > 0 -> CrimsonRed
                                                    else -> Color.Transparent
                                                }
                                                val gd = row.goalsFor - row.goalsAgainst
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(IntrinsicSize.Min)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(if (isMine) EmeraldDim else Color.Transparent),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(modifier = Modifier.width(3.dp).fillMaxHeight().background(zoneCol))
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text("${idx + 1}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = if (idx == 0) ChampionshipGold else if (zoneCol != Color.Transparent) zoneCol else MutedSlate, modifier = Modifier.width(20.dp))
                                                        Text(
                                                            if (lang == AppLanguage.ARABIC) c?.nameAr ?: "" else c?.nameEn ?: "",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = if (isMine) EmeraldFloodlight else ChalkWhite,
                                                            fontWeight = if (isMine) FontWeight.Bold else FontWeight.Normal,
                                                            modifier = Modifier.weight(1f),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text("${row.played}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MutedSlate, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                                                        Text("${row.won}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MutedSlate, modifier = Modifier.width(22.dp), textAlign = TextAlign.Center)
                                                        Text(if (gd >= 0) "+$gd" else "$gd", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = if (gd > 0) EmeraldFloodlight else if (gd < 0) CrimsonRed else MutedSlate, modifier = Modifier.width(30.dp), textAlign = TextAlign.Center)
                                                        Text("${row.points}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = if (isMine) ChampionshipGold else ChalkWhite, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp), textAlign = TextAlign.End)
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

                // Pinned Continue CTA (preserved testTag!)
                Button(
                    onClick = onConfirmAndContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldFloodlight, contentColor = Color(0xFF042112)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("finish_match_continue_btn")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(L10n.text(lang, "حفظ النتيجة والمتابعة", "Confirm & Continue"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun MomentumBarsCanvas(
    momentum: List<Int>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val mw = size.width
        val mh = size.height
        if (mw <= 20f || mh <= 10f) return@Canvas
        val midY = mh / 2f
        drawLine(Color.White.copy(alpha = 0.2f), Offset(0f, midY), Offset(mw, midY), 1.4f)
        if (momentum.isEmpty()) return@Canvas
        val barW = (mw / momentum.size.coerceAtLeast(30)).coerceAtLeast(2.5f)
        momentum.forEachIndexed { idx, mom ->
            val barH = ((abs(mom) / 10f) * (mh * 0.44f)).coerceAtLeast(2f)
            val top = if (mom >= 0) midY - barH else midY
            val col = if (mom >= 0) EmeraldFloodlight else CrimsonRed
            drawRoundRect(
                color = col.copy(alpha = 0.9f),
                topLeft = Offset(idx * barW, top),
                size = Size((barW - 1.5f).coerceAtLeast(1.8f), barH),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    }
}
