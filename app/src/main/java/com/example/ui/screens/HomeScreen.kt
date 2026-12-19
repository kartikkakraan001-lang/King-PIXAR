package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameSectionEntity
import com.example.data.UserEntity
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.BalanceChip
import com.example.ui.components.CrownBadgeLogo
import com.example.ui.components.GoldenSectionHeader
import com.example.ui.components.LanguageToggleSwitch
import com.example.ui.components.StatusBadge
import com.example.ui.components.VirtualPointsNoticePill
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
fun HomeScreen(
    user: UserEntity,
    games: List<GameSectionEntity>,
    unreadCount: Int,
    maintenanceMode: Boolean,
    onLanguageSelected: (AppLanguage) -> Unit,
    onGameClicked: (GameSectionEntity) -> Unit,
    onWalletClicked: () -> Unit,
    onHistoryClicked: () -> Unit,
    onNotificationsClicked: () -> Unit,
    onAdminClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header with Brand, Live EN/हिंदी Toggle Switch & Notification Bell
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    CrownBadgeLogo(size = 42.dp)
                    Column {
                        Text(
                            text = s.brandTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = s.virtualNoticeShort,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSand,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    LanguageToggleSwitch(
                        onLanguageSelected = onLanguageSelected,
                        compact = true,
                        testTag = "home_language_toggle"
                    )
                    IconButton(
                        onClick = onNotificationsClicked,
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge(
                                        containerColor = RoyalGold,
                                        contentColor = ObsidianBlack
                                    ) {
                                        Text(
                                            text = unreadCount.coerceAtMost(9).toString(),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = s.unreadNotifications,
                                tint = ChampagneGold
                            )
                        }
                    }
                }
            }
        }

        // Balance & Quick Action Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BalanceChip(
                    points = user.pointsBalance,
                    onClick = onWalletClicked
                )
                Spacer(modifier = Modifier.weight(1f))
                QuickActionChip(
                    icon = Icons.Filled.History,
                    label = s.quickHistory,
                    onClick = onHistoryClicked,
                    testTag = "home_quick_history"
                )
                QuickActionChip(
                    icon = Icons.Filled.AdminPanelSettings,
                    label = s.navAdmin,
                    onClick = onAdminClicked,
                    testTag = "home_quick_admin"
                )
            }
        }

        // Hero Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp),
                shape = RoundedCornerShape(22.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.2.dp, GoldBorderStrong),
                shadowElevation = 8.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_crown_banner),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xEE0A0805),
                                        Color(0xB80A0805),
                                        Color(0x330A0805)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusBadge(
                            label = "1 – 100 • ${s.vpShort}",
                            color = ChampagneGold,
                            backgroundColor = Color(0x88241C0C)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = s.heroTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = s.heroSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryText.copy(alpha = 0.9f),
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }

        if (maintenanceMode) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = AmberSurface,
                    border = BorderStroke(1.dp, AmberPending.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = AmberPending
                        )
                        Text(
                            text = s.maintenanceBanner,
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryText
                        )
                    }
                }
            }
        }

        // Section Heading
        item {
            GoldenSectionHeader(
                title = s.gameZonesHeading,
                subtitle = s.gameZonesSubheading
            )
        }

        // 5 Separate Colorful Clickable Game Boxes
        itemsIndexed(games, key = { _, g -> g.id }) { index, game ->
            val displayName = if (lang == AppLanguage.HI) game.nameHi else game.nameEn
            val secondaryName = if (lang == AppLanguage.HI) game.nameEn else game.nameHi
            val icon = when (game.id) {
                "faridabad" -> Icons.Filled.Diamond
                "ghaziabad" -> Icons.Filled.AutoAwesome
                "gali" -> Icons.Filled.Whatshot
                "disawar" -> Icons.Filled.Star
                else -> Icons.Filled.Casino
            }
            GameZoneCard(
                index = index + 1,
                displayName = displayName,
                secondaryName = secondaryName,
                game = game,
                icon = icon,
                onClick = { onGameClicked(game) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            VirtualPointsNoticePill(text = s.virtualNoticeFull)
        }
    }
}

@Composable
private fun QuickActionChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.testTag(testTag),
        shape = RoundedCornerShape(50),
        color = ElevatedCard,
        border = BorderStroke(1.dp, GoldBorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ChampagneGold,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = IvoryText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GameZoneCard(
    index: Int,
    displayName: String,
    secondaryName: String,
    game: GameSectionEntity,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val s = LocalAppStrings.current
    val primaryColor = Color(game.primaryHex)
    val secondaryColor = Color(game.secondaryHex)
    val glowColor = Color(game.glowHex)
    val isPlayable = game.isEnabled && game.isOpen

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("game_card_${game.id}")
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = secondaryColor,
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(
                listOf(glowColor.copy(alpha = 0.85f), RoyalGold.copy(alpha = 0.65f))
            )
        ),
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            primaryColor.copy(alpha = 0.95f),
                            secondaryColor.copy(alpha = 0.98f)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Gem Icon Box
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.Black.copy(alpha = 0.28f))
                        .border(1.2.dp, glowColor.copy(alpha = 0.7f), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = displayName,
                        tint = ChampagneGold,
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = "0$index",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 9.sp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 5.dp, bottom = 3.dp)
                    )
                }

                // Title & Timing
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusBadge(
                            label = if (!game.isEnabled) s.zoneDisabled else if (game.isOpen) s.open else s.closed,
                            color = if (isPlayable) EmeraldActive else CrimsonAlert,
                            backgroundColor = if (isPlayable) EmeraldSurface.copy(alpha = 0.85f) else CrimsonSurface.copy(alpha = 0.85f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = game.timingLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = secondaryName,
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneGold.copy(alpha = 0.92f)
                        )
                        Text("•", color = Color.White.copy(alpha = 0.5f))
                        Icon(
                            imageVector = Icons.Filled.GridView,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = s.tapToSelect,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                // Declared Result Pill & Arrow
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Black.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = s.resultLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                                fontSize = 9.sp
                            )
                            Text(
                                text = game.resultNumber,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(ChampagneGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = s.tapToSelect,
                            tint = ObsidianBlack,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
