package com.example.topictimer.pages

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.topictimer.database.Topic
import com.example.topictimer.exampleTopics
import com.example.topictimer.ui.theme.TopicTimerTheme
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TopicsPage(onBack: () -> Unit, topics: List<Topic>, removeTopic: (Int) -> Unit) {
    Surface {
        Column (modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars)) {
            Box(
                modifier = Modifier.padding(start = 8.dp, top = 8.dp)
            ) {
                FilledTonalIconButton(
                    onClick = { onBack() },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = CardDefaults.cardColors().containerColor
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
            LazyColumn {
                items(topics) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(8.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(item.description, modifier = Modifier.fillMaxWidth(0.9F))
                            IconButton(onClick = { removeTopic(item.id) }) {Icon(Icons.Filled.Delete, contentDescription = "Delete topic")}
                        }
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@PreviewLightDark
@Composable
fun TopicsPagePreview() {
    TopicTimerTheme {
        TopicsPage({}, exampleTopics.map { topic -> Topic(description = topic, setId = 1) }, {})
    }
}