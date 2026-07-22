package com.officialmrlyco.composegestureplayer.core

/**
 * The fundamental types of gestures the engine can detect and process.
 */
enum class GestureType {
    TAP,
    DOUBLE_TAP_LEFT,
    DOUBLE_TAP_CENTER,
    DOUBLE_TAP_RIGHT,
    LONG_PRESS,
    VERTICAL_SWIPE_LEFT,
    VERTICAL_SWIPE_RIGHT,
    HORIZONTAL_SWIPE,
    PINCH_IN,
    PINCH_OUT,
    CUSTOM
}

/**
 * Represents a gesture event emitted by the modifier and consumed by the engine.
 */
data class GestureEvent(
    val type: GestureType,
    val delta: Float = 0f, // e.g., the distance scrolled or pinched
    val isComplete: Boolean = true // False if the gesture is currently ongoing (like a drag)
)

/**
 * A callback definition for when a specific gesture is detected.
 */
typealias GestureAction = (GestureEvent) -> Unit
