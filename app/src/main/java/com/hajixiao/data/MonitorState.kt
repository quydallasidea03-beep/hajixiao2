package com.hajixiao.data

data class DataPoint(val timestamp: Long, val value: Float)
data class LogEntry(val time: Long, val level: String, val message: String)

data class MonitorState(
    val isMonitoring: Boolean = false,
    val isPaused: Boolean = false,
    val targetValue: Float = 0f,
    val targetAddress: Long = 0L,
    val targetPid: Int = 0,
    val history: List<DataPoint> = emptyList(),
    val logs: List<LogEntry> = emptyList(),
    val backup: ByteArray? = null
)
