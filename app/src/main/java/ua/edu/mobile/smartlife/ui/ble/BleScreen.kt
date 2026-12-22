package ua.edu.mobile.smartlife.ui.ble

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import ua.edu.mobile.smartlife.data.ble.BleDevice
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton

@Composable
fun BleScreen(
    onBack: () -> Unit,
    onSavePulse: (Int) -> Unit
) {
    val context = LocalContext.current
    val viewModel = remember(context) { BleViewModel(context.applicationContext) }
    val state by viewModel.uiState.collectAsState()
    val bluetoothManager = remember(context) {
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    }
    val permissions = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) listOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT
        ) else listOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }
    var permissionsGranted by remember { mutableStateOf(permissions.all { hasPermission(context, it) }) }
    var bluetoothEnabled by remember { mutableStateOf(false) }
    var bluetoothError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        permissionsGranted = permissions.all { hasPermission(context, it) }
        if (permissionsGranted) bluetoothEnabled = isBluetoothEnabled(bluetoothManager)
    }
    val enableBluetoothLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        bluetoothEnabled = isBluetoothEnabled(bluetoothManager)
        bluetoothError = if (bluetoothEnabled) null else "Bluetooth не було ввімкнено."
    }

    LaunchedEffect(Unit) {
        permissionsGranted = permissions.all { hasPermission(context, it) }
        if (permissionsGranted) bluetoothEnabled = isBluetoothEnabled(bluetoothManager)
    }
    DisposableEffect(viewModel) {
        onDispose { viewModel.stopScan(); viewModel.disconnect() }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад"
                )
            }

            Text(
                "Bluetooth LE",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
        Text("Пошук і підключення до BLE-пульсометра", style = MaterialTheme.typography.bodyMedium)

        if (!permissionsGranted) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Потрібен доступ до Bluetooth", style = MaterialTheme.typography.titleMedium)
                    Text("Дозвіл потрібен, щоб знаходити поблизу фітнес-браслети та пульсометри й отримувати з них дані.")
                    Button(onClick = { permissionLauncher.launch(permissions.toTypedArray()) }) {
                        Text("Надати дозвіл")
                    }
                }
            }
        } else if (bluetoothManager.adapter == null) {
            Text("Цей пристрій не підтримує Bluetooth.", color = MaterialTheme.colorScheme.error)
        } else if (!bluetoothEnabled) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Bluetooth вимкнено", style = MaterialTheme.typography.titleMedium)
                    Text("Увімкніть Bluetooth, щоб почати пошук пристроїв.")
                    Button(onClick = {
                        try {
                            enableBluetoothLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                        } catch (_: SecurityException) {
                            bluetoothError = "Немає дозволу на керування Bluetooth."
                        }
                    }) { Text("Увімкнути Bluetooth") }
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = viewModel::startScan, enabled = !state.isScanning && !state.isConnected) {
                    Text("Сканувати")
                }
                OutlinedButton(onClick = viewModel::stopScan, enabled = state.isScanning) {
                    Text("Зупинити")
                }
            }
            if (state.isScanning) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator()
                    Text("Пошук пристроїв…")
                }
            }
        }

        bluetoothError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.error?.let { error ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(error, color = MaterialTheme.colorScheme.onErrorContainer)
                    OutlinedButton(onClick = viewModel::clearError) { Text("Закрити") }
                }
            }
        }

        if (state.isConnected || state.connectedAddress != null) {
            ConnectionInfo(state, viewModel::disconnect, onSavePulse)
        }

        Text("Знайдені пристрої (${state.devices.size})", style = MaterialTheme.typography.titleMedium)
        if (state.devices.isEmpty() && !state.isScanning) {
            Text("Пристрої не знайдено. Натисніть «Сканувати».", style = MaterialTheme.typography.bodyMedium)
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.devices, key = { it.address }) { device ->
                BleDeviceCard(
                    device = device,
                    isConnected = state.connectedAddress == device.address && state.isConnected,
                    enabled = permissionsGranted && bluetoothEnabled && !state.isConnected,
                    onConnect = { viewModel.connect(device.address) }
                )
            }
        }
    }
}

@Composable
private fun BleDeviceCard(device: BleDevice, isConnected: Boolean, enabled: Boolean, onConnect: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(device.name ?: "Невідомий пристрій", style = MaterialTheme.typography.titleMedium)
            Text("Адреса: ${device.address}", style = MaterialTheme.typography.bodySmall)
            Text("RSSI: ${device.rssi} dBm")
            Text("Рівень сигналу: ${signalDescription(device.rssi)}")
            Text("Орієнтовна відстань: ${device.distanceCategory}")
            Button(onClick = onConnect, enabled = enabled && !isConnected, modifier = Modifier.fillMaxWidth()) {
                Text(if (isConnected) "Підключено" else "Підключитися")
            }
        }
    }
}

@Composable
private fun ConnectionInfo(state: BleUiState, onDisconnect: () -> Unit, onSavePulse: (Int) -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Підключений пристрій", style = MaterialTheme.typography.titleMedium)
            Text("Пульс: ${state.heartRate?.let { "$it уд/хв" } ?: "Очікування даних"}")
            Text("Заряд батареї: ${state.batteryLevel?.let { "$it%" } ?: "Недоступний"}")
            Text("GATT-сервіси:")
            if (state.services.isEmpty()) Text("Сервіси ще не отримані")
            else state.services.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
            Button(onClick = { state.heartRate?.let(onSavePulse) }, enabled = state.heartRate != null,
                modifier = Modifier.fillMaxWidth()) { Text("Зберегти пульс у журнал") }
            OutlinedButton(onClick = onDisconnect, modifier = Modifier.fillMaxWidth()) { Text("Відключитися") }
        }
    }
}

private fun hasPermission(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

private fun isBluetoothEnabled(manager: BluetoothManager): Boolean = try {
    manager.adapter?.isEnabled == true
} catch (_: SecurityException) { false }

private fun signalDescription(rssi: Int): String = when {
    rssi >= -60 -> "Сильний"
    rssi >= -75 -> "Середній"
    else -> "Слабкий"
}
