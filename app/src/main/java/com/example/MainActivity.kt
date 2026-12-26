package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.Coil
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.memory.MemoryCache
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.engine.CareerEngine
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.online.OnlineLeagueScreen
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.util.SponsorAdHelper
import com.example.viewmodel.CelebrationEvent
import com.example.viewmodel.GameViewModel

enum class AppDestination {
    HOME, SQUAD, TRANSFERS, WORLD, CLUB, SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Lean, high-speed image pipeline tuned for low RAM & cool thermals
        Coil.setImageLoader(
            ImageLoader.Builder(this)
                .memoryCache {
                    MemoryCache.Builder(this)
                        .maxSizePercent(0.18)
                        .build()
                }
                .crossfade(180)
                .allowHardware(true)
                .respectCacheHeaders(false)
                .build()
        )
        enableEdgeToEdge()
        setContent {
            val vm: GameViewModel = viewModel()
            val lang by vm.language.collectAsStateWithLifecycle()
            val visualTheme by vm.visualTheme.collectAsStateWithLifecycle()
            val ownerSettings by vm.ownerSettings.collectAsStateWithLifecycle()
            val saveSlots by vm.saveSlots.collectAsStateWithLifecycle()
            val career by vm.career.collectAsStateWithLifecycle()
            val liveMatch by vm.liveMatch.collectAsStateWithLifecycle()
            val matchSpeed by vm.matchSpeed.collectAsStateWithLifecycle()
            val isPaused by vm.isMatchPaused.collectAsStateWithLifecycle()
            val cameraMode by vm.cameraMode.collectAsStateWithLifecycle()
            val commentator by vm.commentator.collectAsStateWithLifecycle()
            val soundEnabled by vm.soundEnabled.collectAsStateWithLifecycle()
            val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()
            val isLoading by vm.isLoading.collectAsStateWithLifecycle()
            val celebration by vm.celebrationEvent.collectAsStateWithLifecycle()
            val context = LocalContext.current
            val lifecycleOwner = LocalLifecycleOwner.current

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        vm.claimPendingSponsorAdRewardOnReturn()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val snackbarHostState = remember { SnackbarHostState() }
            LaunchedEffect(toastMessage) {
                val msg = toastMessage
                if (msg != null) {
                    snackbarHostState.showSnackbar(msg)
                    vm.clearToast()
                }
            }

            val layoutDirection = if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                PitchBossTheme(
                    visualTheme = visualTheme,
                    isArabic = lang == AppLanguage.ARABIC
                ) {
                    val activeCareer = career
                    val activeLive = liveMatch
                    var currentDest by remember { mutableStateOf(AppDestination.HOME) }
                    var worldInitialTab by remember { mutableIntStateOf(0) }
                    var squadInitialTab by remember { mutableIntStateOf(0) }
                    var showMenuSettings by remember { mutableStateOf(false) }
                    var showOnlineLeague by remember { mutableStateOf(false) }

                    val navRailColors = NavigationRailItemDefaults.colors(
                        selectedIconColor = Color(0xFF032110),
                        selectedTextColor = EmeraldFloodlight,
                        indicatorColor = EmeraldFloodlight,
                        unselectedIconColor = MutedSlate,
                        unselectedTextColor = MutedSlate
                    )
                    val navBarColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF032110),
                        selectedTextColor = EmeraldFloodlight,
                        indicatorColor = EmeraldFloodlight,
                        unselectedIconColor = MutedSlate,
                        unselectedTextColor = MutedSlate
                    )

                    val showCareerNav = activeCareer != null && activeCareer.hasSelectedStarterClub && activeLive == null
                    val unreadInboxCount = remember(activeCareer?.inbox) {
                        activeCareer?.inbox?.count { !it.isRead } ?: 0
                    }
                    val marketAlertCount = activeCareer?.transferOffers?.size ?: 0
                    val pendingJobsCount = activeCareer?.pendingJobOffers?.size ?: 0

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isCompactWidth = maxWidth < 720.dp

                        Scaffold(
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            containerColor = MaterialTheme.colorScheme.background,
                            bottomBar = {
                                if (showCareerNav && isCompactWidth) {
                                    Column(modifier = Modifier.fillMaxWidth().background(PitchSurface)) {
                                        HorizontalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.06f))
                                        NavigationBar(
                                            containerColor = PitchSurface,
                                            tonalElevation = 0.dp,
                                            windowInsets = WindowInsets.navigationBars
                                        ) {
                                            NavigationBarItem(
                                                selected = currentDest == AppDestination.HOME,
                                                onClick = { currentDest = AppDestination.HOME },
                                                colors = navBarColors,
                                                icon = {
                                                    BadgedBox(badge = {
                                                        if (unreadInboxCount > 0) Badge(containerColor = CrimsonRed) { Text("$unreadInboxCount") }
                                                    }) {
                                                        Icon(Icons.Rounded.Home, contentDescription = "Home")
                                                    }
                                                },
                                                label = { Text(L10n.text(lang, "الرئيسية", "Home"), maxLines = 1) }
                                            )
                                            NavigationBarItem(
                                                selected = currentDest == AppDestination.SQUAD,
                                                onClick = {
                                                    squadInitialTab = 0
                                                    currentDest = AppDestination.SQUAD
                                                },
                                                colors = navBarColors,
                                                icon = { Icon(Icons.Rounded.Groups, contentDescription = "Squad") },
                                                label = { Text(L10n.text(lang, "التشكيلة", "Squad"), maxLines = 1) }
                                            )
                                            NavigationBarItem(
                                                selected = currentDest == AppDestination.TRANSFERS,
                                                onClick = {
                                                    worldInitialTab = 0
                                                    currentDest = AppDestination.TRANSFERS
                                                },
                                                colors = navBarColors,
                                                icon = {
                                                    BadgedBox(badge = {
                                                        if (marketAlertCount > 0) {
                                                            Badge { Text("$marketAlertCount") }
                                                        } else if (activeCareer?.isDeadlineDay == true) {
                                                            Badge(containerColor = CrimsonRed) { Text("!") }
                                                        }
                                                    }) {
                                                        Icon(Icons.Rounded.SwapHoriz, contentDescription = "Transfers")
                                                    }
                                                },
                                                label = { Text(L10n.text(lang, "السوق", "Market"), maxLines = 1) }
                                            )
                                            NavigationBarItem(
                                                selected = currentDest == AppDestination.WORLD,
                                                onClick = {
                                                    worldInitialTab = 3
                                                    currentDest = AppDestination.WORLD
                                                },
                                                colors = navBarColors,
                                                icon = {
                                                    BadgedBox(badge = {
                                                        if (pendingJobsCount > 0) Badge(containerColor = ChampionshipGold) {
                                                            Text("$pendingJobsCount", color = Color.Black)
                                                        }
                                                    }) {
                                                        Icon(Icons.Rounded.Public, contentDescription = "World")
                                                    }
                                                },
                                                label = { Text(L10n.text(lang, "البطولات", "World"), maxLines = 1) }
                                            )
                                            NavigationBarItem(
                                                selected = currentDest == AppDestination.CLUB || currentDest == AppDestination.SETTINGS,
                                                onClick = { currentDest = AppDestination.CLUB },
                                                colors = navBarColors,
                                                icon = { Icon(Icons.Rounded.AccountBalance, contentDescription = "Club") },
                                                label = { Text(L10n.text(lang, "النادي", "Club"), maxLines = 1) }
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                Row(modifier = Modifier.fillMaxSize()) {
                                    if (showCareerNav && !isCompactWidth) {
                                        NavigationRail(
                                            containerColor = PitchSurface,
                                            header = {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                                    modifier = Modifier.padding(top = 10.dp, bottom = 8.dp)
                                                ) {
                                                    val isPreviewCrest = LocalInspectionMode.current
                                                    AsyncImage(
                                                        model = R.drawable.ic_capitano_crest_1797554315313,
                                                        contentDescription = "كابيتانو - Capitano",
                                                        contentScale = ContentScale.Crop,
                                                        placeholder = if (isPreviewCrest) painterResource(id = R.drawable.ic_capitano_crest_1797554315313) else null,
                                                        modifier = Modifier
                                                            .size(36.dp)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .border(1.dp, ChampionshipGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                                    )
                                                    Text(
                                                        text = "كابيتانو",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ChampionshipGold,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            },
                                            modifier = Modifier.fillMaxHeight()
                                        ) {
                                            NavigationRailItem(
                                                selected = currentDest == AppDestination.HOME,
                                                onClick = { currentDest = AppDestination.HOME },
                                                colors = navRailColors,
                                                icon = {
                                                    BadgedBox(badge = {
                                                        if (unreadInboxCount > 0) Badge(containerColor = CrimsonRed) { Text("$unreadInboxCount") }
                                                    }) {
                                                        Icon(Icons.Rounded.Home, contentDescription = "Home")
                                                    }
                                                },
                                                label = { Text(L10n.text(lang, "الرئيسية", "Home")) }
                                            )
                                            NavigationRailItem(
                                                selected = currentDest == AppDestination.SQUAD,
                                                onClick = {
                                                    squadInitialTab = 0
                                                    currentDest = AppDestination.SQUAD
                                                },
                                                colors = navRailColors,
                                                icon = { Icon(Icons.Rounded.Groups, contentDescription = "Squad") },
                                                label = { Text(L10n.text(lang, "التشكيلة", "Squad")) }
                                            )
                                            NavigationRailItem(
                                                selected = currentDest == AppDestination.TRANSFERS,
                                                onClick = {
                                                    worldInitialTab = 0
                                                    currentDest = AppDestination.TRANSFERS
                                                },
                                                colors = navRailColors,
                                                icon = {
                                                    BadgedBox(badge = {
                                                        if (marketAlertCount > 0) {
                                                            Badge { Text("$marketAlertCount") }
                                                        } else if (activeCareer?.isDeadlineDay == true) {
                                                            Badge(containerColor = CrimsonRed) { Text("!") }
                                                        }
                                                    }) {
                                                        Icon(Icons.Rounded.SwapHoriz, contentDescription = "Transfers")
                                                    }
                                                },
                                                label = { Text(L10n.text(lang, "السوق", "Market")) }
                                            )
                                            NavigationRailItem(
                                                selected = currentDest == AppDestination.WORLD,
                                                onClick = {
                                                    worldInitialTab = 3
                                                    currentDest = AppDestination.WORLD
                                                },
                                                colors = navRailColors,
                                                icon = {
                                                    BadgedBox(badge = {
                                                        if (pendingJobsCount > 0) Badge(containerColor = ChampionshipGold) {
                                                            Text("$pendingJobsCount", color = Color.Black)
                                                        }
                                                    }) {
                                                        Icon(Icons.Rounded.Public, contentDescription = "World")
                                                    }
                                                },
                                                label = { Text(L10n.text(lang, "البطولات", "World")) }
                                            )
                                            NavigationRailItem(
                                                selected = currentDest == AppDestination.CLUB,
                                                onClick = { currentDest = AppDestination.CLUB },
                                                colors = navRailColors,
                                                icon = { Icon(Icons.Rounded.AccountBalance, contentDescription = "Club") },
                                                label = { Text(L10n.text(lang, "النادي", "Club")) }
                                            )
                                            Spacer(Modifier.weight(1f))
                                            NavigationRailItem(
                                                selected = currentDest == AppDestination.SETTINGS,
                                                onClick = { currentDest = AppDestination.SETTINGS },
                                                colors = navRailColors,
                                                icon = { Icon(Icons.Rounded.Settings, contentDescription = "Settings") },
                                                label = { Text(L10n.text(lang, "الإعدادات", "Settings")) }
                                            )
                                        }
                                        VerticalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.06f))
                                    }

                                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                        when {
                                            activeCareer == null && showMenuSettings -> {
                                                BackHandler { showMenuSettings = false }
                                                SettingsScreen(
                                                    lang = lang,
                                                    visualTheme = visualTheme,
                                                    ownerSettings = ownerSettings,
                                                    cameraMode = cameraMode,
                                                    commentator = commentator,
                                                    soundEnabled = soundEnabled,
                                                    matchSpeed = matchSpeed,
                                                    vm = vm,
                                                    onBack = { showMenuSettings = false }
                                                )
                                            }
                                            activeCareer == null && showOnlineLeague -> {
                                                BackHandler { showOnlineLeague = false }
                                                OnlineLeagueScreen(
                                                    lang = lang,
                                                    onBackToMenu = { showOnlineLeague = false }
                                                )
                                            }
                                            activeCareer == null -> {
                                                MainMenuScreen(
                                                    lang = lang,
                                                    visualTheme = visualTheme,
                                                    saveSlots = saveSlots,
                                                    pendingSponsorGrants = ownerSettings.pendingSponsorGrants,
                                                    isLoading = isLoading,
                                                    onOpenSettings = { showMenuSettings = true },
                                                    onOpenOnlineLeague = { showOnlineLeague = true },
                                                    onChangeLanguage = vm::setLanguage,
                                                    onChangeTheme = vm::setVisualTheme,
                                                    onLoadSlot = { slotId -> vm.loadCareerSlot(slotId) {} },
                                                    onDeleteSlot = vm::deleteCareerSlot,
                                                    onWatchSponsorAd = {
                                                        vm.markSponsorAdClicked(SponsorAdHelper.SOURCE_MAIN_MENU)
                                                        if (!SponsorAdHelper.openSponsorAdInNewPage(context)) {
                                                            vm.notify(L10n.text(lang, "تعذر فتح المتصفح", "Could not open browser"))
                                                        }
                                                    },
                                                    onCreateCareer = { slotId, mName, nat, app, mode, cName, cCity, cPri, cSec, cPat, philosophy ->
                                                        vm.createNewCareer(slotId, mName, nat, app, mode, cName, cCity, cPri, cSec, cPat, philosophy) {}
                                                    }
                                                )
                                            }
                                            !activeCareer.hasSelectedStarterClub -> {
                                                BackHandler { vm.exitToMainMenu() }
                                                StarterClubSelectionScreen(
                                                    lang = lang,
                                                    career = activeCareer,
                                                    onSelectClub = vm::selectStarterClub
                                                )
                                            }
                                            activeLive != null -> {
                                                LiveMatchScreen(
                                                    lang = lang,
                                                    career = activeCareer,
                                                    live = activeLive,
                                                    speed = matchSpeed,
                                                    isPaused = isPaused,
                                                    cameraMode = cameraMode,
                                                    commentator = commentator,
                                                    vm = vm,
                                                    onMatchFinished = { currentDest = AppDestination.HOME }
                                                )
                                            }
                                            else -> {
                                                if (currentDest != AppDestination.HOME) {
                                                    BackHandler { currentDest = AppDestination.HOME }
                                                }
                                                Crossfade(
                                                    targetState = currentDest,
                                                    animationSpec = tween(durationMillis = 150),
                                                    label = "career_dest"
                                                ) { dest ->
                                                    when (dest) {
                                                        AppDestination.HOME -> DashboardScreen(
                                                            lang = lang,
                                                            career = activeCareer,
                                                            nextFixture = vm.nextLeagueFixture(),
                                                            vm = vm,
                                                            onNavigateToMatch = {},
                                                            onNavigateToJobs = {
                                                                worldInitialTab = 2
                                                                currentDest = AppDestination.TRANSFERS
                                                            },
                                                            onNavigateToMarket = {
                                                                worldInitialTab = 0
                                                                currentDest = AppDestination.TRANSFERS
                                                            },
                                                            onNavigateToExtras = { currentDest = AppDestination.CLUB },
                                                            onNavigateToTactics = {
                                                                squadInitialTab = 0
                                                                currentDest = AppDestination.SQUAD
                                                            },
                                                            onNavigateToSquadList = {
                                                                squadInitialTab = 1
                                                                currentDest = AppDestination.SQUAD
                                                            },
                                                            onNavigateToTraining = {
                                                                squadInitialTab = 3
                                                                currentDest = AppDestination.SQUAD
                                                            },
                                                            onNavigateToWorld = {
                                                                worldInitialTab = 3
                                                                currentDest = AppDestination.WORLD
                                                            },
                                                            onOpenSettings = {
                                                                currentDest = AppDestination.SETTINGS
                                                            }
                                                        )
                                                        AppDestination.SQUAD -> SquadTacticsScreen(
                                                            lang = lang,
                                                            career = activeCareer,
                                                            vm = vm,
                                                            initialTab = squadInitialTab,
                                                            onNavigateToMatch = {}
                                                        )
                                                        AppDestination.TRANSFERS -> TransfersWorldScreen(
                                                            lang = lang,
                                                            career = activeCareer,
                                                            vm = vm,
                                                            initialTab = worldInitialTab,
                                                            onNavigateToMatch = {}
                                                        )
                                                        AppDestination.WORLD -> TransfersWorldScreen(
                                                            lang = lang,
                                                            career = activeCareer,
                                                            vm = vm,
                                                            initialTab = 3,
                                                            onNavigateToMatch = {}
                                                        )
                                                        AppDestination.CLUB -> ClubExtrasScreen(
                                                            lang = lang,
                                                            visualTheme = visualTheme,
                                                            career = activeCareer,
                                                            vm = vm,
                                                            onExitToMenu = vm::exitToMainMenu,
                                                            onNavigateToMatch = {}
                                                        )
                                                        AppDestination.SETTINGS -> SettingsScreen(
                                                            lang = lang,
                                                            visualTheme = visualTheme,
                                                            ownerSettings = ownerSettings,
                                                            cameraMode = cameraMode,
                                                            commentator = commentator,
                                                            soundEnabled = soundEnabled,
                                                            matchSpeed = matchSpeed,
                                                            vm = vm,
                                                            onBack = { currentDest = AppDestination.HOME }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                            // Non-blocking translucent progress indicator during heavy background world/season ops
                            if (isLoading && activeCareer != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(PitchObsidian.copy(alpha = 0.65f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        color = PitchCardElevated,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, PitchBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                            Text(
                                                L10n.text(lang, "جاري تجهيز البيانات...", "Updating world..."),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ChalkWhite
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    when (val ev = celebration) {
                        is CelebrationEvent.TrophyWon -> {
                            AlertDialog(
                                onDismissRequest = { vm.clearCelebrationEvent() },
                                containerColor = PitchCardElevated,
                                title = {
                                    Text(
                                        L10n.text(lang, "ليلة التتويج والمجد", "Champions Trophy Lifted"),
                                        color = ChampionshipGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(118.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                        ) {
                                            val isPreviewTrophy = LocalInspectionMode.current
                                            AsyncImage(
                                                model = R.drawable.img_trophy_cabinet_1797296945509,
                                                contentDescription = "Trophy Celebration",
                                                contentScale = ContentScale.Crop,
                                                placeholder = if (isPreviewTrophy) painterResource(id = R.drawable.img_trophy_cabinet_1797296945509) else null,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(Color.Transparent, PitchObsidian.copy(alpha = 0.88f))
                                                        )
                                                    )
                                            )
                                            Surface(
                                                color = ChampionshipGold,
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)
                                            ) {
                                                Text(
                                                    "${ev.clubName} • +REP",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = Color.Black,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            if (lang == AppLanguage.ARABIC) ev.titleAr else ev.titleEn,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            L10n.text(
                                                lang,
                                                "سُجّل اللقب الذهبي باسمك في متحف نادي ${ev.clubName} وسيرتك الذاتية.",
                                                "Engraved in ${ev.clubName}'s Trophy Museum & your Manager CV."
                                            ),
                                            color = MutedSlate
                                        )
                                    }
                                },
                                confirmButton = {
                                    Button(
                                        onClick = { vm.clearCelebrationEvent() },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = Color.Black)
                                    ) {
                                        Text(L10n.text(lang, "احتفال ومتابعة", "Celebrate & Continue"), fontWeight = FontWeight.Bold)
                                    }
                                }
                            )
                        }
                        is CelebrationEvent.JobOfferAlert -> {
                            val offer = ev.offer
                            AlertDialog(
                                onDismissRequest = { vm.clearCelebrationEvent() },
                                containerColor = PitchCardElevated,
                                title = {
                                    Text(
                                        L10n.text(lang, "عرض تدريب رسمي جديد", "Official Job Offer"),
                                        color = ChampionshipGold
                                    )
                                },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            if (lang == AppLanguage.ARABIC) offer.clubNameAr else offer.clubNameEn,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White
                                        )
                                        Text(
                                            if (lang == AppLanguage.ARABIC) offer.triggerReasonAr else offer.triggerReasonEn,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = EmeraldFloodlight
                                        )
                                        Text(
                                            "${L10n.text(lang, "الراتب:", "Salary:")} ${CareerEngine.formatMoney(offer.weeklySalary)}/w • ${L10n.text(lang, "ميزانية الصفقات:", "Budget:")} ${CareerEngine.formatMoney(offer.transferBudget)}",
                                            color = Color.White
                                        )
                                        Text(
                                            "${L10n.text(lang, "الهدف:", "Board Goal:")} ${if (lang == AppLanguage.ARABIC) offer.boardGoalAr else offer.boardGoalEn}",
                                            color = MutedSlate
                                        )
                                        Surface(color = PitchObsidian, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.6f))) {
                                            Text(
                                                L10n.text(lang, "أمامك ${offer.daysRemaining} أيام للرد • الرفض بدون خصم", "${offer.daysRemaining} turns to respond • Zero penalty"),
                                                color = ChampionshipGold,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                },
                                confirmButton = {
                                    Button(onClick = { vm.acceptJobOffer(offer) }) {
                                        Text(L10n.text(lang, "قبول وتولي التدريب", "Accept & Sign"))
                                    }
                                },
                                dismissButton = {
                                    OutlinedButton(onClick = { vm.rejectJobOffer(offer.id) }) {
                                        Text(L10n.text(lang, "رفض العرض", "Decline"))
                                    }
                                }
                            )
                        }
                        is CelebrationEvent.SeasonRecap -> {
                            val clubTitle = if (lang == AppLanguage.ARABIC) ev.clubNameAr else ev.clubNameEn
                            val leagueTitle = if (lang == AppLanguage.ARABIC) ev.leagueNameAr else ev.leagueNameEn
                            AlertDialog(
                                onDismissRequest = { vm.clearCelebrationEvent() },
                                containerColor = PitchCardElevated,
                                title = {
                                    Text(
                                        when {
                                            ev.wonLeagueTitle -> L10n.text(lang, "بطل $leagueTitle — الموسم ${ev.finishedSeason}", "Champions — Season ${ev.finishedSeason}")
                                            ev.promotedToEn != null -> L10n.text(lang, "صعود رسمي — ختام الموسم ${ev.finishedSeason}", "Promoted — Season ${ev.finishedSeason}")
                                            else -> L10n.text(lang, "حصاد الموسم ${ev.finishedSeason}", "Season ${ev.finishedSeason} Recap")
                                        },
                                        color = if (ev.wonLeagueTitle) ChampionshipGold else if (ev.promotedToEn != null) EmeraldFloodlight else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            "$clubTitle • ${L10n.text(lang, "المركز", "Rank")}: #${ev.finalRank} / ${ev.totalTeams}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ChampionshipGold
                                        )
                                        if (ev.promotedToEn != null) {
                                            Surface(color = EmeraldFloodlight.copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, EmeraldFloodlight)) {
                                                Text(
                                                    L10n.text(lang, "صعود رسمي إلى: ${ev.promotedToAr}", "Promoted to: ${ev.promotedToEn}"),
                                                    color = EmeraldFloodlight,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        }
                                        if (ev.relegatedToEn != null) {
                                            Surface(color = CrimsonRed.copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, CrimsonRed)) {
                                                Text(
                                                    L10n.text(lang, "هبوط إلى: ${ev.relegatedToAr}", "Relegated to: ${ev.relegatedToEn}"),
                                                    color = CrimsonRed,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            "${L10n.text(lang, "جائزة الموسم:", "Season Prize:")} ${CareerEngine.formatMoney(ev.prizeEarned)}",
                                            color = EmeraldFloodlight
                                        )
                                        Text(
                                            "${L10n.text(lang, "هداف الدوري:", "Golden Boot:")} ${ev.topScorer}",
                                            color = Color.White
                                        )
                                        Text(
                                            "${L10n.text(lang, "أفضل لاعب:", "Player of Season:")} ${ev.bestPlayer}",
                                            color = MutedSlate
                                        )
                                        Text(
                                            L10n.text(lang, "انضم 3 ناشئين للأكاديمية وفُتحت سوق الانتقالات الصيفية.", "3 Youth prospects joined & Summer Transfer Window is OPEN."),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ChampionshipGold
                                        )
                                    }
                                },
                                confirmButton = {
                                    Button(
                                        onClick = { vm.clearCelebrationEvent() },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = Color.Black)
                                    ) {
                                        Text(L10n.text(lang, "ابدأ الموسم ${ev.finishedSeason + 1}", "Start Season ${ev.finishedSeason + 1}"), fontWeight = FontWeight.Bold)
                                    }
                                }
                            )
                        }
                        null -> Unit
                    }
                    }
                }
            }
        }
    }
}
