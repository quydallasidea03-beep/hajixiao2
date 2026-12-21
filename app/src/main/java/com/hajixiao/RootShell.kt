package com.hajixiao

import java.io.BufferedReader

data class Region(val start: Long, val end: Long, val perms: String, val n
> data class Region(val start: Long, val end: Long, val perms: String, val n
ame: String)

object RootShell {
    fun exec(cmd: String): String? {
        return try {
            val p = Runtime.getRuntime().exec(arrayOf("su", "-c", cmd))
            val out = p.inputStream.bufferedReader().use(BufferedReader::readText)
            p.waitFor()
            out.trim().ifEmpty { null }
        } catch (e: Exception) {
            null
        }
    }

    fun getPid(pkg: String): Int? =
        exec("pidof $pkg")?.split(" ")?.firstOrNull()?.toIntOrNull()

    fun getModuleBase(pid: Int, module: String): Long? {
        val line = exec("cat /proc/$pid/maps | grep '$module' | head -1") ?: return null
        return line.substringBefore("-").toLongOrNull(16)
    }

    fun listReadableRegions(pid: Int): List<Region> {
        val out = exec("cat /proc/$pid/maps") ?: return emptyList()
        return out.lines().mapNotNull { line ->
            val parts = line.split(Regex("\\s+"))
            if (parts.size < 2) return@mapNotNull null
            val perms = parts[1]
            if (!perms.startsWith("r")) return@mapNotNull null
            val range = parts[0].split("-")
            val start = range.getOrNull(0)?.toLongOrNull(16) ?: return@mapNotNull null
            val end = range.getOrNull(1)?.toLongOrNull(16) ?: return@mapNotNull null
            Region(start, end, perms, parts.getOrNull(5) ?: "")
        }
    }
}
