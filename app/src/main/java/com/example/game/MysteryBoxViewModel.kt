package com.example.game

import androidx.lifecycle.ViewModel
import java.security.SecureRandom
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MysteryBoxViewModel : ViewModel() {

    private val secureRandom = SecureRandom()
    private val remainingPrizes: MutableList<Prize> = PrizeCatalog.defaultPrizes.toMutableList()

    private val _uiState = MutableStateFlow(
        GameUiState(
            boxes = createClosedBoxes(),
            targetCount = 1,
            openedCount = 0,
            isCountLocked = false,
            totalCoins = 0,
            latestPrize = null,
            resetWaveId = 0,
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun decreaseTargetCount() {
        _uiState.update { state ->
            if (state.isCountLocked || state.targetCount <= 1) return@update state
            state.copy(targetCount = state.targetCount - 1)
        }
    }

    fun increaseTargetCount() {
        _uiState.update { state ->
            if (state.isCountLocked || state.targetCount >= PrizeCatalog.BOX_COUNT) return@update state
            state.copy(targetCount = state.targetCount + 1)
        }
    }

    fun openBox(boxNumber: Int) {
        val currentState = _uiState.value
        val targetIndex = boxNumber - 1
        if (targetIndex !in currentState.boxes.indices) return
        if (currentState.boxes[targetIndex].isOpened) return
        if (remainingPrizes.isEmpty()) return

        val drawnPrize = takePrize(
            openedCount = currentState.openedCount,
            targetCount = currentState.targetCount,
        )

        _uiState.update { state ->
            val updatedBoxes = state.boxes.map { box ->
                when (box.number) {
                    boxNumber -> box.copy(revealedPrize = drawnPrize, isLastOpened = true)
                    else -> if (box.isLastOpened) box.copy(isLastOpened = false) else box
                }
            }
            state.copy(
                boxes = updatedBoxes,
                openedCount = state.openedCount + 1,
                isCountLocked = true,
                totalCoins = state.totalCoins + drawnPrize.coinValue,
                latestPrize = drawnPrize,
            )
        }
    }

    fun resetGame() {
        remainingPrizes.clear()
        remainingPrizes.addAll(PrizeCatalog.defaultPrizes)

        _uiState.update { state ->
            state.copy(
                boxes = createClosedBoxes(),
                openedCount = 0,
                isCountLocked = false,
                totalCoins = 0,
                latestPrize = null,
                resetWaveId = state.resetWaveId + 1,
            )
        }
    }

    /**
     * Faithfully replicates the HTML weighted draw rule:
     * For the first [targetCount] opens (while weighted prizes remain), sample proportional to weight.
     * After that, draw uniformly from all remaining prizes.
     */
    private fun takePrize(openedCount: Int, targetCount: Int): Prize {
        val weightedPool = remainingPrizes.filter { it.weight > 0.0 }
        val useWeighted = openedCount < targetCount && weightedPool.isNotEmpty()
        val pool = if (useWeighted) weightedPool else remainingPrizes

        val totalWeight = pool.sumOf { if (useWeighted) it.weight else 1.0 }
        var threshold = secureRandom.nextDouble() * totalWeight

        var selected = pool.last()
        for (candidate in pool) {
            threshold -= if (useWeighted) candidate.weight else 1.0
            if (threshold < 0.0) {
                selected = candidate
                break
            }
        }

        remainingPrizes.remove(selected)
        return selected
    }

    private fun createClosedBoxes(): List<MysteryBoxTileState> {
        return List(PrizeCatalog.BOX_COUNT) { index ->
            MysteryBoxTileState(number = index + 1)
        }
    }
}
