package com.example.online

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.KitPattern
import com.example.data.model.MatchEvent
import com.example.data.model.MatchEventType
import com.example.data.world.WorldCatalog
import com.example.engine.CareerEngine
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.R
import com.example.ui.components.AdaptiveTwoPane
import com.example.ui.components.AnimatedFloodlightOverlay
import com.example.ui.components.CapitanoScreenHeader
import com.example.ui.components.CinematicHeroBanner
import com.example.ui.components.ClubKitBadge
import com.example.ui.components.LivePulseDot
import com.example.ui.components.MatchDramaViewport
import com.example.ui.theme.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun OnlineLeagueScreen(
    lang: AppLanguage,
    onBackToMenu: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var authLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showAiBotMatch by remember { mutableStateOf(false) }
    var botRatingPoints by remember { mutableIntStateOf(1200) }
    var botWins by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            OnlineAuthHelper.attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {}
            )
        }
    }

    BackHandler { onBackToMenu() }

    val signedUser = currentUser
    if (signedUser == null) {
        // Google Sign-In Gate (Offline Career remains 100% playable without login)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedFloodlightOverlay(
                primaryBeamColor = SkyCyan,
                secondaryBeamColor = EmeraldFloodlight,
                modifier = Modifier.fillMaxSize()
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, SkyCyan.copy(alpha = 0.65f)),
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CinematicHeroBanner(
                        drawableRes = R.drawable.img_online_arena_hero_1798276606926,
                        contentDescription = L10n.text(lang, "ساحة الأونلاين العالمية", "Global Online Arena"),
                        accentColor = SkyCyan,
                        height = 158.dp,
                        cornerRadius = 18.dp,
                        scrimTopAlpha = 0.16f,
                        scrimBottomAlpha = 0.90f,
                        enableLightSweep = true
                    ) {
                        IconButton(
                            onClick = onBackToMenu,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .background(PitchObsidian.copy(alpha = 0.6f), CircleShape)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChalkWhite)
                        }
                        Surface(
                            color = PitchObsidian.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.6f)),
                            modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                LivePulseDot(color = EmeraldFloodlight, size = 5.dp)
                                Text(
                                    L10n.text(lang, "أونلاين • AI", "LIVE • AI"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = SkyCyan,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                L10n.text(lang, "كابيتانو • رومات الأونلاين", "Capitano • Online Arena"),
                                style = MaterialTheme.typography.titleLarge,
                                color = ChalkWhite,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                L10n.text(
                                    lang,
                                    "نافس أصحابك لايف أو واجه البوت الذكي فوراً!",
                                    "Compete with friends live or challenge the AI Bot instantly!"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = ChalkWhite.copy(alpha = 0.8f)
                            )
                        }
                    }
                    if (!authError.isNullOrBlank()) {
                        Surface(color = CrimsonRed.copy(alpha = 0.2f), shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, CrimsonRed)) {
                            Text(
                                authError!!,
                                color = Color.White,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onBackToMenu,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(L10n.text(lang, "رجوع للأوفلاين", "Back Offline"))
                        }
                        Button(
                            onClick = {
                                authLoading = true
                                authError = null
                                OnlineAuthHelper.onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onAuthSuccess = {
                                        authLoading = false
                                        currentUser = Firebase.auth.currentUser
                                    },
                                    onAuthError = { msg ->
                                        authLoading = false
                                        authError = msg
                                    },
                                    onAuthCancelled = {
                                        authLoading = false
                                    }
                                )
                            },
                            enabled = !authLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = Color.Black),
                            modifier = Modifier.weight(1.4f).height(52.dp).testTag("online_google_signin_btn"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (authLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.Black, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.AccountCircle, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(L10n.text(lang, "تسجيل الدخول بجوجل", "Sign in with Google"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { showAiBotMatch = true },
                        border = BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldFloodlight),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("online_gate_bot_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            L10n.text(lang, "منافسة فورية ضد بوت ذكي (AI Bot) • $botRatingPoints pts", "Instant AI Bot Match • $botRatingPoints pts"),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        if (showAiBotMatch) {
            OnlineAiBotMatchDialog(
                lang = lang,
                playerName = L10n.text(lang, "كابتن", "Captain"),
                currentRating = botRatingPoints,
                onMatchFinished = { delta, won ->
                    botRatingPoints = (botRatingPoints + delta).coerceAtLeast(800)
                    if (won) botWins++
                },
                onDismiss = { showAiBotMatch = false }
            )
        }
        return
    }

    val uid = signedUser.uid
    val displayName = signedUser.displayName?.takeIf { it.isNotBlank() } ?: "كابتن"

    key(uid) {
        val onlineVm: OnlineLeagueViewModel = viewModel(
            key = uid,
            factory = viewModelFactory {
                initializer {
                    OnlineLeagueViewModel(OnlineLeagueRepository(context), uid)
                }
            }
        )
        OnlineLeagueAuthenticatedContent(
            lang = lang,
            userDisplayName = displayName,
            vm = onlineVm,
            botRatingPoints = botRatingPoints,
            botWins = botWins,
            onPlayAiBot = { showAiBotMatch = true },
            onSignOut = {
                OnlineAuthHelper.signOut(credentialManager, scope) {
                    currentUser = null
                }
            },
            onBackToMenu = onBackToMenu
        )
    }

    if (showAiBotMatch) {
        OnlineAiBotMatchDialog(
            lang = lang,
            playerName = displayName,
            currentRating = botRatingPoints,
            onMatchFinished = { delta, won ->
                botRatingPoints = (botRatingPoints + delta).coerceAtLeast(800)
                if (won) botWins++
            },
            onDismiss = { showAiBotMatch = false }
        )
    }
}

@Composable
private fun OnlineLeagueAuthenticatedContent(
    lang: AppLanguage,
    userDisplayName: String,
    vm: OnlineLeagueViewModel,
    botRatingPoints: Int,
    botWins: Int,
    onPlayAiBot: () -> Unit,
    onSignOut: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val activeRoom by vm.activeRoom.collectAsStateWithLifecycle()
    val teams by vm.activeRoomTeams.collectAsStateWithLifecycle()
    val chat by vm.activeRoomChat.collectAsStateWithLifecycle()
    val transfers by vm.activeRoomTransfers.collectAsStateWithLifecycle()
    val fixtures by vm.activeRoomFixtures.collectAsStateWithLifecycle()
    val history by vm.activeRoomHistory.collectAsStateWithLifecycle()
    val publicRoomsState by vm.publicRooms.collectAsStateWithLifecycle()
    val myRoomsState by vm.myRooms.collectAsStateWithLifecycle()
    val championsState by vm.globalChampions.collectAsStateWithLifecycle()
    val actionMsg by vm.actionMessage.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()

    val snackbarHost = remember { SnackbarHostState() }
    LaunchedEffect(actionMsg) {
        val msg = actionMsg
        if (!msg.isNullOrBlank()) {
            snackbarHost.showSnackbar(msg)
            vm.clearMessage()
        }
    }

    if (activeRoom != null) {
        BackHandler { vm.selectRoom(null) }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHost) }) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(14.dp)
        ) {
            val room = activeRoom
            if (room == null) {
                OnlineRoomLobby(
                    lang = lang,
                    userDisplayName = userDisplayName,
                    publicRoomsState = publicRoomsState,
                    myRoomsState = myRoomsState,
                    championsState = championsState,
                    isBusy = isBusy,
                    botRatingPoints = botRatingPoints,
                    botWins = botWins,
                    onPlayAiBot = onPlayAiBot,
                    onCreateRoom = vm::createRoom,
                    onJoinCode = vm::joinRoomByCode,
                    onOpenRoom = { vm.selectRoom(it.id) },
                    onSignOut = onSignOut,
                    onBackToMenu = onBackToMenu
                )
            } else {
                OnlineActiveRoomHub(
                    lang = lang,
                    currentUid = vm.currentUserId,
                    userDisplayName = userDisplayName,
                    room = room,
                    teams = teams,
                    chat = chat,
                    transfers = transfers,
                    fixtures = fixtures,
                    history = history,
                    championsState = championsState,
                    isBusy = isBusy,
                    onBackToLobby = { vm.selectRoom(null) },
                    onClaimClub = { clubId -> vm.claimClub(clubId, userDisplayName) },
                    onReleaseClub = vm::releaseClub,
                    onSendChat = { clubName, msg -> vm.sendChat(userDisplayName, clubName, msg) },
                    onSendOffer = { from, to, hint, fee -> vm.sendTransferOffer(from, to, userDisplayName, hint, fee) },
                    onRespondOffer = vm::respondOffer,
                    onPlayNextRound = vm::playNextMatchday,
                    onAdvanceSeason = vm::advanceNextSeason
                )
            }
        }
    }
}

@Composable
private fun OnlineRoomLobby(
    lang: AppLanguage,
    userDisplayName: String,
    publicRoomsState: OnlineUiState<List<OnlineRoom>>,
    myRoomsState: OnlineUiState<List<OnlineRoom>>,
    championsState: OnlineUiState<List<GlobalChampionEntry>>,
    isBusy: Boolean,
    botRatingPoints: Int,
    botWins: Int,
    onPlayAiBot: () -> Unit,
    onCreateRoom: (leagueId: String, roomName: String, managerName: String, publicVisible: Boolean) -> Unit,
    onJoinCode: (String) -> Unit,
    onOpenRoom: (OnlineRoom) -> Unit,
    onSignOut: () -> Unit,
    onBackToMenu: () -> Unit
) {
    var lobbyTab by remember { mutableIntStateOf(0) }
    var roomName by remember { mutableStateOf("") }
    var managerName by remember { mutableStateOf(userDisplayName) }
    var joinCode by remember { mutableStateOf("") }
    var isPublicRoom by remember { mutableStateOf(true) }

    val featuredLeagues = remember {
        WorldCatalog.leagues.filter { it.tier == 1 }
    }
    var selectedLeagueId by remember { mutableStateOf(featuredLeagues.first().id) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CapitanoScreenHeader(
            lang = lang,
            sectionTitle = L10n.text(lang, "رومات الدوري أونلاين", "Online League Rooms")
        )
        CinematicHeroBanner(
            drawableRes = R.drawable.img_online_arena_hero_1798276606926,
            contentDescription = L10n.text(lang, "ساحة الأونلاين العالمية", "Global Online Arena"),
            accentColor = SkyCyan,
            height = 96.dp,
            cornerRadius = 18.dp,
            scrimTopAlpha = 0.24f,
            scrimBottomAlpha = 0.88f,
            enableLightSweep = true
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBackToMenu,
                    modifier = Modifier.background(PitchObsidian.copy(alpha = 0.55f), CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChalkWhite)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LivePulseDot(color = EmeraldFloodlight, size = 5.dp)
                        Text(
                            L10n.text(lang, "الساحة العالمية • $botRatingPoints PTS", "GLOBAL ARENA • $botRatingPoints PTS"),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = SkyCyan,
                            fontWeight = FontWeight.Black,
                            maxLines = 1
                        )
                    }
                    Text(
                        L10n.text(lang, "مرحباً كابتن $userDisplayName", "Welcome, Coach $userDisplayName"),
                        style = MaterialTheme.typography.titleSmall,
                        color = ChalkWhite,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onSignOut,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PitchObsidian.copy(alpha = 0.65f),
                        contentColor = ChalkWhite
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(L10n.text(lang, "تبديل", "Switch"), maxLines = 1)
                }
            }
        }

        AdaptiveTwoPane(
            firstLabel = L10n.text(lang, "إنشاء / انضمام", "Create / Join"),
            secondLabel = L10n.text(lang, "الرومات", "Rooms"),
            firstWeight = 1f,
            secondWeight = 1.1f,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            firstContent = { firstMod ->
            LazyColumn(modifier = firstMod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(L10n.text(lang, "➕ إنشاء روم دوري جديد", "➕ Create Online League Room"), style = MaterialTheme.typography.titleMedium, color = ChampionshipGold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = roomName,
                                    onValueChange = { roomName = it },
                                    label = { Text(L10n.text(lang, "اسم الروم", "Room Name")) },
                                    placeholder = { Text(L10n.text(lang, "مثال: دوري الصحاب", "e.g. Friends League")) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.1f).testTag("online_room_name_input")
                                )
                                OutlinedTextField(
                                    value = managerName,
                                    onValueChange = { managerName = it },
                                    label = { Text(L10n.text(lang, "اسمك كمدرب", "Manager Name")) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Text(L10n.text(lang, "اختر البطولة / الدوري:", "Select League:"), style = MaterialTheme.typography.labelLarge, color = MutedSlate)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(featuredLeagues, key = { it.id }) { lg ->
                                    FilterChip(
                                        selected = selectedLeagueId == lg.id,
                                        onClick = { selectedLeagueId = lg.id },
                                        label = { Text(if (lang == AppLanguage.ARABIC) lg.nameAr else lg.nameEn) }
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(L10n.text(lang, "غرفة عامة (تظهر للجميع)", "Public Room (Discoverable)"), color = ChalkWhite, style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = isPublicRoom, onCheckedChange = { isPublicRoom = it })
                            }
                            Button(
                                onClick = {
                                    onCreateRoom(
                                        selectedLeagueId,
                                        roomName.ifBlank { L10n.text(lang, "دوري كابيتانو", "Capitano League") },
                                        managerName.ifBlank { userDisplayName },
                                        isPublicRoom
                                    )
                                },
                                enabled = !isBusy,
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("create_online_room_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                if (isBusy) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.Black)
                                else Text(L10n.text(lang, "إنشاء الروم وتوليد الكود", "Create Room & Get Code"), fontWeight = FontWeight.Bold)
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
                            Text(L10n.text(lang, "🔑 دخول روم بكود الدعوة", "🔑 Join by Invite Code"), style = MaterialTheme.typography.titleMedium, color = SkyCyan)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = joinCode,
                                    onValueChange = { joinCode = it.uppercase() },
                                    label = { Text(L10n.text(lang, "كود الروم (مثال CAP742)", "Room Code")) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).testTag("join_room_code_input")
                                )
                                Button(
                                    onClick = { onJoinCode(joinCode) },
                                    enabled = !isBusy && joinCode.isNotBlank(),
                                    modifier = Modifier.height(52.dp).testTag("join_room_code_btn"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(L10n.text(lang, "دخول", "Join"), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, SkyCyan.copy(alpha = 0.55f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.SmartToy, contentDescription = null, tint = SkyCyan, modifier = Modifier.size(22.dp))
                                    Text(
                                        L10n.text(lang, "منافسة فورية ضد بوت ذكي", "Quick AI Bot Match"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ChalkWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    color = EmeraldDim,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        "$botRatingPoints PTS • ${botWins}W",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = EmeraldFloodlight,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                L10n.text(
                                    lang,
                                    "لو مفيش مدرب فاتح دلوقتي، العب ضد بوت تكتيكي بيغيّر خطته وقت الماتش وارفع تصنيفك!",
                                    "No human online? Face an adaptive AI coach bot that changes tactics live and climb the ranking!"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSlate
                            )
                            Button(
                                onClick = onPlayAiBot,
                                colors = ButtonDefaults.buttonColors(containerColor = SkyCyan, contentColor = Color(0xFF031926)),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("online_lobby_bot_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.SportsSoccer, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(L10n.text(lang, "ابدأ ماتش ضد البوت الذكي", "Start AI Bot Match"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            },
            secondContent = { secondMod ->
            Column(modifier = secondMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TabRow(selectedTabIndex = lobbyTab, containerColor = PitchSurface) {
                    Tab(selected = lobbyTab == 0, onClick = { lobbyTab = 0 }, text = { Text(L10n.text(lang, "🌐 الرومات المفتوحة", "🌐 Open Rooms"), maxLines = 1) })
                    Tab(selected = lobbyTab == 1, onClick = { lobbyTab = 1 }, text = { Text(L10n.text(lang, "🏆 بطل الأبطال", "🏆 Champions Hall"), maxLines = 1) })
                }

                if (lobbyTab == 0) {
                    val myList = (myRoomsState as? OnlineUiState.Success)?.data.orEmpty()
                    val pubList = (publicRoomsState as? OnlineUiState.Success)?.data.orEmpty()
                    val combined = remember(myList, pubList) {
                        (myList + pubList).distinctBy { it.id }
                    }
                    when (publicRoomsState) {
                        is OnlineUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                        is OnlineUiState.Error -> Card(colors = CardDefaults.cardColors(containerColor = PitchCard)) {
                            Text((publicRoomsState as OnlineUiState.Error).message, color = CrimsonRed, modifier = Modifier.padding(14.dp))
                        }
                        is OnlineUiState.Success -> {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                                if (combined.isEmpty()) {
                                    item {
                                        Card(colors = CardDefaults.cardColors(containerColor = PitchCard), shape = RoundedCornerShape(14.dp)) {
                                            Text(
                                                L10n.text(lang, "لا توجد رومات عامة حالياً — أنشئ أول روم وشارك الكود مع أصحابك!", "No public rooms yet — create the first one!"),
                                                color = MutedSlate,
                                                modifier = Modifier.padding(16.dp)
                                            )
                                        }
                                    }
                                } else {
                                    items(combined, key = { it.id }) { r ->
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f)),
                                            modifier = Modifier.fillMaxWidth().clickable { onOpenRoom(r) }
                                        ) {
                                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(r.roomName, style = MaterialTheme.typography.titleMedium, color = ChalkWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(
                                                        "${if (lang == AppLanguage.ARABIC) r.leagueNameAr else r.leagueNameEn} • S${r.seasonNumber} جولة ${r.currentMatchday}/${r.totalMatchdays}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MutedSlate
                                                    )
                                                    Text(
                                                        "الكود: ${r.roomCode} • المدربين: ${r.memberUids.size}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = EmeraldFloodlight
                                                    )
                                                }
                                                Button(onClick = { onOpenRoom(r) }, modifier = Modifier.height(48.dp)) {
                                                    Text(L10n.text(lang, "دخول", "Enter"))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    when (championsState) {
                        is OnlineUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                        is OnlineUiState.Error -> Card(colors = CardDefaults.cardColors(containerColor = PitchCard)) {
                            Text((championsState as OnlineUiState.Error).message, color = CrimsonRed, modifier = Modifier.padding(14.dp))
                        }
                        is OnlineUiState.Success -> {
                            val realEntries = (championsState as OnlineUiState.Success<List<GlobalChampionEntry>>).data
                            val leaderboard = remember(realEntries, userDisplayName, botRatingPoints) {
                                buildCompetitiveLeaderboard(realEntries, userDisplayName, botRatingPoints)
                            }
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                                item {
                                    Surface(
                                        color = PitchCardElevated,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, SkyCyan.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            L10n.text(
                                                lang,
                                                "قائمة أفضل المدربين الأونلاين + مدربي البوت التنافسيين لتبقي الروح التنافسية شغالة دايماً!",
                                                "Top online managers leaderboard with benchmark AI coaches keeping competition active!"
                                            ),
                                            color = MutedSlate,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                                items(leaderboard.size) { idx ->
                                    val ch = leaderboard[idx]
                                    val isBot = ch.id.startsWith("bot_")
                                    val isYou = ch.id == "you_local"
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = when {
                                                isYou -> EmeraldDim.copy(alpha = 0.5f)
                                                else -> PitchCardElevated
                                            }
                                        ),
                                        border = BorderStroke(
                                            1.dp,
                                            when {
                                                isYou -> EmeraldFloodlight
                                                idx == 0 -> ChampionshipGold.copy(alpha = 0.8f)
                                                else -> ChampionshipGold.copy(alpha = 0.3f)
                                            }
                                        )
                                    ) {
                                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                when (idx) {
                                                    0 -> "🥇"
                                                    1 -> "🥈"
                                                    2 -> "🥉"
                                                    else -> "#${idx + 1}"
                                                },
                                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                                color = if (idx < 3) ChampionshipGold else MutedSlate,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.width(34.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(
                                                        ch.managerName,
                                                        color = if (isYou) EmeraldFloodlight else ChampionshipGold,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (isBot) {
                                                        Surface(
                                                            color = SkyCyan.copy(alpha = 0.18f),
                                                            shape = RoundedCornerShape(6.dp),
                                                            border = BorderStroke(0.8.dp, SkyCyan.copy(alpha = 0.6f))
                                                        ) {
                                                            Text(
                                                                "BOT",
                                                                color = SkyCyan,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                            )
                                                        }
                                                    } else if (isYou) {
                                                        Surface(
                                                            color = EmeraldFloodlight.copy(alpha = 0.2f),
                                                            shape = RoundedCornerShape(6.dp)
                                                        ) {
                                                            Text(
                                                                L10n.text(lang, "أنت", "YOU"),
                                                                color = EmeraldFloodlight,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    "${if (lang == AppLanguage.ARABIC) ch.clubNameAr else ch.clubNameEn} • ${if (lang == AppLanguage.ARABIC) ch.leagueNameAr else ch.leagueNameEn}",
                                                    color = MutedSlate,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                "${ch.points} pts",
                                                color = EmeraldFloodlight,
                                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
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
        )
    }
}

@Composable
private fun OnlineActiveRoomHub(
    lang: AppLanguage,
    currentUid: String,
    userDisplayName: String,
    room: OnlineRoom,
    teams: List<OnlineRoomTeam>,
    chat: List<OnlineChatMessage>,
    transfers: List<OnlineTransferOffer>,
    fixtures: List<OnlineFixture>,
    history: List<OnlineSeasonHistory>,
    championsState: OnlineUiState<List<GlobalChampionEntry>>,
    isBusy: Boolean,
    onBackToLobby: () -> Unit,
    onClaimClub: (String) -> Unit,
    onReleaseClub: (String) -> Unit,
    onSendChat: (clubName: String, text: String) -> Unit,
    onSendOffer: (from: OnlineRoomTeam, to: OnlineRoomTeam, hint: String, fee: Long) -> Unit,
    onRespondOffer: (OnlineTransferOffer, Boolean) -> Unit,
    onPlayNextRound: () -> Unit,
    onAdvanceSeason: () -> Unit
) {
    var activeTab by remember { mutableIntStateOf(0) }
    val myClub = remember(teams, currentUid) { teams.firstOrNull { it.claimedByUid == currentUid } }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Room Header (2-row responsive layout for portrait phones)
        Card(
            colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onBackToLobby) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChalkWhite)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            room.roomName,
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampionshipGold,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${if (lang == AppLanguage.ARABIC) room.leagueNameAr else room.leagueNameEn} • ${L10n.text(lang, "كود", "Code")} ${room.roomCode}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MutedSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (myClub != null) {
                        Surface(
                            color = EmeraldDim,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldFloodlight.copy(alpha = 0.45f))
                        ) {
                            Text(
                                if (lang == AppLanguage.ARABIC) myClub.nameAr else myClub.nameEn,
                                color = EmeraldFloodlight,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    } else {
                        Surface(
                            color = GoldContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f))
                        ) {
                            Text(
                                L10n.text(lang, "اختر ناديك", "Pick Club"),
                                color = ChampionshipGold,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = PitchSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "S${room.seasonNumber} • ${L10n.text(lang, "جولة", "MD")} ${room.currentMatchday}/${room.totalMatchdays} • ${room.cupStage}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = SkyCyan,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                    if (room.status == "SEASON_ENDED") {
                        Button(
                            onClick = onAdvanceSeason,
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(L10n.text(lang, "تتويج وموسم جديد", "Crown & Next Season"), fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    } else {
                        Button(
                            onClick = onPlayNextRound,
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldFloodlight, contentColor = Color(0xFF042112)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp).testTag("online_play_round_btn")
                        ) {
                            Text(L10n.text(lang, "العب الجولة ${room.currentMatchday}", "Play MD ${room.currentMatchday}"), fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }

        TabRow(selectedTabIndex = activeTab, containerColor = PitchSurface) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text(L10n.text(lang, "الأندية والجدول", "Clubs & Table"), maxLines = 1) })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text(L10n.text(lang, "الماتشات والكأس", "Fixtures & Cup"), maxLines = 1) })
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text(L10n.text(lang, "الشات والصفقات", "Chat & Trades"), maxLines = 1) })
            Tab(selected = activeTab == 3, onClick = { activeTab = 3 }, text = { Text(L10n.text(lang, "السجل وبطل الأبطال", "History & Champs"), maxLines = 1) })
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeTab) {
                0 -> {
                    AdaptiveTwoPane(
                        firstLabel = L10n.text(lang, "الأندية", "Clubs"),
                        secondLabel = L10n.text(lang, "الترتيب", "Table"),
                        firstWeight = 0.95f,
                        secondWeight = 1.05f,
                        firstContent = { firstMod ->
                        LazyColumn(modifier = firstMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(teams, key = { it.clubId }) { t ->
                                val isMine = t.claimedByUid == currentUid
                                val isReservedByOther = t.claimedByUid.isNotBlank() && !isMine
                                val badgeCode = t.shortName.ifBlank { t.nameEn.take(3).uppercase() }
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = if (isMine) EmeraldDim.copy(alpha = 0.45f) else PitchCard),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, if (isMine) EmeraldFloodlight else if (isReservedByOther) CrimsonRed.copy(alpha = 0.4f) else PitchBorder)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        ClubKitBadge(
                                            primaryHex = t.primaryColorHex,
                                            secondaryHex = t.secondaryColorHex,
                                            pattern = KitPattern.VERTICAL_STRIPES,
                                            shortName = badgeCode,
                                            size = 38.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${if (lang == AppLanguage.ARABIC) t.nameAr else t.nameEn} (${t.overallRating} OVR)", color = ChalkWhite, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                when {
                                                    isMine -> "✅ ناديك الحالي • ${CareerEngine.formatMoney(t.transferBudget)}"
                                                    isReservedByOther -> "🔒 محجوزة للمدرب: ${t.claimedByName}"
                                                    else -> "🔓 متاح • ميزانية ${CareerEngine.formatMoney(t.transferBudget)}"
                                                },
                                                color = if (isMine) EmeraldFloodlight else if (isReservedByOther) CrimsonRed else ChampionshipGold,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        when {
                                            isMine -> OutlinedButton(onClick = { onReleaseClub(t.clubId) }, enabled = !isBusy, modifier = Modifier.height(48.dp)) {
                                                Text(L10n.text(lang, "فك الحجز", "Release"))
                                            }
                                            isReservedByOther -> Surface(color = CrimsonRed.copy(alpha = 0.18f), shape = RoundedCornerShape(8.dp)) {
                                                Text("🔒 محجوزة", color = CrimsonRed, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                            }
                                            else -> Button(
                                                onClick = { onClaimClub(t.clubId) },
                                                enabled = !isBusy && myClub == null,
                                                modifier = Modifier.height(48.dp).testTag("claim_club_${t.clubId}")
                                            ) {
                                                Text(L10n.text(lang, "اختيار", "Claim"), fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        },
                        secondContent = { secondMod ->
                        LazyColumn(modifier = secondMod, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            item {
                                Surface(
                                    color = PitchCardElevated,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("#", Modifier.width(24.dp), color = ChampionshipGold, style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily), fontWeight = FontWeight.Bold)
                                        Text(L10n.text(lang, "النادي", "Club"), Modifier.weight(1f), color = ChampionshipGold, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        Text(L10n.text(lang, "ل", "P"), Modifier.width(24.dp), color = MutedSlate, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), textAlign = TextAlign.Center)
                                        Text(L10n.text(lang, "ف", "W"), Modifier.width(24.dp), color = EmeraldFloodlight, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), textAlign = TextAlign.Center)
                                        Text(L10n.text(lang, "ت", "D"), Modifier.width(24.dp), color = MutedSlate, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), textAlign = TextAlign.Center)
                                        Text(L10n.text(lang, "خ", "L"), Modifier.width(24.dp), color = CrimsonRed, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), textAlign = TextAlign.Center)
                                        Text(L10n.text(lang, "ف.أ", "GD"), Modifier.width(34.dp), color = MutedSlate, style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily), textAlign = TextAlign.Center)
                                        Text(L10n.text(lang, "ن", "Pts"), Modifier.width(36.dp), color = ChampionshipGold, style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily), fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                    }
                                }
                            }
                            items(teams.indices.toList(), key = { teams[it].clubId }) { idx ->
                                val t = teams[idx]
                                val isMine = t.claimedByUid == currentUid
                                val isLeader = idx == 0
                                val badgeCode = t.shortName.ifBlank { t.nameEn.take(3).uppercase() }
                                Surface(
                                    color = if (isMine) EmeraldDim.copy(alpha = 0.42f) else PitchCard,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        when {
                                            isLeader -> ChampionshipGold.copy(alpha = 0.55f)
                                            isMine -> EmeraldFloodlight.copy(alpha = 0.45f)
                                            else -> Color.White.copy(alpha = 0.05f)
                                        }
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(3.dp)
                                                .fillMaxHeight()
                                                .background(
                                                    when {
                                                        isLeader -> ChampionshipGold
                                                        isMine -> EmeraldFloodlight
                                                        else -> Color.Transparent
                                                    }
                                                )
                                        )
                                        Row(
                                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "${idx + 1}",
                                                Modifier.width(22.dp),
                                                color = if (isLeader) ChampionshipGold else ChalkWhite,
                                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                                fontWeight = FontWeight.Bold
                                            )
                                            ClubKitBadge(
                                                primaryHex = t.primaryColorHex,
                                                secondaryHex = t.secondaryColorHex,
                                                pattern = KitPattern.VERTICAL_STRIPES,
                                                shortName = badgeCode,
                                                size = 24.dp
                                            )
                                            Spacer(Modifier.width(7.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    if (lang == AppLanguage.ARABIC) t.nameAr else t.nameEn,
                                                    color = ChalkWhite,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isMine || isLeader) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (t.claimedByName.isNotBlank()) {
                                                    Text(
                                                        t.claimedByName,
                                                        color = if (isMine) EmeraldFloodlight else SkyCyan,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            Text("${t.played}", Modifier.width(24.dp), color = MutedSlate, style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily), textAlign = TextAlign.Center)
                                            Text("${t.won}", Modifier.width(24.dp), color = ChalkWhite, style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily), textAlign = TextAlign.Center)
                                            Text("${t.drawn}", Modifier.width(24.dp), color = MutedSlate, style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily), textAlign = TextAlign.Center)
                                            Text("${t.lost}", Modifier.width(24.dp), color = MutedSlate, style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily), textAlign = TextAlign.Center)
                                            Text(
                                                if (t.goalDifference > 0) "+${t.goalDifference}" else "${t.goalDifference}",
                                                Modifier.width(34.dp),
                                                color = if (t.goalDifference >= 0) EmeraldFloodlight else CrimsonRed,
                                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                                fontWeight = FontWeight.Medium,
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                "${t.points}",
                                                Modifier.width(36.dp),
                                                color = if (isLeader) ChampionshipGold else ChalkWhite,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.End
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        }
                    )
                }
                1 -> {
                    val currentRoundFx = fixtures.filter { it.matchday == room.currentMatchday }
                    val recentPlayed = fixtures.filter { it.matchPlayed }.sortedByDescending { it.matchday }.take(12)
                    val teamMap = remember(teams) { teams.associateBy { it.clubId } }
                    AdaptiveTwoPane(
                        firstLabel = L10n.text(lang, "المباريات", "Fixtures"),
                        secondLabel = L10n.text(lang, "الكأس", "Cup"),
                        firstWeight = 1f,
                        secondWeight = 0.85f,
                        firstContent = { firstMod ->
                        LazyColumn(modifier = firstMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                Text(L10n.text(lang, "📅 مواجهات الجولة ${room.currentMatchday}", "📅 Matchday ${room.currentMatchday}"), color = ChampionshipGold, style = MaterialTheme.typography.titleMedium)
                            }
                            items(currentRoundFx, key = { it.id }) { fx ->
                                val hTeam = teamMap[fx.homeClubId]
                                val aTeam = teamMap[fx.awayClubId]
                                Card(colors = CardDefaults.cardColors(containerColor = PitchCardElevated)) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            if (hTeam != null) {
                                                ClubKitBadge(hTeam.primaryColorHex, hTeam.secondaryColorHex, KitPattern.VERTICAL_STRIPES, hTeam.shortName.ifBlank { hTeam.nameEn.take(3).uppercase() }, size = 24.dp)
                                                Spacer(Modifier.width(6.dp))
                                            }
                                            Text(fx.homeName, color = ChalkWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Surface(color = PitchObsidian, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.4f))) {
                                            Text(
                                                if (fx.matchPlayed) "${fx.homeScore} - ${fx.awayScore}" else "VS",
                                                color = ChampionshipGold,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End, modifier = Modifier.weight(1f)) {
                                            Text(fx.awayName, color = ChalkWhite, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End)
                                            if (aTeam != null) {
                                                Spacer(Modifier.width(6.dp))
                                                ClubKitBadge(aTeam.primaryColorHex, aTeam.secondaryColorHex, KitPattern.VERTICAL_STRIPES, aTeam.shortName.ifBlank { aTeam.nameEn.take(3).uppercase() }, size = 24.dp)
                                            }
                                        }
                                    }
                                }
                            }
                            if (recentPlayed.isNotEmpty()) {
                                item { Text(L10n.text(lang, "آخر النتائج", "Recent Results"), color = SkyCyan, style = MaterialTheme.typography.titleSmall) }
                                items(recentPlayed, key = { "res_${it.id}" }) { fx ->
                                    Card(colors = CardDefaults.cardColors(containerColor = PitchCard)) {
                                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("ج${fx.matchday} • ${fx.homeName} ${fx.homeScore}-${fx.awayScore} ${fx.awayName}", color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                        },
                        secondContent = { secondMod ->
                        LazyColumn(modifier = secondMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                Card(colors = CardDefaults.cardColors(containerColor = PitchCardElevated), border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.5f))) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("🏆 كأس الروم الإقصائي", color = ChampionshipGold, style = MaterialTheme.typography.titleMedium)
                                        Text("الدور الحالي: ${room.cupStage}", color = EmeraldFloodlight, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                            items(teams.filter { it.cupActive }, key = { "cup_${it.clubId}" }) { ct ->
                                Card(colors = CardDefaults.cardColors(containerColor = PitchCard)) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("🏆 ${ct.nameAr}", color = ChalkWhite)
                                        Text(ct.claimedByName.ifBlank { "AI" }, color = EmeraldFloodlight, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                        }
                    )
                }
                2 -> {
                    var chatInput by remember { mutableStateOf("") }
                    var selectedTargetClubId by remember { mutableStateOf<String?>(null) }
                    var playerHint by remember { mutableStateOf("صفقة نجم خط الهجوم") }
                    var feeStr by remember { mutableStateOf("3000000") }

                    AdaptiveTwoPane(
                        firstLabel = L10n.text(lang, "الدردشة", "Chat"),
                        secondLabel = L10n.text(lang, "الصفقات", "Trades"),
                        firstWeight = 1f,
                        secondWeight = 1f,
                        firstContent = { firstMod ->
                        Column(modifier = firstMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(chat, key = { it.id }) { m ->
                                    val isMe = m.senderUid == currentUid
                                    Card(colors = CardDefaults.cardColors(containerColor = if (isMe) EmeraldDim.copy(alpha = 0.45f) else PitchCard)) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text("${m.senderName} (${m.clubName})", style = MaterialTheme.typography.labelSmall, color = ChampionshipGold)
                                            Text(m.message, style = MaterialTheme.typography.bodyMedium, color = ChalkWhite)
                                        }
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = chatInput,
                                    onValueChange = { chatInput = it },
                                    placeholder = { Text(L10n.text(lang, "اكتب رسالة للمدربين...", "Message managers...")) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        onSendChat(myClub?.nameAr ?: userDisplayName, chatInput)
                                        chatInput = ""
                                    },
                                    modifier = Modifier.size(48.dp).background(EmeraldFloodlight, RoundedCornerShape(12.dp))
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.Black)
                                }
                            }
                        }
                        },
                        secondContent = { secondMod ->
                        LazyColumn(modifier = secondMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                Text(L10n.text(lang, "🤝 صفقات ومفاوضات بين المدربين", "🤝 Manager-to-Manager Transfers"), color = ChampionshipGold, style = MaterialTheme.typography.titleMedium)
                            }
                            val tradePartners = teams.filter { it.claimedByUid.isNotBlank() && it.claimedByUid != currentUid }
                            if (myClub != null && tradePartners.isNotEmpty()) {
                                item {
                                    Card(colors = CardDefaults.cardColors(containerColor = PitchCardElevated)) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(L10n.text(lang, "إرسال عرض شراء لنادٍ آخر:", "Send Bid to Rival Manager:"), color = SkyCyan, style = MaterialTheme.typography.labelLarge)
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(tradePartners, key = { it.clubId }) { partner ->
                                                    FilterChip(
                                                        selected = selectedTargetClubId == partner.clubId,
                                                        onClick = { selectedTargetClubId = partner.clubId },
                                                        label = { Text("${partner.nameAr} (${partner.claimedByName})") }
                                                    )
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                OutlinedTextField(value = playerHint, onValueChange = { playerHint = it }, label = { Text("المركز / اللاعب") }, modifier = Modifier.weight(1.2f), singleLine = true)
                                                OutlinedTextField(value = feeStr, onValueChange = { feeStr = it.filter(Char::isDigit) }, label = { Text("السعر $") }, modifier = Modifier.weight(1f), singleLine = true)
                                            }
                                            val target = tradePartners.firstOrNull { it.clubId == selectedTargetClubId } ?: tradePartners.first()
                                            Button(
                                                onClick = { onSendOffer(myClub, target, playerHint, feeStr.toLongOrNull() ?: 1_000_000L) },
                                                enabled = !isBusy,
                                                modifier = Modifier.fillMaxWidth().height(48.dp)
                                            ) {
                                                Text(L10n.text(lang, "إرسال عرض إلى ${target.nameAr}", "Send Offer to ${target.nameAr}"))
                                            }
                                        }
                                    }
                                }
                            } else if (myClub == null) {
                                item {
                                    Card(colors = CardDefaults.cardColors(containerColor = PitchCard)) {
                                        Text(L10n.text(lang, "احجز نادياً من تبويب 'الأندية' لتتمكن من إرسال واستقبال العروض!", "Claim a club first to negotiate trades!"), color = MutedSlate, modifier = Modifier.padding(12.dp))
                                    }
                                }
                            }

                            items(transfers, key = { it.id }) { off ->
                                val isRecipient = off.toUid == currentUid
                                Card(colors = CardDefaults.cardColors(containerColor = PitchCard), border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.4f))) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("${off.fromClubName} → ${off.toClubName} • ${off.playerHint}", color = ChalkWhite, fontWeight = FontWeight.Bold)
                                        Text("العرض: ${CareerEngine.formatMoney(off.fee)} • الحالة: ${off.status}", color = EmeraldFloodlight, style = MaterialTheme.typography.bodySmall)
                                        if (isRecipient && off.status == "PENDING") {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(onClick = { onRespondOffer(off, true) }, modifier = Modifier.weight(1f).height(48.dp)) { Text("قبول وبيع") }
                                                OutlinedButton(onClick = { onRespondOffer(off, false) }, modifier = Modifier.weight(1f).height(48.dp)) { Text("رفض") }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        }
                    )
                }
                else -> {
                    AdaptiveTwoPane(
                        firstLabel = L10n.text(lang, "السجل", "History"),
                        secondLabel = L10n.text(lang, "الأبطال", "Champions"),
                        firstWeight = 1f,
                        secondWeight = 1f,
                        firstContent = { firstMod ->
                        LazyColumn(modifier = firstMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            item { Text(L10n.text(lang, "📜 سجل مواسم الروم", "📜 Room Season History"), color = ChampionshipGold, style = MaterialTheme.typography.titleMedium) }
                            if (history.isEmpty()) {
                                item {
                                    Card(colors = CardDefaults.cardColors(containerColor = PitchCard)) {
                                        Text(L10n.text(lang, "لا توجد مواسم منتهية بعد — أكمل جولات الموسم الحالي لتتويج أول بطل!", "No completed seasons yet."), color = MutedSlate, modifier = Modifier.padding(12.dp))
                                    }
                                }
                            } else {
                                items(history, key = { it.id }) { h ->
                                    Card(colors = CardDefaults.cardColors(containerColor = PitchCardElevated)) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text("الموسم ${h.seasonNumber} • 🏆 البطل: ${h.championClubName} (${h.championManagerName})", color = ChampionshipGold, fontWeight = FontWeight.Bold)
                                            Text("كأس الروم: ${h.cupWinnerName} • الهداف: ${h.topScorerName}", color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                        },
                        secondContent = { secondMod ->
                        LazyColumn(modifier = secondMod, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            item { Text(L10n.text(lang, "🌟 دوري بطل الأبطال العالمي", "🌟 Global Room Champions League"), color = SkyCyan, style = MaterialTheme.typography.titleMedium) }
                            val list = (championsState as? OnlineUiState.Success)?.data.orEmpty()
                            items(list, key = { it.id }) { ch ->
                                Card(colors = CardDefaults.cardColors(containerColor = PitchCard), border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f))) {
                                    Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("🏆 ${ch.clubNameAr} (${ch.managerName})", color = ChampionshipGold, fontWeight = FontWeight.Bold)
                                            Text("${ch.roomName} • S${ch.seasonNumber}", color = MutedSlate, style = MaterialTheme.typography.labelSmall)
                                        }
                                        Text("${ch.championsScore} pts", color = EmeraldFloodlight, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        }
                    )
                }
            }
        }
    }
}

private fun buildCompetitiveLeaderboard(
    realEntries: List<GlobalChampionEntry>,
    userDisplayName: String,
    userRating: Int
): List<GlobalChampionEntry> {
    val combined = realEntries.toMutableList()
    val hasUser = combined.any { it.managerName.equals(userDisplayName, ignoreCase = true) }
    if (!hasUser) {
        combined.add(
            GlobalChampionEntry(
                id = "you_local",
                managerName = userDisplayName,
                clubNameAr = "ناديك التنافسي",
                clubNameEn = "Your Club",
                leagueNameAr = "تصنيف البوت والأونلاين",
                leagueNameEn = "Online & Bot Rank",
                roomName = "Global Ladder",
                seasonNumber = 1,
                points = userRating.toLong(),
                championsScore = userRating.toLong()
            )
        )
    }
    if (combined.size < 6) {
        val bots = listOf(
            GlobalChampionEntry(
                id = "bot_pep",
                managerName = "AI Pep",
                clubNameAr = "مانشستر سيتي",
                clubNameEn = "Man City",
                leagueNameAr = "الدوري الإنجليزي",
                leagueNameEn = "Premier League",
                roomName = "AI Masters",
                seasonNumber = 1,
                points = 1480,
                championsScore = 1480
            ),
            GlobalChampionEntry(
                id = "bot_carlo",
                managerName = "AI Carlo",
                clubNameAr = "ريال مدريد",
                clubNameEn = "Real Madrid",
                leagueNameAr = "الدوري الإسباني",
                leagueNameEn = "La Liga",
                roomName = "AI Masters",
                seasonNumber = 1,
                points = 1390,
                championsScore = 1390
            ),
            GlobalChampionEntry(
                id = "bot_jose",
                managerName = "AI Jose",
                clubNameAr = "إنتر ميلان",
                clubNameEn = "Inter Milan",
                leagueNameAr = "الدوري الإيطالي",
                leagueNameEn = "Serie A",
                roomName = "AI Masters",
                seasonNumber = 1,
                points = 1295,
                championsScore = 1295
            ),
            GlobalChampionEntry(
                id = "bot_klopp",
                managerName = "AI Jurgen",
                clubNameAr = "ليفربول",
                clubNameEn = "Liverpool",
                leagueNameAr = "الدوري الإنجليزي",
                leagueNameEn = "Premier League",
                roomName = "AI Masters",
                seasonNumber = 1,
                points = 1220L,
                championsScore = 1220L
            ),
            GlobalChampionEntry(
                id = "bot_zizou",
                managerName = "AI Zizou",
                clubNameAr = "يوفنتوس",
                clubNameEn = "Juventus",
                leagueNameAr = "الدوري الإيطالي",
                leagueNameEn = "Serie A",
                roomName = "AI Masters",
                seasonNumber = 1,
                points = 1140,
                championsScore = 1140
            )
        )
        bots.forEach { b ->
            if (combined.size < 6) combined.add(b)
        }
    }
    return combined.sortedByDescending { it.points }
}

private data class AiBotCoach(
    val name: String,
    val clubAr: String,
    val clubEn: String,
    val styleAr: String,
    val styleEn: String,
    val strength: Int
)

@Composable
private fun OnlineAiBotMatchDialog(
    lang: AppLanguage,
    playerName: String,
    currentRating: Int,
    onMatchFinished: (ratingDelta: Int, won: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val bots = remember {
        listOf(
            AiBotCoach("Bot Guardiola", "مانشستر سيتي", "Man City", "استحواذ وضغط عالي", "Possession & High Press", 89),
            AiBotCoach("Bot Ancelotti", "ريال مدريد", "Real Madrid", "مرتدات سريعة وحسم", "Quick Transitions", 88),
            AiBotCoach("Bot Mourinho", "إنتر ميلان", "Inter Milan", "دفاع منظم وبلوك منخفض", "Low Block & Counter", 85),
            AiBotCoach("Bot Klopp", "ليفربول", "Liverpool", "ضغط عكسي جنوني", "Gegenpressing", 87),
            AiBotCoach("Bot Flick", "برشلونة", "Barcelona", "خط دفاع متقدم وهجوم", "High Line Attack", 86)
        )
    }
    val bot = remember { bots[Random.nextInt(bots.size)] }

    var minute by remember { mutableIntStateOf(0) }
    var userScore by remember { mutableIntStateOf(0) }
    var botScore by remember { mutableIntStateOf(0) }
    var userMentality by remember { mutableIntStateOf(1) } // 0=DEF, 1=BAL, 2=ATT
    var botTacticAr by remember { mutableStateOf(bot.styleAr) }
    var botTacticEn by remember { mutableStateOf(bot.styleEn) }
    var latestEvent by remember { mutableStateOf<MatchEvent?>(null) }
    var events by remember { mutableStateOf<List<MatchEvent>>(emptyList()) }
    var varActive by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var resultReported by remember { mutableStateOf(false) }
    var ratingDelta by remember { mutableIntStateOf(0) }

    LaunchedEffect(bot) {
        while (minute < 90) {
            delay(360L)
            minute = (minute + 2).coerceAtMost(90)
            varActive = false

            // Adaptive AI Bot tactical brain
            if (minute == 56 && userScore > botScore) {
                botTacticAr = "هجوم ضاغط 3-4-3 لتعويض النتيجة!"
                botTacticEn = "All-out 3-4-3 press to equalize!"
                val shiftEv = MatchEvent(
                    minute = minute,
                    type = MatchEventType.CROWD_ROAR,
                    isHome = false,
                    playerName = bot.name,
                    textAr = "🤖 ذكاء اصطناعي: ${bot.name} يغيّر خطته إلى هجوم ضاغط بعد التأخر!",
                    textEn = "🤖 AI Shift: ${bot.name} switches to High Press after falling behind!"
                )
                latestEvent = shiftEv
                events = (listOf(shiftEv) + events).take(12)
            } else if (minute == 72 && botScore > userScore) {
                botTacticAr = "دفاع متكتل 5-4-1 لحماية التقدم"
                botTacticEn = "5-4-1 Low Block to lock the win"
                val shiftEv = MatchEvent(
                    minute = minute,
                    type = MatchEventType.CROWD_ROAR,
                    isHome = false,
                    playerName = bot.name,
                    textAr = "🤖 ذكاء اصطناعي: ${bot.name} يغلق المساحات بكتلة دفاعية محكمة!",
                    textEn = "🤖 AI Shift: ${bot.name} locks down with a deep Low Block!"
                )
                latestEvent = shiftEv
                events = (listOf(shiftEv) + events).take(12)
            } else {
                val userAttackBonus = when (userMentality) { 2 -> 0.022; 0 -> -0.015; else -> 0.0 }
                val botPressBonus = if (minute >= 56 && userScore > botScore) 0.018 else if (minute >= 72 && botScore > userScore) -0.012 else 0.0
                val roll = Random.nextDouble()
                val ev: MatchEvent? = when {
                    roll < 0.068 + userAttackBonus -> {
                        if (Random.nextDouble() < 0.14) {
                            varActive = true
                            MatchEvent(
                                minute = minute,
                                type = MatchEventType.VAR_DISALLOWED,
                                isHome = true,
                                playerName = playerName,
                                textAr = "📺 VAR: إلغاء هدف لـ $playerName بداعي التسلل!",
                                textEn = "📺 VAR: Goal disallowed for $playerName (offside)!"
                            )
                        } else {
                            userScore++
                            MatchEvent(
                                minute = minute,
                                type = MatchEventType.GOAL,
                                isHome = true,
                                playerName = playerName,
                                textAr = "⚽ جول رائع! فريق $playerName يهز الشباك في الدقيقة $minute'!",
                                textEn = "⚽ GOAL! $playerName's team finds the net ($minute')!"
                            )
                        }
                    }
                    roll < 0.125 + botPressBonus -> {
                        botScore++
                        MatchEvent(
                            minute = minute,
                            type = MatchEventType.GOAL,
                            isHome = false,
                            playerName = bot.name,
                            textAr = "⚽ ${bot.name} (${bot.clubAr}) يسجل هدفاً!",
                            textEn = "⚽ ${bot.name} (${bot.clubEn}) scores!"
                        )
                    }
                    roll < 0.18 -> {
                        MatchEvent(
                            minute = minute,
                            type = MatchEventType.SAVE,
                            isHome = Random.nextBoolean(),
                            playerName = if (Random.nextBoolean()) playerName else bot.name,
                            textAr = "🧤 تصدي خرافي من الحارس يحمي الشباك!",
                            textEn = "🧤 Spectacular diving save keeps the net clean!"
                        )
                    }
                    roll < 0.215 -> {
                        MatchEvent(
                            minute = minute,
                            type = MatchEventType.WOODWORK,
                            isHome = Random.nextBoolean(),
                            playerName = if (Random.nextBoolean()) playerName else bot.name,
                            textAr = "💥 العارضة ترتج وتمنع هدفاً محققاً!",
                            textEn = "💥 Rattles the crossbar! So close!"
                        )
                    }
                    roll < 0.25 -> {
                        MatchEvent(
                            minute = minute,
                            type = MatchEventType.YELLOW_CARD,
                            isHome = Random.nextBoolean(),
                            playerName = if (Random.nextBoolean()) playerName else bot.name,
                            textAr = "🟨 بطاقة صفراء بسبب تدخل قوي في وسط الملعب!",
                            textEn = "🟨 Yellow card for a strong tactical foul!"
                        )
                    }
                    else -> null
                }
                if (ev != null) {
                    latestEvent = ev
                    events = (listOf(ev) + events).take(12)
                }
            }
        }
        finished = true
        if (!resultReported) {
            resultReported = true
            val delta = when {
                userScore > botScore -> 28
                userScore == botScore -> 6
                else -> -12
            }
            ratingDelta = delta
            onMatchFinished(delta, userScore > botScore)
        }
    }

    Dialog(
        onDismissRequest = { if (finished) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, SkyCyan.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .widthIn(max = 560.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.SmartToy, contentDescription = null, tint = SkyCyan, modifier = Modifier.size(22.dp))
                        Column {
                            Text(
                                L10n.text(lang, "منافسة أونلاين ضد بوت ذكي", "Ranked AI Bot Match"),
                                style = MaterialTheme.typography.titleMedium,
                                color = ChalkWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (lang == AppLanguage.ARABIC) "خطة البوت: $botTacticAr" else "Bot Tactic: $botTacticEn",
                                style = MaterialTheme.typography.labelSmall,
                                color = SkyCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        color = if (finished) ChampionshipGold.copy(alpha = 0.2f) else EmeraldDim,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            if (finished) "FT" else "$minute'",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = if (finished) ChampionshipGold else EmeraldFloodlight,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Scoreboard
                Surface(
                    color = PitchSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(playerName, color = EmeraldFloodlight, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(L10n.text(lang, "أنت", "YOU"), color = MutedSlate, style = MaterialTheme.typography.labelSmall)
                        }
                        Text(
                            "$userScore  -  $botScore",
                            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = ChampionshipGold,
                            fontWeight = FontWeight.Black
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text(bot.name, color = SkyCyan, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(if (lang == AppLanguage.ARABIC) bot.clubAr else bot.clubEn, color = MutedSlate, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                // Animated goal net / save / card / VAR viewport
                MatchDramaViewport(
                    lang = lang,
                    latestEvent = latestEvent,
                    varBannerActive = varActive,
                    modifier = Modifier.fillMaxWidth()
                )

                // Live tactic mentality switcher
                if (!finished) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            0 to L10n.text(lang, "🛡 دفاع", "🛡 Defend"),
                            1 to L10n.text(lang, "⚖ متوازن", "⚖ Balanced"),
                            2 to L10n.text(lang, "⚔ هجوم", "⚔ Attack")
                        ).forEach { (idx, label) ->
                            FilterChip(
                                selected = userMentality == idx,
                                onClick = { userMentality = idx },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.weight(1f).height(48.dp)
                            )
                        }
                    }
                }

                // Compact live commentary feed
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 90.dp, max = 160.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (events.isEmpty()) {
                        Text(
                            L10n.text(lang, "بداية نارية للمباراة بينك وبين ${bot.name}...", "Kickoff underway against ${bot.name}..."),
                            color = MutedSlate,
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        events.forEach { ev ->
                            Surface(
                                color = PitchCard,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${ev.minute}'",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = ChampionshipGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        if (lang == AppLanguage.ARABIC) ev.textAr else ev.textEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ChalkWhite,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (finished) {
                    val deltaText = if (ratingDelta >= 0) "+$ratingDelta" else "$ratingDelta"
                    val summary = when {
                        userScore > botScore -> L10n.text(lang, "🏆 فوز مستحق! تصنيفك ارتفع $deltaText نقطة (${currentRating + ratingDelta})", "🏆 Victory! Rating $deltaText (${currentRating + ratingDelta})")
                        userScore == botScore -> L10n.text(lang, "🤝 تعادل تكتيكي! تصنيفك $deltaText نقطة (${currentRating + ratingDelta})", "🤝 Draw! Rating $deltaText (${currentRating + ratingDelta})")
                        else -> L10n.text(lang, "💪 هارد لك! خسرت $deltaText نقطة (${(currentRating + ratingDelta).coerceAtLeast(800)})", "💪 Tough loss! Rating $deltaText (${(currentRating + ratingDelta).coerceAtLeast(800)})")
                    }
                    Surface(
                        color = if (userScore > botScore) EmeraldDim else if (userScore == botScore) GoldContainer else CrimsonRed.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            summary,
                            color = ChalkWhite,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = Color.Black),
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(L10n.text(lang, "عودة للوبي", "Back to Lobby"), fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(L10n.text(lang, "انسحاب", "Leave Match"), color = MutedSlate)
                    }
                }
            }
        }
    }
}

