package com.example.phoneshopsm.ui.components

import androidx.compose.runtime.Composable
import com.example.phoneshopsm.theme.ThemeBackground

@Composable
fun GlassBackground(content: @Composable () -> Unit) {
    ThemeBackground {
        content()
    }
}
