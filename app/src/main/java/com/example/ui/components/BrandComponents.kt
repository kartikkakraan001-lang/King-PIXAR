package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ImageUtils
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.CardHighlight
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoyalGold
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun goldGradientBrush(): Brush = Brush.linearGradient(
    colors = listOf(ChampagneGold, RoyalGold, AntiqueBronze)
)

fun formatPoints(points: Int): String =
    NumberFormat.getIntegerInstance(Locale("en", "IN")).format(points)

fun formatTimestamp(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return sdf.format(Date(millis))
}

@Composable
fun CrownBadgeLogo(
    size: Dp = 42.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFF110E07))
            .border(1.5.dp, goldGradientBrush(), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_king_icon),
            contentDescription = LocalAppStrings.current.brandTitle,
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun LanguageToggleSwitch(
    onLanguageSelected: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = true,
    testTag: String = "language_toggle_switch"
) {
    val current = LocalAppLanguage.current
    val shape = RoundedCornerShape(50)

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
        shape = shape,
        color = ElevatedCard,
        border = BorderStroke(1.dp, GoldBorderStrong)
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppLanguage.entries.forEach { lang ->
                val isSelected = lang == current
                val bg by animateColorAsState(
                    targetValue = if (isSelected) RoyalGold else Color.Transparent,
                    animationSpec = spring(),
                    label = "lang_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) ObsidianBlack else MutedSand,
                    animationSpec = spring(),
                    label = "lang_fg"
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(shape)
                        .background(bg)
                        .clickable { onLanguageSelected(lang) }
                        .padding(
                            horizontal = if (compact) 10.dp else 16.dp,
                            vertical = if (compact) 6.dp else 8.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (!compact && lang == AppLanguage.EN) {
                            Icon(
                                imageVector = Icons.Outlined.Translate,
                                contentDescription = null,
                                tint = fg,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = if (compact) lang.shortLabel else lang.nativeName,
                            color = fg,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = taggedModifier.height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = RoyalGold,
            contentColor = ObsidianBlack,
            disabledContainerColor = CardHighlight,
            disabledContentColor = MutedSand
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun GoldOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    val taggedModifier = if (testTag != null) modifier.testTag(testTag) else modifier
    OutlinedButton(
        onClick = onClick,
        modifier = taggedModifier.height(50.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, GoldBorderStrong),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold)
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1
        )
    }
}

@Composable
fun VirtualPointsNoticePill(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF1A150B),
        border = BorderStroke(1.dp, GoldBorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = ChampagneGold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = ChampagneGold
            )
        }
    }
}

@Composable
fun BalanceChip(
    points: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("balance_chip"),
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = ElevatedCard,
        border = BorderStroke(1.dp, GoldBorderStrong)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Stars,
                contentDescription = null,
                tint = ChampagneGold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "${formatPoints(points)} ${LocalAppStrings.current.vpShort}",
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGold,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun GoldenSectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = IvoryText
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSand
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun QrCodeDisplay(
    qrBase64: String?,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp
) {
    val customBitmap = remember(qrBase64) {
        ImageUtils.decodeBase64ToImageBitmap(qrBase64)
    }
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(3.dp, goldGradientBrush()),
        shadowElevation = 6.dp
    ) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = LocalAppStrings.current.qrSectionTitle,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Fit
            )
        } else {
            // Clean deterministic procedural placeholder QR pattern (never empty gray box)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                val modules = 15
                val cell = this.size.width / modules
                val dark = Color(0xFF14110B)
                val gold = Color(0xFFC09624)

                fun drawFinder(col: Int, row: Int) {
                    val x = col * cell
                    val y = row * cell
                    drawRoundRect(
                        color = dark,
                        topLeft = Offset(x, y),
                        size = Size(cell * 5, cell * 5),
                        cornerRadius = CornerRadius(cell * 0.6f)
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(x + cell * 0.8f, y + cell * 0.8f),
                        size = Size(cell * 3.4f, cell * 3.4f),
                        cornerRadius = CornerRadius(cell * 0.35f)
                    )
                    drawRoundRect(
                        color = gold,
                        topLeft = Offset(x + cell * 1.5f, y + cell * 1.5f),
                        size = Size(cell * 2f, cell * 2f),
                        cornerRadius = CornerRadius(cell * 0.25f)
                    )
                }

                drawFinder(0, 0)
                drawFinder(10, 0)
                drawFinder(0, 10)

                val pattern = listOf(
                    6 to 0, 8 to 0, 6 to 2, 7 to 2, 8 to 3, 6 to 4,
                    0 to 6, 2 to 6, 4 to 6, 6 to 6, 8 to 6, 10 to 6, 12 to 6, 14 to 6,
                    1 to 7, 3 to 7, 5 to 7, 9 to 7, 11 to 7, 13 to 7,
                    0 to 8, 2 to 8, 4 to 8, 6 to 8, 8 to 8, 10 to 8, 13 to 8,
                    6 to 9, 7 to 10, 9 to 10, 11 to 10, 12 to 9, 14 to 10,
                    6 to 11, 8 to 11, 10 to 11, 13 to 11, 14 to 12,
                    6 to 12, 7 to 13, 9 to 12, 11 to 13, 13 to 13,
                    6 to 14, 8 to 14, 10 to 14, 12 to 14, 14 to 14
                )
                pattern.forEach { (c, r) ->
                    drawRoundRect(
                        color = if ((c + r) % 5 == 0) gold else dark,
                        topLeft = Offset(c * cell + cell * 0.08f, r * cell + cell * 0.08f),
                        size = Size(cell * 0.84f, cell * 0.84f),
                        cornerRadius = CornerRadius(cell * 0.16f)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, GoldBorderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(ElevatedCard)
                    .border(1.dp, GoldBorderStrong, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = IvoryText,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSand,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StatusBadge(
    label: String,
    color: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = backgroundColor,
        border = BorderStroke(1.dp, color.copy(alpha = 0.6f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun WalletSummaryCard(
    balance: Int,
    onAddPoints: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = ElevatedCard,
        border = BorderStroke(1.dp, GoldBorderStrong)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF211A0E), Color(0xFF141009))
                    )
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(RoyalGold.copy(alpha = 0.16f))
                        .border(1.dp, GoldBorderStrong, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column {
                    Text(
                        text = s.balanceLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSand
                    )
                    Text(
                        text = "${formatPoints(balance)} ${s.vpShort}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                }
            }
            GoldPrimaryButton(
                text = s.addPointsCta,
                onClick = onAddPoints,
                testTag = "wallet_add_points_cta"
            )
        }
    }
}
