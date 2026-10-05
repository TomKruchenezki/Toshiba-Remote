package com.tom.toshibaremote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tom.toshibaremote.RemoteViewModel

@Composable
fun RemoteApp(vm: RemoteViewModel) {
    TomRemoteTheme {
        val showSetup by vm.showSetup.collectAsState()
        val activePaired by vm.activePaired.collectAsState()

        Surface(Modifier.fillMaxSize()) {
            if (showSetup || !activePaired) {
                SetupScreen(vm)
            } else {
                RemoteHome(vm)
            }
        }
    }
}

@Composable
private fun SetupScreen(vm: RemoteViewModel) {
    val devices by vm.devices.collectAsState()
    val state by vm.setupState.collectAsState()
    val error by vm.error.collectAsState()
    val profile by vm.setupProfile.collectAsState()
    val host by vm.setupHost.collectAsState()
    val blackPaired by vm.blackPaired.collectAsState()
    val whitePaired by vm.whitePaired.collectAsState()
    val blackConnected by vm.blackConnected.collectAsState()
    val whiteConnected by vm.whiteConnected.collectAsState()

    var pin by remember(profile) { mutableStateOf("") }

    val profilePaired = if (profile == RemoteViewModel.RemoteStyle.BLACK) blackPaired else whitePaired
    val profileConnected = if (profile == RemoteViewModel.RemoteStyle.BLACK) blackConnected else whiteConnected

    val sortedDevices = remember(devices, profile) {
        devices.sortedWith(
            compareByDescending<com.tom.toshibaremote.protocol.TvDiscovery.TvDevice> {
                when (profile) {
                    RemoteViewModel.RemoteStyle.BLACK -> it.name.contains("cellcom", ignoreCase = true)
                    RemoteViewModel.RemoteStyle.WHITE -> !it.name.contains("cellcom", ignoreCase = true)
                }
            }.thenBy { it.name.lowercase() }
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF090B0E))
            .padding(horizontal = 22.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(52.dp))

        Text(
            "TOM REMOTE",
            fontSize = 30.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )
        Text(
            "שני שלטים • שני מכשירים",
            color = Color(0xFFA8AFBA),
            fontSize = 14.sp
        )

        Spacer(Modifier.height(22.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            ProfileButton(
                title = "סלקום",
                subtitle = "השלט השחור",
                selected = profile == RemoteViewModel.RemoteStyle.BLACK,
                connected = blackConnected,
                modifier = Modifier.weight(1f)
            ) {
                vm.selectSetupProfile(RemoteViewModel.RemoteStyle.BLACK)
            }

            ProfileButton(
                title = "Toshiba",
                subtitle = "CT-95003",
                selected = profile == RemoteViewModel.RemoteStyle.WHITE,
                connected = whiteConnected,
                modifier = Modifier.weight(1f)
            ) {
                vm.selectSetupProfile(RemoteViewModel.RemoteStyle.WHITE)
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF151920)),
            shape = RoundedCornerShape(26.dp)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    if (profile == RemoteViewModel.RemoteStyle.BLACK) {
                        "חיבור השלט השחור ל־Cellcom TV"
                    } else {
                        "חיבור CT-95003 לטלוויזיית Toshiba"
                    },
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(7.dp))

                Text(
                    "הטלפון והמכשיר צריכים להיות מחוברים לאותה רשת Wi-Fi. לכל שלט נשמר חיבור עצמאי.",
                    color = Color(0xFFABB3BF),
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(15.dp))

                if (profilePaired) {
                    Text(
                        if (profileConnected) "● החיבור הזה פעיל" else "● החיבור שמור, מנסה להתחבר",
                        color = if (profileConnected) Color(0xFF67D391) else Color(0xFFE1B655),
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(10.dp))
                }

                Button(
                    onClick = vm::scan,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("חפש מכשירים ברשת")
                }

                if (sortedDevices.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "מכשירים שנמצאו",
                        color = Color(0xFF8F98A5),
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(6.dp))

                    sortedDevices.forEach { device ->
                        val recommended = when (profile) {
                            RemoteViewModel.RemoteStyle.BLACK ->
                                device.name.contains("cellcom", ignoreCase = true)

                            RemoteViewModel.RemoteStyle.WHITE ->
                                !device.name.contains("cellcom", ignoreCase = true)
                        }

                        OutlinedButton(
                            onClick = { vm.setSetupHost(device.host) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (recommended) Color(0xFF8B6BFF) else Color(0xFFD5D8DE)
                            )
                        ) {
                            Text(
                                buildString {
                                    if (recommended) append("★ ")
                                    append(device.name)
                                    append("  •  ")
                                    append(device.host)
                                },
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = host,
                    onValueChange = vm::setSetupHost,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = {
                        Text(
                            if (profile == RemoteViewModel.RemoteStyle.BLACK) {
                                "IP של Cellcom TV"
                            } else {
                                "IP של Toshiba"
                            }
                        )
                    },
                    placeholder = { Text("192.168.1.50") }
                )

                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = { vm.beginPairing() },
                    enabled = host.isNotBlank() &&
                        state != RemoteViewModel.SetupState.PAIRING &&
                        state != RemoteViewModel.SetupState.CONNECTING,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        when (state) {
                            RemoteViewModel.SetupState.PAIRING -> "פותח צימוד..."
                            RemoteViewModel.SetupState.CONNECTING -> "מתחבר..."
                            else -> if (profilePaired) "צימוד מחדש" else "צימוד למכשיר"
                        }
                    )
                }
            }
        }

        if (state == RemoteViewModel.SetupState.WAITING_FOR_PIN) {
            Spacer(Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF201B33)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "קוד הצימוד אמור להופיע עכשיו על המסך",
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "הזן את קוד 6 התווים (0-9, A-F)",
                        color = Color(0xFFC9C1EB),
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pin,
                        onValueChange = {
                            pin = it
                                .uppercase()
                                .filter { ch -> ch in "0123456789ABCDEF" }
                                .take(6)
                        },
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(
                            textAlign = TextAlign.Center,
                            fontSize = 24.sp,
                            letterSpacing = 5.sp
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { vm.finishPairing(pin) },
                        enabled = pin.length == 6
                    ) {
                        Text("אישור וחיבור")
                    }
                }
            }
        }

        error?.let {
            Spacer(Modifier.height(14.dp))
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                fontSize = 12.sp
            )
        }

        if (profilePaired) {
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = vm::closeSetup) {
                    Text("חזרה לשלט")
                }
                TextButton(onClick = { vm.forgetTv(profile) }) {
                    Text("שכח חיבור")
                }
            }
        }

        Spacer(Modifier.height(30.dp))
        Text(
            "כל שלט שומר מכשיר וצימוד משלו • השליטה מקומית בלבד",
            color = Color(0xFF727A86),
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(34.dp))
    }
}

@Composable
private fun ProfileButton(
    title: String,
    subtitle: String,
    selected: Boolean,
    connected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(72.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Color(0xFF3A414C) else Color(0xFF171B21)
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, fontSize = 10.sp, color = Color(0xFFB7BDC7))
            Text(
                if (connected) "● מחובר" else "○",
                fontSize = 9.sp,
                color = if (connected) Color(0xFF67D391) else Color(0xFF747B87)
            )
        }
    }
}

@Composable
private fun RemoteHome(vm: RemoteViewModel) {
    val style by vm.style.collectAsState()
    val blackConnected by vm.blackConnected.collectAsState()
    val whiteConnected by vm.whiteConnected.collectAsState()
    val activeName by vm.activeName.collectAsState()
    val activeHost by vm.activeHost.collectAsState()
    val error by vm.error.collectAsState()

    val activeConnected = if (style == RemoteViewModel.RemoteStyle.BLACK) {
        blackConnected
    } else {
        whiteConnected
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF090B0E))
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 42.dp, start = 18.dp, end = 18.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (style == RemoteViewModel.RemoteStyle.BLACK) "Cellcom TV" else "Toshiba 65\"",
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )
                Text(
                    if (activeConnected) {
                        "● מחובר • $activeName"
                    } else {
                        "● מתחבר • $activeHost"
                    },
                    color = if (activeConnected) Color(0xFF67D391) else Color(0xFFE1B655),
                    fontSize = 11.sp
                )
            }

            TextButton(onClick = { vm.openSetup(style) }) {
                Text("חיבור")
            }
        }

        Row(
            Modifier
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { vm.chooseStyle(RemoteViewModel.RemoteStyle.BLACK) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (style == RemoteViewModel.RemoteStyle.BLACK) {
                        Color(0xFF3A414C)
                    } else {
                        Color(0xFF171B21)
                    }
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(if (blackConnected) "● סלקום" else "○ סלקום")
            }

            Button(
                onClick = { vm.chooseStyle(RemoteViewModel.RemoteStyle.WHITE) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (style == RemoteViewModel.RemoteStyle.WHITE) {
                        Color(0xFF3A414C)
                    } else {
                        Color(0xFF171B21)
                    }
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(if (whiteConnected) "● CT-95003" else "○ CT-95003")
            }
        }

        error?.let {
            Text(
                it,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp),
                color = MaterialTheme.colorScheme.error,
                fontSize = 10.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(9.dp))

        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            when (style) {
                RemoteViewModel.RemoteStyle.BLACK -> BlackRemote(vm)
                RemoteViewModel.RemoteStyle.WHITE -> WhiteRemote(vm)
            }
        }
    }
}
