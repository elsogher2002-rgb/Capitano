package com.example.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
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
    val tierColor = Color(livePlayer.cardTier.badgeHex)

    var numberStr by remember(livePlayer.id) { mutableStateOf(livePlayer.jerseyNumber.toString()) }
    var renewWageStr by remember(livePlayer.id) {
        mutableStateOf(
            maxOf(
                livePlayer.weeklyWage + 500L,
                CareerEngine.calculateExpectedWeeklyWage(livePlayer.overall, livePlayer.age)
            ).toString()
        )
    }
    var renewYears by remember(livePlayer.id) { mutableIntStateOf(3) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val isWide = maxWidth >= 680.dp
            val widthFraction = if (isWide) 0.90f else 0.95f
            val heightFraction = if (isWide) 0.90f else 0.92f

            Surface(
                modifier = Modifier
                    .fillMaxWidth(widthFraction)
                    .fillMaxHeight(heightFraction)
                    .testTag("player_profile_dialog"),
                shape = RoundedCornerShape(24.dp),
                color = PitchSurface,
                border = BorderStroke(1.5.dp, tierColor.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Top Hero Header
                    Surface(
                        color = PitchCardElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PlayerAvatarPortrait(
                                    player = livePlayer,
                                    primaryClubHex = kitPrimary,
                                    secondaryClubHex = kitSecondary,
                                    size = if (isWide) 64.dp else 56.dp
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            livePlayer.name,
                                            style = if (isWide) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                                            color = ChalkWhite,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Surface(
                                            color = Color.White.copy(alpha = 0.08f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                "#${livePlayer.jerseyNumber}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                                color = MutedSlate,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (livePlayer.isWonderkid) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = "Wonderkid", tint = SkyCyan, modifier = Modifier.size(16.dp))
                                        }
                                        if (livePlayer.isLegendCard) {
                                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = "Legend", tint = ChampionshipGold, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Text(
                                        "${nationalityFlagCode(livePlayer.nationality)} $clubLabel" +
                                            (ownerLeague?.let { " • ${if (lang == AppLanguage.ARABIC) it.nameAr else it.nameEn}" } ?: ""),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSlate,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = tierColor.copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(6.dp),
                                            border = BorderStroke(1.dp, tierColor.copy(alpha = 0.45f))
                                        ) {
                                            Text(
                                                livePlayer.position.code + (livePlayer.secondaryPosition?.let { "/${it.code}" } ?: ""),
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                                color = tierColor,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            "${livePlayer.age}y • ${livePlayer.heightCm}cm • ${
                                                if (livePlayer.preferredFoot == "LEFT") L10n.text(lang, "يسار", "L")
                                                else L10n.text(lang, "يمين", "R")
                                            }",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = SkyCyan,
                                            maxLines = 1
                                        )
                                    }
                                }
                                // OVR / POT badge
                                Surface(
                                    color = PitchSurface,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.55f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            "${livePlayer.overall}",
                                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = ChampionshipGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "POT ${livePlayer.potential}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = EmeraldFloodlight,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Action bar inside header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val trendIcon = when {
                                        livePlayer.marketTrend > 0 -> " ▲"
                                        livePlayer.marketTrend < 0 -> " ▼"
                                        else -> ""
                                    }
                                    HeaderMiniStat(
                                        label = L10n.text(lang, "القيمة", "Value"),
                                        value = (if (livePlayer.clubId == "FREE_AGENT") "$0" else CareerEngine.formatMoney(livePlayer.marketValue)) + trendIcon,
                                        color = EmeraldFloodlight,
                                        modifier = Modifier.weight(1f)
                                    )
                                    HeaderMiniStat(
                                        label = L10n.text(lang, "الراتب/أسبوع", "Wage/w"),
                                        value = CareerEngine.formatMoney(livePlayer.weeklyWage),
                                        color = ChampionshipGold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    HeaderMiniStat(
                                        label = L10n.text(lang, "العقد", "Contract"),
                                        value = if (livePlayer.clubId == "FREE_AGENT") L10n.text(lang, "حر", "Free") else "${livePlayer.contractYearsLeft}y",
                                        color = if (livePlayer.contractYearsLeft <= 1 && livePlayer.clubId != "FREE_AGENT") CrimsonRed else SkyCyan,
                                        modifier = Modifier.weight(0.75f)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (!isOwnPlayer) {
                                        IconButton(onClick = { vm.toggleShortlist(livePlayer.id) }) {
                                            Icon(
                                                if (inShortlist) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                contentDescription = "Shortlist",
                                                tint = ChampionshipGold
                                            )
                                        }
                                    }
                                    IconButton(onClick = onDismiss) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = ChalkWhite)
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.08f))

                    @Composable
                    fun StatusAndRadarSection(modifier: Modifier = Modifier) {
                        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Status & Happiness Banner
                            Surface(
                                color = PitchCard,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (livePlayer.injuryWeeksLeft > 0 || livePlayer.wantsTransfer) CrimsonRed.copy(alpha = 0.5f)
                                    else Color.White.copy(alpha = 0.07f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (livePlayer.injuryWeeksLeft > 0) {
                                        Surface(
                                            color = CrimsonDim,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.5f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(Icons.Rounded.LocalHospital, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(16.dp))
                                                Text(
                                                    "${if (lang == AppLanguage.ARABIC) livePlayer.injuryType.labelAr else livePlayer.injuryType.labelEn} (${livePlayer.injuryWeeksLeft}w)",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = CrimsonRed,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        if (lang == AppLanguage.ARABIC) livePlayer.happinessReasonAr else livePlayer.happinessReasonEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ChalkWhite
                                    )
                                    Text(
                                        "${L10n.text(lang, "الوكيل:", "Agent:")} ${livePlayer.agentName} (${if (lang == AppLanguage.ARABIC) livePlayer.agentType.labelAr else livePlayer.agentType.labelEn})" +
                                            if (livePlayer.releaseClause > 0) " • ${L10n.text(lang, "شرط جزائي", "Clause")} ${CareerEngine.formatMoney(livePlayer.releaseClause)}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSlate
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        InfoChip(L10n.text(lang, "انسجام ${livePlayer.chemistry}%", "Chem ${livePlayer.chemistry}%"), SkyCyan)
                                        InfoChip(if (lang == AppLanguage.ARABIC) livePlayer.trainingFocus.labelAr else livePlayer.trainingFocus.labelEn, EmeraldFloodlight)
                                        InfoChip(if (lang == AppLanguage.ARABIC) livePlayer.dietPlan.labelAr else livePlayer.dietPlan.labelEn, ChampionshipGold)
                                    }
                                    if (livePlayer.traits.isNotEmpty()) {
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            items(livePlayer.traits) { tr ->
                                                Surface(
                                                    color = PitchCardElevated,
                                                    shape = RoundedCornerShape(8.dp),
                                                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.25f))
                                                ) {
                                                    Text(
                                                        if (lang == AppLanguage.ARABIC) tr.labelAr else tr.labelEn,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ChampionshipGold,
                                                        fontWeight = FontWeight.Medium,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Technical & Physical Radar + 6 Core Stats
                            Surface(
                                color = PitchCard,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        L10n.text(lang, "القدرات الفنية والبدنية", "Technical & Physical Radar"),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ChampionshipGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    AttributeHexagonChart(
                                        pace = livePlayer.pace,
                                        shooting = livePlayer.shooting,
                                        passing = livePlayer.passing,
                                        defending = livePlayer.defending,
                                        physical = livePlayer.physical,
                                        mentality = livePlayer.mentality,
                                        accentColor = tierColor,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(170.dp)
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
                    }

                    @Composable
                    fun StatsAndActionsSection(modifier: Modifier = Modifier) {
                        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Season & Career Stats
                            Surface(
                                color = PitchCard,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        L10n.text(lang, "إحصائيات الموسم والمسيرة", "Season & Career Stats"),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SkyCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        StatTile(L10n.text(lang, "لعب", "Apps"), "${livePlayer.seasonApps}", ChalkWhite, Modifier.weight(1f))
                                        StatTile(L10n.text(lang, "أهداف", "Goals"), "${livePlayer.seasonGoals}", EmeraldFloodlight, Modifier.weight(1f))
                                        StatTile(L10n.text(lang, "أسيست", "Assists"), "${livePlayer.seasonAssists}", SkyCyan, Modifier.weight(1f))
                                        StatTile(L10n.text(lang, "تقييم", "Rating"), String.format("%.1f", livePlayer.averageMatchRating), ChampionshipGold, Modifier.weight(1f))
                                    }
                                    Text(
                                        L10n.text(
                                            lang,
                                            "إجمالي المسيرة: ${livePlayer.careerApps} مباراة • ${livePlayer.careerGoals} هدف • ${livePlayer.careerAssists} أسيست",
                                            "Career Totals: ${livePlayer.careerApps} Apps • ${livePlayer.careerGoals}G • ${livePlayer.careerAssists}A"
                                        ),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = MutedSlate
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            StatBarRow(L10n.text(lang, "اللياقة", "Fitness"), livePlayer.fitness, 100, EmeraldFloodlight)
                                            StatBarRow(L10n.text(lang, "الروح", "Morale"), livePlayer.morale, 100, ChampionshipGold)
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            StatBarRow(L10n.text(lang, "الجاهزية", "Sharpness"), livePlayer.sharpness, 100, SkyCyan)
                                            StatBarRow(L10n.text(lang, "الانسجام", "Chemistry"), livePlayer.chemistry, 100, EmeraldFloodlight)
                                        }
                                    }
                                }
                            }

                            // Club History & Honors
                            if (livePlayer.clubHistory.isNotEmpty() || livePlayer.awards.isNotEmpty()) {
                                Surface(
                                    color = PitchCard,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            L10n.text(lang, "تاريخ الأندية والألقاب", "Club History & Honors"),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ChampionshipGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (livePlayer.clubHistory.isNotEmpty()) {
                                            Text(
                                                livePlayer.clubHistory.joinToString(" → "),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ChalkWhite
                                            )
                                        }
                                        if (livePlayer.awards.isNotEmpty()) {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(livePlayer.awards) { award ->
                                                    Surface(
                                                        color = GoldContainer,
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text(
                                                            award,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = ChampionshipGold,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Management Controls (Own Club) OR Comparison + Negotiation CTA (Other Club)
                            if (isOwnPlayer) {
                                Surface(
                                    color = PitchCardElevated,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            L10n.text(lang, "إدارة اللاعب والتدريب والعقد", "Squad Management"),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = EmeraldFloodlight,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedTextField(
                                                value = numberStr,
                                                onValueChange = { numberStr = it.filter(Char::isDigit).take(2) },
                                                label = { Text("#") },
                                                modifier = Modifier.width(72.dp),
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            Button(
                                                onClick = { vm.changePlayerNumber(livePlayer.id, numberStr.toIntOrNull() ?: livePlayer.jerseyNumber) },
                                                modifier = Modifier.height(48.dp),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text(L10n.text(lang, "حفظ الرقم", "Set #"), maxLines = 1)
                                            }
                                            if (livePlayer.youthTier != YouthTier.FIRST_TEAM) {
                                                Button(
                                                    onClick = { vm.promoteYouth(livePlayer.id); onDismiss() },
                                                    modifier = Modifier.height(48.dp),
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Text(L10n.text(lang, "تصعيد", "Promote"), maxLines = 1)
                                                }
                                            }
                                        }
                                        Text(L10n.text(lang, "تركيز التدريب", "Training Focus"), style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            items(TrainingFocus.entries) { tf ->
                                                FilterChip(
                                                    selected = livePlayer.trainingFocus == tf,
                                                    onClick = { vm.updatePlayerRegimen(livePlayer.id, tf, livePlayer.dietPlan) },
                                                    label = { Text(if (lang == AppLanguage.ARABIC) tf.labelAr else tf.labelEn, maxLines = 1) }
                                                )
                                            }
                                        }
                                        Text(L10n.text(lang, "النظام الغذائي", "Diet Plan"), style = MaterialTheme.typography.labelMedium, color = MutedSlate)
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            items(DietPlan.entries) { dp ->
                                                FilterChip(
                                                    selected = livePlayer.dietPlan == dp,
                                                    onClick = { vm.updatePlayerRegimen(livePlayer.id, livePlayer.trainingFocus, dp) },
                                                    label = { Text(if (lang == AppLanguage.ARABIC) dp.labelAr else dp.labelEn, maxLines = 1) }
                                                )
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedButton(
                                                onClick = { vm.talkToPlayer(livePlayer.id, "PRAISE") },
                                                modifier = Modifier.weight(1f).height(48.dp),
                                                shape = RoundedCornerShape(12.dp),
                                                contentPadding = PaddingValues(horizontal = 6.dp)
                                            ) {
                                                Text(L10n.text(lang, "إشادة", "Praise"), maxLines = 1)
                                            }
                                            OutlinedButton(
                                                onClick = { vm.talkToPlayer(livePlayer.id, "PROMISE_TIME") },
                                                modifier = Modifier.weight(1f).height(48.dp),
                                                shape = RoundedCornerShape(12.dp),
                                                contentPadding = PaddingValues(horizontal = 6.dp)
                                            ) {
                                                Text(L10n.text(lang, "دقائق", "Minutes"), maxLines = 1)
                                            }
                                            OutlinedButton(
                                                onClick = { vm.talkToPlayer(livePlayer.id, "DISCIPLINE") },
                                                modifier = Modifier.weight(1f).height(48.dp),
                                                shape = RoundedCornerShape(12.dp),
                                                contentPadding = PaddingValues(horizontal = 6.dp)
                                            ) {
                                                Text(L10n.text(lang, "حزم", "Demand"), maxLines = 1)
                                            }
                                        }
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            OutlinedTextField(
                                                value = renewWageStr,
                                                onValueChange = { renewWageStr = it.filter(Char::isDigit) },
                                                label = { Text(L10n.text(lang, "راتب التجديد", "New Wage")) },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            listOf(2, 3, 5).forEach { yr ->
                                                FilterChip(
                                                    selected = renewYears == yr,
                                                    onClick = { renewYears = yr },
                                                    label = { Text("${yr}y") }
                                                )
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            Button(
                                                onClick = {
                                                    vm.renewPlayerContract(
                                                        livePlayer.id,
                                                        renewWageStr.toLongOrNull() ?: livePlayer.weeklyWage,
                                                        renewYears
                                                    )
                                                },
                                                modifier = Modifier.weight(1f).height(48.dp),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text(L10n.text(lang, "تجديد العقد", "Renew"), maxLines = 1, fontWeight = FontWeight.Bold)
                                            }
                                            Button(
                                                onClick = { vm.sellPlayer(livePlayer.id); onDismiss() },
                                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = Color.White),
                                                modifier = Modifier.weight(1f).height(48.dp),
                                                shape = RoundedCornerShape(12.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp)
                                            ) {
                                                Text(
                                                    L10n.text(
                                                        lang,
                                                        "بيع ${CareerEngine.formatMoney(livePlayer.marketValue)}",
                                                        "Sell ${CareerEngine.formatMoney(livePlayer.marketValue)}"
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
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
                                    Surface(
                                        color = PitchCard,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                L10n.text(
                                                    lang,
                                                    "مقارنة مع أساسي فريقك: ${compareTo.name} (${compareTo.position.code} ${compareTo.overall})",
                                                    "vs Your Starter: ${compareTo.name} (${compareTo.position.code} ${compareTo.overall})"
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
                                                            modifier = Modifier.padding(vertical = 6.dp),
                                                            horizontalAlignment = Alignment.CenterHorizontally
                                                        ) {
                                                            Text(stat, style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                                            Text(
                                                                diffText,
                                                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                                                color = diffColor,
                                                                fontWeight = FontWeight.Bold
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
                    }

                    // Body: responsive 1-column on phones, 2-column on tablets/landscape
                    if (isWide) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            StatusAndRadarSection(
                                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                            )
                            StatsAndActionsSection(
                                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatusAndRadarSection(modifier = Modifier.fillMaxWidth())
                            StatsAndActionsSection(modifier = Modifier.fillMaxWidth())
                        }
                    }

                    // Sticky bottom negotiation bar for non-owned players
                    if (!isOwnPlayer && onOpenTransferNegotiation != null) {
                        HorizontalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.08f))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PitchCardElevated)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Button(
                                onClick = {
                                    onDismiss()
                                    onOpenTransferNegotiation(livePlayer)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("open_negotiation_btn"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldFloodlight,
                                    contentColor = Color(0xFF042112)
                                )
                            ) {
                                Icon(Icons.Rounded.Handshake, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (livePlayer.clubId == "FREE_AGENT") {
                                        L10n.text(lang, "التفاوض والتوقيع مجاناً", "Negotiate Free Signing")
                                    } else {
                                        L10n.text(lang, "تقديم عرض رسمي والتفاوض", "Start Transfer Negotiation")
                                    },
                                    fontWeight = FontWeight.Bold,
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

@Composable
private fun HeaderMiniStat(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PitchSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSlate, maxLines = 1)
            Text(
                value,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = color,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PitchCardElevated,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = color,
                fontWeight = FontWeight.Bold
            )
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSlate, maxLines = 1)
        }
    }
}

@Composable
private fun InfoChip(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}
