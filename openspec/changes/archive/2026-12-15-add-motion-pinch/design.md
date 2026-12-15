# Design

## Detector

Input: accelerometer samples at the fastest rate the watch offers, plus gyroscope magnitude.

1. Jolt signal: the size of the change between consecutive accelerometer vectors (a high-pass
   "jerk"), which ignores gravity and slow arm movement.
2. Noise floor: a slow moving average of the jolt signal.
3. A tap is a jolt above both an absolute minimum and a multiple of the noise floor, while the
   gyroscope shows the wrist is not turning. Jolts closer than a short refractory time are one tap.
4. A double pinch is two taps 100 to 500 ms apart. After a double pinch the detector rests
   briefly so one gesture never counts twice. A third tap right after does not count again.

The starting thresholds were checked on a Galaxy Watch 8 worn on the wrist, where double
pinches counted reliably. Recordings of single pinches, walking and typing can tighten them later.

The accelerometer runs at 200 Hz (5000 us), the fastest rate allowed without the
HIGH_SAMPLING_RATE_SENSORS permission; asking for SENSOR_DELAY_FASTEST without it crashes.

## Wiring

- `core/domain/PinchSensor`: `val doublePinches: Flow<Unit>`; collecting registers the
  sensors, cancelling unregisters them.
- `core/data/MotionPinchSensor` (SensorManager) and `DoublePinchDetector` (pure Kotlin).
- `CounterSurface` collects the flow only while the screen is resumed and the framework gesture
  has not reported itself available (its `onGestureAvailable` callback), so it works on both the
  dhikr counter and the tasbih without changing their ViewModels or settings.
