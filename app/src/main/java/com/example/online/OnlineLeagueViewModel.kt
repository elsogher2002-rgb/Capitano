package com.example.online

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface OnlineUiState<out T> {
    data object Loading : OnlineUiState<Nothing>
    data class Success<T>(val data: T) : OnlineUiState<T>
    data class Error(val message: String) : OnlineUiState<Nothing>
}

class OnlineLeagueViewModel(
    private val repo: OnlineLeagueRepository,
    val currentUserId: String
) : ViewModel() {

    private val _selectedRoomId = MutableStateFlow<String?>(null)
    val selectedRoomId: StateFlow<String?> = _selectedRoomId.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val publicRooms: StateFlow<OnlineUiState<List<OnlineRoom>>> = repo.observePublicRooms()
        .toUiState("تعذر تحميل الرومات العامة")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), OnlineUiState.Loading)

    val myRooms: StateFlow<OnlineUiState<List<OnlineRoom>>> = repo.observeMyRooms()
        .toUiState("تعذر تحميل غرفك")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), OnlineUiState.Loading)

    val globalChampions: StateFlow<OnlineUiState<List<GlobalChampionEntry>>> = repo.observeGlobalChampions()
        .toUiState("تعذر تحميل دوري بطل الأبطال")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), OnlineUiState.Loading)

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeRoom: StateFlow<OnlineRoom?> = _selectedRoomId
        .flatMapLatest { rid ->
            if (rid.isNullOrBlank()) flowOf(null)
            else repo.observeRoom(rid).catch { error ->
                val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                _actionMessage.value = fsErr?.localizedMessage ?: error.localizedMessage
                emit(null)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeRoomTeams: StateFlow<List<OnlineRoomTeam>> = activeRoom
        .flatMapLatest { room ->
            if (room == null) flowOf(emptyList())
            else repo.observeRoomTeams(room.id, room.publicVisible).catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeRoomChat: StateFlow<List<OnlineChatMessage>> = activeRoom
        .flatMapLatest { room ->
            if (room == null) flowOf(emptyList())
            else repo.observeRoomChat(room.id, room.publicVisible).catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeRoomTransfers: StateFlow<List<OnlineTransferOffer>> = activeRoom
        .flatMapLatest { room ->
            if (room == null) flowOf(emptyList())
            else repo.observeRoomTransfers(room.id).catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeRoomFixtures: StateFlow<List<OnlineFixture>> = activeRoom
        .flatMapLatest { room ->
            if (room == null) flowOf(emptyList())
            else repo.observeRoomFixtures(room.id, room.publicVisible).catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeRoomHistory: StateFlow<List<OnlineSeasonHistory>> = activeRoom
        .flatMapLatest { room ->
            if (room == null) flowOf(emptyList())
            else repo.observeRoomHistory(room.id, room.publicVisible).catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private fun <T> Flow<T>.toUiState(fallbackMsg: String): Flow<OnlineUiState<T>> {
        return map<T, OnlineUiState<T>> { OnlineUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(OnlineUiState.Error(rootError.localizedMessage ?: fallbackMsg))
            }
    }

    fun selectRoom(roomId: String?) {
        _selectedRoomId.value = roomId
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun createRoom(leagueId: String, roomName: String, managerName: String, publicVisible: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            repo.createRoom(leagueId, roomName, managerName, publicVisible)
                .onSuccess { created ->
                    _selectedRoomId.value = created.id
                    _actionMessage.value = "✅ تم إنشاء الروم بنجاح! الكود: ${created.roomCode}"
                }
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "تعذر إنشاء الروم"
                }
            _isBusy.value = false
        }
    }

    fun joinRoomByCode(code: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repo.joinRoomByCode(code)
                .onSuccess { room ->
                    _selectedRoomId.value = room.id
                    _actionMessage.value = "✅ دخلت روم ${room.roomName}"
                }
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "لم يتم العثور على الروم"
                }
            _isBusy.value = false
        }
    }

    fun claimClub(clubId: String, managerName: String) {
        val roomId = _selectedRoomId.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            repo.claimClub(roomId, clubId, managerName)
                .onSuccess {
                    _actionMessage.value = "✅ تم حجز النادي باسمك بنجاح!"
                }
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "تعذر حجز النادي"
                }
            _isBusy.value = false
        }
    }

    fun releaseClub(clubId: String) {
        val roomId = _selectedRoomId.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            repo.releaseClub(roomId, clubId)
                .onSuccess {
                    _actionMessage.value = "تم فك حجز النادي وأصبح متاحاً للجميع"
                }
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "تعذر فك الحجز"
                }
            _isBusy.value = false
        }
    }

    fun sendChat(senderName: String, clubName: String, text: String) {
        val room = activeRoom.value ?: return
        viewModelScope.launch {
            repo.sendChatMessage(room.id, senderName, clubName, text, room.publicVisible, room.memberUids)
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "تعذر إرسال الرسالة"
                }
        }
    }

    fun sendTransferOffer(fromClub: OnlineRoomTeam, toClub: OnlineRoomTeam, managerName: String, playerHint: String, fee: Long) {
        val roomId = _selectedRoomId.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            repo.sendTransferOffer(roomId, fromClub, toClub, managerName, playerHint, fee)
                .onSuccess {
                    _actionMessage.value = "📩 تم إرسال عرض الشراء إلى ${toClub.claimedByName}"
                }
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "تعذر إرسال العرض"
                }
            _isBusy.value = false
        }
    }

    fun respondOffer(offer: OnlineTransferOffer, accept: Boolean) {
        val roomId = _selectedRoomId.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            repo.respondTransferOffer(roomId, offer, accept)
                .onSuccess {
                    _actionMessage.value = if (accept) "✅ تمت الصفقة وانتقل اللاعب!" else "تم رفض العرض"
                }
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "تعذر الرد على العرض"
                }
            _isBusy.value = false
        }
    }

    fun playNextMatchday() {
        val room = activeRoom.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            repo.playOrSimNextMatchday(room)
                .onSuccess { msg -> _actionMessage.value = msg }
                .onFailure { err -> _actionMessage.value = err.localizedMessage ?: "تعذر محاكاة الجولة" }
            _isBusy.value = false
        }
    }

    fun advanceNextSeason() {
        val room = activeRoom.value ?: return
        val teams = activeRoomTeams.value
        viewModelScope.launch {
            _isBusy.value = true
            repo.finishSeasonAndCrownChampions(room, teams)
                .onSuccess { msg -> _actionMessage.value = msg }
                .onFailure { err -> _actionMessage.value = err.localizedMessage ?: "تعذر بدء الموسم الجديد" }
            _isBusy.value = false
        }
    }
}
