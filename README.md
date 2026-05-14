# Suraksha-Setu

A hyper-local safety net for rural areas, built for the **MindMatrix VTU Internship Programme — Project 48**.

When a user raises an alarm — by holding the SOS button or by shaking the phone hard 3 times — the app instantly:

- pings the user's **Safe-Circle** of up to 5 trusted contacts,
- alerts every **Verified Volunteer** within a 500 m radius,
- captures **30 s of live audio**,
- attaches the user's **live GPS coordinates**.

The "First Responder" here is the neighbour next door, not the distant police station.

## Stack

- **Kotlin + Jetpack Compose** with Material 3
- **Room** for the Safe-Circle and alert log
- **DataStore** for user prefs
- **Foreground Service** + `SensorManager` for background shake detection
- **FusedLocationProviderClient** for GPS
- **MediaRecorder** for the 30 s audio clip
- **Notification channels** at `IMPORTANCE_HIGH` for incoming volunteer pings

External-only services (FCM fan-out, server-side geofencing) are mocked locally
so the app is fully runnable without backend setup. Replace `EmergencyManager.fanOutToVolunteers`
with a real FCM call when you wire up Firebase.

## Run it

```bash
# Clone the project, open in Android Studio (Hedgehog or newer)
# minSdk 26, compileSdk 34
./gradlew :app:installDebug
```

No `google-services.json` is required for the demo.

## Verifying the 6 Success Criteria

| # | Criterion | How to check |
|---|-----------|--------------|
| 1 | Shake works in the background | Toggle "Enable background protection" on Home → close the app → shake the phone hard 3× within ~1.5 s. The persistent notification stays up; the alarm fires from the foreground service. |
| 2 | Alert includes live GPS | Raise an alarm. The Alert screen shows the user's lat/lon with accuracy. The same coords are stored in `alerts.db`. |
| 3 | Big SOS button on a high-visibility UI | Home tab. 240 dp red circle, white text, gentle pulse so it's findable in low light. Press-and-hold 800 ms to fire (avoids accidental taps). |
| 4 | 5-person Safe-Circle | Circle tab. Add up to 5 contacts; the "+" disables once full. |
| 5 | Volunteer Mode | Volunteer tab → toggle on. The user is now subscribed to the loud "incoming alert" channel. |
| 6 | 30 s audio capture | Whenever an alarm fires, `AudioRecorder` writes an `.m4a` to the app's cache and references it from the `alerts` row. |

## Architecture (1-pager)

```
MainActivity (Compose, Navigation)
   │
   └── SetuViewModel (StateFlow surface for the UI)
        │
        ├── PreferencesManager  ─► DataStore  +  SharedPrefs mirror (sync read for service)
        ├── AppDatabase         ─► Room: contacts + alerts
        └── EmergencyManager     ◄── single source of truth for an active SOS
              ├── ShakeDetectorService  (foreground, accelerometer)
              ├── AudioRecorder         (30 s, MPEG_4 / AAC)
              ├── LocationProvider      (FusedLocationProvider, current location, high-accuracy)
              └── AlertNotifications    (HIGH-importance channels for alarms)
```

`EmergencyManager` is a process-level singleton so the foreground service and
the UI both observe the same state — there is exactly one in-flight alarm at any time.

## Design choices worth flagging

- **Press-and-hold SOS, not tap.** Rural users carry the phone in pockets/bags;
  a tap-to-fire button generates too many false alarms. 800 ms felt-feedback hold
  with haptics is the sweet spot.
- **No dynamic colour.** The brand red is the "this is an emergency" cue —
  Material You wallpaper-derived palettes would dilute it. The whole palette is
  pinned in `Color.kt`.
- **High contrast, always.** Every `onX` colour is paired with its surface so
  text is always legible — light text never lands on a light surface.
- **Mirror DataStore to SharedPrefs for the user's name.** The alarm pipeline
  cannot suspend on DataStore mid-trigger from a service, so we mirror the
  one field we need synchronously.
- **Foreground service type = `specialUse`.** Required on Android 14+ for a
  safety/sensor listener that doesn't fit the standard categories. The
  `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` declaration explains why to the user.

## Production TODOs (for after the internship demo)

- Wire `EmergencyManager.fanOutToVolunteers` to Firebase Cloud Messaging with a
  geo-cell topic (e.g., `geo-<s2-cell-id>`).
- Server-side audio storage (currently `cacheDir` only) — short, encrypted upload.
- Volunteer verification flow (KYC / manual approval).
- Replace shake-only trigger with a `MediaSession` button + accessibility
  service for true "double-tap power" without an Android-version-specific hack.

— Built for VTU MindMatrix internship, May 2026.
