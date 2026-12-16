package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MemoryCard
import com.example.ui.theme.LocalMemoryMatchColors
import kotlin.math.roundToInt

@Composable
fun MemoryCardItem(
    card: MemoryCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extColors = LocalMemoryMatchColors.current
    val isRevealed = card.isFaceUp || card.isMatched
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val rotation by animateFloatAsState(
        targetValue = if (isRevealed) 180f else 0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "card_flip_rotation"
    )

    val matchScale = remember { Animatable(1f) }
    LaunchedEffect(card.isMatched) {
        if (card.isMatched) {
            matchScale.animateTo(1.08f, spring(stiffness = Spring.StiffnessMedium))
            matchScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        } else {
            matchScale.snapTo(1f)
        }
    }

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(card.isMismatching) {
        if (card.isMismatching) {
            val offsets = listOf(-14f, 14f, -10f, 10f, -5f, 0f)
            for (target in offsets) {
                shakeOffset.animateTo(target, tween(durationMillis = 45))
            }
        } else {
            shakeOffset.snapTo(0f)
        }
    }

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !isRevealed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "card_press_scale"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            card.isMatched -> extColors.cardMatchedBorder
            card.isMismatching -> extColors.cardMismatchBorder
            isRevealed -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            else -> Color.White.copy(alpha = 0.22f)
        },
        animationSpec = tween(220),
        label = "card_border_color"
    )

    val description = when {
        card.isMatched -> stringResource(R.string.cd_card_matched, card.label)
        card.isFaceUp -> stringResource(R.string.cd_card_revealed, card.label)
        else -> stringResource(R.string.cd_card_hidden)
    }

    val density = LocalDensity.current.density
    val shape = RoundedCornerShape(16.dp)

    Surface(
        modifier = modifier
            .testTag("card_${card.id}")
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
                scaleX = matchScale.value * pressScale
                scaleY = matchScale.value * pressScale
            }
            .clip(shape)
            .clickable(
                enabled = !isRevealed,
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = description },
        shape = shape,
        shadowElevation = if (card.isMatched) 2.dp else if (isRevealed) 6.dp else 5.dp,
        border = BorderStroke(if (card.isMatched || card.isMismatching) 2.5.dp else 1.5.dp, borderColor),
        color = Color.Transparent
    ) {
        if (rotation <= 90f) {
            CardBackDesign(
                startColor = extColors.cardBackStart,
                endColor = extColors.cardBackEnd,
                accentCyan = extColors.cyanSpark,
                accentGold = extColors.goldHighlight
            )
        } else {
            CardFrontDesign(
                emoji = card.emoji,
                isMatched = card.isMatched,
                isMismatching = card.isMismatching,
                faceBackground = if (card.isMatched) extColors.cardMatchedBackground else extColors.cardFaceBackground,
                matchedColor = extColors.cardMatchedBorder
            )
        }
    }
}

@Composable
private fun CardBackDesign(
    startColor: Color,
    endColor: Color,
    accentCyan: Color,
    accentGold: Color
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(startColor, endColor)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val inset = size.minDimension * 0.1f
            drawRoundRect(
                color = Color.White.copy(alpha = 0.22f),
                topLeft = Offset(inset, inset),
                size = Size(size.width - inset * 2f, size.height - inset * 2f),
                cornerRadius = CornerRadius(size.minDimension * 0.12f),
                style = Stroke(width = 1.5.dp.toPx())
            )

            val cx = size.width / 2f
            val cy = size.height / 2f
            val rOuter = size.minDimension * 0.24f
            val rInner = rOuter * 0.38f

            // Subtle diamond frame
            val diamondPath = Path().apply {
                moveTo(cx, cy - rOuter * 1.25f)
                lineTo(cx + rOuter * 1.25f, cy)
                lineTo(cx, cy + rOuter * 1.25f)
                lineTo(cx - rOuter * 1.25f, cy)
                close()
            }
            drawPath(
                path = diamondPath,
                color = accentCyan.copy(alpha = 0.32f),
                style = Stroke(width = 1.8.dp.toPx())
            )

            // Four-point star center emblem
            val starPath = Path().apply {
                moveTo(cx, cy - rOuter)
                lineTo(cx + rInner, cy - rInner)
                lineTo(cx + rOuter, cy)
                lineTo(cx + rInner, cy + rInner)
                lineTo(cx, cy + rOuter)
                lineTo(cx - rInner, cy + rInner)
                lineTo(cx - rOuter, cy)
                lineTo(cx - rInner, cy - rInner)
                close()
            }
            drawPath(
                path = starPath,
                color = accentGold.copy(alpha = 0.88f)
            )

            // Corner dots
            val dotOffset = inset * 1.75f
            val dotRadius = (size.minDimension * 0.032f).coerceAtLeast(2.dp.toPx())
            val corners = listOf(
                Offset(dotOffset, dotOffset),
                Offset(size.width - dotOffset, dotOffset),
                Offset(dotOffset, size.height - dotOffset),
                Offset(size.width - dotOffset, size.height - dotOffset)
            )
            corners.forEach { pt ->
                drawCircle(color = Color.White.copy(alpha = 0.38f), radius = dotRadius, center = pt)
            }
        }
    }
}

@Composable
private fun CardFrontDesign(
    emoji: String,
    isMatched: Boolean,
    isMismatching: Boolean,
    faceBackground: Color,
    matchedColor: Color
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { rotationY = 180f }
            .background(
                color = if (isMismatching) Color(0xFFFFF1F2) else faceBackground
            )
            .padding(4.dp)
    ) {
        val emojiFontSize = (minOf(maxWidth, maxHeight).value * 0.50f).coerceIn(22f, 52f).sp
        Text(
            text = emoji,
            fontSize = emojiFontSize,
            modifier = Modifier.align(Alignment.Center)
        )

        if (isMatched) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(matchedColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}
