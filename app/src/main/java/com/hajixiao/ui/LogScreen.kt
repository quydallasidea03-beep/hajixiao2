package com.hajixiao.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hajixiao.data.LogEntry
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LogScreen(logs: List<LogEntry>) {
    val fmt = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    LazyColumn(Modifier.padding(12.dp)) {
        items(logs) { e ->
            Text("[${fmt.format(Date(e.time))}][${e.level}] ${e.message}")
            Spacer(Modifier.height(2.dp))
        }
    }
}
