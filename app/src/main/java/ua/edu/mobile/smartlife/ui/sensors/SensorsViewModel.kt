package ua.edu.mobile.smartlife.ui.sensors

import android.hardware.Sensor
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.stateIn
import ua.edu.mobile.smartlife.data.sensors.SensorReader
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

private const val GRAVITY = 9.81f
private const val SHAKE_THRESHOLD = 6f

data class SensorVector(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
)

data class MotionState(
    val magnitude: Float = GRAVITY,
    val pitch: Float = 0f,
    val roll: Float = 0f,
    val shakes: Int = 0
)

data class SensorAvailability(
    val accelerometer: Boolean = false,
    val gyroscope: Boolean = false,
    val light: Boolean = false,
    val proximity: Boolean = false,
    val stepCounter: Boolean = false
)

data class SensorsUiState(
    val accelerometer: SensorVector = SensorVector(),
    val gyroscope: SensorVector = SensorVector(),
    val light: Float? = null,
    val proximity: Float? = null,
    val steps: Float? = null,
    val motion: MotionState = MotionState(),
    val availability: SensorAvailability = SensorAvailability()
)

private data class SensorReadings(
    val accelerometer: SensorVector,
    val gyroscope: SensorVector,
    val light: Float?,
    val proximity: Float?,
    val steps: Float?
)

class SensorsViewModel(private val sensorReader: SensorReader) : ViewModel() {

    private val stepCounterPermissionGranted = MutableStateFlow(false)

    private val availability = SensorAvailability(
        accelerometer = sensorReader.hasSensor(Sensor.TYPE_ACCELEROMETER),
        gyroscope = sensorReader.hasSensor(Sensor.TYPE_GYROSCOPE),
        light = sensorReader.hasSensor(Sensor.TYPE_LIGHT),
        proximity = sensorReader.hasSensor(Sensor.TYPE_PROXIMITY),
        stepCounter = sensorReader.hasSensor(Sensor.TYPE_STEP_COUNTER)
    )

    val proximityMaxRange: Float?
        get() = sensorReader
            .getSensor(Sensor.TYPE_PROXIMITY)
            ?.maximumRange

    fun setStepCounterPermissionGranted(granted: Boolean) {
        stepCounterPermissionGranted.value = granted
    }

    private val accelerometerFlow =
        sensorReader.readings(Sensor.TYPE_ACCELEROMETER)
            .map { values ->
                SensorVector(
                    x = values.getOrElse(0) { 0f },
                    y = values.getOrElse(1) { 0f },
                    z = values.getOrElse(2) { 0f }
                )
            }
            .onStart { emit(SensorVector()) }

    private val gyroscopeFlow =
        sensorReader.readings(Sensor.TYPE_GYROSCOPE)
            .map { values ->
                SensorVector(
                    x = values.getOrElse(0) { 0f },
                    y = values.getOrElse(1) { 0f },
                    z = values.getOrElse(2) { 0f }
                )
            }
            .onStart { emit(SensorVector()) }

    private val lightFlow =
        sensorReader.readings(Sensor.TYPE_LIGHT)
            .map { values -> values.firstOrNull() }
            .onStart { emit(null) }

    private val proximityFlow =
        sensorReader.readings(Sensor.TYPE_PROXIMITY)
            .map { values -> values.firstOrNull() }
            .onStart { emit(null) }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val stepCounterFlow =
        stepCounterPermissionGranted
            .flatMapLatest { granted ->
                if (granted && availability.stepCounter) {
                    sensorReader.readings(Sensor.TYPE_STEP_COUNTER)
                        .map { values -> values.firstOrNull() }
                        .onStart { emit(null) }
                } else {
                    flowOf(null)
                }
            }

    val uiState: StateFlow<SensorsUiState> =
        combine(
            accelerometerFlow,
            gyroscopeFlow,
            lightFlow,
            proximityFlow,
            stepCounterFlow
        ) { accelerometer, gyroscope, light, proximity, steps ->
            SensorReadings(
                accelerometer = accelerometer,
                gyroscope = gyroscope,
                light = light,
                proximity = proximity,
                steps = steps
            )
        }
            .runningFold(
                SensorsUiState(availability = availability)
            ) { previous, readings ->

                val motion = computeMotion(
                    previous = previous.motion,
                    x = readings.accelerometer.x,
                    y = readings.accelerometer.y,
                    z = readings.accelerometer.z
                )

                SensorsUiState(
                    accelerometer = readings.accelerometer,
                    gyroscope = readings.gyroscope,
                    light = readings.light,
                    proximity = readings.proximity,
                    steps = readings.steps,
                    motion = motion,
                    availability = availability
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(1_000),
                initialValue = SensorsUiState(availability = availability)
            )
}

fun computeMotion(
    previous: MotionState,
    x: Float,
    y: Float,
    z: Float
): MotionState {

    val magnitude = sqrt(x * x + y * y + z * z)

    val pitch = Math.toDegrees(
        atan2(y.toDouble(), z.toDouble())
    ).toFloat()

    val roll = Math.toDegrees(
        atan2(
            -x.toDouble(),
            sqrt(y * y + z * z).toDouble()
        )
    ).toFloat()

    val isShake =
        abs(magnitude - GRAVITY) > SHAKE_THRESHOLD &&
                abs(previous.magnitude - GRAVITY) <= SHAKE_THRESHOLD

    return MotionState(
        magnitude = magnitude,
        pitch = pitch,
        roll = roll,
        shakes = previous.shakes + if (isShake) 1 else 0
    )
}
