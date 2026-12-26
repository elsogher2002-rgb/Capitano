package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.local.OwnerSettingsState
import com.example.data.local.OwnerSettingsStore
import com.example.data.local.PitchBossDatabase
import com.example.data.model.*
import com.example.data.repository.CareerRepository
import com.example.data.repository.CareerSlotSummary
import com.example.data.world.WorldGenerator
import com.example.engine.CareerEngine
import com.example.engine.MatchEngine
import com.example.localization.AppLanguage
import com.example.ui.theme.AppVisualTheme
import com.example.util.SponsorAdHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.random.Random

sealed class CelebrationEvent {
    data class TrophyWon(val titleAr: String, val titleEn: String, val clubName: String) : CelebrationEvent()
    data class JobOfferAlert(val offer: JobOffer) : CelebrationEvent()
    data class SeasonRecap(
        val finishedSeason: Int,
        val clubNameAr: String,
        val clubNameEn: String,
        val leagueNameAr: String,
        val leagueNameEn: String,
        val finalRank: Int,
        val totalTeams: Int,
        val wonLeagueTitle: Boolean,
        val promotedToAr: String? = null,
        val promotedToEn: String? = null,
        val relegatedToAr: String? = null,
        val relegatedToEn: String? = null,
        val topScorer: String = "-",
        val bestPlayer: String = "-",
        val prizeEarned: Long = 0L
    ) : CelebrationEvent()
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = CareerRepository(PitchBossDatabase.getInstance(application).saveSlotDao())
    private val ownerStore = OwnerSettingsStore(application)

    val ownerSettings: StateFlow<OwnerSettingsState> = ownerStore.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OwnerSettingsState())

    val saveSlots: StateFlow<List<CareerSlotSummary>> = repo.slotSummaries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _language = MutableStateFlow(AppLanguage.ARABIC)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _visualTheme = MutableStateFlow(AppVisualTheme.EMERALD_NIGHT)
    val visualTheme: StateFlow<AppVisualTheme> = _visualTheme.asStateFlow()

    private val _career = MutableStateFlow<CareerSaveState?>(null)
    val career: StateFlow<CareerSaveState?> = _career.asStateFlow()

    private val _liveMatch = MutableStateFlow<LiveMatchState?>(null)
    val liveMatch: StateFlow<LiveMatchState?> = _liveMatch.asStateFlow()

    private val _matchSpeed = MutableStateFlow(1) // 1, 2, 4
    val matchSpeed: StateFlow<Int> = _matchSpeed.asStateFlow()

    private val _isMatchPaused = MutableStateFlow(false)
    val isMatchPaused: StateFlow<Boolean> = _isMatchPaused.asStateFlow()

    private val _cameraMode = MutableStateFlow(CameraViewMode.VIEW_2D)
    val cameraMode: StateFlow<CameraViewMode> = _cameraMode.asStateFlow()

    private val _commentator = MutableStateFlow(CommentatorStyle.ARABIC_HYPE)
    val commentator: StateFlow<CommentatorStyle> = _commentator.asStateFlow()

    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _celebrationEvent = MutableStateFlow<CelebrationEvent?>(null)
    val celebrationEvent: StateFlow<CelebrationEvent?> = _celebrationEvent.asStateFlow()

    private val _pendingAdRewardSource = MutableStateFlow<String?>(null)
    private val _pendingPostMatchRecovery = MutableStateFlow(false)
    private val _postMatchAdClaimed = MutableStateFlow(false)
    val postMatchAdClaimed: StateFlow<Boolean> = _postMatchAdClaimed.asStateFlow()

    private var matchLoopJob: Job? = null
    private var pendingSaveJob: Job? = null
    private val saveMutex = Mutex()
    private var cachedLiveHomeClub: Club? = null
    private var cachedLiveAwayClub: Club? = null
    private var cachedLiveHomeSquad: List<Player> = emptyList()
    private var cachedLiveAwaySquad: List<Player> = emptyList()
    private var cachedSubCount: Int = -1
    private var halfTimeBoost = 1.0f

    init {
        viewModelScope.launch {
            ownerStore.state.collect { st ->
                _matchSpeed.value = st.defaultMatchSpeed
            }
        }
    }

    fun setLanguage(lang: AppLanguage) { _language.value = lang }
    fun setVisualTheme(theme: AppVisualTheme) { _visualTheme.value = theme }
    fun setCameraMode(mode: CameraViewMode) { _cameraMode.value = mode }
    fun setCommentator(style: CommentatorStyle) { _commentator.value = style }
    fun setSoundEnabled(enabled: Boolean) { _soundEnabled.value = enabled }
    fun setMatchSpeed(speed: Int) {
        _matchSpeed.value = speed
        viewModelScope.launch { ownerStore.setDefaultMatchSpeed(speed) }
    }
    fun toggleMatchPause() { _isMatchPaused.value = !_isMatchPaused.value }
    fun clearToast() { _toastMessage.value = null }
    fun notify(msg: String) { _toastMessage.value = msg }
    fun clearCelebrationEvent() { _celebrationEvent.value = null }

    fun setSoundVolume(vol: Float) {
        viewModelScope.launch { ownerStore.setSoundVolume(vol) }
    }

    fun createNewCareer(
        slotId: Int,
        managerName: String,
        nationality: String,
        appearance: ManagerAppearance,
        gameMode: GameMode,
        customClubName: String = "FC Phoenix",
        customClubCity: String = "Cairo",
        customPrimaryHex: Long = 0xFF00D26A,
        customSecondaryHex: Long = 0xFFF5B82E,
        customPattern: KitPattern = KitPattern.VERTICAL_STRIPES,
        philosophy: ManagerPhilosophy = ManagerPhilosophy.BALANCED,
        onCreated: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val state = withContext(Dispatchers.Default) {
                WorldGenerator.createNewCareerWorld(
                    slotId = slotId,
                    managerName = managerName,
                    nationality = nationality,
                    appearance = appearance,
                    gameMode = gameMode,
                    customClubName = customClubName,
                    customClubCity = customClubCity,
                    customPrimaryHex = customPrimaryHex,
                    customSecondaryHex = customSecondaryHex,
                    customPattern = customPattern,
                    philosophy = philosophy
                )
            }
            _career.value = state
            saveMutex.withLock { repo.saveCareer(state) }
            _isLoading.value = false
            onCreated()
        }
    }

    fun loadCareerSlot(slotId: Int, onLoaded: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val loaded = repo.loadCareer(slotId)
            if (loaded != null) {
                val finalState = redeemPendingMenuGrantsIfReady(loaded)
                _career.value = finalState
                onLoaded()
            } else {
                notify("Could not load career slot #$slotId")
            }
            _isLoading.value = false
        }
    }

    fun deleteCareerSlot(slotId: Int) {
        viewModelScope.launch { repo.deleteCareer(slotId) }
    }

    fun exitToMainMenu() {
        matchLoopJob?.cancel()
        val snapshot = _career.value
        pendingSaveJob?.cancel()
        _liveMatch.value = null
        _career.value = null
        if (snapshot != null) {
            viewModelScope.launch {
                saveMutex.withLock { repo.saveCareer(snapshot) }
            }
        }
    }

    private fun commitState(newState: CareerSaveState, immediate: Boolean = false) {
        _career.value = newState
        pendingSaveJob?.cancel()
        pendingSaveJob = viewModelScope.launch {
            if (!immediate) delay(380L)
            saveMutex.withLock {
                repo.saveCareer(newState)
            }
        }
    }

    fun selectStarterClub(clubId: String) {
        val current = _career.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            val started = withContext(Dispatchers.Default) {
                CareerEngine.selectStarterClub(current, clubId)
            }
            val redeemed = redeemPendingMenuGrantsIfReady(started)
            commitState(redeemed, immediate = true)
            _isLoading.value = false
        }
    }

    private suspend fun redeemPendingMenuGrantsIfReady(state: CareerSaveState): CareerSaveState {
        if (!state.hasSelectedStarterClub || state.activeClubId.isBlank()) return state
        val pending = ownerSettings.value.pendingSponsorGrants
        if (pending <= 0) return state
        val (rewarded, payout) = GameActions.applySponsorAdReward(state, SponsorAdHelper.SOURCE_MAIN_MENU, grantCount = pending)
        ownerStore.clearPendingSponsorGrants()
        repo.saveCareer(rewarded)
        notify(
            if (_language.value == AppLanguage.ARABIC) "🎁 تم صرف منحة الراعي المحفوظة (+${CareerEngine.formatMoney(payout)})!"
            else "🎁 Redeemed saved sponsor grant (+${CareerEngine.formatMoney(payout)})!"
        )
        return rewarded
    }

    fun markSponsorAdClicked(source: String) {
        _pendingAdRewardSource.value = source
    }

    fun claimPendingSponsorAdRewardOnReturn() {
        val source = _pendingAdRewardSource.value ?: return
        _pendingAdRewardSource.value = null
        if (source == SponsorAdHelper.SOURCE_QUICK_SIM || source == SponsorAdHelper.SOURCE_SKIP_MATCH) {
            SoundManager.playClick(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
            notify(
                if (_language.value == AppLanguage.ARABIC) {
                    "⚡ شكراً لدعمك! تم تنفيذ محاكاة/تخطي المباراة بنجاح."
                } else {
                    "⚡ Thanks for supporting! Match simulation unlocked."
                }
            )
            return
        }
        if (source == SponsorAdHelper.SOURCE_POST_MATCH) {
            _postMatchAdClaimed.value = true
        }
        val state = _career.value
        if (state != null && state.hasSelectedStarterClub && state.activeClubId.isNotBlank()) {
            val (updated, payout) = GameActions.applySponsorAdReward(state, source, grantCount = 1)
            if (source == SponsorAdHelper.SOURCE_POST_MATCH && _liveMatch.value != null) {
                _pendingPostMatchRecovery.value = true
            }
            commitState(updated)
            SoundManager.playClick(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
            val msg = if (_language.value == AppLanguage.ARABIC) {
                if (source == SponsorAdHelper.SOURCE_POST_MATCH) {
                    "🎁 تم استلام مكافأة الراعي: +${CareerEngine.formatMoney(payout)} واستشفاء +6 لياقة!"
                } else {
                    "🎁 شكراً لدعمك! تم إضافة +${CareerEngine.formatMoney(payout)} لخزينة النادي!"
                }
            } else {
                if (source == SponsorAdHelper.SOURCE_POST_MATCH) {
                    "🎁 Post-Match Sponsor Reward: +${CareerEngine.formatMoney(payout)} & +6 Fitness!"
                } else {
                    "🎁 Sponsor Grant Claimed: +${CareerEngine.formatMoney(payout)} added to your club!"
                }
            }
            notify(msg)
        } else {
            viewModelScope.launch {
                ownerStore.incrementPendingSponsorGrants()
                SoundManager.playClick(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
                notify(
                    if (_language.value == AppLanguage.ARABIC) {
                        "🎁 شكراً لدعمك! تم حفظ منحة (+$120K) وستُضاف لناديك فور دخول المسيرة!"
                    } else {
                        "🎁 Sponsor Voucher Saved (+$120K)! It will credit automatically once you enter your club!"
                    }
                )
            }
        }
    }

    fun nextLeagueFixture(): Fixture? {
        val state = _career.value ?: return null
        val clubId = state.activeClubId
        return state.fixtures
            .filter { !it.isPlayed && (it.homeClubId == clubId || it.awayClubId == clubId) }
            .minByOrNull { it.matchday }
    }

    fun startLiveMatch(fixture: Fixture? = null, isFriendly: Boolean = false, friendlyOpponentId: String? = null, forceForeignRef: Boolean = false) {
        val state = _career.value ?: return
        val userClub = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return
        val fx = if (isFriendly) {
            val opp = state.clubs.firstOrNull { it.id == friendlyOpponentId } ?: state.clubs.firstOrNull { it.id != userClub.id } ?: return
            Fixture(
                id = "friendly_${System.currentTimeMillis()}",
                competitionId = "FRIENDLY",
                competitionNameAr = "مباراة ودية تحضيرية",
                competitionNameEn = "Friendly Match",
                roundLabel = "Friendly",
                matchday = state.currentWeek,
                homeClubId = userClub.id,
                awayClubId = opp.id,
                stadiumName = userClub.stadiumName
            )
        } else {
            fixture ?: nextLeagueFixture() ?: run {
                // Season finished -> advance season!
                advanceToNextSeason()
                return
            }
        }

        viewModelScope.launch {
            val prepared = withContext(Dispatchers.Default) {
                val homeClub = state.clubs.firstOrNull { it.id == fx.homeClubId } ?: return@withContext null
                val awayClub = state.clubs.firstOrNull { it.id == fx.awayClubId } ?: return@withContext null
                val homeSquad = state.players.filter { it.clubId == homeClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
                val awaySquad = state.players.filter { it.clubId == awayClub.id && it.youthTier == YouthTier.FIRST_TEAM && !it.isRetired }
                val league = state.leagues.firstOrNull { it.id == userClub.leagueId }
                val initial = MatchEngine.createInitialLiveMatch(
                    fixture = fx,
                    homeClub = homeClub,
                    awayClub = awayClub,
                    homePlayers = homeSquad,
                    awayPlayers = awaySquad,
                    userClubId = userClub.id,
                    userTactics = state.tactics,
                    climate = league?.climate ?: ClimateProfile.TEMPERATE,
                    ballType = state.activeBallType,
                    forceForeignRef = forceForeignRef
                )
                Triple(homeClub to awayClub, homeSquad to awaySquad, initial)
            } ?: return@launch

            cachedLiveHomeClub = prepared.first.first
            cachedLiveAwayClub = prepared.first.second
            cachedLiveHomeSquad = prepared.second.first
            cachedLiveAwaySquad = prepared.second.second
            cachedSubCount = 0

            halfTimeBoost = 1.0f
            _isMatchPaused.value = false
            _postMatchAdClaimed.value = false
            _pendingPostMatchRecovery.value = false
            _liveMatch.value = prepared.third
            SoundManager.playWhistle(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
            runLiveMatchLoop()
        }
    }

    private fun runLiveMatchLoop() {
        matchLoopJob?.cancel()
        matchLoopJob = viewModelScope.launch {
            while (true) {
                val live = _liveMatch.value ?: break
                if (live.isFinished) break
                if (!_isMatchPaused.value && !live.isHalfTime && !live.isPenaltyShootout) {
                    val state = _career.value ?: break
                    val hc = cachedLiveHomeClub?.takeIf { it.id == live.homeClubId }
                        ?: state.clubs.firstOrNull { it.id == live.homeClubId }?.also { cachedLiveHomeClub = it }
                        ?: break
                    val ac = cachedLiveAwayClub?.takeIf { it.id == live.awayClubId }
                        ?: state.clubs.firstOrNull { it.id == live.awayClubId }?.also { cachedLiveAwayClub = it }
                        ?: break

                    if (cachedLiveHomeSquad.isEmpty() || cachedLiveAwaySquad.isEmpty() || cachedSubCount != live.subsUsed) {
                        val (hs, asq) = withContext(Dispatchers.Default) {
                            state.players.filter { it.clubId == hc.id && it.youthTier == YouthTier.FIRST_TEAM } to
                                state.players.filter { it.clubId == ac.id && it.youthTier == YouthTier.FIRST_TEAM }
                        }
                        cachedLiveHomeSquad = hs
                        cachedLiveAwaySquad = asq
                        cachedSubCount = live.subsUsed
                    }
                    val hs = cachedLiveHomeSquad
                    val asq = cachedLiveAwaySquad
                    val stepped = withContext(Dispatchers.Default) {
                        MatchEngine.stepMatchMinute(
                            state = live,
                            homeClub = hc,
                            awayClub = ac,
                            homeSquad = hs,
                            awaySquad = asq,
                            userTactics = state.tactics,
                            managerSkills = state.manager.skills,
                            halfTimeBoost = halfTimeBoost,
                            interactiveShootoutOnDraw = true
                        )
                    }
                    if (stepped.homeScore + stepped.awayScore > live.homeScore + live.awayScore) {
                        SoundManager.playGoalCheer(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
                    } else if (stepped.events.size > live.events.size && stepped.events.last().type in listOf(MatchEventType.YELLOW_CARD, MatchEventType.VAR_RED_UPGRADE)) {
                        SoundManager.playCardAlert(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
                    } else if (stepped.isHalfTime && !live.isHalfTime || stepped.isFinished || stepped.isPenaltyShootout) {
                        SoundManager.playWhistle(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
                    }
                    _liveMatch.value = stepped
                }
                val delayMs = when (_matchSpeed.value) {
                    4 -> 90L
                    2 -> 210L
                    else -> 420L
                }
                delay(delayMs)
            }
        }
    }

    fun takeLivePenaltyKick(shooterId: String, corner: String) {
        val state = _career.value ?: return
        val live = _liveMatch.value ?: return
        if (!live.isPenaltyShootout) return
        val shooter = state.players.firstOrNull { it.id == shooterId }
        val oppClubId = if (live.isUserHome) live.awayClubId else live.homeClubId
        val oppGk = state.players.filter { it.clubId == oppClubId && it.position == Position.GK }.maxByOrNull { it.overall }
        val next = MatchEngine.takePenaltyKick(
            state = live,
            corner = corner,
            shooterName = shooter?.name ?: "Captain",
            shooterStat = shooter?.shooting ?: 70,
            oppGkStat = oppGk?.overall ?: 68
        )
        if (next.penHomeHistory.lastOrNull() == true && live.isUserHome || next.penAwayHistory.lastOrNull() == true && !live.isUserHome) {
            SoundManager.playGoalCheer(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
        } else {
            SoundManager.playCardAlert(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
        }
        _liveMatch.value = next
    }

    fun resumeFromHalfTime(talkType: String) {
        val current = _liveMatch.value ?: return
        val (boost, mentality, shout, msgAr, msgEn) = when (talkType) {
            "FIRE_UP" -> listOf(
                1.16f, MatchMentality.ATTACKING, TouchlineShout.DEMAND_MORE,
                "🔥 خطاب ناري في غرفة الملابس! الفريق ينزل للشوط الثاني بضغط كاسح!",
                "🔥 Fiery team talk! Players storm out for the second half hungry for goals!"
            )
            "COUNTER_TRAP" -> listOf(
                1.11f, MatchMentality.BALANCED, TouchlineShout.ENCOURAGE,
                "⚡ خطة التحول السريع جاهزة — مصيدة مرتدات خاطفة في الشوط الثاني!",
                "⚡ Counter-attacking trap set! Ready to strike swiftly on transition!"
            )
            "DISCIPLINE" -> listOf(
                1.07f, MatchMentality.BALANCED, TouchlineShout.TIGHTEN_UP,
                "🟨 هدوء وانضباط تام لتفادي الكروت والأخطاء أمام الحكم!",
                "🟨 Calm & disciplined! Tighter control to avoid needless bookings!"
            )
            "CALM_FOCUS" -> listOf(
                1.09f, current.mentality, TouchlineShout.ENCOURAGE,
                "🧠 تركيز تكتيكي عالٍ وتنظيم مثالي بين الخطوط في الشوط الثاني!",
                "🧠 Tactical clarity! Sharper positioning and passing lanes for the 2nd half!"
            )
            else -> listOf(
                1.04f, MatchMentality.DEFENSIVE, TouchlineShout.TIGHTEN_UP,
                "🛡️ غلق المساحات وتأمين الخط الخلفي بكل تركيز!",
                "🛡️ Defensive lockdown! Compact shape protecting the box!"
            )
        }
        halfTimeBoost = boost as Float
        _liveMatch.value = current.copy(
            isHalfTime = false,
            mentality = mentality as MatchMentality,
            activeShout = shout as TouchlineShout,
            shoutExpiresMinute = current.minute + 12,
            commentaryLineAr = msgAr as String,
            commentaryLineEn = msgEn as String
        )
    }

    fun makeLiveSubstitution(outPlayerId: String, inPlayerId: String) {
        val state = _career.value ?: return
        val live = _liveMatch.value ?: return
        if (live.subsUsed >= 5) {
            notify("Max 5 substitutions used!")
            return
        }
        val newStarters = state.tactics.starterIds.map { if (it == outPlayerId) inPlayerId else it }
        val newBench = state.tactics.benchIds.map { if (it == inPlayerId) outPlayerId else it }
        val inPlayer = state.players.firstOrNull { it.id == inPlayerId }
        val outPlayer = state.players.firstOrNull { it.id == outPlayerId }
        _career.value = state.copy(tactics = state.tactics.copy(starterIds = newStarters, benchIds = newBench))
        val updatedStamina = live.playerStamina + (inPlayerId to (inPlayer?.fitness ?: 92).coerceAtLeast(88))
        val updatedRatings = live.playerRatings + (inPlayerId to (live.playerRatings[inPlayerId] ?: 6.6f))
        _liveMatch.value = live.copy(
            subsUsed = live.subsUsed + 1,
            playerStamina = updatedStamina,
            playerRatings = updatedRatings,
            events = live.events + MatchEvent(
                minute = live.minute, type = MatchEventType.SUBSTITUTION, isHome = live.isUserHome,
                playerName = inPlayer?.name ?: "Sub", assistName = outPlayer?.name,
                textAr = "تبديل تكتيكي: دخول ${inPlayer?.name} وخروج ${outPlayer?.name}",
                textEn = "Tactical Sub: ${inPlayer?.name} replaces ${outPlayer?.name}"
            )
        )
    }

    fun issueTouchlineShout(shout: TouchlineShout) {
        val live = _liveMatch.value ?: return
        SoundManager.playClick(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
        _liveMatch.value = live.copy(
            activeShout = shout,
            shoutExpiresMinute = live.minute + 10,
            commentaryLineAr = "تعليمات من خط التماس: ${shout.labelAr}!",
            commentaryLineEn = "Touchline Shout: ${shout.labelEn}!"
        )
    }

    fun setMatchMentality(mentality: MatchMentality) {
        val live = _liveMatch.value ?: return
        _liveMatch.value = live.copy(mentality = mentality)
    }

    fun resolveLiveFlashDecision(choice: String) {
        val live = _liveMatch.value ?: return
        SoundManager.playClick(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
        val (mentality, shout, msgAr, msgEn) = when (choice) {
            "PRESS" -> listOf(
                MatchMentality.ALL_OUT,
                TouchlineShout.ALL_OUT_ATTACK,
                "⚡ قرار جريء! ضغط كاسح بكل الخطوط لخطف الهدف!",
                "⚡ BOLD CALL! All-out high press activated!"
            )
            "COUNTER" -> listOf(
                MatchMentality.BALANCED,
                TouchlineShout.DEMAND_MORE,
                "🎯 إغلاق العمق والانطلاق بمرتدات خاطفة سريعة!",
                "🎯 TACTICAL TRAP! Compact shape ready to counter at pace!"
            )
            else -> listOf(
                MatchMentality.ULTRA_DEFENSIVE,
                TouchlineShout.TIGHTEN_UP,
                "🛡️ تأمين الدفاع وإغلاق كافة المساحات أمام المرمى!",
                "🛡️ LOCKDOWN! Backline drops deep to protect the box!"
            )
        }
        halfTimeBoost = (halfTimeBoost + 0.05f).coerceAtMost(1.22f)
        _liveMatch.value = live.copy(
            mentality = mentality as MatchMentality,
            activeShout = shout as TouchlineShout,
            shoutExpiresMinute = live.minute + 12,
            flashDecisionPromptAr = null,
            flashDecisionPromptEn = null,
            flashDecisionResolved = true,
            commentaryLineAr = msgAr as String,
            commentaryLineEn = msgEn as String
        )
    }

    fun quickSimCurrentOrNextMatch() {
        val state = _career.value ?: return
        val live = _liveMatch.value
        if (live != null && !live.isFinished) {
            matchLoopJob?.cancel()
            viewModelScope.launch {
                val finished = withContext(Dispatchers.Default) {
                    var sim = live.copy(isHalfTime = false)
                    val hc = state.clubs.firstOrNull { it.id == sim.homeClubId } ?: return@withContext null
                    val ac = state.clubs.firstOrNull { it.id == sim.awayClubId } ?: return@withContext null
                    val hs = state.players.filter { it.clubId == hc.id && it.youthTier == YouthTier.FIRST_TEAM }
                    val asq = state.players.filter { it.clubId == ac.id && it.youthTier == YouthTier.FIRST_TEAM }
                    while (!sim.isFinished) {
                        if (sim.isHalfTime) sim = sim.copy(isHalfTime = false)
                        sim = MatchEngine.stepMatchMinute(sim, hc, ac, hs, asq, state.tactics, state.manager.skills, halfTimeBoost)
                    }
                    sim
                } ?: return@launch
                _liveMatch.value = finished
            }
        } else {
            val fx = nextLeagueFixture() ?: run { advanceToNextSeason(); return }
            _postMatchAdClaimed.value = false
            _pendingPostMatchRecovery.value = false
            viewModelScope.launch {
                val sim = withContext(Dispatchers.Default) {
                    val hc = state.clubs.firstOrNull { it.id == fx.homeClubId } ?: return@withContext null
                    val ac = state.clubs.firstOrNull { it.id == fx.awayClubId } ?: return@withContext null
                    val hs = state.players.filter { it.clubId == hc.id && it.youthTier == YouthTier.FIRST_TEAM }
                    val asq = state.players.filter { it.clubId == ac.id && it.youthTier == YouthTier.FIRST_TEAM }
                    val league = state.leagues.firstOrNull { it.id == hc.leagueId }
                    MatchEngine.simulateInstantMatch(
                        fx, hc, ac, hs, asq, state.activeClubId, state.tactics,
                        state.manager.skills, league?.climate ?: ClimateProfile.TEMPERATE, state.activeBallType
                    )
                } ?: return@launch
                _liveMatch.value = sim
            }
        }
    }

    fun finishLiveMatchAndApply() {
        val state = _career.value ?: return
        val live = _liveMatch.value ?: return
        matchLoopJob?.cancel()
        val applyPostBonus = _pendingPostMatchRecovery.value
        _pendingPostMatchRecovery.value = false
        _postMatchAdClaimed.value = false

        if (live.fixtureId.startsWith("friendly_") || live.fixtureId.startsWith("hist_")) {
            _liveMatch.value = null
            if (applyPostBonus) commitState(GameActions.applyPostMatchRecovery(state), immediate = true)
            notify(if (_language.value == AppLanguage.ARABIC) "انتهت المباراة بنجاح!" else "Match completed!")
            return
        }
        val prevOfferIds = state.pendingJobOffers.map { it.id }.toSet()
        val userWon = if (live.isUserHome) live.homeScore > live.awayScore else live.awayScore > live.homeScore
        if (live.fixtureId.startsWith("cup_")) {
            val cupType = live.fixtureId.removePrefix("cup_").substringBefore("_${state.seasonNumber}_")
            val prevTrophies = state.manager.stats.trophies
            viewModelScope.launch {
                val next = withContext(Dispatchers.Default) {
                    val baseNext = TournamentActions.applyCupWinBonus(state, cupType, userWon)
                    if (applyPostBonus) GameActions.applyPostMatchRecovery(baseNext) else baseNext
                }
                _liveMatch.value = null
                commitState(next, immediate = true)
                val wonFinalTrophy = next.manager.stats.trophies > prevTrophies
                if (wonFinalTrophy) {
                    SoundManager.playTrophyFanfare(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
                    val club = next.clubs.firstOrNull { it.id == next.activeClubId }
                    val latestTrophy = club?.museumTrophies?.lastOrNull()
                    _celebrationEvent.value = CelebrationEvent.TrophyWon(
                        titleAr = latestTrophy?.nameAr ?: "بطولة جديدة",
                        titleEn = latestTrophy?.nameEn ?: "New Trophy",
                        clubName = club?.nameEn ?: ""
                    )
                } else if (userWon) {
                    val nextStage = TournamentActions.currentStageFor(next, cupType)
                    SoundManager.playGoalCheer(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
                    notify(
                        if (_language.value == AppLanguage.ARABIC) "تأهلت إلى ${TournamentActions.stageLabelAr(nextStage)}!"
                        else "Advanced to the $nextStage!"
                    )
                } else {
                    notify(if (_language.value == AppLanguage.ARABIC) "انتهى مشوار الكأس هذه النسخة" else "Knocked out of the cup!")
                }
            }
            return
        }
        _liveMatch.value = null
        viewModelScope.launch {
            _isLoading.value = true
            val next = withContext(Dispatchers.Default) {
                val baseNext = CareerEngine.applyUserMatchResult(state, live)
                if (applyPostBonus) GameActions.applyPostMatchRecovery(baseNext) else baseNext
            }
            commitState(next, immediate = true)
            _isLoading.value = false
            val newlyArrivedOffer = next.pendingJobOffers.firstOrNull { it.id !in prevOfferIds }
            if (newlyArrivedOffer != null) {
                _celebrationEvent.value = CelebrationEvent.JobOfferAlert(newlyArrivedOffer)
            }
        }
    }

    fun startCupMatch(cupType: String) {
        val state = _career.value ?: return
        val fx = TournamentActions.createCupFixtureForUser(state, cupType) ?: return
        startLiveMatch(fixture = fx, forceForeignRef = true)
    }

    fun startHistoricMatch(scenario: HistoricScenario) {
        val state = _career.value ?: return
        val hc = state.clubs.firstOrNull { it.id == scenario.homeClubId } ?: state.clubs.first()
        val ac = state.clubs.firstOrNull { it.id == scenario.awayClubId } ?: state.clubs.last()
        val fx = Fixture(
            id = "hist_${scenario.id}",
            competitionId = "HISTORIC",
            competitionNameAr = scenario.titleAr,
            competitionNameEn = scenario.titleEn,
            roundLabel = "Historic Final",
            matchday = state.currentWeek,
            homeClubId = hc.id,
            awayClubId = ac.id,
            isFinal = true,
            stadiumName = scenario.stadium
        )
        startLiveMatch(fixture = fx, forceForeignRef = true)
    }

    fun draftStarPlayer(playerId: String) {
        val state = _career.value ?: return
        commitState(TournamentActions.draftStarIntoClub(state, playerId))
        notify("Drafted superstar into your squad!")
    }

    fun assignMentor(youthId: String, mentorId: String) {
        val state = _career.value ?: return
        commitState(
            state.copy(players = state.players.map { p ->
                if (p.id == youthId) p.copy(mentoringByPlayerId = mentorId, potential = (p.potential + 2).coerceAtMost(96), mentality = (p.mentality + 4).coerceAtMost(95)) else p
            })
        )
        notify("Mentoring partnership started!")
    }

    fun hostDressingRoomEvent(eventType: String) {
        val state = _career.value ?: return
        val clubId = state.activeClubId
        val delta = if (eventType == "BIRTHDAY") 8 else 5
        commitState(
            state.copy(
                players = state.players.map { p ->
                    if (p.clubId == clubId) p.copy(morale = (p.morale + delta).coerceAtMost(100), chemistry = (p.chemistry + 4).coerceAtMost(100)) else p
                }
            )
        )
        notify("Team morale & chemistry boosted!")
    }

    fun changePlayerNumber(playerId: String, newNumber: Int) {
        val state = _career.value ?: return
        commitState(state.copy(players = state.players.map { if (it.id == playerId) it.copy(jerseyNumber = newNumber.coerceIn(1, 99), morale = (it.morale + 5).coerceAtMost(100)) else it }))
    }

    fun callUpNationalPlayer(playerId: String) {
        val state = _career.value ?: return
        val ntId = state.activeNationalTeamId ?: return
        commitState(
            state.copy(nationalTeams = state.nationalTeams.map { nt ->
                if (nt.id == ntId) {
                    val updated = if (playerId in nt.squadPlayerIds) nt.squadPlayerIds - playerId else (nt.squadPlayerIds + playerId).take(26)
                    nt.copy(squadPlayerIds = updated, chemistry = (nt.chemistry + 2).coerceAtMost(100))
                } else nt
            })
        )
    }

    fun advanceToNextSeason() {
        val state = _career.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            val prevTrophies = state.manager.stats.trophies
            val prevClub = state.clubs.firstOrNull { it.id == state.activeClubId }
            val prevLeague = prevClub?.let { pc -> state.leagues.firstOrNull { it.id == pc.leagueId } }
            val prevSorted = prevLeague?.standings?.sortedWith(
                compareByDescending<StandingRow> { it.points }
                    .thenByDescending { it.goalDifference }
                    .thenByDescending { it.goalsFor }
            ) ?: emptyList()
            val finalRank = prevSorted.indexOfFirst { it.clubId == prevClub?.id }.let { if (it >= 0) it + 1 else 1 }
            val prizeEarned = if (prevLeague != null) {
                maxOf(50_000L, prevLeague.prizeFirst - (finalRank - 1).coerceAtLeast(0) * prevLeague.prizePerRank)
            } else 0L

            val next = withContext(Dispatchers.Default) {
                CareerEngine.finishSeasonAndAdvance(state)
            }
            commitState(next, immediate = true)
            _isLoading.value = false

            val nextClub = next.clubs.firstOrNull { it.id == next.activeClubId }
            val nextLeague = nextClub?.let { nc -> next.leagues.firstOrNull { it.id == nc.leagueId } }
            val wonTitle = next.manager.stats.trophies > prevTrophies
            val didPromote = prevLeague != null && nextLeague != null && nextLeague.tier < prevLeague.tier
            val didRelegate = prevLeague != null && nextLeague != null && nextLeague.tier > prevLeague.tier

            if (wonTitle || didPromote) {
                SoundManager.playTrophyFanfare(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
            }
            val latestAward = next.seasonAwards.lastOrNull {
                it.season == state.seasonNumber && it.leagueName == prevLeague?.nameEn
            }
            _celebrationEvent.value = CelebrationEvent.SeasonRecap(
                finishedSeason = state.seasonNumber,
                clubNameAr = prevClub?.nameAr ?: "",
                clubNameEn = prevClub?.nameEn ?: "",
                leagueNameAr = prevLeague?.nameAr ?: "",
                leagueNameEn = prevLeague?.nameEn ?: "",
                finalRank = finalRank,
                totalTeams = prevLeague?.clubIds?.size ?: 1,
                wonLeagueTitle = wonTitle,
                promotedToAr = if (didPromote) nextLeague?.nameAr else null,
                promotedToEn = if (didPromote) nextLeague?.nameEn else null,
                relegatedToAr = if (didRelegate) nextLeague?.nameAr else null,
                relegatedToEn = if (didRelegate) nextLeague?.nameEn else null,
                topScorer = latestAward?.topScorer ?: "-",
                bestPlayer = latestAward?.bestPlayer ?: "-",
                prizeEarned = prizeEarned
            )
            notify(if (_language.value == AppLanguage.ARABIC) "موسم جديد بدأ مع دفعة ناشئين جديدة!" else "New season started with fresh youth intake!")
        }
    }

    fun updateTactics(tactics: TacticalPlan) {
        val state = _career.value ?: return
        commitState(state.copy(tactics = tactics))
    }

    fun saveTacticPreset(name: String) {
        val state = _career.value ?: return
        val preset = state.tactics.copy(id = "tac_${System.currentTimeMillis()}", name = name)
        commitState(state.copy(savedTactics = (state.savedTactics + preset).takeLast(6)))
        notify("Tactic preset saved: $name")
    }

    fun upgradeManagerSkill(key: String) {
        val state = _career.value ?: return
        commitState(GameActions.upgradeManagerSkill(state, key))
    }

    fun upgradeLicense() {
        val state = _career.value ?: return
        val (next, err) = GameActions.upgradeCoachingLicense(state)
        if (err != null) notify(err) else commitState(next)
    }

    fun acceptJobOffer(offer: JobOffer) {
        val state = _career.value ?: return
        viewModelScope.launch {
            _isLoading.value = true
            val next = withContext(Dispatchers.Default) {
                GameActions.acceptJobOffer(state, offer)
            }
            commitState(next, immediate = true)
            _isLoading.value = false
            _celebrationEvent.value = null
            notify(if (_language.value == AppLanguage.ARABIC) "تم التوقيع الرسمي مع ${offer.clubNameAr}!" else "Signed with ${offer.clubNameEn}!")
        }
    }

    fun rejectJobOffer(offerId: String) {
        val state = _career.value ?: return
        commitState(GameActions.rejectJobOffer(state, offerId))
        _celebrationEvent.value = null
        notify(if (_language.value == AppLanguage.ARABIC) "تم رفض العرض باحترام — لا يوجد أي خصم من الإدارة" else "Offer declined cleanly with zero board penalty")
    }

    fun resignFromClub() {
        val state = _career.value ?: return
        if (state.activeClubId.isBlank()) return
        val clubName = state.clubs.firstOrNull { it.id == state.activeClubId }?.let {
            if (_language.value == AppLanguage.ARABIC) it.nameAr else it.nameEn
        } ?: ""
        viewModelScope.launch {
            _isLoading.value = true
            val next = withContext(Dispatchers.Default) {
                GameActions.resignFromClub(state)
            }
            commitState(next, immediate = true)
            _isLoading.value = false
            notify(
                if (_language.value == AppLanguage.ARABIC) "تم تقديم استقالتك من $clubName — عروض الأندية متاحة الآن في قسم الوظائف!"
                else "Resigned from $clubName — new club offers are ready in the Jobs Hub!"
            )
        }
    }

    fun applyForVacantJob(clubId: String) {
        val state = _career.value ?: return
        val club = state.clubs.firstOrNull { it.id == clubId } ?: return
        val reqDiff = club.reputation - (state.manager.license.maxClubRep + state.manager.reputation / 60)
        if (reqDiff > 12) {
            notify("Board rejected interview: Reputation or Coaching License too low for ${club.nameEn}")
        } else {
            val l = state.leagues.firstOrNull { it.id == club.leagueId }
            val offer = JobOffer(
                id = "vac_${club.id}_${state.currentWeek}", clubId = club.id,
                clubNameAr = club.nameAr, clubNameEn = club.nameEn,
                leagueNameAr = l?.nameAr ?: "", leagueNameEn = l?.nameEn ?: "",
                country = club.country, clubReputation = club.reputation,
                weeklySalary = maxOf(1500L, club.reputation.toLong() * 350L),
                transferBudget = club.transferBudget, wageBudget = club.wageBudget,
                boardGoalAr = club.boardExpectationAr, boardGoalEn = club.boardExpectationEn,
                contractYears = 3, requiredLicense = CoachingLicense.NONE, isVacantApplication = true
            )
            commitState(GameActions.acceptJobOffer(state, offer))
            notify("Interview passed! Welcome to ${club.nameEn}")
        }
    }

    fun evaluateClubBid(
        playerId: String,
        offerFee: Long,
        swapPlayerId: String? = null,
        isLoan: Boolean = false
    ): GameActions.ClubBidOutcome {
        val state = _career.value
            ?: return GameActions.ClubBidOutcome.Rejected("لا توجد مسيرة نشطة", "No active career")
        return GameActions.evaluateClubBid(state, playerId, offerFee, swapPlayerId, isLoan)
    }

    fun getPlayerContractDemand(playerId: String): GameActions.PlayerContractDemand? {
        val state = _career.value ?: return null
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return null
        val player = state.players.firstOrNull { it.id == playerId } ?: return null
        return GameActions.computePlayerContractDemand(state, player, club)
    }

    fun signPlayer(
        playerId: String, fee: Long, wage: Long, years: Int,
        sellOn: Int = 0, buyBack: Long = 0L, swapId: String? = null,
        isLoan: Boolean = false, loanBack: Boolean = false
    ): Boolean {
        val state = _career.value ?: return false
        val (next, err) = GameActions.signPlayerTransfer(state, playerId, fee, wage, years, sellOn, buyBack, swapId, isLoan, loanBack)
        return if (err != null) {
            notify(err)
            false
        } else {
            commitState(next)
            SoundManager.playClick(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
            val playerName = next.players.firstOrNull { it.id == playerId }?.name ?: ""
            notify(
                if (_language.value == AppLanguage.ARABIC) "تم التعاقد رسمياً مع $playerName!"
                else "Signed $playerName!"
            )
            true
        }
    }

    fun sellPlayer(playerId: String) {
        val state = _career.value ?: return
        if (!state.transferWindowOpen) {
            notify(
                if (_language.value == AppLanguage.ARABIC) "الميركاتو مغلق حالياً! البيع والشراء متاح فقط في أغسطس (W1–W4) ويناير (W16–W19)."
                else "Transfer window is closed! Buying & selling are open in August (W1–W4) and January (W16–W19) only."
            )
            return
        }
        commitState(GameActions.sellPlayer(state, playerId))
        notify(if (_language.value == AppLanguage.ARABIC) "تم بيع اللاعب وإضافة المبلغ للميزانية!" else "Player sold!")
    }

    fun toggleShortlist(playerId: String) {
        val state = _career.value ?: return
        val list = if (playerId in state.shortlistPlayerIds) state.shortlistPlayerIds - playerId else state.shortlistPlayerIds + playerId
        commitState(state.copy(shortlistPlayerIds = list))
    }

    fun autoPickBestXi(prioritizeFitness: Boolean) {
        val state = _career.value ?: return
        commitState(GameActions.autoPickBestXi(state, prioritizeFitness))
        SoundManager.playClick(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
        notify(if (_language.value == AppLanguage.ARABIC) "تم اختيار أفضل 11 لاعب تلقائياً!" else "Auto-picked Best XI!")
    }

    fun renewPlayerContract(playerId: String, newWage: Long, years: Int) {
        val state = _career.value ?: return
        val (next, err) = GameActions.renewPlayerContract(state, playerId, newWage, years)
        if (err != null) notify(err) else {
            commitState(next)
            notify(if (_language.value == AppLanguage.ARABIC) "تم تجديد عقد اللاعب بنجاح!" else "Contract renewed!")
        }
    }

    fun respondToIncomingOffer(offerId: String, action: String) {
        val state = _career.value ?: return
        val (next, msg) = GameActions.respondToIncomingOffer(state, offerId, action)
        commitState(next)
        notify(msg)
    }

    fun answerPressConference(tone: String, rivalClubId: String?) {
        val state = _career.value ?: return
        commitState(GameActions.answerPressConference(state, tone, rivalClubId))
        notify(if (_language.value == AppLanguage.ARABIC) "تصريحك تصدّر الصحف!" else "Press conference headline published!")
    }

    fun upgradeFacility(type: String) {
        val state = _career.value ?: return
        val (next, err) = GameActions.upgradeFacility(state, type)
        if (err != null) notify(err) else {
            commitState(next)
            notify("Facility upgraded!")
        }
    }

    fun promoteYouth(playerId: String) {
        val state = _career.value ?: return
        commitState(GameActions.promoteYouthPlayer(state, playerId))
        notify("Promoted to First Team!")
    }

    fun setWeeklyTraining(focus: String, intensity: Int) {
        val state = _career.value ?: return
        commitState(GameActions.applyWeeklyTraining(state, focus, intensity))
        notify("Training completed for squad!")
    }

    fun updatePlayerRegimen(playerId: String, focus: TrainingFocus, diet: DietPlan) {
        val state = _career.value ?: return
        commitState(
            state.copy(players = state.players.map {
                if (it.id == playerId) it.copy(trainingFocus = focus, dietPlan = diet) else it
            })
        )
    }

    fun talkToPlayer(playerId: String, talkType: String) {
        val state = _career.value ?: return
        val (next, msg) = GameActions.talkToPlayer(state, playerId, talkType)
        commitState(next)
        notify(msg)
    }

    fun shiftBudget(transferToWage: Boolean, amount: Long) {
        val state = _career.value ?: return
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return
        val updated = if (transferToWage && club.transferBudget >= amount) {
            club.copy(transferBudget = club.transferBudget - amount, wageBudget = club.wageBudget + amount / 20)
        } else if (!transferToWage && club.wageBudget >= amount / 20) {
            club.copy(transferBudget = club.transferBudget + amount, wageBudget = club.wageBudget - amount / 20)
        } else return
        commitState(state.copy(clubs = state.clubs.map { if (it.id == club.id) updated else it }))
    }

    fun signSponsor(offer: SponsorOffer) {
        val state = _career.value ?: return
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return
        commitState(
            state.copy(clubs = state.clubs.map {
                if (it.id == club.id) it.copy(
                    sponsorName = offer.companyName,
                    sponsorIncomePerSeason = offer.incomePerSeason,
                    sponsorYearsLeft = offer.years,
                    cashBalance = it.cashBalance + offer.incomePerSeason / 2
                ) else it
            })
        )
        notify("Signed sponsor: ${offer.companyName}")
    }

    fun customizeClubIdentity(stadiumName: String, primaryHex: Long, secondaryHex: Long, pattern: KitPattern, ticketPrice: Int) {
        val state = _career.value ?: return
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return
        commitState(
            state.copy(clubs = state.clubs.map {
                if (it.id == club.id) it.copy(
                    stadiumName = stadiumName,
                    primaryColorHex = primaryHex,
                    secondaryColorHex = secondaryHex,
                    kitPattern = pattern,
                    ticketPrice = ticketPrice.coerceIn(5, 120)
                ) else it
            })
        )
    }

    fun buyClubPerk(perk: String) {
        val state = _career.value ?: return
        val club = state.clubs.firstOrNull { it.id == state.activeClubId } ?: return
        val cost = when (perk) {
            "JET" -> 2_500_000L
            "WINTER_GEAR" -> 120_000L
            "AD_BOARD" -> 250_000L
            "CHARITY" -> 100_000L
            else -> 150_000L
        }
        if (club.cashBalance < cost && perk != "CHARITY") {
            notify("Need ${CareerEngine.formatMoney(cost)}")
            return
        }
        when (perk) {
            "JET" -> commitState(state.copy(clubs = state.clubs.map { if (it.id == club.id) it.copy(privateJetOwned = true, cashBalance = it.cashBalance - cost) else it }))
            "WINTER_GEAR" -> commitState(state.copy(clubs = state.clubs.map { if (it.id == club.id) it.copy(winterGearPurchased = true, cashBalance = it.cashBalance - cost) else it }))
            "AD_BOARD" -> commitState(state.copy(clubs = state.clubs.map { if (it.id == club.id) it.copy(adBoardsCount = it.adBoardsCount + 2, cashBalance = it.cashBalance - cost) else it }))
            "CHARITY" -> commitState(
                state.copy(
                    manager = state.manager.copy(
                        reputation = (state.manager.reputation + 40).coerceAtMost(10000),
                        charityDonated = state.manager.charityDonated + 50_000L,
                        charityKidsHelped = state.manager.charityKidsHelped + 120
                    )
                )
            )
        }
        notify("Updated!")
    }

    fun respondToInboxAction(messageId: String, choice: String) {
        val state = _career.value ?: return
        val club = state.clubs.firstOrNull { it.id == state.activeClubId }
        val delta = if (choice == "DENY") 5 else -4
        commitState(
            state.copy(
                inbox = state.inbox.map { if (it.id == messageId) it.copy(isRead = true, actionType = "DONE") else it },
                clubs = state.clubs.map {
                    if (it.id == club?.id) it.copy(
                        boardSatisfaction = (it.boardSatisfaction + delta).coerceIn(0, 100),
                        fanHappiness = (it.fanHappiness + delta).coerceIn(0, 100)
                    ) else it
                }
            )
        )
    }

    fun runPreSeasonTour(region: String) {
        val state = _career.value ?: return
        commitState(GameActions.runPreSeasonTour(state, region))
        notify("Pre-season tour in $region boosted fitness & club funds!")
    }

    fun hireStaff(name: String, role: StaffRole, rating: Int, wage: Long) {
        val state = _career.value ?: return
        val member = StaffMember("st_${System.currentTimeMillis()}", name, role, rating, wage, state.manager.nationality)
        commitState(state.copy(staff = state.staff.filterNot { it.role == role } + member))
        notify(
            if (_language.value == AppLanguage.ARABIC) "تم تعيين $name بنجاح!"
            else "Hired $name!"
        )
    }

    fun fireStaff(role: StaffRole) {
        val state = _career.value ?: return
        val removed = state.staff.firstOrNull { it.role == role } ?: return
        commitState(state.copy(staff = state.staff.filterNot { it.role == role }))
        notify(
            if (_language.value == AppLanguage.ARABIC) "تم إنهاء عقد ${removed.name}"
            else "Released ${removed.name}"
        )
    }

    fun sendScout(continent: Continent, focus: String) {
        val state = _career.value ?: return
        val (updated, found) = GameActions.dispatchScout(state, continent, focus)
        commitState(updated)
        SoundManager.playClick(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
        val topName = found.firstOrNull()?.name
        notify(
            if (_language.value == AppLanguage.ARABIC) {
                if (topName != null) "🔎 كشاف ${continent.labelAr} رصد ${found.size} مواهب (أبرزهم $topName)" else "تم إرسال الكشاف!"
            } else {
                if (topName != null) "🔎 ${continent.labelEn} Scout found ${found.size} targets (Top: $topName)" else "Scout deployed!"
            }
        )
    }

    fun answerQuizCorrect() {
        val state = _career.value ?: return
        val club = state.clubs.firstOrNull { it.id == state.activeClubId }
        commitState(
            state.copy(
                quizScore = state.quizScore + 10,
                manager = state.manager.copy(reputation = (state.manager.reputation + 15).coerceAtMost(10000)),
                clubs = state.clubs.map {
                    if (it.id == club?.id) it.copy(transferBudget = it.transferBudget + 75_000L) else it
                }
            )
        )
    }

    fun submitPrediction(predId: String, pick: String) {
        val state = _career.value ?: return
        val rng = Random(predId.hashCode() + state.currentWeek)
        val actual = listOf("HOME", "DRAW", "AWAY").random(rng)
        val won = pick == actual
        commitState(
            state.copy(
                predictions = state.predictions.map {
                    if (it.id == predId) it.copy(predictedOutcome = pick, actualOutcome = actual, settled = true) else it
                },
                predictionPoints = state.predictionPoints + if (won) 25 else 0
            )
        )
        notify(if (won) "Correct prediction! +25 pts" else "Result was $actual")
    }

    fun toggleBallType(ball: MatchBallType) {
        val state = _career.value ?: return
        commitState(state.copy(activeBallType = ball))
    }

    fun retireManager() {
        val state = _career.value ?: return
        val hofEntry = HallOfFameEntry(
            id = "hof_user_${state.slotId}",
            nameAr = state.manager.name,
            nameEn = state.manager.name,
            nationality = state.manager.nationality,
            trophies = state.manager.stats.trophies,
            wins = state.manager.stats.wins,
            reputation = state.manager.reputation,
            isUser = true,
            era = "Legend"
        )
        commitState(
            state.copy(
                manager = state.manager.copy(isRetired = true),
                hallOfFame = (state.hallOfFame + hofEntry).sortedByDescending { it.trophies },
                retiredCelebrationShown = true
            )
        )
    }

    fun startSuccessorInSameWorld(newManagerName: String) {
        val state = _career.value ?: return
        val weakCandidates = state.clubs.map { it.id }
        val newMgr = ManagerProfile(
            id = "mgr_next_${System.currentTimeMillis()}",
            name = newManagerName.ifBlank { "New Coach" },
            nationality = state.manager.nationality
        )
        commitState(
            state.copy(
                manager = newMgr,
                activeClubId = "",
                hasSelectedStarterClub = false,
                starterCandidateClubIds = weakCandidates,
                retiredCelebrationShown = false,
                isSacked = false
            )
        )
    }

    fun requestBoardAction(actionType: String) {
        val state = _career.value ?: return
        val (updated, msg) = GameActions.requestBoardAction(state, actionType)
        commitState(updated)
        SoundManager.playClick(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
        notify(msg)
    }

    fun giveTeamDressingSpeech(speechType: String) {
        val state = _career.value ?: return
        val (updated, msg) = GameActions.giveTeamDressingSpeech(state, speechType)
        commitState(updated)
        SoundManager.playClick(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
        notify(msg)
    }

    fun runClosedTrainingCamp() {
        val state = _career.value ?: return
        val (updated, msg) = GameActions.runClosedTrainingCamp(state)
        commitState(updated)
        SoundManager.playClick(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
        notify(msg)
    }

    fun runSecretTraining() {
        val state = _career.value ?: return
        val (updated, msg) = GameActions.runSecretTraining(state)
        commitState(updated)
        SoundManager.playClick(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
        notify(msg)
    }

    fun runPhysioRecovery() {
        val state = _career.value ?: return
        val (updated, msg) = GameActions.runPhysioRecovery(state)
        commitState(updated)
        SoundManager.playClick(if (_soundEnabled.value) ownerSettings.value.soundVolume else 0f)
        notify(msg)
    }
}
