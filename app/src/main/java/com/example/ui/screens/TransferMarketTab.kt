package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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

@Composable
fun TransferMarketTab(lang: AppLanguage, career: CareerSaveState, vm: GameViewModel) {
    var query by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("ALL") }
    var posFilter by remember { mutableStateOf("ALL") }
    var ageFilter by remember { mutableStateOf("ALL") }
    var leagueFilter by remember { mutableStateOf("ALL") }
    var natFilter by remember { mutableStateOf("ALL") }
    var priceFilter by remember { mutableStateOf("ALL") }
    var heightFilter by remember { mutableStateOf("ALL") }
    var footFilter by remember { mutableStateOf("ALL") }
    var sortMode by remember { mutableStateOf("OVR_DESC") }
    var showAdvancedFilters by remember { mutableStateOf(false) }

    var profilePlayer by remember { mutableStateOf<Player?>(null) }
    var negotiateTarget by remember { mutableStateOf<Player?>(null) }

    val activeClub = career.clubs.firstOrNull { it.id == career.activeClubId }
    val activeLeague = activeClub?.let { c -> career.leagues.firstOrNull { it.id == c.leagueId } }
    val clubMap = remember(career.clubs) { career.clubs.associateBy { it.id } }
    val leagueMap = remember(career.leagues) { career.leagues.associateBy { it.id } }
    val userSquad = remember(career.players, career.activeClubId) {
        career.players.filter { it.clubId == career.activeClubId && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
    }
    val foreignCount = userSquad.count { it.isForeign }
    val foreignMax = activeLeague?.foreignPlayerLimit ?: 8

    val topNationalities = remember(career.players) {
        career.players.asSequence()
            .filter { !it.isRetired && it.clubId != career.activeClubId }
            .groupingBy { it.nationality }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
    }

    val activeAdvancedCount = listOf(ageFilter, leagueFilter, natFilter, priceFilter, heightFilter, footFilter)
        .count { it != "ALL" } + if (sortMode != "OVR_DESC") 1 else 0

    val allMatched = remember(
        query, filterMode, posFilter, ageFilter, leagueFilter, natFilter,
        priceFilter, heightFilter, footFilter, sortMode, career.players, career.shortlistPlayerIds, activeClub
    ) {
        val q = query.trim()
        val filtered = career.players.filter { p ->
            if (p.clubId == career.activeClubId || p.isRetired) return@filter false
            val pClub = clubMap[p.clubId]
            val matchesQuery = q.isBlank() ||
                p.name.contains(q, ignoreCase = true) ||
                p.nationality.contains(q, ignoreCase = true) ||
                (pClub?.nameEn?.contains(q, ignoreCase = true) == true) ||
                (pClub?.nameAr?.contains(q, ignoreCase = true) == true)

            val matchesCat = when (filterMode) {
                "FREE" -> p.clubId == "FREE_AGENT"
                "EXPIRING" -> p.contractYearsLeft <= 1 && p.clubId != "FREE_AGENT" && !p.isLegendCard
                "AFFORDABLE" -> activeClub != null && (
                    p.clubId == "FREE_AGENT" ||
                        (p.marketValue <= activeClub.transferBudget && p.weeklyWage <= activeClub.wageBudget)
                    ) && !p.isLegendCard
                "WONDERKID" -> p.isWonderkid || (p.age <= 20 && p.potential >= 82)
                "UNHAPPY" -> p.wantsTransfer || p.isTransferListed
                "SHORTLIST" -> p.id in career.shortlistPlayerIds
                "LEGENDS" -> p.isLegendCard
                else -> p.clubId != "LEGENDS_POOL"
            }

            val matchesPos = when (posFilter) {
                "GK" -> p.position == Position.GK
                "DEF" -> p.position.line == 1
                "MID" -> p.position.line == 2
                "FWD" -> p.position.line == 3
                else -> true
            }

            val matchesAge = when (ageFilter) {
                "U21" -> p.age <= 21
                "22_28" -> p.age in 22..28
                "29_PLUS" -> p.age >= 29
                else -> true
            }

            val matchesLeague = leagueFilter == "ALL" || pClub?.leagueId == leagueFilter
            val matchesNat = natFilter == "ALL" || p.nationality.equals(natFilter, ignoreCase = true)
            val matchesPrice = when (priceFilter) {
                "FREE" -> p.clubId == "FREE_AGENT" || p.marketValue == 0L
                "UNDER_500K" -> p.marketValue in 1L..500_000L
                "500K_5M" -> p.marketValue in 500_001L..5_000_000L
                "5M_30M" -> p.marketValue in 5_000_001L..30_000_000L
                "OVER_30M" -> p.marketValue > 30_000_000L
                else -> true
            }
            val matchesHeight = when (heightFilter) {
                "SHORT" -> p.heightCm < 175
                "MED" -> p.heightCm in 175..185
                "TALL" -> p.heightCm > 185
                else -> true
            }
            val matchesFoot = footFilter == "ALL" || p.preferredFoot.equals(footFilter, ignoreCase = true)

            matchesQuery && matchesCat && matchesPos && matchesAge &&
                matchesLeague && matchesNat && matchesPrice && matchesHeight && matchesFoot
        }
        when (sortMode) {
            "VAL_DESC" -> filtered.sortedByDescending { it.marketValue }
            "VAL_ASC" -> filtered.sortedBy { it.marketValue }
            "AGE_ASC" -> filtered.sortedBy { it.age }
            "GOALS_DESC" -> filtered.sortedByDescending { it.seasonGoals * 3 + it.seasonAssists }
            else -> filtered.sortedByDescending { it.overall }
        }
    }
    val pool = remember(allMatched) { allMatched.take(65) }

    if (profilePlayer != null) {
        PlayerProfileDialog(
            lang = lang,
            player = profilePlayer!!,
            career = career,
            vm = vm,
            onOpenTransferNegotiation = { negotiateTarget = it },
            onDismiss = { profilePlayer = null }
        )
    }

    if (negotiateTarget != null) {
        TransferNegotiationDialog(
            lang = lang,
            player = negotiateTarget!!,
            career = career,
            vm = vm,
            onCompleted = { negotiateTarget = null },
            onDismiss = { negotiateTarget = null }
        )
    }

    AdaptiveTwoPane(
        firstLabel = L10n.text(lang, "البحث", "Market"),
        secondLabel = L10n.text(lang, "العروض", "Offers"),
        firstWeight = 1.55f,
        secondWeight = 0.95f,
        firstContent = { firstMod ->
        Column(modifier = firstMod, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val cal = remember(career.currentWeek) { CareerEngine.getSeasonCalendar(career.currentWeek) }
            val windowColor = when {
                career.isDeadlineDay -> CrimsonRed
                career.transferWindowOpen -> EmeraldFloodlight
                else -> ChampionshipGold
            }
            CinematicHeroBanner(
                drawableRes = com.example.R.drawable.img_transfer_desk_hero_1798276606381,
                contentDescription = L10n.text(lang, "غرفة الصفقات والانتقالات", "Executive Transfer Boardroom"),
                accentColor = windowColor,
                height = 92.dp,
                cornerRadius = 16.dp,
                scrimTopAlpha = 0.28f,
                scrimBottomAlpha = 0.90f,
                enableLightSweep = true,
                modifier = Modifier.testTag("transfer_window_status_banner")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (career.transferWindowOpen || career.isDeadlineDay) {
                                LivePulseDot(color = windowColor, size = 5.dp)
                            }
                            Text(
                                "${L10n.text(lang, cal.monthAr, cal.monthEn)} • W${career.currentWeek}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = windowColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            L10n.text(lang, cal.windowLabelAr, cal.windowLabelEn),
                            style = MaterialTheme.typography.titleSmall,
                            color = ChalkWhite,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (activeClub != null) {
                        Surface(
                            color = PitchObsidian.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    L10n.text(lang, "ميزانية الصفقات", "BUDGET"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate
                                )
                                Text(
                                    CareerEngine.formatMoney(activeClub.transferBudget),
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = ChampionshipGold,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    placeholder = { Text(L10n.text(lang, "ابحث بالاسم أو النادي أو الجنسية...", "Search player, club, nationality...")) },
                    modifier = Modifier.weight(1f).testTag("market_search_input"),
                    singleLine = true
                )
                FilledTonalButton(
                    onClick = { showAdvancedFilters = !showAdvancedFilters },
                    modifier = Modifier.height(52.dp).testTag("toggle_filters_btn")
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        L10n.text(lang, "فلاتر", "Filters") + if (activeAdvancedCount > 0) " ($activeAdvancedCount)" else ""
                    )
                }
            }

            // Quick Category Strip
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val cats = listOf(
                    "ALL" to L10n.text(lang, "الكل", "All"),
                    "FREE" to L10n.text(lang, "بدون نادٍ", "Free Agents"),
                    "EXPIRING" to L10n.text(lang, "عقد ينتهي", "Expiring ≤1y"),
                    "AFFORDABLE" to L10n.text(lang, "يناسب ميزانيتك", "Affordable"),
                    "WONDERKID" to L10n.text(lang, "مواهب شابة", "Wonderkids"),
                    "UNHAPPY" to L10n.text(lang, "متاح للبيع", "Listed / Unhappy"),
                    "SHORTLIST" to L10n.text(lang, "المفضلة", "Shortlist"),
                    "LEGENDS" to L10n.text(lang, "الأساطير", "Legends")
                )
                items(cats) { (k, lbl) ->
                    FilterChip(selected = filterMode == k, onClick = { filterMode = k }, label = { Text(lbl) })
                }
            }

            // Position & Result Summary Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                LazyRow(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val positions = listOf(
                        "ALL" to L10n.text(lang, "كل المراكز", "Any Pos"),
                        "GK" to L10n.text(lang, "حارس", "GK"),
                        "DEF" to L10n.text(lang, "دفاع", "DEF"),
                        "MID" to L10n.text(lang, "وسط", "MID"),
                        "FWD" to L10n.text(lang, "هجوم", "FWD")
                    )
                    items(positions) { (pk, pl) ->
                        FilterChip(selected = posFilter == pk, onClick = { posFilter = pk }, label = { Text(pl) })
                    }
                }
                Text(
                    L10n.text(lang, "${allMatched.size} لاعب", "${allMatched.size} players"),
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldFloodlight,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            // Collapsible Advanced Multi-Filter Drawer
            AnimatedVisibility(visible = showAdvancedFilters) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 210.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(L10n.text(lang, "تصفية احترافية شاملة", "Pro Market Filters"), style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                            TextButton(onClick = {
                                ageFilter = "ALL"; leagueFilter = "ALL"; natFilter = "ALL"
                                priceFilter = "ALL"; heightFilter = "ALL"; footFilter = "ALL"; sortMode = "OVR_DESC"
                            }) {
                                Text(L10n.text(lang, "إعادة ضبط", "Reset All"))
                            }
                        }

                        // Age & Foot
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                "ALL" to L10n.text(lang, "كل الأعمار", "Any Age"),
                                "U21" to "≤21y",
                                "22_28" to "22-28y",
                                "29_PLUS" to "29+y"
                            ).forEach { (k, lbl) ->
                                item { FilterChip(selected = ageFilter == k, onClick = { ageFilter = k }, label = { Text(lbl) }) }
                            }
                            listOf(
                                "ALL" to L10n.text(lang, "أي قدم", "Any Foot"),
                                "RIGHT" to L10n.text(lang, "يمين", "Right"),
                                "LEFT" to L10n.text(lang, "يسار", "Left")
                            ).forEach { (k, lbl) ->
                                item { FilterChip(selected = footFilter == k, onClick = { footFilter = k }, label = { Text(lbl) }) }
                            }
                        }

                        // Price & Height
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                "ALL" to L10n.text(lang, "كل الأسعار", "Any Price"),
                                "FREE" to "$0",
                                "UNDER_500K" to "<$500K",
                                "500K_5M" to "$500K-5M",
                                "5M_30M" to "$5M-30M",
                                "OVER_30M" to "$30M+"
                            ).forEach { (k, lbl) ->
                                item { FilterChip(selected = priceFilter == k, onClick = { priceFilter = k }, label = { Text(lbl) }) }
                            }
                            listOf(
                                "ALL" to L10n.text(lang, "كل الأطوال", "Any Height"),
                                "SHORT" to "<175cm",
                                "MED" to "175-185",
                                "TALL" to "185cm+"
                            ).forEach { (k, lbl) ->
                                item { FilterChip(selected = heightFilter == k, onClick = { heightFilter = k }, label = { Text(lbl) }) }
                            }
                        }

                        // League Filter
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(selected = leagueFilter == "ALL", onClick = { leagueFilter = "ALL" }, label = { Text(L10n.text(lang, "كل الدوريات", "All Leagues")) })
                            }
                            items(career.leagues, key = { it.id }) { lg ->
                                FilterChip(
                                    selected = leagueFilter == lg.id,
                                    onClick = { leagueFilter = lg.id },
                                    label = { Text(if (lang == AppLanguage.ARABIC) lg.nameAr else lg.nameEn) }
                                )
                            }
                        }

                        // Nationality & Sort
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(selected = natFilter == "ALL", onClick = { natFilter = "ALL" }, label = { Text(L10n.text(lang, "كل الجنسيات", "All Nations")) })
                            }
                            items(topNationalities) { nat ->
                                FilterChip(
                                    selected = natFilter == nat,
                                    onClick = { natFilter = nat },
                                    label = { Text(nationalityFlagCode(nat)) }
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                "OVR_DESC" to L10n.text(lang, "الأعلى تقييماً", "Sort: OVR ↓"),
                                "VAL_DESC" to L10n.text(lang, "الأغلى سعراً", "Sort: Price ↓"),
                                "VAL_ASC" to L10n.text(lang, "الأرخص سعراً", "Sort: Price ↑"),
                                "AGE_ASC" to L10n.text(lang, "الأصغر سناً", "Sort: Age ↑"),
                                "GOALS_DESC" to L10n.text(lang, "الأكثر أهدافاً", "Sort: Goals ↓")
                            ).forEach { (k, lbl) ->
                                item { FilterChip(selected = sortMode == k, onClick = { sortMode = k }, label = { Text(lbl) }) }
                            }
                        }
                    }
                }
            }

            // Player Pool Results
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                if (pool.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = PitchCard),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Default.SearchOff,
                                    contentDescription = null,
                                    tint = MutedSlate,
                                    modifier = Modifier.size(38.dp)
                                )
                                Text(
                                    L10n.text(lang, "لا توجد نتائج مطابقة", "No matching players"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChalkWhite
                                )
                                Text(
                                    L10n.text(lang, "جرّب تعديل الفلاتر أو مسح البحث", "Try adjusting your filters or clearing the search"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlate
                                )
                                OutlinedButton(
                                    onClick = {
                                        query = ""
                                        filterMode = "ALL"
                                        posFilter = "ALL"
                                        ageFilter = "ALL"
                                        leagueFilter = "ALL"
                                        natFilter = "ALL"
                                        priceFilter = "ALL"
                                        heightFilter = "ALL"
                                        footFilter = "ALL"
                                        sortMode = "OVR_DESC"
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(L10n.text(lang, "إعادة ضبط الفلاتر", "Reset Filters"))
                                }
                            }
                        }
                    }
                }
                items(pool, key = { it.id }) { p ->
                    val inShort = p.id in career.shortlistPlayerIds
                    val pClub = clubMap[p.clubId]
                    val pLeague = pClub?.let { leagueMap[it.leagueId] }
                    val clubTitle = when (p.clubId) {
                        "FREE_AGENT" -> L10n.text(lang, "لاعب حر", "Free Agent")
                        "LEGENDS_POOL" -> L10n.text(lang, "الأساطير", "Legends")
                        else -> if (lang == AppLanguage.ARABIC) pClub?.nameAr ?: "" else pClub?.nameEn ?: ""
                    }
                    val priceLabel = if (p.clubId == "FREE_AGENT") "$0" else CareerEngine.formatMoney(p.marketValue)
                    val isElite = p.overall >= 84 || p.isLegendCard || p.isWonderkid
                    val cardAccent = when {
                        p.isLegendCard -> ChampionshipGold
                        p.isWonderkid -> SkyCyan
                        else -> osmPositionLineColor(p.position)
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isElite) PitchCardElevated else PitchCard),
                        border = BorderStroke(
                            width = if (isElite) 1.2.dp else 1.dp,
                            color = cardAccent.copy(alpha = if (isElite) 0.55f else 0.25f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().clickable { profilePlayer = p }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            PlayerAvatarPortrait(
                                player = p,
                                primaryClubHex = pClub?.primaryColorHex ?: 0xFF334155,
                                secondaryClubHex = pClub?.secondaryColorHex ?: 0xFFF5B82E,
                                size = 48.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            PlayerRatingBadge(p)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(
                                        p.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ChalkWhite,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (p.isWonderkid) {
                                        Surface(color = SkyDim, shape = RoundedCornerShape(4.dp)) {
                                            Text("★", color = SkyCyan, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                        }
                                    }
                                    if (p.isLegendCard) {
                                        Surface(color = GoldContainer, shape = RoundedCornerShape(4.dp)) {
                                            Text("ICON", color = ChampionshipGold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                        }
                                    }
                                    if (p.contractYearsLeft <= 1 && p.clubId != "FREE_AGENT" && !p.isLegendCard) {
                                        Surface(color = GoldContainer, shape = RoundedCornerShape(4.dp)) {
                                            Text("1Y", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                        }
                                    }
                                }
                                Text(
                                    "${nationalityFlagCode(p.nationality)} • $clubTitle" +
                                        (pLeague?.let { " • ${if (lang == AppLanguage.ARABIC) it.nameAr else it.nameEn}" } ?: ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        color = EmeraldDim.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            "${p.age}y • $priceLabel",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                            color = EmeraldFloodlight,
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    if (p.marketTrend != 0) {
                                        Text(
                                            if (p.marketTrend > 0) "▲" else "▼",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (p.marketTrend > 0) EmeraldFloodlight else CrimsonRed
                                        )
                                    }
                                    OsmStatTriad(p)
                                }
                            }
                            IconButton(onClick = { vm.toggleShortlist(p.id) }) {
                                Icon(
                                    if (inShort) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = "Shortlist",
                                    tint = if (inShort) ChampionshipGold else MutedSlate
                                )
                            }
                        }
                    }
                }
            }
        }
        },
        secondContent = { secondMod ->
        val scoutedTargets = remember(career.scoutReportPlayerIds, career.players) {
            career.scoutReportPlayerIds
                .mapNotNull { sid -> career.players.firstOrNull { it.id == sid && it.clubId != career.activeClubId && !it.isRetired } }
                .take(3)
        }

        val marketContext = LocalContext.current

        // Right (38%): Budgets, Window Status, Squad Caps & Incoming Offers
        LazyColumn(modifier = secondMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (activeClub != null) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MetricPill(L10n.text(lang, "الميزانية", "Budget"), CareerEngine.formatMoney(activeClub.transferBudget), EmeraldFloodlight, Modifier.weight(1f))
                            MetricPill(L10n.text(lang, "الأجور/أسبوع", "Wage/w"), CareerEngine.formatMoney(activeClub.wageBudget), ChampionshipGold, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MetricPill(L10n.text(lang, "القائمة", "Squad"), "${userSquad.size}/32", SkyCyan, Modifier.weight(1f))
                            MetricPill(L10n.text(lang, "الأجانب", "Foreign"), "$foreignCount/$foreignMax", ChampionshipGold, Modifier.weight(1f))
                            MetricPill(
                                L10n.text(lang, "السوق", "Window"),
                                if (career.isDeadlineDay) "🔥 LAST" else if (career.transferWindowOpen) "OPEN" else "PRE-BID",
                                if (career.isDeadlineDay) CrimsonRed else EmeraldFloodlight,
                                Modifier.weight(1f)
                            )
                        }
                        val gkCount = userSquad.count { it.position == Position.GK }
                        val defCount = userSquad.count { it.position.line == 1 }
                        val midCount = userSquad.count { it.position.line == 2 }
                        val fwdCount = userSquad.count { it.position.line == 3 }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MetricPill("GK", "$gkCount", if (gkCount < 2) CrimsonRed else EmeraldFloodlight, Modifier.weight(1f))
                            MetricPill("DEF", "$defCount", if (defCount < 5) CrimsonRed else SkyCyan, Modifier.weight(1f))
                            MetricPill("MID", "$midCount", if (midCount < 5) CrimsonRed else EmeraldFloodlight, Modifier.weight(1f))
                            MetricPill("FWD", "$fwdCount", if (fwdCount < 3) CrimsonRed else ChampionshipGold, Modifier.weight(1f))
                        }
                    }
                }
                if (CareerEngine.isClubLowOnFunds(activeClub)) {
                    item {
                        LowFundsSponsorCard(
                            lang = lang,
                            club = activeClub,
                            onWatchSponsorAd = {
                                vm.markSponsorAdClicked(SponsorAdHelper.SOURCE_LOW_FUNDS)
                                if (!SponsorAdHelper.openSponsorAdInNewPage(marketContext)) {
                                    vm.notify(L10n.text(lang, "تعذر فتح المتصفح", "Could not open browser"))
                                }
                            }
                        )
                    }
                }
            }
            item {
                SectionHeader(title = L10n.text(lang, "عروض شراء لاعبيك (${career.transferOffers.size})", "Incoming Bids (${career.transferOffers.size})"))
            }
            if (career.transferOffers.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = PitchCard), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, PitchBorder)) {
                        Text(
                            L10n.text(lang, "لا توجد عروض رسمية حالياً. تألق لاعبيك سيجذب كبار الأندية!", "No incoming bids yet. Strong form attracts buyers!"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            } else {
                items(career.transferOffers, key = { it.id }) { offer ->
                    val buyer = clubMap[offer.fromClubId]
                    Card(colors = CardDefaults.cardColors(containerColor = PitchCardElevated), border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.5f))) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${offer.playerName} ← ${if (lang == AppLanguage.ARABIC) buyer?.nameAr ?: "" else buyer?.nameEn ?: ""}", style = MaterialTheme.typography.titleMedium, color = ChalkWhite)
                            Text("${L10n.text(lang, "العرض:", "Bid:")} ${CareerEngine.formatMoney(offer.fee)}", color = EmeraldFloodlight)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(onClick = { vm.respondToIncomingOffer(offer.id, "ACCEPT") }, modifier = Modifier.weight(1f)) {
                                    Text(L10n.text(lang, "بيع", "Accept"))
                                }
                                OutlinedButton(onClick = { vm.respondToIncomingOffer(offer.id, "NEGOTIATE") }, modifier = Modifier.weight(1f)) {
                                    Text("+22%")
                                }
                                OutlinedButton(onClick = { vm.respondToIncomingOffer(offer.id, "REJECT") }, modifier = Modifier.weight(1f)) {
                                    Text(L10n.text(lang, "رفض", "Reject"))
                                }
                            }
                        }
                    }
                }
            }

            // OSM-style Quick Sell / Transfer Out panel for surplus squad players
            val starterSet = career.tactics.starterIds.toSet()
            val sellCandidates = userSquad.filter { it.id !in starterSet }.sortedBy { it.overall }.take(6)
            if (sellCandidates.isNotEmpty()) {
                item {
                    SectionHeader(title = L10n.text(lang, "بيع سريع من الفريق (${sellCandidates.size})", "Quick Sell Surplus (${sellCandidates.size})"))
                }
                items(sellCandidates, key = { "sell_${it.id}" }) { sp ->
                    var showSellConfirm by remember { mutableStateOf(false) }
                    if (showSellConfirm) {
                        AlertDialog(
                            onDismissRequest = { showSellConfirm = false },
                            containerColor = PitchCardElevated,
                            title = { Text(L10n.text(lang, "تأكيد البيع", "Confirm Sale"), color = ChampionshipGold) },
                            text = {
                                Text(
                                    L10n.text(
                                        lang,
                                        "بيع ${sp.name} (${sp.position.code} • ${sp.overall}) مقابل ${CareerEngine.formatMoney(sp.marketValue.coerceAtLeast(25_000L))}؟",
                                        "Sell ${sp.name} (${sp.position.code} • ${sp.overall}) for ${CareerEngine.formatMoney(sp.marketValue.coerceAtLeast(25_000L))}?"
                                    ),
                                    color = ChalkWhite
                                )
                            },
                            dismissButton = {
                                TextButton(onClick = { showSellConfirm = false }) { Text(L10n.text(lang, "إلغاء", "Cancel")) }
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        showSellConfirm = false
                                        vm.sellPlayer(sp.id)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = ChalkWhite)
                                ) {
                                    Text(L10n.text(lang, "بيع الآن", "Sell Now"))
                                }
                            }
                        )
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        border = BorderStroke(1.dp, PitchBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().clickable { profilePlayer = sp }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PlayerRatingBadge(sp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${sp.name} (${sp.position.code})", style = MaterialTheme.typography.labelLarge, color = ChalkWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${sp.age}y • ${CareerEngine.formatMoney(sp.marketValue.coerceAtLeast(25_000L))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampionshipGold
                                )
                            }
                            OutlinedButton(
                                onClick = { showSellConfirm = true },
                                border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.7f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("quick_sell_${sp.id}")
                            ) {
                                Text(L10n.text(lang, "بيع", "Sell"), style = MaterialTheme.typography.labelSmall, color = CrimsonRed)
                            }
                        }
                    }
                }
            }

            if (scoutedTargets.isNotEmpty()) {
                item {
                    SectionHeader(title = L10n.text(lang, "ترشيحات الكشافين (${scoutedTargets.size})", "Scout Reports (${scoutedTargets.size})"))
                }
                items(scoutedTargets, key = { "sr_${it.id}" }) { sp ->
                    val spClub = clubMap[sp.clubId]
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        border = BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().clickable { profilePlayer = sp }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PlayerRatingBadge(sp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${sp.name} (${sp.position.code})", style = MaterialTheme.typography.labelLarge, color = ChalkWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${sp.age}y • POT ${sp.potential} • ${if (sp.clubId == "FREE_AGENT") "Free" else CareerEngine.formatMoney(sp.marketValue)} • ${if (lang == AppLanguage.ARABIC) spClub?.nameAr ?: "حر" else spClub?.nameEn ?: "Free"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldFloodlight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = "Inspect", tint = MutedSlate)
                        }
                    }
                }
            }

            val worldTransferNews = career.news.filter { it.category == "TRANSFER" }.take(4)
            if (worldTransferNews.isNotEmpty()) {
                item {
                    SectionHeader(title = L10n.text(lang, "عاجل صفقات العالم", "Live World Transfer Ticker"))
                }
                items(worldTransferNews, key = { "wt_${it.id}" }) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                if (lang == AppLanguage.ARABIC) item.headlineAr else item.headlineEn,
                                style = MaterialTheme.typography.labelLarge,
                                color = ChampionshipGold
                            )
                            Text(
                                if (lang == AppLanguage.ARABIC) item.bodyAr else item.bodyEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSlate,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        }
    )
}
