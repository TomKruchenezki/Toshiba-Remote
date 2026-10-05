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
fun BlackRemote(vm: RemoteViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier
                .fillMaxWidth(0.86f)
                .widthIn(max = 306.dp)
                .background(
                    Color(0xFF101010),
                    RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp, bottomStart = 26.dp, bottomEnd = 26.dp)
                )
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RoundRemoteButton("⏻", 43.dp, Color(0xFF252525), Color(0xFFE9E9E9), 20) {
                    vm.sendKey(KeyCodes.TV_POWER)
                }
                RoundRemoteButton("▣", 43.dp, Color(0xFF252525), Color(0xFFE9E9E9), 17) {
                    vm.sendKey(KeyCodes.TV_INPUT)
                }
                RoundRemoteButton("⏻", 43.dp, Color(0xFF252525), Color(0xFFFF2636), 22) {
                    vm.sendKey(KeyCodes.POWER)
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundRemoteButton("↺", 43.dp, Color(0xFF252525), Color(0xFFE9E9E9), 19) {
                    vm.sendKey(KeyCodes.MEDIA_REWIND)
                }
                AssistantDotsButton {
                    vm.sendKey(KeyCodes.SEARCH)
                }
                RoundRemoteButton("VOD", 43.dp, Color(0xFF252525), Color(0xFFE9E9E9), 11) {
                    vm.launch(AppLinks.CELLCOM_TV)
                }
            }

            Spacer(Modifier.height(14.dp))
            PhysicalDPad(
                vm = vm,
                size = 180.dp,
                outerColor = Color(0xFF151515),
                centerColor = Color(0xFF0D0D0D)
            )
            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundRemoteButton("←", 46.dp, Color(0xFF242424), Color.White, 24) {
                    vm.sendKey(KeyCodes.BACK)
                }
                RoundRemoteButton("★", 50.dp, Color(0xFFF2F0ED), Color(0xFFA52B93), 28) {
                    vm.sendKey(KeyCodes.BOOKMARK)
                }
                RoundRemoteButton("LIVE", 46.dp, Color(0xFF242424), Color.White, 10) {
                    vm.sendKey(KeyCodes.TV)
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PhysicalRocker(
                    topLabel = "+",
                    middleLabel = "VOL",
                    bottomLabel = "−",
                    width = 58.dp,
                    height = 118.dp,
                    bg = Color(0xFF202020),
                    fg = Color(0xFFF2F2F2),
                    onTop = { vm.sendKey(KeyCodes.VOLUME_UP) },
                    onBottom = { vm.sendKey(KeyCodes.VOLUME_DOWN) },
                    onTopLong = { vm.sendLongKey(KeyCodes.VOLUME_UP) },
                    onBottomLong = { vm.sendLongKey(KeyCodes.VOLUME_DOWN) }
                )

                RoundRemoteButton("▦", 50.dp, Color(0xFF242424), Color.White, 24) {
                    vm.sendKey(KeyCodes.APP_SWITCH)
                }

                PhysicalRocker(
                    topLabel = "+",
                    middleLabel = "CH",
                    bottomLabel = "−",
                    width = 58.dp,
                    height = 118.dp,
                    bg = Color(0xFF202020),
                    fg = Color(0xFFF2F2F2),
                    onTop = { vm.sendKey(KeyCodes.CHANNEL_UP) },
                    onBottom = { vm.sendKey(KeyCodes.CHANNEL_DOWN) },
                    onTopLong = { vm.sendLongKey(KeyCodes.CHANNEL_UP) },
                    onBottomLong = { vm.sendLongKey(KeyCodes.CHANNEL_DOWN) }
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RoundRemoteButton("NETFLIX", 52.dp, Color(0xFFF3F0ED), Color(0xFFE01820), 8) {
                    vm.launch(AppLinks.NETFLIX)
                }
                RoundRemoteButton("▶", 52.dp, Color(0xFFF3F0ED), Color(0xFFFF151F), 22) {
                    vm.launch(AppLinks.YOUTUBE)
                }
                RoundRemoteButton("prime\nvideo", 52.dp, Color(0xFFF3F0ED), Color(0xFF2B3138), 8) {
                    vm.launch(AppLinks.PRIME_VIDEO)
                }
            }

            Spacer(Modifier.height(14.dp))

            NumberStrip(vm, listOf("1", "2", "3"))
            Spacer(Modifier.height(8.dp))
            NumberStrip(vm, listOf("4", "5", "6"))
            Spacer(Modifier.height(8.dp))
            NumberStrip(vm, listOf("7", "8", "9"))
            Spacer(Modifier.height(8.dp))
            NumberStrip(vm, listOf("MUTE", "0", "LC"), lastRow = true)

            Spacer(Modifier.height(18.dp))
            Text(
                "סלקום tv",
                color = Color(0xFF202020),
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(Modifier.height(4.dp))
        }
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun AssistantDotsButton(onClick: () -> Unit) {
    Box(
        Modifier
            .size(43.dp)
            .clip(CircleShape)
            .background(Color(0xFF252525))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.offset(x = (-5).dp, y = (-2).dp).size(12.dp).background(Color(0xFF3F9BFF), CircleShape))
        Box(Modifier.offset(x = 5.dp, y = (-5).dp).size(5.dp).background(Color(0xFFE84C3D), CircleShape))
        Box(Modifier.offset(x = 7.dp, y = 3.dp).size(6.dp).background(Color(0xFFF2C431), CircleShape))
        Box(Modifier.offset(x = 1.dp, y = 7.dp).size(5.dp).background(Color(0xFF3EC26F), CircleShape))
    }
}

@Composable
private fun NumberStrip(
    vm: RemoteViewModel,
    labels: List<String>,
    lastRow: Boolean = false
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(43.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF1C1C1D)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        labels.forEachIndexed { index, label ->
            if (index > 0) {
                Box(
                    Modifier
                        .width(1.dp)
                        .fillMaxHeight(0.7f)
                        .background(Color(0xFF343434))
                )
            }

            RemoteButton(
                text = label,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                bg = Color.Transparent,
                fg = Color(0xFFEDEDED),
                radius = 0.dp
            ) {
                when {
                    lastRow && label == "MUTE" -> vm.sendKey(KeyCodes.VOLUME_MUTE)
                    lastRow && label == "LC" -> vm.sendKey(KeyCodes.LAST_CHANNEL)
                    else -> vm.sendKey(KeyCodes.DIGIT_0 + label.toInt())
                }
            }
        }
    }
}
