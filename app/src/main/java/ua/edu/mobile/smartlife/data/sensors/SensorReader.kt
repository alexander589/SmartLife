package ua.edu.mobile.smartlife.data.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class SensorReader(context: Context) {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    fun readings(
        type: Int,
        delay: Int = SensorManager.SENSOR_DELAY_UI
    ): Flow<FloatArray> = callbackFlow {

        val sensor = sensorManager.getDefaultSensor(type)

        if (sensor == null) {
            close()
            return@callbackFlow
        }

        val listener = object : SensorEventListener {

            override fun onSensorChanged(event: SensorEvent) {
                trySend(event.values.clone())
            }

            override fun onAccuracyChanged(
                sensor: Sensor,
                accuracy: Int
            ) {
            }
        }

        try {
            val registered = sensorManager.registerListener(
                listener,
                sensor,
                delay
            )

            if (!registered) {
                close()
                return@callbackFlow
            }
        } catch (exception: SecurityException) {
            close(exception)
            return@callbackFlow
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }

    fun hasSensor(type: Int): Boolean {
        return sensorManager.getDefaultSensor(type) != null
    }

    fun getSensor(type: Int): Sensor? {
        return sensorManager.getDefaultSensor(type)
    }
}
