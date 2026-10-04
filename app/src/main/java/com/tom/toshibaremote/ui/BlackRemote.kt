package com.tom.toshibaremote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tom.toshibaremote.RemoteViewModel
import com.tom.toshibaremote.protocol.AppLinks
import com.tom.toshibaremote.protocol.KeyCodes

@Composable
fun BlackRemote(vm: RemoteViewModel) {
    Column(
        Modifier
            .widthIn(max = 390.dp)
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .verticalScroll(rememberScrollState())
            .background(Color(0xFF111419), RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp))
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            RoundRemoteButton("🔇") { vm.sendKey(KeyCodes.VOLUME_MUTE) }
            RoundRemoteButton("⚙") { vm.sendKey(KeyCodes.SETTINGS) }
            RoundRemoteButton("▣") { vm.sendKey(KeyCodes.TV_INPUT) }
            RoundRemoteButton("⏻", bg = Color(0xFF6A1D22), fg = Color(0xFFFF5A60)) { vm.sendKey(KeyCodes.POWER) }
        }

        Spacer(Modifier.height(16.dp))
        DPad(vm, size = 230.dp)
        Spacer(Modifier.height(14.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            RoundRemoteButton("←") { vm.sendKey(KeyCodes.BACK) }
            RoundRemoteButton("★", bg = Color(0xFFF4F2EE), fg = Color(0xFF8F238B)) { vm.sendKey(KeyCodes.BOOKMARK) }
            RoundRemoteButton("LIVE") { vm.sendKey(KeyCodes.TV) }
        }

        Spacer(Modifier.height(14.dp))
        VolumeChannel(vm, light = false) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                RoundRemoteButton("▦", 58.dp) { vm.sendKey(KeyCodes.HOME) }
                Spacer(Modifier.height(7.dp))
                RoundRemoteButton("⌂", 48.dp) { vm.sendKey(KeyCodes.HOME) }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            RemoteButton("NETFLIX", Modifier.weight(1f), Color(0xFFF4F4F2), Color(0xFFD61520)) { vm.launch(AppLinks.NETFLIX) }
            RemoteButton("YouTube", Modifier.weight(1f), Color(0xFFF4F4F2), Color(0xFFE62117)) { vm.launch(AppLinks.YOUTUBE) }
            RemoteButton("prime\nvideo", Modifier.weight(1f), Color(0xFFF4F4F2), Color(0xFF111820)) { vm.launch(AppLinks.PRIME_VIDEO) }
        }

        Spacer(Modifier.height(12.dp))
        NumberPad(vm, dark = true)
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun NumberPad(vm: RemoteViewModel, dark: Boolean) {
    val bg = if (dark) Color(0xFF242830) else Color(0xFFE4E2DE)
    val fg = if (dark) Color.White else Color(0xFF111317)
    val rows = listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9))
    rows.forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { n ->
                RemoteButton(n.toString(), Modifier.weight(1f), bg, fg) { vm.sendKey(KeyCodes.DIGIT_0 + n) }
            }
        }
        Spacer(Modifier.height(7.dp))
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        RemoteButton("MUTE", Modifier.weight(1f), bg, fg) { vm.sendKey(KeyCodes.VOLUME_MUTE) }
        RemoteButton("0", Modifier.weight(1f), bg, fg) { vm.sendKey(KeyCodes.DIGIT_0) }
        RemoteButton("LAST", Modifier.weight(1f), bg, fg) { vm.sendKey(KeyCodes.LAST_CHANNEL) }
    }
}
