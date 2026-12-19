package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppSettingsEntity
import com.example.data.GameNumberEntity
import com.example.data.GameSectionEntity
import com.example.data.TransactionEntity
import com.example.data.UserEntity
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.AdminTab
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LanguageToggleSwitch
import com.example.ui.components.QrCodeDisplay
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatPoints
import com.example.ui.theme.AmberPending
import com.example.ui.theme.AmberSurface
import com.example.ui.theme.CardHighlight
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonSurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold

@Composable
fun AdminDashboardScreen(
    activeTab: AdminTab,
    settings: AppSettingsEntity,
    users: List<UserEntity>,
    games: List<GameSectionEntity>,
    selectedAdminGameId: String,
    adminGameNumbers: List<GameNumberEntity>,
    transactions: List<TransactionEntity>,
    totalPlaysCount: Int,
    onLanguageSelected: (AppLanguage) -> Unit,
    onSelectTab: (AdminTab) -> Unit,
    onSelectAdminGame: (String) -> Unit,
    onUploadQr: (Uri) -> Unit,
    onResetQr: () -> Unit,
    onSavePaymentSettings: (upiLabel: String, instEn: String, instHi: String) -> Unit,
    onAdjustBalance: (userId: Long, delta: Int, reason: String) -> Unit,
    onToggleBlocked: (userId: Long, blocked: Boolean) -> Unit,
    onUpdateGame: (GameSectionEntity) -> Unit,
    onUpdateNumber: (GameNumberEntity) -> Unit,
    onApproveTxn: (Long) -> Unit,
    onRejectTxn: (Long) -> Unit,
    onSaveGeneralSettings: (maintenance: Boolean, bonus: Int, minPlay: Int, maxPlay: Int) -> Unit,
    onUpdatePin: (String) -> Unit,
    onSendBroadcast: (titleEn: String, titleHi: String, msgEn: String, msgHi: String) -> Unit,
    onExitAdmin: () -> Unit
) {
    val s = LocalAppStrings.current
    BackHandler(onBack = onExitAdmin)

    val qrPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onUploadQr(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Admin Header
        Surface(
            color = CharcoalSurface,
            border = BorderStroke(1.dp, GoldBorderSubtle)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onExitAdmin,
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = s.backToApp,
                            tint = ChampagneGold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.adminTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = s.adminSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSand,
                            maxLines = 1
                        )
                    }
                    LanguageToggleSwitch(
                        onLanguageSelected = onLanguageSelected,
                        compact = true,
                        testTag = "admin_language_toggle"
                    )
                }

                // Scrollable Admin Tab Strip
                val tabs = listOf(
                    Triple(AdminTab.OVERVIEW, Icons.Filled.Dashboard, s.adminTabOverview),
                    Triple(AdminTab.USERS, Icons.Filled.People, s.adminTabUsers),
                    Triple(AdminTab.GAMES, Icons.Filled.Casino, s.adminTabGames),
                    Triple(AdminTab.NUMBERS, Icons.Filled.GridOn, s.adminTabNumbers),
                    Triple(AdminTab.TRANSACTIONS, Icons.Filled.ReceiptLong, s.adminTabTxns),
                    Triple(AdminTab.SETTINGS, Icons.Filled.Settings, s.adminTabSettings)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEach { (tab, icon, label) ->
                        AdminTabChip(
                            icon = icon,
                            label = label,
                            selected = activeTab == tab,
                            onClick = { onSelectTab(tab) },
                            testTag = "admin_tab_${tab.name.lowercase()}"
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                AdminTab.OVERVIEW -> AdminOverviewAndQrTab(
                    settings = settings,
                    usersCount = users.size,
                    openGamesCount = games.count { it.isOpen && it.isEnabled },
                    pendingTxnsCount = transactions.count { it.status == "PENDING" },
                    totalPlaysCount = totalPlaysCount,
                    onPickQr = {
                        qrPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onResetQr = onResetQr,
                    onSavePaymentSettings = onSavePaymentSettings
                )
                AdminTab.USERS -> AdminUsersTab(
                    users = users,
                    onAdjustBalance = onAdjustBalance,
                    onToggleBlocked = onToggleBlocked
                )
                AdminTab.GAMES -> AdminGamesTab(
                    games = games,
                    onUpdateGame = onUpdateGame
                )
                AdminTab.NUMBERS -> AdminNumbersTab(
                    games = games,
                    selectedGameId = selectedAdminGameId,
                    numbers = adminGameNumbers,
                    onSelectGame = onSelectAdminGame,
                    onUpdateNumber = onUpdateNumber
                )
                AdminTab.TRANSACTIONS -> AdminTransactionsTab(
                    transactions = transactions,
                    onApprove = onApproveTxn,
                    onReject = onRejectTxn
                )
                AdminTab.SETTINGS -> AdminSettingsTab(
                    settings = settings,
                    onLanguageSelected = onLanguageSelected,
                    onSaveGeneralSettings = onSaveGeneralSettings,
                    onUpdatePin = onUpdatePin,
                    onSendBroadcast = onSendBroadcast
                )
            }
        }
    }
}

@Composable
private fun AdminTabChip(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) RoyalGold else ElevatedCard,
        border = BorderStroke(1.dp, if (selected) ChampagneGold else GoldBorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) ObsidianBlack else ChampagneGold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) ObsidianBlack else IvoryText,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AdminOverviewAndQrTab(
    settings: AppSettingsEntity,
    usersCount: Int,
    openGamesCount: Int,
    pendingTxnsCount: Int,
    totalPlaysCount: Int,
    onPickQr: () -> Unit,
    onResetQr: () -> Unit,
    onSavePaymentSettings: (String, String, String) -> Unit
) {
    val s = LocalAppStrings.current
    var upiLabel by remember(settings.upiLabel) { mutableStateOf(settings.upiLabel) }
    var instEn by remember(settings.paymentInstructionsEn) { mutableStateOf(settings.paymentInstructionsEn) }
    var instHi by remember(settings.paymentInstructionsHi) { mutableStateOf(settings.paymentInstructionsHi) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // KPI Stat Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminStatCard(s.statUsers, usersCount.toString(), Icons.Filled.People, Modifier.weight(1f))
                AdminStatCard(s.statOpenGames, "$openGamesCount/5", Icons.Filled.Casino, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminStatCard(s.statPendingTxns, pendingTxnsCount.toString(), Icons.Filled.ReceiptLong, Modifier.weight(1f))
                AdminStatCard(s.statTotalPlays, totalPlaysCount.toString(), Icons.Filled.GridOn, Modifier.weight(1f))
            }
        }

        // Custom QR Upload & Replace Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.2.dp, GoldBorderStrong)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.QrCode2, contentDescription = null, tint = ChampagneGold)
                            Text(s.manageQrHeading, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        }
                        StatusBadge(
                            label = if (!settings.qrCodeBase64.isNullOrBlank()) s.customQrBadge else s.defaultQrBadge,
                            color = if (!settings.qrCodeBase64.isNullOrBlank()) EmeraldActive else ChampagneGold,
                            backgroundColor = if (!settings.qrCodeBase64.isNullOrBlank()) EmeraldSurface else ElevatedCard
                        )
                    }

                    QrCodeDisplay(qrBase64 = settings.qrCodeBase64, size = 210.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GoldPrimaryButton(
                            text = if (settings.qrCodeBase64.isNullOrBlank()) s.uploadQrButton else s.replaceQrButton,
                            icon = Icons.Filled.UploadFile,
                            onClick = onPickQr,
                            modifier = Modifier.weight(1f),
                            testTag = "admin_upload_qr_button"
                        )
                        if (!settings.qrCodeBase64.isNullOrBlank()) {
                            GoldOutlinedButton(
                                text = s.removeQrCta,
                                icon = Icons.Filled.Refresh,
                                onClick = onResetQr,
                                modifier = Modifier.weight(0.8f),
                                testTag = "admin_reset_qr_button"
                            )
                        }
                    }
                }
            }
        }

        // Editable UPI Label & Bilingual Payment Instructions
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, GoldBorderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(s.editUpiAndInstructions, style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                    OutlinedTextField(
                        value = upiLabel,
                        onValueChange = { upiLabel = it },
                        label = { Text(s.upiLabelTitle) },
                        singleLine = true,
                        colors = goldTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = instEn,
                        onValueChange = { instEn = it },
                        label = { Text(s.instructionsEnLabel) },
                        minLines = 3,
                        colors = goldTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = instHi,
                        onValueChange = { instHi = it },
                        label = { Text(s.instructionsHiLabel) },
                        minLines = 3,
                        colors = goldTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    GoldPrimaryButton(
                        text = s.save,
                        icon = Icons.Filled.CheckCircle,
                        onClick = { onSavePaymentSettings(upiLabel, instEn, instHi) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "admin_save_payment_settings"
                    )
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun AdminStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = ElevatedCard,
        border = BorderStroke(1.dp, GoldBorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(26.dp))
            Column {
                Text(value, style = MaterialTheme.typography.titleLarge, color = IvoryText, fontWeight = FontWeight.Bold)
                Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSand)
            }
        }
    }
}

@Composable
private fun AdminUsersTab(
    users: List<UserEntity>,
    onAdjustBalance: (Long, Int, String) -> Unit,
    onToggleBlocked: (Long, Boolean) -> Unit
) {
    val s = LocalAppStrings.current
    var query by remember { mutableStateOf("") }
    var editingUser by remember { mutableStateOf<UserEntity?>(null) }

    val filtered = remember(users, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) users else users.filter {
            it.name.lowercase().contains(q) || it.mobile.contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(s.searchUsersHint) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ChampagneGold) },
            singleLine = true,
            colors = goldTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(filtered, key = { it.id }) { user ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = CharcoalSurface,
                    border = BorderStroke(1.dp, if (user.isBlocked) CrimsonAlert.copy(alpha = 0.6f) else GoldBorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(user.name, style = MaterialTheme.typography.titleMedium, color = IvoryText, fontWeight = FontWeight.Bold)
                                    if (user.isBlocked) {
                                        StatusBadge(s.blocked, CrimsonAlert, CrimsonSurface)
                                    } else if (user.isAdmin) {
                                        StatusBadge(s.navAdmin, ObsidianBlack, RoyalGold)
                                    }
                                }
                                Text("+91 ${user.mobile}", style = MaterialTheme.typography.bodySmall, color = MutedSand)
                            }
                            Text(
                                text = "${formatPoints(user.pointsBalance)} ${s.vpShort}",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GoldPrimaryButton(
                                text = s.adjustPoints,
                                icon = Icons.Filled.AccountBalanceWallet,
                                onClick = { editingUser = user },
                                modifier = Modifier.weight(1f)
                            )
                            if (!user.isAdmin) {
                                GoldOutlinedButton(
                                    text = if (user.isBlocked) s.unblockUser else s.blockUser,
                                    icon = Icons.Filled.Block,
                                    onClick = { onToggleBlocked(user.id, !user.isBlocked) },
                                    modifier = Modifier.weight(0.9f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editingUser?.let { target ->
        var isAdding by remember { mutableStateOf(true) }
        var amountText by remember { mutableStateOf("500") }
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { editingUser = null },
            containerColor = CharcoalSurface,
            title = { Text("${target.name} • ${s.adjustPoints}", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = isAdding,
                            onClick = { isAdding = true },
                            label = { Text(s.addPointsOption) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldActive,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                        FilterChip(
                            selected = !isAdding,
                            onClick = { isAdding = false },
                            label = { Text(s.deductPointsOption) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonAlert,
                                selectedLabelColor = IvoryText
                            )
                        )
                    }
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                        label = { Text(s.pointsAmountLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = goldTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text(s.reasonLabel) },
                        singleLine = true,
                        colors = goldTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amt = amountText.toIntOrNull() ?: 0
                    if (amt > 0) {
                        val delta = if (isAdding) amt else -amt
                        onAdjustBalance(target.id, delta, reason)
                    }
                    editingUser = null
                }) { Text(s.confirm, color = ChampagneGold, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { editingUser = null }) { Text(s.cancel, color = MutedSand) }
            }
        )
    }
}

@Composable
private fun AdminGamesTab(
    games: List<GameSectionEntity>,
    onUpdateGame: (GameSectionEntity) -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    var editingGame by remember { mutableStateOf<GameSectionEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(games, key = { it.id }) { game ->
            val accent = Color(game.primaryHex)
            val title = if (lang == AppLanguage.HI) game.nameHi else game.nameEn
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.85f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(game.resultNumber, style = MaterialTheme.typography.titleMedium, color = ChampagneGold, fontWeight = FontWeight.Bold)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = IvoryText, fontWeight = FontWeight.Bold)
                        Text(game.timingLabel, style = MaterialTheme.typography.bodySmall, color = MutedSand)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusBadge(
                                label = if (game.isOpen) s.open else s.closed,
                                color = if (game.isOpen) EmeraldActive else CrimsonAlert,
                                backgroundColor = if (game.isOpen) EmeraldSurface else CrimsonSurface
                            )
                            if (!game.isEnabled) {
                                StatusBadge(s.inactive, AmberPending, AmberSurface)
                            }
                        }
                    }
                    IconButton(onClick = { editingGame = game }) {
                        Icon(Icons.Filled.Edit, contentDescription = s.edit, tint = ChampagneGold)
                    }
                }
            }
        }
    }

    editingGame?.let { game ->
        var timing by remember { mutableStateOf(game.timingLabel) }
        var result by remember { mutableStateOf(game.resultNumber) }
        var isOpen by remember { mutableStateOf(game.isOpen) }
        var isEnabled by remember { mutableStateOf(game.isEnabled) }
        AlertDialog(
            onDismissRequest = { editingGame = null },
            containerColor = CharcoalSurface,
            title = { Text("${s.editGameTitle}: ${if (lang == AppLanguage.HI) game.nameHi else game.nameEn}", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = timing,
                        onValueChange = { timing = it },
                        label = { Text(s.gameTimingField) },
                        singleLine = true,
                        colors = goldTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = result,
                        onValueChange = { result = it.take(3) },
                        label = { Text(s.declaredResultField) },
                        singleLine = true,
                        colors = goldTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(s.gameOpenSwitch, color = IvoryText, style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = isOpen,
                            onCheckedChange = { isOpen = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = RoyalGold)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(s.gameEnabledSwitch, color = IvoryText, style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = isEnabled,
                            onCheckedChange = { isEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = RoyalGold)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateGame(
                        game.copy(
                            timingLabel = timing.trim().ifBlank { game.timingLabel },
                            resultNumber = result.trim().ifBlank { "--" },
                            isOpen = isOpen,
                            isEnabled = isEnabled
                        )
                    )
                    editingGame = null
                }) { Text(s.save, color = ChampagneGold, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { editingGame = null }) { Text(s.cancel, color = MutedSand) }
            }
        )
    }
}

@Composable
private fun AdminNumbersTab(
    games: List<GameSectionEntity>,
    selectedGameId: String,
    numbers: List<GameNumberEntity>,
    onSelectGame: (String) -> Unit,
    onUpdateNumber: (GameNumberEntity) -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    var editingNum by remember { mutableStateOf<GameNumberEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            games.forEach { g ->
                val selected = g.id == selectedGameId
                FilterChip(
                    selected = selected,
                    onClick = { onSelectGame(g.id) },
                    label = { Text(if (lang == AppLanguage.HI) g.nameHi else g.nameEn) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(g.primaryHex),
                        selectedLabelColor = Color.White,
                        containerColor = ElevatedCard,
                        labelColor = MutedSand
                    )
                )
            }
        }
        Text(
            text = s.manageNumbersHint,
            style = MaterialTheme.typography.bodySmall,
            color = MutedSand,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(numbers, key = { "${it.gameId}_${it.number}" }) { item ->
                val label = if (item.number < 10) "0${item.number}" else item.number.toString()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { editingNum = item },
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        !item.isEnabled -> CrimsonSurface
                        item.isHighlighted -> CardHighlight
                        else -> ElevatedCard
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            !item.isEnabled -> CrimsonAlert.copy(alpha = 0.6f)
                            item.isHighlighted -> ChampagneGold
                            else -> GoldBorderSubtle
                        }
                    )
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (!item.isEnabled) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(11.dp).align(Alignment.TopEnd).padding(2.dp))
                        } else if (item.isHighlighted) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(11.dp).align(Alignment.TopEnd).padding(2.dp))
                        }
                        if (item.pointsMultiplier > 1) {
                            Text("${item.pointsMultiplier}x", fontSize = 8.sp, color = ChampagneGold, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp))
                        }
                        Text(label, color = IvoryText, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
                    }
                }
            }
        }
    }

    editingNum?.let { num ->
        var enabled by remember { mutableStateOf(num.isEnabled) }
        var highlighted by remember { mutableStateOf(num.isHighlighted) }
        var mult by remember { mutableIntStateOf(num.pointsMultiplier) }
        AlertDialog(
            onDismissRequest = { editingNum = null },
            containerColor = CharcoalSurface,
            title = { Text("#${num.number}", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(s.numberEnabledSwitch, color = IvoryText)
                        Switch(
                            checked = enabled,
                            onCheckedChange = { enabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = RoyalGold)
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(s.numberHotSwitch, color = IvoryText)
                        Switch(
                            checked = highlighted,
                            onCheckedChange = { highlighted = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = RoyalGold)
                        )
                    }
                    Text(s.numberMultiplierLabel, color = MutedSand, style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 2, 5, 10).forEach { m ->
                            FilterChip(
                                selected = mult == m,
                                onClick = { mult = m },
                                label = { Text("${m}x") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalGold,
                                    selectedLabelColor = ObsidianBlack
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateNumber(num.copy(isEnabled = enabled, isHighlighted = highlighted, pointsMultiplier = mult))
                    editingNum = null
                }) { Text(s.save, color = ChampagneGold, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { editingNum = null }) { Text(s.cancel, color = MutedSand) }
            }
        )
    }
}
