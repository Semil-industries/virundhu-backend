package com.semil.flaver.ui.motion

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import com.semil.flaver.LocalApp
import kotlinx.coroutines.launch

const val NAV_MS = 460

/**
 * 3D depth navigation: the incoming screen swings in on the Y axis from the edge while the
 * outgoing one recedes (scales down, tilts away, dims). Direction flips on back navigation.
 */
@Composable
fun Modifier.depthNav(scope: AnimatedVisibilityScope, tab: Boolean): Modifier {
    val app = LocalApp.current
    val p by scope.transition.animateFloat(
        transitionSpec = { tween(NAV_MS, easing = FastOutSlowInEasing) }, label = "depth",
    ) { s -> when (s) { EnterExitState.PreEnter -> 1f; EnterExitState.Visible -> 0f; EnterExitState.PostExit -> -1f } }
    val pop = app.isPop
    val reduce = app.reduceMotion
    val density = LocalDensity.current.density
    return this.graphicsLayer {
        cameraDistance = 14f * density
        if (reduce) { alpha = 1f - kotlin.math.abs(p) * 0.9f; return@graphicsLayer }
        if (tab) {
            // Tabs: lift-and-settle — tilt back on X, scale up from slightly below.
            val a = kotlin.math.abs(p)
            rotationX = 8f * p
            scaleX = 1f - 0.05f * a; scaleY = scaleX
            translationY = 24f * density * p
            alpha = 1f - a
            transformOrigin = TransformOrigin(0.5f, 1f)
            return@graphicsLayer
        }
        val dir = if (pop) -1f else 1f
        if (p > 0f) { // entering
            translationX = dir * p * size.width
            rotationY = -dir * p * 28f
            transformOrigin = TransformOrigin(if (dir > 0) 0f else 1f, 0.5f)
            shadowElevation = 24f * density * (1f - p)
        } else if (p < 0f) { // exiting
            val e = -p
            translationX = -dir * e * size.width * 0.28f
            rotationY = dir * e * 10f
            scaleX = 1f - 0.08f * e; scaleY = scaleX
            alpha = 1f - 0.35f * e
            transformOrigin = TransformOrigin(if (dir > 0) 1f else 0f, 0.5f)
        }
    }
}

/**
 * Press-to-tilt: the element tilts toward the finger in 3D and sinks slightly, then springs back.
 * Observes only — clicks still pass to clickable modifiers below.
 */
fun Modifier.tilt3D(maxDeg: Float = 7f, sink: Float = 0.965f): Modifier = composed {
    val rx = remember { Animatable(0f) }
    val ry = remember { Animatable(0f) }
    val sc = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current.density
    val springy = spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
    this
        .pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val w = size.width.toFloat().coerceAtLeast(1f); val h = size.height.toFloat().coerceAtLeast(1f)
                val nx = (down.position.x / w - 0.5f) * 2f
                val ny = (down.position.y / h - 0.5f) * 2f
                scope.launch { rx.animateTo(-ny * maxDeg, tween(140)) }
                scope.launch { ry.animateTo(nx * maxDeg, tween(140)) }
                scope.launch { sc.animateTo(sink, tween(140)) }
                do {
                    val ev = awaitPointerEvent(PointerEventPass.Initial)
                } while (ev.changes.any { it.pressed })
                scope.launch { rx.animateTo(0f, springy) }
                scope.launch { ry.animateTo(0f, springy) }
                scope.launch { sc.animateTo(1f, springy) }
            }
        }
        .graphicsLayer {
            cameraDistance = 10f * density
            rotationX = rx.value; rotationY = ry.value
            scaleX = sc.value; scaleY = sc.value
        }
}

/** Simple springy press scale for buttons and chips. */
fun Modifier.pressScale(to: Float = 0.95f): Modifier = composed {
    val sc = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    this.pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            scope.launch { sc.animateTo(to, tween(110)) }
            do { val ev = awaitPointerEvent(PointerEventPass.Initial) } while (ev.changes.any { it.pressed })
            scope.launch { sc.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 500f)) }
        }
    }.graphicsLayer { scaleX = sc.value; scaleY = sc.value }
}

/** Staggered rise-in for list items: each item flips up on X with a small delay. */
fun Modifier.riseIn(index: Int, enabled: Boolean = true): Modifier = composed {
    val a = remember { Animatable(if (enabled) 0f else 1f) }
    val density = LocalDensity.current.density
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (enabled) { kotlinx.coroutines.delay((index.coerceAtMost(8) * 55).toLong()); a.animateTo(1f, spring(dampingRatio = 0.8f, stiffness = 260f)) }
    }
    this.graphicsLayer {
        val t = a.value
        cameraDistance = 12f * density
        alpha = t.coerceIn(0f, 1f)
        translationY = (1f - t) * 40f * density
        rotationX = (1f - t) * 18f
        transformOrigin = TransformOrigin(0.5f, 0f)
    }
}
