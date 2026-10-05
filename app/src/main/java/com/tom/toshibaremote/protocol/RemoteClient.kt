package com.tom.toshibaremote.protocol

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.OutputStream
import javax.net.ssl.SSLSocket

class RemoteClient(private val tls: TlsFactory) {
    private val _connected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = _connected

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError

    private var socket: SSLSocket? = null
    private var reader: Job? = null
    private var activeFeatures =
        FEATURE_PING or FEATURE_KEY or FEATURE_IME or FEATURE_POWER or FEATURE_VOLUME or FEATURE_APP_LINK
    private val writeMutex = Mutex()

    fun connect(scope: CoroutineScope, host: String) {
        if (reader?.isActive == true) return
        _lastError.value = null
        reader = scope.launch(Dispatchers.IO) {
            while (isActive) {
                try {
                    val s = tls.connect(host, 6466)
                    s.soTimeout = 0
                    socket = s
                    readLoop(s)
                } catch (t: Throwable) {
                    _connected.value = false
                    _lastError.value = t.message ?: t.javaClass.simpleName
                } finally {
                    runCatching { socket?.close() }
                    socket = null
                }
                if (isActive) delay(1500)
            }
        }
    }

    fun disconnect() {
        reader?.cancel()
        reader = null
        runCatching { socket?.close() }
        socket = null
        _connected.value = false
    }

    suspend fun sendKey(keyCode: Int, direction: Int = 3) {
        val inner =
            Proto.fieldVarint(1, keyCode.toLong()) +
                Proto.fieldVarint(2, direction.toLong())
        send(Proto.fieldMessage(10, inner))
    }

    suspend fun launch(appLink: String) {
        send(Proto.fieldMessage(90, Proto.fieldString(1, appLink)))
    }

    private suspend fun readLoop(s: SSLSocket) {
        while (true) {
            val payload = Proto.readFrame(s.inputStream)
            when {
                Proto.hasField(payload, 1) -> handleConfigure(payload)

                Proto.hasField(payload, 2) -> {
                    send(
                        Proto.fieldMessage(
                            2,
                            Proto.fieldVarint(1, activeFeatures.toLong())
                        )
                    )
                }

                Proto.hasField(payload, 3) -> {
                    _lastError.value = "Android TV Remote Service returned a protocol error"
                }

                Proto.hasField(payload, 8) -> {
                    val ping = Proto.bytes(payload, 8) ?: ByteArray(0)
                    val value = Proto.number(ping, 1) ?: 1
                    send(Proto.fieldMessage(9, Proto.fieldVarint(1, value)))
                }

                Proto.hasField(payload, 40) -> {
                    val start = Proto.bytes(payload, 40)
                    _connected.value = start?.let { Proto.number(it, 1) == 1L } ?: true
                }
            }
        }
    }

    private suspend fun handleConfigure(payload: ByteArray) {
        val cfg = Proto.bytes(payload, 1) ?: return
        val supported = (Proto.number(cfg, 1) ?: activeFeatures.toLong()).toInt()
        activeFeatures = activeFeatures and supported

        val info =
            Proto.fieldVarint(3, 1) +
                Proto.fieldString(4, "1") +
                Proto.fieldString(5, "atvremote") +
                Proto.fieldString(6, "1.0.0")

        val response =
            Proto.fieldVarint(1, activeFeatures.toLong()) +
                Proto.fieldMessage(2, info)

        send(Proto.fieldMessage(1, response))
    }

    private suspend fun send(payload: ByteArray) {
        withContext(Dispatchers.IO) {
            val s = socket ?: error("Not connected to TV")
            writeMutex.withLock {
                val out: OutputStream = s.outputStream
                out.write(Proto.frame(payload))
                out.flush()
            }
        }
    }

    companion object {
        const val FEATURE_PING = 1 shl 0
        const val FEATURE_KEY = 1 shl 1
        const val FEATURE_IME = 1 shl 2
        const val FEATURE_POWER = 1 shl 5
        const val FEATURE_VOLUME = 1 shl 6
        const val FEATURE_APP_LINK = 1 shl 9
    }
}
