package com.example.topictimer.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun TopicCardAnimated(
    topic: String,
    targetOffsetX: Dp,
    targetAlpha: Float = 1f,
    incomingOffsetX: Dp? = null,
    incomingOffsetY: Dp? = null,
    incomingRotation: Float? = null,
    outgoingOffsetY: Dp? = null,
    outgoingRotation: Float? = null,
    duration: Int = 300,
    onClick: () -> Unit = {},
) {
    val density = LocalDensity.current

    val incomingXPx = with(density) { incomingOffsetX?.toPx() ?: 0f }
    val incomingYPx = with(density) { incomingOffsetY?.toPx() ?: 0f }

    val animX = remember(incomingOffsetX) { Animatable(incomingXPx) }
    val animY = remember(incomingOffsetY) { Animatable(0f) }
    val animRotation = remember(incomingRotation) { Animatable(incomingRotation ?: 0f) }

    LaunchedEffect(incomingOffsetX, incomingOffsetY, incomingRotation) {
        if (incomingOffsetX != null) {
            launch {
                animX.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = 500
                        incomingXPx at 0
                        0f at 500
                    }
                )
            }
        }
        if (incomingOffsetY != null) {
            launch {
                animY.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = 500
                        0f at 0
                        incomingYPx at 250
                        0f at 500
                    }
                )
            }
        }
        if (incomingRotation != null) {
            launch {
                animRotation.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = 500
                        incomingRotation at 0
                        0f at 500
                    }
                )
            }
        }
    }

    val finalAlpha = remember { Animatable(targetAlpha) }
    var hasInitialized by remember { mutableStateOf(false) }

    LaunchedEffect(targetAlpha) {
        if (!hasInitialized) {
            hasInitialized = true
            finalAlpha.snapTo(targetAlpha)
            return@LaunchedEffect
        }

        if (targetAlpha == 0f && outgoingOffsetY != null) {
            val fallY = with(density) { outgoingOffsetY.toPx() }
            val rot = outgoingRotation ?: 15f

            launch {
                animY.animateTo(
                    targetValue = fallY,
                    animationSpec = tween(durationMillis = 400, easing = FastOutLinearInEasing)
                )
            }
            launch {
                animRotation.animateTo(
                    targetValue = rot,
                    animationSpec = tween(durationMillis = 400)
                )
            }
            kotlinx.coroutines.delay(400.milliseconds)
            finalAlpha.animateTo(0f, animationSpec = tween(0))
        } else {
            finalAlpha.snapTo(targetAlpha)
        }
    }

    val animatedTargetOffsetX by animateDpAsState(
        targetValue = targetOffsetX,
        animationSpec = tween(durationMillis = duration),
        label = "targetOffsetX"
    )

    Card(
        onClick = onClick,
        enabled = finalAlpha.value > 0.5f,
        modifier = Modifier
            .offset(x = animatedTargetOffsetX)
            .height(170.dp)
            .aspectRatio(1f)
            .graphicsLayer {
                this.translationX = animX.value
                this.translationY = animY.value
                this.rotationZ = animRotation.value
                this.alpha = finalAlpha.value
            }
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(topic, textAlign = TextAlign.Center)
        }
    }
}
