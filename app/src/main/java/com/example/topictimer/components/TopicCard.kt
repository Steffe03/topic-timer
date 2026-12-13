package com.example.topictimer.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.topictimer.ui.theme.Teal
import com.example.topictimer.ui.theme.TopicTimerTheme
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
    isDraggable: Boolean = false,
    onDismiss: () -> Unit = {},
    onClick: () -> Unit = {},
) {
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()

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

    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var dragRotation by remember { mutableFloatStateOf(0f) }

    val dragModifier = if (isDraggable) {
        Modifier.pointerInput(Unit) {
            detectDragGestures(
                onDragEnd = {
                    if (kotlin.math.abs(dragOffsetX) > 180f || dragOffsetY > 180f) {
                        coroutineScope.launch {
                            val targetX = if (dragOffsetX > 0) 1000f else -1000f
                            val targetRot = if (dragOffsetX > 0) 30f else -30f
                            launch { animX.animateTo(targetX, tween(200)) }
                            launch { animRotation.animateTo(targetRot, tween(200)) }
                            kotlinx.coroutines.delay(200.milliseconds)
                            onDismiss()
                        }
                    } else {
                        coroutineScope.launch {
                            dragOffsetX = 0f
                            dragOffsetY = 0f
                            dragRotation = 0f
                            launch { animX.animateTo(0f, tween(200, easing = FastOutSlowInEasing)) }
                            launch { animY.animateTo(0f, tween(200, easing = FastOutSlowInEasing)) }
                            launch { animRotation.animateTo(0f, tween(200, easing = FastOutSlowInEasing)) }
                        }
                    }
                },
                onDrag = { change, dragAmount ->
                    change.consume()
                    dragOffsetX += dragAmount.x
                    dragOffsetY += dragAmount.y
                    dragRotation = dragOffsetX * 0.05f
                    coroutineScope.launch {
                        animX.snapTo(dragOffsetX)
                        animY.snapTo(dragOffsetY)
                        animRotation.snapTo(dragRotation)
                    }
                }
            )
        }
    } else {
        Modifier
    }

    Card(
        onClick = onClick,
        enabled = finalAlpha.value > 0.5f,
        modifier = Modifier
            .offset(x = animatedTargetOffsetX)
            .height(170.dp)
            .aspectRatio(1f)
            .then(dragModifier)
            .graphicsLayer {
                this.translationX = animX.value
                this.translationY = animY.value
                this.rotationZ = animRotation.value
                this.alpha = finalAlpha.value
            },
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(topic, textAlign = TextAlign.Center)
            Box(
                modifier = Modifier
                    .width(130.dp)
                    .height(10.dp)
                    .background(color = Teal)
                    .align(Alignment.BottomCenter)
            )
        }
    }
}

@PreviewLightDark
@Composable
fun TopicCardPreview() {
    TopicTimerTheme {
        TopicCardAnimated(topic = "Example topic", targetOffsetX = 0.dp, targetAlpha = 1f)
    }
}
