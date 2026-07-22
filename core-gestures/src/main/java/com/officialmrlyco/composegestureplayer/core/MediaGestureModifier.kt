package com.officialmrlyco.composegestureplayer.core

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

/**
 * The Universal Media Gesture Modifier.
 * Applies the intelligent Gesture Engine to ANY Compose component (Video, Image, PDF, etc.).
 * 
 * @param engine The pre-configured GestureEngine containing the developer's desired behaviors.
 */
fun Modifier.mediaGestures(engine: GestureEngine): Modifier = this.then(
    Modifier
        // Handle Taps and Double Taps
        .pointerInput(engine) {
            detectTapGestures(
                onTap = {
                    engine.onEventReceived(GestureEvent(GestureType.TAP))
                },
                onDoubleTap = { offset ->
                    val width = size.width
                    // Determine which side of the screen was double-tapped
                    val eventType = when {
                        offset.x < width / 3 -> GestureType.DOUBLE_TAP_LEFT
                        offset.x > (width * 2) / 3 -> GestureType.DOUBLE_TAP_RIGHT
                        else -> GestureType.DOUBLE_TAP_CENTER
                    }
                    engine.onEventReceived(GestureEvent(eventType))
                },
                onLongPress = {
                    engine.onEventReceived(GestureEvent(GestureType.LONG_PRESS))
                }
            )
        }
        // Handle Swipes (Volume, Brightness, Seeking)
        .pointerInput(engine) {
            detectDragGestures(
                onDragStart = { /* Future: Notify conflict resolver that a drag started */ },
                onDragEnd = { /* Future: Notify conflict resolver that a drag ended */ },
                onDrag = { change, dragAmount ->
                    change.consume()
                    val width = size.width
                    
                    // Simple heuristic to determine swipe direction vs location
                    if (kotlin.math.abs(dragAmount.x) > kotlin.math.abs(dragAmount.y)) {
                        // Horizontal Swipe (usually Seeking)
                        engine.onEventReceived(GestureEvent(GestureType.HORIZONTAL_SWIPE, dragAmount.x, false))
                    } else {
                        // Vertical Swipe
                        val isLeftSide = change.position.x < width / 2
                        val eventType = if (isLeftSide) GestureType.VERTICAL_SWIPE_LEFT else GestureType.VERTICAL_SWIPE_RIGHT
                        
                        // Note: Swiping UP means a negative Y drag amount
                        engine.onEventReceived(GestureEvent(eventType, -dragAmount.y, false))
                    }
                }
            )
        }
)
