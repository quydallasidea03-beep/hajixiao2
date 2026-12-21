package com.hajixiao.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hajixiao.NativeBridge
import com.hajixiao.RootShell
import com.hajixiao.data.DataPoint
import com.hajixiao.data.DataRepository
import com.hajixiao.data.LogEntry
import com.hajixiao.data.MonitorState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.nio.ByteBuffer

class MonitorViewModel : ViewModel() {
    val state: StateFlow<MonitorState> = DataRepository.state
    private var monitorJob: Job? = null
    private val dataSize = 4

    private fun log(level: String, msg: String) {
        DataRepository.update {
            it.copy(logs = (it.logs + LogEntry(System.currentTimeMillis(), level, msg)).takeLast(500))
        }
    }

    fun startMonitoring(pkg: String, address: Long) {
        if (state.value.isMonitoring) return
        viewModelScope.launch(Dispatchers.IO) {
            val pid = RootShell.getPid(pkg)
            if (pid == null) {
                log("ERROR", "无法获取进程 PID: $pkg")
                return@launch
            }
            DataRepository.update {
                it.copy(isMonitoring = true, isPaused = false, targetPid = pid, targetAddress = address)
            }
            log("INFO", "开始监控 pid=$pid addr=0x${address.toString(16)}")

            monitorJob = launch {
                while (isActive) {
                    if (!state.value.isPaused) {
                        val bytes = NativeBridge.readMemory(pid, address, dataSize)
                        if (bytes != null && bytes.size == dataSize) {
                            val v = ByteBuffer.wrap(bytes).float
                            DataRepository.update { s ->
                                s.copy(
                                    targetValue = v,
                                    history = (s.history + DataPoint(System.currentTimeMillis(), v)).takeLast(100)
                                )
                            }
                        } else {
                            log("WARN", "读取失败 addr=0x${address.toString(16)}")
                        }
                    }
                    delay(500)
                }
            }
        }
    }

    fun pause() { DataRepository.update { it.copy(isPaused = true) }; log("INFO", "已暂停") }
    fun resume() { DataRepository.update { it.copy(isPaused = false) }; log("INFO", "已继续") }

    fun stop() {
        monitorJob?.cancel()
        monitorJob = null
        DataRepository.update { it.copy(isMonitoring = false, isPaused = false) }
        log("INFO", "已停止监控")
    }

    fun backup() {
        val s = state.value
        if (s.targetPid == 0 || s.targetAddress == 0L) return
        val bytes = NativeBridge.readMemory(s.targetPid, s.targetAddress, dataSize)
        if (bytes != null) {
            DataRepository.update { it.copy(backup = bytes) }
            log("INFO", "已备份当前值")
        }
    }

    fun restore() {
        val s = state.value
        val b = s.backup ?: return
        if (NativeBridge.writeMemory(s.targetPid, s.targetAddress, b)) {
            log("INFO", "已恢复备份")
        } else log("ERROR", "恢复失败")
    }

    fun modifyValue(newValue: Float) {
        val s = state.value
        if (s.targetPid == 0 || s.targetAddress == 0L) return
        val bytes = ByteBuffer.allocate(4).putFloat(newValue).array()
        if (NativeBridge.writeMemory(s.targetPid, s.targetAddress, bytes)) {
            DataRepository.update { it.copy(targetValue = newValue) }
            log("INFO", "写入成功: $newValue")
        } else log("ERROR", "写入失败")
    }

    fun scanInt(target: Int, pkg: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val pid = RootShell.getPid(pkg) ?: return@launch
            val regions = RootShell.listReadableRegions(pid)
            log("INFO", "开始扫描 $target，可读区域 ${regions.size} 个")
            val needle = ByteBuffer.allocate(4).putInt(target).array()
            val hits = mutableListOf<Long>()
            for (r in regions) {
                val total = r.end - r.start
                var offset = 0L
                while (offset < total) {
                    val chunk = minOf(total - offset, 4L * 1024 * 1024).toInt()
                    val buf = NativeBridge.readMemory(pid, r.start + offset, chunk) ?: break
                    if (buf.size >= 4) {
                        for (i in 0..buf.size - 4) {
                            if (buf[i] == needle[0] && buf[i+1] == needle[1] &&
                                buf[i+2] == needle[2] && buf[i+3] == needle[3]) {
                                hits.add(r.start + offset + i)
                            }
                        }
                    }
                    offset += chunk
                }
            }
            log("INFO", "扫描完成，命中 ${hits.size} 个地址")
            if (hits.isNotEmpty()) {
                DataRepository.update { it.copy(targetAddress = hits.first()) }
                log("INFO", "默认选中 0x${hits.first().toString(16)}")
            }
        }
    }
}
