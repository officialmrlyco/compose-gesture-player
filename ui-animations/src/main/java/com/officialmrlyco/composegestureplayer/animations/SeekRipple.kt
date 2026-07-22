package com.officialmrlyco.composegestureplayer.animations

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

/**
 * A YouTube-style Double-Tap Ripple animation for Fast-Forward or Rewind.
 */
@Composable
fun SeekRipple(
    isForward: Boolean,
    seekAmountSeconds: Int,
    onAnimationEnd: () -> Unit
) {
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(0.3f, animationSpec = tween(150))
        alpha.animateTo(0f, animationSpec = tween(400))
        onAnimationEnd()
    }

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.5f)
            .alpha(alpha.value)
            .clip(
                RoundedCornerShape(
                    topStart = if (isForward) 0.dp else 100.dp,
                    bottomStart = if (isForward) 0.dp else 100.dp,
                    topEnd = if (isForward) 100.dp else 0.dp,
                    bottomEnd = if (isForward) 100.dp else 0.dp
                )
            )
            .background(Color.White)
    ) {
        // Here we would typically render the triangular arrows and "+10s" text
        // using Compose icons centered in the Box.
    }
}
