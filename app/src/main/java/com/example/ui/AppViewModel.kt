package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppSettingsEntity
import com.example.data.GameNumberEntity
import com.example.data.GamePlayEntity
import com.example.data.GameRepository
import com.example.data.GameSectionEntity
import com.example.data.ImageUtils
import com.example.data.NotificationEntity
import com.example.data.TransactionEntity
import com.example.data.UserEntity
import com.example.i18n.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MainTab {
    HOME, WALLET, HISTORY, PROFILE
}

enum class HistorySubTab {
    PLAYS, NOTIFICATIONS
}

enum class AdminTab {
    OVERVIEW, USERS, GAMES, NUMBERS, TRANSACTIONS, SETTINGS
}

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("king_pixargame_prefs", Context.MODE_PRIVATE)
    private val repository = GameRepository(AppDatabase.getInstance(application))

    private val _sessionUserId = MutableStateFlow<Long?>(
        prefs.getLong(KEY_USER_ID, -1L).takeIf { it > 0L }
    )
    val sessionUserId: StateFlow<Long?> = _sessionUserId.asStateFlow()

    private val _adminMode = MutableStateFlow(prefs.getBoolean(KEY_ADMIN_MODE, false))
    val adminMode: StateFlow<Boolean> = _adminMode.asStateFlow()

    private val _language = MutableStateFlow(
        AppLanguage.fromCode(prefs.getString(KEY_LANG, AppLanguage.EN.code))
    )
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _currentTab = MutableStateFlow(MainTab.HOME)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _historySubTab = MutableStateFlow(HistorySubTab.PLAYS)
    val historySubTab: StateFlow<HistorySubTab> = _historySubTab.asStateFlow()

    private val _selectedGameId = MutableStateFlow<String?>(null)
    val selectedGameId: StateFlow<String?> = _selectedGameId.asStateFlow()

    private val _adminGameId = MutableStateFlow("faridabad")
    val adminGameId: StateFlow<String> = _adminGameId.asStateFlow()

    private val _adminTab = MutableStateFlow(AdminTab.OVERVIEW)
    val adminTab: StateFlow<AdminTab> = _adminTab.asStateFlow()

    private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvent = _toastEvent.asSharedFlow()

    val settings: StateFlow<AppSettingsEntity> = repository.settings
        .combine(_language) { dbSettings, localLang ->
            dbSettings?.copy(languageCode = localLang.code)
                ?: AppSettingsEntity(languageCode = localLang.code)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsEntity())

    val currentUser: StateFlow<UserEntity?> = _sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(null) else repository.observeUser(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val games: StateFlow<List<GameSectionEntity>> = repository.games
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedGameNumbers: StateFlow<List<GameNumberEntity>> = _selectedGameId.flatMapLatest { gid ->
        if (gid == null) flowOf(emptyList()) else repository.observeNumbers(gid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminGameNumbers: StateFlow<List<GameNumberEntity>> = _adminGameId.flatMapLatest { gid ->
        repository.observeNumbers(gid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userPlays: StateFlow<List<GamePlayEntity>> = _sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.observePlaysForUser(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userTransactions: StateFlow<List<TransactionEntity>> = _sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.observeTransactionsForUser(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userNotifications: StateFlow<List<NotificationEntity>> = _sessionUserId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.observeNotificationsForUser(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Admin global streams
    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPlays: StateFlow<List<GamePlayEntity>> = repository.allPlays
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
        prefs.edit().putString(KEY_LANG, lang.code).apply()
        viewModelScope.launch {
            repository.updateSettings { it.copy(languageCode = lang.code) }
        }
    }

    fun toggleLanguage() {
        val next = if (_language.value == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN
        setLanguage(next)
    }

    fun selectTab(tab: MainTab) {
        _selectedGameId.value = null
        _currentTab.value = tab
    }

    fun openNotifications() {
        _selectedGameId.value = null
        _historySubTab.value = HistorySubTab.NOTIFICATIONS
        _currentTab.value = MainTab.HISTORY
    }

    fun setHistorySubTab(subTab: HistorySubTab) {
        _historySubTab.value = subTab
    }

    fun openGame(gameId: String) {
        _selectedGameId.value = gameId
    }

    fun closeGame() {
        _selectedGameId.value = null
    }

    fun setAdminMode(enabled: Boolean) {
        _adminMode.value = enabled
        prefs.edit().putBoolean(KEY_ADMIN_MODE, enabled).apply()
        if (!enabled) {
            _selectedGameId.value = null
        }
    }

    fun setAdminTab(tab: AdminTab) {
        _adminTab.value = tab
    }

    fun setAdminGameId(gameId: String) {
        _adminGameId.value = gameId
    }

    fun emitMessage(message: String) {
        _toastEvent.tryEmit(message)
    }

    fun loginUser(
        mobile: String,
        displayName: String,
        onResult: (Result<UserEntity>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.loginOrRegisterUser(mobile, displayName)
            result.onSuccess { user ->
                _sessionUserId.value = user.id
                _adminMode.value = false
                _currentTab.value = MainTab.HOME
                prefs.edit()
                    .putLong(KEY_USER_ID, user.id)
                    .putBoolean(KEY_ADMIN_MODE, false)
                    .apply()
            }
            onResult(result)
        }
    }

    fun loginAdmin(
        pin: String,
        enterAdminDashboard: Boolean = true,
        onResult: (Result<UserEntity>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.verifyAdminAndGetUser(pin)
            result.onSuccess { admin ->
                if (_sessionUserId.value == null) {
                    _sessionUserId.value = admin.id
                    prefs.edit().putLong(KEY_USER_ID, admin.id).apply()
                }
                if (enterAdminDashboard) {
                    _adminMode.value = true
                    _adminTab.value = AdminTab.OVERVIEW
                    prefs.edit().putBoolean(KEY_ADMIN_MODE, true).apply()
                }
            }
            onResult(result)
        }
    }

    fun verifyPin(pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = repository.verifyAdminAndGetUser(pin)
            onResult(result.isSuccess)
        }
    }

    fun logout() {
        _sessionUserId.value = null
        _adminMode.value = false
        _selectedGameId.value = null
        _currentTab.value = MainTab.HOME
        prefs.edit()
            .remove(KEY_USER_ID)
            .putBoolean(KEY_ADMIN_MODE, false)
            .apply()
    }

    fun updateProfileName(name: String, successMsg: String) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.updateUserName(uid, name)
            emitMessage(successMsg)
        }
    }

    fun submitNumberSelection(
        game: GameSectionEntity,
        selectedNumbers: List<Int>,
        pointsPerNumber: Int,
        onResult: (Result<Unit>) -> Unit
    ) {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            val result = repository.submitNumberPlays(uid, game, selectedNumbers, pointsPerNumber)
            onResult(result)
        }
    }

    fun submitTopUpRequest(
        amountInr: Int,
        referenceId: String,
        note: String,
        successMsg: String
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.submitTopUpRequest(user, amountInr, referenceId, note)
            emitMessage(successMsg)
        }
    }

    fun uploadCustomQr(uri: Uri, successMsg: String, errorMsg: String) {
        viewModelScope.launch {
            val encoded = withContext(Dispatchers.IO) {
                ImageUtils.encodeUriToBase64(getApplication(), uri, maxDim = 512)
            }
            if (encoded == null) {
                emitMessage(errorMsg)
            } else {
                repository.updateSettings { it.copy(qrCodeBase64 = encoded) }
                emitMessage(successMsg)
            }
        }
    }

    fun resetCustomQr(successMsg: String) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(qrCodeBase64 = null) }
            emitMessage(successMsg)
        }
    }

    fun savePaymentSettings(
        upiLabel: String,
        instructionsEn: String,
        instructionsHi: String,
        successMsg: String
    ) {
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    upiLabel = upiLabel.trim(),
                    paymentInstructionsEn = instructionsEn.trim(),
                    paymentInstructionsHi = instructionsHi.trim()
                )
            }
            emitMessage(successMsg)
        }
    }

    fun saveGeneralSettings(
        maintenanceMode: Boolean,
        welcomeBonus: Int,
        minPlay: Int,
        maxPlay: Int,
        successMsg: String
    ) {
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    maintenanceMode = maintenanceMode,
                    welcomeBonusPoints = welcomeBonus.coerceAtLeast(0),
                    minPlayPoints = minPlay.coerceAtLeast(1),
                    maxPlayPoints = maxPlay.coerceAtLeast(minPlay.coerceAtLeast(1))
                )
            }
            emitMessage(successMsg)
        }
    }

    fun updateAdminPin(newPin: String, successMsg: String) {
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(adminPinHash = ImageUtils.sha256(newPin.trim()))
            }
            emitMessage(successMsg)
        }
    }

    fun adjustUserBalance(userId: Long, delta: Int, reason: String, successMsg: String) {
        viewModelScope.launch {
            repository.adjustUserPoints(userId, delta, reason)
            emitMessage(successMsg)
        }
    }

    fun setUserBlocked(userId: Long, blocked: Boolean) {
        viewModelScope.launch {
            repository.toggleUserBlocked(userId, blocked)
        }
    }

    fun updateGame(game: GameSectionEntity, successMsg: String) {
        viewModelScope.launch {
            repository.updateGame(game)
            emitMessage(successMsg)
        }
    }

    fun updateNumber(number: GameNumberEntity, successMsg: String) {
        viewModelScope.launch {
            repository.updateNumber(number)
            emitMessage(successMsg)
        }
    }

    fun approveTxn(txnId: Long, successMsg: String) {
        viewModelScope.launch {
            repository.approveTransaction(txnId)
            emitMessage(successMsg)
        }
    }

    fun rejectTxn(txnId: Long, successMsg: String) {
        viewModelScope.launch {
            repository.rejectTransaction(txnId)
            emitMessage(successMsg)
        }
    }

    fun markAllNotificationsRead() {
        val uid = _sessionUserId.value ?: return
        viewModelScope.launch {
            repository.markAllNotificationsRead(uid)
        }
    }

    fun sendBroadcast(
        titleEn: String,
        titleHi: String,
        messageEn: String,
        messageHi: String,
        successMsg: String
    ) {
        viewModelScope.launch {
            repository.sendBroadcastNotification(titleEn, titleHi, messageEn, messageHi)
            emitMessage(successMsg)
        }
    }

    companion object {
        private const val KEY_USER_ID = "session_user_id"
        private const val KEY_ADMIN_MODE = "admin_mode"
        private const val KEY_LANG = "app_language"
    }
}
