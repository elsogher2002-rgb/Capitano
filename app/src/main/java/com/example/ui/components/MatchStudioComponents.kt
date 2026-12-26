package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.*
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.ui.theme.*
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Full-screen Broadcast Pre-Match Analysis Studio (zero-scroll tabbed cockpit).
 */
@Composable
fun PreMatchStudioDialog(
    lang: AppLanguage,
    career: CareerSaveState,
    activeClub: Club,
    oppClub: Club,
    fixture: Fixture,
    onApplyCounterTactic: (TacticalPlan) -> Unit,
    onStartMatch: () -> Unit,
    onDismiss: () -> Unit
) {
    var studioTab by remember { mutableIntStateOf(0) } // 0 = Analysis, 1 = Lineups, 2 = Tactics
    val homeClub = if (fixture.homeClubId == activeClub.id) activeClub else oppClub
    val awayClub = if (fixture.awayClubId == activeClub.id) activeClub else oppClub

    val userPlayers = remember(career.players, activeClub.id) {
        career.players.filter { it.clubId == activeClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
    }
    val oppPlayers = remember(career.players, oppClub.id) {
        career.players.filter { it.clubId == oppClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
    }
    val starterMap = remember(userPlayers) { userPlayers.associateBy { it.id } }
    val userXI = remember(career.tactics.starterIds, starterMap, userPlayers) {
        career.tactics.starterIds.mapNotNull { starterMap[it] }.ifEmpty { userPlayers.sortedByDescending { it.overall }.take(11) }
    }
    val oppXI = remember(oppPlayers) { oppPlayers.sortedByDescending { it.overall }.take(11) }

    val uAtt = userPlayers.filter { it.position.line == 3 }.sortedByDescending { it.overall }.take(3).map { it.overall }.average().let { if (it.isNaN()) activeClub.reputation else it.toInt() }
    val uMid = userPlayers.filter { it.position.line == 2 }.sortedByDescending { it.overall }.take(3).map { it.overall }.average().let { if (it.isNaN()) activeClub.reputation else it.toInt() }
    val uDef = userPlayers.filter { it.position.line <= 1 }.sortedByDescending { it.overall }.take(4).map { it.overall }.average().let { if (it.isNaN()) activeClub.reputation else it.toInt() }
    val oAtt = oppPlayers.filter { it.position.line == 3 }.sortedByDescending { it.overall }.take(3).map { it.overall }.average().let { if (it.isNaN()) oppClub.reputation else it.toInt() }
    val oMid = oppPlayers.filter { it.position.line == 2 }.sortedByDescending { it.overall }.take(3).map { it.overall }.average().let { if (it.isNaN()) oppClub.reputation else it.toInt() }
    val oDef = oppPlayers.filter { it.position.line <= 1 }.sortedByDescending { it.overall }.take(4).map { it.overall }.average().let { if (it.isNaN()) oppClub.reputation else it.toInt() }

    val hAtt = if (homeClub.id == activeClub.id) uAtt else oAtt
    val aAtt = if (awayClub.id == activeClub.id) uAtt else oAtt
    val hMid = if (homeClub.id == activeClub.id) uMid else oMid
    val aMid = if (awayClub.id == activeClub.id) uMid else oMid
    val hDef = if (homeClub.id == activeClub.id) uDef else oDef
    val aDef = if (awayClub.id == activeClub.id) uDef else oDef

    val hPower = (hAtt + hMid + hDef) / 3.0 + 3.0
    val aPower = (aAtt + aMid + aDef) / 3.0
    val diff = (hPower - aPower).coerceIn(-28.0, 28.0)
    val drawPct = (27 - abs(diff) * 0.45).toInt().coerceIn(14, 29)
    val remain = 100 - drawPct
    val homePct = (remain * (0.5 + diff / 72.0)).toInt().coerceIn(12, remain - 12)
    val awayPct = (remain - homePct).coerceAtLeast(12)

    val predHome = (1.3 + (diff / 14.0)).roundToInt().coerceIn(0, 4)
    val predAway = (1.1 - (diff / 16.0)).roundToInt().coerceIn(0, 4)

    val uPace = userXI.map { it.pace }.average().let { if (it.isNaN()) 70 else it.toInt() }
    val oPace = oppXI.map { it.pace }.average().let { if (it.isNaN()) 70 else it.toInt() }
    val uPass = userXI.map { it.passing }.average().let { if (it.isNaN()) 70 else it.toInt() }
    val oPass = oppXI.map { it.passing }.average().let { if (it.isNaN()) 70 else it.toInt() }
    val uPhys = userXI.map { it.physical }.average().let { if (it.isNaN()) 70 else it.toInt() }
    val oPhys = oppXI.map { it.physical }.average().let { if (it.isNaN()) 70 else it.toInt() }

    val myStar = remember(userXI) { userXI.maxByOrNull { it.overall * 3 + it.seasonGoals * 4 } }
    val oppStar = remember(oppXI) { oppXI.maxByOrNull { it.overall * 3 + it.seasonGoals * 4 } }

    val oppHash = abs((oppClub.id + fixture.matchday.toString()).hashCode())
    val oppFormation = remember(oppHash) { Formation.entries[oppHash % Formation.entries.size] }
    val oppGamePlan = remember(oppFormation) {
        when (oppFormation) {
            Formation.F_4_3_3, Formation.F_3_4_3 -> OsmGamePlan.WING_PLAY
            Formation.F_5_3_2, Formation.F_3_5_2 -> OsmGamePlan.COUNTER_ATTACK
            Formation.F_4_2_3_1, Formation.F_4_1_4_1 -> OsmGamePlan.SHOOT_ON_SIGHT
            Formation.F_4_4_2 -> OsmGamePlan.PASSING_GAME
        }
    }
    val refStrict = if (fixture.isDerby || fixture.isFinal) 8 else 6
    val userAvg = (uAtt + uMid + uDef) / 3
    val oppAvg = (oAtt + oMid + oDef) / 3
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
    val recTackling = when {
        refStrict >= 8 -> TacklingAggression.CAUTIOUS
        userAvg + 2 < oppAvg -> TacklingAggression.AGGRESSIVE
        else -> TacklingAggression.NORMAL
    }
    val suggestedPlan = career.tactics.copy(
        formation = counterFormation,
        gamePlan = counterPlan,
        tackling = recTackling,
        pressingPct = if (counterPlan == OsmGamePlan.COUNTER_ATTACK) 44 else 68,
        stylePct = if (counterPlan == OsmGamePlan.COUNTER_ATTACK) 36 else 64,
        tempoPct = if (counterPlan == OsmGamePlan.COUNTER_ATTACK) 74 else 62
    )
    val weakLine = when {
        oDef <= oMid && oDef <= oAtt -> L10n.text(lang, "الدفاع ($oDef)", "Defense ($oDef)")
        oMid <= oAtt -> L10n.text(lang, "الوسط ($oMid)", "Midfield ($oMid)")
        else -> L10n.text(lang, "الهجوم ($oAtt)", "Attack ($oAtt)")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = true)
    ) {
        Surface(
            color = PitchObsidian,
            modifier = Modifier.fillMaxSize().safeDrawingPadding()
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Studio Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LivePulseBadge(
                            label = L10n.text(lang, "استوديو قبل المباراة", "PRE-MATCH STUDIO"),
                            dotColor = ChampionshipGold
                        )
                        if (fixture.isDerby) {
                            Surface(color = CrimsonDim, shape = RoundedCornerShape(6.dp)) {
                                Text(L10n.text(lang, "ديربي", "DERBY"), style = MaterialTheme.typography.labelSmall, color = CrimsonRed, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ChalkWhite)
                    }
                }

                // Compact Broadcast Matchup Banner with real TV Studio Artwork
                Surface(
                    color = PitchCardElevated,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 104.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        CinematicPhotoBackdrop(
                            drawableRes = R.drawable.img_analysis_studio_two_1798275787242,
                            contentDescription = "Broadcast analysis studio with two pundits",
                            scrimTopAlpha = 0.28f,
                            scrimBottomAlpha = 0.86f,
                            modifier = Modifier.matchParentSize()
                        )
                        AnimatedFloodlightOverlay(
                            primaryBeamColor = ChampionshipGold,
                            secondaryBeamColor = EmeraldFloodlight,
                            modifier = Modifier.matchParentSize()
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    ClubKitBadge(homeClub.primaryColorHex, homeClub.secondaryColorHex, homeClub.kitPattern, homeClub.shortName, size = 42.dp)
                                    Text(if (lang == AppLanguage.ARABIC) homeClub.nameAr else homeClub.nameEn, style = MaterialTheme.typography.labelMedium, color = ChalkWhite, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 8.dp)) {
                                    Text(L10n.text(lang, "التوقع", "PRED"), style = MaterialTheme.typography.labelSmall, color = ChalkWhite.copy(alpha = 0.78f))
                                    Text(
                                        "$predHome - $predAway",
                                        style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = ChampionshipGold,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        "MD${fixture.matchday} • ${L10n.text(lang, "حكم", "Ref")} $refStrict/10",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = if (refStrict >= 8) CrimsonRed else SkyCyan
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    ClubKitBadge(awayClub.primaryColorHex, awayClub.secondaryColorHex, awayClub.kitPattern, awayClub.shortName, size = 42.dp)
                                    Text(if (lang == AppLanguage.ARABIC) awayClub.nameAr else awayClub.nameEn, style = MaterialTheme.typography.labelMedium, color = ChalkWhite, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                // 3-Pill Studio Switcher (zero scrolling!)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        0 to L10n.text(lang, "التحليل", "Desk"),
                        1 to L10n.text(lang, "التشكيلة", "Lineups"),
                        2 to L10n.text(lang, "التكتيك المضاد", "Counter")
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

                // Fixed-Height Studio Body
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (studioTab) {
                        0 -> Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = PitchCard, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    val hColor = Color(homeClub.primaryColorHex)
                                    val aColor = Color(awayClub.primaryColorHex)
                                    BroadcastStatComparisonRow("ATT", hAtt.toFloat(), aAtt.toFloat(), "$hAtt", "$aAtt", hColor, aColor)
                                    BroadcastStatComparisonRow("MID", hMid.toFloat(), aMid.toFloat(), "$hMid", "$aMid", hColor, aColor)
                                    BroadcastStatComparisonRow("DEF", hDef.toFloat(), aDef.toFloat(), "$hDef", "$aDef", hColor, aColor)
                                    BroadcastStatComparisonRow(L10n.text(lang, "سرعة", "PACE"), uPace.toFloat(), oPace.toFloat(), "$uPace", "$oPace", EmeraldFloodlight, SkyCyan)
                                    BroadcastStatComparisonRow(L10n.text(lang, "تمرير", "PASS"), uPass.toFloat(), oPass.toFloat(), "$uPass", "$oPass", EmeraldFloodlight, SkyCyan)
                                    BroadcastStatComparisonRow(L10n.text(lang, "بدني", "PHYS"), uPhys.toFloat(), oPhys.toFloat(), "$uPhys", "$oPhys", EmeraldFloodlight, SkyCyan)
                                    WinProbabilityBar(homePct, drawPct, awayPct, L10n.text(lang, "تعادل", "Draw"), EmeraldFloodlight, SkyCyan)
                                }
                            }
                            if (myStar != null && oppStar != null) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Surface(color = PitchCardElevated, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.35f)), modifier = Modifier.weight(1f)) {
                                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            PlayerAvatarPortrait(myStar, activeClub.primaryColorHex, activeClub.secondaryColorHex, size = 38.dp)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(L10n.text(lang, "نجمك", "YOUR STAR"), style = MaterialTheme.typography.labelSmall, color = EmeraldFloodlight)
                                                Text(myStar.name.substringAfterLast(" "), style = MaterialTheme.typography.labelLarge, color = ChalkWhite, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("OVR ${myStar.overall} • ${myStar.seasonGoals}G", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MutedSlate)
                                            }
                                        }
                                    }
                                    Surface(color = PitchCardElevated, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.35f)), modifier = Modifier.weight(1f)) {
                                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            PlayerAvatarPortrait(oppStar, oppClub.primaryColorHex, oppClub.secondaryColorHex, size = 38.dp)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(L10n.text(lang, "أخطر خصم", "THREAT"), style = MaterialTheme.typography.labelSmall, color = CrimsonRed)
                                                Text(oppStar.name.substringAfterLast(" "), style = MaterialTheme.typography.labelLarge, color = ChalkWhite, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("OVR ${oppStar.overall} • ${oppStar.seasonGoals}G", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MutedSlate)
                                            }
                                        }
                                    }
                                }
                            }
                            StudioPunditBubble(
                                punditName = L10n.text(lang, "الكابتن تامر — محلل تكتيكي", "Alex Shaw — Tactical Analyst"),
                                accent = ChampionshipGold,
                                text = L10n.text(
                                    lang,
                                    "نقطة ضعف ${oppClub.nameAr} واضحة في $weakLine. ${if (uPace > oPace) "تفوّقك في السرعة (+${uPace - oPace}) سيفيدك جداً في التحولات السريعة!" else "حافظ على التماسك في الوسط واعتمد على الكرات الثابتة."}",
                                    "${oppClub.nameEn} look most vulnerable in $weakLine. ${if (uPace > oPace) "Your pace edge (+${uPace - oPace}) favors fast transitions!" else "Keep midfield compact and exploit set pieces."}"
                                )
                            )
                        }

                        1 -> Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                Triple(if (lang == AppLanguage.ARABIC) activeClub.nameAr else activeClub.nameEn, userXI, EmeraldFloodlight),
                                Triple(if (lang == AppLanguage.ARABIC) oppClub.nameAr else oppClub.nameEn, oppXI, SkyCyan)
                            ).forEach { (clubTitle, xi, accent) ->
                                Surface(
                                    color = PitchCard,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                ) {
                                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(clubTitle, style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                                        LazyColumn(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            items(xi, key = { "pmxi_${clubTitle}_${it.id}" }) { p ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Text(p.position.code, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = osmPositionLineColor(p.position), fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp))
                                                    Text(p.name.substringAfterLast(" "), style = MaterialTheme.typography.labelSmall, color = ChalkWhite, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                    Text("${p.overall}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = if (p.overall >= 82) ChampionshipGold else MutedSlate, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            StudioPunditBubble(
                                punditName = L10n.text(lang, "كابتن شريف — قراءة المنافس", "Liam Carter — Opposition Scout"),
                                accent = SkyCyan,
                                text = L10n.text(
                                    lang,
                                    "التشكيل المتوقع للخصم: ${oppFormation.code} بأسلوب ${oppGamePlan.labelAr}. الحكم صرامته $refStrict/10، لذلك ننصح بتدخل ${recTackling.labelAr}.",
                                    "Expected opponent shape: ${oppFormation.code} playing ${oppGamePlan.labelEn}. Referee strictness is $refStrict/10 — ${recTackling.labelEn} tackling recommended."
                                )
                            )
                            Surface(
                                color = EmeraldDim.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.2.dp, EmeraldFloodlight.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(L10n.text(lang, "الخطة المضادة المقترحة من الاستوديو", "Studio Counter-Tactic"), style = MaterialTheme.typography.titleSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        StudioMetricChip(L10n.text(lang, "التشكيل", "Formation"), counterFormation.code, EmeraldFloodlight, Modifier.weight(1f))
                                        StudioMetricChip(L10n.text(lang, "الأسلوب", "Plan"), if (lang == AppLanguage.ARABIC) counterPlan.labelAr else counterPlan.labelEn, SkyCyan, Modifier.weight(1.3f))
                                        StudioMetricChip(L10n.text(lang, "التدخل", "Tackling"), if (lang == AppLanguage.ARABIC) recTackling.labelAr else recTackling.labelEn, if (refStrict >= 8) CrimsonRed else ChampionshipGold, Modifier.weight(1f))
                                    }
                                    Button(
                                        onClick = { onApplyCounterTactic(suggestedPlan) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = Color(0xFF1E1400)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("apply_counter_tactic_btn")
                                    ) {
                                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(L10n.text(lang, "طبّق التكتيك المضاد فوراً", "Apply Counter-Tactic"), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            StudioPunditBubble(
                                punditName = L10n.text(lang, "الأجواء والملعب", "Stadium & Conditions"),
                                accent = EmeraldFloodlight,
                                text = L10n.text(
                                    lang,
                                    "المواجهة على ${fixture.stadiumName.ifBlank { homeClub.stadiumName }}. جاهزية ${activeClub.nameAr} ممتازة والمشجعون يتوقعون أداءً حماسياً من أول دقيقة.",
                                    "Played at ${fixture.stadiumName.ifBlank { homeClub.stadiumName }}. ${activeClub.nameEn} fans expect high tempo from kickoff."
                                )
                            )
                        }
                    }
                }

                // Pinned Kickoff Footer
                Button(
                    onClick = onStartMatch,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldFloodlight, contentColor = Color(0xFF042112)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp).testTag("studio_kickoff_btn")
                ) {
                    Icon(Icons.Rounded.SportsSoccer, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        L10n.text(lang, "صافرة البداية • انطلق للمباراة", "Kick Off Now!"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

/**
 * Compact Live Tactical Analysis Studio tab inside LiveMatchScreen (zero-scroll).
 */
@Composable
fun LiveTacticalStudioPane(
    lang: AppLanguage,
    live: LiveMatchState,
    homeClub: Club?,
    awayClub: Club?,
    userAvgStamina: Int,
    onQuickAction: (String) -> Unit
) {
    val userGoals = if (live.isUserHome) live.homeScore else live.awayScore
    val oppGoals = if (live.isUserHome) live.awayScore else live.homeScore
    val userXg = if (live.isUserHome) live.homeXg else live.awayXg
    val oppXg = if (live.isUserHome) live.awayXg else live.homeXg
    val userShots = if (live.isUserHome) live.homeShots else live.awayShots
    val userOnTarget = if (live.isUserHome) live.homeShotsOnTarget else live.awayShotsOnTarget
    val shotAcc = if (userShots > 0) (userOnTarget * 100 / userShots) else 0
    val yellowCards = remember(live.events, live.isUserHome) {
        live.events.count { it.isHome == live.isUserHome && it.type == MatchEventType.YELLOW_CARD }
    }
    val (leftPct, midPct, rightPct) = remember(live.heatPoints) {
        if (live.heatPoints.isEmpty()) Triple(33, 34, 33)
        else {
            val l = live.heatPoints.count { it.second < 0.34f }
            val m = live.heatPoints.count { it.second in 0.34f..0.66f }
            val r = (live.heatPoints.size - l - m).coerceAtLeast(0)
            val total = live.heatPoints.size.coerceAtLeast(1)
            val lp = (l * 100 / total)
            val mp = (m * 100 / total)
            Triple(lp, mp, (100 - lp - mp).coerceAtLeast(0))
        }
    }

    val (tipText, tipActionKey, tipBtnLabel) = when {
        userAvgStamina < 62 && live.subsUsed < 5 -> Triple(
            L10n.text(lang, "إجهاد واضح ($userAvgStamina%)! ادفع بدماء جديدة فوراً.", "Fatigue warning ($userAvgStamina%)! Bring fresh legs now."),
            "SUB",
            L10n.text(lang, "تبديل", "Sub")
        )
        yellowCards >= 2 && live.referee.strictness >= 7 -> Triple(
            L10n.text(lang, "خطر طرد ($yellowCards إنذارات) مع حكم صارم!", "Red card risk ($yellowCards YC) under strict ref!"),
            "CALM",
            L10n.text(lang, "تهدئة", "Calm")
        )
        userGoals < oppGoals && userXg >= oppXg - 0.1f -> Triple(
            L10n.text(lang, "نحن الأفضل في الفرص (xG ${String.format("%.1f", userXg)}) — كثّف الهجوم!", "Winning the xG battle (${String.format("%.1f", userXg)}) — push on!"),
            "ATTACK",
            L10n.text(lang, "هجوم", "Attack")
        )
        userGoals > oppGoals && live.minute >= 65 -> Triple(
            L10n.text(lang, "تقدم ثمين في آخر ثلث — أمّن العمق الدفاعي.", "Protect the lead — lock down the final third."),
            "DEFEND",
            L10n.text(lang, "تأمين", "Lock")
        )
        else -> Triple(
            L10n.text(lang, "إيقاع متوازن — اضغط لخطف هدف التفوق الآن.", "Even contest — press to seize momentum now."),
            "DEMAND",
            L10n.text(lang, "ضغط", "Press")
        )
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            StudioMetricChip(L10n.text(lang, "دقة التسديد", "Accuracy"), "$shotAcc%", SkyCyan, Modifier.weight(1f))
            StudioMetricChip(L10n.text(lang, "الطاقة", "Energy"), "$userAvgStamina%", if (userAvgStamina < 60) CrimsonRed else EmeraldFloodlight, Modifier.weight(1f))
            StudioMetricChip(L10n.text(lang, "إنذارات", "YC Risk"), "$yellowCards", if (yellowCards >= 2) CrimsonRed else ChampionshipGold, Modifier.weight(0.9f))
            StudioMetricChip("xG", "${String.format("%.1f", live.homeXg)}-${String.format("%.1f", live.awayXg)}", ChampionshipGold, Modifier.weight(1.1f))
        }

        // Static Vector 3-Lane Attacking Pressure Canvas (broadcast style, NOT a 2D game)
        AttackingZonesPitchCanvas(
            lang = lang,
            leftPct = leftPct,
            midPct = midPct,
            rightPct = rightPct,
            shotPoints = live.shotPoints,
            homeColor = Color(homeClub?.primaryColorHex ?: live.homeColorHex),
            awayColor = Color(awayClub?.primaryColorHex ?: live.awayColorHex),
            modifier = Modifier.fillMaxWidth().weight(1f).heightIn(min = 96.dp, max = 148.dp)
        )

        // Studio Real-time Callout + 1-Tap Action
        Surface(
            color = PitchCardElevated,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(18.dp))
                Text(tipText, style = MaterialTheme.typography.bodySmall, color = ChalkWhite, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                Button(
                    onClick = { onQuickAction(tipActionKey) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldFloodlight, contentColor = Color(0xFF042112)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(tipBtnLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AttackingZonesPitchCanvas(
    lang: AppLanguage,
    leftPct: Int,
    midPct: Int,
    rightPct: Int,
    shotPoints: List<Pair<Float, Float>>,
    homeColor: Color,
    awayColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(OsmTurfDark)
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w < 30f || h < 30f) return@Canvas
            val laneH = h / 3f
            // 3 attack lanes shading
            drawRect(EmeraldFloodlight.copy(alpha = (leftPct / 180f).coerceIn(0.06f, 0.34f)), Offset(0f, 0f), Size(w, laneH))
            drawRect(ChampionshipGold.copy(alpha = (midPct / 180f).coerceIn(0.06f, 0.34f)), Offset(0f, laneH), Size(w, laneH))
            drawRect(SkyCyan.copy(alpha = (rightPct / 180f).coerceIn(0.06f, 0.34f)), Offset(0f, laneH * 2f), Size(w, laneH))

            // Pitch markings
            drawRoundRect(Color.White.copy(alpha = 0.32f), Offset(4f, 4f), Size(w - 8f, h - 8f), CornerRadius(6f, 6f), style = Stroke(1.4f))
            drawLine(Color.White.copy(alpha = 0.25f), Offset(w / 2f, 4f), Offset(w / 2f, h - 4f), 1.2f)
            drawCircle(Color.White.copy(alpha = 0.22f), radius = h * 0.18f, center = Offset(w / 2f, h / 2f), style = Stroke(1.2f))
            drawLine(Color.White.copy(alpha = 0.18f), Offset(4f, laneH), Offset(w - 4f, laneH), 1f)
            drawLine(Color.White.copy(alpha = 0.18f), Offset(4f, laneH * 2f), Offset(w - 4f, laneH * 2f), 1f)

            // Shot dots
            shotPoints.takeLast(20).forEachIndexed { i, (sx, sy) ->
                val col = if (i % 2 == 0) homeColor else awayColor
                drawCircle(col.copy(alpha = 0.9f), radius = 4f, center = Offset(sx * w, sy * h))
                drawCircle(Color.White, radius = 4f, center = Offset(sx * w, sy * h), style = Stroke(1f))
            }
        }
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 4.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text("${L10n.text(lang, "الجناح الأيسر", "Left")} $leftPct%", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = ChalkWhite, fontWeight = FontWeight.Bold)
            Text("${L10n.text(lang, "العمق", "Center")} $midPct%", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = ChampionshipGold, fontWeight = FontWeight.Bold)
            Text("${L10n.text(lang, "الجناح الأيمن", "Right")} $rightPct%", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = ChalkWhite, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun StudioPunditBubble(
    punditName: String,
    accent: Color,
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PitchCardElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Surface(color = accent.copy(alpha = 0.18f), shape = CircleShape, modifier = Modifier.size(32.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(punditName, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
                Text(text, style = MaterialTheme.typography.bodySmall, color = ChalkWhite.copy(alpha = 0.92f), maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun StudioMetricChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PitchCard,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.07f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                value,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp),
                color = accent,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MutedSlate, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/**
 * Shared atmospheric photo backdrop powered by Coil AsyncImage with a crisp dark obsidian scrim.
 */
@Composable
fun CinematicPhotoBackdrop(
    drawableRes: Int,
    contentDescription: String,
    scrimTopAlpha: Float = 0.55f,
    scrimBottomAlpha: Float = 0.88f,
    tintAccent: Color = PitchObsidian,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }
    Box(modifier = modifier) {
        AsyncImage(
            model = drawableRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            tintAccent.copy(alpha = scrimTopAlpha),
                            PitchObsidian.copy(alpha = (scrimTopAlpha + scrimBottomAlpha) / 2f),
                            PitchObsidian.copy(alpha = scrimBottomAlpha)
                        )
                    )
                )
        )
    }
}

