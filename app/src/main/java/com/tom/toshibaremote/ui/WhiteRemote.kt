package com.tom.toshibaremote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    val paleButton = Color(0xFFE2E0DB)
    val ink = Color(0xFF111319)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier
                .fillMaxWidth(0.84f)
                .widthIn(max = 302.dp)
                .background(shell, RoundedCornerShape(42.dp))
                .padding(horizontal = 17.dp, vertical = 17.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RoundRemoteButton(
                text = "⏻",
                size = 44.dp,
                bg = Color.Transparent,
                fg = Color(0xFFD52C2C),
                fontSize = 24
            ) { vm.sendKey(KeyCodes.POWER) }

            Spacer(Modifier.height(5.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RemoteButton(
                    "NETFLIX",
                    Modifier.weight(1f).height(43.dp),
                    Color(0xFFF2F0EC),
                    Color(0xFFD71920),
                    radius = 13.dp
                ) { vm.launch(AppLinks.NETFLIX) }

                RemoteButton(
                    "YouTube",
                    Modifier.weight(1f).height(43.dp),
                    Color(0xFFD92B2B),
                    Color.White,
                    radius = 13.dp
                ) { vm.launch(AppLinks.YOUTUBE) }
            }

            Spacer(Modifier.height(7.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RemoteButton(
                    "↪",
                    Modifier.weight(1f).height(43.dp),
                    paleButton,
                    ink,
                    radius = 13.dp
                ) { vm.sendKey(KeyCodes.TV_INPUT) }

                RemoteButton(
                    "Google Play",
                    Modifier.weight(1f).height(43.dp),
                    Color(0xFFD95C5C),
                    Color.White,
                    radius = 13.dp
                ) { vm.launch(AppLinks.PLAY_STORE) }
            }

            Spacer(Modifier.height(7.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ColorSquaresButton(
                    modifier = Modifier.weight(1f).height(43.dp),
                    bg = paleButton
                ) { vm.sendKey(KeyCodes.TV_CONTENTS_MENU) }

                RemoteButton(
                    "▶Ⅱ",
                    Modifier.weight(1f).height(43.dp),
                    paleButton,
                    Color(0xFF3E4148),
                    radius = 13.dp
                ) { vm.sendKey(KeyCodes.MEDIA_PLAY_PAUSE) }
            }

            Spacer(Modifier.height(12.dp))

            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF111216), RoundedCornerShape(30.dp))
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    RemoteButton(
                        "MENU",
                        Modifier.weight(1f).height(39.dp),
                        Color(0xFF111216),
                        Color(0xFFB8BEC8),
                        radius = 11.dp
                    ) { vm.sendKey(KeyCodes.MENU) }

                    AssistantDotsRect(
                        modifier = Modifier.weight(1f).height(39.dp)
                    ) { vm.sendKey(KeyCodes.SEARCH) }

                    RemoteButton(
                        "12.3",
                        Modifier.weight(1f).height(39.dp),
                        Color(0xFF111216),
                        Color(0xFFB8BEC8),
                        radius = 11.dp
                    ) { vm.sendKey(KeyCodes.TV_NUMBER_ENTRY) }
                }

                SquareDPad(
                    vm = vm,
                    width = 218.dp,
                    height = 190.dp,
                    bg = Color(0xFF111216)
                )

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    RemoteButton(
                        "←",
                        Modifier.weight(1f).height(39.dp),
                        Color(0xFF111216),
                        Color(0xFFB8BEC8),
                        radius = 11.dp
                    ) { vm.sendKey(KeyCodes.BACK) }

                    RemoteButton(
                        "○",
                        Modifier.weight(1f).height(39.dp),
                        Color(0xFF111216),
                        Color(0xFFB8BEC8),
                        radius = 11.dp
                    ) { vm.sendKey(KeyCodes.HOME) }

                    RemoteButton(
                        "GUIDE",
                        Modifier.weight(1f).height(39.dp),
                        Color(0xFF111216),
                        Color(0xFFB8BEC8),
                        radius = 11.dp
                    ) { vm.sendKey(KeyCodes.GUIDE) }
                }
            }

            Spacer(Modifier.height(17.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PhysicalRocker(
                    topLabel = "+",
                    middleLabel = "◁",
                    bottomLabel = "−",
                    width = 56.dp,
                    height = 120.dp,
                    bg = Color(0xFFE1DFDA),
                    fg = Color(0xFF2A2C31),
                    onTop = { vm.sendKey(KeyCodes.VOLUME_UP) },
                    onBottom = { vm.sendKey(KeyCodes.VOLUME_DOWN) },
                    onTopLong = { vm.sendLongKey(KeyCodes.VOLUME_UP) },
                    onBottomLong = { vm.sendLongKey(KeyCodes.VOLUME_DOWN) }
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RemoteButton(
                        "TV",
                        Modifier.size(width = 54.dp, height = 48.dp),
                        Color(0xFFE1DFDA),
                        ink,
                        radius = 14.dp
                    ) { vm.sendKey(KeyCodes.TV) }

                    RemoteButton(
                        "🔇",
                        Modifier.size(width = 54.dp, height = 48.dp),
                        Color(0xFFE1DFDA),
                        ink,
                        radius = 14.dp
                    ) { vm.sendKey(KeyCodes.VOLUME_MUTE) }
                }

                PhysicalRocker(
                    topLabel = "⌃",
                    middleLabel = "P",
                    bottomLabel = "⌄",
                    width = 56.dp,
                    height = 120.dp,
                    bg = Color(0xFFE1DFDA),
                    fg = Color(0xFF2A2C31),
                    onTop = { vm.sendKey(KeyCodes.CHANNEL_UP) },
                    onBottom = { vm.sendKey(KeyCodes.CHANNEL_DOWN) },
                    onTopLong = { vm.sendLongKey(KeyCodes.CHANNEL_UP) },
                    onBottomLong = { vm.sendLongKey(KeyCodes.CHANNEL_DOWN) }
                )
            }

            Spacer(Modifier.height(17.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                RemoteButton(
                    "Subtitle",
                    Modifier.weight(1f).height(42.dp),
                    Color(0xFFE0DED9),
                    ink,
                    radius = 14.dp
                ) { vm.sendKey(KeyCodes.CAPTIONS) }

                RemoteButton(
                    "TEXT",
                    Modifier.weight(1f).height(42.dp),
                    Color(0xFFE0DED9),
                    ink,
                    radius = 14.dp
                ) { vm.sendKey(KeyCodes.TV_TELETEXT) }

                RemoteButton(
                    "PVR",
                    Modifier.weight(1f).height(42.dp),
                    Color(0xFFE0DED9),
                    ink,
                    radius = 14.dp
                ) { vm.sendKey(KeyCodes.DVR) }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "TOSHIBA",
                color = Color(0xFF55555A),
                fontWeight = FontWeight.Black,
                fontSize = 19.sp,
                letterSpacing = 2.sp
            )
            Text(
                "CT-95003",
                color = Color(0xFF77777A),
                fontSize = 11.sp
            )
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun ColorSquaresButton(
    modifier: Modifier,
    bg: Color,
    onClick: () -> Unit
) {
    Box(
        modifier
            .clip(RoundedCornerShape(13.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            Box(Modifier.size(8.dp).background(Color(0xFFD92D43), RoundedCornerShape(2.dp)))
            Box(Modifier.size(8.dp).background(Color(0xFF3AAA68), RoundedCornerShape(2.dp)))
            Box(Modifier.size(8.dp).background(Color(0xFFE1BB32), RoundedCornerShape(2.dp)))
            Box(Modifier.size(8.dp).background(Color(0xFF3889D8), RoundedCornerShape(2.dp)))
        }
    }
}

@Composable
private fun AssistantDotsRect(
    modifier: Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier
            .clip(RoundedCornerShape(11.dp))
            .background(Color(0xFF111216))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.offset(x = (-5).dp, y = (-1).dp).size(10.dp).background(Color(0xFF398DE5), CircleShape))
        Box(Modifier.offset(x = 5.dp, y = (-5).dp).size(5.dp).background(Color(0xFFE04D45), CircleShape))
        Box(Modifier.offset(x = 6.dp, y = 4.dp).size(5.dp).background(Color(0xFFE2B83E), CircleShape))
        Box(Modifier.offset(x = 0.dp, y = 7.dp).size(5.dp).background(Color(0xFF45A85A), CircleShape))
    }
}
