
package ua.edu.mobile.smartlife.data.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothStatusCodes
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Build
import android.os.ParcelUuid
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.UUID

data class BleDevice(
    val name: String?,
    val address: String,
    val rssi: Int,
    val distanceCategory: String = estimateDistance(rssi)
)

interface BleConnectionListener {
    fun onConnectionStateChanged(connected: Boolean)
    fun onServicesDiscovered(services: List<String>)
    fun onHeartRateReceived(heartRate: Int)
    fun onBatteryLevelReceived(level: Int)
    fun onError(message: String)
}

class BleManager(context: Context) {

    private val appContext = context.applicationContext

    private val bluetoothManager =
        appContext.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager

    private val bluetoothAdapter: BluetoothAdapter?
        get() = bluetoothManager.adapter

    private var bluetoothGatt: BluetoothGatt? = null

    companion object {
        val HEART_RATE_SERVICE_UUID: UUID =
            UUID.fromString("0000180D-0000-1000-8000-00805F9B34FB")

        val HEART_RATE_MEASUREMENT_UUID: UUID =
            UUID.fromString("00002A37-0000-1000-8000-00805F9B34FB")

        val BATTERY_SERVICE_UUID: UUID =
            UUID.fromString("0000180F-0000-1000-8000-00805F9B34FB")

        val BATTERY_LEVEL_UUID: UUID =
            UUID.fromString("00002A19-0000-1000-8000-00805F9B34FB")

        val CLIENT_CHARACTERISTIC_CONFIG_UUID: UUID =
            UUID.fromString("00002902-0000-1000-8000-00805F9B34FB")
    }

    @SuppressLint("MissingPermission")
    fun scan(): Flow<BleDevice> = callbackFlow {
        val scanner = bluetoothAdapter?.bluetoothLeScanner

        if (scanner == null) {
            close(IllegalStateException("BLE-сканер недоступний"))
            return@callbackFlow
        }

        val filter = ScanFilter.Builder()
            .setServiceUuid(ParcelUuid(HEART_RATE_SERVICE_UUID))
            .build()

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        val callback = object : ScanCallback() {

            override fun onScanResult(
                callbackType: Int,
                result: ScanResult
            ) {
                val device = result.device

                trySend(
                    BleDevice(
                        name = device.name ?: "Невідомий пристрій",
                        address = device.address,
                        rssi = result.rssi
                    )
                )
            }

            override fun onScanFailed(errorCode: Int) {
                close(
                    IllegalStateException(
                        "Помилка BLE-сканування: $errorCode"
                    )
                )
            }
        }

        try {
            scanner.startScan(listOf(filter), settings, callback)
        } catch (_: SecurityException) {
            close(
                SecurityException("Немає дозволу на BLE-сканування")
            )
            return@callbackFlow
        }

        awaitClose {
            try {
                scanner.stopScan(callback)
            } catch (_: SecurityException) {
                // Дозвіл міг бути відкликаний під час сканування.
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun connect(
        address: String,
        listener: BleConnectionListener
    ) {
        val adapter = bluetoothAdapter

        if (adapter == null || !adapter.isEnabled) {
            listener.onError("Bluetooth вимкнений або недоступний")
            return
        }

        closeConnection()

        try {
            val device = adapter.getRemoteDevice(address)

            @Suppress("DEPRECATION")
            bluetoothGatt = device.connectGatt(
                appContext,
                false,
                createGattCallback(listener),
                BluetoothDevice.TRANSPORT_LE
            )
        } catch (_: SecurityException) {
            listener.onError("Немає дозволу на підключення Bluetooth")
        } catch (_: IllegalArgumentException) {
            listener.onError("Некоректна адреса BLE-пристрою")
        }
    }

    private fun createGattCallback(
        listener: BleConnectionListener
    ): BluetoothGattCallback {

        return object : BluetoothGattCallback() {

            @SuppressLint("MissingPermission")
            override fun onConnectionStateChange(
                gatt: BluetoothGatt,
                status: Int,
                newState: Int
            ) {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    listener.onError("Помилка GATT: $status")
                    listener.onConnectionStateChanged(false)
                    gatt.close()

                    if (bluetoothGatt === gatt) {
                        bluetoothGatt = null
                    }
                    return
                }

                when (newState) {
                    BluetoothProfile.STATE_CONNECTED -> {
                        listener.onConnectionStateChanged(true)
                        gatt.discoverServices()
                    }

                    BluetoothProfile.STATE_DISCONNECTED -> {
                        listener.onConnectionStateChanged(false)
                        gatt.close()

                        if (bluetoothGatt === gatt) {
                            bluetoothGatt = null
                        }
                    }
                }
            }

            @SuppressLint("MissingPermission")
            override fun onServicesDiscovered(
                gatt: BluetoothGatt,
                status: Int
            ) {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    listener.onError("Не вдалося отримати GATT-сервіси")
                    return
                }

                listener.onServicesDiscovered(
                    gatt.services.map { it.uuid.toString() }
                )

                val heartRateCharacteristic = gatt
                    .getService(HEART_RATE_SERVICE_UUID)
                    ?.getCharacteristic(HEART_RATE_MEASUREMENT_UUID)

                if (heartRateCharacteristic != null) {
                    val started = enableHeartRateNotifications(
                        gatt,
                        heartRateCharacteristic,
                        listener
                    )

                    if (!started) {
                        readBatteryLevel(gatt, listener)
                    }
                } else {
                    listener.onError(
                        "Пристрій не підтримує сервіс вимірювання пульсу"
                    )
                    readBatteryLevel(gatt, listener)
                }
            }

            @SuppressLint("MissingPermission")
            override fun onDescriptorWrite(
                gatt: BluetoothGatt,
                descriptor: BluetoothGattDescriptor,
                status: Int
            ) {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    listener.onError(
                        "Не вдалося налаштувати сповіщення пульсу"
                    )
                }

                readBatteryLevel(gatt, listener)
            }

            @Suppress("DEPRECATION")
            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic
            ) {
                val value = characteristic.value ?: return

                processCharacteristicValue(
                    characteristic,
                    value,
                    listener
                )
            }

            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                value: ByteArray
            ) {
                processCharacteristicValue(
                    characteristic,
                    value,
                    listener
                )
            }

            @Suppress("DEPRECATION")
            override fun onCharacteristicRead(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                status: Int
            ) {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    listener.onError("Не вдалося прочитати характеристику")
                    return
                }

                val value = characteristic.value ?: return

                processCharacteristicValue(
                    characteristic,
                    value,
                    listener
                )
            }

            override fun onCharacteristicRead(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                value: ByteArray,
                status: Int
            ) {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    listener.onError("Не вдалося прочитати характеристику")
                    return
                }

                processCharacteristicValue(
                    characteristic,
                    value,
                    listener
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun enableHeartRateNotifications(
        gatt: BluetoothGatt,
        characteristic: BluetoothGattCharacteristic,
        listener: BleConnectionListener
    ): Boolean {
        if (!gatt.setCharacteristicNotification(characteristic, true)) {
            listener.onError("Не вдалося увімкнути сповіщення пульсу")
            return false
        }

        val descriptor = characteristic.getDescriptor(
            CLIENT_CHARACTERISTIC_CONFIG_UUID
        )

        if (descriptor == null) {
            listener.onError("Не знайдено дескриптор CCCD")
            return false
        }

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                gatt.writeDescriptor(
                    descriptor,
                    BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                ) == BluetoothStatusCodes.SUCCESS
            } else {
                @Suppress("DEPRECATION")
                descriptor.value =
                    BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE

                @Suppress("DEPRECATION")
                gatt.writeDescriptor(descriptor)
            }
        } catch (_: SecurityException) {
            listener.onError("Немає дозволу на налаштування сповіщень")
            false
        }
    }

    @SuppressLint("MissingPermission")
    private fun readBatteryLevel(
        gatt: BluetoothGatt,
        listener: BleConnectionListener
    ) {
        val characteristic = gatt
            .getService(BATTERY_SERVICE_UUID)
            ?.getCharacteristic(BATTERY_LEVEL_UUID)

        if (characteristic == null) {
            listener.onError("Пристрій не підтримує читання рівня батареї")
            return
        }

        if (!gatt.readCharacteristic(characteristic)) {
            listener.onError("Не вдалося розпочати читання рівня батареї")
        }
    }

    private fun processCharacteristicValue(
        characteristic: BluetoothGattCharacteristic,
        value: ByteArray,
        listener: BleConnectionListener
    ) {
        when (characteristic.uuid) {
            HEART_RATE_MEASUREMENT_UUID -> {
                if (value.isEmpty()) return

                val flags = value[0].toInt() and 0xFF

                val heartRate = if ((flags and 0x01) == 0) {
                    value.getOrNull(1)?.toInt()?.and(0xFF)
                } else {
                    val low = value.getOrNull(1)?.toInt()?.and(0xFF)
                    val high = value.getOrNull(2)?.toInt()?.and(0xFF)

                    if (low != null && high != null) {
                        low or (high shl 8)
                    } else {
                        null
                    }
                }

                heartRate?.let(listener::onHeartRateReceived)
            }

            BATTERY_LEVEL_UUID -> {
                val level = value.firstOrNull()?.toInt()?.and(0xFF)
                level?.let(listener::onBatteryLevelReceived)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun closeConnection() {
        bluetoothGatt?.let { gatt ->
            try {
                gatt.disconnect()
                gatt.close()
            } catch (_: SecurityException) {
                gatt.close()
            }
        }

        bluetoothGatt = null
    }
}

private fun estimateDistance(rssi: Int): String {
    return when {
        rssi >= -60 -> "Близько"
        rssi >= -80 -> "Середньо"
        else -> "Далеко"
    }
}
