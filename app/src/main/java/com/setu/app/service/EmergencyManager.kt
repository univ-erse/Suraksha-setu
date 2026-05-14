package com.setu.app.service

import android.content.Context
import android.location.Location
import android.util.Log
import com.setu.app.data.Alert
import com.setu.app.data.AlertStatus
import com.setu.app.data.AppDatabase
import com.setu.app.data.MockVolunteer
import com.setu.app.data.MockVolunteers
import com.setu.app.util.haversineMeters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Single source of truth for an active SOS:
 *  - records 30 s of audio,
 *  - resolves last-known location,
 *  - "fans out" to circle contacts and to volunteers within 500 m
 *    (real implementation would call FCM; here we surface a local
 *     volunteer notification on the same device for demo purposes).
 *
 * State machine:   Idle  ─raise()→  Active  ─cancel()/auto-resolve→  Idle
 */
class EmergencyManager private constructor(private val app: Context) {

    enum class Phase { Idle, Arming, Active, Recording, Resolved, Cancelled }

    data class State(
        val phase: Phase = Phase.Idle,
        val alertId: Long? = null,
        val raisedAtMillis: Long = 0L,
        val location: Location? = null,
        val notifiedVolunteerCount: Int = 0,
        val notifiedCircleCount: Int = 0,
        val audioPath: String? = null,
        val errorMessage: String? = null,
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    private val recorder = AudioRecorder(app)
    private val location = LocationProvider(app)
    private val db get() = AppDatabase.get(app)

    /**
     * Begins an alert. Idempotent — repeated calls while Active are ignored.
     */
    fun raise(triggerSource: TriggerSource) {
        // Re-entry guard: ignore additional shakes while a pipeline is in flight.
        // We only re-arm once the user has acknowledged a terminal state.
        when (_state.value.phase) {
            Phase.Arming, Phase.Active, Phase.Recording -> return
            else -> Unit
        }

        _state.value = State(
            phase = Phase.Arming,
            raisedAtMillis = System.currentTimeMillis(),
        )

        scope.launch {
            try {
                val loc = location.current()
                val recording = recorder.start()

                val name = readUserName()
                val alert = Alert(
                    raisedAtMillis = _state.value.raisedAtMillis,
                    raisedByName = name.ifBlank { "Anonymous" },
                    latitude = loc?.latitude ?: 0.0,
                    longitude = loc?.longitude ?: 0.0,
                    accuracyMeters = loc?.accuracy ?: 0f,
                    audioFilePath = recording?.absolutePath,
                    status = AlertStatus.ACTIVE.name,
                )
                val newId = db.alertDao().insert(alert)

                val circleCount = db.contactDao().count()
                val nearbyVolunteers = volunteersWithin500m(loc)

                _state.value = _state.value.copy(
                    phase = Phase.Recording,
                    alertId = newId,
                    location = loc,
                    audioPath = recording?.absolutePath,
                    notifiedCircleCount = circleCount,
                    notifiedVolunteerCount = nearbyVolunteers.size,
                )

                Log.i(
                    TAG,
                    "Alert $newId raised via $triggerSource — " +
                        "circle=$circleCount, volunteers=${nearbyVolunteers.size}"
                )

                fanOutToVolunteers(name, nearbyVolunteers, loc)

                delay(AudioRecorder.DEFAULT_DURATION_MS)

                val final = recorder.stop()
                if (_state.value.phase == Phase.Recording) {
                    db.alertDao().updateStatus(newId, AlertStatus.RESOLVED.name)
                    _state.value = _state.value.copy(
                        phase = Phase.Resolved,
                        audioPath = final?.absolutePath ?: _state.value.audioPath,
                    )
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Alert pipeline failed", t)
                runCatching { recorder.stop() }
                _state.value = _state.value.copy(
                    phase = Phase.Idle,
                    errorMessage = t.message ?: "Could not raise alert",
                )
            }
        }
    }

    fun cancel() {
        val current = _state.value
        if (current.phase == Phase.Idle || current.phase == Phase.Cancelled) return

        scope.launch {
            runCatching { recorder.stop() }
            current.alertId?.let {
                db.alertDao().updateStatus(it, AlertStatus.CANCELLED.name)
            }
            _state.value = current.copy(phase = Phase.Cancelled)
        }
    }

    /** Reset back to Idle so the next shake can re-arm. */
    fun acknowledge() {
        _state.value = State(phase = Phase.Idle)
    }

    private fun volunteersWithin500m(loc: Location?): List<MockVolunteer> {
        if (loc == null) return emptyList()
        return MockVolunteers.NEAR_ME.filter { v ->
            haversineMeters(
                loc.latitude, loc.longitude,
                loc.latitude + v.latOffset, loc.longitude + v.lonOffset
            ) <= 500.0
        }
    }

    private fun fanOutToVolunteers(
        senderName: String,
        volunteers: List<MockVolunteer>,
        loc: Location?,
    ) {
        // Real implementation: hit FCM topic "geofence-<cellId>" with
        // priority=high and a data payload containing alertId + lat/lon.
        // Demo: surface a single loud notification on this same device so
        // the volunteer flow is observable end-to-end without a backend.
        if (loc == null || volunteers.isEmpty()) return
        AlertNotifications.showVolunteerIncoming(
            context = app,
            senderName = senderName.ifBlank { "Someone nearby" },
            distanceMeters = 120,
        )
    }

    private fun readUserName(): String {
        // Cheapest synchronous read for the alert pipeline: SharedPreferences mirror.
        // The UI flow keeps name in DataStore; we mirror it on save (see UI layer).
        val sp = app.getSharedPreferences("setu_user", Context.MODE_PRIVATE)
        return sp.getString("user_name", "") ?: ""
    }

    enum class TriggerSource { SHAKE, BUTTON, OTHER }

    companion object {
        private const val TAG = "EmergencyManager"

        @Volatile private var INSTANCE: EmergencyManager? = null

        fun get(context: Context): EmergencyManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: EmergencyManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
