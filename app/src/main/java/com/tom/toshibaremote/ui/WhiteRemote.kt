package com.tom.toshibaremote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tom.toshibaremote.RemoteViewModel
import com.tom.toshibaremote.protocol.AppLinks
import com.tom.toshibaremote.protocol.KeyCodes

@Composable
fun WhiteRemote(vm: RemoteViewModel) {
    val shell = Color(0xFFEAE8E3)
    val ink = Color(0xFF111319)
    Column(
        Modifier
            .widthIn(max = 370.dp)
            .fillMaxWidth()
            .padding(horizontal = 22.dp)
            .verticalScroll(rememberScrollState())
            .background(shell, RoundedCornerShape(42.dp))
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RoundRemoteButton("⏻", 52.dp, shell, Color(0xFFD42C2C)) { vm.sendKey(KeyCodes.POWER) }
        Spacer(Modifier.height(8.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RemoteButton("NETFLIX", Modifier.weight(1f), Color(0xFFF4F2EE), Color(0xFFD71920)) { vm.launch(AppLinks.NETFLIX) }
            RemoteButton("YouTube", Modifier.weight(1f), Color(0xFFD92828), Color.White) { vm.launch(AppLinks.YOUTUBE) }
        }
        Spacer(Modifier.height(7.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RemoteButton("INPUT", Modifier.weight(1f), Color(0xFFE2E0DB), ink) { vm.sendKey(KeyCodes.TV_INPUT) }
            RemoteButton("Google Play", Modifier.weight(1f), Color(0xFFE2E0DB), Color(0xFF7A3434)) { vm.launch(AppLinks.PLAY_STORE) }
        }
        Spacer(Modifier.height(7.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RemoteButton("■ ■\n■ ■", Modifier.weight(1f), Color(0xFFE2E0DB), ink) { vm.sendKey(KeyCodes.HOME) }
            RemoteButton("▶Ⅱ", Modifier.weight(1f), Color(0xFFE2E0DB), ink) { vm.sendKey(KeyCodes.MEDIA_PLAY_PAUSE) }
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            RemoteButton("MENU", Modifier.width(78.dp), Color(0xFF171A20), Color(0xFFBAC1CC)) { vm.sendKey(KeyCodes.MENU) }
            RemoteButton("●●●", Modifier.width(78.dp), Color(0xFF171A20), Color.White) { vm.sendKey(KeyCodes.SEARCH) }
            RemoteButton("12.3", Modifier.width(78.dp), Color(0xFF171A20), Color(0xFFBAC1CC)) { vm.sendKey(KeyCodes.TV_NUMBER_ENTRY) }
        }

        Spacer(Modifier.height(8.dp))
        DPad(vm, light = true, size = 220.dp)
        Spacer(Modifier.height(7.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            RemoteButton("←", Modifier.width(82.dp), Color(0xFF171A20), Color(0xFFBAC1CC)) { vm.sendKey(KeyCodes.BACK) }
            RemoteButton("○", Modifier.width(82.dp), Color(0xFF171A20), Color(0xFFBAC1CC)) { vm.sendKey(KeyCodes.HOME) }
            RemoteButton("GUIDE", Modifier.width(82.dp), Color(0xFF171A20), Color(0xFFBAC1CC)) { vm.sendKey(KeyCodes.GUIDE) }
        }

        Spacer(Modifier.height(15.dp))
        VolumeChannel(vm, light = true) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                RemoteButton("TV", Modifier.width(62.dp), Color(0xFFE3E1DC), ink) { vm.sendKey(KeyCodes.TV) }
                Spacer(Modifier.height(7.dp))
                RoundRemoteButton("🔇", 54.dp, Color(0xFFE3E1DC), ink) { vm.sendKey(KeyCodes.VOLUME_MUTE) }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            RemoteButton("Subtitle", Modifier.weight(1f), Color(0xFFE0DED9), ink) { vm.sendKey(KeyCodes.CAPTIONS) }
            RemoteButton("TEXT", Modifier.weight(1f), Color(0xFFE0DED9), ink) { vm.sendKey(KeyCodes.TV_TELETEXT) }
            RemoteButton("PVR", Modifier.weight(1f), Color(0xFFE0DED9), ink) { vm.sendKey(KeyCodes.DVR) }
        }

        Spacer(Modifier.height(18.dp))
        Text("TOSHIBA", color = Color(0xFF55555A), fontWeight = FontWeight.Black, fontSize = 18.sp, letterSpacing = 2.sp)
        Text("CT-95003", color = Color(0xFF77777A), fontSize = 11.sp)
        Spacer(Modifier.height(18.dp))
    }
}
