package com.setu.app.service

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class LocationProvider(context: Context) {

    private val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)

    /**
     * Best-effort current location for an emergency alert.
     * Caller MUST verify ACCESS_FINE_LOCATION before invoking.
     */
    @SuppressLint("MissingPermission")
    suspend fun current(): Location? = suspendCancellableCoroutine { cont ->
        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setMaxUpdateAgeMillis(10_000)
            .setDurationMillis(8_000)
            .build()

        val token = com.google.android.gms.tasks.CancellationTokenSource()
        cont.invokeOnCancellation { token.cancel() }

        client.getCurrentLocation(request, token.token)
            .addOnSuccessListener { cont.resume(it) }
            .addOnFailureListener { cont.resume(null) }
    }
}
