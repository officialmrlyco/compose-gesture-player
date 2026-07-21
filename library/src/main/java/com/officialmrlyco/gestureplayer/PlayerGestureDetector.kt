package com.officialmrlyco.gestureplayer

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs

/**
 * Custom Compose pointerInput gesture detector handling vertical drags (volume/brightness),
 * horizontal drags (timeline scrubbing), double-taps (fast-forward/rewind), and single-taps.
 */
fun Modifier.playerGestureDetector(
    isLocked: Boolean,
    onSingleTap: () -> Unit,
    onDoubleTapLeft: () -> Unit,
    onDoubleTapRight: () -> Unit,
    onVolumeDrag: (deltaPercent: Int) -> Unit,
    onBrightnessDrag: (deltaPercent: Int) -> Unit,
    onSeekDrag: (deltaMs: Long) -> Unit,
    onGestureEnd: () -> Unit
): Modifier = this
    .pointerInput(isLocked) {
        detectTapGestures(
            onTap = { onSingleTap() },
            onDoubleTap = { offset ->
                if (isLocked) return@detectTapGestures
                val halfWidth = size.width / 2f
                if (offset.x < halfWidth) {
                    onDoubleTapLeft()
                } else {
                    onDoubleTapRight()
                }
            }
        )
    }
    .pointerInput(isLocked) {
        detectDragGestures(
            onDragStart = { },
            onDragEnd = { onGestureEnd() },
            onDragCancel = { onGestureEnd() },
            onDrag = { change, dragAmount ->
                if (isLocked) return@detectDragGestures
                change.consume()
                val width = size.width.toFloat()
                val height = size.height.toFloat()
                val startX = change.position.x

                // Decide drag direction: vertical vs horizontal
                if (abs(dragAmount.y) > abs(dragAmount.x)) {
                    // Vertical Drag: Left 40% = Brightness, Right 40% = Volume
                    val deltaPercent = (-dragAmount.y / height * 120).toInt()
                    if (startX < width * 0.4f) {
                        onBrightnessDrag(deltaPercent)
                    } else if (startX > width * 0.6f) {
                        onVolumeDrag(deltaPercent)
                    }
                } else {
                    // Horizontal Drag: Timeline Seek Scrubbing (+/- milliseconds)
                    val deltaMs = (dragAmount.x / width * 60_000).toLong()
                    onSeekDrag(deltaMs)
                }
            }
        )
    }
