package com.tom.toshibaremote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
        val connected by vm.connected.collectAsState()
        val state by vm.setupState.collectAsState()
        Surface(Modifier.fillMaxSize()) {
            if (!connected) SetupScreen(vm, state) else RemoteHome(vm)
        }
    }
}

@Composable
private fun SetupScreen(vm: RemoteViewModel, state: RemoteViewModel.SetupState) {
    val devices by vm.devices.collectAsState()
    val host by vm.host.collectAsState()
    val error by vm.error.collectAsState()
    var pin by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 24.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(72.dp))
        Text("TOM REMOTE", fontSize = 30.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
        Text("Toshiba 65\" • Android TV", color = Color(0xFFA8AFBA))
        Spacer(Modifier.height(30.dp))

        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF151920)), shape = RoundedCornerShape(26.dp)) {
            Column(Modifier.padding(20.dp)) {
                Text("חיבור לטלוויזיה", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("הטלפון והטלוויזיה צריכים להיות על אותה רשת Wi‑Fi.", color = Color(0xFFABB3BF))
                Spacer(Modifier.height(18.dp))
                Button(onClick = vm::scan, modifier = Modifier.fillMaxWidth()) { Text("חפש טלוויזיה אוטומטית") }
                devices.forEach { device ->
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = { vm.setHost(device.host); vm.beginPairing(device.host) }, modifier = Modifier.fillMaxWidth()) {
                        Text("${device.name}  •  ${device.host}")
                    }
                }
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = host,
                    onValueChange = vm::setHost,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("IP של הטלוויזיה") },
                    placeholder = { Text("192.168.1.50") }
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { vm.beginPairing() },
                    enabled = host.isNotBlank() && state != RemoteViewModel.SetupState.PAIRING,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (state == RemoteViewModel.SetupState.PAIRING) "מתחבר..." else "צימוד לטלוויזיה") }
            }
        }

        if (state == RemoteViewModel.SetupState.WAITING_FOR_PIN) {
            Spacer(Modifier.height(18.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF201B33)), shape = RoundedCornerShape(26.dp)) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("הקוד כבר אמור להופיע על ה־TV", fontWeight = FontWeight.Bold)
                    Text("הזן את קוד ה־6 תווים (0-9, A-F)", color = Color(0xFFC9C1EB))
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.uppercase().take(6) },
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontSize = 24.sp, letterSpacing = 5.sp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { vm.finishPairing(pin) }, enabled = pin.length == 6) { Text("אישור וחיבור") }
                }
            }
        }

        error?.let {
            Spacer(Modifier.height(16.dp))
            Text(it, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(40.dp))
        Text("השליטה מקומית בלבד • בלי ענן • בלי חשבון", color = Color(0xFF727A86), fontSize = 12.sp)
    }
}

@Composable
private fun RemoteHome(vm: RemoteViewModel) {
    val style by vm.style.collectAsState()
    Column(Modifier.fillMaxSize().background(Color(0xFF090B0E))) {
        Row(
            Modifier.fillMaxWidth().padding(top = 46.dp, start = 18.dp, end = 18.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Toshiba 65\"", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("● מחובר", color = Color(0xFF67D391), fontSize = 12.sp)
            }
            TextButton(onClick = vm::forgetTv) { Text("החלף TV") }
        }

        Row(
            Modifier.align(Alignment.CenterHorizontally).padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { vm.chooseStyle(RemoteViewModel.RemoteStyle.BLACK) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (style == RemoteViewModel.RemoteStyle.BLACK) Color(0xFF3A414C) else Color(0xFF171B21)
                )
            ) { Text("השלט השחור") }
            Button(
                onClick = { vm.chooseStyle(RemoteViewModel.RemoteStyle.WHITE) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (style == RemoteViewModel.RemoteStyle.WHITE) Color(0xFF3A414C) else Color(0xFF171B21)
                )
            ) { Text("CT-95003") }
        }

        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            when (style) {
                RemoteViewModel.RemoteStyle.BLACK -> BlackRemote(vm)
                RemoteViewModel.RemoteStyle.WHITE -> WhiteRemote(vm)
            }
        }
    }
}
