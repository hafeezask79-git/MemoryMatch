package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Difficulty
import com.example.model.GameUiState
import com.example.model.MemoryCard
import com.example.ui.components.MemoryCardItem
import com.example.ui.components.RecordsBottomSheet
import com.example.ui.components.RulesBottomSheet
import com.example.ui.components.VictoryOverlay
import com.example.ui.components.formatElapsedTime
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalMemoryMatchColors

@Composable
fun MemoryMatchScreen(
    state: GameUiState,
    onCardClick: (Int) -> Unit,
    onDifficultySelected: (Difficulty) -> Unit,
    onNewGame: () -> Unit,
    onRestart: () -> Unit,
    onToggleMute: () -> Unit,
    onShowRules: (Boolean) -> Unit,
    onShowRecords: (Boolean) -> Unit,
    onResetRecords: () -> Unit
) {
    val extColors = LocalMemoryMatchColors.current
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        extColors.backgroundGradientTop,
                        extColors.backgroundGradientBottom
                    )
                )
            )
    ) {
        // Subtle ambient decorative glow circles
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = extColors.cardBackStart.copy(alpha = 0.08f),
                radius = size.minDimension * 0.45f,
                center = Offset(size.width * 0.9f, size.height * 0.08f)
            )
            drawCircle(
                color = extColors.cyanSpark.copy(alpha = 0.06f),
                radius = size.minDimension * 0.38f,
                center = Offset(size.width * 0.08f, size.height * 0.88f)
            )
        }

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                val isWideLandscape = maxWidth >= 640.dp && maxWidth > maxHeight

                if (isWideLandscape) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .width(320.dp)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HeaderSection(
                                isMuted = state.isMuted,
                                onToggleMute = onToggleMute,
                                onOpenRules = { onShowRules(true) },
                                onOpenRecords = { onShowRecords(true) }
                            )
                            StatsGrid(state = state, compact = true)
                            ProgressAndStreakBar(state = state)
                            DifficultySelector(
                                selected = state.difficulty,
                                onSelected = onDifficultySelected
                            )
                            ActionButtonsRow(
                                onNewGame = onNewGame,
                                onRestart = onRestart
                            )
                            FooterHintCard(
                                state = state,
                                onClick = { onShowRules(true) }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            CardBoardGrid(
                                cards = state.cards,
                                columns = state.difficulty.landscapeColumns,
                                rows = state.difficulty.landscapeRows,
                                onCardClick = { id ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCardClick(id)
                                }
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 620.dp)
                            .fillMaxSize()
                            .align(Alignment.Center),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HeaderSection(
                            isMuted = state.isMuted,
                            onToggleMute = onToggleMute,
                            onOpenRules = { onShowRules(true) },
                            onOpenRecords = { onShowRecords(true) }
                        )

                        StatsGrid(state = state, compact = false)

                        ProgressAndStreakBar(state = state)

                        DifficultySelector(
                            selected = state.difficulty,
                            onSelected = onDifficultySelected
                        )

                        ActionButtonsRow(
                            onNewGame = onNewGame,
                            onRestart = onRestart
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CardBoardGrid(
                                cards = state.cards,
                                columns = state.difficulty.portraitColumns,
                                rows = state.difficulty.portraitRows,
                                onCardClick = { id ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCardClick(id)
                                }
                            )
                        }

                        FooterHintCard(
                            state = state,
                            onClick = { onShowRules(true) }
                        )
                    }
                }
            }
        }

        VictoryOverlay(
            state = state,
            onPlayAgain = onNewGame,
            onViewRecords = { onShowRecords(true) }
        )

        if (state.showRulesSheet) {
            RulesBottomSheet(onDismiss = { onShowRules(false) })
        }

        if (state.showRecordsSheet) {
            RecordsBottomSheet(
                bestRecords = state.bestRecords,
                onResetRecords = onResetRecords,
                onDismiss = { onShowRecords(false) }
            )
        }
    }
}

@Composable
private fun HeaderSection(
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenRecords: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.game_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.game_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            FilledTonalIconButton(
                onClick = onToggleMute,
                modifier = Modifier.testTag("sound_toggle_button"),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Icon(
                    imageVector = if (isMuted) {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    },
                    contentDescription = stringResource(
                        if (isMuted) R.string.cd_sound_off else R.string.cd_sound_on
                    ),
                    modifier = Modifier.size(22.dp)
                )
            }

            FilledTonalIconButton(
                onClick = onOpenRecords,
                modifier = Modifier.testTag("records_button"),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = stringResource(R.string.cd_records),
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
            }

            FilledTonalIconButton(
                onClick = onOpenRules,
                modifier = Modifier.testTag("rules_button"),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.HelpOutline,
                    contentDescription = stringResource(R.string.cd_rules),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun StatsGrid(state: GameUiState, compact: Boolean) {
    val bestTimeText = state.currentBestRecord.bestTimeSeconds?.let {
        formatElapsedTime(it)
    } ?: "--:--"

    if (compact) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill(
                    icon = Icons.Rounded.Timer,
                    label = stringResource(R.string.label_timer),
                    value = formatElapsedTime(state.elapsedSeconds),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f).testTag("stat_timer")
                )
                StatPill(
                    icon = Icons.Rounded.TouchApp,
                    label = stringResource(R.string.label_moves),
                    value = state.moves.toString(),
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f).testTag("stat_moves")
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill(
                    icon = Icons.Rounded.AutoAwesome,
                    label = stringResource(R.string.label_score),
                    value = state.totalScore.toString(),
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f).testTag("stat_score")
                )
                StatPill(
                    icon = Icons.Rounded.EmojiEvents,
                    label = stringResource(R.string.label_best_time),
                    value = bestTimeText,
                    tint = LocalMemoryMatchColors.current.goldHighlight,
                    modifier = Modifier.weight(1f).testTag("stat_best_time")
                )
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatPill(
                icon = Icons.Rounded.Timer,
                label = stringResource(R.string.label_timer),
                value = formatElapsedTime(state.elapsedSeconds),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f).testTag("stat_timer")
            )
            StatPill(
                icon = Icons.Rounded.TouchApp,
                label = stringResource(R.string.label_moves),
                value = state.moves.toString(),
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f).testTag("stat_moves")
            )
            StatPill(
                icon = Icons.Rounded.AutoAwesome,
                label = stringResource(R.string.label_score),
                value = state.totalScore.toString(),
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f).testTag("stat_score")
            )
            StatPill(
                icon = Icons.Rounded.EmojiEvents,
                label = stringResource(R.string.label_best_time),
                value = bestTimeText,
                tint = LocalMemoryMatchColors.current.goldHighlight,
                modifier = Modifier.weight(1f).testTag("stat_best_time")
            )
        }
    }
}

@Composable
private fun StatPill(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ProgressAndStreakBar(state: GameUiState) {
    val progress = if (state.totalPairs > 0) {
        state.matchedPairs.toFloat() / state.totalPairs.toFloat()
    } else 0f

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "${stringResource(R.string.label_pairs)}: ${state.matchedPairs}/${state.totalPairs}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.tertiary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round
        )
        AnimatedVisibility(
            visible = state.comboStreak >= 2,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut()
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = LocalMemoryMatchColors.current.goldHighlight.copy(alpha = 0.2f)
            ) {
                Text(
                    text = stringResource(R.string.streak_badge, state.comboStreak),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = LocalMemoryMatchColors.current.goldHighlight,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun DifficultySelector(
    selected: Difficulty,
    onSelected: (Difficulty) -> Unit
) {
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier.fillMaxWidth()
    ) {
        Difficulty.entries.forEachIndexed { index, difficulty ->
            val label = when (difficulty) {
                Difficulty.EASY -> "${stringResource(R.string.difficulty_easy)} 4×3"
                Difficulty.MEDIUM -> "${stringResource(R.string.difficulty_medium)} 4×4"
                Difficulty.HARD -> "${stringResource(R.string.difficulty_hard)} 6×4"
            }
            SegmentedButton(
                selected = selected == difficulty,
                onClick = { onSelected(difficulty) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = Difficulty.entries.size
                ),
                modifier = Modifier.testTag("difficulty_${difficulty.name.lowercase()}"),
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    }
}

@Composable
private fun ActionButtonsRow(
    onNewGame: () -> Unit,
    onRestart: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = onNewGame,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("new_game_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.Shuffle,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.action_new_game),
                style = MaterialTheme.typography.labelLarge
            )
        }

        FilledTonalButton(
            onClick = onRestart,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("restart_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.action_restart),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun CardBoardGrid(
    cards: List<MemoryCard>,
    columns: Int,
    rows: Int,
    onCardClick: (Int) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val spacing = if (rows >= 6) 6.dp else 8.dp
        val availWidth = maxWidth - spacing * (columns - 1)
        val availHeight = maxHeight - spacing * (rows - 1)
        val rawCellW = availWidth / columns
        val rawCellH = availHeight / rows

        // Keep cards pleasantly proportioned (slightly taller or square, capped cleanly)
        val cellWidth = minOf(rawCellW, rawCellH * 0.92f).coerceAtLeast(48.dp)
        val cellHeight = minOf(rawCellH, cellWidth * 1.15f).coerceAtLeast(48.dp)

        Column(
            verticalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            for (r in 0 until rows) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (c in 0 until columns) {
                        val idx = r * columns + c
                        if (idx < cards.size) {
                            val card = cards[idx]
                            MemoryCardItem(
                                card = card,
                                onClick = { onCardClick(card.id) },
                                modifier = Modifier.size(width = cellWidth, height = cellHeight)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FooterHintCard(
    state: GameUiState,
    onClick: () -> Unit
) {
    val best = state.currentBestRecord
    val bestSummary = if (best.bestScore != null && best.bestTimeSeconds != null) {
        stringResource(R.string.footer_best_summary, best.bestScore, formatElapsedTime(best.bestTimeSeconds))
    } else {
        stringResource(R.string.instructions_hint)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("footer_hint_card"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.HelpOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = bestSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.action_how_to_play),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
