package com.setu.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.withTimeoutOrNull

/**
 * The "Large SOS Button" called out in the spec.
 * - Press-and-hold for [holdMs] to fire (avoids accidental taps).
 * - Pulses gently when idle so it's discoverable in poor light.
 * - High-contrast: brand red on white surface, pure-white SOS glyph.
 */
@Composable
fun BigSosButton(
    enabled: Boolean = true,
    onTrigger: () -> Unit,
    holdMs: Long = 800L,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var isPressed by remember { mutableStateOf(false) }

    val infinite = rememberInfiniteTransition(label = "sos-pulse")
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "sos-pulse-scale"
    )

    val targetScale = if (isPressed) 0.96f else pulse
    val pressScale by animateFloatAsState(targetValue = targetScale, label = "sos-press-scale")

    val gradient = Brush.radialGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primaryContainer,
        )
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(240.dp)
            .scale(pressScale)
            .shadow(
                elevation = if (isPressed) 4.dp else 16.dp,
                shape = CircleShape,
                spotColor = MaterialTheme.colorScheme.primary,
                ambientColor = MaterialTheme.colorScheme.primary,
            )
            .background(gradient, CircleShape)
            .pointerInput(enabled, holdMs) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        try {
                            // Race the user's release against the hold timer.
                            //   released  -> withTimeoutOrNull returns Boolean → user lifted in time, no fire
                            //   timed out -> returns null → still holding, fire the alarm
                            val released = withTimeoutOrNull(holdMs) {
                                tryAwaitRelease()
                            }
                            if (released == null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onTrigger()
                                tryAwaitRelease()
                            }
                        } finally {
                            isPressed = false
                        }
                    },
                )
            }
            .semantics {
                role = Role.Button
                contentDescription = "SOS button. Press and hold to raise alarm."
            },
    ) {
        Text(
            text = "SOS",
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 72.sp,
            fontWeight = FontWeight.Black,
        )
    }
}
