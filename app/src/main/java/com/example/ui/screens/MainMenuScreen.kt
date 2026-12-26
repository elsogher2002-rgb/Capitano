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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import java.io.File
import java.io.FileOutputStream
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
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

    val latestSlot = remember(saveSlots) { saveSlots.maxByOrNull { it.lastSavedMillis } }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0B1320),
                        MaterialTheme.colorScheme.background,
                        Color(0xFF05080E)
                    )
                )
            )
            .safeDrawingPadding()
    ) {
        AnimatedFloodlightOverlay(
            primaryBeamColor = EmeraldFloodlight,
            secondaryBeamColor = ChampionshipGold,
            modifier = Modifier.fillMaxSize()
        )
        val isWide = maxWidth >= 720.dp

        @Composable
        fun HeroSection(modifier: Modifier = Modifier) {
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Full-bleed Photorealistic Manager & Tunnel Hero Card with Broadcast Light Sweep
                CinematicHeroBanner(
                    drawableRes = R.drawable.img_entry_hero_real_1798180083466,
                    contentDescription = "كابيتانو - Capitano",
                    accentColor = ChampionshipGold,
                    height = if (isWide) 244.dp else 264.dp,
                    cornerRadius = 24.dp,
                    scrimTopAlpha = 0.18f,
                    scrimBottomAlpha = 0.94f,
                    enableLightSweep = true
                ) {
                    Surface(
                        color = Color(0xCC0D1420),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            LivePulseDot(color = EmeraldFloodlight, size = 6.dp)
                            Text(
                                L10n.text(lang, "موسم 2026/27 • 15 دوري", "2026/27 • 15 Leagues"),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = ChampionshipGold,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(
                            onClick = {
                                onChangeLanguage(if (lang == AppLanguage.ARABIC) AppLanguage.ENGLISH else AppLanguage.ARABIC)
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Color(0xCC0D1420),
                                contentColor = ChalkWhite
                            ),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.16f)),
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
                                .size(48.dp)
                                .background(Color(0xCC0D1420), RoundedCornerShape(12.dp))
                                .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                                .testTag("main_menu_settings_btn")
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = ChalkWhite)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(17.dp))
                                .border(
                                    1.8.dp,
                                    Brush.linearGradient(listOf(ChampionshipGold, Color.White.copy(alpha = 0.6f), EmeraldFloodlight)),
                                    RoundedCornerShape(17.dp)
                                )
                        ) {
                            val isPreviewCrest = LocalInspectionMode.current
                            AsyncImage(
                                model = R.drawable.ic_capitano_crest_1797554315313,
                                contentDescription = "كابيتانو - Capitano Crest",
                                contentScale = ContentScale.Crop,
                                placeholder = if (isPreviewCrest) painterResource(id = R.drawable.ic_capitano_crest_1797554315313) else null,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                            Text(
                                "كابيتانو",
                                style = MaterialTheme.typography.displayLarge,
                                color = ChalkWhite,
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
                            Text(
                                L10n.text(lang, "مدرب كرة القدم • دوريات الدرجة الأولى العالمية", "Pro Football Manager • Top World Leagues"),
                                style = MaterialTheme.typography.bodySmall,
                                color = ChalkWhite.copy(alpha = 0.78f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Quick Resume Card
                if (latestSlot != null) {
                    Surface(
                        color = PitchCardElevated,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.35f)),
                        onClick = { onLoadSlot(latestSlot.slotId) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                color = EmeraldFloodlight,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF042112), modifier = Modifier.size(28.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    L10n.text(lang, "استكمال آخر مسيرة", "Continue Career"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldFloodlight,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${latestSlot.clubName} • ${latestSlot.managerName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ChalkWhite,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    L10n.text(lang, "الموسم ${latestSlot.seasonNumber} • الجولة ${latestSlot.currentWeek}", "Season ${latestSlot.seasonNumber} • Week ${latestSlot.currentWeek}"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlate
                                )
                            }
                            Surface(
                                color = GoldContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    "REP ${latestSlot.reputation}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = ChampionshipGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Primary Actions
                Button(
                    onClick = { showCreateWizard = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_new_career_btn"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldFloodlight,
                        contentColor = Color(0xFF042112)
                    )
                ) {
                    Icon(Icons.Rounded.AddCircleOutline, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        L10n.text(lang, "ابدأ مسيرة جديدة", "Start New Career"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onOpenOnlineLeague,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("open_online_league_btn"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SkyDim.copy(alpha = 0.35f),
                        contentColor = ChalkWhite
                    )
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = SkyCyan)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        L10n.text(lang, "دوري أونلاين مع الأصدقاء", "Online Multiplayer Leagues"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Clean Sponsor Grant Strip
                Surface(
                    color = PitchCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = GoldContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(20.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                L10n.text(lang, "منحة الراعي (+$120K)", "Sponsor Grant (+$120K)"),
                                style = MaterialTheme.typography.titleSmall,
                                color = ChalkWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (pendingSponsorGrants > 0) {
                                    L10n.text(
                                        lang,
                                        "جاهز: +${CareerEngine.formatMoney(pendingSponsorGrants * 120_000L)}",
                                        "Ready: +${CareerEngine.formatMoney(pendingSponsorGrants * 120_000L)}"
                                    )
                                } else {
                                    L10n.text(lang, "اختيارية لدعم ميزانية ناديك", "Optional budget boost")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (pendingSponsorGrants > 0) EmeraldFloodlight else MutedSlate,
                                maxLines = 1
                            )
                        }
                        FilledTonalButton(
                            onClick = onWatchSponsorAd,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = ChampionshipGold,
                                contentColor = Color(0xFF1F1600)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("main_menu_sponsor_ad_btn")
                        ) {
                            Text(L10n.text(lang, "احصل", "Claim"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        @Composable
        fun SaveSlotsSection(modifier: Modifier = Modifier) {
            Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    L10n.text(lang, "ملفات المسيرة المحفوظة", "Saved Careers"),
                    style = MaterialTheme.typography.titleMedium,
                    color = ChalkWhite,
                    fontWeight = FontWeight.Bold
                )
                if (saveSlots.isEmpty()) {
                    Surface(
                        color = PitchCard,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = EmeraldFloodlight.copy(alpha = 0.8f), modifier = Modifier.size(38.dp))
                            Text(
                                L10n.text(lang, "لا توجد مسيرات محفوظة بعد", "No saved careers yet"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    saveSlots.forEach { slot ->
                        Surface(
                            color = PitchCard,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
                            onClick = { onLoadSlot(slot.slotId) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(color = PitchCardElevated, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(42.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Person, contentDescription = null, tint = EmeraldFloodlight)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        slot.clubName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ChalkWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${slot.managerName} • S${slot.seasonNumber} W${slot.currentWeek} • REP ${slot.reputation}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSlate,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onDeleteSlot(slot.slotId) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = CrimsonRed.copy(alpha = 0.85f))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                HeroSection(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                )
                Box(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    SaveSlotsSection(modifier = Modifier.fillMaxWidth())
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item { HeroSection(modifier = Modifier.fillMaxWidth()) }
                item { SaveSlotsSection(modifier = Modifier.fillMaxWidth()) }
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
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var nationality by remember { mutableStateOf("Egypt") }
    var selectedPortraitId by remember { mutableStateOf("coach_3d_1") }
    var hairStyle by remember { mutableStateOf(HairStyle.SHORT_FADE) }
    var outfitStyle by remember { mutableStateOf(OutfitStyle.CLASSIC_SUIT) }
    var philosophy by remember { mutableStateOf(ManagerPhilosophy.BALANCED) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val destFile = File(context.filesDir, "coach_custom_${nextSlotId}_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }
                if (destFile.exists() && destFile.length() > 0L) {
                    selectedPortraitId = destFile.absolutePath
                }
            }
        }
    }

    val nationalities = remember {
        listOf("Egypt", "Saudi Arabia", "Morocco", "England", "Spain", "Brazil", "Argentina", "France", "Germany", "Italy")
    }
    val appearance = ManagerAppearance(
        skinToneIndex = 2,
        hairStyle = hairStyle,
        outfitStyle = outfitStyle,
        celebrationStyle = CelebrationStyle.FIST_PUMP,
        angerStyle = AngerStyle.TOUCHLINE_SHOUT,
        customAvatarUri = selectedPortraitId
    )
    val isPreview = LocalInspectionMode.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PitchSurface)
                .padding(horizontal = 8.dp, vertical = 8.dp),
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
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text(
                    "1 / 2",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = ChampionshipGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.06f))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Identity Card
            Surface(
                color = PitchCard,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        ManagerAvatarPortrait(appearance = appearance, size = 84.dp)
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(L10n.text(lang, "اسم المدرب", "Manager Name")) },
                            placeholder = { Text(L10n.text(lang, "مثال: كابتن حسام", "e.g. Coach Alex")) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("manager_name_input")
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            L10n.text(lang, "اختر مجسم مدربك 3D أو ارفع صورتك من المعرض", "Pick a 3D Coach Avatar or Upload Your Photo"),
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampionshipGold,
                            fontWeight = FontWeight.Bold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            item(key = "gallery_upload") {
                                val isCustomPicked = selectedPortraitId.startsWith("/") || selectedPortraitId.startsWith("content://") || selectedPortraitId.startsWith("file://")
                                Surface(
                                    color = if (isCustomPicked) EmeraldDim.copy(alpha = 0.45f) else PitchCardElevated,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        width = if (isCustomPicked) 2.dp else 1.dp,
                                        color = if (isCustomPicked) EmeraldFloodlight else ChampionshipGold.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier
                                        .width(98.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        .testTag("upload_coach_photo_btn")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(PitchObsidian),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isCustomPicked) {
                                                AsyncImage(
                                                    model = if (selectedPortraitId.startsWith("/")) File(selectedPortraitId) else android.net.Uri.parse(selectedPortraitId),
                                                    contentDescription = L10n.text(lang, "صورتك الشخصية", "Your Photo"),
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                Icon(
                                                    Icons.Rounded.AddAPhoto,
                                                    contentDescription = L10n.text(lang, "اختر من المعرض", "Pick from Gallery"),
                                                    tint = EmeraldFloodlight,
                                                    modifier = Modifier.size(30.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            if (isCustomPicked) L10n.text(lang, "صورتك ✓", "Your Photo ✓")
                                            else L10n.text(lang, "من المعرض", "Gallery"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isCustomPicked) EmeraldFloodlight else ChalkWhite,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            items(CoachPortraitPresets, key = { it.id }) { preset ->
                                val isSelected = selectedPortraitId == preset.id
                                Surface(
                                    color = if (isSelected) GoldContainer.copy(alpha = 0.35f) else PitchCardElevated,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) ChampionshipGold else Color.White.copy(alpha = 0.1f)
                                    ),
                                    modifier = Modifier
                                        .width(96.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedPortraitId = preset.id }
                                        .testTag("coach_portrait_${preset.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        ) {
                                            AsyncImage(
                                                model = preset.drawableRes,
                                                contentDescription = if (lang == AppLanguage.ARABIC) preset.labelAr else preset.labelEn,
                                                contentScale = ContentScale.Crop,
                                                placeholder = if (isPreview) painterResource(id = preset.drawableRes) else null,
                                                error = painterResource(id = preset.drawableRes),
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = ChampionshipGold,
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(3.dp)
                                                        .size(18.dp)
                                                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(50))
                                                )
                                            }
                                        }
                                        Text(
                                            if (lang == AppLanguage.ARABIC) preset.labelAr else preset.labelEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) ChampionshipGold else ChalkWhite,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            L10n.text(lang, "الجنسية", "Nationality"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MutedSlate
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

            // Style & Philosophy Card
            Surface(
                color = PitchCard,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(L10n.text(lang, "تصفيفة الشعر", "Hair Style"), style = MaterialTheme.typography.labelLarge, color = MutedSlate)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        Text(L10n.text(lang, "الزي", "Outfit"), style = MaterialTheme.typography.labelLarge, color = MutedSlate)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        Text(L10n.text(lang, "الفلسفة التدريبية", "Coaching Philosophy"), style = MaterialTheme.typography.labelLarge, color = EmeraldFloodlight)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

        // Bottom CTA Bar
        Surface(color = PitchSurface, tonalElevation = 0.dp) {
            Column {
                HorizontalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.06f))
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
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(54.dp)
                        .testTag("launch_career_btn"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldFloodlight,
                        contentColor = Color(0xFF042112)
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color(0xFF042112))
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
    }
}

@Composable
fun StarterClubSelectionScreen(
    lang: AppLanguage,
    career: CareerSaveState,
    onSelectClub: (String) -> Unit
) {
    val tier1Leagues = remember(career.leagues) {
        career.leagues.filter { it.tier == 1 }
    }
    var selectedLeagueId by remember(tier1Leagues) {
        mutableStateOf(tier1Leagues.firstOrNull { it.id == "egy_1" }?.id ?: tier1Leagues.firstOrNull()?.id.orEmpty())
    }
    var searchQuery by remember { mutableStateOf("") }

    val filteredClubs = remember(career.clubs, selectedLeagueId, searchQuery) {
        val q = searchQuery.trim().lowercase()
        career.clubs
            .filter { club ->
                val leagueMatch = selectedLeagueId.isBlank() || club.leagueId == selectedLeagueId || q.isNotBlank()
                val textMatch = q.isBlank() ||
                    club.nameAr.lowercase().contains(q) ||
                    club.nameEn.lowercase().contains(q) ||
                    club.shortName.lowercase().contains(q) ||
                    club.country.lowercase().contains(q)
                leagueMatch && textMatch
            }
            .sortedByDescending { it.reputation }
    }
    val leagueMap = remember(tier1Leagues) { tier1Leagues.associateBy { it.id } }
    val topStarsByClub = remember(career.players) {
        career.players
            .asSequence()
            .filter { it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
            .groupBy { it.clubId }
            .mapValues { (_, list) ->
                list.sortedByDescending { it.overall }.take(2)
            }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        val isWide = maxWidth >= 720.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PitchSurface)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        L10n.text(lang, "اختر ناديك", "Choose Your Club"),
                        style = MaterialTheme.typography.titleLarge,
                        color = ChalkWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        L10n.text(
                            lang,
                            "كل دوريات العالم للدرجة الأولى فقط",
                            "Top-division world leagues only"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                }
                Surface(color = GoldContainer, shape = RoundedCornerShape(10.dp)) {
                    Text(
                        "${filteredClubs.size} ${L10n.text(lang, "نادي", "Clubs")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampionshipGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.06f))

            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(L10n.text(lang, "ابحث عن أي نادي أو دولة...", "Search any club or country..."), maxLines = 1) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedLeagueId.isBlank(),
                            onClick = { selectedLeagueId = "" },
                            label = { Text(L10n.text(lang, "الكل", "All"), maxLines = 1) }
                        )
                    }
                    items(tier1Leagues, key = { it.id }) { lg ->
                        FilterChip(
                            selected = selectedLeagueId == lg.id,
                            onClick = { selectedLeagueId = lg.id },
                            label = {
                                Text(
                                    "${nationalityFlagCode(lg.country)} ${if (lang == AppLanguage.ARABIC) lg.nameAr else lg.nameEn}",
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            }

            if (isWide) {
                val clubRows = remember(filteredClubs) { filteredClubs.chunked(2) }
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    items(clubRows, key = { row -> row.joinToString("_") { it.id } }) { rowClubs ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowClubs.forEach { club ->
                                StarterClubCard(
                                    lang = lang,
                                    club = club,
                                    league = leagueMap[club.leagueId],
                                    topStars = topStarsByClub[club.id].orEmpty(),
                                    onSelect = { onSelectClub(club.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowClubs.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 18.dp)
                ) {
                    items(filteredClubs, key = { it.id }) { club ->
                        StarterClubCard(
                            lang = lang,
                            club = club,
                            league = leagueMap[club.leagueId],
                            topStars = topStarsByClub[club.id].orEmpty(),
                            onSelect = { onSelectClub(club.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StarterClubCard(
    lang: AppLanguage,
    club: Club,
    league: League?,
    topStars: List<Player>,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PitchCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
        onClick = onSelect,
        modifier = modifier.testTag("starter_club_${club.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ClubKitBadge(club.primaryColorHex, club.secondaryColorHex, club.kitPattern, club.shortName, size = 46.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (topStars.isNotEmpty()) {
                    Text(
                        topStars.joinToString(" • ") { "${it.name.substringBefore(" (")} (${it.overall})" },
                        style = MaterialTheme.typography.labelSmall,
                        color = SkyCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "REP ${club.reputation}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = ChampionshipGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        CareerEngine.formatMoney(club.transferBudget),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = EmeraldFloodlight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Button(
                onClick = onSelect,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("pick_starter_${club.id}"),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldFloodlight,
                    contentColor = Color(0xFF042112)
                )
            ) {
                Text(
                    L10n.text(lang, "اختيار", "Pick"),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}
