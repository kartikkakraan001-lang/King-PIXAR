package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.i18n.LocalAppStrings
import com.example.ui.AppViewModel
import com.example.ui.HistorySubTab
import com.example.ui.MainTab
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HistoryAndNotificationsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NumberSelectionScreen
import com.example.ui.screens.PaymentScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.goldTextFieldColors
import com.example.ui.theme.CardHighlight
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.IvoryText
import com.example.ui.theme.KingPixargameTheme
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val viewModel: AppViewModel = viewModel()
            val language by viewModel.language.collectAsStateWithLifecycle()

            KingPixargameTheme(language = language) {
                KingPixargameApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun KingPixargameApp(viewModel: AppViewModel) {
    val s = LocalAppStrings.current
    val snackbarHostState = remember { SnackbarHostState() }

    val sessionUserId by viewModel.sessionUserId.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val adminMode by viewModel.adminMode.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val historySubTab by viewModel.historySubTab.collectAsStateWithLifecycle()
    val selectedGameId by viewModel.selectedGameId.collectAsStateWithLifecycle()
    val adminTab by viewModel.adminTab.collectAsStateWithLifecycle()
    val adminGameId by viewModel.adminGameId.collectAsStateWithLifecycle()

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val games by viewModel.games.collectAsStateWithLifecycle()
    val selectedGameNumbers by viewModel.selectedGameNumbers.collectAsStateWithLifecycle()
    val adminGameNumbers by viewModel.adminGameNumbers.collectAsStateWithLifecycle()
    val userPlays by viewModel.userPlays.collectAsStateWithLifecycle()
    val userTransactions by viewModel.userTransactions.collectAsStateWithLifecycle()
    val userNotifications by viewModel.userNotifications.collectAsStateWithLifecycle()

    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val allPlays by viewModel.allPlays.collectAsStateWithLifecycle()

    var showQuickAdminPinDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        containerColor = ObsidianBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ElevatedCard,
                    contentColor = ChampagneGold,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                // 1. Not logged in -> Auth Screen
                sessionUserId == null -> {
                    AuthScreen(
                        onLanguageSelected = viewModel::setLanguage,
                        onLoginUser = { mobile, name, onError ->
                            viewModel.loginUser(mobile, name) { result ->
                                result.onFailure { err ->
                                    val msg = when (err.message) {
                                        "INVALID_MOBILE" -> s.invalidMobileError
                                        "BLOCKED" -> s.accountBlockedError
                                        else -> s.invalidMobileError
                                    }
                                    onError(msg)
                                }
                            }
                        },
                        onLoginAdmin = { pin, onError ->
                            viewModel.loginAdmin(pin, enterAdminDashboard = true) { result ->
                                result.onFailure { onError(s.invalidPinError) }
                            }
                        }
                    )
                }

                // 2. Loading active user record from Room
                currentUser == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = RoyalGold)
                    }
                }

                // 3. Admin Dashboard Mode
                adminMode -> {
                    AdminDashboardScreen(
                        activeTab = adminTab,
                        settings = settings,
                        users = allUsers,
                        games = games,
                        selectedAdminGameId = adminGameId,
                        adminGameNumbers = adminGameNumbers,
                        transactions = allTransactions,
                        totalPlaysCount = allPlays.size,
                        onLanguageSelected = viewModel::setLanguage,
                        onSelectTab = viewModel::setAdminTab,
                        onSelectAdminGame = viewModel::setAdminGameId,
                        onUploadQr = { uri ->
                            viewModel.uploadCustomQr(uri, s.qrUpdatedMsg, s.qrErrorMsg)
                        },
                        onResetQr = { viewModel.resetCustomQr(s.qrRemovedMsg) },
                        onSavePaymentSettings = { upi, en, hi ->
                            viewModel.savePaymentSettings(upi, en, hi, s.settingsSavedMsg)
                        },
                        onAdjustBalance = { uid, delta, reason ->
                            viewModel.adjustUserBalance(uid, delta, reason, s.balanceAdjustedMsg)
                        },
                        onToggleBlocked = viewModel::setUserBlocked,
                        onUpdateGame = { game -> viewModel.updateGame(game, s.gameUpdatedMsg) },
                        onUpdateNumber = { num -> viewModel.updateNumber(num, s.numberUpdatedMsg) },
                        onApproveTxn = { id -> viewModel.approveTxn(id, s.txnApprovedMsg) },
                        onRejectTxn = { id -> viewModel.rejectTxn(id, s.txnRejectedMsg) },
                        onSaveGeneralSettings = { maint, bonus, minP, maxP ->
                            viewModel.saveGeneralSettings(maint, bonus, minP, maxP, s.settingsSavedMsg)
                        },
                        onUpdatePin = { pin -> viewModel.updateAdminPin(pin, s.pinUpdatedMsg) },
                        onSendBroadcast = { tEn, tHi, mEn, mHi ->
                            viewModel.sendBroadcast(tEn, tHi, mEn, mHi, s.broadcastSentMsg)
                        },
                        onExitAdmin = { viewModel.setAdminMode(false) }
                    )
                }

                // 4. Separate Number Selection Page (1 to 100) for Selected Game Box
                selectedGameId != null -> {
                    val activeGame = games.firstOrNull { it.id == selectedGameId }
                    val user = currentUser!!
                    if (activeGame != null) {
                        NumberSelectionScreen(
                            game = activeGame,
                            numbers = selectedGameNumbers,
                            user = user,
                            minPlayPoints = settings.minPlayPoints,
                            maxPlayPoints = settings.maxPlayPoints,
                            maintenanceMode = settings.maintenanceMode,
                            onBack = viewModel::closeGame,
                            onOpenWallet = {
                                viewModel.selectTab(MainTab.WALLET)
                            },
                            onShowMessage = viewModel::emitMessage,
                            onConfirmSelection = { chosen, vpPerNum ->
                                viewModel.submitNumberSelection(activeGame, chosen, vpPerNum) { result ->
                                    result.onSuccess {
                                        viewModel.emitMessage(s.selectionSuccessMsg)
                                    }.onFailure { err ->
                                        val msg = when (err.message) {
                                            "MAINTENANCE" -> s.maintenanceBanner
                                            "GAME_CLOSED" -> s.gameClosedMsg
                                            "LOW_BALANCE" -> s.insufficientBalanceMsg
                                            "LIMIT" -> s.playLimitMsg
                                            else -> s.selectAtLeastOneMsg
                                        }
                                        viewModel.emitMessage(msg)
                                    }
                                }
                            }
                        )
                    } else {
                        viewModel.closeGame()
                    }
                }

                // 5. Main App Shell (Home, Wallet/Points, History/Notifications, Profile)
                else -> {
                    val user = currentUser!!
                    val unreadCount = userNotifications.count { !it.isRead }

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = ObsidianBlack,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            NavigationBar(
                                containerColor = CharcoalSurface,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                val navItems = listOf(
                                    Triple(MainTab.HOME, Icons.Filled.Home to Icons.Outlined.Home, s.navHome),
                                    Triple(MainTab.WALLET, Icons.Filled.AccountBalanceWallet to Icons.Outlined.AccountBalanceWallet, s.navWallet),
                                    Triple(MainTab.HISTORY, Icons.Filled.History to Icons.Outlined.History, s.navHistory),
                                    Triple(MainTab.PROFILE, Icons.Filled.Person to Icons.Outlined.Person, s.navProfile)
                                )
                                navItems.forEach { (tab, icons, label) ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) icons.first else icons.second,
                                                contentDescription = label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ObsidianBlack,
                                            selectedTextColor = ChampagneGold,
                                            indicatorColor = RoyalGold,
                                            unselectedIconColor = MutedSand,
                                            unselectedTextColor = MutedSand
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    ) { mainPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(mainPadding)
                        ) {
                            when (currentTab) {
                                MainTab.HOME -> HomeScreen(
                                    user = user,
                                    games = games,
                                    unreadCount = unreadCount,
                                    maintenanceMode = settings.maintenanceMode,
                                    onLanguageSelected = viewModel::setLanguage,
                                    onGameClicked = { game -> viewModel.openGame(game.id) },
                                    onWalletClicked = { viewModel.selectTab(MainTab.WALLET) },
                                    onHistoryClicked = {
                                        viewModel.setHistorySubTab(HistorySubTab.PLAYS)
                                        viewModel.selectTab(MainTab.HISTORY)
                                    },
                                    onNotificationsClicked = viewModel::openNotifications,
                                    onAdminClicked = {
                                        if (user.isAdmin) viewModel.setAdminMode(true)
                                        else showQuickAdminPinDialog = true
                                    }
                                )
                                MainTab.WALLET -> PaymentScreen(
                                    user = user,
                                    settings = settings,
                                    transactions = userTransactions,
                                    isAdminSession = user.isAdmin,
                                    onUploadQr = { uri ->
                                        viewModel.uploadCustomQr(uri, s.qrUpdatedMsg, s.qrErrorMsg)
                                    },
                                    onResetQr = { viewModel.resetCustomQr(s.qrRemovedMsg) },
                                    onSubmitRequest = { amount, refId, note ->
                                        viewModel.submitTopUpRequest(amount, refId, note, s.requestSubmittedMsg)
                                    }
                                )
                                MainTab.HISTORY -> HistoryAndNotificationsScreen(
                                    selectedSubTab = historySubTab,
                                    plays = userPlays,
                                    notifications = userNotifications,
                                    onSubTabSelected = viewModel::setHistorySubTab,
                                    onMarkAllRead = viewModel::markAllNotificationsRead
                                )
                                MainTab.PROFILE -> ProfileScreen(
                                    user = user,
                                    totalPlays = userPlays.size,
                                    totalRequests = userTransactions.size,
                                    unreadAlerts = unreadCount,
                                    onLanguageSelected = viewModel::setLanguage,
                                    onUpdateName = { name ->
                                        viewModel.updateProfileName(name, s.nameUpdatedMsg)
                                    },
                                    onOpenWallet = { viewModel.selectTab(MainTab.WALLET) },
                                    onOpenHistory = {
                                        viewModel.setHistorySubTab(HistorySubTab.PLAYS)
                                        viewModel.selectTab(MainTab.HISTORY)
                                    },
                                    onOpenNotifications = viewModel::openNotifications,
                                    onOpenAdminWithPin = { pin, onDone ->
                                        viewModel.verifyPin(pin) { ok ->
                                            if (ok) viewModel.setAdminMode(true)
                                            onDone(ok)
                                        }
                                    },
                                    onLogout = viewModel::logout
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuickAdminPinDialog) {
        var pin by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showQuickAdminPinDialog = false },
            containerColor = CharcoalSurface,
            title = { Text(s.adminTitle, color = ChampagneGold) },
            text = {
                Column {
                    Text(s.adminUnlockPrompt, style = MaterialTheme.typography.bodySmall, color = MutedSand)
                    OutlinedTextField(
                        value = pin,
                        onValueChange = {
                            pin = it.filter { c -> c.isDigit() }.take(6)
                            pinError = null
                        },
                        label = { Text(s.adminPinLabel) },
                        placeholder = { Text(s.demoAdminHint) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        colors = goldTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                    if (pinError != null) {
                        Text(pinError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = CrimsonAlert, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.verifyPin(pin) { ok ->
                        if (ok) {
                            showQuickAdminPinDialog = false
                            viewModel.setAdminMode(true)
                        } else {
                            pinError = s.invalidPinError
                        }
                    }
                }) { Text(s.confirm, color = ChampagneGold, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showQuickAdminPinDialog = false }) {
                    Text(s.cancel, color = MutedSand)
                }
            }
        )
    }
}
