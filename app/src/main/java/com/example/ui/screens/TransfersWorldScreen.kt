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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.engine.CareerEngine
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.TournamentActions

@Composable
fun TransfersWorldScreen(
    lang: AppLanguage,
    career: CareerSaveState,
    vm: GameViewModel,
    initialTab: Int = 0,
    onNavigateToMatch: () -> Unit = {}
) {
    var tab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val titles = listOf(
        L10n.text(lang, "سوق الانتقالات", "Market"),
        L10n.text(lang, "الكشافين", "Scouts"),
        L10n.text(lang, "الوظائف والمنتخبات", "Jobs & NT"),
        L10n.text(lang, "الدوريات والكؤوس", "World & Cups")
    )

    val activeClub = remember(career.clubs, career.activeClubId) { career.clubs.firstOrNull { it.id == career.activeClubId } }
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        CapitanoScreenHeader(
            lang = lang,
            sectionTitle = if (tab >= 2) L10n.text(lang, "العالم والبطولات", "World & Competitions")
            else L10n.text(lang, "سوق الانتقالات والكشافين", "Transfers & Scouting"),
            activeClub = activeClub,
            seasonNumber = career.seasonNumber,
            currentWeek = career.currentWeek
        )
        TabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.surface) {
            titles.forEachIndexed { idx, t ->
                Tab(selected = tab == idx, onClick = { tab = idx }, text = { Text(t, maxLines = 1, overflow = TextOverflow.Ellipsis) })
            }
        }
        when (tab) {
            0 -> TransferMarketTab(lang, career, vm)
            1 -> ScoutingTab(lang, career, vm)
            2 -> JobsAndNationalTeamsTab(lang, career, vm)
            else -> WorldLeaguesTab(lang, career, vm, onNavigateToMatch)
        }
    }
}

@Composable
private fun ScoutingTab(lang: AppLanguage, career: CareerSaveState, vm: GameViewModel) {
    var scoutFocus by remember { mutableStateOf("WONDERKID") }
    val clubMap = remember(career.clubs) { career.clubs.associateBy { it.id } }
    val scoutedReports = remember(career.scoutReportPlayerIds, career.players) {
        career.scoutReportPlayerIds.mapNotNull { sid ->
            career.players.firstOrNull { it.id == sid && it.clubId != career.activeClubId && !it.isRetired }
        }
    }
    val gems = remember(career.players, scoutedReports) {
        val reportIds = scoutedReports.map { it.id }.toSet()
        (scoutedReports + career.players.filter {
            it.id !in reportIds && it.clubId != career.activeClubId && (it.isWonderkid || it.potential >= 84) && !it.isRetired
        }).take(24)
    }
    var inspectGem by remember { mutableStateOf<Player?>(null) }
    var negotiateGem by remember { mutableStateOf<Player?>(null) }

    if (inspectGem != null) {
        PlayerProfileDialog(
            lang = lang,
            player = inspectGem!!,
            career = career,
            vm = vm,
            onOpenTransferNegotiation = { negotiateGem = it },
            onDismiss = { inspectGem = null }
        )
    }
    if (negotiateGem != null) {
        TransferNegotiationDialog(
            lang = lang,
            player = negotiateGem!!,
            career = career,
            vm = vm,
            onCompleted = { negotiateGem = null },
            onDismiss = { negotiateGem = null }
        )
    }

    Row(modifier = Modifier.fillMaxSize().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                SectionHeader(title = L10n.text(lang, "إرسال الكشافين لكل قارات العالم", "Global Scouting Network"))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "WONDERKID" to L10n.text(lang, "مواهب شابة", "Wonderkids"),
                        "FREE" to L10n.text(lang, "صفقات مجانية", "Free / Bosman"),
                        "ATTACK" to L10n.text(lang, "مهاجمون", "Attackers"),
                        "DEFENSE" to L10n.text(lang, "مدافعون", "Defenders")
                    ).forEach { (key, lbl) ->
                        item {
                            FilterChip(selected = scoutFocus == key, onClick = { scoutFocus = key }, label = { Text(lbl) })
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(Continent.entries) { cont ->
                        Button(onClick = { vm.sendScout(cont, scoutFocus) }) {
                            Text(if (lang == AppLanguage.ARABIC) cont.labelAr else cont.labelEn)
                        }
                    }
                }
            }
            items(career.scouts) { sc ->
                Card(colors = CardDefaults.cardColors(containerColor = PitchCard)) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TravelExplore, contentDescription = null, tint = SkyCyan)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(sc.name, style = MaterialTheme.typography.titleMedium, color = ChalkWhite)
                            Text("${if (lang == AppLanguage.ARABIC) sc.continent.labelAr else sc.continent.labelEn} • ${sc.targetAttribute} • Judge ${sc.judgingPotential}", color = MutedSlate)
                        }
                    }
                }
            }
        }
        LazyColumn(modifier = Modifier.weight(1.2f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                SectionHeader(
                    title = if (scoutedReports.isNotEmpty())
                        L10n.text(lang, "📋 اكتشافات الكشافين والووندر كيدز (${scoutedReports.size} مرصود)", "📋 Scout Discoveries & Wonderkids (${scoutedReports.size} Scouted)")
                    else
                        L10n.text(lang, "تقارير المواهب والووندر كيدز", "Wonderkid Reports")
                )
            }
            items(gems, key = { it.id }) { p ->
                val pClub = clubMap[p.clubId]
                val isScouted = p.id in career.scoutReportPlayerIds
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                    border = if (isScouted) BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.5f)) else null,
                    modifier = Modifier.fillMaxWidth().clickable { inspectGem = p }
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        PlayerAvatarPortrait(
                            player = p,
                            primaryClubHex = pClub?.primaryColorHex ?: 0xFF334155,
                            secondaryClubHex = pClub?.secondaryColorHex ?: 0xFFF5B82E,
                            size = 42.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        PlayerRatingBadge(p)
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${p.name}" + (if (isScouted) " 🔎" else " 🌟"),
                                style = MaterialTheme.typography.titleMedium,
                                color = ChalkWhite
                            )
                            Text(
                                "${nationalityFlagCode(p.nationality)} • ${p.age}y • OVR ${p.overall} → POT ${p.potential} • ${if (p.clubId == "FREE_AGENT") "Free" else CareerEngine.formatMoney(p.marketValue)}",
                                color = EmeraldFloodlight,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        IconButton(onClick = { vm.toggleShortlist(p.id) }) {
                            Icon(Icons.Default.Star, contentDescription = "Watchlist", tint = ChampionshipGold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JobsAndNationalTeamsTab(lang: AppLanguage, career: CareerSaveState, vm: GameViewModel) {
    val activeNt = career.nationalTeams.firstOrNull { it.id == career.activeNationalTeamId }
    Row(modifier = Modifier.fillMaxSize().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        // Left: Offers + Apply
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                SectionHeader(
                    title = L10n.text(lang, "العروض الرسمية المقدمة لك (${career.pendingJobOffers.size}/2)", "Incoming Job Offers (${career.pendingJobOffers.size}/2)"),
                    subtitle = L10n.text(lang, "عروض الموسم: ${career.offersReceivedThisSeason}/4 • الرفض بدون خصم", "Season Offers: ${career.offersReceivedThisSeason}/4 • Zero penalty on decline")
                )
            }
            if (career.currentWeek < career.offerCooldownUntilWeek) {
                item {
                    Surface(color = PitchCard, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.4f))) {
                        Text(
                            L10n.text(
                                lang,
                                "⏳ فترة هدوء بعد رفض عرض سابق (${career.offerCooldownUntilWeek - career.currentWeek} أسابيع متبقية)",
                                "⏳ Cooldown active after declining previous offer (${career.offerCooldownUntilWeek - career.currentWeek}w left)"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SkyCyan,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
            if (career.pendingJobOffers.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = PitchCard), shape = RoundedCornerShape(12.dp)) {
                        Text(
                            L10n.text(
                                lang,
                                "العروض تصل في نهاية الموسم، الانتقالات الشتوية، الفوز ببطولة أو سلسلة 5 انتصارات متتالية.",
                                "Offers arrive at Season End, Winter Window, Trophy Wins, or 5+ Win Streaks."
                            ),
                            color = MutedSlate,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            } else {
                items(career.pendingJobOffers, key = { it.id }) { offer ->
                    Card(colors = CardDefaults.cardColors(containerColor = PitchCardElevated), border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.5f))) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(if (lang == AppLanguage.ARABIC) offer.clubNameAr else offer.clubNameEn, style = MaterialTheme.typography.titleMedium, color = ChalkWhite)
                                Surface(color = PitchObsidian, shape = RoundedCornerShape(6.dp)) {
                                    Text("⏳ ${offer.daysRemaining}d", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                            if (offer.triggerReasonEn.isNotBlank()) {
                                Text(if (lang == AppLanguage.ARABIC) offer.triggerReasonAr else offer.triggerReasonEn, style = MaterialTheme.typography.labelSmall, color = SkyCyan)
                            }
                            Text("${if (lang == AppLanguage.ARABIC) offer.leagueNameAr else offer.leagueNameEn} • ${CareerEngine.formatMoney(offer.weeklySalary)}/w • Budget ${CareerEngine.formatMoney(offer.transferBudget)}", color = EmeraldFloodlight)
                            Text("🎯 ${if (lang == AppLanguage.ARABIC) offer.boardGoalAr else offer.boardGoalEn}", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { vm.acceptJobOffer(offer) }, modifier = Modifier.weight(1f)) { Text(L10n.text(lang, "قبول", "Accept")) }
                                OutlinedButton(onClick = { vm.rejectJobOffer(offer.id) }, modifier = Modifier.weight(1f)) { Text(L10n.text(lang, "رفض", "Decline")) }
                            }
                        }
                    }
                }
            }
            item {
                SectionHeader(
                    title = L10n.text(lang, "تقدم لوظيفة نادٍ حول العالم", "Global Club Job Directory"),
                    subtitle = L10n.text(lang, "تصفّح كل الأندية حسب الدوري وتأكد من مطابقة رخصتك التدريبية", "Filter clubs worldwide by league & check license eligibility")
                )
            }
            item {
                var jobSearch by remember { mutableStateOf("") }
                var selectedJobLeague by remember { mutableStateOf("ALL") }
                val filteredJobs = remember(career.clubs, career.activeClubId, jobSearch, selectedJobLeague) {
                    career.clubs.filter { c ->
                        c.id != career.activeClubId &&
                            (selectedJobLeague == "ALL" || c.leagueId == selectedJobLeague) &&
                            (jobSearch.isBlank() || c.nameEn.contains(jobSearch, ignoreCase = true) || c.nameAr.contains(jobSearch, ignoreCase = true))
                    }.sortedByDescending { it.reputation }.take(35)
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = jobSearch,
                        onValueChange = { jobSearch = it },
                        placeholder = { Text(L10n.text(lang, "ابحث عن أي نادٍ في العالم...", "Search any club worldwide...")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedJobLeague == "ALL",
                                onClick = { selectedJobLeague = "ALL" },
                                label = { Text(L10n.text(lang, "الكل", "All")) }
                            )
                        }
                        items(career.leagues, key = { "jl_${it.id}" }) { l ->
                            FilterChip(
                                selected = selectedJobLeague == l.id,
                                onClick = { selectedJobLeague = l.id },
                                label = { Text(if (lang == AppLanguage.ARABIC) l.nameAr else l.nameEn) }
                            )
                        }
                    }
                    filteredJobs.forEach { club ->
                        val leagueObj = career.leagues.firstOrNull { it.id == club.leagueId }
                        val reqDiff = club.reputation - (career.manager.license.maxClubRep + career.manager.reputation / 60)
                        val eligible = reqDiff <= 12
                        Card(
                            colors = CardDefaults.cardColors(containerColor = if (eligible) PitchCardElevated else PitchCard),
                            shape = RoundedCornerShape(12.dp),
                            border = if (eligible) BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.25f)) else null
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                ClubKitBadge(club.primaryColorHex, club.secondaryColorHex, club.kitPattern, club.shortName, size = 34.dp)
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(if (lang == AppLanguage.ARABIC) club.nameAr else club.nameEn, style = MaterialTheme.typography.titleMedium, color = ChalkWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${if (lang == AppLanguage.ARABIC) leagueObj?.nameAr ?: "" else leagueObj?.nameEn ?: ""} • Rep ${club.reputation} • ${CareerEngine.formatMoney(club.transferBudget)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (eligible) EmeraldFloodlight else MutedSlate,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                OutlinedButton(onClick = { vm.applyForVacantJob(club.id) }) {
                                    Text(
                                        if (eligible) L10n.text(lang, "✅ تقديم", "✅ Apply")
                                        else L10n.text(lang, "🔒 تقديم", "🔒 Try"),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Right: 48 National Teams + Call-up Squad Picker
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (activeNt != null) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = EmeraldDim)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("🌎 ${if (lang == AppLanguage.ARABIC) activeNt.nameAr else activeNt.nameEn} • Chemistry ${activeNt.chemistry}%", style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                            Text(L10n.text(lang, "استدعاء اللاعبين للمنتخب (${activeNt.squadPlayerIds.size}/26):", "National Team Call-Ups (${activeNt.squadPlayerIds.size}/26):"), color = ChalkWhite)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(career.players.sortedByDescending { it.overall }.take(15)) { p ->
                                    val called = p.id in activeNt.squadPlayerIds
                                    FilterChip(selected = called, onClick = { vm.callUpNationalPlayer(p.id) }, label = { Text("${p.name.substringAfterLast(" ")} (${p.overall})") })
                                }
                            }
                        }
                    }
                }
            }
            item { SectionHeader(title = L10n.text(lang, "المنتخبات الوطنية (48 منتخباً)", "48 National Teams")) }
            items(career.nationalTeams, key = { it.id }) { nt ->
                Card(colors = CardDefaults.cardColors(containerColor = PitchCard)) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("#${nt.fifaRank}", color = ChampionshipGold, modifier = Modifier.width(34.dp))
                        Text("${if (lang == AppLanguage.ARABIC) nt.nameAr else nt.nameEn} (${nt.overallRating})", color = ChalkWhite, modifier = Modifier.weight(1f))
                        Button(onClick = {
                            vm.acceptJobOffer(
                                JobOffer("nt_${nt.id}", nt.id, nt.nameAr, nt.nameEn, "World Cup", "World Cup", nt.nameEn,
                                    nt.overallRating, 15_000L, 0L, 0L, "Win the World Cup", "Win the World Cup", 4, CoachingLicense.NONE, isNationalTeam = true)
                            )
                        }) {
                            Text(if (nt.isUserManaged) "Active" else L10n.text(lang, "تدريب", "Coach"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldLeaguesTab(lang: AppLanguage, career: CareerSaveState, vm: GameViewModel, onNavigateToMatch: () -> Unit) {
    var selectedLeagueId by remember { mutableStateOf(career.clubs.firstOrNull { it.id == career.activeClubId }?.leagueId ?: career.leagues.first().id) }
    val league = remember(career.leagues, selectedLeagueId) {
        career.leagues.firstOrNull { it.id == selectedLeagueId } ?: career.leagues.first()
    }
    val clubMap = remember(career.clubs) { career.clubs.associateBy { it.id } }
    var inspectScorer by remember { mutableStateOf<Player?>(null) }
    var negotiateScorer by remember { mutableStateOf<Player?>(null) }

    if (inspectScorer != null) {
        PlayerProfileDialog(
            lang = lang,
            player = inspectScorer!!,
            career = career,
            vm = vm,
            onOpenTransferNegotiation = { negotiateScorer = it },
            onDismiss = { inspectScorer = null }
        )
    }
    if (negotiateScorer != null) {
        TransferNegotiationDialog(
            lang = lang,
            player = negotiateScorer!!,
            career = career,
            vm = vm,
            onCompleted = { negotiateScorer = null },
            onDismiss = { negotiateScorer = null }
        )
    }

    Row(modifier = Modifier.fillMaxSize().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        // Left: Global Leagues Broadcast Standings Table
        LazyColumn(modifier = Modifier.weight(1.35f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(career.leagues) { l ->
                        FilterChip(selected = l.id == league.id, onClick = { selectedLeagueId = l.id },
                            label = { Text("${if (lang == AppLanguage.ARABIC) l.nameAr else l.nameEn} (T${l.tier})") })
                    }
                }
            }
            item {
                Surface(color = PitchSurface, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, PitchBorder)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("#", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(24.dp))
                        Text(L10n.text(lang, "النادي", "Club"), style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.weight(1f))
                        Text("P", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(24.dp))
                        Text("W", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(24.dp))
                        Text("D", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(24.dp))
                        Text("L", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(24.dp))
                        Text("GD", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(32.dp))
                        Text("Pts", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold, modifier = Modifier.width(30.dp))
                    }
                }
            }
            items(league.standings.indices.toList()) { idx ->
                val row = league.standings[idx]
                val club = clubMap[row.clubId]
                val isUser = row.clubId == career.activeClubId
                val zoneColor = when {
                    idx == 0 -> ChampionshipGold
                    idx < league.promotionSpots -> EmeraldFloodlight
                    idx >= league.standings.size - league.relegationSpots && league.relegationSpots > 0 -> CrimsonRed
                    else -> MutedSlate
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (isUser) EmeraldDim else PitchCard),
                    border = if (isUser) BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.65f)) else null,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${idx + 1}", color = zoneColor, style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(24.dp))
                        if (club != null) {
                            ClubKitBadge(club.primaryColorHex, club.secondaryColorHex, club.kitPattern, club.shortName, size = 24.dp)
                            Spacer(Modifier.width(7.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                if (lang == AppLanguage.ARABIC) club?.nameAr ?: "" else club?.nameEn ?: "",
                                color = if (isUser) ChampionshipGold else ChalkWhite,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (row.form.isNotEmpty()) {
                                FormStrip(row.form.takeLast(5))
                            }
                        }
                        Text("${row.played}", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(24.dp))
                        Text("${row.won}", style = MaterialTheme.typography.labelSmall, color = EmeraldFloodlight, modifier = Modifier.width(24.dp))
                        Text("${row.drawn}", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(24.dp))
                        Text("${row.lost}", style = MaterialTheme.typography.labelSmall, color = CrimsonRed, modifier = Modifier.width(24.dp))
                        Text(
                            "${if (row.goalDifference > 0) "+" else ""}${row.goalDifference}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SkyCyan,
                            modifier = Modifier.width(32.dp)
                        )
                        Text("${row.points}", style = MaterialTheme.typography.labelLarge, color = ChampionshipGold, modifier = Modifier.width(30.dp))
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 2.dp)) {
                    Text(L10n.text(lang, "🥇 البطل", "🥇 Champion"), style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                    Text(L10n.text(lang, "🟢 صعود/تأهل", "🟢 Promo / Cont."), style = MaterialTheme.typography.labelSmall, color = EmeraldFloodlight)
                    if (league.relegationSpots > 0) {
                        Text(L10n.text(lang, "🔴 هبوط", "🔴 Relegation"), style = MaterialTheme.typography.labelSmall, color = CrimsonRed)
                    }
                }
            }
        }

        // Right: Toggle between Playable Cups/Scorers and Global Ballon d'Or & Golden Boot Race
        var rightTab by remember { mutableIntStateOf(0) }
        val leagueScorers = remember(career.players, league.clubIds) {
            career.players
                .filter { it.clubId in league.clubIds && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
                .sortedByDescending { it.seasonGoals * 3 + it.seasonAssists }
                .take(5)
        }
        val ballonDorRace = remember(career.players, career.clubs) {
            career.players
                .filter { !it.isRetired && !it.isLegendCard && it.clubId != "LEGENDS_POOL" && it.clubId != "FREE_AGENT" && it.youthTier == YouthTier.FIRST_TEAM }
                .sortedByDescending { p ->
                    val clubRep = clubMap[p.clubId]?.reputation ?: 50
                    p.overall * 3 + p.seasonGoals * 4 + p.seasonAssists * 3 + (p.averageMatchRating * 10f).toInt() + clubRep / 2
                }
                .take(8)
        }
        val globalGoldenBoot = remember(career.players) {
            career.players
                .filter { !it.isRetired && !it.isLegendCard && it.clubId != "LEGENDS_POOL" && it.youthTier == YouthTier.FIRST_TEAM }
                .sortedByDescending { it.seasonGoals * 100 + it.seasonAssists * 10 + it.overall }
                .take(5)
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = rightTab == 0,
                        onClick = { rightTab = 0 },
                        label = { Text(L10n.text(lang, "🏆 الكؤوس والدوري", "🏆 Cups & League")) }
                    )
                    FilterChip(
                        selected = rightTab == 1,
                        onClick = { rightTab = 1 },
                        label = { Text(L10n.text(lang, "🥇 الكرة الذهبية والحذاء", "🥇 Ballon d'Or Race")) }
                    )
                }
            }

            if (rightTab == 0) {
                item { SectionHeader(title = L10n.text(lang, "البطولات والكؤوس الإقصائية", "Knockout Cups & World Finals")) }
                val cups = listOf(
                    Triple("DOMESTIC_CUP", L10n.text(lang, "الكأس المحلي والسوبر", "Domestic Cup & Super Cup"), "$1.2M Prize"),
                    Triple("CONTINENTAL", L10n.text(lang, "دوري الأبطال القاري", "Continental Champions League"), "$6.5M Prize"),
                    Triple("CLUB_WC", L10n.text(lang, "كأس العالم للأندية (32 فريق)", "32-Team FIFA Club World Cup"), "$12M Prize"),
                    Triple("WORLD_CUP", L10n.text(lang, "كأس العالم للمنتخبات (48 منتخب)", "48-Team FIFA World Cup"), "Statue + Legend")
                )
                items(cups) { (cupType, title, sub) ->
                    val stage = TournamentActions.currentStageFor(career, cupType)
                    val stageShort = when (stage) {
                        "Quarter-Final" -> "QF"
                        "Semi-Final" -> "SF"
                        else -> "FINAL"
                    }
                    val stageDisplay = if (lang == AppLanguage.ARABIC) TournamentActions.stageLabelAr(stage) else stage
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                        shape = RoundedCornerShape(14.dp),
                        border = if (stage == "Final") BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.6f)) else null
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleMedium, color = ChalkWhite)
                                Text("$stageDisplay • $sub", style = MaterialTheme.typography.bodyMedium, color = if (stage == "Final") ChampionshipGold else SkyCyan)
                            }
                            Button(onClick = { vm.startCupMatch(cupType); onNavigateToMatch() }) {
                                Text(L10n.text(lang, "العب ($stageShort)", "Play ($stageShort)"))
                            }
                        }
                    }
                }

                item { SectionHeader(title = L10n.text(lang, "⚽ هدافو ${league.nameAr}", "⚽ Top Scorers & Assists")) }
                items(leagueScorers, key = { "sc_${it.id}" }) { sp ->
                    val spClub = clubMap[sp.clubId]
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().clickable { inspectScorer = sp }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            PlayerAvatarPortrait(
                                player = sp,
                                primaryClubHex = spClub?.primaryColorHex ?: 0xFF1E293B,
                                secondaryClubHex = spClub?.secondaryColorHex ?: 0xFFF5B82E,
                                size = 34.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sp.name, color = ChalkWhite, maxLines = 1)
                                Text(if (lang == AppLanguage.ARABIC) spClub?.nameAr ?: "" else spClub?.nameEn ?: "", style = MaterialTheme.typography.labelSmall, color = MutedSlate, maxLines = 1)
                            }
                            Text("${sp.seasonGoals}G  •  ${sp.seasonAssists}A", style = MaterialTheme.typography.labelSmall, color = EmeraldFloodlight)
                        }
                    }
                }

                if (career.seasonAwards.isNotEmpty()) {
                    item { SectionHeader(title = L10n.text(lang, "🏅 جوائز المواسم", "🏅 Season Awards")) }
                    items(career.seasonAwards.takeLast(3)) { aw ->
                        Card(colors = CardDefaults.cardColors(containerColor = PitchCardElevated), shape = RoundedCornerShape(10.dp)) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("S${aw.season} • ${aw.leagueName}", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                                Text("Best: ${aw.bestPlayer} | Coach: ${aw.bestManager}", style = MaterialTheme.typography.bodyMedium, color = ChalkWhite)
                            }
                        }
                    }
                }
            } else {
                item {
                    SectionHeader(
                        title = L10n.text(lang, "🥇 سباق الكرة الذهبية العالمي", "🥇 Global Ballon d'Or Power Ranking"),
                        subtitle = L10n.text(lang, "اضغط على أي نجم لفتح ملفه والتفاوض", "Tap any contender to inspect & negotiate")
                    )
                }
                items(ballonDorRace.indices.toList(), key = { "bdo_${ballonDorRace[it].id}" }) { idx ->
                    val p = ballonDorRace[idx]
                    val pClub = clubMap[p.clubId]
                    val medal = when (idx) {
                        0 -> "🥇"
                        1 -> "🥈"
                        2 -> "🥉"
                        else -> "#${idx + 1}"
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (idx == 0) EmeraldDim else PitchCardElevated),
                        border = if (idx == 0) BorderStroke(1.dp, ChampionshipGold) else null,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().clickable { inspectScorer = p }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(medal, style = MaterialTheme.typography.titleMedium, color = ChampionshipGold, modifier = Modifier.width(34.dp))
                            PlayerAvatarPortrait(
                                player = p,
                                primaryClubHex = pClub?.primaryColorHex ?: 0xFF1E293B,
                                secondaryClubHex = pClub?.secondaryColorHex ?: 0xFFF5B82E,
                                size = 36.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${p.name} ${nationalityFlagCode(p.nationality)}", style = MaterialTheme.typography.titleMedium, color = ChalkWhite, maxLines = 1)
                                Text(
                                    "${if (lang == AppLanguage.ARABIC) pClub?.nameAr ?: "" else pClub?.nameEn ?: ""} • OVR ${p.overall}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate,
                                    maxLines = 1
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${p.seasonGoals}G ${p.seasonAssists}A", style = MaterialTheme.typography.labelSmall, color = EmeraldFloodlight)
                                Text("★ ${String.format("%.1f", p.averageMatchRating)}", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                            }
                        }
                    }
                }

                item { SectionHeader(title = L10n.text(lang, "👟 سباق الحذاء الذهبي العالمي", "👟 World Golden Boot Race")) }
                items(globalGoldenBoot.indices.toList(), key = { "gb_${globalGoldenBoot[it].id}" }) { idx ->
                    val sp = globalGoldenBoot[idx]
                    val spClub = clubMap[sp.clubId]
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().clickable { inspectScorer = sp }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("#${idx + 1}", style = MaterialTheme.typography.labelLarge, color = ChampionshipGold, modifier = Modifier.width(28.dp))
                            PlayerAvatarPortrait(
                                player = sp,
                                primaryClubHex = spClub?.primaryColorHex ?: 0xFF1E293B,
                                secondaryClubHex = spClub?.secondaryColorHex ?: 0xFFF5B82E,
                                size = 32.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sp.name, color = ChalkWhite, maxLines = 1)
                                Text(if (lang == AppLanguage.ARABIC) spClub?.nameAr ?: "" else spClub?.nameEn ?: "", style = MaterialTheme.typography.labelSmall, color = MutedSlate, maxLines = 1)
                            }
                            Text("${sp.seasonGoals} ⚽  (${sp.seasonAssists}A)", style = MaterialTheme.typography.labelLarge, color = EmeraldFloodlight)
                        }
                    }
                }
            }
        }
    }
}
