package com.tom.toshibaremote.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tom.toshibaremote.RemoteViewModel
import com.tom.toshibaremote.protocol.KeyCodes

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RemoteButton(
    text: String,
    modifier: Modifier = Modifier,
    bg: Color = Color(0xFF242830),
    fg: Color = Color.White,
    radius: Dp = 16.dp,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    Box(
        modifier
            .clip(RoundedCornerShape(radius))
            .background(bg)
            .combinedClickable(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
                onLongClick = onLongClick?.let { longAction ->
                    {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        longAction()
                    }
                }
            )
            .padding(horizontal = 8.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = fg, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RoundRemoteButton(
    text: String,
    size: Dp = 48.dp,
    bg: Color = Color(0xFF252A32),
    fg: Color = Color.White,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .combinedClickable(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
                onLongClick = onLongClick?.let { longAction ->
                    {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        longAction()
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = fg, fontWeight = FontWeight.Bold, fontSize = 17.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun DPad(vm: RemoteViewModel, light: Boolean = false, size: Dp = 220.dp) {
    val bg = if (light) Color(0xFF171A20) else Color(0xFF1A1E24)
    Box(Modifier.size(size).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        Column(
            Modifier.fillMaxSize().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            RoundRemoteButton("↑", 54.dp, Color.Transparent, onLongClick = { vm.sendLongKey(KeyCodes.DPAD_UP) }) { vm.sendKey(KeyCodes.DPAD_UP) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                RoundRemoteButton("←", 54.dp, Color.Transparent, onLongClick = { vm.sendLongKey(KeyCodes.DPAD_LEFT) }) { vm.sendKey(KeyCodes.DPAD_LEFT) }
                RoundRemoteButton("OK", 74.dp, Color(0xFF303640), onLongClick = { vm.sendLongKey(KeyCodes.DPAD_CENTER) }) { vm.sendKey(KeyCodes.DPAD_CENTER) }
                RoundRemoteButton("→", 54.dp, Color.Transparent, onLongClick = { vm.sendLongKey(KeyCodes.DPAD_RIGHT) }) { vm.sendKey(KeyCodes.DPAD_RIGHT) }
            }
            RoundRemoteButton("↓", 54.dp, Color.Transparent, onLongClick = { vm.sendLongKey(KeyCodes.DPAD_DOWN) }) { vm.sendKey(KeyCodes.DPAD_DOWN) }
        }
    }
}

@Composable
fun Rocker(
    title: String,
    topLabel: String = "+",
    bottomLabel: String = "−",
    light: Boolean = false,
    onTop: () -> Unit,
    onBottom: () -> Unit,
    onTopLong: (() -> Unit)? = null,
    onBottomLong: (() -> Unit)? = null
) {
    val bg = if (light) Color(0xFFE3E1DC) else Color(0xFF242830)
    val fg = if (light) Color(0xFF181A1D) else Color.White
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, color = fg, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        Spacer(Modifier.height(4.dp))
        RemoteButton(topLabel, Modifier.width(64.dp), bg, fg, radius = 18.dp, onLongClick = onTopLong, onClick = onTop)
        Spacer(Modifier.height(4.dp))
        RemoteButton(bottomLabel, Modifier.width(64.dp), bg, fg, radius = 18.dp, onLongClick = onBottomLong, onClick = onBottom)
    }
}

@Composable
fun VolumeChannel(vm: RemoteViewModel, light: Boolean = false, center: @Composable () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Rocker(
            title = "VOL",
            light = light,
            onTop = { vm.sendKey(KeyCodes.VOLUME_UP) },
            onBottom = { vm.sendKey(KeyCodes.VOLUME_DOWN) },
            onTopLong = { vm.sendLongKey(KeyCodes.VOLUME_UP) },
            onBottomLong = { vm.sendLongKey(KeyCodes.VOLUME_DOWN) }
        )
        center()
        Rocker(
            title = "CH",
            light = light,
            onTop = { vm.sendKey(KeyCodes.CHANNEL_UP) },
            onBottom = { vm.sendKey(KeyCodes.CHANNEL_DOWN) },
            onTopLong = { vm.sendLongKey(KeyCodes.CHANNEL_UP) },
            onBottomLong = { vm.sendLongKey(KeyCodes.CHANNEL_DOWN) }
        )
    }
}
