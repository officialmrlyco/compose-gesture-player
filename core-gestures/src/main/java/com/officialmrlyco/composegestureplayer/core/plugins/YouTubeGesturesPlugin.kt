package com.officialmrlyco.composegestureplayer.core.plugins

import com.officialmrlyco.composegestureplayer.core.GestureEngine
import com.officialmrlyco.composegestureplayer.core.GesturePlugin

/**
 * The standard YouTube media experience.
 * - Double Tap Left: Rewind
 * - Double Tap Right: Fast Forward
 * - Double Tap Center: Play/Pause
 * - Vertical Swipe Right: Volume (If enabled)
 * - Vertical Swipe Left: Brightness (If enabled)
 */
class YouTubeGesturesPlugin(
    private val onSeekBackward: (Int) -> Unit,
    private val onSeekForward: (Int) -> Unit,
    private val onTogglePlayPause: () -> Unit,
    private val onAdjustVolume: ((Float) -> Unit)? = null,
    private val onAdjustBrightness: ((Float) -> Unit)? = null
) : GesturePlugin {
    
    override val pluginName = "YouTubeGestures"
    
    override fun applyTo(engine: GestureEngine) {
        engine.doubleTapLeft { 
            onSeekBackward(10) 
        }
        
        engine.doubleTapRight { 
            onSeekForward(10) 
        }
        
        engine.doubleTapCenter {
            onTogglePlayPause()
        }
        
        if (onAdjustVolume != null) {
            engine.verticalSwipeRight { event ->
                onAdjustVolume.invoke(event.delta)
            }
        }
        
        if (onAdjustBrightness != null) {
            engine.verticalSwipeLeft { event ->
                onAdjustBrightness.invoke(event.delta)
            }
        }
    }
}
