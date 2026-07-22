package com.officialmrlyco.composegestureplayer.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

/**
 * Encapsulates the underlying video player (ExoPlayer in this case).
 * Developers interact with this API instead of ExoPlayer directly, ensuring the 
 * Gesture SDK remains decoupled from specific playback engine versions.
 */
interface GesturePlayerController {
    
    val isPlaying: Boolean
    val currentPosition: Long
    val duration: Long
    val volume: Float
    
    fun play()
    fun pause()
    fun togglePlayPause()
    
    fun seekTo(positionMs: Long)
    fun seekForward(amountMs: Long)
    fun seekBackward(amountMs: Long)
    
    fun setVolume(volume: Float)
    fun setPlaybackSpeed(speed: Float)
    
    fun loadMedia(url: String)
    
    fun release()
}

/**
 * The concrete implementation using AndroidX Media3 ExoPlayer.
 */
class ExoPlayerGestureController(
    private val context: Context
) : GesturePlayerController {

    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build()

    override val isPlaying: Boolean
        get() = exoPlayer.isPlaying

    override val currentPosition: Long
        get() = exoPlayer.currentPosition

    override val duration: Long
        get() = exoPlayer.duration

    override val volume: Float
        get() = exoPlayer.volume

    override fun play() {
        exoPlayer.play()
    }

    override fun pause() {
        exoPlayer.pause()
    }

    override fun togglePlayPause() {
        if (isPlaying) pause() else play()
    }

    override fun seekTo(positionMs: Long) {
        val safePosition = positionMs.coerceIn(0, duration)
        exoPlayer.seekTo(safePosition)
    }

    override fun seekForward(amountMs: Long) {
        seekTo(currentPosition + amountMs)
    }

    override fun seekBackward(amountMs: Long) {
        seekTo(currentPosition - amountMs)
    }

    override fun setVolume(volume: Float) {
        val safeVolume = volume.coerceIn(0f, 1f)
        exoPlayer.volume = safeVolume
    }

    override fun setPlaybackSpeed(speed: Float) {
        exoPlayer.setPlaybackSpeed(speed)
    }

    override fun loadMedia(url: String) {
        val mediaItem = MediaItem.fromUri(url)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
    }

    override fun release() {
        exoPlayer.release()
    }
    
    /**
     * Internal method to expose the raw player strictly to the OverlayFramework's Base Layer
     * where the actual AndroidView(PlayerView) is rendered.
     */
    internal fun getRawPlayer(): Player = exoPlayer
}
