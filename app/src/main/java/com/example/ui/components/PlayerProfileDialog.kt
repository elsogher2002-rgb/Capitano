package com.example.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.*
import com.example.engine.CareerEngine
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel

@Composable
fun PlayerProfileDialog(
    lang: AppLanguage,
    player: Player,
    career: CareerSaveState,
    vm: GameViewModel,
    onOpenTransferNegotiation: ((Player) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val livePlayer = career.players.firstOrNull { it.id == player.id } ?: player
    val ownerClub = career.clubs.firstOrNull { it.id == livePlayer.clubId }
    val ownerLeague = ownerClub?.let { c -> career.leagues.firstOrNull { it.id == c.leagueId } }
    val isOwnPlayer = livePlayer.clubId == career.activeClubId
    val inShortlist = livePlayer.id in career.shortlistPlayerIds

    val kitPrimary = ownerClub?.primaryColorHex ?: when (livePlayer.clubId) {
        "FREE_AGENT" -> 0xFF334155
        "LEGENDS_POOL" -> 0xFFB45309
        else -> 0xFF1E293B
    }
    val kitSecondary = ownerClub?.secondaryColorHex ?: 0xFFF5B82E

    val clubLabel = when (livePlayer.clubId) {
        "FREE_AGENT" -> L10n.text(lang, "لاعب حر بدون نادٍ", "Free Agent")
        "LEGENDS_POOL" -> L10n.text(lang, "أساطير العالم", "World Legends")
        else -> if (lang == AppLanguage.ARABIC) ownerClub?.nameAr ?: "" else ownerClub?.nameEn ?: ""
    }

    var numberStr by remember(livePlayer.id) { mutableStateOf(livePlayer.jerseyNumber.toString()) }
    var renewWageStr by remember(livePlayer.id) {
        mutableStateOf(
            maxOf(livePlayer.weeklyWage + 500L, CareerEngine.calculateExpectedWeeklyWage(livePlayer.overall, livePlayer.age)).toString()
        )
    }
    var renewYears by remember(livePlayer.id) { mutableIntStateOf(3) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .fillMaxHeight(0.92f)
                .testTag("player_profile_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = PitchSurface,
            border = BorderStroke(1.5.dp, Color(livePlayer.cardTier.badgeHex).copy(alpha = 0.65f))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Header: Avatar Portrait, Identity, OVR/POT, Shortlist & Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PlayerAvatarPortrait(
                        player = livePlayer,
                        primaryClubHex = kitPrimary,
                        secondaryClubHex = kitSecondary,
                        size = 64.dp
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "${livePlayer.name} #${livePlayer.jerseyNumber}",
                                style = MaterialTheme.typography.titleLarge,
                                color = ChalkWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (livePlayer.isWonderkid) Text("🌟")
                            if (livePlayer.isLegendCard) Text("👑")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "${nationalityFlagCode(livePlayer.nationality)} • $clubLabel" +
                                    (ownerLeague?.let { " (${if (lang == AppLanguage.ARABIC) it.nameAr else it.nameEn})" } ?: ""),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = Color(livePlayer.cardTier.badgeHex).copy(alpha = 0.22f), shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    "${livePlayer.position.code}" + (livePlayer.secondaryPosition?.let { "/${it.code}" } ?: ""),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(livePlayer.cardTier.badgeHex),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                "${livePlayer.age}y • ${livePlayer.heightCm}cm • ${livePlayer.weightKg}kg • ${
                                    if (livePlayer.preferredFoot == "LEFT") L10n.text(lang, "يسار", "Left")
                                    else L10n.text(lang, "يمين", "Right")
                                }",
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyCyan
                            )
                        }
                    }
                    Surface(
                        color = PitchCardElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${livePlayer.overall}", style = MaterialTheme.typography.headlineSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                            Text("POT ${livePlayer.potential}", style = MaterialTheme.typography.labelSmall, color = EmeraldFloodlight)
                        }
                    }
                    if (!isOwnPlayer) {
                        IconButton(onClick = { vm.toggleShortlist(livePlayer.id) }) {
                            Icon(
                                if (inShortlist) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Shortlist",
                                tint = ChampionshipGold
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = ChalkWhite)
                    }
                }

                // Scrollable Two-Column Profile Body
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Left Column: Market Value, Contract, Status, Skills & Condition
                    Column(
                        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val trendSuffix = when {
                                livePlayer.marketTrend > 0 -> " 📈"
                                livePlayer.marketTrend < 0 -> " 📉"
                                else -> ""
                            }
                            MetricPill(
                                L10n.text(lang, "القيمة السوقية", "Market Value"),
                                (if (livePlayer.clubId == "FREE_AGENT") "$0" else CareerEngine.formatMoney(livePlayer.marketValue)) + trendSuffix,
                                EmeraldFloodlight,
                                Modifier.weight(1f)
                            )
                            MetricPill(
                                L10n.text(lang, "الراتب/أسبوع", "Wage/w"),
                                CareerEngine.formatMoney(livePlayer.weeklyWage),
                                ChampionshipGold,
                                Modifier.weight(1f)
                            )
                            MetricPill(
                                L10n.text(lang, "العقد", "Contract"),
                                if (livePlayer.clubId == "FREE_AGENT") L10n.text(lang, "حر", "Free")
                                else "${livePlayer.contractYearsLeft}y",
                                if (livePlayer.contractYearsLeft <= 1 && livePlayer.clubId != "FREE_AGENT") CrimsonRed else SkyCyan,
                                Modifier.weight(0.8f)
                            )
                        }

                        // Status & Happiness Banner
                        Surface(
                            color = PitchCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (livePlayer.injuryWeeksLeft > 0 || livePlayer.wantsTransfer) CrimsonRed.copy(alpha = 0.5f) else PitchBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (livePlayer.injuryWeeksLeft > 0) {
                                    Text(
                                        "🏥 ${if (lang == AppLanguage.ARABIC) livePlayer.injuryType.labelAr else livePlayer.injuryType.labelEn} (${livePlayer.injuryWeeksLeft}w)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CrimsonRed
                                    )
                                }
                                Text(
                                    "💬 ${if (lang == AppLanguage.ARABIC) livePlayer.happinessReasonAr else livePlayer.happinessReasonEn}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ChalkWhite
                                )
                                Text(
                                    "⚖️ ${L10n.text(lang, "الوكيل:", "Agent:")} ${livePlayer.agentName} (${if (lang == AppLanguage.ARABIC) livePlayer.agentType.labelAr else livePlayer.agentType.labelEn})" +
                                        if (livePlayer.releaseClause > 0) " • Clause ${CareerEngine.formatMoney(livePlayer.releaseClause)}" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate
                                )
                                Text(
                                    "🤝 ${L10n.text(lang, "غرفة الملابس والانسجام:", "Dressing Room:")} ${livePlayer.chemistry}% • 🏋️ ${if (lang == AppLanguage.ARABIC) livePlayer.trainingFocus.labelAr else livePlayer.trainingFocus.labelEn} • 🥗 ${if (lang == AppLanguage.ARABIC) livePlayer.dietPlan.labelAr else livePlayer.dietPlan.labelEn}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SkyCyan
                                )
                                if (livePlayer.traits.isNotEmpty()) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(livePlayer.traits) { tr ->
                                            Surface(color = PitchCardElevated, shape = RoundedCornerShape(6.dp)) {
                                                Text(
                                                    if (lang == AppLanguage.ARABIC) tr.labelAr else tr.labelEn,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ChampionshipGold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 6 Core Technical/Physical/Mental Attributes + Hexagon Radar
                        Card(colors = CardDefaults.cardColors(containerColor = PitchCard), shape = RoundedCornerShape(12.dp)) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(L10n.text(lang, "القدرات الفنية والبدنية", "Technical & Physical Radar"), style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                                AttributeHexagonChart(
                                    pace = livePlayer.pace,
                                    shooting = livePlayer.shooting,
                                    passing = livePlayer.passing,
                                    defending = livePlayer.defending,
                                    physical = livePlayer.physical,
                                    mentality = livePlayer.mentality,
                                    accentColor = Color(livePlayer.cardTier.badgeHex),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(165.dp)
                                )
                                StatBarRow(L10n.text(lang, "السرعة", "Pace"), livePlayer.pace)
                                StatBarRow(L10n.text(lang, "التسديد", "Shooting"), livePlayer.shooting)
                                StatBarRow(L10n.text(lang, "التمرير", "Passing"), livePlayer.passing)
                                StatBarRow(L10n.text(lang, "الدفاع", "Defending"), livePlayer.defending)
                                StatBarRow(L10n.text(lang, "البدني", "Physical"), livePlayer.physical)
                                StatBarRow(L10n.text(lang, "الذهني", "Mentality"), livePlayer.mentality)
                            }
                        }
                    }

                    // Right Column: Season/Career Stats, History & Club/Transfer Management
                    Column(
                        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Card(colors = CardDefaults.cardColors(containerColor = PitchCard), shape = RoundedCornerShape(12.dp)) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(L10n.text(lang, "الإحصائيات والحالة", "Season Stats & Form"), style = MaterialTheme.typography.titleMedium, color = SkyCyan)
                                Text(
                                    L10n.text(
                                        lang,
                                        "الموسم: ${livePlayer.seasonApps} مباراة • ${livePlayer.seasonGoals} هدف • ${livePlayer.seasonAssists} أسيست • تقييم ${String.format("%.1f", livePlayer.averageMatchRating)}",
                                        "Season: ${livePlayer.seasonApps} Apps • ${livePlayer.seasonGoals}G • ${livePlayer.seasonAssists}A • Avg ${String.format("%.1f", livePlayer.averageMatchRating)}"
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ChalkWhite
                                )
                                Text(
                                    L10n.text(
                                        lang,
                                        "المسيرة الكاملة: ${livePlayer.careerApps} مباراة • ${livePlayer.careerGoals} هدف • ${livePlayer.careerAssists} أسيست",
                                        "Career Totals: ${livePlayer.careerApps} Apps • ${livePlayer.careerGoals}G • ${livePlayer.careerAssists}A"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        StatBarRow(L10n.text(lang, "اللياقة", "Fitness"), livePlayer.fitness, 100, EmeraldFloodlight)
                                        StatBarRow(L10n.text(lang, "الروح", "Morale"), livePlayer.morale, 100, ChampionshipGold)
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        StatBarRow(L10n.text(lang, "الجاهزية", "Sharpness"), livePlayer.sharpness, 100, SkyCyan)
                                        StatBarRow(L10n.text(lang, "الانسجام", "Chemistry"), livePlayer.chemistry, 100, EmeraldFloodlight)
                                    }
                                }
                            }
                        }

                        if (livePlayer.clubHistory.isNotEmpty() || livePlayer.awards.isNotEmpty()) {
                            Card(colors = CardDefaults.cardColors(containerColor = PitchCard), shape = RoundedCornerShape(12.dp)) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(L10n.text(lang, "تاريخ الأندية والجوائز", "Clubs & Honors"), style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                                    if (livePlayer.clubHistory.isNotEmpty()) {
                                        Text("🏟️ " + livePlayer.clubHistory.joinToString(" → "), style = MaterialTheme.typography.bodyMedium, color = ChalkWhite)
                                    }
                                    if (livePlayer.awards.isNotEmpty()) {
                                        Text("🏆 " + livePlayer.awards.joinToString(" • "), style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                                    }
                                }
                            }
                        }

                        // Context-Specific Management Actions
                        if (isOwnPlayer) {
                            Card(colors = CardDefaults.cardColors(containerColor = PitchCardElevated), shape = RoundedCornerShape(12.dp)) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(L10n.text(lang, "إدارة اللاعب والتدريب والعقد", "Squad Management"), style = MaterialTheme.typography.titleMedium, color = EmeraldFloodlight)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(
                                            value = numberStr,
                                            onValueChange = { numberStr = it.filter(Char::isDigit).take(2) },
                                            label = { Text("#") },
                                            modifier = Modifier.width(74.dp),
                                            singleLine = true
                                        )
                                        Button(onClick = { vm.changePlayerNumber(livePlayer.id, numberStr.toIntOrNull() ?: livePlayer.jerseyNumber) }) {
                                            Text(L10n.text(lang, "رقم القميص", "Set #"))
                                        }
                                        if (livePlayer.youthTier != YouthTier.FIRST_TEAM) {
                                            Button(onClick = { vm.promoteYouth(livePlayer.id); onDismiss() }) {
                                                Text(L10n.text(lang, "تصعيد", "Promote"))
                                            }
                                        }
                                    }
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(TrainingFocus.entries) { tf ->
                                            FilterChip(
                                                selected = livePlayer.trainingFocus == tf,
                                                onClick = { vm.updatePlayerRegimen(livePlayer.id, tf, livePlayer.dietPlan) },
                                                label = { Text(if (lang == AppLanguage.ARABIC) tf.labelAr else tf.labelEn) }
                                            )
                                        }
                                    }
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(DietPlan.entries) { dp ->
                                            FilterChip(
                                                selected = livePlayer.dietPlan == dp,
                                                onClick = { vm.updatePlayerRegimen(livePlayer.id, livePlayer.trainingFocus, dp) },
                                                label = { Text(if (lang == AppLanguage.ARABIC) dp.labelAr else dp.labelEn) }
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(onClick = { vm.talkToPlayer(livePlayer.id, "PRAISE") }, modifier = Modifier.weight(1f)) {
                                            Text(L10n.text(lang, "👏 إشادة", "👏 Praise"), maxLines = 1)
                                        }
                                        OutlinedButton(onClick = { vm.talkToPlayer(livePlayer.id, "PROMISE_TIME") }, modifier = Modifier.weight(1f)) {
                                            Text(L10n.text(lang, "⏱️ دقائق", "⏱️ Minutes"), maxLines = 1)
                                        }
                                        OutlinedButton(onClick = { vm.talkToPlayer(livePlayer.id, "DISCIPLINE") }, modifier = Modifier.weight(1f)) {
                                            Text(L10n.text(lang, "⚡ حزم", "⚡ Challenge"), maxLines = 1)
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(
                                            value = renewWageStr,
                                            onValueChange = { renewWageStr = it.filter(Char::isDigit) },
                                            label = { Text(L10n.text(lang, "راتب التجديد", "New Wage")) },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true
                                        )
                                        listOf(2, 3, 5).forEach { yr ->
                                            FilterChip(selected = renewYears == yr, onClick = { renewYears = yr }, label = { Text("${yr}y") })
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { vm.renewPlayerContract(livePlayer.id, renewWageStr.toLongOrNull() ?: livePlayer.weeklyWage, renewYears) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(L10n.text(lang, "تجديد العقد", "Renew"))
                                        }
                                        Button(
                                            onClick = { vm.sellPlayer(livePlayer.id); onDismiss() },
                                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(L10n.text(lang, "بيع (${CareerEngine.formatMoney(livePlayer.marketValue)})", "Sell (${CareerEngine.formatMoney(livePlayer.marketValue)})"))
                                        }
                                    }
                                }
                            }
                        } else {
                            // Head-to-Head FM Comparison vs Best Club Starter at Same Position/Line
                            val ownSquad = career.players.filter {
                                it.clubId == career.activeClubId && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired
                            }
                            val compareTo = ownSquad
                                .filter { it.position == livePlayer.position }
                                .maxByOrNull { it.overall }
                                ?: ownSquad
                                    .filter { it.position.line == livePlayer.position.line }
                                    .maxByOrNull { it.overall }

                            if (compareTo != null) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = PitchCard),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.45f))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            L10n.text(
                                                lang,
                                                "⚖️ مقارنة مع أساسي فريقك: ${compareTo.name} (${compareTo.position.code} ${compareTo.overall})",
                                                "⚖️ Compare vs Your Starter: ${compareTo.name} (${compareTo.position.code} ${compareTo.overall})"
                                            ),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = SkyCyan,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val deltas = listOf(
                                            "OVR" to (livePlayer.overall - compareTo.overall),
                                            "PAC" to (livePlayer.pace - compareTo.pace),
                                            "SHO" to (livePlayer.shooting - compareTo.shooting),
                                            "PAS" to (livePlayer.passing - compareTo.passing),
                                            "DEF" to (livePlayer.defending - compareTo.defending),
                                            "PHY" to (livePlayer.physical - compareTo.physical)
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            deltas.forEach { (stat, diff) ->
                                                val diffColor = when {
                                                    diff > 0 -> EmeraldFloodlight
                                                    diff < 0 -> CrimsonRed
                                                    else -> MutedSlate
                                                }
                                                val diffText = if (diff > 0) "+$diff" else "$diff"
                                                Surface(
                                                    color = PitchCardElevated,
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(vertical = 4.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Text(stat, style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                                        Text(diffText, style = MaterialTheme.typography.labelLarge, color = diffColor, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (onOpenTransferNegotiation != null) {
                                Button(
                                    onClick = {
                                        onDismiss()
                                        onOpenTransferNegotiation(livePlayer)
                                    },
                                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("open_negotiation_btn"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.Handshake, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        if (livePlayer.clubId == "FREE_AGENT") {
                                            L10n.text(lang, "التفاوض على العقد والتوقيع مجاناً", "Negotiate Free Agent Contract")
                                        } else {
                                            L10n.text(lang, "تقديم عرض والتفاوض مع النادي واللاعب", "Start 2-Stage Transfer Negotiation")
                                        }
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
