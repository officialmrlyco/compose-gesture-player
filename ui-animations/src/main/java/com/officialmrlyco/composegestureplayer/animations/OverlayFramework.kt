package com.officialmrlyco.composegestureplayer.animations

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.officialmrlyco.composegestureplayer.core.GestureEngine
import com.officialmrlyco.composegestureplayer.core.mediaGestures

/**
 * The Overlay Framework: Manages the precise Z-indexing required for complex media playback.
 * 
 * Hierarchy (from bottom to top):
 * 1. The Raw Media (Video Player, Image, etc.)
 * 2. The Gesture Interceptor (Invisible layer that wiretaps pointer input)
 * 3. The Animations Layer (Seek ripples, Volume bars)
 * 4. The Media Controls (Play/Pause, Timeline)
 * 5. Interactive Overlays (Ads, Live Chat, Quizzes, Watermarks)
 */
@Composable
fun OverlayFramework(
    gestureEngine: GestureEngine,
    mediaContent: @Composable () -> Unit,
    animationsLayer: @Composable () -> Unit = {},
    controlsLayer: @Composable () -> Unit = {},
    interactiveOverlays: @Composable () -> Unit = {}
) {
    Box(modifier = Modifier.fillMaxSize()) {
        
        // 1. Base Layer: The actual video or image
        Box(modifier = Modifier.fillMaxSize()) {
            mediaContent()
        }
        
        // 2. Gesture Layer: Intercepts touches BEFORE they hit the media, 
        // but lets them pass through if not consumed.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .mediaGestures(gestureEngine)
        )
        
        // 3. Animations Layer (Seek Ripples)
        Box(modifier = Modifier.fillMaxSize()) {
            animationsLayer()
        }
        
        // 4. Standard Controls (Play/Pause)
        Box(modifier = Modifier.fillMaxSize()) {
            controlsLayer()
        }
        
        // 5. Highest Z-Index: Interactive Overlays (e.g. YouTube End Cards, Live Chat)
        // These can intercept touches before the gesture engine gets them if needed.
        Box(modifier = Modifier.fillMaxSize()) {
            interactiveOverlays()
        }
    }
}
