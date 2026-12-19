package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AppSettingsEntity
import com.example.data.TransactionEntity
import com.example.data.UserEntity
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GoldOutlinedButton
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.GoldenSectionHeader
import com.example.ui.components.QrCodeDisplay
import com.example.ui.components.StatusBadge
import com.example.ui.components.VirtualPointsNoticePill
import com.example.ui.components.formatPoints
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.AmberPending
import com.example.ui.theme.AmberSurface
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
fun PaymentScreen(
    user: UserEntity,
    settings: AppSettingsEntity,
    transactions: List<TransactionEntity>,
    isAdminSession: Boolean,
    onUploadQr: (Uri) -> Unit,
    onResetQr: () -> Unit,
    onSubmitRequest: (amount: Int, refId: String, note: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val packs = remember { listOf(100, 200, 500, 1000, 1500, 2000) }
    var selectedAmount by remember { mutableIntStateOf(500) }
    var refId by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val qrPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onUploadQr(uri)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = s.walletTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGold
                )
                Text(
                    text = s.walletSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSand
                )
            }
        }

        // Balance Hero Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = ElevatedCard,
                border = BorderStroke(1.2.dp, GoldBorderStrong)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF2B210E), Color(0xFF141008))
                            )
                        )
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.balanceLabel, style = MaterialTheme.typography.bodySmall, color = MutedSand)
                        Text(
                            text = "${formatPoints(user.pointsBalance)} ${s.vpShort}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        tint = RoyalGold,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }

        item { VirtualPointsNoticePill(text = s.virtualNoticeFull) }

        // 6 Amount Pack Options (₹100, ₹200, ₹500, ₹1000, ₹1500, ₹2000)
        item {
            GoldenSectionHeader(title = s.chooseAmountLabel)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                packs.chunked(3).forEach { rowPacks ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowPacks.forEach { amount ->
                            val selected = selectedAmount == amount
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("amount_pack_$amount")
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { selectedAmount = amount },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) RoyalGold else CharcoalSurface,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) ChampagneGold else GoldBorderSubtle
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "₹$amount",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (selected) ObsidianBlack else IvoryText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Stars,
                                            contentDescription = null,
                                            tint = if (selected) ObsidianBlack else ChampagneGold,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "$amount ${s.vpShort}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) ObsidianBlack.copy(alpha = 0.85f) else ChampagneGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Custom Admin QR Code Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, GoldBorderStrong)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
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
                            Text(
                                text = s.qrSectionTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText
                            )
                        }
                        StatusBadge(
                            label = if (!settings.qrCodeBase64.isNullOrBlank()) s.customQrBadge else s.defaultQrBadge,
                            color = if (!settings.qrCodeBase64.isNullOrBlank()) EmeraldActive else ChampagneGold,
                            backgroundColor = if (!settings.qrCodeBase64.isNullOrBlank()) EmeraldSurface else ElevatedCard
                        )
                    }

                    QrCodeDisplay(qrBase64 = settings.qrCodeBase64, size = 210.dp)

                    Text(
                        text = "${s.upiLabelTitle}: ${settings.upiLabel}",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = s.qrScanHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSand,
                        textAlign = TextAlign.Center
                    )

                    // Zero-permission Photo Picker shortcut for Admin users
                    if (isAdminSession || user.isAdmin) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GoldPrimaryButton(
                                text = s.changeQrCta,
                                icon = Icons.Filled.UploadFile,
                                onClick = {
                                    qrPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "wallet_upload_qr_button"
                            )
                            if (!settings.qrCodeBase64.isNullOrBlank()) {
                                GoldOutlinedButton(
                                    text = s.removeQrCta,
                                    icon = Icons.Filled.Refresh,
                                    onClick = onResetQr,
                                    modifier = Modifier.weight(0.9f),
                                    testTag = "wallet_reset_qr_button"
                                )
                            }
                        }
                    }
                }
            }
        }

        // Instructions Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, GoldBorderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                        Text(s.instructionsTitle, style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                    }
                    Text(
                        text = if (lang == AppLanguage.HI) settings.paymentInstructionsHi else settings.paymentInstructionsEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Submit Virtual Points Request Form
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
                    Text(
                        text = "${s.packEquivalentPrefix} ₹$selectedAmount → $selectedAmount ${s.vpShort}",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold
                    )
                    OutlinedTextField(
                        value = refId,
                        onValueChange = { refId = it },
                        label = { Text(s.referenceIdLabel) },
                        placeholder = { Text(s.referenceIdPlaceholder) },
                        singleLine = true,
                        colors = goldTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("payment_ref_input")
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(s.noteLabel) },
                        placeholder = { Text(s.notePlaceholder) },
                        singleLine = true,
                        colors = goldTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    GoldPrimaryButton(
                        text = "${s.submitRequestCta} (₹$selectedAmount)",
                        icon = Icons.Filled.CheckCircle,
                        onClick = {
                            onSubmitRequest(selectedAmount, refId, note)
                            refId = ""
                            note = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "submit_points_request_button"
                    )
                }
            }
        }

        // Transaction History
        item {
            Spacer(modifier = Modifier.height(4.dp))
            GoldenSectionHeader(title = s.txnHistoryTitle)
        }

        if (transactions.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Filled.ReceiptLong,
                    title = s.noTransactions,
                    subtitle = s.noTransactionsHint
                )
            }
        } else {
            items(transactions, key = { it.id }) { txn ->
                TransactionRowCard(txn = txn)
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun TransactionRowCard(
    txn: TransactionEntity,
    showUser: Boolean = false,
    actions: @Composable (() -> Unit)? = null
) {
    val s = LocalAppStrings.current
    val (statusLabel, statusColor, statusBg) = when (txn.status) {
        "APPROVED" -> Triple(s.approved, EmeraldActive, EmeraldSurface)
        "REJECTED" -> Triple(s.rejected, CrimsonAlert, CrimsonSurface)
        else -> Triple(s.pending, AmberPending, AmberSurface)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, GoldBorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (txn.amountInr > 0) "₹${txn.amountInr} → +${formatPoints(txn.virtualPoints)} ${s.vpShort}"
                        else "${if (txn.virtualPoints >= 0) "+" else ""}${formatPoints(txn.virtualPoints)} ${s.vpShort}",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold
                    )
                    if (showUser) {
                        Text(
                            text = "${txn.userName} • ${txn.userMobile}",
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryText
                        )
                    }
                    Text(
                        text = "${txn.utrRef} • ${formatTimestamp(txn.createdAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSand
                    )
                    if (txn.note.isNotBlank()) {
                        Text(
                            text = txn.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryText.copy(alpha = 0.8f)
                        )
                    }
                }
                StatusBadge(label = statusLabel, color = statusColor, backgroundColor = statusBg)
            }
            actions?.invoke()
        }
    }
}
