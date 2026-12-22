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
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.KitPattern
import com.example.data.world.WorldCatalog
import com.example.engine.CareerEngine
import com.example.localization.AppLanguage
import com.example.localization.L10n
import com.example.ui.components.CapitanoScreenHeader
import com.example.ui.components.ClubKitBadge
import com.example.ui.theme.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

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
            Card(
                colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.5.dp, ChampionshipGold.copy(alpha = 0.65f)),
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        IconButton(onClick = onBackToMenu) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChalkWhite)
                        }
                    }
                    Icon(Icons.Default.Public, contentDescription = null, tint = ChampionshipGold, modifier = Modifier.size(48.dp))
                    Text(
                        L10n.text(lang, "كابيتانو - Capitano • رومات الأونلاين", "كابيتانو - Capitano • Online Rooms"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = ChalkWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        L10n.text(
                            lang,
                            "العب مع أصحابك في رومات لايف! احجز ناديك وتفاوض على الصفقات ونافس على دوري وكأس الروم وبطولة بطل الأبطال.",
                            "Play real-time league rooms with friends! Reserve clubs, trade players, chat live, and reach the Champions Hall."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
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
                }
            }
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
            onSignOut = {
                OnlineAuthHelper.signOut(credentialManager, scope) {
                    currentUser = null
                }
            },
            onBackToMenu = onBackToMenu
        )
    }
}

@Composable
private fun OnlineLeagueAuthenticatedContent(
    lang: AppLanguage,
    userDisplayName: String,
    vm: OnlineLeagueViewModel,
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
        val ids = listOf("egy_1", "eng_1", "esp_1", "ksa_1", "ger_1", "ita_1", "fra_1")
        ids.mapNotNull { id -> WorldCatalog.leagues.firstOrNull { it.id == id } }.ifEmpty { WorldCatalog.leagues.take(6) }
    }
    var selectedLeagueId by remember { mutableStateOf(featuredLeagues.first().id) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CapitanoScreenHeader(
            lang = lang,
            sectionTitle = L10n.text(lang, "رومات الدوري أونلاين", "Online League Rooms")
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBackToMenu) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChalkWhite)
                }
                Text(
                    L10n.text(lang, "مرحباً كابتن $userDisplayName • أنشئ روم أو نافس في رومات الأبطال", "Welcome $userDisplayName • Create or join competitive rooms"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SkyCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(onClick = onSignOut, modifier = Modifier.height(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(L10n.text(lang, "تبديل الحساب", "Sign Out"))
            }
        }

        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            // Left Pane: Create Room & Join by Code
            LazyColumn(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
            }

            // Right Pane: Rooms List & Global Champions League
            Column(modifier = Modifier.weight(1.1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                            val entries = (championsState as OnlineUiState.Success<List<GlobalChampionEntry>>).data
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                                if (entries.isEmpty()) {
                                    item {
                                        Card(colors = CardDefaults.cardColors(containerColor = PitchCard)) {
                                            Text(
                                                L10n.text(lang, "أنهِ موسماً داخل أي روم ليصعد البطل هنا إلى دوري بطل الأبطال!", "Finish a room season to qualify its champion here!"),
                                                color = MutedSlate,
                                                modifier = Modifier.padding(16.dp)
                                            )
                                        }
                                    }
                                } else {
                                    items(entries, key = { it.id }) { ch ->
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
                                            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.55f))
                                        ) {
                                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Text("🏆", style = MaterialTheme.typography.titleLarge)
                                                Spacer(Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("${if (lang == AppLanguage.ARABIC) ch.clubNameAr else ch.clubNameEn} (${ch.managerName})", color = ChampionshipGold, fontWeight = FontWeight.Bold)
                                                    Text("${ch.roomName} • ${if (lang == AppLanguage.ARABIC) ch.leagueNameAr else ch.leagueNameEn} (S${ch.seasonNumber})", color = MutedSlate, style = MaterialTheme.typography.bodySmall)
                                                }
                                                Text("${ch.points} pts", color = EmeraldFloodlight, fontWeight = FontWeight.Bold)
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
        // Room Header
        Card(
            colors = CardDefaults.cardColors(containerColor = PitchCardElevated),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(onClick = onBackToLobby) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChalkWhite)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("${room.roomName} • كود ${room.roomCode}", style = MaterialTheme.typography.titleMedium, color = ChampionshipGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${if (lang == AppLanguage.ARABIC) room.leagueNameAr else room.leagueNameEn} • S${room.seasonNumber} جولة ${room.currentMatchday}/${room.totalMatchdays} • 🏆 ${room.cupStage}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate,
                        maxLines = 1
                    )
                }
                if (myClub != null) {
                    Surface(color = EmeraldDim, shape = RoundedCornerShape(10.dp)) {
                        Text("نادي: ${myClub.nameAr}", color = EmeraldFloodlight, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                    }
                }
                if (room.status == "SEASON_ENDED") {
                    Button(
                        onClick = onAdvanceSeason,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampionshipGold, contentColor = Color.Black),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(L10n.text(lang, "🏆 تتويج وموسم جديد", "🏆 Crown & New Season"), fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onPlayNextRound,
                        enabled = !isBusy,
                        modifier = Modifier.height(48.dp).testTag("online_play_round_btn")
                    ) {
                        Text(L10n.text(lang, "▶ العب الجولة ${room.currentMatchday}", "▶ Play MD ${room.currentMatchday}"), fontWeight = FontWeight.Bold)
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
                    // Split: Clubs Reserve Lock (Left) + Live League Broadcast Table (Right)
                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LazyColumn(modifier = Modifier.weight(0.95f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

                        // League Broadcast Standings Table
                        LazyColumn(modifier = Modifier.weight(1.05f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            item {
                                Surface(color = PitchCardElevated, shape = RoundedCornerShape(10.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("#", Modifier.width(24.dp), color = ChampionshipGold, style = MaterialTheme.typography.labelMedium)
                                        Text(L10n.text(lang, "النادي", "Club"), Modifier.weight(1f), color = ChampionshipGold, style = MaterialTheme.typography.labelMedium)
                                        Text(L10n.text(lang, "ل", "P"), Modifier.width(24.dp), color = MutedSlate, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                                        Text(L10n.text(lang, "ف", "W"), Modifier.width(24.dp), color = EmeraldFloodlight, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                                        Text(L10n.text(lang, "ت", "D"), Modifier.width(24.dp), color = MutedSlate, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                                        Text(L10n.text(lang, "خ", "L"), Modifier.width(24.dp), color = CrimsonRed, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                                        Text(L10n.text(lang, "ف.أ", "GD"), Modifier.width(32.dp), color = MutedSlate, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                                        Text(L10n.text(lang, "ن", "Pts"), Modifier.width(36.dp), color = ChampionshipGold, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.End)
                                    }
                                }
                            }
                            items(teams.indices.toList(), key = { teams[it].clubId }) { idx ->
                                val t = teams[idx]
                                val badgeCode = t.shortName.ifBlank { t.nameEn.take(3).uppercase() }
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = if (t.claimedByUid == currentUid) EmeraldDim.copy(alpha = 0.35f) else PitchCard),
                                    border = if (idx == 0) BorderStroke(1.dp, ChampionshipGold.copy(alpha = 0.45f)) else null
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("${idx + 1}", Modifier.width(24.dp), color = if (idx == 0) ChampionshipGold else ChalkWhite, fontWeight = FontWeight.Bold)
                                        ClubKitBadge(
                                            primaryHex = t.primaryColorHex,
                                            secondaryHex = t.secondaryColorHex,
                                            pattern = KitPattern.VERTICAL_STRIPES,
                                            shortName = badgeCode,
                                            size = 24.dp
                                        )
                                        Spacer(Modifier.width(7.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(if (lang == AppLanguage.ARABIC) t.nameAr else t.nameEn, color = ChalkWhite, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            if (t.claimedByName.isNotBlank()) {
                                                Text("👤 ${t.claimedByName}", color = EmeraldFloodlight, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                            }
                                        }
                                        Text("${t.played}", Modifier.width(24.dp), color = MutedSlate, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                                        Text("${t.won}", Modifier.width(24.dp), color = ChalkWhite, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                                        Text("${t.drawn}", Modifier.width(24.dp), color = MutedSlate, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                                        Text("${t.lost}", Modifier.width(24.dp), color = MutedSlate, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                                        Text(
                                            if (t.goalDifference > 0) "+${t.goalDifference}" else "${t.goalDifference}",
                                            Modifier.width(32.dp),
                                            color = if (t.goalDifference >= 0) EmeraldFloodlight else CrimsonRed,
                                            style = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center
                                        )
                                        Text("${t.points}", Modifier.width(36.dp), color = ChampionshipGold, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    val currentRoundFx = fixtures.filter { it.matchday == room.currentMatchday }
                    val recentPlayed = fixtures.filter { it.matchPlayed }.sortedByDescending { it.matchday }.take(12)
                    val teamMap = remember(teams) { teams.associateBy { it.clubId } }
                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LazyColumn(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

                        // Cup Knockout Progress Pane
                        LazyColumn(modifier = Modifier.weight(0.85f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                }
                2 -> {
                    var chatInput by remember { mutableStateOf("") }
                    var selectedTargetClubId by remember { mutableStateOf<String?>(null) }
                    var playerHint by remember { mutableStateOf("صفقة نجم خط الهجوم") }
                    var feeStr by remember { mutableStateOf("3000000") }

                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Left: Live Chat
                        Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

                        // Right: Player-to-Player Transfers inside Room
                        LazyColumn(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                }
                else -> {
                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LazyColumn(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

                        LazyColumn(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                }
            }
        }
    }
}
