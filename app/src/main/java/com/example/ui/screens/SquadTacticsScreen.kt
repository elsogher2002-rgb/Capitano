package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.*
import com.example.engine.CareerEngine
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel

@Composable
fun SquadTacticsScreen(
    lang: AppLanguage,
    career: CareerSaveState,
    vm: GameViewModel,
    initialTab: Int = 0,
    onNavigateToMatch: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    LaunchedEffect(initialTab) { selectedTab = initialTab }
    val tabs = listOf(
        L10n.text(lang, "التكتيك", "Tactics"),
        L10n.text(lang, "الفريق الأول", "First Team"),
        L10n.text(lang, "الأكاديمية", "Youth"),
        L10n.text(lang, "التدريب والجهاز", "Training & Staff")
    )

    val activeClub = remember(career.clubs, career.activeClubId) { career.clubs.firstOrNull { it.id == career.activeClubId } }
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CapitanoScreenHeader(
            lang = lang,
            sectionTitle = L10n.text(lang, "التشكيلة والتكتيك", "Squad & Tactics"),
            activeClub = activeClub,
            seasonNumber = career.seasonNumber,
            currentWeek = career.currentWeek
        )
        TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
            tabs.forEachIndexed { idx, title ->
                Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) })
            }
        }
        when (selectedTab) {
            0 -> TacticsBoardTab(lang, career, vm)
            1 -> FirstTeamTab(lang, career, vm)
            2 -> YouthAcademyTab(lang, career, vm, onNavigateToMatch)
            else -> TrainingAndStaffTab(lang, career, vm)
        }
    }
}

@Composable
private fun TacticsBoardTab(lang: AppLanguage, career: CareerSaveState, vm: GameViewModel) {
    val tactics = career.tactics
    val activeClub = remember(career.clubs, career.activeClubId) { career.clubs.firstOrNull { it.id == career.activeClubId } }
    val squad = remember(career.players, career.activeClubId) {
        career.players.filter { it.clubId == career.activeClubId && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
    }
    val playerMap = remember(squad) { squad.associateBy { it.id } }
    var selectedSlot by remember { mutableStateOf<Int?>(null) }
    var swapFirstSlot by remember { mutableStateOf<Int?>(null) }
    var quickSwapMode by remember { mutableStateOf(false) }
    var selectedBenchPlayer by remember { mutableStateOf<Player?>(null) }
    var inspectPlayerFromPitch by remember { mutableStateOf<Player?>(null) }

    if (inspectPlayerFromPitch != null) {
        PlayerProfileDialog(
            lang = lang,
            player = inspectPlayerFromPitch!!,
            career = career,
            vm = vm,
            onDismiss = { inspectPlayerFromPitch = null }
        )
    }

    if (selectedSlot != null) {
        val slotIdx = selectedSlot!!
        val currentId = tactics.starterIds.getOrNull(slotIdx)
        val currentPlayer = currentId?.let { playerMap[it] }
        val currentRole = tactics.slotRoles[slotIdx.toString()] ?: PlayerRole.COMPLETE_FORWARD
        AlertDialog(
            onDismissRequest = { selectedSlot = null },
            confirmButton = { TextButton(onClick = { selectedSlot = null }) { Text(L10n.text(lang, "تم", "Done")) } },
            title = { Text("${tactics.formation.slots.getOrNull(slotIdx)?.code ?: "POS"} • ${currentPlayer?.name ?: "Slot"}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (currentPlayer != null) {
                        FilledTonalButton(
                            onClick = {
                                inspectPlayerFromPitch = currentPlayer
                                selectedSlot = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(L10n.text(lang, "عرض الملف الكامل لـ ${currentPlayer.name}", "Open ${currentPlayer.name}'s Full Profile"))
                        }
                    }
                    Text(L10n.text(lang, "دور اللاعب التكتيكي:", "Assign Player Role:"), style = MaterialTheme.typography.titleMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PlayerRole.entries) { role ->
                            FilterChip(
                                selected = currentRole == role,
                                onClick = { vm.updateTactics(tactics.copy(slotRoles = tactics.slotRoles + (slotIdx.toString() to role))) },
                                label = { Text(if (lang == AppLanguage.ARABIC) role.labelAr else role.labelEn) }
                            )
                        }
                    }
                    HorizontalDivider()
                    val slotTargetPos = tactics.formation.slots.getOrNull(slotIdx)
                    var showAllPositions by remember(slotIdx) { mutableStateOf(false) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (showAllPositions) L10n.text(lang, "كل لاعبي الفريق:", "All Squad Players:")
                            else L10n.text(lang, "بدلاء المركز (${slotTargetPos?.code ?: "POS"}):", "Matching Subs (${slotTargetPos?.code ?: "POS"}):"),
                            style = MaterialTheme.typography.titleMedium
                        )
                        FilterChip(
                            selected = showAllPositions,
                            onClick = { showAllPositions = !showAllPositions },
                            label = { Text(if (showAllPositions) L10n.text(lang, "مطابق فقط", "Pos Only") else L10n.text(lang, "الكل", "All")) }
                        )
                    }
                    val filteredPool = if (showAllPositions || slotTargetPos == null) squad else {
                        squad.filter { cand ->
                            cand.id == currentId ||
                                cand.position == slotTargetPos ||
                                cand.secondaryPosition == slotTargetPos ||
                                cand.position.line == slotTargetPos.line
                        }.ifEmpty { squad }
                    }
                    val sortedCandidates = filteredPool.sortedWith(
                        compareByDescending<Player> { cand ->
                            when {
                                slotTargetPos != null && cand.position == slotTargetPos -> 2
                                slotTargetPos != null && cand.secondaryPosition == slotTargetPos -> 1
                                else -> 0
                            }
                        }.thenByDescending { it.overall }
                    )
                    sortedCandidates.forEach { cand ->
                        val fitRank = when {
                            slotTargetPos != null && cand.position == slotTargetPos -> 2
                            slotTargetPos != null && cand.secondaryPosition == slotTargetPos -> 1
                            else -> 0
                        }
                        val fitLabel = when (fitRank) {
                            2 -> L10n.text(lang, "أساسي", "NAT")
                            1 -> L10n.text(lang, "ثانوي", "SEC")
                            else -> L10n.text(lang, "بديل", "OUT")
                        }
                        val fitColor = when (fitRank) {
                            2 -> EmeraldFloodlight
                            1 -> ChampionshipGold
                            else -> Color(0xFFFDBA74)
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = if (cand.id == currentId) EmeraldDim else PitchCardElevated),
                            border = BorderStroke(1.dp, if (cand.id == currentId) EmeraldFloodlight else PitchBorder),
                            modifier = Modifier.fillMaxWidth().clickable {
                                val list = tactics.starterIds.toMutableList()
                                val existingIdx = list.indexOf(cand.id)
                                if (existingIdx >= 0 && slotIdx < list.size) {
                                    val temp = list[slotIdx]
                                    list[slotIdx] = cand.id
                                    list[existingIdx] = temp
                                } else if (slotIdx < list.size) {
                                    list[slotIdx] = cand.id
                                }
                                vm.updateTactics(tactics.copy(starterIds = list))
                                selectedSlot = null
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(color = osmPositionLineColor(cand.position).copy(alpha = 0.22f), shape = RoundedCornerShape(5.dp)) {
                                    Text(
                                        "${cand.position.code} ${cand.overall}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = osmPositionLineColor(cand.position),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                                Text(cand.name, color = ChalkWhite, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Surface(color = fitColor.copy(alpha = 0.16f), shape = RoundedCornerShape(5.dp)) {
                                    Text(fitLabel, style = MaterialTheme.typography.labelSmall, color = fitColor, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                }
                                Text(
                                    "${cand.fitness}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (cand.injuryWeeksLeft > 0 || cand.suspensionMatches > 0 || cand.fitness < 62) CrimsonRed else EmeraldFloodlight
                                )
                            }
                        }
                    }
                }
            }
        )
    }

    if (selectedBenchPlayer != null) {
        val bp = selectedBenchPlayer!!
        AlertDialog(
            onDismissRequest = { selectedBenchPlayer = null },
            confirmButton = { TextButton(onClick = { selectedBenchPlayer = null }) { Text(L10n.text(lang, "إغلاق", "Close")) } },
            title = { Text("${bp.position.code} • ${bp.name} (${bp.overall})") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = {
                            inspectPlayerFromPitch = bp
                            selectedBenchPlayer = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(L10n.text(lang, "عرض الملف الكامل", "Open Player Profile"))
                    }
                    Text(L10n.text(lang, "إدخال للتشكيل الأساسي بدلاً من:", "Swap Into Starting XI For:"), style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                    tactics.starterIds.forEachIndexed { sIdx, sid ->
                        val sp = playerMap[sid]
                        val slotPos = tactics.formation.slots.getOrNull(sIdx)
                        if (sp != null) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    val newStarters = tactics.starterIds.toMutableList()
                                    val newBench = tactics.benchIds.toMutableList()
                                    newStarters[sIdx] = bp.id
                                    val bIdx = newBench.indexOf(bp.id)
                                    if (bIdx >= 0) newBench[bIdx] = sp.id
                                    vm.updateTactics(tactics.copy(starterIds = newStarters, benchIds = newBench))
                                    selectedBenchPlayer = null
                                }
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${slotPos?.code ?: sp.position.code} ${sp.overall}", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                                    Spacer(Modifier.width(8.dp))
                                    Text(sp.name, color = ChalkWhite, modifier = Modifier.weight(1f), maxLines = 1)
                                    Text("Fit ${sp.fitness}%", style = MaterialTheme.typography.labelSmall, color = if (sp.fitness < 65) CrimsonRed else EmeraldFloodlight)
                                }
                            }
                        }
                    }
                }
            }
        )
    }

    // Side-by-Side Horizontal Pitch (Left) + Instructions & Set Pieces (Right)
    val starters = tactics.starterIds.mapNotNull { playerMap[it] }
    val attRating = starters.filter { it.position.line == 3 }.map { it.overall }.average().let { if (it.isNaN()) 60 else it.toInt() }
    val midRating = starters.filter { it.position.line == 2 }.map { it.overall }.average().let { if (it.isNaN()) 60 else it.toInt() }
    val defRating = starters.filter { it.position.line <= 1 }.map { it.overall }.average().let { if (it.isNaN()) 60 else it.toInt() }
    val chemAvg = starters.map { it.chemistry }.average().let { if (it.isNaN()) 75 else it.toInt() }

    // Dynamic Tactical Profile metrics from Formation + Instructions + Starters
    val styleAttBoost = when (tactics.style) {
        PlayingStyle.DIRECT -> 6
        PlayingStyle.COUNTER -> 4
        PlayingStyle.POSSESSION -> 2
        PlayingStyle.BALANCED -> 3
    } + when (tactics.tempo) {
        TempoSetting.FAST -> 4
        TempoSetting.NORMAL -> 2
        TempoSetting.SLOW -> 0
    }
    val styleCtrlBoost = when (tactics.style) {
        PlayingStyle.POSSESSION -> 8
        PlayingStyle.BALANCED -> 4
        else -> 1
    } + if (tactics.passing == PassingStyle.SHORT) 4 else 1
    val styleDefBoost = when (tactics.pressing) {
        PressingIntensity.LOW -> 6
        PressingIntensity.GEGENPRESS -> 4
        PressingIntensity.HIGH -> 3
        PressingIntensity.MEDIUM -> 4
    } + (if (tactics.manMarking) 3 else 0) + (if (tactics.offsideTrap) 2 else 0)

    val outOfPosCount = tactics.formation.slots.indices.count { idx ->
        val p = tactics.starterIds.getOrNull(idx)?.let { playerMap[it] }
        val pos = tactics.formation.slots.getOrNull(idx)
        p != null && pos != null && p.position != pos && p.secondaryPosition != pos
    }
    val synergyScore = (chemAvg - outOfPosCount * 4).coerceIn(35, 99)

    // Dynamic nearest-neighbor chemistry links adapted to ANY formation (4-3-3, 3-5-2, 4-2-3-1, 5-3-2, etc.)
    val chemLinks = remember(tactics.formation) {
        val coords = tactics.formation.coords
        val edges = mutableSetOf<Pair<Int, Int>>()
        coords.indices.forEach { i ->
            val (ix, iy) = coords[i]
            val neighbors = coords.indices
                .filter { it != i }
                .sortedBy { j ->
                    val (jx, jy) = coords[j]
                    val dx = ix - jx
                    val dy = iy - jy
                    dx * dx + dy * dy
                }
                .take(if (i == 0) 2 else 2)
            neighbors.forEach { j ->
                val edge = if (i < j) i to j else j to i
                edges.add(edge)
            }
        }
        edges.toList()
    }

    val staminaRiskLabel = when {
        tactics.pressing == PressingIntensity.GEGENPRESS && tactics.tempo == TempoSetting.FAST ->
            L10n.text(lang, "إجهاد مرتفع جداً", "Very High Fatigue") to CrimsonRed
        tactics.pressing == PressingIntensity.GEGENPRESS || tactics.pressing == PressingIntensity.HIGH || tactics.tempo == TempoSetting.FAST ->
            L10n.text(lang, "إجهاد متوسط-عالٍ", "High Drain") to ChampionshipGold
        else ->
            L10n.text(lang, "لياقة مستقرة", "Sustainable") to EmeraldFloodlight
    }

    val teamStrength = remember(starters, tactics.benchIds, playerMap) {
        val xiAvg = if (starters.isNotEmpty()) starters.map { it.overall }.average() else 65.0
        val benchAvg = tactics.benchIds.mapNotNull { playerMap[it]?.overall }.let { if (it.isNotEmpty()) it.average() else xiAvg }
        ((xiAvg * 24.0) + (benchAvg * 10.0)).toInt()
    }
    var pesRightTab by remember { mutableIntStateOf(0) }
    val campBonus = if (career.weeklyTraining.closedCampActive) 12 else 0
    val focusBonus = career.weeklyTraining.focus
    val prepAtt = (56 + (if (focusBonus == "ATTACK") 22 else 6) + campBonus + (synergyScore - 70) / 3).coerceIn(30, 100)
    val prepMid = (58 + (if (focusBonus == "SET_PIECES") 16 else 8) + campBonus + (chemAvg - 70) / 3).coerceIn(30, 100)
    val prepDef = (56 + (if (focusBonus == "DEFENSE") 22 else 6) + campBonus + (synergyScore - 70) / 3).coerceIn(30, 100)
    val prepPos = (54 + (if (focusBonus == "FITNESS" || focusBonus == "RECOVERY") 14 else 10) + campBonus + (chemAvg - 70) / 3).coerceIn(30, 100)
    val nextUserRefStrict = remember(career.fixtures, career.activeClubId) {
        if (career.fixtures.any { (it.homeClubId == career.activeClubId || it.awayClubId == career.activeClubId) && !it.isPlayed && (it.isDerby || it.isFinal) }) 8 else 6
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp
        val cardHalfWidth = if (isWide) 24.dp else 28.dp
        val cardWidth = if (isWide) 48.dp else 56.dp

        @Composable
        fun PitchTopBar() {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CinematicHeroBanner(
                    drawableRes = R.drawable.img_tactics_board_hero_1798276605420,
                    contentDescription = L10n.text(lang, "غرفة العمليات التكتيكية", "Tactical War Room"),
                    accentColor = EmeraldFloodlight,
                    height = 76.dp,
                    cornerRadius = 16.dp,
                    scrimTopAlpha = 0.25f,
                    scrimBottomAlpha = 0.86f,
                    enableLightSweep = true
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                L10n.text(lang, "غرفة التكتيكات الذكية", "Tactical War Room"),
                                style = MaterialTheme.typography.titleSmall,
                                color = ChalkWhite,
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
                            Text(
                                "${tactics.formation.code} • ${if (lang == AppLanguage.ARABIC) tactics.style.labelAr else tactics.style.labelEn}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = EmeraldFloodlight,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        Surface(
                            color = PitchObsidian.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                LivePulseDot(color = EmeraldFloodlight, size = 5.dp)
                                Text(
                                    "OVR $teamStrength",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = ChampionshipGold,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = PitchCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.4f)),
                        modifier = Modifier.weight(1.15f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(L10n.text(lang, "القوة", "STR"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                            Text("$teamStrength", style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily), color = ChampionshipGold, fontWeight = FontWeight.Bold)
                        }
                    }
                    MetricPill(L10n.text(lang, "هجوم", "ATT"), "${(attRating + styleAttBoost).coerceAtMost(99)}", CrimsonRed, Modifier.weight(0.9f))
                    MetricPill(L10n.text(lang, "دفاع", "DEF"), "${(defRating + styleDefBoost).coerceAtMost(99)}", EmeraldFloodlight, Modifier.weight(0.9f))
                    MetricPill(L10n.text(lang, "انسجام", "CHEM"), "$synergyScore", SkyCyan, Modifier.weight(0.9f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                        items(Formation.entries) { form ->
                            FilterChip(
                                selected = tactics.formation == form,
                                onClick = {
                                    swapFirstSlot = null
                                    vm.updateTactics(tactics.copy(formation = form))
                                },
                                label = { Text(form.code) }
                            )
                        }
                    }
                    FilledTonalButton(
                        onClick = { vm.autoPickBestXi(prioritizeFitness = false) },
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(L10n.text(lang, "الأفضل", "Best"), style = MaterialTheme.typography.labelSmall)
                    }
                    FilterChip(
                        selected = quickSwapMode,
                        onClick = {
                            quickSwapMode = !quickSwapMode
                            swapFirstSlot = null
                        },
                        label = {
                            Text(
                                if (quickSwapMode && swapFirstSlot != null) L10n.text(lang, "الثاني", "2nd")
                                else L10n.text(lang, "تبديل", "Swap"),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
        }

        @Composable
        fun VerticalPitchBox(pitchModifier: Modifier) {
            Box(modifier = pitchModifier, contentAlignment = Alignment.Center) {
                Box(
                    modifier = if (isWide) {
                        Modifier
                            .fillMaxHeight()
                            .aspectRatio(0.76f, matchHeightConstraintsFirst = true)
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.76f)
                    }
                        .clip(RoundedCornerShape(20.dp))
                        .background(OsmTurfDark)
                        .border(
                            1.8.dp,
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(EmeraldFloodlight.copy(alpha = 0.65f), Color.White.copy(alpha = 0.25f), ChampionshipGold.copy(alpha = 0.45f))
                            ),
                            RoundedCornerShape(20.dp)
                        )
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        if (w <= 24f || h <= 24f) return@Canvas
                        val stripes = 12
                        val sh = h / stripes
                        for (i in 0 until stripes) {
                            drawRect(
                                if (i % 2 == 0) OsmTurfLight else OsmTurfDark,
                                Offset(0f, i * sh),
                                Size(w, sh)
                            )
                        }
                        // Subtle longitudinal broadcast mow texture
                        val vStripes = 6
                        val sw = w / vStripes
                        for (j in 0 until vStripes) {
                            if (j % 2 == 0) drawRect(Color.White.copy(alpha = 0.025f), Offset(j * sw, 0f), Size(sw, h))
                        }
                        // Volumetric night stadium center spotlight & edge vignette
                        drawRect(
                            androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = listOf(Color(0x38A7F3D0), Color.Transparent, Color(0x5503110B)),
                                center = Offset(w / 2f, h / 2f),
                                radius = h * 0.72f
                            )
                        )
                        // Outer touchline
                        drawRect(Color.White.copy(alpha = 0.78f), Offset(10f, 10f), Size(w - 20f, h - 20f), style = Stroke(2.5f))
                        // Horizontal halfway line & glowing center circle
                        drawLine(Color.White.copy(alpha = 0.78f), Offset(10f, h / 2f), Offset(w - 10f, h / 2f), strokeWidth = 2.4f)
                        val circleR = (w * 0.16f).coerceAtMost(h * 0.13f)
                        drawCircle(EmeraldFloodlight.copy(alpha = 0.16f), radius = circleR + 4f, center = Offset(w / 2f, h / 2f), style = Stroke(6f))
                        drawCircle(Color.White.copy(alpha = 0.78f), radius = circleR, center = Offset(w / 2f, h / 2f), style = Stroke(2.2f))
                        drawCircle(Color.White.copy(alpha = 0.92f), radius = 3.6f, center = Offset(w / 2f, h / 2f))
                        // Corner arcs
                        drawArc(Color.White.copy(alpha = 0.55f), 0f, 90f, false, Offset(2f, 2f), Size(16f, 16f), style = Stroke(1.8f))
                        drawArc(Color.White.copy(alpha = 0.55f), 90f, 90f, false, Offset(w - 18f, 2f), Size(16f, 16f), style = Stroke(1.8f))
                        drawArc(Color.White.copy(alpha = 0.55f), 270f, 90f, false, Offset(2f, h - 18f), Size(16f, 16f), style = Stroke(1.8f))
                        drawArc(Color.White.copy(alpha = 0.55f), 180f, 90f, false, Offset(w - 18f, h - 18f), Size(16f, 16f), style = Stroke(1.8f))
                        // Top & Bottom Penalty Boxes
                        val boxW = w * 0.56f
                        val boxH = h * 0.15f
                        drawRect(Color.White.copy(alpha = 0.72f), Offset((w - boxW) / 2f, 10f), Size(boxW, boxH), style = Stroke(2.2f))
                        drawRect(Color.White.copy(alpha = 0.72f), Offset((w - boxW) / 2f, h - 10f - boxH), Size(boxW, boxH), style = Stroke(2.2f))
                        // 6-yard boxes
                        val sixW = w * 0.28f
                        val sixH = h * 0.055f
                        drawRect(Color.White.copy(alpha = 0.56f), Offset((w - sixW) / 2f, 10f), Size(sixW, sixH), style = Stroke(1.8f))
                        drawRect(Color.White.copy(alpha = 0.56f), Offset((w - sixW) / 2f, h - 10f - sixH), Size(sixW, sixH), style = Stroke(1.8f))
                        // Penalty spots & D-arcs
                        drawCircle(Color.White.copy(alpha = 0.85f), 2.8f, Offset(w / 2f, 10f + h * 0.105f))
                        drawCircle(Color.White.copy(alpha = 0.85f), 2.8f, Offset(w / 2f, h - 10f - h * 0.105f))
                        drawArc(Color.White.copy(alpha = 0.55f), 25f, 130f, false, Offset(w * 0.36f, 10f + boxH - h * 0.045f), Size(w * 0.28f, h * 0.09f), style = Stroke(1.9f))
                        drawArc(Color.White.copy(alpha = 0.55f), 205f, 130f, false, Offset(w * 0.36f, h - 10f - boxH - h * 0.045f), Size(w * 0.28f, h * 0.09f), style = Stroke(1.9f))
                        // Goals at top and bottom with net tint
                        val goalW = w * 0.18f
                        drawRect(Color.White.copy(alpha = 0.16f), Offset((w - goalW) / 2f, 2f), Size(goalW, 8f))
                        drawRect(Color.White.copy(alpha = 0.92f), Offset((w - goalW) / 2f, 2f), Size(goalW, 8f), style = Stroke(2.0f))
                        drawRect(Color.White.copy(alpha = 0.16f), Offset((w - goalW) / 2f, h - 10f), Size(goalW, 8f))
                        drawRect(Color.White.copy(alpha = 0.92f), Offset((w - goalW) / 2f, h - 10f), Size(goalW, 8f), style = Stroke(2.0f))

                        // Dynamic Tactical Chemistry Synergy Web (vertical coordinates!)
                        val coords = tactics.formation.coords
                        chemLinks.forEach { (a, b) ->
                            if (a < coords.size && b < coords.size) {
                                val pA = tactics.starterIds.getOrNull(a)?.let { playerMap[it] }
                                val pB = tactics.starterIds.getOrNull(b)?.let { playerMap[it] }
                                if (pA != null && pB != null) {
                                    val sharedNationBonus = if (pA.nationality == pB.nationality) 10 else 0
                                    val linkScore = ((pA.chemistry + pB.chemistry) / 2) + sharedNationBonus
                                    val (nax, nay) = coords[a]
                                    val (nbx, nby) = coords[b]
                                    val start = Offset(nax * w, nay * h)
                                    val end = Offset(nbx * w, nby * h)
                                    val linkColor = when {
                                        linkScore >= 82 -> EmeraldFloodlight
                                        linkScore >= 68 -> ChampionshipGold
                                        else -> CrimsonRed
                                    }
                                    drawLine(
                                        color = linkColor.copy(alpha = 0.22f),
                                        start = start,
                                        end = end,
                                        strokeWidth = 6.0f
                                    )
                                    drawLine(
                                        color = linkColor.copy(alpha = 0.80f),
                                        start = start,
                                        end = end,
                                        strokeWidth = 2.2f,
                                        pathEffect = if (linkScore < 68) PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f) else null
                                    )
                                }
                            }
                        }
                    }
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val boxW = maxWidth
                        val boxH = maxHeight
                        tactics.formation.coords.forEachIndexed { idx, (nx, ny) ->
                            val pid = tactics.starterIds.getOrNull(idx)
                            val player = pid?.let { playerMap[it] }
                            val pos = tactics.formation.slots.getOrNull(idx) ?: Position.CM
                            val isCaptain = player != null && player.id == tactics.captainId
                            val isPkTaker = player != null && player.id == tactics.penaltyTakerId
                            val isFkTaker = player != null && player.id == tactics.freeKickTakerId
                            val isCkTaker = player != null && player.id == tactics.cornerTakerId
                            val isUnavailable = player != null && (player.injuryWeeksLeft > 0 || player.suspensionMatches > 0)
                            val outOfPos = player != null && player.position != pos && player.secondaryPosition != pos
                            val isSwapSelected = swapFirstSlot == idx
                            val ringColor = when {
                                isSwapSelected -> SkyCyan
                                isUnavailable -> CrimsonRed
                                isCaptain -> ChampionshipGold
                                outOfPos -> Color(0xFFF97316)
                                else -> osmPositionLineColor(pos)
                            }
                            // Authentic eFootball/PES mini player card on the vertical pitch (GK bottom -> ST top)
                            val arrowChar = when {
                                isUnavailable || (player?.fitness ?: 80) < 55 -> "↓"
                                (player?.morale ?: 75) >= 85 -> "↑"
                                (player?.morale ?: 75) >= 72 -> "↗"
                                (player?.morale ?: 75) >= 58 -> "→"
                                else -> "↘"
                            }
                            val arrowColor = when (arrowChar) {
                                "↑" -> SkyCyan
                                "↗" -> EmeraldFloodlight
                                "→" -> ChampionshipGold
                                "↘" -> Color(0xFFF97316)
                                else -> CrimsonRed
                            }
                            Box(
                                modifier = Modifier
                                    .offset(x = (boxW * nx) - cardHalfWidth, y = (boxH * ny) - 28.dp)
                                    .width(cardWidth)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSwapSelected) SkyDim else Color(0xF0070B12))
                                    .border(if (isSwapSelected) 2.2.dp else if (isCaptain) 1.6.dp else 1.2.dp, ringColor, RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (quickSwapMode) {
                                            val first = swapFirstSlot
                                            if (first == null) {
                                                swapFirstSlot = idx
                                            } else if (first == idx) {
                                            swapFirstSlot = null
                                        } else {
                                            val list = tactics.starterIds.toMutableList()
                                            if (first < list.size && idx < list.size) {
                                                val tmp = list[first]
                                                list[first] = list[idx]
                                                list[idx] = tmp
                                                vm.updateTactics(tactics.copy(starterIds = list))
                                            }
                                            swapFirstSlot = null
                                        }
                                    } else {
                                        selectedSlot = idx
                                    }
                                }
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                // PES top rating & position ribbon
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ringColor.copy(alpha = 0.92f))
                                        .padding(horizontal = 3.dp, vertical = 1.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(pos.code, fontSize = 7.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                                    Text(
                                        "${player?.overall ?: 60}",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.Black,
                                        fontFamily = JetBrainsMonoFontFamily
                                    )
                                }
                                // Avatar + Specialist badges (C/P/F/K) + PES Form Arrow
                                Box(modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 1.dp), contentAlignment = Alignment.Center) {
                                    if (player != null) {
                                        PlayerAvatarPortrait(
                                            player = player,
                                            primaryClubHex = activeClub?.primaryColorHex ?: 0xFF00D26A,
                                            secondaryClubHex = activeClub?.secondaryColorHex ?: 0xFFF5B82E,
                                            size = 26.dp
                                        )
                                    } else {
                                        Text(pos.code, style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                    }
                                    if (isCaptain || isPkTaker || isFkTaker || isCkTaker) {
                                        val (roleChar, roleBg) = when {
                                            isCaptain -> "C" to ChampionshipGold
                                            isPkTaker -> "P" to EmeraldFloodlight
                                            isFkTaker -> "F" to SkyCyan
                                            else -> "K" to Color(0xFFFDBA74)
                                        }
                                        Surface(
                                            color = roleBg,
                                            shape = CircleShape,
                                            modifier = Modifier.align(Alignment.TopStart).padding(start = 2.dp).size(11.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(roleChar, fontSize = 6.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
                                            }
                                        }
                                    }
                                    Text(
                                        arrowChar,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = arrowColor,
                                        modifier = Modifier.align(Alignment.TopEnd).padding(end = 2.dp)
                                    )
                                }
                                // Surname + slim bottom stamina bar
                                Text(
                                    text = player?.name?.substringAfterLast(" ")?.take(8) ?: "",
                                    color = if (isUnavailable) CrimsonRed else if (outOfPos) Color(0xFFFDBA74) else Color.White,
                                    fontSize = 7.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                                if (player != null) {
                                    val fitRatio = (player.fitness / 100f).coerceIn(0f, 1f)
                                    Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(Color.White.copy(alpha = 0.16f))) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(fitRatio)
                                                .background(
                                                    when {
                                                        isUnavailable || player.fitness < 55 -> CrimsonRed
                                                        player.fitness < 75 -> ChampionshipGold
                                                        else -> EmeraldFloodlight
                                                    }
                                                )
                                        )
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
        fun BenchStrip() {
            val benchPlayers = tactics.benchIds.mapNotNull { playerMap[it] }
            if (benchPlayers.isNotEmpty()) {
                Surface(
                    color = PitchCard,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            L10n.text(lang, "الدكة:", "BENCH:"),
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampionshipGold,
                            fontWeight = FontWeight.Bold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                            items(benchPlayers, key = { "bench_${it.id}" }) { bp ->
                                val bpColor = osmPositionLineColor(bp.position)
                                val unavailable = bp.injuryWeeksLeft > 0 || bp.suspensionMatches > 0
                                Surface(
                                    color = PitchObsidian,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (unavailable) CrimsonRed else bpColor.copy(alpha = 0.4f)),
                                    modifier = Modifier.clickable {
                                        val first = swapFirstSlot
                                        if (quickSwapMode && first != null && first < tactics.starterIds.size) {
                                            val newStarters = tactics.starterIds.toMutableList()
                                            val newBench = tactics.benchIds.toMutableList()
                                            val outgoingId = newStarters[first]
                                            newStarters[first] = bp.id
                                            val bIdx = newBench.indexOf(bp.id)
                                            if (bIdx >= 0) newBench[bIdx] = outgoingId
                                            vm.updateTactics(tactics.copy(starterIds = newStarters, benchIds = newBench))
                                            swapFirstSlot = null
                                        } else {
                                            selectedBenchPlayer = bp
                                        }
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(if (unavailable) CrimsonRed else if (bp.fitness < 65) ChampionshipGold else EmeraldFloodlight))
                                        Text(bp.position.code, style = MaterialTheme.typography.labelSmall, color = bpColor, fontWeight = FontWeight.Bold)
                                        Text(bp.name.substringAfterLast(" "), style = MaterialTheme.typography.labelSmall, color = ChalkWhite, maxLines = 1)
                                        Text("${bp.overall}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = ChampionshipGold, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        @Composable
        fun TacticsTabHeader() {
            TabRow(selectedTabIndex = pesRightTab, containerColor = PitchCard, contentColor = EmeraldFloodlight, modifier = Modifier.clip(RoundedCornerShape(14.dp))) {
                Tab(selected = pesRightTab == 0, onClick = { pesRightTab = 0 }, text = { Text(L10n.text(lang, "الخطة", "Playstyle"), maxLines = 1, style = MaterialTheme.typography.labelMedium) })
                Tab(selected = pesRightTab == 1, onClick = { pesRightTab = 1 }, text = { Text(L10n.text(lang, "التعليمات", "Lines"), maxLines = 1, style = MaterialTheme.typography.labelMedium) })
                Tab(selected = pesRightTab == 2, onClick = { pesRightTab = 2 }, text = { Text(L10n.text(lang, "الأدوار", "Roles"), maxLines = 1, style = MaterialTheme.typography.labelMedium) })
            }
        }

        // Right 46% on wide screens, stacked below on phone portrait
        @Composable
        fun TacticsPanelsBody(panelModifier: Modifier) {
            Column(modifier = panelModifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TacticsTabHeader()
            LazyColumn(modifier = if (isWide) Modifier.weight(1f).fillMaxWidth() else Modifier.fillMaxWidth().heightIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (pesRightTab == 0) {
                // Top Eleven-style Team Play Prep Bonuses
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(L10n.text(lang, "جاهزية اللعب الجماعي", "Team Playstyle Bonus"), style = MaterialTheme.typography.titleSmall, color = ChampionshipGold)
                                Surface(
                                    color = if (outOfPosCount == 0) EmeraldDim else Color(0xFF431407),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        if (outOfPosCount == 0) L10n.text(lang, "11/11 طبيعي", "11/11 Natural")
                                        else L10n.text(lang, "$outOfPosCount خارج مركزه", "$outOfPosCount Out of Pos"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (outOfPosCount == 0) EmeraldFloodlight else Color(0xFFFDBA74),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    Triple(L10n.text(lang, "هجوم", "ATT"), prepAtt, CrimsonRed),
                                    Triple(L10n.text(lang, "وسط", "MID"), prepMid, SkyCyan),
                                    Triple(L10n.text(lang, "دفاع", "DEF"), prepDef, EmeraldFloodlight),
                                    Triple(L10n.text(lang, "استحواذ", "POS"), prepPos, ChampionshipGold)
                                ).forEach { (lbl, pct, col) ->
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(lbl, style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                            Text("$pct%", style = MaterialTheme.typography.labelSmall, color = col, fontWeight = FontWeight.Bold)
                                        }
                                        LinearProgressIndicator(
                                            progress = { pct / 100f },
                                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                            color = col,
                                            trackColor = PitchObsidian
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // eFootball / PES Team Playstyles + Sliders
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, PitchBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(L10n.text(lang, "أسلوب اللعب (بيس)", "Team Playstyle"), style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OsmGamePlan.entries.forEach { gp ->
                                    val isSel = tactics.gamePlan == gp
                                    val pesName = when (gp) {
                                        OsmGamePlan.PASSING_GAME -> L10n.text(lang, "استحواذ (Possession Game)", "Possession Game")
                                        OsmGamePlan.COUNTER_ATTACK -> L10n.text(lang, "مرتدات سريعة (Quick Counter)", "Quick Counter")
                                        OsmGamePlan.WING_PLAY -> L10n.text(lang, "لعب على الأطراف (Out Wide)", "Out Wide")
                                        OsmGamePlan.LONG_BALL -> L10n.text(lang, "كرات طويلة (Long Ball)", "Long Ball")
                                        OsmGamePlan.SHOOT_ON_SIGHT -> L10n.text(lang, "تسديد من بعيد (Direct Shot)", "Shoot on Sight")
                                    }
                                    Surface(
                                        color = if (isSel) EmeraldDim else PitchObsidian,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, if (isSel) EmeraldFloodlight else PitchBorder),
                                        modifier = Modifier.fillMaxWidth().clickable {
                                            val updated = when (gp) {
                                                OsmGamePlan.WING_PLAY -> tactics.copy(gamePlan = gp, pressingPct = 72, stylePct = 74, tempoPct = 72, style = PlayingStyle.DIRECT, passing = PassingStyle.MIXED)
                                                OsmGamePlan.PASSING_GAME -> tactics.copy(gamePlan = gp, pressingPct = 62, stylePct = 58, tempoPct = 60, style = PlayingStyle.POSSESSION, passing = PassingStyle.SHORT)
                                                OsmGamePlan.SHOOT_ON_SIGHT -> tactics.copy(gamePlan = gp, pressingPct = 64, stylePct = 52, tempoPct = 66, style = PlayingStyle.BALANCED, passing = PassingStyle.MIXED)
                                                OsmGamePlan.COUNTER_ATTACK -> tactics.copy(gamePlan = gp, pressingPct = 42, stylePct = 32, tempoPct = 76, style = PlayingStyle.COUNTER, passing = PassingStyle.LONG)
                                                OsmGamePlan.LONG_BALL -> tactics.copy(gamePlan = gp, pressingPct = 50, stylePct = 48, tempoPct = 70, style = PlayingStyle.DIRECT, passing = PassingStyle.LONG)
                                            }
                                            vm.updateTactics(updated)
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(pesName, style = MaterialTheme.typography.labelLarge, color = if (isSel) EmeraldFloodlight else ChalkWhite, fontWeight = FontWeight.Bold)
                                            if (isSel) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldFloodlight, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = PitchBorder.copy(alpha = 0.6f))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(L10n.text(lang, "الضغط", "Pressing"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                Text("${tactics.pressingPct}% • ${staminaRiskLabel.first}", style = MaterialTheme.typography.labelSmall, color = staminaRiskLabel.second, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = tactics.pressingPct.toFloat(),
                                onValueChange = { v ->
                                    val iv = v.toInt().coerceIn(10, 100)
                                    val mapped = when {
                                        iv >= 80 -> PressingIntensity.GEGENPRESS
                                        iv >= 62 -> PressingIntensity.HIGH
                                        iv >= 40 -> PressingIntensity.MEDIUM
                                        else -> PressingIntensity.LOW
                                    }
                                    vm.updateTactics(tactics.copy(pressingPct = iv, pressing = mapped))
                                },
                                valueRange = 10f..100f
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(L10n.text(lang, "الأسلوب (دفاعي ← هجومي)", "Style (Def → Att)"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                Text("${tactics.stylePct}%", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = tactics.stylePct.toFloat(),
                                onValueChange = { v -> vm.updateTactics(tactics.copy(stylePct = v.toInt().coerceIn(10, 100))) },
                                valueRange = 10f..100f
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(L10n.text(lang, "الإيقاع (بطيء ← سريع)", "Tempo (Slow → Fast)"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                Text("${tactics.tempoPct}%", style = MaterialTheme.typography.labelSmall, color = SkyCyan, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = tactics.tempoPct.toFloat(),
                                onValueChange = { v ->
                                    val iv = v.toInt().coerceIn(10, 100)
                                    val mapped = when {
                                        iv >= 72 -> TempoSetting.FAST
                                        iv >= 42 -> TempoSetting.NORMAL
                                        else -> TempoSetting.SLOW
                                    }
                                    vm.updateTactics(tactics.copy(tempoPct = iv, tempo = mapped))
                                },
                                valueRange = 10f..100f
                            )
                        }
                    }
                }
            } else if (pesRightTab == 1) {
                // Individual Line Instructions + Tackling vs Ref + Switches + Save Preset
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = PitchCard), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, PitchBorder)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(L10n.text(lang, "تعليمات الخطوط", "Line Instructions"), style = MaterialTheme.typography.titleMedium, color = SkyCyan)
                            Text(L10n.text(lang, "المهاجمون", "Forwards"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(ForwardInstruction.entries) { fi ->
                                    FilterChip(selected = tactics.forwardInstruction == fi, onClick = { vm.updateTactics(tactics.copy(forwardInstruction = fi)) }, label = { Text(if (lang == AppLanguage.ARABIC) fi.labelAr else fi.labelEn) })
                                }
                            }
                            Text(L10n.text(lang, "لاعبو الوسط", "Midfielders"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(MidfieldInstruction.entries) { mi ->
                                    FilterChip(selected = tactics.midfieldInstruction == mi, onClick = { vm.updateTactics(tactics.copy(midfieldInstruction = mi)) }, label = { Text(if (lang == AppLanguage.ARABIC) mi.labelAr else mi.labelEn) })
                                }
                            }
                            Text(L10n.text(lang, "المدافعون", "Defenders"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(DefenseInstruction.entries) { di ->
                                    FilterChip(selected = tactics.defenseInstruction == di, onClick = { vm.updateTactics(tactics.copy(defenseInstruction = di)) }, label = { Text(if (lang == AppLanguage.ARABIC) di.labelAr else di.labelEn) })
                                }
                            }
                            HorizontalDivider(color = PitchBorder.copy(alpha = 0.6f))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(L10n.text(lang, "درجة التدخل", "Tackling"), style = MaterialTheme.typography.titleSmall, color = ChampionshipGold)
                                Surface(color = if (nextUserRefStrict >= 8) CrimsonDim else GoldContainer, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        L10n.text(lang, "حكم: $nextUserRefStrict/10", "Ref: $nextUserRefStrict/10"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (nextUserRefStrict >= 8) CrimsonRed else ChampionshipGold,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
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
                                        selected = tactics.tackling == tk,
                                        onClick = { vm.updateTactics(tactics.copy(tackling = tk)) },
                                        label = { Text(if (lang == AppLanguage.ARABIC) tk.labelAr else tk.labelEn, color = if (tactics.tackling == tk) riskCol else ChalkWhite) }
                                    )
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(L10n.text(lang, "مصيدة التسلل", "Offside Trap"))
                                Switch(checked = tactics.offsideTrap, onCheckedChange = { vm.updateTactics(tactics.copy(offsideTrap = it)) })
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(L10n.text(lang, "رقابة رجل لرجل", "Man Marking"))
                                Switch(checked = tactics.manMarking, onCheckedChange = { vm.updateTactics(tactics.copy(manMarking = it)) })
                            }
                            Button(onClick = { vm.saveTacticPreset("${tactics.formation.code} #${career.savedTactics.size + 1}") }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                Text(L10n.text(lang, "حفظ الخطة", "Save Preset"))
                            }
                            if (career.savedTactics.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(career.savedTactics) { preset ->
                                        FilterChip(selected = tactics.id == preset.id, onClick = { vm.updateTactics(preset) }, label = { Text(preset.name) })
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
            // Exact OSM/PES 4 In-Match Roles (Captain, Penalties, Free Kicks, Corners)
            item {
                val capCandidates = starters.sortedByDescending { it.mentality + (it.age / 2) }.take(5)
                val pkCandidates = starters.sortedByDescending { it.shooting }.take(5)
                val fkCandidates = starters.sortedByDescending { (it.shooting + it.passing) / 2 }.take(5)
                val ckCandidates = starters.sortedByDescending { it.passing }.take(5)
                Card(colors = CardDefaults.cardColors(containerColor = PitchCard), shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, PitchBorder)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(L10n.text(lang, "المتخصصون (4)", "Specialists (4)"), style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                        Text(L10n.text(lang, "القائد", "Captain"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(capCandidates) { p ->
                                FilterChip(
                                    selected = tactics.captainId == p.id,
                                    onClick = { vm.updateTactics(tactics.copy(captainId = p.id)) },
                                    label = { Text("C ${p.name.substringAfterLast(" ")} (${p.mentality})") }
                                )
                            }
                        }
                        Text(L10n.text(lang, "ركلات الجزاء", "Penalties"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(pkCandidates) { p ->
                                FilterChip(
                                    selected = tactics.penaltyTakerId == p.id,
                                    onClick = { vm.updateTactics(tactics.copy(penaltyTakerId = p.id)) },
                                    label = { Text("${p.name.substringAfterLast(" ")} (${p.shooting})") }
                                )
                            }
                        }
                        Text(L10n.text(lang, "الركلات الحرة", "Free Kicks"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(fkCandidates) { p ->
                                FilterChip(
                                    selected = tactics.freeKickTakerId == p.id,
                                    onClick = { vm.updateTactics(tactics.copy(freeKickTakerId = p.id)) },
                                    label = { Text("${p.name.substringAfterLast(" ")} (${(p.shooting + p.passing) / 2})") }
                                )
                            }
                        }
                        Text(L10n.text(lang, "الركنيات", "Corners"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ckCandidates) { p ->
                                FilterChip(
                                    selected = tactics.cornerTakerId == p.id,
                                    onClick = { vm.updateTactics(tactics.copy(cornerTakerId = p.id)) },
                                    label = { Text("${p.name.substringAfterLast(" ")} (${p.passing})") }
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("Near Post Crowd", "Far Post Target", "Short & Cross")) { r ->
                                FilterChip(selected = tactics.cornerAttackRoutine == r, onClick = { vm.updateTactics(tactics.copy(cornerAttackRoutine = r)) }, label = { Text(r) })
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
                Column(modifier = Modifier.weight(1.22f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PitchTopBar()
                    VerticalPitchBox(pitchModifier = Modifier.weight(1f).fillMaxWidth())
                    BenchStrip()
                }
                TacticsPanelsBody(panelModifier = Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PitchTopBar()
                VerticalPitchBox(pitchModifier = Modifier.fillMaxWidth())
                BenchStrip()
                TacticsPanelsBody(panelModifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun FirstTeamTab(lang: AppLanguage, career: CareerSaveState, vm: GameViewModel) {
    val activeClub = remember(career.clubs, career.activeClubId) { career.clubs.firstOrNull { it.id == career.activeClubId } }
    val baseSquad = remember(career.players, career.activeClubId) {
        career.players.filter { it.clubId == career.activeClubId && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
    }
    var posFilter by remember { mutableStateOf("ALL") }
    var sortBy by remember { mutableStateOf("OVR") }
    var squadQuery by remember { mutableStateOf("") }
    var inspectPlayer by remember { mutableStateOf<Player?>(null) }

    val starterSet = remember(career.tactics.starterIds) { career.tactics.starterIds.toSet() }
    val speechDoneThisWeek = career.news.any { it.id == "speech_s${career.seasonNumber}_w${career.currentWeek}" }
    val physioDoneThisWeek = career.news.any { it.id == "physio_s${career.seasonNumber}_w${career.currentWeek}" }
    val medicalWard = remember(baseSquad) {
        baseSquad.filter { it.injuryWeeksLeft > 0 || it.suspensionMatches > 0 }
    }

    val filteredSquad = remember(baseSquad, posFilter, sortBy, squadQuery) {
        val byQuery = if (squadQuery.isBlank()) baseSquad else {
            baseSquad.filter {
                it.name.contains(squadQuery, ignoreCase = true) ||
                    it.position.code.contains(squadQuery, ignoreCase = true) ||
                    it.nationality.contains(squadQuery, ignoreCase = true)
            }
        }
        val byPos = when (posFilter) {
            "GK" -> byQuery.filter { it.position == Position.GK }
            "DEF" -> byQuery.filter { it.position.line == 1 }
            "MID" -> byQuery.filter { it.position.line == 2 }
            "FWD" -> byQuery.filter { it.position.line == 3 }
            "INJ" -> byQuery.filter { it.injuryWeeksLeft > 0 || it.suspensionMatches > 0 }
            "EXP" -> byQuery.filter { it.contractYearsLeft <= 1 }
            else -> byQuery
        }
        when (sortBy) {
            "GOALS" -> byPos.sortedByDescending { it.seasonGoals * 10 + it.seasonAssists }
            "FIT" -> byPos.sortedByDescending { it.fitness }
            "MORALE" -> byPos.sortedByDescending { it.morale }
            else -> byPos.sortedByDescending { it.overall }
        }
    }

    if (inspectPlayer != null) {
        PlayerProfileDialog(
            lang = lang,
            player = inspectPlayer!!,
            career = career,
            vm = vm,
            onDismiss = { inspectPlayer = null }
        )
    }

    val avgOvr = if (baseSquad.isNotEmpty()) baseSquad.map { it.overall }.average().toInt() else 0
    val avgAge = if (baseSquad.isNotEmpty()) String.format("%.1f", baseSquad.map { it.age }.average()) else "0"
    val totalWage = baseSquad.sumOf { it.weeklyWage }
    val avgFit = if (baseSquad.isNotEmpty()) baseSquad.map { it.fitness }.average().toInt() else 0
    val avgMorale = if (baseSquad.isNotEmpty()) baseSquad.map { it.morale }.average().toInt() else 0
    val avgChem = if (baseSquad.isNotEmpty()) baseSquad.map { it.chemistry }.average().toInt() else 0
    val captainPlayer = remember(baseSquad, career.tactics.captainId) {
        baseSquad.firstOrNull { it.id == career.tactics.captainId }
            ?: baseSquad.maxByOrNull { it.mentality + it.age / 2 }
    }

    var showSpeechDialog by remember { mutableStateOf(false) }

    if (showSpeechDialog) {
        AlertDialog(
            onDismissRequest = { showSpeechDialog = false },
            containerColor = PitchCardElevated,
            confirmButton = { TextButton(onClick = { showSpeechDialog = false }) { Text(L10n.text(lang, "إغلاق", "Close")) } },
            title = {
                Text(
                    L10n.text(lang, "خطاب غرفة الملابس", "Dressing Room Talk"),
                    color = ChampionshipGold,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        L10n.text(
                            lang,
                            "القائد: ${captainPlayer?.name?.substringAfterLast(" ") ?: "-"} • المعنويات: $avgMorale% • الانسجام: $avgChem%",
                            "Leader: ${captainPlayer?.name?.substringAfterLast(" ") ?: "-"} • Morale: $avgMorale% • Chem: $avgChem%"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                    if (speechDoneThisWeek) {
                        Text(L10n.text(lang, "تم إلقاء خطاب هذا الأسبوع بالفعل ✓", "Weekly team talk already delivered ✓"), color = EmeraldFloodlight, style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { vm.giveTeamDressingSpeech("FIRE_UP"); showSpeechDialog = false },
                        enabled = !speechDoneThisWeek,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text(L10n.text(lang, "إشعال الحماس (+معنويات)", "Fire Up (+Morale)")) }
                    OutlinedButton(
                        onClick = { vm.giveTeamDressingSpeech("UNITE"); showSpeechDialog = false },
                        enabled = !speechDoneThisWeek,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text(L10n.text(lang, "توحيد الفريق (+انسجام)", "Unite Squad (+Chem)")) }
                    OutlinedButton(
                        onClick = { vm.giveTeamDressingSpeech("REST"); showSpeechDialog = false },
                        enabled = !speechDoneThisWeek,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text(L10n.text(lang, "راحة واستشفاء (+لياقة)", "Recovery (+Fitness)")) }
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Single sleek 5-metric telemetry strip (OVR | AGE | FIT | MOR | CHEM)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
            MetricPill("OVR", "$avgOvr", ChampionshipGold, Modifier.weight(1f))
            MetricPill(L10n.text(lang, "عمر", "AGE"), "${avgAge}", SkyCyan, Modifier.weight(1f))
            MetricPill(L10n.text(lang, "لياقة", "FIT"), "$avgFit%", if (avgFit >= 80) EmeraldFloodlight else ChampionshipGold, Modifier.weight(1f))
            MetricPill(L10n.text(lang, "حماس", "MOR"), "$avgMorale%", if (avgMorale < 60) CrimsonRed else EmeraldFloodlight, Modifier.weight(1f))
            MetricPill(L10n.text(lang, "انسجام", "CHM"), "$avgChem%", SkyCyan, Modifier.weight(1f))
        }

        // Quick One-Tap Bar (Best XI | Freshest XI | Dressing Room Speech)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            FilledTonalButton(
                onClick = { vm.autoPickBestXi(prioritizeFitness = false) },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = GoldContainer.copy(alpha = 0.8f),
                    contentColor = ChampionshipGold
                ),
                contentPadding = PaddingValues(horizontal = 8.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(L10n.text(lang, "أفضل 11", "Best XI"), maxLines = 1, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            FilledTonalButton(
                onClick = { vm.autoPickBestXi(prioritizeFitness = true) },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = EmeraldDim.copy(alpha = 0.85f),
                    contentColor = EmeraldFloodlight
                ),
                contentPadding = PaddingValues(horizontal = 8.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(L10n.text(lang, "الأجهز", "Fresh XI"), maxLines = 1, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            FilledTonalButton(
                onClick = { showSpeechDialog = true },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (speechDoneThisWeek) PitchCard else if (avgMorale < 60) CrimsonDim else SkyDim.copy(alpha = 0.7f),
                    contentColor = if (speechDoneThisWeek) MutedSlate else if (avgMorale < 60) CrimsonRed else SkyCyan
                ),
                contentPadding = PaddingValues(horizontal = 8.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(0.95f).height(48.dp)
            ) {
                Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    if (speechDoneThisWeek) L10n.text(lang, "تم ✓", "Done") else L10n.text(lang, "خطاب", "Talk"),
                    maxLines = 1,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Medical & Suspension Ward Alert Banner
        if (medicalWard.isNotEmpty()) {
            Surface(
                color = CrimsonDim.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.LocalHospital, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            L10n.text(lang, "العيادة والإيقافات (${medicalWard.size})", "Medical & Bans (${medicalWard.size})"),
                            style = MaterialTheme.typography.labelLarge,
                            color = ChalkWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            medicalWard.take(3).joinToString(" • ") {
                                val tag = if (it.injuryWeeksLeft > 0) "${it.injuryWeeksLeft}w" else "${it.suspensionMatches}m"
                                "${it.name.substringAfterLast(" ")} ($tag)"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = CrimsonRed,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    FilledTonalButton(
                        onClick = { vm.runPhysioRecovery() },
                        enabled = !physioDoneThisWeek,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = EmeraldDim,
                            contentColor = EmeraldFloodlight
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            if (physioDoneThisWeek) L10n.text(lang, "تم ✓", "Done ✓")
                            else L10n.text(lang, "استشفاء", "Physio"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Compact Squad Search Field
        OutlinedTextField(
            value = squadQuery,
            onValueChange = { squadQuery = it },
            placeholder = { Text(L10n.text(lang, "ابحث عن لاعب بالاسم أو المركز...", "Search player by name or pos..."), maxLines = 1) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MutedSlate, modifier = Modifier.size(18.dp)) },
            trailingIcon = {
                if (squadQuery.isNotEmpty()) {
                    IconButton(onClick = { squadQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = MutedSlate, modifier = Modifier.size(18.dp))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("squad_search_input")
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf(
                "ALL" to L10n.text(lang, "الكل", "All"),
                "GK" to "GK",
                "DEF" to L10n.text(lang, "دفاع", "DEF"),
                "MID" to L10n.text(lang, "وسط", "MID"),
                "FWD" to L10n.text(lang, "هجوم", "FWD"),
                "INJ" to L10n.text(lang, "غيابات (${medicalWard.size})", "Out (${medicalWard.size})"),
                "EXP" to L10n.text(lang, "عقود تنتهي", "Expiring")
            ).forEach { (key, lbl) ->
                item { FilterChip(selected = posFilter == key, onClick = { posFilter = key }, label = { Text(lbl) }) }
            }
            item { Spacer(Modifier.width(8.dp)) }
            listOf(
                "OVR" to L10n.text(lang, "التقييم", "OVR ↓"),
                "GOALS" to L10n.text(lang, "الأهداف", "Goals ↓"),
                "FIT" to L10n.text(lang, "اللياقة", "Fit ↓"),
                "MORALE" to L10n.text(lang, "المعنويات", "Morale ↓")
            ).forEach { (key, lbl) ->
                item { FilterChip(selected = sortBy == key, onClick = { sortBy = key }, label = { Text(lbl) }) }
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filteredSquad, key = { it.id }) { p ->
                val isStarter = p.id in starterSet
                val isCaptain = p.id == career.tactics.captainId
                val moraleColor = when {
                    p.morale >= 75 -> EmeraldFloodlight
                    p.morale >= 55 -> ChampionshipGold
                    else -> CrimsonRed
                }
                val fitColor = when {
                    p.injuryWeeksLeft > 0 || p.suspensionMatches > 0 || p.fitness < 58 -> CrimsonRed
                    p.fitness < 76 -> ChampionshipGold
                    else -> EmeraldFloodlight
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (isStarter) PitchCardElevated else PitchCard),
                    border = if (isStarter) BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.42f)) else BorderStroke(0.8.dp, Color.White.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().clickable { inspectPlayer = p }
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        PlayerAvatarPortrait(
                            player = p,
                            primaryClubHex = activeClub?.primaryColorHex ?: 0xFF00D26A,
                            secondaryClubHex = activeClub?.secondaryColorHex ?: 0xFFF5B82E,
                            size = 44.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        PlayerRatingBadge(p)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(
                                    "${p.name} ${nationalityFlagCode(p.nationality)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ChalkWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isCaptain) {
                                    Surface(color = ChampionshipGold, shape = RoundedCornerShape(4.dp)) {
                                        Text("C", style = MaterialTheme.typography.labelSmall, color = Color.Black, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                    }
                                }
                                Surface(
                                    color = if (isStarter) EmeraldDim else PitchObsidian,
                                    shape = RoundedCornerShape(5.dp)
                                ) {
                                    Text(
                                        if (isStarter) "XI" else "SUB",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isStarter) EmeraldFloodlight else MutedSlate,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                "${p.age}y • ${CareerEngine.formatMoney(p.marketValue)} • ${p.seasonGoals}G ${p.seasonAssists}A • ★${String.format("%.1f", p.averageMatchRating)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                LinearProgressIndicator(
                                    progress = { (p.fitness / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier.width(46.dp).height(4.dp).clip(RoundedCornerShape(2.dp)),
                                    color = fitColor,
                                    trackColor = Color.White.copy(alpha = 0.08f)
                                )
                                Text(
                                    when {
                                        p.suspensionMatches > 0 -> L10n.text(lang, "موقوف ${p.suspensionMatches} م", "Banned (${p.suspensionMatches}m)")
                                        p.injuryWeeksLeft > 0 -> L10n.text(lang, "مصاب ${p.injuryWeeksLeft} أ", "Inj (${p.injuryWeeksLeft}w)")
                                        else -> "${p.fitness}% • M:${p.morale}%"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = if (p.suspensionMatches > 0 || p.injuryWeeksLeft > 0 || p.fitness < 58) CrimsonRed else moraleColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        OsmStatTriad(p)
                        Spacer(Modifier.width(8.dp))
                        Text("#${p.jerseyNumber}", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                    }
                }
            }
        }
    }
}

@Composable
private fun YouthAcademyTab(lang: AppLanguage, career: CareerSaveState, vm: GameViewModel, onNavigateToMatch: () -> Unit) {
    val activeClub = remember(career.clubs, career.activeClubId) { career.clubs.firstOrNull { it.id == career.activeClubId } }
    val youth = remember(career.players, career.activeClubId) {
        career.players.filter { it.clubId == career.activeClubId && it.youthTier != YouthTier.FIRST_TEAM && !it.isRetired }
    }
    val veterans = remember(career.players, career.activeClubId) {
        career.players.filter { it.clubId == career.activeClubId && it.youthTier == YouthTier.FIRST_TEAM && it.age >= 27 }.take(4)
    }
    var inspectYouth by remember { mutableStateOf<Player?>(null) }

    if (inspectYouth != null) {
        PlayerProfileDialog(
            lang = lang,
            player = inspectYouth!!,
            career = career,
            vm = vm,
            onDismiss = { inspectYouth = null }
        )
    }

    AdaptiveTwoPane(
        firstLabel = L10n.text(lang, "الأكاديمية", "Academy"),
        secondLabel = L10n.text(lang, "الناشئون (${youth.size})", "Prospects (${youth.size})"),
        firstContent = { firstMod ->
            Column(modifier = firstMod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CinematicHeroBanner(
                    drawableRes = R.drawable.img_youth_academy_1797296946926,
                    contentDescription = "Youth Academy",
                    accentColor = EmeraldFloodlight,
                    height = 172.dp,
                    cornerRadius = 18.dp,
                    scrimTopAlpha = 0.22f,
                    scrimBottomAlpha = 0.88f,
                    enableLightSweep = true
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            L10n.text(lang, "أكاديمية الناشئين", "Youth Academy"),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            L10n.text(lang, "مصنع نجوم المستقبل • ${youth.size} موهبة", "Future Stars Factory • ${youth.size} Prospects"),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = EmeraldFloodlight,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Button(
                    onClick = { vm.startCupMatch("YOUTH_CUP"); onNavigateToMatch() },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(L10n.text(lang, "مباراة دوري الشباب", "Youth Cup Match"))
                }
            }
        },
        secondContent = { secondMod ->
        LazyColumn(modifier = secondMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(youth, key = { it.id }) { p ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCard),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.clickable { inspectYouth = p }
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PlayerAvatarPortrait(
                                player = p,
                                primaryClubHex = activeClub?.primaryColorHex ?: 0xFF00D26A,
                                secondaryClubHex = activeClub?.secondaryColorHex ?: 0xFFF5B82E,
                                size = 40.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            PlayerRatingBadge(p)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (p.isWonderkid) "${p.name} ★" else p.name, style = MaterialTheme.typography.titleMedium, color = ChalkWhite)
                                Text("${p.youthTier.name} • ${p.age}y • ${p.overall}→${p.potential}", style = MaterialTheme.typography.bodySmall, color = EmeraldFloodlight)
                            }
                            Button(onClick = { vm.promoteYouth(p.id) }) { Text(L10n.text(lang, "تصعيد", "Promote")) }
                        }
                        val potProgress = (p.overall.toFloat() / p.potential.coerceAtLeast(1).toFloat()).coerceIn(0.25f, 1f)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(L10n.text(lang, "مسار التطور", "Growth"), style = MaterialTheme.typography.labelSmall, color = SkyCyan)
                            LinearProgressIndicator(
                                progress = { potProgress },
                                modifier = Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(3.dp)),
                                color = if (p.isWonderkid) ChampionshipGold else EmeraldFloodlight,
                                trackColor = PitchBorder
                            )
                            Text("${p.overall}/${p.potential}", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                        }
                        if (veterans.isNotEmpty() && p.mentoringByPlayerId == null) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(veterans) { vet ->
                                    OutlinedButton(onClick = { vm.assignMentor(p.id, vet.id) }) {
                                        Text("Mentor: ${vet.name.substringAfterLast(" ")}")
                                    }
                                }
                            }
                        } else if (p.mentoringByPlayerId != null) {
                            val mentorName = veterans.firstOrNull { it.id == p.mentoringByPlayerId }?.name
                                ?: career.players.firstOrNull { it.id == p.mentoringByPlayerId }?.name
                                ?: "Senior Pro"
                            Text("${L10n.text(lang, "بإشراف:", "Mentor:")} $mentorName", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                        }
                    }
                }
            }
        }
        }
    )
}

@Composable
private fun TrainingAndStaffTab(lang: AppLanguage, career: CareerSaveState, vm: GameViewModel) {
    var intensity by remember { mutableIntStateOf(career.weeklyTraining.intensity) }
    val campDone = career.weeklyTraining.closedCampActive ||
        career.news.any { it.id == "camp_s${career.seasonNumber}_w${career.currentWeek}" }
    val secretDone = career.news.any { it.id == "secret_s${career.seasonNumber}_w${career.currentWeek}" }
    val physioDone = career.news.any { it.id == "physio_s${career.seasonNumber}_w${career.currentWeek}" }
    AdaptiveTwoPane(
        firstLabel = L10n.text(lang, "التدريب", "Training"),
        secondLabel = L10n.text(lang, "الطاقم (${career.staff.size})", "Staff (${career.staff.size})"),
        firstContent = { firstMod ->
        LazyColumn(modifier = firstMod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = PitchCard), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(L10n.text(lang, "التدريب", "Training"), style = MaterialTheme.typography.titleLarge)
                            Text(career.weeklyTraining.focus, style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1 to L10n.text(lang, "خفيف", "Light"), 2 to L10n.text(lang, "متوازن", "Normal"), 3 to L10n.text(lang, "قوي", "Intense")).forEach { (lvl, lbl) ->
                                FilterChip(selected = intensity == lvl, onClick = { intensity = lvl }, label = { Text(lbl) })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = { vm.setWeeklyTraining("ATTACK", intensity) }, modifier = Modifier.weight(1f)) { Text(L10n.text(lang, "هجوم", "Attack"), maxLines = 1) }
                            Button(onClick = { vm.setWeeklyTraining("DEFENSE", intensity) }, modifier = Modifier.weight(1f)) { Text(L10n.text(lang, "دفاع", "Defense"), maxLines = 1) }
                            Button(onClick = { vm.setWeeklyTraining("FITNESS", intensity) }, modifier = Modifier.weight(1f)) { Text(L10n.text(lang, "لياقة", "Fitness"), maxLines = 1) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { vm.setWeeklyTraining("SET_PIECES", intensity) }, modifier = Modifier.weight(1f)) { Text(L10n.text(lang, "كرات ثابتة", "Set Pieces"), maxLines = 1) }
                            OutlinedButton(onClick = { vm.setWeeklyTraining("RECOVERY", 1) }, modifier = Modifier.weight(1f)) { Text(L10n.text(lang, "استشفاء", "Recovery"), maxLines = 1) }
                        }
                        Button(
                            onClick = { vm.runClosedTrainingCamp() },
                            enabled = !campDone,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(
                                if (campDone) L10n.text(lang, "تم المعسكر", "Camp Done")
                                else L10n.text(lang, "معسكر مغلق ($45K)", "Training Camp ($45K)")
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { vm.runSecretTraining() },
                                enabled = !secretDone,
                                border = BorderStroke(1.dp, if (secretDone) PitchBorder else ChampionshipGold.copy(alpha = 0.7f)),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("secret_training_btn")
                            ) {
                                Text(
                                    if (secretDone) L10n.text(lang, "تم السري", "Secret ✓")
                                    else L10n.text(lang, "تدريب سري ($25K)", "Secret ($25K)"),
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (secretDone) MutedSlate else ChampionshipGold
                                )
                            }
                            OutlinedButton(
                                onClick = { vm.runPhysioRecovery() },
                                enabled = !physioDone,
                                border = BorderStroke(1.dp, if (physioDone) PitchBorder else EmeraldFloodlight.copy(alpha = 0.7f)),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("physio_recovery_btn")
                            ) {
                                Text(
                                    if (physioDone) L10n.text(lang, "تم الاستشفاء", "Physio ✓")
                                    else L10n.text(lang, "استشفاء فوري ($18K)", "Physio +22% ($18K)"),
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (physioDone) MutedSlate else EmeraldFloodlight
                                )
                            }
                        }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = PitchCardElevated), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(L10n.text(lang, "الكشافون", "Scouts"), style = MaterialTheme.typography.titleMedium, color = SkyCyan)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(Continent.entries) { cont ->
                                OutlinedButton(onClick = { vm.sendScout(cont, "WONDERKID") }) {
                                    Text(if (lang == AppLanguage.ARABIC) cont.labelAr else cont.labelEn)
                                }
                            }
                        }
                        if (career.scouts.isNotEmpty()) {
                            career.scouts.forEach { sc ->
                                Text("• ${sc.name} (${sc.continent.labelEn}) • Judge ${sc.judgingPotential}", style = MaterialTheme.typography.labelSmall, color = EmeraldFloodlight)
                            }
                        }
                    }
                }
            }
        }
        },
        secondContent = { secondMod ->
        var selectedStaffRole by remember { mutableStateOf(StaffRole.ASSISTANT) }
        val staffCandidates = remember(selectedStaffRole) {
            when (selectedStaffRole) {
                StaffRole.ASSISTANT -> listOf(
                    Triple("Carlos Queiroz", 89, 14_500L),
                    Triple("Tarek El-Ashry", 79, 5_200L),
                    Triple("Marco Rossi", 74, 2_800L)
                )
                StaffRole.GK_COACH -> listOf(
                    Triple("Claudio Taffarel", 90, 12_000L),
                    Triple("Essam El-Hadary", 82, 5_800L),
                    Triple("Tomasz Kuszczak", 74, 2_600L)
                )
                StaffRole.FITNESS_COACH -> listOf(
                    Triple("Antonio Pintus", 92, 16_000L),
                    Triple("Dr. Karim Samir", 80, 4_800L),
                    Triple("Luca Bianchi", 75, 2_900L)
                )
                StaffRole.SET_PIECE_COACH -> listOf(
                    Triple("Nicolas Jover", 91, 13_500L),
                    Triple("Wael Gomaa", 79, 4_500L),
                    Triple("Daniel Martin", 73, 2_400L)
                )
                StaffRole.DOCTOR -> listOf(
                    Triple("Dr. Hans Müller", 90, 13_000L),
                    Triple("Dr. Ahmed Abo Abla", 83, 6_200L),
                    Triple("Dr. Diego Vega", 75, 2_900L)
                )
                StaffRole.NUTRITIONIST -> listOf(
                    Triple("Mona El-Shazly", 84, 5_400L),
                    Triple("Elena Conti", 89, 10_500L),
                    Triple("Samir Mansour", 74, 2_300L)
                )
                StaffRole.PSYCHOLOGIST -> listOf(
                    Triple("Dr. Bill Beswick", 88, 9_800L),
                    Triple("Dr. Omar Farouk", 80, 4_600L),
                    Triple("Sofia Lind", 74, 2_500L)
                )
                StaffRole.PERFORMANCE_ANALYST -> listOf(
                    Triple("Carles Planchart", 90, 12_500L),
                    Triple("Youssef Nabil", 81, 5_100L),
                    Triple("Kevin O'Brien", 75, 2_700L)
                )
            }
        }
        LazyColumn(modifier = secondMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text(
                    L10n.text(lang, "سوق الطاقم الفني (${career.staff.size}/8)", "Staff Market (${career.staff.size}/8)"),
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampionshipGold,
                    fontWeight = FontWeight.Bold
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(StaffRole.entries) { role ->
                        FilterChip(
                            selected = selectedStaffRole == role,
                            onClick = { selectedStaffRole = role },
                            label = { Text(if (lang == AppLanguage.ARABIC) role.labelAr else role.labelEn, maxLines = 1) }
                        )
                    }
                }
            }
            items(staffCandidates) { (cName, cRating, cWage) ->
                val isCurrent = career.staff.any { it.role == selectedStaffRole && it.name == cName }
                val tierColor = when {
                    cRating >= 86 -> ChampionshipGold
                    cRating >= 79 -> SkyCyan
                    else -> Color(0xFFCD7F32)
                }
                Surface(
                    color = if (isCurrent) EmeraldDim.copy(alpha = 0.7f) else PitchCardElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isCurrent) EmeraldFloodlight else tierColor.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = tierColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, tierColor.copy(alpha = 0.55f))
                        ) {
                            Text(
                                "$cRating",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = tierColor,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cName, style = MaterialTheme.typography.titleSmall, color = ChalkWhite, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${if (lang == AppLanguage.ARABIC) selectedStaffRole.labelAr else selectedStaffRole.labelEn} • ${CareerEngine.formatMoney(cWage)}/w",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MutedSlate
                            )
                        }
                        Button(
                            onClick = { vm.hireStaff(cName, selectedStaffRole, cRating, cWage) },
                            enabled = !isCurrent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(if (isCurrent) L10n.text(lang, "معين", "Active") else L10n.text(lang, "تعاقد", "Hire"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            if (career.staff.isNotEmpty()) {
                item {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        L10n.text(lang, "طاقمك الحالي", "Current Backroom Staff"),
                        style = MaterialTheme.typography.titleSmall,
                        color = EmeraldFloodlight,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(career.staff, key = { it.id }) { st ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.06f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = ChampionshipGold)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(st.name, style = MaterialTheme.typography.titleSmall, color = ChalkWhite, fontWeight = FontWeight.Bold)
                                Text(
                                    "${if (lang == AppLanguage.ARABIC) st.role.labelAr else st.role.labelEn} • ${st.rating}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MutedSlate
                                )
                            }
                            Text(
                                "${CareerEngine.formatMoney(st.weeklyWage)}/w",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = EmeraldFloodlight
                            )
                            IconButton(onClick = { vm.fireStaff(st.role) }) {
                                Icon(Icons.Default.Close, contentDescription = "Release staff", tint = CrimsonRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
        }
    )
}
