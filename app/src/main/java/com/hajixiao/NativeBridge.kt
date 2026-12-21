package com.hajixiao

object NativeBridge {
    init { System.loadLibrary("hajixiao") }

    external fun readMemory(pid: Int, addr: Long, size: Int): ByteArray?
    external fun writeMemory(pid: Int, addr: Long, data: ByteArray): Boolean
}
