package com.example.topictimer.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.launch

@Composable
fun TopicCardAnimated(
    topic: String,
    offsetX: Int,
    offsetY: Int,
    rotation: Float,
    duration: Int = 500,
    onClick: () -> Unit = {}
) {
    val density = LocalDensity.current

    val offsetX = with(density) { (offsetX).dp.toPx() }
    val offsetY = with(density) { (offsetY).dp.toPx() }

    val rotationZ = remember { Animatable(rotation) }
    val translationX = remember { Animatable(offsetX) }
    val translationY = remember { Animatable(0f) }
    val modifier = Modifier.height(170.dp).aspectRatio(1f)

    LaunchedEffect(Unit) {
        launch {
            rotationZ.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = duration
                    (rotation) at 0
                    0f at duration
                }
            )
        }

        launch {
            translationX.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = duration
                    (offsetX) at 0
                    0f at duration
                }
            )
        }

        launch {
            translationY.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = duration
                    0f at 0
                    (offsetY) at duration/2
                    0f at duration
                }
            )
        }
    }

    Card(
        onClick = onClick,
        modifier = modifier.graphicsLayer {
            this.translationX = translationX.value
            this.translationY = translationY.value
            this.rotationZ = rotationZ.value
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