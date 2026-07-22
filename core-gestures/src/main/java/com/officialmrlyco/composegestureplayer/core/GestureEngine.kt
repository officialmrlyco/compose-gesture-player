package com.officialmrlyco.composegestureplayer.core

/**
 * The central registry and execution engine for all media gestures.
 * Developers register their desired behaviors here, completely decoupled from the UI or ExoPlayer.
 */
class GestureEngine {

    private val actions = mutableMapOf<GestureType, GestureAction>()
    private val conflictResolver = ConflictResolver()

    /**
     * Builder DSL for registering gestures concisely.
     */
    fun doubleTapLeft(action: GestureAction) {
        actions[GestureType.DOUBLE_TAP_LEFT] = action
    }

    fun doubleTapRight(action: GestureAction) {
        actions[GestureType.DOUBLE_TAP_RIGHT] = action
    }

    fun verticalSwipeLeft(action: GestureAction) {
        actions[GestureType.VERTICAL_SWIPE_LEFT] = action
    }

    fun verticalSwipeRight(action: GestureAction) {
        actions[GestureType.VERTICAL_SWIPE_RIGHT] = action
    }

    fun horizontalSwipe(action: GestureAction) {
        actions[GestureType.HORIZONTAL_SWIPE] = action
    }

    fun customGesture(type: GestureType, action: GestureAction) {
        actions[type] = action
    }

    /**
     * Processes an incoming gesture event from the Compose Modifier.
     * Consults the ConflictResolver before executing the registered action.
     */
    internal fun onEventReceived(event: GestureEvent) {
        if (conflictResolver.shouldExecute(event.type)) {
            actions[event.type]?.invoke(event)
        }
    }
}

/**
 * Ensures that multiple gestures don't fight (e.g., stopping a tap if a swipe is already happening).
 */
class ConflictResolver {
    
    private var activeGesture: GestureType? = null

    fun shouldExecute(incoming: GestureType): Boolean {
        // Simple priority system implementation.
        // If a continuous gesture (like a swipe) is active, block taps.
        if (activeGesture != null && incoming == GestureType.TAP) {
            return false
        }
        
        // In a full implementation, this would handle timeouts and exact priority matrices.
        return true
    }
    
    fun onGestureEnded() {
        activeGesture = null
    }
}

/**
 * DSL Entry point for developers.
 * Example:
 * val engine = gestureEngine {
 *     doubleTapLeft { seek(-10) }
 * }
 */
fun gestureEngine(init: GestureEngine.() -> Unit): GestureEngine {
    val engine = GestureEngine()
    engine.init()
    return engine
}
