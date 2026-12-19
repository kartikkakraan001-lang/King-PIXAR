package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.UserEntity
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.CrownBadgeLogo
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.LanguageToggleSwitch
import com.example.ui.components.StatusBadge
import com.example.ui.components.VirtualPointsNoticePill
import com.example.ui.components.WalletSummaryCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold

@Composable
fun ProfileScreen(
    user: UserEntity,
    totalPlays: Int,
    totalRequests: Int,
    unreadAlerts: Int,
    onLanguageSelected: (AppLanguage) -> Unit,
    onUpdateName: (String) -> Unit,
    onOpenWallet: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAdminWithPin: (String, (Boolean) -> Unit) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = s.profileTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGold
            )
        }

        // User Profile Hero Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.2.dp, GoldBorderStrong)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF231B0E), CharcoalSurface)
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CrownBadgeLogo(size = 64.dp)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = user.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = IvoryText,
                                    fontWeight = FontWeight.Bold
                                )
                                if (user.isAdmin) {
                                    StatusBadge(
                                        label = s.navAdmin,
                                        color = ObsidianBlack,
                                        backgroundColor = RoyalGold
                                    )
                                }
                            }
                            Text(
                                text = "+91 ${user.mobile}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ChampagneGold
                            )
                        }
                        IconButton(
                            onClick = { showEditNameDialog = true },
                            modifier = Modifier.testTag("edit_profile_name_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = s.editName, tint = ChampagneGold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileStatTile(
                            label = s.totalPlaysStat,
                            value = totalPlays.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        ProfileStatTile(
                            label = s.totalRequestsStat,
                            value = totalRequests.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Balance Card
        item {
            WalletSummaryCard(balance = user.pointsBalance, onAddPoints = onOpenWallet)
        }

        // Prominent Language Toggle Switch Card (English & Hindi)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.2.dp, GoldBorderStrong)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(RoyalGold.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Translate, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text(
                                text = s.languageLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = s.languageSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSand
                            )
                        }
                    }
                    LanguageToggleSwitch(
                        onLanguageSelected = onLanguageSelected,
                        compact = false,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        testTag = "profile_language_toggle"
                    )
                }
            }
        }

        // Quick Actions Menu
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, GoldBorderSubtle)
            ) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.Filled.AccountBalanceWallet,
                        label = s.openWalletRow,
                        onClick = onOpenWallet,
                        testTag = "profile_open_wallet"
                    )
                    ProfileMenuRow(
                        icon = Icons.Filled.History,
                        label = s.openHistoryRow,
                        onClick = onOpenHistory,
                        testTag = "profile_open_history"
                    )
                    ProfileMenuRow(
                        icon = Icons.Filled.Notifications,
                        label = if (unreadAlerts > 0) "${s.openAlertsRow} ($unreadAlerts)" else s.openAlertsRow,
                        onClick = onOpenNotifications,
                        testTag = "profile_open_alerts"
                    )
                    ProfileMenuRow(
                        icon = Icons.Filled.AdminPanelSettings,
                        label = s.openAdminRow,
                        highlight = true,
                        onClick = { showPinDialog = true },
                        testTag = "profile_open_admin"
                    )
                }
            }
        }

        // Android APK Build Info
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, GoldBorderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(s.apkInfoTitle, style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                        Text(s.apkInfoBody, style = MaterialTheme.typography.bodySmall, color = MutedSand)
                    }
                }
            }
        }

        item { VirtualPointsNoticePill(text = s.virtualNoticeFull) }

        item {
            GoldOutlinedButton(
                text = s.logoutCta,
                icon = Icons.AutoMirrored.Filled.Logout,
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth(),
                testTag = "profile_logout_button"
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showEditNameDialog) {
        var newName by remember { mutableStateOf(user.name) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = CharcoalSurface,
            title = { Text(s.editName, color = ChampagneGold) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = ChampagneGold) },
                    singleLine = true,
                    colors = goldTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newName.isNotBlank()) onUpdateName(newName)
                        showEditNameDialog = false
                    }
                ) { Text(s.save, color = ChampagneGold, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text(s.cancel, color = MutedSand)
                }
            }
        )
    }

    if (showPinDialog) {
        var pin by remember { mutableStateOf("") }
        var pinError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            containerColor = CharcoalSurface,
            title = { Text(s.adminTitle, color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            .testTag("admin_unlock_pin_input")
                    )
                    if (pinError != null) {
                        Text(pinError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = CrimsonAlert)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onOpenAdminWithPin(pin) { ok ->
                            if (ok) showPinDialog = false else pinError = s.invalidPinError
                        }
                    },
                    modifier = Modifier.testTag("admin_unlock_confirm_button")
                ) { Text(s.confirm, color = ChampagneGold, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text(s.cancel, color = MutedSand)
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = CharcoalSurface,
            title = { Text(s.logoutConfirmTitle, color = ChampagneGold) },
            text = { Text(s.logoutConfirmMsg, color = IvoryText) },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) { Text(s.logoutCta, color = CrimsonAlert, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(s.cancel, color = MutedSand)
                }
            }
        )
    }
}

@Composable
private fun ProfileStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ElevatedCard,
        border = BorderStroke(1.dp, GoldBorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = ChampagneGold, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSand)
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    label: String,
    highlight: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (highlight) RoyalGold else ChampagneGold,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = if (highlight) ChampagneGold else IvoryText,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MutedSand
        )
    }
}
