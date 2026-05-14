package com.setu.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService
import com.setu.app.MainActivity
import com.setu.app.R

object AlertNotifications {

    const val CHANNEL_PROTECTION = "protection"
    const val CHANNEL_ALERTS = "alerts"
    const val CHANNEL_VOLUNTEER = "volunteer"

    const val NOTIF_PROTECTION = 1001
    const val NOTIF_ALERT_ACTIVE = 1002
    const val NOTIF_VOLUNTEER_INCOMING = 1003

    fun ensureChannels(context: Context) {
        val nm = context.getSystemService<NotificationManager>() ?: return

        val protection = NotificationChannel(
            CHANNEL_PROTECTION,
            context.getString(R.string.notif_channel_protection),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Persistent shake-detection notification."
            setShowBadge(false)
        }

        val alerts = NotificationChannel(
            CHANNEL_ALERTS,
            context.getString(R.string.notif_channel_alerts),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Your active SOS alarm."
            enableVibration(true)
            enableLights(true)
        }

        val ringtone = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        val volunteer = NotificationChannel(
            CHANNEL_VOLUNTEER,
            context.getString(R.string.notif_channel_volunteer),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Loud incoming alert when someone within 500 m needs help."
            enableVibration(true)
            enableLights(true)
            setSound(
                ringtone,
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
        }

        nm.createNotificationChannels(listOf(protection, alerts, volunteer))
    }

    fun protectionNotification(context: Context): NotificationCompat.Builder {
        val tap = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(context, CHANNEL_PROTECTION)
            .setSmallIcon(R.drawable.ic_shield)
            .setContentTitle(context.getString(R.string.notif_protection_title))
            .setContentText(context.getString(R.string.notif_protection_text))
            .setContentIntent(tap)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
    }

    fun showVolunteerIncoming(
        context: Context,
        senderName: String,
        distanceMeters: Int,
    ) {
        val nm = context.getSystemService<NotificationManager>() ?: return
        val tap = PendingIntent.getActivity(
            context, 1,
            Intent(context, MainActivity::class.java).apply {
                putExtra(MainActivity.EXTRA_OPEN_VOLUNTEER, true)
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_VOLUNTEER)
            .setSmallIcon(R.drawable.ic_shield)
            .setContentTitle(
                context.getString(R.string.notif_alert_received, senderName, "${distanceMeters} m")
            )
            .setContentText(context.getString(R.string.notif_alert_received_body))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(tap)
            .build()

        nm.notify(NOTIF_VOLUNTEER_INCOMING, notif)
    }
}
