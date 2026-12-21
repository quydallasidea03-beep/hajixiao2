package com.hajixiao.service

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import com.hajixiao.data.DataRepository

class FloatingMonitorService : Service() {
    private lateinit var wm: WindowManager
    private var view: ComposeView? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (view == null) {
            view = ComposeView(this).apply {
                setContent {
                    MaterialTheme {
                        val s by DataRepository.state.collectAsState()
                        Surface(color = Color.White, shadowElevation = 4.dp) {
                            Column(Modifier.padding(12.dp)) {
                                Text("HajiXiao 实时值: ${"%.2f".format(s.targetValue)}", color = Color(0xFF111111))
                                Text("地址: 0x${s.targetAddress.toString(16)}", color = Color(0xFF555555))
                                Button(onClick = {}) {
                                    Text(if (s.isPaused) "已暂停" else "运行中")
                                }
                            }
                        }
                    }
                }
            }
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                x = 80; y = 200
            }
            wm.addView(view, params)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        view?.let { wm.removeView(it) }
        view = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
