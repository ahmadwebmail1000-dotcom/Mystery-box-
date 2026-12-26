package com.example.game

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.PrizeColor1000Coin
import com.example.ui.theme.PrizeColor100Coin
import com.example.ui.theme.PrizeColor10Coin
import com.example.ui.theme.PrizeColor150Coin
import com.example.ui.theme.PrizeColor15Coin
import com.example.ui.theme.PrizeColor1Coin
import com.example.ui.theme.PrizeColor300Coin
import com.example.ui.theme.PrizeColor30Coin
import com.example.ui.theme.PrizeColor500Coin
import com.example.ui.theme.PrizeColor50Coin
import com.example.ui.theme.PrizeColor5Coin
import com.example.ui.theme.PrizeColor700Coin
import com.example.ui.theme.PrizeColor800Coin
import com.example.ui.theme.PrizeColor8Coin
import com.example.ui.theme.PrizeColorTryAgain

@Immutable
data class Prize(
    val id: Int,
    val label: String,
    val coinValue: Int,
    val weight: Double,
    val color: Color,
) {
    val isTryAgain: Boolean get() = coinValue == 0
}

@Immutable
data class MysteryBoxTileState(
    val number: Int,
    val revealedPrize: Prize? = null,
    val isLastOpened: Boolean = false,
) {
    val isOpened: Boolean get() = revealedPrize != null
}

@Immutable
data class GameUiState(
    val boxes: List<MysteryBoxTileState>,
    val targetCount: Int = 1,
    val openedCount: Int = 0,
    val isCountLocked: Boolean = false,
    val totalCoins: Int = 0,
    val latestPrize: Prize? = null,
    val resetWaveId: Int = 0,
) {
    val totalBoxes: Int get() = boxes.size
    val allOpened: Boolean get() = openedCount >= totalBoxes
}

object PrizeCatalog {
    // Exact prizes, weights, and colors from mystery-boxes_e9ac3bd3.html
    val defaultPrizes: List<Prize> = listOf(
        Prize(id = 1, label = "15 Coin", coinValue = 15, weight = 92.0 / 6.0, color = PrizeColor15Coin),
        Prize(id = 2, label = "300 Coin", coinValue = 300, weight = 0.0, color = PrizeColor300Coin),
        Prize(id = 3, label = "5 Coin", coinValue = 5, weight = 92.0 / 6.0, color = PrizeColor5Coin),
        Prize(id = 4, label = "1000 Coin", coinValue = 1000, weight = 0.0, color = PrizeColor1000Coin),
        Prize(id = 5, label = "30 Coin", coinValue = 30, weight = 8.0, color = PrizeColor30Coin),
        Prize(id = 6, label = "50 Coin", coinValue = 50, weight = 0.0, color = PrizeColor50Coin),
        Prize(id = 7, label = "Try Again", coinValue = 0, weight = 92.0 / 6.0, color = PrizeColorTryAgain),
        Prize(id = 8, label = "700 Coin", coinValue = 700, weight = 0.0, color = PrizeColor700Coin),
        Prize(id = 9, label = "8 Coin", coinValue = 8, weight = 92.0 / 6.0, color = PrizeColor8Coin),
        Prize(id = 10, label = "100 Coin", coinValue = 100, weight = 0.0, color = PrizeColor100Coin),
        Prize(id = 11, label = "1 Coin", coinValue = 1, weight = 92.0 / 6.0, color = PrizeColor1Coin),
        Prize(id = 12, label = "500 Coin", coinValue = 500, weight = 0.0, color = PrizeColor500Coin),
        Prize(id = 13, label = "10 Coin", coinValue = 10, weight = 92.0 / 6.0, color = PrizeColor10Coin),
        Prize(id = 14, label = "150 Coin", coinValue = 150, weight = 0.0, color = PrizeColor150Coin),
        Prize(id = 15, label = "800 Coin", coinValue = 800, weight = 0.0, color = PrizeColor800Coin),
    )

    const val BOX_COUNT: Int = 15
}
