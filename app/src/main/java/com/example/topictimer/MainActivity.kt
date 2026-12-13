package com.example.topictimer

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.topictimer.ui.theme.TopicTimerTheme
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.composable
import androidx.navigation.compose.NavHost
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.topictimer.pages.TimerPage
import com.example.topictimer.pages.TopicSetsPage
import com.example.topictimer.pages.TopicsPage
import com.example.topictimer.pages.NewTopicsPage
import com.example.topictimer.components.TopicCardAnimated

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TopicTimerTheme(dynamicColor = true) {
                val navController = rememberNavController()
                val appViewModel: AppViewModel = viewModel()

                NavHost(
                    navController = navController,
                    startDestination = "home",
                ) {
                    composable("home") {
                        HomePage(
                            onOpenTimer = { navController.navigate("timer") },
                            onOpenTopicSetsPage = { navController.navigate("topicsets_page") },
                            topics = listOf(appViewModel.topic1, appViewModel.topic2),
                            getNextTopics = { appViewModel.getNextTopics() },
                            selectedTopic = appViewModel.selectedTopic,
                            setSelectedTopic = { topic -> appViewModel.selectedTopic = topic }
                        )
                    }
                    composable("timer") {
                        TimerPage(
                            onBack = { navController.popBackStack() },
                            topic1 = appViewModel.topic1,
                            topic2 = appViewModel.topic2
                        )
                    }
                    composable("topicsets_page") {
                        TopicSetsPage(
                            onBack = { navController.popBackStack() },
                            onOpenTopicsPage = { topicSetId -> navController.navigate("topics_page/$topicSetId") },
                            onOpenNewTopicsPage = { navController.navigate("new_topics_page") },
                            topicSets = appViewModel.getAllTopicSets().collectAsState(initial = emptyList()).value,
                            currentSetId = appViewModel.currentSetId.collectAsState().value,
                            setTopicSet = { setId -> appViewModel.setTopicSet(setId) },
                            removeTopicSet = { setId -> appViewModel.removeTopicSet(setId) }
                        )
                    }
                    composable("topics_page/{topicSetId}") { backStackEntry ->
                        val topicSetId = backStackEntry.arguments?.getString("topicSetId")?.toInt() ?: 0
                        TopicsPage(
                            onBack = { navController.popBackStack() },
                            topics = appViewModel.getTopicsForSet(topicSetId).collectAsState(initial = emptyList()).value,
                            removeTopic = { topicId -> appViewModel.removeTopic(topicId) }
                        )
                    }
                    composable("new_topics_page") {
                        NewTopicsPage(
                            onBack = { navController.popBackStack() },
                            apiKeySaved = appViewModel.apiKey.collectAsState().value != null,
                            saveApiKey = { apiKey -> appViewModel.saveApiKey(apiKey) },
                            clearApiKey = { appViewModel.clearApiKey() },
                            askGemini = { prompt, setName -> appViewModel.askGemini(prompt, setName) }
                        )
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomePage(onOpenTimer: () -> Unit = {}, onOpenTopicSetsPage: () -> Unit = {}, topics: List<String>, getNextTopics: () -> Unit, selectedTopic: Int, setSelectedTopic: (Int) -> Unit) {
    val haptic = LocalHapticFeedback.current
    var isSelectingTopic by remember { mutableStateOf(false) }

    Surface {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(16.dp).windowInsetsPadding(WindowInsets.systemBars),  // Keep content below phone's status bar
            ) {
                Button(
                    onClick = { onOpenTopicSetsPage() },
                    enabled = !isSelectingTopic,
                ) {
                    Icon(imageVector = Icons.Outlined.EditNote, contentDescription = "Topic sets")
                }
            }
            Box (
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Button(
                    onClick = {
                        onOpenTimer()
                    },
                    enabled = !isSelectingTopic,
                    modifier = Modifier.padding(bottom = 64.dp).size(128.dp),
                ) {
                    Icon(Icons.Outlined.Timer, contentDescription = "Aloita", modifier = Modifier.size(64.dp))
                }
            }
            Column(
                Modifier.fillMaxSize().padding(bottom = 100.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(space = 32.dp, alignment = Alignment.Bottom)
            ) {
                if (isSelectingTopic || selectedTopic != 2) {
                    key(topics) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            val targetOffset0 = if (selectedTopic == 0 && !isSelectingTopic) 0.dp else (-93).dp
                            val targetAlpha0 = if (selectedTopic == 1 && !isSelectingTopic) 0f else 1f

                            val targetOffset1 = if (selectedTopic == 1 && !isSelectingTopic) 0.dp else 93.dp
                            val targetAlpha1 = if (selectedTopic == 0 && !isSelectingTopic) 0f else 1f

                            TopicCardAnimated(
                                topic = topics[0],
                                targetOffsetX = targetOffset0,
                                targetAlpha = targetAlpha0,
                                incomingOffsetX = if (isSelectingTopic) (-400).dp else null,
                                incomingOffsetY = if (isSelectingTopic) (-100).dp else null,
                                incomingRotation = if (isSelectingTopic) -180f else null,
                                outgoingOffsetY = 800.dp,
                                outgoingRotation = 15f,
                                duration = 200,
                                isDraggable = (selectedTopic != 2 && !isSelectingTopic),
                                onDismiss = {
                                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                    getNextTopics()
                                    isSelectingTopic = true
                                },
                                onClick = {
                                    if (isSelectingTopic) {
                                        setSelectedTopic(0)
                                        isSelectingTopic = false
                                    }
                                }
                            )

                            TopicCardAnimated(
                                topic = topics[1],
                                targetOffsetX = targetOffset1,
                                targetAlpha = targetAlpha1,
                                incomingOffsetX = if (isSelectingTopic) 400.dp else null,
                                incomingOffsetY = if (isSelectingTopic) (-100).dp else null,
                                incomingRotation = if (isSelectingTopic) 180f else null,
                                outgoingOffsetY = 800.dp,
                                outgoingRotation = -15f,
                                duration = 200,
                                isDraggable = (selectedTopic != 2 && !isSelectingTopic),
                                onDismiss = {
                                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                    getNextTopics()
                                    isSelectingTopic = true
                                },
                                onClick = {
                                    if (isSelectingTopic) {
                                        setSelectedTopic(1)
                                        isSelectingTopic = false
                                    }
                                }
                            )
                        }
                    }
                } else {
                    TopicCardAnimated(
                        topic = "Swipe to get a topic",
                        targetOffsetX = 0.dp,
                        targetAlpha = 1f,
                        isDraggable = true,
                        onDismiss = {
                            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                            getNextTopics()
                            isSelectingTopic = true
                        },
                        onClick = {}
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@PreviewLightDark
@Composable
fun GreetingPreview() {
    TopicTimerTheme {
        HomePage({}, {}, listOf("Example topic 1", "Example topic 2"), {}, 1, {})
    }
}