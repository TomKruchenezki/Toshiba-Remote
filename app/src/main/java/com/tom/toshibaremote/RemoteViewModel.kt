package com.tom.toshibaremote

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tom.toshibaremote.data.AppPrefs
import com.tom.toshibaremote.data.CertManager
import com.tom.toshibaremote.protocol.PairingClient
import com.tom.toshibaremote.protocol.RemoteClient
import com.tom.toshibaremote.protocol.TlsFactory
import com.tom.toshibaremote.protocol.TvDiscovery
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RemoteViewModel(app: Application) : AndroidViewModel(app) {
    enum class SetupState { READY, PAIRING, WAITING_FOR_PIN, CONNECTING, CONNECTED, ERROR }
    enum class RemoteStyle { BLACK, WHITE }

    private val prefs = AppPrefs(app)
    private val certs = CertManager(app)
    private val tls = TlsFactory(certs)
    private val pairing = PairingClient(certs, tls)
    private val remote = RemoteClient(tls)
    val discovery = TvDiscovery(app)

    val connected: StateFlow<Boolean> = remote.connected
    val devices = discovery.devices
    val setupState = MutableStateFlow(SetupState.READY)
    val error = MutableStateFlow<String?>(null)
    val host = MutableStateFlow(prefs.host.orEmpty())
    val style = MutableStateFlow(runCatching { RemoteStyle.valueOf(prefs.remoteStyle) }.getOrDefault(RemoteStyle.BLACK))

    private var pairingSession: PairingClient.Session? = null

    init {
        if (prefs.paired && !prefs.host.isNullOrBlank()) connect(prefs.host!!)
    }

    fun scan() = discovery.start()
    fun setHost(value: String) { host.value = value.trim() }

    fun beginPairing(target: String = host.value) {
        if (target.isBlank()) return
        host.value = target
        error.value = null
        setupState.value = SetupState.PAIRING
        viewModelScope.launch {
            runCatching { pairing.begin(target) }
                .onSuccess {
                    pairingSession = it
                    setupState.value = SetupState.WAITING_FOR_PIN
                }
                .onFailure { fail(it) }
        }
    }

    fun finishPairing(pin: String) {
        val session = pairingSession ?: return
        viewModelScope.launch {
            runCatching { pairing.finish(session, pin) }
                .onSuccess {
                    pairingSession = null
                    prefs.host = host.value
                    prefs.paired = true
                    connect(host.value)
                }
                .onFailure { fail(it) }
        }
    }

    fun connect(target: String = host.value) {
        if (target.isBlank()) return
        setupState.value = SetupState.CONNECTING
        remote.connect(viewModelScope, target)
        viewModelScope.launch {
            remote.connected.collect { isConnected ->
                if (isConnected) setupState.value = SetupState.CONNECTED
            }
        }
    }

    fun sendKey(code: Int) {
        viewModelScope.launch {
            runCatching { remote.sendKey(code) }
                .onFailure { error.value = it.message }
        }
    }

    fun sendLongKey(code: Int) {
        viewModelScope.launch {
            runCatching {
                remote.sendKey(code, com.tom.toshibaremote.protocol.KeyCodes.START_LONG)
                delay(500)
                remote.sendKey(code, com.tom.toshibaremote.protocol.KeyCodes.END_LONG)
            }.onFailure { error.value = it.message }
        }
    }

    fun launch(appLinkOrId: String) {
        val link = if (appLinkOrId.contains("://")) appLinkOrId else "market://launch?id=$appLinkOrId"
        viewModelScope.launch {
            runCatching { remote.launch(link) }
                .onFailure { error.value = it.message }
        }
    }

    fun chooseStyle(newStyle: RemoteStyle) {
        style.value = newStyle
        prefs.remoteStyle = newStyle.name
    }

    fun forgetTv() {
        remote.disconnect()
        prefs.host = null
        prefs.paired = false
        host.value = ""
        setupState.value = SetupState.READY
    }

    private fun fail(t: Throwable) {
        error.value = t.message ?: t.javaClass.simpleName
        setupState.value = SetupState.ERROR
    }

    override fun onCleared() {
        discovery.stop()
        remote.disconnect()
        super.onCleared()
    }

    companion object {
        fun factory(app: Application) = object : ViewModelProvider.AndroidViewModelFactory(app) {}
    }
}
