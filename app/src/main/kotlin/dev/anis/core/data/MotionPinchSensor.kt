package dev.anis.core.data

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import dev.anis.core.domain.PinchSensor
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.sqrt

class MotionPinchSensor(context: Context) : PinchSensor {
    private val sensors = context.getSystemService(SensorManager::class.java)

    override fun pinches(single: Boolean, sensitivity: Int): Flow<Unit> = callbackFlow {
        val accelerometer = sensors?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (accelerometer == null) {
            close()
            return@callbackFlow
        }
        val gyroscope = sensors.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val detector = PinchDetector(PinchDetector.config(single, sensitivity))
        var gyro = 0f
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val (x, y, z) = event.values
                if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
                    gyro = sqrt(x * x + y * y + z * z)
                } else if (detector.onSample(event.timestamp / 1_000_000, x, y, z, gyro)) {
                    trySend(Unit)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit
        }
        sensors.registerListener(listener, accelerometer, SAMPLING_PERIOD_US)
        gyroscope?.let { sensors.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
        awaitClose { sensors.unregisterListener(listener) }
    }

    private companion object {
        /** 200 Hz, the fastest rate allowed without the HIGH_SAMPLING_RATE_SENSORS permission. */
        const val SAMPLING_PERIOD_US = 5_000
    }
}
