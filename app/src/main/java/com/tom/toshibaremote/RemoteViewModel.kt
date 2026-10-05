package com.tom.toshibaremote

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tom.toshibaremote.data.AppPrefs
import com.tom.toshibaremote.data.CertManager
import com.tom.toshibaremote.protocol.KeyCodes
import com.tom.toshibaremote.protocol.PairingClient
import com.tom.toshibaremote.protocol.RemoteClient
import com.tom.toshibaremote.protocol.TlsFactory
import com.tom.toshibaremote.protocol.TvDiscovery
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RemoteViewModel(app: Application) : AndroidViewModel(app) {
    enum class SetupState { READY, PAIRING, WAITING_FOR_PIN, CONNECTING, CONNECTED, ERROR }
    enum class RemoteStyle { BLACK, WHITE }

    private val prefs = AppPrefs(app)

    private val whiteCerts = CertManager(app, "toshiba")
    private val blackCerts = CertManager(app, "cellcom")
    private val whiteTls = TlsFactory(whiteCerts)
    private val blackTls = TlsFactory(blackCerts)
    private val whitePairing = PairingClient(whiteCerts, whiteTls, "Tom Remote - Toshiba")
    private val blackPairing = PairingClient(blackCerts, blackTls, "Tom Remote - Cellcom")
    private val whiteRemote = RemoteClient(whiteTls)
    private val blackRemote = RemoteClient(blackTls)

    val discovery = TvDiscovery(app)
    val devices = discovery.devices

    private val initialStyle = runCatching {
        RemoteStyle.valueOf(prefs.remoteStyle)
    }.getOrDefault(RemoteStyle.WHITE)

    val style = MutableStateFlow(initialStyle)

    val blackHost = MutableStateFlow(prefs.blackHost.orEmpty())
    val whiteHost = MutableStateFlow(prefs.whiteHost.orEmpty())
    val blackName = MutableStateFlow(prefs.blackName)
    val whiteName = MutableStateFlow(prefs.whiteName)
    val blackPaired = MutableStateFlow(prefs.blackPaired)
    val whitePaired = MutableStateFlow(prefs.whitePaired)

    val blackConnected: StateFlow<Boolean> = blackRemote.connected
    val whiteConnected: StateFlow<Boolean> = whiteRemote.connected

    val connected: StateFlow<Boolean> =
        combine(style, blackConnected, whiteConnected) { selected, black, white ->
            if (selected == RemoteStyle.BLACK) black else white
        }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val activePaired: StateFlow<Boolean> =
        combine(style, blackPaired, whitePaired) { selected, black, white ->
            if (selected == RemoteStyle.BLACK) black else white
        }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val activeName: StateFlow<String> =
        combine(style, blackName, whiteName) { selected, black, white ->
            if (selected == RemoteStyle.BLACK) black else white
        }.stateIn(viewModelScope, SharingStarted.Eagerly, profileDefaultName(initialStyle))

    val activeHost: StateFlow<String> =
        combine(style, blackHost, whiteHost) { selected, black, white ->
            if (selected == RemoteStyle.BLACK) black else white
        }.stateIn(viewModelScope, SharingStarted.Eagerly, hostFor(initialStyle))

    val setupState = MutableStateFlow(SetupState.READY)
    val error = MutableStateFlow<String?>(null)

    private val initialSetupProfile = when {
        !whitePaired.value -> RemoteStyle.WHITE
        !blackPaired.value -> RemoteStyle.BLACK
        else -> initialStyle
    }

    val setupProfile = MutableStateFlow(initialSetupProfile)
    val setupHost = MutableStateFlow(hostFor(initialSetupProfile))
    val showSetup = MutableStateFlow(!blackPaired.value && !whitePaired.value)

    private data class PendingPairing(
        val profile: RemoteStyle,
        val host: String,
        val session: PairingClient.Session
    )

    private var pairingSession: PendingPairing? = null

    init {
        if (whitePaired.value && whiteHost.value.isNotBlank()) {
            connect(RemoteStyle.WHITE, whiteHost.value, updateSetup = false)
        }
        if (blackPaired.value && blackHost.value.isNotBlank()) {
            connect(RemoteStyle.BLACK, blackHost.value, updateSetup = false)
        }

        viewModelScope.launch {
            whiteConnected.collect { onConnectionChanged(RemoteStyle.WHITE, it) }
        }
        viewModelScope.launch {
            blackConnected.collect { onConnectionChanged(RemoteStyle.BLACK, it) }
        }
    }

    fun scan() = discovery.start()

    fun openSetup(profile: RemoteStyle = style.value) {
        selectSetupProfile(profile)
        showSetup.value = true
        scan()
    }

    fun closeSetup() {
        if (blackPaired.value || whitePaired.value) {
            showSetup.value = false
            error.value = null
        }
    }

    fun selectSetupProfile(profile: RemoteStyle) {
        setupProfile.value = profile
        setupHost.value = hostFor(profile)
        setupState.value = SetupState.READY
        error.value = null
    }

    fun setSetupHost(value: String) {
        setupHost.value = value.trim()
    }

    fun beginPairing(target: String = setupHost.value) {
        val profile = setupProfile.value
        val cleanTarget = target.trim()
        if (cleanTarget.isBlank()) return

        setupHost.value = cleanTarget
        error.value = null
        setupState.value = SetupState.PAIRING
        remoteFor(profile).disconnect()

        viewModelScope.launch {
            runCatching { pairingFor(profile).begin(cleanTarget) }
                .onSuccess { session ->
                    pairingSession = PendingPairing(profile, cleanTarget, session)
                    setupState.value = SetupState.WAITING_FOR_PIN
                }
                .onFailure { fail(it) }
        }
    }

    fun finishPairing(pin: String) {
        val pending = pairingSession ?: return
        viewModelScope.launch {
            runCatching { pairingFor(pending.profile).finish(pending.session, pin) }
                .onSuccess {
                    pairingSession = null
                    savePairing(pending.profile, pending.host)
                    style.value = pending.profile
                    prefs.remoteStyle = pending.profile.name
                    setupState.value = SetupState.CONNECTING
                    connect(pending.profile, pending.host, updateSetup = true)
                }
                .onFailure { fail(it) }
        }
    }

    fun reconnectActive() {
        val profile = style.value
        val target = hostFor(profile)
        if (target.isBlank() || !pairedFor(profile).value) {
            openSetup(profile)
            return
        }
        connect(profile, target, updateSetup = false)
    }

    fun chooseStyle(newStyle: RemoteStyle) {
        style.value = newStyle
        prefs.remoteStyle = newStyle.name

        if (!pairedFor(newStyle).value) {
            openSetup(newStyle)
            return
        }

        showSetup.value = false
        if (!connectedFor(newStyle).value) {
            connect(newStyle, hostFor(newStyle), updateSetup = false)
        }
    }

    fun sendKey(code: Int) {
        val profile = style.value
        viewModelScope.launch {
            runCatching {
                ensureConnected(profile).sendKey(code)
            }.onFailure {
                error.value = it.message ?: it.javaClass.simpleName
            }
        }
    }

    fun sendLongKey(code: Int) {
        val profile = style.value
        viewModelScope.launch {
            runCatching {
                val client = ensureConnected(profile)
                client.sendKey(code, KeyCodes.START_LONG)
                delay(500)
                client.sendKey(code, KeyCodes.END_LONG)
            }.onFailure {
                error.value = it.message ?: it.javaClass.simpleName
            }
        }
    }

    fun launch(appLinkOrId: String) {
        val profile = style.value
        val link = if (appLinkOrId.contains("://")) {
            appLinkOrId
        } else {
            "market://launch?id=$appLinkOrId"
        }

        viewModelScope.launch {
            runCatching {
                ensureConnected(profile).launch(link)
            }.onFailure {
                error.value = it.message ?: it.javaClass.simpleName
            }
        }
    }

    fun forgetTv(profile: RemoteStyle = style.value) {
        remoteFor(profile).disconnect()

        when (profile) {
            RemoteStyle.BLACK -> {
                prefs.blackHost = null
                prefs.blackPaired = false
                prefs.blackName = "Cellcom TV"
                blackHost.value = ""
                blackPaired.value = false
                blackName.value = "Cellcom TV"
            }

            RemoteStyle.WHITE -> {
                prefs.whiteHost = null
                prefs.whitePaired = false
                prefs.whiteName = "Toshiba 65\""
                whiteHost.value = ""
                whitePaired.value = false
                whiteName.value = "Toshiba 65\""
            }
        }

        openSetup(profile)
    }

    private suspend fun ensureConnected(profile: RemoteStyle): RemoteClient {
        if (!pairedFor(profile).value) {
            throw IllegalStateException(
                if (profile == RemoteStyle.BLACK) {
                    "יש לצמד קודם את השלט השחור לממיר Cellcom TV"
                } else {
                    "יש לצמד קודם את השלט הלבן לטלוויזיית Toshiba"
                }
            )
        }

        val target = hostFor(profile)
        if (target.isBlank()) error("לא שמורה כתובת למכשיר")

        val client = remoteFor(profile)
        if (!connectedFor(profile).value) {
            connect(profile, target, updateSetup = false)
            repeat(25) {
                if (connectedFor(profile).value) return client
                delay(100)
            }
            error("לא הצלחתי להתחבר למכשיר")
        }

        return client
    }

    private fun connect(profile: RemoteStyle, target: String, updateSetup: Boolean) {
        if (target.isBlank()) return
        if (updateSetup && setupProfile.value == profile) {
            setupState.value = SetupState.CONNECTING
        }
        remoteFor(profile).connect(viewModelScope, target)
    }

    private fun savePairing(profile: RemoteStyle, target: String) {
        val discoveredName = devices.value.firstOrNull { it.host == target }?.name
            ?: profileDefaultName(profile)

        when (profile) {
            RemoteStyle.BLACK -> {
                prefs.blackHost = target
                prefs.blackPaired = true
                prefs.blackName = discoveredName
                blackHost.value = target
                blackPaired.value = true
                blackName.value = discoveredName
            }

            RemoteStyle.WHITE -> {
                prefs.whiteHost = target
                prefs.whitePaired = true
                prefs.whiteName = discoveredName
                whiteHost.value = target
                whitePaired.value = true
                whiteName.value = discoveredName
            }
        }
    }

    private fun onConnectionChanged(profile: RemoteStyle, isConnected: Boolean) {
        if (!isConnected) return

        if (showSetup.value && setupProfile.value == profile) {
            setupState.value = SetupState.CONNECTED
            showSetup.value = false
            error.value = null
        }
    }

    private fun remoteFor(profile: RemoteStyle) =
        if (profile == RemoteStyle.BLACK) blackRemote else whiteRemote

    private fun pairingFor(profile: RemoteStyle) =
        if (profile == RemoteStyle.BLACK) blackPairing else whitePairing

    private fun connectedFor(profile: RemoteStyle) =
        if (profile == RemoteStyle.BLACK) blackConnected else whiteConnected

    private fun pairedFor(profile: RemoteStyle) =
        if (profile == RemoteStyle.BLACK) blackPaired else whitePaired

    private fun hostFor(profile: RemoteStyle) =
        if (profile == RemoteStyle.BLACK) blackHost.value else whiteHost.value

    private fun profileDefaultName(profile: RemoteStyle) =
        if (profile == RemoteStyle.BLACK) "Cellcom TV" else "Toshiba 65\""

    private fun fail(t: Throwable) {
        error.value = t.message ?: t.javaClass.simpleName
        setupState.value = SetupState.ERROR
    }

    override fun onCleared() {
        discovery.stop()
        blackRemote.disconnect()
        whiteRemote.disconnect()
        super.onCleared()
    }

    companion object {
        fun factory(app: Application) = object : ViewModelProvider.AndroidViewModelFactory(app) {}
    }
}
