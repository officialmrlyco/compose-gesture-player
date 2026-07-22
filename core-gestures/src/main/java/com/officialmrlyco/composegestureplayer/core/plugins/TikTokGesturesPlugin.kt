package com.officialmrlyco.composegestureplayer.core.plugins

import com.officialmrlyco.composegestureplayer.core.GestureEngine
import com.officialmrlyco.composegestureplayer.core.GesturePlugin

/**
 * The standard TikTok/Reels vertical feed experience.
 * - Single Tap: Play/Pause (Instantly)
 * - Double Tap Center: Like / Heart Animation
 * - Vertical Swipe (Anywhere): Scroll to Next/Previous Video
 * - Long Press: Show options / Not interested
 */
class TikTokGesturesPlugin(
    private val onTogglePlayPause: () -> Unit,
    private val onLike: () -> Unit,
    private val onNextVideo: () -> Unit,
    private val onPreviousVideo: () -> Unit,
    private val onShowOptions: () -> Unit
) : GesturePlugin {
    
    override val pluginName = "TikTokGestures"
    
    override fun applyTo(engine: GestureEngine) {
        // In TikTok, a single tap pauses instantly, no controls overlay appears.
        engine.customGesture(com.officialmrlyco.composegestureplayer.core.GestureType.TAP) {
            onTogglePlayPause()
        }
        
        // Double tapping anywhere likes the video
        engine.doubleTapCenter { onLike() }
        engine.doubleTapLeft { onLike() }
        engine.doubleTapRight { onLike() }
        
        // Swiping Up (Negative Y delta) goes to next video
        engine.verticalSwipeRight { event ->
            if (event.delta < -50f && event.isComplete) onNextVideo()
            else if (event.delta > 50f && event.isComplete) onPreviousVideo()
        }
        engine.verticalSwipeLeft { event ->
            if (event.delta < -50f && event.isComplete) onNextVideo()
            else if (event.delta > 50f && event.isComplete) onPreviousVideo()
        }
        
        engine.customGesture(com.officialmrlyco.composegestureplayer.core.GestureType.LONG_PRESS) {
            onShowOptions()
        }
    }
}
