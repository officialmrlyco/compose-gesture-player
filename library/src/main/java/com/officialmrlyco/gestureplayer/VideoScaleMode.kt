package com.officialmrlyco.gestureplayer

/**
 * Aspect ratio scaling modes for video rendering layout.
 */
enum class VideoScaleMode(val label: String) {
    /** Fit video within screen bounds while maintaining aspect ratio (letterbox) */
    FIT("Fit"),

    /** Fill screen while preserving aspect ratio (may crop top/bottom or sides) */
    CROP("Crop"),

    /** Stretch video to fill exact container bounds */
    STRETCH("Stretch");

    fun next(): VideoScaleMode {
        val values = entries
        return values[(ordinal + 1) % values.size]
    }
}
