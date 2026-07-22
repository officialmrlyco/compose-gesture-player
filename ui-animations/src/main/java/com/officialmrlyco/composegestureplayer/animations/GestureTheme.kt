package com.officialmrlyco.composegestureplayer.animations

import androidx.compose.ui.graphics.Color

/**
 * Defines the visual styling for the Media Controls and Overlays.
 * Allows developers to swap between heavy Material3 styling and invisible/minimal styling.
 */
interface GestureTheme {
    val themeName: String
    
    // Colors
    val primaryControlColor: Color
    val secondaryControlColor: Color
    val overlayBackgroundColor: Color
    
    // Behaviors
    val showSeekbarThumb: Boolean
    val controlBarFadeOutDelayMs: Long
}

/**
 * A standard, visible theme using Material 3 aesthetics.
 */
class Material3GestureTheme(
    override val primaryControlColor: Color = Color.White,
    override val secondaryControlColor: Color = Color.LightGray,
    override val overlayBackgroundColor: Color = Color(0x66000000), // 40% Black
    override val showSeekbarThumb: Boolean = true,
    override val controlBarFadeOutDelayMs: Long = 3000L
) : GestureTheme {
    override val themeName = "Material3"
}

/**
 * A highly minimal theme (like TikTok) where controls are mostly invisible or purely icon-based.
 */
class MinimalGestureTheme(
    override val primaryControlColor: Color = Color.White,
    override val secondaryControlColor: Color = Color.Transparent,
    override val overlayBackgroundColor: Color = Color.Transparent,
    override val showSeekbarThumb: Boolean = false,
    override val controlBarFadeOutDelayMs: Long = 0L // Never shows standard controls
) : GestureTheme {
    override val themeName = "Minimal"
}
