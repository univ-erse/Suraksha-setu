package com.setu.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.setu.app.R
import com.setu.app.service.EmergencyManager

@Composable
fun AlertActiveScreen(
    state: EmergencyManager.State,
    onCancel: () -> Unit,
    onAcknowledge: () -> Unit,
) {
    val terminal = state.phase == EmergencyManager.Phase.Resolved ||
        state.phase == EmergencyManager.Phase.Cancelled

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.error)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onError),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.WarningAmber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(44.dp),
            )
        }

        Text(
            text = stringResource(R.string.alert_active_title),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onError,
            fontWeight = FontWeight.Black,
        )
        Text(
            text = when (state.phase) {
                EmergencyManager.Phase.Resolved   -> "Done. Audio + location captured."
                EmergencyManager.Phase.Cancelled  -> "Cancelled. You marked yourself safe."
                else -> stringResource(R.string.alert_active_subtitle)
            },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onError.copy(alpha = 0.85f),
        )

        Spacer(Modifier.height(8.dp))

        StatusLine(
            icon = Icons.Filled.LocationOn,
            label = stringResource(R.string.location_sharing),
            value = state.location?.let {
                String.format(
                    java.util.Locale.US,
                    "%.5f, %.5f (±%.0f m)",
                    it.latitude, it.longitude, it.accuracy,
                )
            } ?: "Acquiring fix…",
        )
        StatusLine(
            icon = Icons.Filled.GraphicEq,
            label = stringResource(R.string.recording_audio),
            value = when (state.phase) {
                EmergencyManager.Phase.Recording -> "in progress (30 s)"
                EmergencyManager.Phase.Resolved  -> "saved"
                EmergencyManager.Phase.Cancelled -> "stopped"
                else -> "starting…"
            },
        )
        FanOutLine(
            circle = state.notifiedCircleCount,
            volunteers = state.notifiedVolunteerCount,
        )

        Spacer(Modifier.weight(1f))

        Button(
            onClick = if (terminal) onAcknowledge else onCancel,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.onError,
                contentColor = MaterialTheme.colorScheme.error,
            ),
        ) {
            if (state.phase == EmergencyManager.Phase.Arming) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.error,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.size(12.dp))
            }
            Text(
                text = if (terminal) "Got it" else stringResource(R.string.cancel_alert),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun StatusLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onError,
        )
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onError,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onError.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun FanOutLine(circle: Int, volunteers: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Filled.WarningAmber,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onError,
        )
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = "Notified",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onError,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "$circle in your circle • $volunteers volunteers within 500 m",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onError.copy(alpha = 0.85f),
            )
        }
    }
}
