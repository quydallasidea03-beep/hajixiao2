package com.hajixiao.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    onStartFloating: () -> Unit,
    onStopFloating: () -> Unit
) {
    Column(Modifier.padding(16.dp)) {
        Text("设置")
        Button(onClick = onStartFloating) { Text("开启悬浮窗") }
        Button(onClick = onStopFloating) { Text("关闭悬浮窗") }
    }
}
