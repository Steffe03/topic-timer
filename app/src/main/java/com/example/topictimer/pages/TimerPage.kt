package com.example.topictimer.pages

import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.topictimer.AppViewModel
import com.example.topictimer.R
import com.example.topictimer.ui.theme.TopicTimerTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TimerPage(onBack: () -> Unit, appViewModel: AppViewModel? = null) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val fillProgress = remember { Animatable(0f) }
    var outOfTime by remember { mutableStateOf(false) }

    var job by remember { mutableStateOf<Job?>(null) }
    val mediaBuzzer = if (appViewModel != null) MediaPlayer.create(context, R.raw.buzzer) else null  // Preview doesn't support MediaPlayer
    val mediaDing = if (appViewModel != null) MediaPlayer.create(context, R.raw.ding) else null
    val vibrator = context.getSystemService(Vibrator::class.java)
    // Ignore system animation speed so the animation matches with the timer
    val fullSpeedMotionScale = object : MotionDurationScale {
        override val scaleFactor: Float = 1f
    }
    val turnDuration = 10000L  // Timer duration

    fun nextTurn() {
        job?.cancel()

        job = scope.launch {
            if (mediaDing?.isPlaying == true) {
                mediaDing.seekTo(0)
            }
            mediaDing?.start()
            outOfTime = false
            fillProgress.snapTo(0f)

            val animJob = launch {
                withContext(fullSpeedMotionScale) {
                    fillProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = turnDuration.toInt(),
                            easing = LinearEasing
                        )
                    )
                }
            }

            delay(turnDuration.milliseconds)

            animJob.cancel()
            outOfTime = true
            mediaBuzzer?.start()
            vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 400, 100, 400), -1))
            delay(1000.milliseconds)
            onBack()
        }

    }

    LaunchedEffect(Unit) {
        nextTurn()
    }

    val interactionSource = remember { MutableInteractionSource() }
    val theme = MaterialTheme.colorScheme

    if (!outOfTime) {
        val topicText = if (appViewModel != null) {
            "${appViewModel.topic1}\n\n${appViewModel.topic2}"
        } else {
            "Esimerkkiaihe 1\n\nEsimerkkiaihe 2"
        }

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) {
                    nextTurn()
                },
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // Uncovered text layer (default theme colors)
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = topicText,
                        color = theme.onSurface,
                        modifier = Modifier.padding(bottom = 64.dp),
                        textAlign = TextAlign.Center
                    )
                }

                // Covered text layer (primary background with onPrimary text, clipped to the rising rectangle)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithContent {
                            val fillHeight = size.height * fillProgress.value
                            clipRect(
                                left = 0f,
                                top = size.height - fillHeight,
                                right = size.width,
                                bottom = size.height
                            ) {
                                this@drawWithContent.drawContent()
                            }
                        }
                        .background(theme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = topicText,
                            color = theme.onPrimary,
                            modifier = Modifier.padding(bottom = 64.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(theme.error),
            contentAlignment = Alignment.Center
        ) {
            Text("Time's up!", color = Color.White, fontSize = 64.sp, textAlign = TextAlign.Center)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@PreviewLightDark
@Composable
fun TimerPagePreview() {
    TopicTimerTheme {
        TimerPage({})
    }
}