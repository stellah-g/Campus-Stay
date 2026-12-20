package com.campusstay.newcampusstay.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.campusstay.newcampusstay.ui.theme.CS

/** Frosted "glass" surface used across the app: 7% white fill with a 20% white edge. */
fun Modifier.glass(shape: Shape): Modifier =
    this.background(CS.Glass, shape).border(1.dp, CS.GlassEdge, shape)

/** Network photo with a soft placeholder while loading (and if offline). */
@Composable
fun RoomPhoto(url: String, contentDescription: String?, modifier: Modifier = Modifier) {
    SubcomposeAsyncImage(
        model = url,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier,
        loading = { Box(Modifier.fillMaxSize().background(CS.Raised)) },
        error = { Box(Modifier.fillMaxSize().background(CS.Raised)) },
    )
}

/** Gentle up-and-down float, used for the oval cards. */
@Composable
fun Modifier.floating(periodMs: Int = 3200, delayMs: Int = 0, amplitude: Dp = 4.dp): Modifier {
    val t = rememberInfiniteTransition(label = "float")
    val y by t.animateFloat(
        initialValue = -1f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(periodMs, delayMillis = delayMs, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "floatY",
    )
    return this.graphicsLayer { translationY = y * amplitude.toPx() }
}

/** Small pulsing dot (the green "live" indicator). */
@Composable
fun PulsingDot(size: Dp = 7.dp, modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "pulse")
    val a by t.animateFloat(1f, 0.35f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "pulseA")
    Box(modifier.size(size).alpha(a).background(CS.Mint, CircleShape))
}
