package com.hajixiao

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hajixiao.service.FloatingMonitorService
import com.hajixiao.ui.*
import com.hajixiao.viewmodel.MonitorViewModel

private val WhiteScheme = lightColorScheme(
    primary = Color(0xFF1976D2),
    onPrimary = Color.White,
    background = Color.White,
    onBackground = Color(0xFF111111),
    surface = Color.White,
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFF333333),
    outline = Color(0xFFBDBDBD)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = WhiteScheme) {
                Surface(color = Color.White, modifier = Modifier.fillMaxSize()) {
                    val vm: MonitorViewModel = viewModel()
                    val state by vm.state.collectAsState()
                    val context = LocalContext.current
                    var tab by remember { mutableStateOf(0) }

                    Column(Modifier.fillMaxSize()) {
                        Row(Modifier.padding(8.dp)) {
                            TextButton(onClick = { tab = 0 }) { Text("面板") }
                            TextButton(onClick = { tab = 1 }) { Text("日志") }
                            TextButton(onClick = { tab = 2 }) { Text("设置") }
                        }
                        when (tab) {
                            0 -> DashboardScreen(
                                state = state,
                                onStart = { p, a -> vm.startMonitoring(p, a) },
                                onPause = { vm.pause() },
                                onResume = { vm.resume() },
                                onStop = { vm.stop() },
                                onBackup = { vm.backup() },
                                onRestore = { vm.restore() },
                                onModify = { vm.modifyValue(it) }
                            )
                            1 -> LogScreen(state.logs)
                            2 -> SettingsScreen(
                                onStartFloating = {
                                    if (!Settings.canDrawOverlays(context)) {
                                        context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                                    } else {
                                        context.startService(Intent(context, FloatingMonitorService::class.java))
                                    }
                                },
                                onStopFloating = {
                                    context.stopService(Intent(context, FloatingMonitorService::class.java))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
