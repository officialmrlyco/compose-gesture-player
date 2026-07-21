package com.officialmrlyco.gestureplayer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Top HUD Overlay displaying gesture toasts (Volume, Brightness, Seek preview, Buffering, and Errors).
 */
@Composable
fun PlayerOverlayHud(
    uiState: PlayerUiState,
    brandAccent: Color = Color(0xFFFF1744),
    onRetry: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Buffering Indicator
        if (uiState.isBuffering && !uiState.isError) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(56.dp)
                    .align(Alignment.Center),
                color = brandAccent,
                strokeWidth = 4.dp
            )
        }

        // 2. Gesture HUD Toasts (Volume / Brightness / Seek)
        AnimatedVisibility(
            visible = uiState.activeGesture != ActiveGestureMode.NONE,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            when (uiState.activeGesture) {
                ActiveGestureMode.VOLUME -> GestureHudCard(
                    title = "Volume",
                    valueText = "${uiState.volumePercent}%",
                    progress = uiState.volumePercent / 100f,
                    brandAccent = brandAccent
                )
                ActiveGestureMode.BRIGHTNESS -> GestureHudCard(
                    title = "Brightness",
                    valueText = "${uiState.brightnessPercent}%",
                    progress = uiState.brightnessPercent / 100f,
                    brandAccent = brandAccent
                )
                ActiveGestureMode.SEEK -> GestureHudCard(
                    title = "Seek",
                    valueText = formatTimeMs(uiState.currentPositionMs),
                    progress = if (uiState.durationMs > 0) uiState.currentPositionMs.toFloat() / uiState.durationMs else 0f,
                    brandAccent = brandAccent
                )
                ActiveGestureMode.NONE -> {}
            }
        }

        // 3. Double-Tap Fast-Forward / Rewind Ripple Overlay
        if (uiState.doubleTapSide != DoubleTapSide.NONE) {
            val isLeft = uiState.doubleTapSide == DoubleTapSide.LEFT_REWIND
            val alignment = if (isLeft) Alignment.CenterStart else Alignment.CenterEnd
            val text = if (isLeft) "-10 sec" else "+10 sec"

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.4f)
                    .align(alignment)
                    .background(Color(0x33000000))
            ) {
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        // 4. Fail-Safe Error Screen
        if (uiState.isError) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xEE000000))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Playback Failed",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.errorMessage ?: "Unable to stream video content.",
                        color = Color.LightGray,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = brandAccent),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(text = "Retry Stream", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun GestureHudCard(
    title: String,
    valueText: String,
    progress: Float,
    brandAccent: Color
) {
    Box(
        modifier = Modifier
            .background(Color(0xCC0D0D0D), RoundedCornerShape(16.dp))
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = title, color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = valueText, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = progress.coerceIn(0f, 1f),
                modifier = Modifier
                    .width(120.dp)
                    .height(6.dp),
                color = brandAccent,
                trackColor = Color(0x44FFFFFF)
            )
        }
    }
}

/** Format milliseconds into MM:SS or HH:MM:SS */
internal fun formatTimeMs(millis: Long): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0)
    val seconds = totalSeconds % 60
    val minutes = (totalSeconds / 60) % 60
    val hours = totalSeconds / 3600

    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}
