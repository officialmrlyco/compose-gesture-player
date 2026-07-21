package com.officialmrlyco.gestureplayer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Bottom controls bar overlay for Play/Pause, position timeline slider, time readout, scale mode toggle.
 */
@Composable
fun PlayerControlBar(
    uiState: PlayerUiState,
    modifier: Modifier = Modifier,
    brandAccent: Color = Color(0xFFFF1744),
    onPlayPauseToggle: () -> Unit,
    onSeekPosition: (Long) -> Unit,
    onScaleModeToggle: () -> Unit,
    onLockToggle: () -> Unit,
    onSpeedClick: () -> Unit,
    onTracksClick: () -> Unit,
    onPipClick: () -> Unit
) {
    AnimatedVisibility(
        visible = uiState.areControlsVisible && !uiState.isError,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xCC000000))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Column {
                // Seek Position Slider
                val progress = if (uiState.durationMs > 0) {
                    (uiState.currentPositionMs.toFloat() / uiState.durationMs).coerceIn(0f, 1f)
                } else {
                    0f
                }

                Slider(
                    value = progress,
                    onValueChange = { percent ->
                        val targetMs = (percent * uiState.durationMs).toLong()
                        onSeekPosition(targetMs)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor = brandAccent,
                        activeTrackColor = brandAccent,
                        inactiveTrackColor = Color(0x55FFFFFF)
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Lock Button
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0x33FFFFFF), CircleShape)
                            .clickable { onLockToggle() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (uiState.isLocked) "🔓" else "🔒",
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Play / Pause Button
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(brandAccent, CircleShape)
                            .clickable { onPlayPauseToggle() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (uiState.isPlaying) "❚❚" else "▶",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Time Readout (01:23 / 05:00)
                    Text(
                        text = "${formatTimeMs(uiState.currentPositionMs)} / ${formatTimeMs(uiState.durationMs)}",
                        color = Color.White,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    // Speed Toggle
                    Box(
                        modifier = Modifier
                            .background(Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                            .clickable { onSpeedClick() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${uiState.playbackSpeed}x",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Tracks Toggle (if available)
                    if (uiState.hasAvailableTracks) {
                        Box(
                            modifier = Modifier
                                .background(Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                                .clickable { onTracksClick() }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "CC",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    // PiP Button
                    Box(
                        modifier = Modifier
                            .background(Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                            .clickable { onPipClick() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "PiP",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Video Aspect Ratio Scale Toggle (Fit / Crop / Stretch)
                    Box(
                        modifier = Modifier
                            .background(Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                            .clickable { onScaleModeToggle() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = uiState.scaleMode.label,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
