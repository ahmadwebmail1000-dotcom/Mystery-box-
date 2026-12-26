package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CrimsonAbyss
import com.example.ui.theme.CrimsonCore
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldHighlight
import kotlin.math.sin

private data class AmbientSpeck(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val alpha: Float,
    val isHighlight: Boolean,
)

@Composable
fun RoyalBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    // Deterministic royal velvet starlight flecks so composition stays lightweight and stable
    val specks = remember {
        List(28) { i ->
            val seed = (i + 1) * 37.3
            AmbientSpeck(
                xFraction = ((sin(seed * 1.13) + 1.0) / 2.0).toFloat(),
                yFraction = ((sin(seed * 2.41 + 0.8) + 1.0) / 2.0).toFloat(),
                radiusDp = 1.2f + (i % 4) * 0.75f,
                alpha = 0.06f + (i % 5) * 0.028f,
                isHighlight = i % 3 == 0,
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.36f)
            val radius = maxOf(size.width, size.height) * 0.78f

            // Signature radial burgundy vignette matching the original HTML
            drawRect(color = CrimsonAbyss)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CrimsonCore,
                        Color(0xFF630A18),
                        CrimsonAbyss,
                    ),
                    center = center,
                    radius = radius,
                )
            )

            // Subtle warm golden center glow behind the mystery grid
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        RoyalGold.copy(alpha = 0.11f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = minOf(size.width, size.height) * 0.65f,
                ),
                center = center,
                radius = minOf(size.width, size.height) * 0.65f,
            )

            // Soft golden ambient flecks for velvet depth
            specks.forEach { speck ->
                val color = if (speck.isHighlight) RoyalGoldHighlight else RoyalGold
                drawCircle(
                    color = color.copy(alpha = speck.alpha),
                    radius = speck.radiusDp * density,
                    center = Offset(
                        x = size.width * speck.xFraction,
                        y = size.height * speck.yFraction,
                    ),
                )
            }
        }
        content()
    }
}
