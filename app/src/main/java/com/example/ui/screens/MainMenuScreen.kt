package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.*
import com.example.data.repository.CareerSlotSummary
import com.example.engine.CareerEngine
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun MainMenuScreen(
    lang: AppLanguage,
    visualTheme: AppVisualTheme,
    saveSlots: List<CareerSlotSummary>,
    pendingSponsorGrants: Int = 0,
    isLoading: Boolean,
    onOpenSettings: () -> Unit,
    onOpenOnlineLeague: () -> Unit = {},
    onChangeLanguage: (AppLanguage) -> Unit,
    onChangeTheme: (AppVisualTheme) -> Unit,
    onLoadSlot: (Int) -> Unit,
    onDeleteSlot: (Int) -> Unit,
    onWatchSponsorAd: () -> Unit = {},
    onCreateCareer: (
        slotId: Int,
        managerName: String,
        nationality: String,
        appearance: ManagerAppearance,
        gameMode: GameMode,
        customClubName: String,
        customClubCity: String,
        customPrimaryHex: Long,
        customSecondaryHex: Long,
        customPattern: KitPattern,
        philosophy: ManagerPhilosophy
    ) -> Unit
) {
    var showCreateWizard by remember { mutableStateOf(false) }

    if (showCreateWizard) {
        CreateCareerWizard(
            lang = lang,
            nextSlotId = (saveSlots.maxOfOrNull { it.slotId } ?: 0) + 1,
            isLoading = isLoading,
            onBack = { showCreateWizard = false },
            onSubmit = onCreateCareer
        )
        return
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Left Pane: Editorial Stadium Hero + Primary Launch Actions
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, PitchBorder, RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_stadium_hero_1797296946447),
                    contentDescription = "كابيتانو - Capitano",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(PitchObsidian.copy(alpha = 0.25f), Color(0xCC0A224B))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        onClick = {
                            onChangeLanguage(if (lang == AppLanguage.ARABIC) AppLanguage.ENGLISH else AppLanguage.ARABIC)
                        },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = PitchObsidian.copy(alpha = 0.78f),
                            contentColor = ChalkWhite
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            if (lang == AppLanguage.ARABIC) "EN" else "العربية",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .background(PitchObsidian.copy(alpha = 0.78f), RoundedCornerShape(12.dp))
                            .testTag("main_menu_settings_btn")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = ChampionshipGold)
                    }
                }
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_capitano_crest_1797554315313),
                        contentDescription = "كابيتانو - Capitano Crest",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.5.dp, ChampionshipGold.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "كابيتانو - Capitano",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ChalkWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            L10n.text(lang, "المدرب الأفضل • كرة القدم", "Pro Football Manager"),
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampionshipGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            val latestSlot = remember(saveSlots) { saveSlots.maxByOrNull { it.lastSavedMillis } }
            if (latestSlot != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onLoadSlot(latestSlot.slotId) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                L10n.text(lang, "استكمال آخر مسيرة", "Quick Resume"),
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampionshipGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${latestSlot.managerName} • ${latestSlot.clubName} (S${latestSlot.seasonNumber} W${latestSlot.currentWeek})",
                                style = MaterialTheme.typography.titleSmall,
                                color = ChalkWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            "REP ${latestSlot.reputation}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { showCreateWizard = true },
                    modifier = Modifier
                        .weight(1.25f)
                        .height(52.dp)
                        .testTag("start_new_career_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Rounded.AddCircleOutline, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        L10n.text(lang, "ابدأ مسيرة جديدة", "New Career"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = onOpenOnlineLeague,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("open_online_league_btn"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.65f))
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = SkyCyan)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        L10n.text(lang, "روم أونلاين", "Online Rooms"),
                        color = ChalkWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            // Opt-In Sponsor Reward Card
            Card(
                colors = CardDefaults.cardColors(containerColor = PitchCard),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(color = GoldContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.size(38.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = ChampionshipGold)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            L10n.text(lang, "منحة الراعي (+$120K)", "Sponsor (+$120K)"),
                            style = MaterialTheme.typography.titleSmall,
                            color = ChampionshipGold,
                            fontWeight = FontWeight.Bold
                        )
                        if (pendingSponsorGrants > 0) {
                            Text(
                                L10n.text(
                                    lang,
                                    "جاهز: +${CareerEngine.formatMoney(pendingSponsorGrants * 120_000L)}",
                                    "Ready: +${CareerEngine.formatMoney(pendingSponsorGrants * 120_000L)}"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldFloodlight,
                                maxLines = 1
                            )
                        }
                    }
                    Button(
                        onClick = onWatchSponsorAd,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = Color(0xFF140E00)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp).testTag("main_menu_sponsor_ad_btn")
                    ) {
                        Text(L10n.text(lang, "احصل", "Claim"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Right Pane: Saved Careers
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SectionHeader(title = L10n.text(lang, "ملفات المسيرة", "Saved Careers"))
            }

            if (saveSlots.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, PitchBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(
                                L10n.text(lang, "لا توجد مسيرات محفوظة", "No saved careers"),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MutedSlate,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(saveSlots, key = { it.slotId }) { slot ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, PitchBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLoadSlot(slot.slotId) }
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = PitchCardElevated, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(42.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(slot.managerName, style = MaterialTheme.typography.titleSmall, color = ChalkWhite, fontWeight = FontWeight.Bold)
                                Text("${slot.clubName} • S${slot.seasonNumber} W${slot.currentWeek} • Rep ${slot.reputation}", style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                            }
                            IconButton(onClick = { onDeleteSlot(slot.slotId) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = CrimsonRed)
                            }
                            Button(
                                onClick = { onLoadSlot(slot.slotId) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(L10n.text(lang, "كمل", "Load"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateCareerWizard(
    lang: AppLanguage,
    nextSlotId: Int,
    isLoading: Boolean,
    onBack: () -> Unit,
    onSubmit: (
        slotId: Int, managerName: String, nationality: String,
        appearance: ManagerAppearance, gameMode: GameMode,
        customClubName: String, customClubCity: String,
        customPrimaryHex: Long, customSecondaryHex: Long, customPattern: KitPattern,
        philosophy: ManagerPhilosophy
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var nationality by remember { mutableStateOf("Egypt") }
    var skinIndex by remember { mutableIntStateOf(2) }
    var hairStyle by remember { mutableStateOf(HairStyle.SHORT_FADE) }
    var outfitStyle by remember { mutableStateOf(OutfitStyle.CLASSIC_SUIT) }
    var philosophy by remember { mutableStateOf(ManagerPhilosophy.BALANCED) }

    val nationalities = remember {
        listOf("Egypt", "Saudi Arabia", "Morocco", "England", "Spain", "Brazil", "Argentina", "France", "Germany", "Italy")
    }
    val appearance = ManagerAppearance(
        skinToneIndex = skinIndex,
        hairStyle = hairStyle,
        outfitStyle = outfitStyle,
        celebrationStyle = CelebrationStyle.FIST_PUMP,
        angerStyle = AngerStyle.TOUCHLINE_SHOUT
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = ChalkWhite)
                }
                Text(
                    L10n.text(lang, "إنشاء المدرب", "Create Manager"),
                    style = MaterialTheme.typography.titleLarge,
                    color = ChalkWhite,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                color = GoldContainer,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f))
            ) {
                Text(
                    "1/2",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampionshipGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // Spacious Two-Column Zero-Scroll Body
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left Pane: Manager Name, Avatar, Skin Tone & Nationality
            Card(
                colors = CardDefaults.cardColors(containerColor = PitchCard),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, PitchBorder),
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ManagerAvatarPortrait(appearance = appearance, size = 62.dp)
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(L10n.text(lang, "اسم المدرب", "Manager Name")) },
                            placeholder = { Text(L10n.text(lang, "مثال: كابتن حسام", "e.g. Coach Alex")) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("manager_name_input")
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            L10n.text(lang, "لون البشرة", "Skin Tone"),
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampionshipGold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            (0..4).forEach { idx ->
                                val skin = listOf(Color(0xFFF3CFAF), Color(0xFFE0AF87), Color(0xFFC18558), Color(0xFF8C5327), Color(0xFF5A3117))[idx]
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(skin)
                                        .border(if (skinIndex == idx) 3.dp else 1.dp, if (skinIndex == idx) EmeraldFloodlight else PitchBorder, RoundedCornerShape(50))
                                        .clickable { skinIndex = idx }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            L10n.text(lang, "الجنسية", "Nationality"),
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampionshipGold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(nationalities) { nat ->
                                FilterChip(
                                    selected = nationality == nat,
                                    onClick = { nationality = nat },
                                    label = { Text("${nationalityFlagCode(nat)} $nat", maxLines = 1) }
                                )
                            }
                        }
                    }
                }
            }

            // Right Pane: Style (Hair / Outfit) & Coaching Philosophy
            Card(
                colors = CardDefaults.cardColors(containerColor = PitchCard),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, PitchBorder),
                modifier = Modifier.weight(1.05f).fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            L10n.text(lang, "تصفيفة الشعر", "Hair Style"),
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampionshipGold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(HairStyle.entries) { h ->
                                FilterChip(
                                    selected = hairStyle == h,
                                    onClick = { hairStyle = h },
                                    label = { Text(if (lang == AppLanguage.ARABIC) h.labelAr else h.labelEn, maxLines = 1) }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            L10n.text(lang, "الزي", "Outfit"),
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampionshipGold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(OutfitStyle.entries) { o ->
                                FilterChip(
                                    selected = outfitStyle == o,
                                    onClick = { outfitStyle = o },
                                    label = { Text(if (lang == AppLanguage.ARABIC) o.labelAr else o.labelEn, maxLines = 1) }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            L10n.text(lang, "الفلسفة", "Philosophy"),
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldFloodlight
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(ManagerPhilosophy.entries) { ph ->
                                FilterChip(
                                    selected = philosophy == ph,
                                    onClick = { philosophy = ph },
                                    label = {
                                        Text(
                                            "${if (lang == AppLanguage.ARABIC) ph.labelAr else ph.labelEn} (${if (lang == AppLanguage.ARABIC) ph.bonusAr else ph.bonusEn})",
                                            maxLines = 1
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                onSubmit(
                    nextSlotId,
                    name.ifBlank { if (lang == AppLanguage.ARABIC) "كابتن أحمد" else "Coach Alex" },
                    nationality, appearance, GameMode.CAREER,
                    "Capitano FC", "Cairo", 0xFF10B981, 0xFFF5C451, KitPattern.VERTICAL_STRIPES, philosophy
                )
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("launch_career_btn"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.Black)
            } else {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    L10n.text(lang, "متابعة لاختيار ناديك", "Continue to Pick Your Club"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun StarterClubSelectionScreen(
    lang: AppLanguage,
    career: CareerSaveState,
    onSelectClub: (String) -> Unit
) {
    val candidates = remember(career.starterCandidateClubIds, career.clubs) {
        career.starterCandidateClubIds
            .mapNotNull { id -> career.clubs.firstOrNull { it.id == id } }
            .take(3)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    L10n.text(lang, "كابيتانو - Capitano • اختر ناديك الأول (2/2)", "كابيتانو - Capitano • Pick Starter Club (2/2)"),
                    style = MaterialTheme.typography.titleLarge,
                    color = ChalkWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    L10n.text(
                        lang,
                        "سمعتك 0 ورخصتك مبتدئ — وقّع مع أحد هذه الأندية واصعد للقمة",
                        "Reputation 0 • Grassroots License — Pick 1 club and climb to glory"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(color = GoldContainer, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.4f))) {
                Text(
                    L10n.text(lang, "3 أندية متاحة", "3 Clubs"),
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampionshipGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        // 3-Column Horizontal Starter Grid (Zero inner scroll so Sign & Start is always visible)
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            candidates.forEach { club ->
                val league = remember(career.leagues, club.leagueId) { career.leagues.firstOrNull { it.id == club.leagueId } }
                val squad = remember(career.players, club.id) {
                    career.players.filter { it.clubId == club.id && it.youthTier == YouthTier.FIRST_TEAM }
                }
                val avgOvr = remember(squad) { if (squad.isNotEmpty()) squad.map { it.overall }.average().toInt() else 54 }
                val keyStar = remember(squad) { squad.maxByOrNull { it.overall } }

                Card(
                    colors = CardDefaults.cardColors(containerColor = PitchCard),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, Color(club.primaryColorHex).copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("starter_club_${club.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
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
                                        "${nationalityFlagCode(club.country)} ${if (lang == AppLanguage.ARABIC) league?.nameAr ?: club.country else league?.nameEn ?: club.country} (T${league?.tier ?: 3})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampionshipGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MetricPill("OVR", "$avgOvr", SkyCyan, Modifier.weight(1f))
                                MetricPill(L10n.text(lang, "القائمة", "Squad"), "${squad.size}", ChampionshipGold, Modifier.weight(1f))
                                MetricPill(L10n.text(lang, "الميزانية", "Budget"), CareerEngine.formatMoney(club.transferBudget), EmeraldFloodlight, Modifier.weight(1.2f))
                            }

                            if (keyStar != null) {
                                Surface(
                                    color = PitchCardElevated,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, PitchBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            "${keyStar.name} (${keyStar.position.code})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ChalkWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            "${keyStar.overall}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldFloodlight,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Text(
                                "${L10n.text(lang, "المدرب السابق:", "Prev Coach:")} ${club.aiManagerName} • ${club.stadiumCapacity}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                if (lang == AppLanguage.ARABIC) club.boardExpectationAr else club.boardExpectationEn,
                                style = MaterialTheme.typography.labelMedium,
                                color = ChalkWhite,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { onSelectClub(club.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pick_starter_${club.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color(0xFF04140B))
                        ) {
                            Text(
                                L10n.text(lang, "توقيع العقد والبدء", "Sign Contract & Start"),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
