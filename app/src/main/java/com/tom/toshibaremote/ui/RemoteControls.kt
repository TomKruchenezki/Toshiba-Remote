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
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = fg,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RoundRemoteButton(
    text: String,
    size: Dp = 48.dp,
    bg: Color = Color(0xFF252A32),
    fg: Color = Color.White,
    fontSize: Int = 17,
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
        Text(
            text,
            color = fg,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize.sp,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HitArea(
    modifier: Modifier,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    Box(
        modifier.combinedClickable(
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
    )
}

/**
 * Navigation ring matching the Cellcom remote: no printed arrows on the real remote,
 * but the four invisible quadrants are fully tappable.
 */
@Composable
fun PhysicalDPad(
    vm: RemoteViewModel,
    size: Dp = 184.dp,
    outerColor: Color = Color(0xFF171717),
    centerColor: Color = Color(0xFF101010)
) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(outerColor),
        contentAlignment = Alignment.Center
    ) {
        HitArea(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.58f)
                .height(size * 0.34f),
            onLongClick = { vm.sendLongKey(KeyCodes.DPAD_UP) }
        ) { vm.sendKey(KeyCodes.DPAD_UP) }

        HitArea(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.58f)
                .height(size * 0.34f),
            onLongClick = { vm.sendLongKey(KeyCodes.DPAD_DOWN) }
        ) { vm.sendKey(KeyCodes.DPAD_DOWN) }

        HitArea(
            Modifier
                .align(Alignment.CenterStart)
                .width(size * 0.34f)
                .fillMaxHeight(0.58f),
            onLongClick = { vm.sendLongKey(KeyCodes.DPAD_LEFT) }
        ) { vm.sendKey(KeyCodes.DPAD_LEFT) }

        HitArea(
            Modifier
                .align(Alignment.CenterEnd)
                .width(size * 0.34f)
                .fillMaxHeight(0.58f),
            onLongClick = { vm.sendLongKey(KeyCodes.DPAD_RIGHT) }
        ) { vm.sendKey(KeyCodes.DPAD_RIGHT) }

        RoundRemoteButton(
            text = "",
            size = size * 0.43f,
            bg = centerColor,
            onLongClick = { vm.sendLongKey(KeyCodes.DPAD_CENTER) }
        ) { vm.sendKey(KeyCodes.DPAD_CENTER) }
    }
}

/** Square navigation area used by the Toshiba CT-95003. */
@Composable
fun SquareDPad(
    vm: RemoteViewModel,
    width: Dp = 214.dp,
    height: Dp = 190.dp,
    bg: Color = Color(0xFF101116)
) {
    Box(
        Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(28.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        HitArea(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth(0.58f)
                .height(height * 0.35f),
            onLongClick = { vm.sendLongKey(KeyCodes.DPAD_UP) }
        ) { vm.sendKey(KeyCodes.DPAD_UP) }

        HitArea(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.58f)
                .height(height * 0.35f),
            onLongClick = { vm.sendLongKey(KeyCodes.DPAD_DOWN) }
        ) { vm.sendKey(KeyCodes.DPAD_DOWN) }

        HitArea(
            Modifier
                .align(Alignment.CenterStart)
                .width(width * 0.35f)
                .fillMaxHeight(0.58f),
            onLongClick = { vm.sendLongKey(KeyCodes.DPAD_LEFT) }
        ) { vm.sendKey(KeyCodes.DPAD_LEFT) }

        HitArea(
            Modifier
                .align(Alignment.CenterEnd)
                .width(width * 0.35f)
                .fillMaxHeight(0.58f),
            onLongClick = { vm.sendLongKey(KeyCodes.DPAD_RIGHT) }
        ) { vm.sendKey(KeyCodes.DPAD_RIGHT) }

        RemoteButton(
            text = "",
            modifier = Modifier.size(58.dp),
            bg = Color(0xFF17191F),
            radius = 14.dp,
            onLongClick = { vm.sendLongKey(KeyCodes.DPAD_CENTER) }
        ) { vm.sendKey(KeyCodes.DPAD_CENTER) }
    }
}

@Composable
fun PhysicalRocker(
    topLabel: String,
    middleLabel: String,
    bottomLabel: String,
    width: Dp = 58.dp,
    height: Dp = 118.dp,
    bg: Color = Color(0xFF202124),
    fg: Color = Color.White,
    onTop: () -> Unit,
    onBottom: () -> Unit,
    onTopLong: (() -> Unit)? = null,
    onBottomLong: (() -> Unit)? = null
) {
    Column(
        Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(22.dp))
            .background(bg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RemoteButton(
            text = topLabel,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            bg = Color.Transparent,
            fg = fg,
            radius = 0.dp,
            onLongClick = onTopLong,
            onClick = onTop
        )

        Box(
            Modifier
                .fillMaxWidth()
                .weight(0.9f),
            contentAlignment = Alignment.Center
        ) {
            Text(
                middleLabel,
                color = fg,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }

        RemoteButton(
            text = bottomLabel,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            bg = Color.Transparent,
            fg = fg,
            radius = 0.dp,
            onLongClick = onBottomLong,
            onClick = onBottom
        )
    }
}

/* Legacy helpers retained for any future layouts. */
@Composable
fun DPad(vm: RemoteViewModel, light: Boolean = false, size: Dp = 220.dp) {
    val bg = if (light) Color(0xFF171A20) else Color(0xFF1A1E24)
    PhysicalDPad(vm = vm, size = size, outerColor = bg, centerColor = Color(0xFF303640))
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
    PhysicalRocker(
        topLabel = topLabel,
        middleLabel = title,
        bottomLabel = bottomLabel,
        bg = bg,
        fg = fg,
        onTop = onTop,
        onBottom = onBottom,
        onTopLong = onTopLong,
        onBottomLong = onBottomLong
    )
}

@Composable
fun VolumeChannel(
    vm: RemoteViewModel,
    light: Boolean = false,
    center: @Composable () -> Unit = {}
) {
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
