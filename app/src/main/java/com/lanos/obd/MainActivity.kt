package com.lanos.obd

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val btAdapter = getSystemService(BluetoothManager::class.java)?.adapter
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                LanosSimpleScreen(btAdapter)
            }
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
fun LanosSimpleScreen(btAdapter: BluetoothAdapter?) {
    val context = LocalContext.current
    val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN)
    } else {
        emptyArray()
    }

    var granted by remember {
        mutableStateOf(
            permissions.isEmpty() || permissions.all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { res -> granted = res.values.all { it } }

    var selectedDevice by remember { mutableStateOf<BluetoothDevice?>(null) }
    val paired: List<BluetoothDevice> = remember(granted, btAdapter) {
        if (granted && btAdapter != null) btAdapter.bondedDevices.toList() else emptyList()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Lanos 1.5 Scan Free",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text("Chevrolet Lanos 1.5 (A15SMS • Delco MR-140) • Без рекламы")

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Статус: ${if (selectedDevice != null) "Выбран ${selectedDevice?.name ?: selectedDevice?.address}" else "Адаптер не выбран"}")
                Text("Обороты: -- rpm  |  Скорость: -- km/h")
                Text("ОЖ: -- °C  |  Напряжение: -- V")
            }
        }

        if (!granted) {
            Button(onClick = { launcher.launch(permissions) }, modifier = Modifier.fillMaxWidth()) {
                Text("Разрешить Bluetooth")
            }
        } else {
            Text("Выберите ваш ELM327 из сопряжённых устройств:", fontWeight = FontWeight.SemiBold)
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(paired, key = { it.address }) { dev ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(dev.name ?: "Bluetooth OBD", fontWeight = FontWeight.Bold)
                                Text(dev.address, style = MaterialTheme.typography.bodySmall)
                            }
                            Button(onClick = { selectedDevice = dev }) {
                                Text("Выбрать")
                            }
                        }
                    }
                }
            }
        }
    }
}
