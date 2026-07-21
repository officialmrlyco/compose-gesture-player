package com.officialmrlyco.gestureplayer

import androidx.compose.runtime.Immutable

/**
 * Immutable state representation of the gesture video player overlay and playback engine.
 */
@Immutable
data class PlayerUiState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = true,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val volumePercent: Int = 100,
    val brightnessPercent: Int = 100,
    val scaleMode: VideoScaleMode = VideoScaleMode.FIT,
    val areControlsVisible: Boolean = true,
    val activeGesture: ActiveGestureMode = ActiveGestureMode.NONE,
    val doubleTapSide: DoubleTapSide = DoubleTapSide.NONE,
    val isLocked: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val hasAvailableTracks: Boolean = false,
    val errorMessage: String? = null
) {
    val isError: Boolean get() = errorMessage != null
}

/**
 * Active gesture state to display matching HUD toast (volume slider, brightness slider, seek time).
 */
enum class ActiveGestureMode {
    NONE,
    VOLUME,
    BRIGHTNESS,
    SEEK
}

/**
 * Side of screen where double-tap skip ripple occurred.
 */
enum class DoubleTapSide {
    NONE,
    LEFT_REWIND,
    RIGHT_FORWARD
}
