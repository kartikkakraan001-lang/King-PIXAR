package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameNumberEntity
import com.example.data.GameSectionEntity
import com.example.data.UserEntity
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.ui.components.BalanceChip
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GoldPrimaryButton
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
import com.example.ui.theme.SubtleTaupe

private enum class NumberFilter { ALL, FIRST_HALF, SECOND_HALF, HOT, SELECTED }

@Composable
fun NumberSelectionScreen(
    game: GameSectionEntity,
    numbers: List<GameNumberEntity>,
    user: UserEntity,
    minPlayPoints: Int,
    maxPlayPoints: Int,
    maintenanceMode: Boolean,
    onBack: () -> Unit,
    onOpenWallet: () -> Unit,
    onShowMessage: (String) -> Unit,
    onConfirmSelection: (List<Int>, Int) -> Unit
) {
    val s = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    BackHandler(onBack = onBack)

    val gameName = if (lang == AppLanguage.HI) game.nameHi else game.nameEn
    val primaryAccent = Color(game.primaryHex)
    val secondaryAccent = Color(game.secondaryHex)
    val glowAccent = Color(game.glowHex)

    var selectedFilter by remember { mutableStateOf(NumberFilter.ALL) }
    var selectedSet by remember { mutableStateOf(setOf<Int>()) }
    val pointPresets = remember(minPlayPoints, maxPlayPoints) {
        listOf(10, 20, 50, 100, 200, 500).filter { it in minPlayPoints..maxPlayPoints }
            .ifEmpty { listOf(minPlayPoints) }
    }
    var pointsPerNumber by remember(pointPresets) {
        mutableIntStateOf(pointPresets.firstOrNull { it >= 50 } ?: pointPresets.first())
    }

    val effectiveNumbers = remember(numbers, game.id) {
        if (numbers.size == 100) numbers
        else (1..100).map { num ->
            numbers.firstOrNull { it.number == num }
                ?: GameNumberEntity(gameId = game.id, number = num)
        }
    }

    val filteredNumbers = remember(effectiveNumbers, selectedFilter, selectedSet) {
        when (selectedFilter) {
            NumberFilter.ALL -> effectiveNumbers
            NumberFilter.FIRST_HALF -> effectiveNumbers.filter { it.number in 1..50 }
            NumberFilter.SECOND_HALF -> effectiveNumbers.filter { it.number in 51..100 }
            NumberFilter.HOT -> effectiveNumbers.filter { it.isHighlighted || it.pointsMultiplier > 1 }
            NumberFilter.SELECTED -> effectiveNumbers.filter { it.number in selectedSet }
        }
    }

    val totalCost = selectedSet.size * pointsPerNumber
    val canPlay = !maintenanceMode && game.isOpen && game.isEnabled

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Colorful Game-Branded Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(primaryAccent.copy(alpha = 0.92f), secondaryAccent)
                    )
                )
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("number_screen_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = s.back,
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = gameName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        StatusBadge(
                            label = if (game.isOpen && game.isEnabled) s.open else s.closed,
                            color = if (game.isOpen && game.isEnabled) EmeraldActive else CrimsonAlert,
                            backgroundColor = if (game.isOpen && game.isEnabled) EmeraldSurface else CrimsonSurface
                        )
                    }
                    Text(
                        text = "${s.numberSelectionTitle} • ${game.timingLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ChampagneGold.copy(alpha = 0.95f)
                    )
                }
                BalanceChip(
                    points = user.pointsBalance,
                    onClick = onOpenWallet
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
        }

        if (!canPlay) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                color = AmberSurface,
                border = BorderStroke(1.dp, AmberPending.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = AmberPending, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (maintenanceMode) s.maintenanceBanner else s.gameClosedMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText
                    )
                }
            }
        }

        // Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val filters = listOf(
                NumberFilter.ALL to s.filterAll,
                NumberFilter.FIRST_HALF to s.filter1To50,
                NumberFilter.SECOND_HALF to s.filter51To100,
                NumberFilter.HOT to s.filterHot,
                NumberFilter.SELECTED to "${s.filterSelected} (${selectedSet.size})"
            )
            filters.forEach { (filter, label) ->
                val isSelected = selectedFilter == filter
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedFilter = filter },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalGold,
                        selectedLabelColor = ObsidianBlack,
                        containerColor = ElevatedCard,
                        labelColor = MutedSand
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = GoldBorderSubtle,
                        selectedBorderColor = ChampagneGold
                    )
                )
            }
        }

        // Hint + Clear
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = s.numberSelectionSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MutedSand,
                modifier = Modifier.weight(1f)
            )
            if (selectedSet.isNotEmpty()) {
                TextButton(
                    onClick = { selectedSet = emptySet() },
                    modifier = Modifier.testTag("clear_numbers_button")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(s.clearSelection, color = ChampagneGold, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        // 1 to 100 Individual Number Boxes Grid (5 columns)
        if (filteredNumbers.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateView(
                    icon = Icons.Filled.Star,
                    title = s.noNumbersMatch,
                    subtitle = s.filterAll
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("numbers_1_to_100_grid"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredNumbers, key = { it.number }) { item ->
                    val isSelected = item.number in selectedSet
                    NumberGridBox(
                        item = item,
                        isSelected = isSelected,
                        gameAccent = glowAccent,
                        onClick = {
                            if (!canPlay) {
                                onShowMessage(if (maintenanceMode) s.maintenanceBanner else s.gameClosedMsg)
                            } else if (!item.isEnabled) {
                                onShowMessage(s.numberLockedMsg)
                            } else {
                                selectedSet = if (isSelected) {
                                    selectedSet - item.number
                                } else {
                                    selectedSet + item.number
                                }
                            }
                        }
                    )
                }
            }
        }

        // Bottom Selection & Virtual Points Confirmation Bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
            color = CharcoalSurface,
            border = BorderStroke(1.dp, GoldBorderStrong),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // VP per number presets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${s.pointsPerNumberLabel}:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSand
                    )
                    pointPresets.forEach { preset ->
                        val active = preset == pointsPerNumber
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("vp_preset_$preset"),
                            onClick = { pointsPerNumber = preset },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) RoyalGold else ElevatedCard,
                            border = BorderStroke(1.dp, if (active) ChampagneGold else GoldBorderSubtle)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$preset ${s.vpShort}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) ObsidianBlack else IvoryText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Summary + Confirm Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "${s.selectedNumbersLabel}: ${selectedSet.size}  •  ${s.totalPointsLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSand
                        )
                        Text(
                            text = "${formatPoints(totalCost)} ${s.vpShort}",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (totalCost > user.pointsBalance) CrimsonAlert else ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    GoldPrimaryButton(
                        text = s.confirmSelectionCta,
                        icon = Icons.Filled.CheckCircle,
                        enabled = canPlay && selectedSet.isNotEmpty(),
                        onClick = {
                            if (selectedSet.isEmpty()) {
                                onShowMessage(s.selectAtLeastOneMsg)
                            } else if (totalCost > user.pointsBalance) {
                                onShowMessage(s.insufficientBalanceMsg)
                            } else {
                                onConfirmSelection(selectedSet.sorted(), pointsPerNumber)
                                selectedSet = emptySet()
                            }
                        },
                        testTag = "confirm_number_selection"
                    )
                }
            }
        }
    }
}

@Composable
private fun NumberGridBox(
    item: GameNumberEntity,
    isSelected: Boolean,
    gameAccent: Color,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = when {
            !item.isEnabled -> Color(0xFF171310)
            isSelected -> RoyalGold
            item.isHighlighted -> CardHighlight
            else -> ElevatedCard
        },
        animationSpec = spring(),
        label = "num_bg"
    )
    val borderColor = when {
        !item.isEnabled -> SubtleTaupe.copy(alpha = 0.25f)
        isSelected -> ChampagneGold
        item.isHighlighted -> gameAccent.copy(alpha = 0.85f)
        else -> GoldBorderSubtle
    }
    val textColor = when {
        !item.isEnabled -> SubtleTaupe.copy(alpha = 0.55f)
        isSelected -> ObsidianBlack
        else -> IvoryText
    }
    val formattedNum = if (item.number < 10) "0${item.number}" else item.number.toString()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("number_box_${item.number}")
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        shadowElevation = if (isSelected) 6.dp else 1.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!item.isEnabled) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = SubtleTaupe.copy(alpha = 0.5f),
                    modifier = Modifier
                        .size(12.dp)
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 4.dp)
                )
            } else if (item.isHighlighted && !isSelected) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier
                        .size(12.dp)
                        .align(Alignment.TopEnd)
                        .padding(top = 3.dp, end = 3.dp)
                )
            }

            if (item.pointsMultiplier > 1 && item.isEnabled) {
                Text(
                    text = "${item.pointsMultiplier}x",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) ObsidianBlack else gameAccent,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp)
                )
            }

            Text(
                text = formattedNum,
                style = MaterialTheme.typography.titleMedium,
                color = textColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = if (item.pointsMultiplier > 1 && item.isEnabled) 6.dp else 0.dp)
            )
        }
    }
}
