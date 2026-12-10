package com.example.topictimer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.style.TextDecoration

@Composable
fun appLinkStyles(): TextLinkStyles {
    val primary = MaterialTheme.colorScheme.primary
    return TextLinkStyles(
        style = SpanStyle(
            color = primary,
            textDecoration = TextDecoration.Underline
        ),
        pressedStyle = SpanStyle(
            color = primary.copy(alpha = 0.5f),
            textDecoration = TextDecoration.Underline
        )
    )
}
