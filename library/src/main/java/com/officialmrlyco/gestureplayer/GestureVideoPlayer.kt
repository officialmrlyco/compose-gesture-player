package com.officialmrlyco.gestureplayer

import android.app.Activity
import android.net.Uri
import android.view.ViewGroup
import android.view.WindowManager
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import android.app.PictureInPictureParams
import android.os.Build
import androidx.media3.common.PlaybackParameters

/**
 * Drop-in Jetpack Compose video player with YouTube/VLC-style touch gestures.
 *
 * @param videoUrl Direct MP4 or HLS video stream URL
 * @param modifier Layout modifier
 * @param brandAccent Primary brand color for HUD progress bars and controls (default `#FF1744`)
 * @param autoPlay Whether playback starts automatically when loaded
 * @param controlsTimeoutMs Time in ms before controls auto-hide (default 3000ms)
 * @param onError Optional error callback
 */
@OptIn(UnstableApi::class)
@Composable
fun GestureVideoPlayer(
    videoUrl: String,
    modifier: Modifier = Modifier,
    brandAccent: Color = Color(0xFFFF1744),
    autoPlay: Boolean = true,
    controlsTimeoutMs: Long = 3000L,
    onError: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    var uiState by remember { mutableStateOf(PlayerUiState()) }

    // Initialize ExoPlayer
    val exoPlayer = remember(videoUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse(videoUrl)))
            playWhenReady = autoPlay
            prepare()
        }
    }

    // Auto-hide controls after inactivity timeout
    LaunchedEffect(uiState.areControlsVisible, controlsTimeoutMs) {
        if (uiState.areControlsVisible && controlsTimeoutMs > 0) {
            delay(controlsTimeoutMs)
            uiState = uiState.copy(areControlsVisible = false)
        }
    }

    // Periodically update current playback position and PiP state
    LaunchedEffect(exoPlayer) {
        while (true) {
            if (exoPlayer.isPlaying) {
                uiState = uiState.copy(
                    currentPositionMs = exoPlayer.currentPosition,
                    durationMs = exoPlayer.duration.coerceAtLeast(0L),
                    isBuffering = false
                )
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && activity?.isInPictureInPictureMode == true) {
                if (uiState.areControlsVisible) {
                    uiState = uiState.copy(areControlsVisible = false)
                }
            }
            delay(500L)
        }
    }

    // Attach ExoPlayer listener for buffering, playing, and error events
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                uiState = uiState.copy(isPlaying = isPlaying)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> uiState = uiState.copy(isBuffering = true)
                    Player.STATE_READY -> uiState = uiState.copy(
                        isBuffering = false,
                        durationMs = exoPlayer.duration.coerceAtLeast(0L)
                    )
                    Player.STATE_ENDED -> uiState = uiState.copy(isPlaying = false, areControlsVisible = true)
                    else -> {}
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val errorMsg = error.localizedMessage ?: "Failed to stream video."
                uiState = uiState.copy(errorMessage = errorMsg, isBuffering = false)
                onError?.invoke(errorMsg)
            }
        }

        exoPlayer.addListener(listener)

        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .playerGestureDetector(
                isLocked = uiState.isLocked,
                onSingleTap = {
                    uiState = uiState.copy(areControlsVisible = !uiState.areControlsVisible)
                },
                onDoubleTapLeft = {
                    val newPos = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                    exoPlayer.seekTo(newPos)
                    uiState = uiState.copy(
                        currentPositionMs = newPos,
                        doubleTapSide = DoubleTapSide.LEFT_REWIND
                    )
                    scope.launch {
                        delay(600L)
                        uiState = uiState.copy(doubleTapSide = DoubleTapSide.NONE)
                    }
                },
                onDoubleTapRight = {
                    val newPos = (exoPlayer.currentPosition + 10_000L).coerceAtMost(exoPlayer.duration)
                    exoPlayer.seekTo(newPos)
                    uiState = uiState.copy(
                        currentPositionMs = newPos,
                        doubleTapSide = DoubleTapSide.RIGHT_FORWARD
                    )
                    scope.launch {
                        delay(600L)
                        uiState = uiState.copy(doubleTapSide = DoubleTapSide.NONE)
                    }
                },
                onVolumeDrag = { delta ->
                    val newVol = (uiState.volumePercent + delta).coerceIn(0, 100)
                    exoPlayer.volume = newVol / 100f
                    uiState = uiState.copy(
                        volumePercent = newVol,
                        activeGesture = ActiveGestureMode.VOLUME
                    )
                },
                onBrightnessDrag = { delta ->
                    val newBright = (uiState.brightnessPercent + delta).coerceIn(1, 100)
                    activity?.window?.attributes = activity?.window?.attributes?.apply {
                        screenBrightness = newBright / 100f
                    }
                    uiState = uiState.copy(
                        brightnessPercent = newBright,
                        activeGesture = ActiveGestureMode.BRIGHTNESS
                    )
                },
                onSeekDrag = { deltaMs ->
                    val newPos = (exoPlayer.currentPosition + deltaMs).coerceIn(0L, exoPlayer.duration.coerceAtLeast(1L))
                    exoPlayer.seekTo(newPos)
                    uiState = uiState.copy(
                        currentPositionMs = newPos,
                        activeGesture = ActiveGestureMode.SEEK
                    )
                },
                onGestureEnd = {
                    uiState = uiState.copy(activeGesture = ActiveGestureMode.NONE)
                }
            )
    ) {
        // Media3 AndroidView Player Surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    player = exoPlayer
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = { playerView ->
                playerView.resizeMode = when (uiState.scaleMode) {
                    VideoScaleMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    VideoScaleMode.CROP -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    VideoScaleMode.STRETCH -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Overlay HUD (Volume/Brightness toasts, Buffering, Errors)
        PlayerOverlayHud(
            uiState = uiState,
            brandAccent = brandAccent,
            onRetry = {
                uiState = uiState.copy(errorMessage = null, isBuffering = true)
                exoPlayer.prepare()
                exoPlayer.play()
            }
        )

        // Bottom Control Bar Overlay
        PlayerControlBar(
            uiState = uiState,
            brandAccent = brandAccent,
            modifier = Modifier.align(Alignment.BottomCenter),
            onPlayPauseToggle = {
                if (exoPlayer.isPlaying) {
                    exoPlayer.pause()
                } else {
                    exoPlayer.play()
                }
            },
            onSeekPosition = { targetMs ->
                exoPlayer.seekTo(targetMs)
                uiState = uiState.copy(currentPositionMs = targetMs)
            },
            onScaleModeToggle = {
                uiState = uiState.copy(scaleMode = uiState.scaleMode.next())
            },
            onLockToggle = {
                uiState = uiState.copy(isLocked = !uiState.isLocked)
            },
            onSpeedClick = {
                val newSpeed = when (uiState.playbackSpeed) {
                    1.0f -> 1.25f
                    1.25f -> 1.5f
                    1.5f -> 2.0f
                    2.0f -> 0.5f
                    0.5f -> 1.0f
                    else -> 1.0f
                }
                exoPlayer.setPlaybackParameters(PlaybackParameters(newSpeed))
                uiState = uiState.copy(playbackSpeed = newSpeed)
            },
            onTracksClick = {
                // Not fully implemented in this iteration, requires complex TrackSelectionDialog
                // For now, this is a placeholder where a bottom sheet would trigger.
            },
            onPipClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    activity?.enterPictureInPictureMode(PictureInPictureParams.Builder().build())
                }
            }
        )
    }
}
