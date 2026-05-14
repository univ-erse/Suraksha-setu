package com.setu.app.data

/**
 * Stand-in for what would normally come from FCM topic subscriptions / a backend
 * directory of Verified Volunteers. The Geofencing step (500 m radius) filters
 * this list against the user's last-known location at the moment an alert fires.
 */
data class MockVolunteer(
    val id: String,
    val name: String,
    val phone: String,
    val latOffset: Double,
    val lonOffset: Double,
)

object MockVolunteers {

    /** Offsets in degrees from the user. ~0.001 deg ≈ 111 m, so these stay inside 500 m. */
    val NEAR_ME: List<MockVolunteer> = listOf(
        MockVolunteer("v1", "Asha (chemist)", "+91-90000-00001",  0.0009, -0.0011),
        MockVolunteer("v2", "Ravi (auto stand)", "+91-90000-00002", -0.0014, 0.0008),
        MockVolunteer("v3", "Latha (anganwadi)", "+91-90000-00003", 0.0019,  0.0024),
        MockVolunteer("v4", "Kumar (kirana shop)", "+91-90000-00004", -0.0007, -0.0006),
        MockVolunteer("v5", "Priya (school teacher)", "+91-90000-00005", 0.0032, -0.0029),
        MockVolunteer("v6", "Iqbal (mechanic)", "+91-90000-00006", -0.0040, 0.0042),
    )
}
