package com.example.phoneshopsm.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.phoneshopsm.theme.ThemeCard

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    ThemeCard(modifier = modifier) {
        Box(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}
