package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.MysteryBoxTileState
import com.example.game.Prize
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CrimsonAbyss
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldHighlight
import com.example.ui.theme.VelvetDark
import com.example.ui.theme.VelvetLight
import com.example.ui.theme.VelvetMid
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GiftBoxTile(
    tile: MysteryBoxTileState,
    index: Int,
    resetWaveId: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
    val tileShape = RoundedCornerShape(14.dp)

    // 3D open flip angle: 0° = closed face, 180° = revealed prize face
    val flipRotation = remember(tile.number) { Animatable(if (tile.isOpened) 180f else 0f) }
    val resetRotation = remember(tile.number) { Animatable(0f) }
    val resetScale = remember(tile.number) { Animatable(1f) }
    val resetAlpha = remember(tile.number) { Animatable(1f) }
    val popScale = remember(tile.number) { Animatable(1f) }

    // Trigger staggered flip-in animation matching animateReset() in HTML when resetWaveId increments
    LaunchedEffect(resetWaveId) {
        if (resetWaveId > 0) {
            flipRotation.snapTo(0f)
            popScale.snapTo(1f)
            resetRotation.snapTo(90f)
            resetScale.snapTo(0.4f)
            resetAlpha.snapTo(0f)

            delay(index * 45L)
            launch {
                resetAlpha.animateTo(1f, animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))
            }
            launch {
                resetRotation.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                )
            }
            launch {
                resetScale.animateTo(
                    targetValue = 1f,
                    animationSpec = keyframes {
                        durationMillis = 450
                        0.4f at 0
                        1.10f at 330 using FastOutSlowInEasing
                        1.0f at 450
                    },
                )
            }
        }
    }

    // Trigger crisp 3D flip + spring pop when opening a box
    LaunchedEffect(tile.isOpened) {
        if (tile.isOpened && flipRotation.value < 90f) {
            launch {
                flipRotation.animateTo(
                    targetValue = 180f,
                    animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                )
            }
            launch {
                popScale.animateTo(
                    targetValue = 1.07f,
                    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                )
                popScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        } else if (!tile.isOpened && flipRotation.value > 0f) {
            flipRotation.snapTo(0f)
        }
    }

    // Subtle pulsing gold glow on the most recently opened box
    val infiniteTransition = rememberInfiniteTransition(label = "lastBoxGlow")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowPulse",
    )

    val boxDesc = if (tile.revealedPrize != null) {
        stringResource(R.string.box_opened_content_desc, tile.number, tile.revealedPrize.label)
    } else {
        stringResource(R.string.box_content_desc, tile.number)
    }

    val isShowingBack = flipRotation.value >= 90f
    val borderWidth = if (tile.isOpened) 2.5.dp else 2.dp
    val borderBrush = when {
        tile.isLastOpened -> Brush.linearGradient(listOf(RoyalGoldHighlight, IvoryCream, RoyalGold))
        tile.isOpened -> Brush.linearGradient(listOf(IvoryCream.copy(alpha = 0.9f), IvoryCream.copy(alpha = 0.65f)))
        else -> Brush.verticalGradient(listOf(RoyalGold.copy(alpha = 0.9f), BurnishedGold))
    }

    val shadowColor = when {
        tile.isLastOpened -> RoyalGold.copy(alpha = 0.85f * glowPulse)
        else -> Color.Black.copy(alpha = 0.55f)
    }
    val shadowElevation = if (tile.isLastOpened) 16.dp else 6.dp

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = flipRotation.value + resetRotation.value
                scaleX = popScale.value * resetScale.value
                scaleY = popScale.value * resetScale.value
                alpha = resetAlpha.value
                cameraDistance = 12f * density
            }
            .shadow(
                elevation = shadowElevation,
                shape = tileShape,
                ambientColor = shadowColor,
                spotColor = shadowColor,
            )
            .clip(tileShape)
            .border(width = borderWidth, brush = borderBrush, shape = tileShape)
            .semantics { contentDescription = boxDesc }
            .testTag("mystery_box_${tile.number}")
            .clickable(
                enabled = !tile.isOpened,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(color = RoyalGoldHighlight),
                onClick = onClick,
            ),
    ) {
        if (!isShowingBack) {
            ClosedBoxFace(boxNumber = tile.number)
        } else {
            val prize = tile.revealedPrize
            if (prize != null) {
                // Mirror horizontally so text reads forward after 180° Y rotation
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f },
                ) {
                    OpenedBoxFace(
                        prize = prize,
                        isLastOpened = tile.isLastOpened,
                        glowAlpha = glowPulse,
                    )
                }
            }
        }
    }
}

@Composable
private fun ClosedBoxFace(boxNumber: Int) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(VelvetLight, VelvetMid, VelvetDark),
                ),
            ),
    ) {
        // Subtle inner sheen & wrapped gift illustration drawn cleanly on Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft diagonal satin highlight across upper-left corner
            val sheenPath = Path().apply {
                moveTo(0f, 0f)
                lineTo(w * 0.72f, 0f)
                lineTo(0f, h * 0.68f)
                close()
            }
            drawPath(
                path = sheenPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.14f), Color.Transparent),
                    start = Offset.Zero,
                    end = Offset(w * 0.5f, h * 0.5f),
                ),
            )

            // Fine inner ornamental frame
            val inset = 4.dp.toPx()
            drawRoundRect(
                color = RoyalGold.copy(alpha = 0.28f),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2f, h - inset * 2f),
                cornerRadius = CornerRadius(10.dp.toPx()),
                style = Stroke(width = 1.dp.toPx()),
            )

            // Wrapped gift box silhouette centered comfortably inside the tile
            val boxSize = minOf(w, h) * 0.44f
            val cx = w * 0.52f
            val cy = h * 0.57f
            val boxLeft = cx - boxSize / 2f
            val boxTop = cy - boxSize * 0.36f
            val boxHeight = boxSize * 0.78f

            // Ground shadow under gift box
            drawOval(
                color = Color.Black.copy(alpha = 0.28f),
                topLeft = Offset(boxLeft - 2.dp.toPx(), boxTop + boxHeight - 3.dp.toPx()),
                size = Size(boxSize + 4.dp.toPx(), 6.dp.toPx()),
            )

            // Gift body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(RoyalGoldHighlight, RoyalGold, BurnishedGold),
                    startY = boxTop,
                    endY = boxTop + boxHeight,
                ),
                topLeft = Offset(boxLeft, boxTop + boxHeight * 0.22f),
                size = Size(boxSize, boxHeight * 0.78f),
                cornerRadius = CornerRadius(4.dp.toPx()),
            )

            // Gift lid slightly wider than body
            val lidExtra = boxSize * 0.10f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(RoyalGoldHighlight, RoyalGold),
                    startY = boxTop,
                    endY = boxTop + boxHeight * 0.28f,
                ),
                topLeft = Offset(boxLeft - lidExtra, boxTop),
                size = Size(boxSize + lidExtra * 2f, boxHeight * 0.26f),
                cornerRadius = CornerRadius(3.dp.toPx()),
            )

            // Crimson satin vertical ribbon
            val ribbonW = boxSize * 0.22f
            drawRect(
                color = VelvetLight,
                topLeft = Offset(cx - ribbonW / 2f, boxTop),
                size = Size(ribbonW, boxHeight),
            )

            // Golden bow loops on top of lid
            val bowSpan = boxSize * 0.34f
            val bowH = boxSize * 0.26f
            val leftBow = Path().apply {
                moveTo(cx, boxTop + 1.dp.toPx())
                cubicTo(
                    cx - bowSpan * 0.6f, boxTop - bowH,
                    cx - bowSpan * 1.15f, boxTop - bowH * 0.25f,
                    cx - bowSpan * 0.2f, boxTop + 1.dp.toPx(),
                )
                close()
            }
            val rightBow = Path().apply {
                moveTo(cx, boxTop + 1.dp.toPx())
                cubicTo(
                    cx + bowSpan * 0.6f, boxTop - bowH,
                    cx + bowSpan * 1.15f, boxTop - bowH * 0.25f,
                    cx + bowSpan * 0.2f, boxTop + 1.dp.toPx(),
                )
                close()
            }
            drawPath(leftBow, color = RoyalGoldHighlight)
            drawPath(rightBow, color = RoyalGold)
            drawCircle(
                color = VelvetLight,
                radius = ribbonW * 0.42f,
                center = Offset(cx, boxTop + 1.dp.toPx()),
            )
        }

        // Top-left box number medallion
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(6.dp)
                .background(
                    color = CrimsonAbyss.copy(alpha = 0.62f),
                    shape = CircleShape,
                )
                .border(
                    width = 1.dp,
                    color = RoyalGold.copy(alpha = 0.45f),
                    shape = CircleShape,
                )
                .padding(horizontal = 6.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = boxNumber.toString(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    color = RoyalGoldHighlight,
                    fontFeatureSettings = "tnum",
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun OpenedBoxFace(
    prize: Prize,
    isLastOpened: Boolean,
    glowAlpha: Float,
) {
    val darkerTint = Color(
        red = (prize.color.red * 0.72f).coerceIn(0f, 1f),
        green = (prize.color.green * 0.72f).coerceIn(0f, 1f),
        blue = (prize.color.blue * 0.72f).coerceIn(0f, 1f),
        alpha = 1f,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(prize.color, darkerTint),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle radial shimmer on the latest revealed tile
        if (isLastOpened) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            RoyalGoldHighlight.copy(alpha = 0.30f * glowAlpha),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = maxOf(size.width, size.height) * 0.75f,
                    ),
                    center = center,
                    radius = maxOf(size.width, size.height) * 0.75f,
                )
            }
        }

        // Top gloss lip
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.18f),
                        0.45f to Color.Transparent,
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = if (prize.isTryAgain) {
                    Icons.Rounded.Replay
                } else {
                    Icons.Rounded.MonetizationOn
                },
                contentDescription = null,
                tint = if (prize.isTryAgain) IvoryCream.copy(alpha = 0.85f) else RoyalGoldHighlight,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = prize.label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    lineHeight = 16.sp,
                    color = IvoryCream,
                    letterSpacing = 0.2.sp,
                ),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
