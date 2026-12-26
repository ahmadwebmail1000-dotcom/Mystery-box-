package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.game.GameUiState
import com.example.game.MysteryBoxTileState
import com.example.game.MysteryBoxViewModel
import com.example.ui.components.BoxCountStepper
import com.example.ui.components.GameTitleHeader
import com.example.ui.components.GiftBoxTile
import com.example.ui.components.HudStatsStrip
import com.example.ui.components.ResetButton
import com.example.ui.components.RoyalBackground
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.RoyalGold

@Composable
fun MysteryBoxesScreen(
    viewModel: MysteryBoxViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    RoyalBackground {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            val isWideScreen = maxWidth >= 680.dp && maxWidth > maxHeight

            if (isWideScreen) {
                LandscapeLayout(
                    uiState = uiState,
                    onDecreaseCount = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.decreaseTargetCount()
                    },
                    onIncreaseCount = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.increaseTargetCount()
                    },
                    onBoxClick = { boxNumber ->
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.openBox(boxNumber)
                    },
                    onReset = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.resetGame()
                    },
                )
            } else {
                PortraitLayout(
                    uiState = uiState,
                    availableHeight = maxHeight,
                    onDecreaseCount = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.decreaseTargetCount()
                    },
                    onIncreaseCount = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.increaseTargetCount()
                    },
                    onBoxClick = { boxNumber ->
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.openBox(boxNumber)
                    },
                    onReset = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.resetGame()
                    },
                )
            }
        }
    }
}

@Composable
private fun PortraitLayout(
    uiState: GameUiState,
    availableHeight: androidx.compose.ui.unit.Dp,
    onDecreaseCount: () -> Unit,
    onIncreaseCount: () -> Unit,
    onBoxClick: (Int) -> Unit,
    onReset: () -> Unit,
) {
    val isVeryShortScreen = availableHeight < 640.dp
    val scrollModifier = if (isVeryShortScreen) {
        Modifier.verticalScroll(rememberScrollState())
    } else {
        Modifier
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(scrollModifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (isVeryShortScreen) Arrangement.spacedBy(12.dp) else Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GameTitleHeader()

            HudStatsStrip(
                totalCoins = uiState.totalCoins,
                openedCount = uiState.openedCount,
                totalBoxes = uiState.totalBoxes,
                latestPrize = uiState.latestPrize,
            )

            BoxCountStepper(
                targetCount = uiState.targetCount,
                maxCount = uiState.totalBoxes,
                isLocked = uiState.isCountLocked,
                onDecrease = onDecreaseCount,
                onIncrease = onIncreaseCount,
            )
        }

        // Spacious 3×5 grid of mystery boxes filling the center comfortably
        MysteryBoxGrid(
            boxes = uiState.boxes,
            resetWaveId = uiState.resetWaveId,
            onBoxClick = onBoxClick,
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .then(
                    if (isVeryShortScreen) {
                        Modifier.padding(vertical = 4.dp)
                    } else {
                        Modifier
                            .weight(1f)
                            .padding(vertical = 12.dp)
                    },
                ),
            useWeightedRowHeight = !isVeryShortScreen,
        )

        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = if (uiState.allOpened) {
                    stringResource(R.string.all_opened_hint)
                } else {
                    stringResource(R.string.tap_hint)
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = if (uiState.allOpened) RoyalGold else IvoryMuted.copy(alpha = 0.85f),
                ),
                textAlign = TextAlign.Center,
            )

            ResetButton(
                onClick = onReset,
                modifier = Modifier.widthIn(max = 260.dp).fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LandscapeLayout(
    uiState: GameUiState,
    onDecreaseCount: () -> Unit,
    onIncreaseCount: () -> Unit,
    onBoxClick: (Int) -> Unit,
    onReset: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left control pane
        Column(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            GameTitleHeader()
            Spacer(modifier = Modifier.height(16.dp))
            HudStatsStrip(
                totalCoins = uiState.totalCoins,
                openedCount = uiState.openedCount,
                totalBoxes = uiState.totalBoxes,
                latestPrize = uiState.latestPrize,
            )
            Spacer(modifier = Modifier.height(14.dp))
            BoxCountStepper(
                targetCount = uiState.targetCount,
                maxCount = uiState.totalBoxes,
                isLocked = uiState.isCountLocked,
                onDecrease = onDecreaseCount,
                onIncrease = onIncreaseCount,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (uiState.allOpened) {
                    stringResource(R.string.all_opened_hint)
                } else {
                    stringResource(R.string.tap_hint)
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = if (uiState.allOpened) RoyalGold else IvoryMuted.copy(alpha = 0.85f),
                ),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(14.dp))
            ResetButton(
                onClick = onReset,
                modifier = Modifier.widthIn(max = 260.dp).fillMaxWidth(),
            )
        }

        // Right 3×5 game board pane
        MysteryBoxGrid(
            boxes = uiState.boxes,
            resetWaveId = uiState.resetWaveId,
            onBoxClick = onBoxClick,
            modifier = Modifier
                .weight(1.25f)
                .fillMaxHeight()
                .padding(vertical = 4.dp),
            useWeightedRowHeight = true,
        )
    }
}

@Composable
private fun MysteryBoxGrid(
    boxes: List<MysteryBoxTileState>,
    resetWaveId: Int,
    onBoxClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    useWeightedRowHeight: Boolean = true,
) {
    val rows = boxes.chunked(3)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        rows.forEachIndexed { rowIndex, rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (useWeightedRowHeight) Modifier.weight(1f) else Modifier),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                rowItems.forEachIndexed { colIndex, tile ->
                    val globalIndex = rowIndex * 3 + colIndex
                    GiftBoxTile(
                        tile = tile,
                        index = globalIndex,
                        resetWaveId = resetWaveId,
                        onClick = { onBoxClick(tile.number) },
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (useWeightedRowHeight) {
                                    Modifier.fillMaxHeight()
                                } else {
                                    Modifier.aspectRatio(1.25f)
                                },
                            ),
                    )
                }
            }
        }
    }
}
