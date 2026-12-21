package com.hajixiao.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.hajixiao.data.MonitorState

@Composable
fun DashboardScreen(
    state: MonitorState,
    onStart: (String, Long) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    onModify: (Float) -> Unit
) {
    var pkg by remember { mutableStateOf("com.example.target") }
    var addr by remember { mutableStateOf("0") }
    var newValue by remember { mutableStateOf("") }

    Column(Modifier.padding(16.dp).fillMaxSize()) {
        Text("HajiXiao 监控面板", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(pkg, { pkg = it }, label = { Text("目标包名") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(addr, { addr = it }, label = { Text("目标地址(hex)") }, modifier = Modifier.fillMaxWidth())
        Row {
            Button(onClick = { onStart(pkg, addr.toLongOrNull(16) ?: 0L) }) { Text("开始") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onPause, enabled = state.isMonitoring && !state.isPaused) { Text("暂停") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onResume, enabled = state.isMonitoring && state.isPaused) { Text("继续") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onStop, enabled = state.isMonitoring) { Text("停止") }
        }
        Spacer(Modifier.height(8.dp))
        Text("当前值: ${"%.4f".format(state.targetValue)}")
        Text("PID: ${state.targetPid}  地址: 0x${state.targetAddress.toString(16)}")

        Canvas(Modifier.fillMaxWidth().height(120.dp).background(Color(0xFFFAFAFA))) {
            val pts = state.history
            if (pts.size > 1) {
                val max = pts.maxOf { it.value }.coerceAtLeast(1f)
                val step = size.width / (pts.size - 1)
                val path = Path()
                pts.forEachIndexed { i, p ->
                    val x = i * step
                    val y = size.height - (p.value / max) * size.height
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, Color(0xFF1976D2))
            }
        }

        Spacer(Modifier.height(8.dp))
        Row {
            Button(onClick = onBackup) { Text("备份") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onRestore, enabled = state.backup != null) { Text("恢复") }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(newValue, { newValue = it }, label = { Text("新值") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { newValue.toFloatOrNull()?.let(onModify) }) { Text("写入") }
    }
}
