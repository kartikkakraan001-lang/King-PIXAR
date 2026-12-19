package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AppSettingsEntity
import com.example.data.TransactionEntity
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LanguageToggleSwitch
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold

@Composable
fun AdminTransactionsTab(
    transactions: List<TransactionEntity>,
    onApprove: (Long) -> Unit,
    onReject: (Long) -> Unit
) {
    val s = LocalAppStrings.current
    var filter by remember { mutableStateOf("ALL") }

    val filtered = remember(transactions, filter) {
        if (filter == "ALL") transactions else transactions.filter { it.status == filter }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "ALL" to s.all,
                "PENDING" to s.pending,
                "APPROVED" to s.approved,
                "REJECTED" to s.rejected
            ).forEach { (key, label) ->
                FilterChip(
                    selected = filter == key,
                    onClick = { filter = key },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalGold,
                        selectedLabelColor = ObsidianBlack,
                        containerColor = ElevatedCard,
                        labelColor = MutedSand
                    )
                )
            }
        }

        if (filtered.isEmpty()) {
            BoxEmptyWrapper {
                EmptyStateView(
                    icon = Icons.Filled.ReceiptLong,
                    title = s.noTransactions,
                    subtitle = s.noTransactionsHint
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { txn ->
                    TransactionRowCard(
                        txn = txn,
                        showUser = true,
                        actions = if (txn.status == "PENDING") {
                            {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    GoldPrimaryButton(
                                        text = s.approveCta,
                                        icon = Icons.Filled.Check,
                                        onClick = { onApprove(txn.id) },
                                        modifier = Modifier.weight(1f),
                                        testTag = "approve_txn_${txn.id}"
                                    )
                                    GoldOutlinedButton(
                                        text = s.rejectCta,
                                        icon = Icons.Filled.Close,
                                        onClick = { onReject(txn.id) },
                                        modifier = Modifier.weight(1f),
                                        testTag = "reject_txn_${txn.id}"
                                    )
                                }
                            }
                        } else null
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun BoxEmptyWrapper(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) { content() }
}

@Composable
fun AdminSettingsTab(
    settings: AppSettingsEntity,
    onLanguageSelected: (AppLanguage) -> Unit,
    onSaveGeneralSettings: (maintenance: Boolean, bonus: Int, minPlay: Int, maxPlay: Int) -> Unit,
    onUpdatePin: (String) -> Unit,
    onSendBroadcast: (titleEn: String, titleHi: String, msgEn: String, msgHi: String) -> Unit
) {
    val s = LocalAppStrings.current
    var maintenance by remember(settings.maintenanceMode) { mutableStateOf(settings.maintenanceMode) }
    var bonusText by remember(settings.welcomeBonusPoints) { mutableStateOf(settings.welcomeBonusPoints.toString()) }
    var minText by remember(settings.minPlayPoints) { mutableStateOf(settings.minPlayPoints.toString()) }
    var maxText by remember(settings.maxPlayPoints) { mutableStateOf(settings.maxPlayPoints.toString()) }

    var titleEn by remember { mutableStateOf("") }
    var titleHi by remember { mutableStateOf("") }
    var msgEn by remember { mutableStateOf("") }
    var msgHi by remember { mutableStateOf("") }

    var newPin by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Language Toggle Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, GoldBorderStrong)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Translate, contentDescription = null, tint = ChampagneGold)
                        Text(s.languageLabel, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    }
                    LanguageToggleSwitch(onLanguageSelected = onLanguageSelected, compact = true)
                }
            }
        }

        // General App Rules
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, GoldBorderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(s.maintenanceSwitch, style = MaterialTheme.typography.titleSmall, color = IvoryText)
                        Switch(
                            checked = maintenance,
                            onCheckedChange = { maintenance = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBlack, checkedTrackColor = RoyalGold)
                        )
                    }
                    OutlinedTextField(
                        value = bonusText,
                        onValueChange = { bonusText = it.filter { c -> c.isDigit() } },
                        label = { Text(s.welcomeBonusLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = goldTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = minText,
                            onValueChange = { minText = it.filter { c -> c.isDigit() } },
                            label = { Text(s.minPlayLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = goldTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = maxText,
                            onValueChange = { maxText = it.filter { c -> c.isDigit() } },
                            label = { Text(s.maxPlayLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = goldTextFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    GoldPrimaryButton(
                        text = s.save,
                        icon = Icons.Filled.Save,
                        onClick = {
                            onSaveGeneralSettings(
                                maintenance,
                                bonusText.toIntOrNull() ?: 1500,
                                minText.toIntOrNull() ?: 10,
                                maxText.toIntOrNull() ?: 500
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "admin_save_general_settings"
                    )
                }
            }
        }

        // Broadcast Bilingual Notification
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, GoldBorderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Campaign, contentDescription = null, tint = ChampagneGold)
                        Text(s.broadcastTitle, style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                    }
                    OutlinedTextField(
                        value = titleEn,
                        onValueChange = { titleEn = it },
                        label = { Text(s.broadcastTitleEn) },
                        singleLine = true,
                        colors = goldTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = titleHi,
                        onValueChange = { titleHi = it },
                        label = { Text(s.broadcastTitleHi) },
                        singleLine = true,
                        colors = goldTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = msgEn,
                        onValueChange = { msgEn = it },
                        label = { Text(s.broadcastMsgEn) },
                        minLines = 2,
                        colors = goldTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = msgHi,
                        onValueChange = { msgHi = it },
                        label = { Text(s.broadcastMsgHi) },
                        minLines = 2,
                        colors = goldTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    GoldPrimaryButton(
                        text = s.sendBroadcastCta,
                        icon = Icons.Filled.Campaign,
                        enabled = titleEn.isNotBlank() && msgEn.isNotBlank(),
                        onClick = {
                            onSendBroadcast(titleEn, titleHi, msgEn, msgHi)
                            titleEn = ""
                            titleHi = ""
                            msgEn = ""
                            msgHi = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Admin Security PIN Change
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, GoldBorderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = ChampagneGold)
                        Text(s.changePinHeading, style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                    }
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { newPin = it.filter { c -> c.isDigit() }.take(6) },
                        label = { Text(s.newPinLabel) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        colors = goldTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    GoldOutlinedButton(
                        text = s.updatePinCta,
                        icon = Icons.Filled.Lock,
                        onClick = {
                            if (newPin.length >= 4) {
                                onUpdatePin(newPin)
                                newPin = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // APK Build Instructions
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, GoldBorderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, tint = ChampagneGold)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.apkInfoTitle, style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                        Text(s.apkInfoBody, style = MaterialTheme.typography.bodySmall, color = MutedSand)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
