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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.*
import com.example.engine.CareerEngine
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.SponsorAdHelper
import com.example.viewmodel.GameViewModel

@Composable
fun ClubExtrasScreen(
    lang: AppLanguage,
    visualTheme: AppVisualTheme,
    career: CareerSaveState,
    vm: GameViewModel,
    onExitToMenu: () -> Unit,
    onNavigateToMatch: () -> Unit = {}
) {
    var tab by remember { mutableIntStateOf(0) }
    val activeClub = remember(career.clubs, career.activeClubId) { career.clubs.firstOrNull { it.id == career.activeClubId } }
    val tabs = listOf(
        L10n.text(lang, "المالية والرعاة", "Finances & Sponsors"),
        L10n.text(lang, "الاستاد والمنشآت", "Stadium & Facilities"),
        L10n.text(lang, "المتحف والأساطير", "Museum & Legacy")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CapitanoScreenHeader(
            lang = lang,
            sectionTitle = when (tab) {
                0 -> L10n.text(lang, "الإدارة المالية والرعاية", "Finances & Boardroom")
                1 -> L10n.text(lang, "الاستاد والمدينة الرياضية", "Stadium & Infrastructure")
                else -> L10n.text(lang, "متحف النادي والأساطير", "Museum & Hall of Fame")
            },
            activeClub = activeClub,
            seasonNumber = career.seasonNumber,
            currentWeek = career.currentWeek
        )
        TabRow(selectedTabIndex = tab, containerColor = MaterialTheme.colorScheme.surface) {
            tabs.forEachIndexed { idx, t ->
                Tab(
                    selected = tab == idx,
                    onClick = { tab = idx },
                    text = { Text(t, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                )
            }
        }
        when (tab) {
            0 -> FinancesProTab(lang, career, vm)
            1 -> StadiumFacilitiesProTab(lang, career, vm)
            else -> MuseumAndHallTab(lang, career, vm, onExitToMenu)
        }
    }
}

@Composable
private fun FinancesProTab(lang: AppLanguage, career: CareerSaveState, vm: GameViewModel) {
    val club = remember(career.clubs, career.activeClubId) { career.clubs.firstOrNull { it.id == career.activeClubId } }
    if (club == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(L10n.text(lang, "وقّع لنادٍ أولاً لإدارة المالية", "Join a club first"), color = MutedSlate)
        }
        return
    }
    val clubContext = LocalContext.current
    val weeklyTickets = (club.stadiumCapacity * (0.55f + club.fanHappiness * 0.004f) * club.ticketPrice * 0.5f).toLong()
    val weeklySponsor = club.sponsorIncomePerSeason / 34L
    val weeklyCommercial = club.sportsCityLevel * 65_000L + club.adBoardsCount * 12_000L
    val weeklyIncome = (weeklyTickets + weeklySponsor + weeklyCommercial).coerceAtLeast(1L)
    val weeklyWages = remember(career.players, career.staff, club.id) {
        (career.players.filter { it.clubId == club.id && !it.isRetired }.sumOf { it.weeklyWage } +
            career.staff.sumOf { it.weeklyWage }).coerceAtLeast(0L)
    }
    val weeklyNet = weeklyIncome - weeklyWages
    val incomeShare = (weeklyIncome.toFloat() / (weeklyIncome + weeklyWages).coerceAtLeast(1L).toFloat()).coerceIn(0.08f, 0.92f)

    AdaptiveTwoPane(
        firstLabel = L10n.text(lang, "المالية", "Cashflow"),
        secondLabel = L10n.text(lang, "الرعاة", "Sponsors"),
        firstWeight = 1.05f,
        secondWeight = 1f,
        firstContent = { firstMod ->
        LazyColumn(
            modifier = firstMod,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricPill(L10n.text(lang, "الخزينة", "Cash"), CareerEngine.formatMoney(club.cashBalance), EmeraldFloodlight, Modifier.weight(1f))
                    MetricPill(L10n.text(lang, "ميزانية الصفقات", "Transfer"), CareerEngine.formatMoney(club.transferBudget), ChampionshipGold, Modifier.weight(1f))
                    MetricPill(L10n.text(lang, "سقف الرواتب", "Wages/w"), CareerEngine.formatMoney(club.wageBudget), SkyCyan, Modifier.weight(1f))
                }
                if (club.ffpWarning) {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = CrimsonDim,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CrimsonRed)
                    ) {
                        Text(
                            L10n.text(lang, "تحذير FFP — خفّض الرواتب", "FFP Warning — Trim wages"),
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.fillMaxWidth().padding(10.dp)
                        )
                    }
                }
            }

            if (CareerEngine.isClubLowOnFunds(club)) {
                item {
                    LowFundsSponsorCard(
                        lang = lang,
                        club = club,
                        onWatchSponsorAd = {
                            vm.markSponsorAdClicked(SponsorAdHelper.SOURCE_LOW_FUNDS)
                            if (!SponsorAdHelper.openSponsorAdInNewPage(clubContext)) {
                                vm.notify(L10n.text(lang, "تعذر فتح المتصفح", "Could not open browser"))
                            }
                        }
                    )
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, (if (weeklyNet >= 0) EmeraldFloodlight else CrimsonRed).copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                L10n.text(lang, "الميزان الأسبوعي", "Weekly Cashflow"),
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampionshipGold
                            )
                            Surface(
                                color = if (weeklyNet >= 0) EmeraldDim else CrimsonDim,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    "${if (weeklyNet >= 0) "+" else ""}${CareerEngine.formatMoney(weeklyNet)}/w",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (weeklyNet >= 0) EmeraldFloodlight else CrimsonRed,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        // Visual Income vs Payroll Ratio Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(CrimsonRed.copy(alpha = 0.75f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(incomeShare)
                                    .background(EmeraldFloodlight)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${L10n.text(lang, "التذاكر", "Tickets")}: +${CareerEngine.formatMoney(weeklyTickets)}", style = MaterialTheme.typography.labelSmall, color = ChalkWhite)
                            Text("${L10n.text(lang, "الرعاية", "Sponsor")}: +${CareerEngine.formatMoney(weeklySponsor)}", style = MaterialTheme.typography.labelSmall, color = EmeraldFloodlight)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${L10n.text(lang, "التجارة", "Commercial")}: +${CareerEngine.formatMoney(weeklyCommercial)}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = SkyCyan)
                            Text("${L10n.text(lang, "الرواتب", "Payroll")}: -${CareerEngine.formatMoney(weeklyWages)}", style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = CrimsonRed)
                        }
                        val wageRatioPct = ((weeklyWages * 100L) / weeklyIncome).toInt().coerceIn(0, 999)
                        val remainingWeeks = (34 - career.currentWeek).coerceAtLeast(1)
                        val projectedEosCash = club.cashBalance + weeklyNet * remainingWeeks
                        HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                L10n.text(lang, "الرواتب / الدخل: $wageRatioPct%", "Wage/Revenue: $wageRatioPct%"),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = if (wageRatioPct <= 65) EmeraldFloodlight else if (wageRatioPct <= 85) ChampionshipGold else CrimsonRed
                            )
                            Text(
                                L10n.text(lang, "توقع نهاية الموسم: ${CareerEngine.formatMoney(projectedEosCash)}", "EOS Proj: ${CareerEngine.formatMoney(projectedEosCash)}"),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = if (projectedEosCash >= 0) SkyCyan else CrimsonRed
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCard),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, PitchBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            L10n.text(lang, "توزيع الميزانية", "Budget Allocation"),
                            style = MaterialTheme.typography.titleMedium,
                            color = ChalkWhite
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { vm.shiftBudget(true, 100_000L) },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text(L10n.text(lang, "صفقات -> رواتب", "Transfer -> Wages"), maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { vm.shiftBudget(false, 100_000L) },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text(L10n.text(lang, "رواتب -> صفقات", "Wages -> Transfer"), maxLines = 1)
                            }
                        }
                        if (!career.preSeasonCompleted) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { vm.runPreSeasonTour("USA") },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text(L10n.text(lang, "جولة أمريكا (+$1.2M)", "USA Tour (+$1.2M)"), maxLines = 1)
                                }
                                Button(
                                    onClick = { vm.runPreSeasonTour("Asia") },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text(L10n.text(lang, "جولة آسيا (+$950K)", "Asia Tour (+$950K)"), maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
        },
        secondContent = { secondMod ->
        LazyColumn(
            modifier = secondMod,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(GoldContainer.copy(alpha = 0.45f), PitchCardElevated)))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                L10n.text(lang, "الراعي الحالي", "Active Sponsor"),
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampionshipGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                club.sponsorName.ifBlank { L10n.text(lang, "بدون راعٍ رسمي", "No Active Sponsor") },
                                style = MaterialTheme.typography.titleMedium,
                                color = ChalkWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            color = EmeraldDim,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.45f))
                        ) {
                            Text(
                                "${CareerEngine.formatMoney(club.sponsorIncomePerSeason)}/s",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = EmeraldFloodlight,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            item { SectionHeader(title = L10n.text(lang, "عروض الرعاية", "Sponsor Deals")) }
            items(career.sponsorOffers) { sp ->
                val isActive = club.sponsorName == sp.companyName
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (isActive) EmeraldDim else PitchCard),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (isActive) EmeraldFloodlight else PitchBorder)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sp.companyName, style = MaterialTheme.typography.titleMedium, color = ChalkWhite)
                            Text("${CareerEngine.formatMoney(sp.incomePerSeason)}/s • ${sp.years}y", style = MaterialTheme.typography.labelMedium, color = EmeraldFloodlight)
                        }
                        Button(
                            onClick = { vm.signSponsor(sp) },
                            enabled = !isActive,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(if (isActive) L10n.text(lang, "مفعّل", "Active") else L10n.text(lang, "توقيع", "Sign"))
                        }
                    }
                }
            }

            item {
                val metThisWeek = career.news.any { it.id.startsWith("board_s${career.seasonNumber}_w${career.currentWeek}") }
                val securityLabel = when {
                    club.boardSatisfaction >= 82 -> L10n.text(lang, "ثقة مطلقة", "Untouchable")
                    club.boardSatisfaction >= 62 -> L10n.text(lang, "مستقر", "Secure")
                    club.boardSatisfaction >= 42 -> L10n.text(lang, "تحت المراقبة", "Under Review")
                    else -> L10n.text(lang, "خطر الإقالة", "Hot Seat")
                }
                val securityColor = when {
                    club.boardSatisfaction >= 62 -> EmeraldFloodlight
                    club.boardSatisfaction >= 42 -> ChampionshipGold
                    else -> CrimsonRed
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                    border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(L10n.text(lang, "مجلس الإدارة", "Boardroom"), style = MaterialTheme.typography.titleMedium, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                            Surface(
                                color = securityColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, securityColor.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    "$securityLabel • ${club.boardSatisfaction}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = securityColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (club.boardSatisfaction / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                            color = securityColor,
                            trackColor = PitchBorder
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = { vm.requestBoardAction("FUNDS") },
                                enabled = !metThisWeek,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text(L10n.text(lang, "صفقات", "Funds"), maxLines = 1) }
                            OutlinedButton(
                                onClick = { vm.requestBoardAction("WAGES") },
                                enabled = !metThisWeek,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text(L10n.text(lang, "رواتب", "Wages"), maxLines = 1) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { vm.requestBoardAction("YOUTH_GEM") },
                                enabled = !metThisWeek,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text(L10n.text(lang, "موهبة", "Gem"), maxLines = 1) }
                            OutlinedButton(
                                onClick = { vm.requestBoardAction("BACKING") },
                                enabled = !metThisWeek,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text(L10n.text(lang, "دعم", "Backing"), maxLines = 1) }
                        }
                    }
                }
            }
        }
        }
    )
}

@Composable
private fun StadiumFacilitiesProTab(lang: AppLanguage, career: CareerSaveState, vm: GameViewModel) {
    val club = career.clubs.firstOrNull { it.id == career.activeClubId }
    if (club == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(L10n.text(lang, "وقّع لنادٍ أولاً لإدارة الاستاد", "Join a club first"), color = MutedSlate)
        }
        return
    }
    var stadiumInput by remember(club.stadiumName) { mutableStateOf(club.stadiumName) }
    var ticketPrice by remember(club.ticketPrice) { mutableIntStateOf(club.ticketPrice) }

    AdaptiveTwoPane(
        firstLabel = L10n.text(lang, "الاستاد", "Stadium"),
        secondLabel = L10n.text(lang, "المنشآت", "Facilities"),
        firstWeight = 1f,
        secondWeight = 1.05f,
        firstContent = { firstMod ->
        LazyColumn(
            modifier = firstMod,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                CinematicHeroBanner(
                    drawableRes = R.drawable.img_stadium_hero_1797296946447,
                    contentDescription = club.stadiumName,
                    accentColor = ChampionshipGold,
                    height = 176.dp,
                    cornerRadius = 18.dp,
                    scrimTopAlpha = 0.22f,
                    scrimBottomAlpha = 0.92f,
                    enableLightSweep = true
                ) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ClubKitBadge(club.primaryColorHex, club.secondaryColorHex, club.kitPattern, club.shortName, size = 48.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(club.stadiumName, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${club.stadiumCapacity} • Lvl ${club.stadiumLevel}/5",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = ChampionshipGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCard),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, PitchBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(L10n.text(lang, "الهوية والتذاكر", "Stadium & Tickets"), style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                        OutlinedTextField(
                            value = stadiumInput,
                            onValueChange = { stadiumInput = it },
                            label = { Text(L10n.text(lang, "اسم الاستاد", "Stadium Name")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(L10n.text(lang, "التذكرة", "Ticket"), color = MutedSlate)
                            Text("$$ticketPrice", style = MaterialTheme.typography.titleMedium, color = EmeraldFloodlight, fontWeight = FontWeight.Bold)
                        }
                        Slider(value = ticketPrice.toFloat(), onValueChange = { ticketPrice = it.toInt() }, valueRange = 5f..100f)
                        Button(
                            onClick = { vm.customizeClubIdentity(stadiumInput, club.primaryColorHex, club.secondaryColorHex, club.kitPattern, ticketPrice) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(L10n.text(lang, "حفظ", "Save"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCard),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, PitchBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(L10n.text(lang, "الكرة الرسمية", "Match Ball"), style = MaterialTheme.typography.titleMedium, color = SkyCyan)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(MatchBallType.entries) { b ->
                                FilterChip(
                                    selected = career.activeBallType == b,
                                    onClick = { vm.toggleBallType(b) },
                                    label = { Text(if (lang == AppLanguage.ARABIC) b.labelAr else b.labelEn) }
                                )
                            }
                        }
                    }
                }
            }
        }
        },
        secondContent = { secondMod ->
        LazyColumn(
            modifier = secondMod,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SectionHeader(title = L10n.text(lang, "المنشآت", "Facilities"))
            }
            val facilities = listOf(
                Triple("stadium", L10n.text(lang, "الاستاد", "Stadium"), club.stadiumLevel),
                Triple("training", L10n.text(lang, "التدريب", "Training"), club.trainingLevel),
                Triple("medical", L10n.text(lang, "الطبي", "Medical"), club.medicalLevel),
                Triple("rehab", L10n.text(lang, "التأهيل", "Rehab"), club.rehabLevel),
                Triple("academy", L10n.text(lang, "الأكاديمية", "Academy"), club.academyLevel),
                Triple("city", L10n.text(lang, "المدينة الرياضية", "Sports City"), club.sportsCityLevel)
            )
            items(facilities) { (key, title, lvl) ->
                val upgradeCost = (lvl + 1) * 450_000L
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (lvl >= 5) ChampionshipGold.copy(alpha = 0.55f) else PitchBorder)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(title, style = MaterialTheme.typography.titleMedium, color = ChalkWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Lvl $lvl/5", style = MaterialTheme.typography.labelMedium, color = ChampionshipGold, fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                repeat(5) { step ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(if (step < lvl) EmeraldFloodlight else PitchBorder)
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = { vm.upgradeFacility(key) },
                            enabled = lvl < 5,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(if (lvl >= 5) "MAX" else CareerEngine.formatMoney(upgradeCost), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCard),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, PitchBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(L10n.text(lang, "تجهيزات خاصة", "Club Perks"), style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { vm.buyClubPerk("JET") }, enabled = !club.privateJetOwned, modifier = Modifier.weight(1f).height(48.dp)) {
                                Text(L10n.text(lang, "طائرة", "Jet"), maxLines = 1)
                            }
                            Button(onClick = { vm.buyClubPerk("WINTER_GEAR") }, enabled = !club.winterGearPurchased, modifier = Modifier.weight(1f).height(48.dp)) {
                                Text(if (club.winterGearPurchased) L10n.text(lang, "جاهز", "Ready") else L10n.text(lang, "شتوي", "Winter"), maxLines = 1)
                            }
                            OutlinedButton(onClick = { vm.buyClubPerk("CHARITY") }, modifier = Modifier.weight(1f).height(48.dp)) {
                                Text(L10n.text(lang, "خيرية", "Charity"), maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
        }
    )
}

@Composable
private fun MuseumAndHallTab(
    lang: AppLanguage,
    career: CareerSaveState,
    vm: GameViewModel,
    onExitToMenu: () -> Unit
) {
    val club = career.clubs.firstOrNull { it.id == career.activeClubId }
    var successorName by remember { mutableStateOf("") }
    AdaptiveTwoPane(
        firstLabel = L10n.text(lang, "المتحف", "Museum"),
        secondLabel = L10n.text(lang, "الأساطير", "Legends"),
        firstWeight = 1f,
        secondWeight = 1f,
        firstContent = { firstMod ->
        LazyColumn(modifier = firstMod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                CinematicHeroBanner(
                    drawableRes = R.drawable.img_trophy_cabinet_1797296945509,
                    contentDescription = "Trophy Museum",
                    accentColor = ChampionshipGold,
                    height = 172.dp,
                    cornerRadius = 20.dp,
                    scrimTopAlpha = 0.22f,
                    scrimBottomAlpha = 0.92f,
                    enableLightSweep = true
                ) {
                    Surface(
                        color = ChampionshipGold,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                    ) {
                        Text(
                            "${club?.museumTrophies?.size ?: 0}",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = Color.Black,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            L10n.text(lang, "متحف البطولات", "Trophy Museum"),
                            style = MaterialTheme.typography.titleLarge,
                            color = ChampionshipGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            if ((club?.museumTrophies?.size ?: 0) == 0) {
                                L10n.text(lang, "حقق أول لقب ليُخلّد هنا باسمك", "Win your first trophy to engrave it here")
                            } else {
                                club!!.museumTrophies.takeLast(3).joinToString(" • ") {
                                    if (lang == AppLanguage.ARABIC) "${it.nameAr} (S${it.season})" else "${it.nameEn} (S${it.season})"
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = ChalkWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            item {
                val st = career.manager.stats
                val winRate = if (st.matches > 0) (st.wins * 100 / st.matches) else 0
                Card(colors = CardDefaults.cardColors(containerColor = PitchCardElevated), border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.4f))) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(L10n.text(lang, "سجل المسيرة", "Career Stats"), style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MetricPill(L10n.text(lang, "نسبة الفوز", "Win %"), "$winRate%", EmeraldFloodlight, Modifier.weight(1f))
                            MetricPill(L10n.text(lang, "أطول سلسلة", "Streak"), "${st.bestWinStreak}W", SkyCyan, Modifier.weight(1f))
                            MetricPill(L10n.text(lang, "الأهداف", "Goals"), "${st.goalsFor}:${st.goalsAgainst}", ChampionshipGold, Modifier.weight(1f))
                        }
                        Text(
                            "${if (lang == AppLanguage.ARABIC) career.manager.license.labelAr else career.manager.license.labelEn} • ${L10n.text(lang, "أكبر فوز:", "Best Win:")} ${st.biggestWinScore}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                    }
                }
            }
            if (club != null) {
                item {
                    val clubSquad = remember(career.players, career.activeClubId) {
                        career.players.filter { it.clubId == career.activeClubId && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
                    }
                    if (clubSquad.isNotEmpty()) {
                        val topScorer = clubSquad.maxByOrNull { it.seasonGoals * 100 + it.overall }
                        val topAssister = clubSquad.maxByOrNull { it.seasonAssists * 100 + it.passing }
                        val topRated = clubSquad.maxByOrNull { it.averageMatchRating }
                        val leaders = listOfNotNull(
                            topScorer?.let { Triple(L10n.text(lang, "الهداف", "Top Scorer"), it, "${it.seasonGoals}G") },
                            topAssister?.let { Triple(L10n.text(lang, "صانع الألعاب", "Assist King"), it, "${it.seasonAssists}A") },
                            topRated?.let { Triple(L10n.text(lang, "نجم الموسم", "Season MVP"), it, String.format("%.1f★", it.averageMatchRating)) }
                        )
                        Card(
                            colors = CardDefaults.cardColors(containerColor = PitchCard),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, PitchBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(L10n.text(lang, "نجوم الفريق هذا الموسم", "Club Season Leaders"), style = MaterialTheme.typography.titleMedium, color = SkyCyan)
                                leaders.forEach { (roleLbl, p, statLbl) ->
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        PlayerAvatarPortrait(p, club.primaryColorHex, club.secondaryColorHex, size = 30.dp)
                                        Text(roleLbl, style = MaterialTheme.typography.labelSmall, color = MutedSlate, modifier = Modifier.width(88.dp))
                                        Text(p.name, style = MaterialTheme.typography.bodyMedium, color = ChalkWhite, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(statLbl, style = MaterialTheme.typography.labelLarge, color = EmeraldFloodlight)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item {
                OutlinedButton(onClick = onExitToMenu, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Icon(Icons.Default.Home, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(L10n.text(lang, "حفظ والعودة للقائمة الرئيسية", "Save & Main Menu"))
                }
            }
        }
        },
        secondContent = { secondMod ->
        LazyColumn(modifier = secondMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { SectionHeader(title = L10n.text(lang, "قاعة المشاهير والأساطير", "Hall of Fame vs Legends")) }
            items(career.hallOfFame) { hof ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (hof.isUser) EmeraldDim else PitchCard),
                    border = BorderStroke(0.8.dp, if (hof.isUser) ChampionshipGold.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.06f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ChampionshipGold)
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (lang == AppLanguage.ARABIC) hof.nameAr else hof.nameEn, color = ChalkWhite, fontWeight = if (hof.isUser) FontWeight.Bold else FontWeight.Medium)
                            Text("${hof.nationality} • ${hof.era}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                        }
                        Text(
                            "${hof.trophies}T • ${hof.wins}W",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = ChampionshipGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = PitchCardElevated)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (!career.manager.isRetired) {
                            Button(onClick = { vm.retireManager() }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                Text(L10n.text(lang, "إعلان الاعتزال ودخول قاعة المشاهير", "Retire & Enter Hall of Fame"))
                            }
                        } else {
                            Text("🎉 Hall of Fame Legend!", color = ChampionshipGold)
                            OutlinedTextField(value = successorName, onValueChange = { successorName = it }, label = { Text("New Manager Name") }, modifier = Modifier.fillMaxWidth())
                            Button(onClick = { vm.startSuccessorInSameWorld(successorName) }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                Text(L10n.text(lang, "ابدأ بمدرب جديد في نفس العالم", "Start New Manager in Same World"))
                            }
                        }
                    }
                }
            }
            item { SectionHeader(title = L10n.text(lang, "الفيلم الوثائقي والإنجازات", "Documentary & Achievements")) }
            items(career.documentaryMoments) { doc ->
                Card(colors = CardDefaults.cardColors(containerColor = EmeraldDim)) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("🎬 S${doc.season}: ${if (lang == AppLanguage.ARABIC) doc.titleAr else doc.titleEn}", color = ChampionshipGold)
                        Text(if (lang == AppLanguage.ARABIC) doc.detailAr else doc.detailEn, color = ChalkWhite)
                    }
                }
            }
            items(career.achievements) { ach ->
                Card(colors = CardDefaults.cardColors(containerColor = if (ach.unlocked) EmeraldDim else PitchCard)) {
                    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (ach.unlocked) "🏅" else "🔒", modifier = Modifier.width(28.dp))
                        Column {
                            Text(if (lang == AppLanguage.ARABIC) ach.titleAr else ach.titleEn, color = ChalkWhite)
                            Text(if (lang == AppLanguage.ARABIC) ach.descAr else ach.descEn, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                        }
                    }
                }
            }
        }
        }
    )
}
