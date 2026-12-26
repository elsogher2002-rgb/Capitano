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
import androidx.compose.ui.text.font.FontWeight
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

    AdaptiveTwoPane(
        firstLabel = L10n.text(lang, "الكشافة", "Scouts"),
        secondLabel = L10n.text(lang, "التقارير", "Reports"),
        firstWeight = 1f,
        secondWeight = 1.2f,
        firstContent = { firstMod ->
        LazyColumn(modifier = firstMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
        },
        secondContent = { secondMod ->
        LazyColumn(modifier = secondMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
    )
}

@Composable
private fun JobsAndNationalTeamsTab(lang: AppLanguage, career: CareerSaveState, vm: GameViewModel) {
    val activeNt = career.nationalTeams.firstOrNull { it.id == career.activeNationalTeamId }
    val activeClub = career.clubs.firstOrNull { it.id == career.activeClubId }
    var showResignConfirm by remember { mutableStateOf(false) }

    if (showResignConfirm && activeClub != null) {
        AlertDialog(
            onDismissRequest = { showResignConfirm = false },
            title = { Text(L10n.text(lang, "تقديم الاستقالة", "Resign From Club")) },
            text = {
                Text(
                    L10n.text(
                        lang,
                        "هل أنت متأكد أنك تريد الاستقالة من تدريب ${activeClub.nameAr}؟ ستصبح مدرباً حراً وتصلك عروض أندية جديدة فوراً.",
                        "Are you sure you want to resign from ${activeClub.nameEn}? You will become a free agent and receive new club offers immediately."
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResignConfirm = false
                        vm.resignFromClub()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed, contentColor = ChalkWhite)
                ) {
                    Text(L10n.text(lang, "تأكيد الاستقالة", "Confirm Resign"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResignConfirm = false }) {
                    Text(L10n.text(lang, "إلغاء", "Cancel"))
                }
            }
        )
    }

    AdaptiveTwoPane(
        firstLabel = L10n.text(lang, "العروض", "Offers"),
        secondLabel = L10n.text(lang, "المنتخبات", "National"),
        firstWeight = 1f,
        secondWeight = 1f,
        firstContent = { firstMod ->
        LazyColumn(modifier = firstMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (activeClub != null) {
                item {
                    OutlinedButton(
                        onClick = { showResignConfirm = true },
                        border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            L10n.text(
                                lang,
                                "تقديم استقالة من ${activeClub.nameAr}",
                                "Resign from ${activeClub.nameEn}"
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            item {
                SectionHeader(
                    title = L10n.text(lang, "العروض الرسمية المقدمة لك (${career.pendingJobOffers.size}/2)", "Incoming Job Offers (${career.pendingJobOffers.size}/2)"),
                    subtitle = L10n.text(lang, "عروض الموسم: ${career.offersReceivedThisSeason}/2 • الرفض بدون خصم", "Season Offers: ${career.offersReceivedThisSeason}/2 • Zero penalty on decline")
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
                                "العروض تصل في أول الموسم أو منتصف الموسم (يناير W16–W19) فقط — ويمكنك تقديم الاستقالة أو التقدم لأي نادٍ متاح أدناه.",
                                "Offers arrive only at Start of Season or Mid-Season (Jan W16–W19) — or resign / apply to a club below."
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
        },
        secondContent = { secondMod ->
        LazyColumn(modifier = secondMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
    )
}

@Composable
private fun WorldLeaguesTab(lang: AppLanguage, career: CareerSaveState, vm: GameViewModel, onNavigateToMatch: () -> Unit) {
    var selectedLeagueId by remember { mutableStateOf(career.clubs.firstOrNull { it.id == career.activeClubId }?.leagueId ?: career.leagues.first().id) }
    val league = remember(career.leagues, selectedLeagueId) {
        career.leagues.firstOrNull { it.id == selectedLeagueId } ?: career.leagues.first()
    }
    val clubMap = remember(career.clubs) { career.clubs.associateBy { it.id } }
    var leftViewTab by remember { mutableIntStateOf(0) } // 0 = Table, 1 = Fixtures & Results
    var leaderFilter by remember { mutableIntStateOf(0) } // 0 = Goals, 1 = Assists, 2 = Rating, 3 = Clean Sheets
    var inspectClub by remember { mutableStateOf<Club?>(null) }
    var inspectScorer by remember { mutableStateOf<Player?>(null) }
    var negotiateScorer by remember { mutableStateOf<Player?>(null) }

    if (inspectClub != null) {
        ClubOverviewDialog(
            lang = lang,
            club = inspectClub!!,
            league = career.leagues.firstOrNull { it.id == inspectClub!!.leagueId },
            career = career,
            onInspectPlayer = { p ->
                inspectClub = null
                inspectScorer = p
            },
            onDismiss = { inspectClub = null }
        )
    }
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

    AdaptiveTwoPane(
        firstLabel = L10n.text(lang, "الترتيب", "Table"),
        secondLabel = L10n.text(lang, "البطولات", "Awards"),
        firstWeight = 1.35f,
        secondWeight = 1f,
        firstContent = { firstMod ->
        val leagueFixtures = remember(career.fixtures, league.id) {
            career.fixtures
                .filter { it.competitionId == league.id }
                .sortedWith(compareBy<Fixture> { it.isPlayed }.thenBy { if (it.isPlayed) -it.matchday else it.matchday })
                .take(40)
        }
        LazyColumn(modifier = firstMod, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(career.leagues) { l ->
                        FilterChip(
                            selected = l.id == league.id,
                            onClick = { selectedLeagueId = l.id },
                            label = {
                                Text("${nationalityFlagCode(l.country)} ${if (lang == AppLanguage.ARABIC) l.nameAr else l.nameEn}")
                            }
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = leftViewTab == 0,
                        onClick = { leftViewTab = 0 },
                        leadingIcon = { Icon(Icons.Default.FormatListNumbered, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(L10n.text(lang, "الترتيب", "Standings")) }
                    )
                    FilterChip(
                        selected = leftViewTab == 1,
                        onClick = { leftViewTab = 1 },
                        leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(L10n.text(lang, "النتائج والجدول", "Fixtures & Results")) }
                    )
                }
            }
            item {
                val leaderRow = league.standings.firstOrNull()
                val leaderClub = leaderRow?.let { clubMap[it.clubId] }
                val totalGoals = remember(league.standings) { league.standings.sumOf { it.goalsFor } }
                Surface(
                    color = PitchCardElevated,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(Color(0xFF0E2920), PitchCardElevated)))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                if (lang == AppLanguage.ARABIC) league.nameAr else league.nameEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = ChalkWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                if (leaderClub != null) L10n.text(
                                    lang,
                                    "المتصدر: ${leaderClub.nameAr} (${leaderRow.points} نقطة) • اضغط على نادٍ لعرض قائمته",
                                    "Leader: ${leaderClub.nameEn} (${leaderRow.points} pts) • Tap a club for squad"
                                ) else L10n.text(lang, "الموسم ${career.seasonNumber}", "Season ${career.seasonNumber}"),
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampionshipGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            color = PitchObsidian.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(L10n.text(lang, "الأهداف", "Goals"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                Text(
                                    "$totalGoals",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = EmeraldFloodlight,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
            if (leftViewTab == 0) {
                item {
                    Surface(color = PitchSurface, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 10.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("#", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(22.dp))
                            Text(L10n.text(lang, "النادي", "Club"), style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.weight(1f))
                            Text("P", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(24.dp))
                            Text("W", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(24.dp))
                            Text("D", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(22.dp))
                            Text("L", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(22.dp))
                            Text("GD", style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(34.dp))
                            Text("Pts", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold, fontWeight = FontWeight.Bold, modifier = Modifier.width(30.dp))
                        }
                    }
                }
                items(league.standings.indices.toList()) { idx ->
                    val row = league.standings[idx]
                    val club = clubMap[row.clubId]
                    val isUser = row.clubId == career.activeClubId
                    val zoneColor = when {
                        idx == 0 -> ChampionshipGold
                        idx < league.promotionSpots || idx < 4 -> EmeraldFloodlight
                        idx >= league.standings.size - league.relegationSpots && league.relegationSpots > 0 -> CrimsonRed
                        else -> Color.Transparent
                    }
                    val rankColor = if (zoneColor == Color.Transparent) MutedSlate else zoneColor
                    Surface(
                        color = if (isUser) EmeraldDim.copy(alpha = 0.85f) else PitchCard,
                        border = if (isUser) BorderStroke(1.2.dp, ChampionshipGold.copy(alpha = 0.7f)) else BorderStroke(0.8.dp, Color.White.copy(alpha = 0.05f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = club != null) { inspectClub = club }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(zoneColor))
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${idx + 1}",
                                    color = rankColor,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(22.dp)
                                )
                                if (club != null) {
                                    ClubKitBadge(club.primaryColorHex, club.secondaryColorHex, club.kitPattern, club.shortName, size = 26.dp)
                                    Spacer(Modifier.width(7.dp))
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        if (lang == AppLanguage.ARABIC) club?.nameAr ?: "" else club?.nameEn ?: "",
                                        color = if (isUser) ChampionshipGold else ChalkWhite,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isUser || idx == 0) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (row.form.isNotEmpty()) {
                                        FormStrip(row.form.takeLast(5))
                                    }
                                }
                                Text("${row.played}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MutedSlate, modifier = Modifier.width(24.dp))
                                Text("${row.won}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = EmeraldFloodlight, modifier = Modifier.width(24.dp))
                                Text("${row.drawn}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = MutedSlate, modifier = Modifier.width(22.dp))
                                Text("${row.lost}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = CrimsonRed, modifier = Modifier.width(22.dp))
                                Text(
                                    "${if (row.goalDifference > 0) "+" else ""}${row.goalDifference}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = SkyCyan,
                                    modifier = Modifier.width(34.dp)
                                )
                                Text(
                                    "${row.points}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = ChampionshipGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.width(30.dp)
                                )
                            }
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(ChampionshipGold))
                            Text(L10n.text(lang, "البطل", "Champion"), style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(EmeraldFloodlight))
                            Text(L10n.text(lang, "قاري / تأهل", "Continental"), style = MaterialTheme.typography.labelSmall, color = EmeraldFloodlight)
                        }
                        if (league.relegationSpots > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(CrimsonRed))
                                Text(L10n.text(lang, "هبوط", "Relegation"), style = MaterialTheme.typography.labelSmall, color = CrimsonRed)
                            }
                        }
                    }
                }
            } else {
                if (leagueFixtures.isEmpty()) {
                    item {
                        Surface(
                            color = PitchCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MutedSlate, modifier = Modifier.size(28.dp))
                                Text(
                                    L10n.text(lang, "جدول هذا الدوري يُولّد عند انتقالك إليه أو بداية الموسم.", "Fixtures generate when active or next season starts."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlate
                                )
                            }
                        }
                    }
                } else {
                    items(leagueFixtures, key = { it.id }) { fx ->
                        val hc = clubMap[fx.homeClubId]
                        val ac = clubMap[fx.awayClubId]
                        val involvesUser = fx.homeClubId == career.activeClubId || fx.awayClubId == career.activeClubId
                        Surface(
                            color = if (involvesUser) EmeraldDim.copy(alpha = 0.65f) else PitchCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (fx.isDerby || involvesUser) 1.dp else 0.8.dp,
                                color = if (fx.isDerby) ChampionshipGold.copy(alpha = 0.55f) else if (involvesUser) EmeraldFloodlight.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.06f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = PitchObsidian,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        "MD${fx.matchday}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = if (fx.isDerby) ChampionshipGold else MutedSlate,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier.weight(1f).clickable(enabled = hc != null) { inspectClub = hc },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        if (lang == AppLanguage.ARABIC) hc?.nameAr ?: "" else hc?.nameEn ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ChalkWhite,
                                        fontWeight = if (fx.homeClubId == career.activeClubId) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (hc != null) {
                                        Spacer(Modifier.width(5.dp))
                                        ClubKitBadge(hc.primaryColorHex, hc.secondaryColorHex, hc.kitPattern, hc.shortName, size = 22.dp)
                                    }
                                }
                                Surface(
                                    color = if (fx.isPlayed) PitchCardElevated else PitchObsidian,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, if (fx.isPlayed) EmeraldFloodlight.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.08f))
                                ) {
                                    Text(
                                        if (fx.isPlayed) "${fx.homeScore ?: 0} - ${fx.awayScore ?: 0}" else "vs",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = if (fx.isPlayed) ChampionshipGold else MutedSlate,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier.weight(1f).clickable(enabled = ac != null) { inspectClub = ac },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    if (ac != null) {
                                        ClubKitBadge(ac.primaryColorHex, ac.secondaryColorHex, ac.kitPattern, ac.shortName, size = 22.dp)
                                        Spacer(Modifier.width(5.dp))
                                    }
                                    Text(
                                        if (lang == AppLanguage.ARABIC) ac?.nameAr ?: "" else ac?.nameEn ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ChalkWhite,
                                        fontWeight = if (fx.awayClubId == career.activeClubId) FontWeight.Bold else FontWeight.Medium,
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
        },
        secondContent = { secondMod ->
        var rightTab by remember { mutableIntStateOf(0) }
        val leaguePlayers = remember(career.players, league.clubIds) {
            career.players.filter { it.clubId in league.clubIds && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
        }
        val leagueLeaders = remember(leaguePlayers, leaderFilter) {
            when (leaderFilter) {
                1 -> leaguePlayers.sortedByDescending { it.seasonAssists * 100 + it.passing }.take(6)
                2 -> leaguePlayers.sortedByDescending { (it.averageMatchRating * 100).toInt() + it.overall }.take(6)
                3 -> leaguePlayers.filter { it.position == Position.GK }
                    .sortedByDescending { it.seasonCleanSheets * 100 + it.overall }.take(6)
                else -> leaguePlayers.sortedByDescending { it.seasonGoals * 100 + it.seasonAssists * 10 + it.overall }.take(6)
            }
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

        LazyColumn(modifier = secondMod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    val isFinal = stage == "Final"
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = if (isFinal) 1.4.dp else 1.dp,
                            color = if (isFinal) ChampionshipGold.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.07f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isFinal) Brush.horizontalGradient(listOf(GoldContainer.copy(alpha = 0.55f), PitchCardElevated))
                                    else Brush.horizontalGradient(listOf(PitchCardElevated, PitchCard))
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                if (isFinal) {
                                    LivePulseBadge(label = stageDisplay, dotColor = ChampionshipGold)
                                }
                                Text(title, style = MaterialTheme.typography.titleSmall, color = ChalkWhite, fontWeight = FontWeight.Bold)
                                Text(
                                    if (isFinal) sub else "$stageDisplay • $sub",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isFinal) ChampionshipGold else SkyCyan
                                )
                            }
                            Button(
                                onClick = { vm.startCupMatch(cupType); onNavigateToMatch() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isFinal) ChampionshipGold else EmeraldFloodlight,
                                    contentColor = Color(0xFF0A120D)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(L10n.text(lang, "العب ($stageShort)", "Play ($stageShort)"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = L10n.text(lang, "متصدرو ${league.nameAr}", "Leaders — ${league.nameEn}")
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            0 to L10n.text(lang, "الهدافون", "Goals"),
                            1 to L10n.text(lang, "الصناعة", "Assists"),
                            2 to L10n.text(lang, "التقييم", "Rating"),
                            3 to L10n.text(lang, "كلين شيت", "Clean Sheets")
                        ).forEach { (idx, lbl) ->
                            item {
                                FilterChip(
                                    selected = leaderFilter == idx,
                                    onClick = { leaderFilter = idx },
                                    label = { Text(lbl, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
                items(leagueLeaders, key = { "sc_${leaderFilter}_${it.id}" }) { sp ->
                    val spClub = clubMap[sp.clubId]
                    val statBadge = when (leaderFilter) {
                        1 -> "${sp.seasonAssists} A"
                        2 -> "★ ${String.format("%.1f", sp.averageMatchRating)}"
                        3 -> "${sp.seasonCleanSheets} CS"
                        else -> "${sp.seasonGoals}G • ${sp.seasonAssists}A"
                    }
                    val statColor = when (leaderFilter) {
                        1 -> SkyCyan
                        2 -> ChampionshipGold
                        3 -> EmeraldFloodlight
                        else -> EmeraldFloodlight
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.05f)),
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
                                Text(sp.name, color = ChalkWhite, maxLines = 1, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${if (lang == AppLanguage.ARABIC) spClub?.nameAr ?: "" else spClub?.nameEn ?: ""} • ${sp.position.code} ${sp.overall}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate,
                                    maxLines = 1
                                )
                            }
                            Text(
                                statBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = statColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (career.seasonAwards.isNotEmpty()) {
                    item { SectionHeader(title = L10n.text(lang, "جوائز المواسم", "Season Awards")) }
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
                        title = L10n.text(lang, "سباق الكرة الذهبية العالمي", "Global Ballon d'Or Power Ranking"),
                        subtitle = L10n.text(lang, "اضغط على أي نجم لفتح ملفه والتفاوض", "Tap any contender to inspect & negotiate")
                    )
                }
                if (ballonDorRace.size >= 3) {
                    item {
                        val first = ballonDorRace[0]
                        val second = ballonDorRace[1]
                        val third = ballonDorRace[2]
                        Surface(
                            color = PitchCardElevated,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.verticalGradient(listOf(GoldContainer.copy(alpha = 0.45f), PitchCard)))
                                    .padding(horizontal = 10.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                listOf(Triple(second, 2, Color(0xFFCBD5E1)), Triple(first, 1, ChampionshipGold), Triple(third, 3, Color(0xFFD97706)))
                                    .forEach { (cand, rank, medalCol) ->
                                        val cClub = clubMap[cand.clubId]
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { inspectScorer = cand }
                                                .padding(4.dp)
                                        ) {
                                            Surface(
                                                color = medalCol.copy(alpha = 0.22f),
                                                shape = RoundedCornerShape(999.dp),
                                                border = BorderStroke(1.dp, medalCol)
                                            ) {
                                                Text(
                                                    "#$rank",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                                    color = medalCol,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                            PlayerAvatarPortrait(
                                                player = cand,
                                                primaryClubHex = cClub?.primaryColorHex ?: 0xFF1E293B,
                                                secondaryClubHex = cClub?.secondaryColorHex ?: 0xFFF5B82E,
                                                size = if (rank == 1) 56.dp else 44.dp
                                            )
                                            Text(
                                                cand.name.substringAfterLast(" "),
                                                style = if (rank == 1) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelMedium,
                                                color = if (rank == 1) ChampionshipGold else ChalkWhite,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                "${cand.seasonGoals}G ${cand.seasonAssists}A",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                                color = EmeraldFloodlight
                                            )
                                        }
                                    }
                            }
                        }
                    }
                }
                items(ballonDorRace.indices.toList(), key = { "bdo_${ballonDorRace[it].id}" }) { idx ->
                    val p = ballonDorRace[idx]
                    val pClub = clubMap[p.clubId]
                    val medal = when (idx) {
                        0 -> "#1"
                        1 -> "#2"
                        2 -> "#3"
                        else -> "#${idx + 1}"
                    }
                    val rankCol = when (idx) {
                        0 -> ChampionshipGold
                        1 -> Color(0xFFCBD5E1)
                        2 -> Color(0xFFD97706)
                        else -> MutedSlate
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (idx == 0) EmeraldDim else PitchCardElevated),
                        border = if (idx == 0) BorderStroke(1.dp, ChampionshipGold) else BorderStroke(0.8.dp, Color.White.copy(alpha = 0.05f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().clickable { inspectScorer = p }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                medal,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = rankCol,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.width(34.dp)
                            )
                            PlayerAvatarPortrait(
                                player = p,
                                primaryClubHex = pClub?.primaryColorHex ?: 0xFF1E293B,
                                secondaryClubHex = pClub?.secondaryColorHex ?: 0xFFF5B82E,
                                size = 36.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${p.name} ${nationalityFlagCode(p.nationality)}", style = MaterialTheme.typography.titleSmall, color = ChalkWhite, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(
                                    "${if (lang == AppLanguage.ARABIC) pClub?.nameAr ?: "" else pClub?.nameEn ?: ""} • OVR ${p.overall}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate,
                                    maxLines = 1
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${p.seasonGoals}G ${p.seasonAssists}A", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = EmeraldFloodlight)
                                Text("★ ${String.format("%.1f", p.averageMatchRating)}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = ChampionshipGold)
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
    )
}

@Composable
private fun ClubOverviewDialog(
    lang: AppLanguage,
    club: Club,
    league: League?,
    career: CareerSaveState,
    onInspectPlayer: (Player) -> Unit,
    onDismiss: () -> Unit
) {
    val squad = remember(career.players, club.id) {
        career.players
            .filter { it.clubId == club.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
            .sortedByDescending { it.overall }
    }
    val avgOvr = if (squad.isNotEmpty()) squad.map { it.overall }.average().toInt() else club.reputation
    val totalVal = remember(squad) { squad.sumOf { it.marketValue } }
    val standingRow = remember(league, club.id) { league?.standings?.firstOrNull { it.clubId == club.id } }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchCardElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClubKitBadge(club.primaryColorHex, club.secondaryColorHex, club.kitPattern, club.shortName, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (lang == AppLanguage.ARABIC) club.nameAr else club.nameEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = ChalkWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${nationalityFlagCode(club.country)} ${if (lang == AppLanguage.ARABIC) league?.nameAr ?: club.country else league?.nameEn ?: club.country}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampionshipGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 430.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetricPill(L10n.text(lang, "القوة", "OVR"), "$avgOvr", ChampionshipGold, Modifier.weight(1f))
                    MetricPill(L10n.text(lang, "السمعة", "REP"), "${club.reputation}", SkyCyan, Modifier.weight(1f))
                    MetricPill(L10n.text(lang, "القيمة", "Value"), CareerEngine.formatMoney(totalVal), EmeraldFloodlight, Modifier.weight(1.2f))
                }
                Surface(
                    color = PitchObsidian.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            "${L10n.text(lang, "المدرب:", "Coach:")} ${club.aiManagerName} • ${if (lang == AppLanguage.ARABIC) club.aiManagerStyle.labelAr else club.aiManagerStyle.labelEn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChalkWhite
                        )
                        Text(
                            "${club.stadiumName} (${club.stadiumCapacity}) • ${L10n.text(lang, "الميزانية:", "Budget:")} ${CareerEngine.formatMoney(club.transferBudget)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MutedSlate
                        )
                        if (standingRow != null && standingRow.form.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(L10n.text(lang, "الأداء:", "Form:"), style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                                FormStrip(standingRow.form.takeLast(5))
                            }
                        }
                    }
                }
                Text(
                    L10n.text(lang, "قائمة الفريق (${squad.size}) — اضغط على لاعب للتفاوض", "Squad (${squad.size}) — Tap player to inspect"),
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldFloodlight
                )
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(squad, key = { "club_sq_${it.id}" }) { p ->
                        Surface(
                            color = PitchCard,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.06f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onInspectPlayer(p) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PlayerRatingBadge(p)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${p.name} ${nationalityFlagCode(p.nationality)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ChalkWhite,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${p.age}y • ${p.seasonGoals}G ${p.seasonAssists}A • ${CareerEngine.formatMoney(p.marketValue)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = MutedSlate
                                    )
                                }
                                Text(
                                    "POT ${p.potential}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = SkyCyan
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(L10n.text(lang, "إغلاق", "Close"), color = ChampionshipGold)
            }
        }
    )
}

