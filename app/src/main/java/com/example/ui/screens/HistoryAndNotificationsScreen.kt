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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GamePlayEntity
import com.example.data.NotificationEntity
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.HistorySubTab
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatPoints
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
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
fun HistoryAndNotificationsScreen(
    selectedSubTab: HistorySubTab,
    plays: List<GamePlayEntity>,
    notifications: List<NotificationEntity>,
    onSubTabSelected: (HistorySubTab) -> Unit,
    onMarkAllRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val unreadCount = notifications.count { !it.isRead }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = s.historyTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = ChampagneGold
            )
            if (selectedSubTab == HistorySubTab.NOTIFICATIONS && unreadCount > 0) {
                TextButton(
                    onClick = onMarkAllRead,
                    modifier = Modifier.testTag("mark_all_read_button")
                ) {
                    Icon(Icons.Filled.DoneAll, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(s.markAllRead, color = ChampagneGold, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        // Segmented Selector
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ElevatedCard,
            border = BorderStroke(1.dp, GoldBorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                SubTabPill(
                    label = "${s.gameHistoryTab} (${plays.size})",
                    selected = selectedSubTab == HistorySubTab.PLAYS,
                    onClick = { onSubTabSelected(HistorySubTab.PLAYS) },
                    modifier = Modifier.weight(1f)
                )
                SubTabPill(
                    label = if (unreadCount > 0) "${s.alertsTab} ($unreadCount)" else s.alertsTab,
                    selected = selectedSubTab == HistorySubTab.NOTIFICATIONS,
                    onClick = { onSubTabSelected(HistorySubTab.NOTIFICATIONS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (selectedSubTab == HistorySubTab.PLAYS) {
                if (plays.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.History,
                            title = s.noGameHistory,
                            subtitle = s.noGameHistoryHint
                        )
                    }
                } else {
                    items(plays, key = { it.id }) { play ->
                        val gameTitle = if (lang == AppLanguage.HI) play.gameNameHi else play.gameNameEn
                        val numLabel = if (play.selectedNumber < 10) "0${play.selectedNumber}" else play.selectedNumber.toString()
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = CharcoalSurface,
                            border = BorderStroke(1.dp, GoldBorderSubtle)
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
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(RoyalGold.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = numLabel,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ChampagneGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = gameTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = IvoryText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${s.pointsUsedPrefix}: ${formatPoints(play.pointsUsed)} ${s.vpShort} • ${formatTimestamp(play.createdAt)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSand
                                    )
                                }
                                StatusBadge(
                                    label = s.statusSubmitted,
                                    color = EmeraldActive,
                                    backgroundColor = EmeraldSurface
                                )
                            }
                        }
                    }
                }
            } else {
                if (notifications.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Filled.NotificationsNone,
                            title = s.noNotifications,
                            subtitle = s.noNotificationsHint
                        )
                    }
                } else {
                    items(notifications, key = { it.id }) { notif ->
                        val title = if (lang == AppLanguage.HI) notif.titleHi else notif.titleEn
                        val message = if (lang == AppLanguage.HI) notif.messageHi else notif.messageEn
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = if (notif.isRead) CharcoalSurface else ElevatedCard,
                            border = BorderStroke(1.dp, if (notif.isRead) GoldBorderSubtle else GoldBorderStrong)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(if (notif.isRead) ElevatedCard else RoyalGold.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (notif.isRead) Icons.Filled.Casino else Icons.Filled.Notifications,
                                        contentDescription = null,
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ChampagneGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = IvoryText
                                    )
                                    Text(
                                        text = formatTimestamp(notif.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSand
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) RoyalGold else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) ObsidianBlack else MutedSand,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}
