package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.game.Prize
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CrimsonAbyss
import com.example.ui.theme.CrimsonCardBorder
import com.example.ui.theme.CrimsonSurface
import com.example.ui.theme.DeepBronze
import com.example.ui.theme.IvoryCream
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldHighlight

@Composable
fun GameTitleHeader(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.game_title),
            style = MaterialTheme.typography.displaySmall.copy(
                color = RoyalGold,
                fontSize = 28.sp,
                letterSpacing = 3.sp,
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(6.dp))
        // Ornamental gold rule framing a small diamond motif
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.widthIn(max = 220.dp).fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, RoyalGold.copy(alpha = 0.85f)),
                        ),
                    ),
            )
            Text(
                text = "◆",
                color = RoyalGoldHighlight,
                fontSize = 10.sp,
                modifier = Modifier.padding(horizontal = 10.dp),
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(RoyalGold.copy(alpha = 0.85f), Color.Transparent),
                        ),
                    ),
            )
        }
    }
}

@Composable
fun HudStatsStrip(
    totalCoins: Int,
    openedCount: Int,
    totalBoxes: Int,
    latestPrize: Prize?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatPillCard(
            icon = Icons.Rounded.MonetizationOn,
            iconTint = RoyalGoldHighlight,
            label = stringResource(R.string.stat_coins_label),
            value = totalCoins.toString(),
            modifier = Modifier.weight(1f),
        )
        StatPillCard(
            icon = Icons.Rounded.GridView,
            iconTint = RoyalGold,
            label = stringResource(R.string.stat_opened_label),
            value = stringResource(R.string.stat_opened_value, openedCount, totalBoxes),
            modifier = Modifier.weight(1f),
        )
        LatestPrizePill(
            latestPrize = latestPrize,
            modifier = Modifier.weight(1.25f),
        )
    }
}

@Composable
private fun StatPillCard(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CrimsonSurface.copy(alpha = 0.88f),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = CrimsonCardBorder.copy(alpha = 0.7f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = IvoryMuted,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            AnimatedContent(
                targetState = value,
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.85f)) togetherWith fadeOut(tween(120))
                },
                label = "statValue",
            ) { animatedValue ->
                Text(
                    text = animatedValue,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = IvoryCream,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun LatestPrizePill(
    latestPrize: Prize?,
    modifier: Modifier = Modifier,
) {
    val bgColor = latestPrize?.color?.copy(alpha = 0.92f) ?: CrimsonSurface.copy(alpha = 0.88f)
    val borderColor = if (latestPrize != null) RoyalGold.copy(alpha = 0.85f) else CrimsonCardBorder.copy(alpha = 0.7f)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = androidx.compose.foundation.BorderStroke(width = 1.dp, color = borderColor),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.latest_prize_label),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (latestPrize != null) IvoryCream.copy(alpha = 0.88f) else IvoryMuted,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(2.dp))
            AnimatedContent(
                targetState = latestPrize?.label ?: "—",
                transitionSpec = {
                    (fadeIn(tween(200)) + scaleIn(initialScale = 0.82f)) togetherWith fadeOut(tween(120))
                },
                label = "latestPrize",
            ) { labelText ->
                Text(
                    text = labelText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (latestPrize != null) IvoryCream else IvoryMuted,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun BoxCountStepper(
    targetCount: Int,
    maxCount: Int,
    isLocked: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val minusEnabled = !isLocked && targetCount > 1
    val plusEnabled = !isLocked && targetCount < maxCount

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CrimsonSurface.copy(alpha = 0.78f),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (isLocked) BurnishedGold.copy(alpha = 0.45f) else BurnishedGold.copy(alpha = 0.75f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.stepper_question),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = IvoryCream,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    textAlign = TextAlign.Center,
                )
                if (isLocked) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = stringResource(R.string.stepper_locked_hint),
                        tint = RoyalGold.copy(alpha = 0.75f),
                        modifier = Modifier.size(15.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                GoldCircleStepperButton(
                    icon = Icons.Rounded.Remove,
                    contentDesc = stringResource(R.string.action_decrease_count),
                    enabled = minusEnabled,
                    onClick = onDecrease,
                    testTag = "stepper_minus_button",
                )

                Box(
                    modifier = Modifier
                        .width(76.dp)
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = targetCount,
                        transitionSpec = {
                            (fadeIn(tween(150)) + scaleIn(initialScale = 0.85f)) togetherWith fadeOut(tween(100))
                        },
                        label = "targetCount",
                    ) { value ->
                        Text(
                            text = value.toString(),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = if (isLocked) IvoryMuted else RoyalGoldHighlight,
                                fontSize = 26.sp,
                                fontFeatureSettings = "tnum",
                            ),
                            modifier = Modifier.testTag("stepper_count_text"),
                        )
                    }
                }

                GoldCircleStepperButton(
                    icon = Icons.Rounded.Add,
                    contentDesc = stringResource(R.string.action_increase_count),
                    enabled = plusEnabled,
                    onClick = onIncrease,
                    testTag = "stepper_plus_button",
                )
            }
        }
    }
}

@Composable
private fun GoldCircleStepperButton(
    icon: ImageVector,
    contentDesc: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) 2.dp else 0.dp,
        animationSpec = tween(durationMillis = 70),
        label = "stepperPress",
    )

    Box(
        modifier = Modifier
            .size(48.dp)
            .alpha(if (enabled) 1f else 0.42f)
            .semantics { contentDescription = contentDesc }
            .testTag(testTag)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 26.dp, color = RoyalGoldHighlight),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Bronze depth ledge beneath circular gold button
        Box(
            modifier = Modifier
                .size(46.dp)
                .offset(y = 3.dp)
                .background(color = DeepBronze, shape = CircleShape),
        )
        Box(
            modifier = Modifier
                .size(46.dp)
                .offset(y = pressOffset)
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(RoyalGoldHighlight, RoyalGold, BurnishedGold),
                    ),
                )
                .border(
                    width = 1.dp,
                    color = IvoryCream.copy(alpha = 0.55f),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CrimsonAbyss,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
fun ResetButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = tween(durationMillis = 75),
        label = "resetPress",
    )
    val pillShape = RoundedCornerShape(40.dp)

    Box(
        modifier = modifier
            .height(60.dp)
            .widthIn(min = 216.dp)
            .testTag("reset_button")
            .clickable(
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(color = IvoryCream),
                onClick = onClick,
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        // 3D beveled bronze base matching box-shadow: 0 5px 0 #6b4406
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .offset(y = 5.dp)
                .shadow(elevation = 10.dp, shape = pillShape, ambientColor = Color.Black, spotColor = Color.Black)
                .background(color = DeepBronze, shape = pillShape),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .offset(y = pressOffset)
                .clip(pillShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(RoyalGoldHighlight, RoyalGold, BurnishedGold),
                    ),
                )
                .border(
                    width = 1.5.dp,
                    color = IvoryCream.copy(alpha = 0.6f),
                    shape = pillShape,
                )
                .padding(horizontal = 32.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                tint = CrimsonAbyss,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.action_reset),
                style = MaterialTheme.typography.labelLarge.copy(
                    color = CrimsonAbyss,
                    fontSize = 20.sp,
                    letterSpacing = 2.5.sp,
                ),
                maxLines = 1,
            )
        }
    }
}
