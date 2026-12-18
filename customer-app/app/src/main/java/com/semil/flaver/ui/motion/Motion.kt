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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import com.semil.flaver.LocalApp
import kotlinx.coroutines.launch

const val NAV_MS = 540

/** Material "emphasized" curve: quick launch, long soft landing. */
val Emphasized = androidx.compose.animation.core.CubicBezierEasing(0.2f, 0f, 0f, 1f)

/**
 * Immersive page motion.
 * Push: the new page swings in from the edge like a card turning toward you (rotationY + scale,
 * rounded corners while in flight) while the old page sinks back, shifts aside and dims under a scrim.
 * Back reverses it. Tabs: a cube turn left or right, by the tab's position in the bottom bar.
 */
@Composable
fun Modifier.depthNav(scope: AnimatedVisibilityScope, tab: Boolean): Modifier {
    val app = LocalApp.current
    val p by scope.transition.animateFloat(
        transitionSpec = { tween(NAV_MS, easing = Emphasized) }, label = "depth",
    ) { s -> when (s) { EnterExitState.PreEnter -> 1f; EnterExitState.Visible -> 0f; EnterExitState.PostExit -> -1f } }
    val pop = app.isPop
    val reduce = app.reduceMotion
    val tabDir = app.tabDir
    val density = LocalDensity.current.density
    val corner = 28f * density
    return this
        .graphicsLayer {
            cameraDistance = 16f * density
            val a = kotlin.math.abs(p)
            if (reduce) { alpha = 1f - a * 0.9f; return@graphicsLayer }
            if (a > 0.001f) { shape = androidx.compose.foundation.shape.RoundedCornerShape(corner * kotlin.math.min(1f, a * 3f)); clip = true }
            if (tab) {
                // Cube turn: both faces hinge on the shared edge.
                val d = tabDir
                if (p > 0f) {
                    translationX = d * p * size.width
                    rotationY = d * p * 38f
                    transformOrigin = TransformOrigin(if (d > 0) 0f else 1f, 0.5f)
                } else if (p < 0f) {
                    translationX = d * p * size.width
                    rotationY = d * p * 38f
                    transformOrigin = TransformOrigin(if (d > 0) 1f else 0f, 0.5f)
                }
                return@graphicsLayer
            }
            val dir = if (pop) -1f else 1f
            if (p > 0f) { // entering
                translationX = dir * p * size.width * 0.9f
                rotationY = -dir * p * 34f
                val sc = 1f - 0.1f * p; scaleX = sc; scaleY = sc
                transformOrigin = TransformOrigin(if (dir > 0) 0f else 1f, 0.5f)
                shadowElevation = 30f * density * (1f - p)
            } else if (p < 0f) { // exiting
                val e = -p
                translationX = -dir * e * size.width * 0.32f
                rotationY = dir * e * 12f
                scaleX = 1f - 0.12f * e; scaleY = scaleX
                transformOrigin = TransformOrigin(if (dir > 0) 1f else 0f, 0.5f)
            }
        }
        .drawWithContent {
            drawContent()
            // Scrim over the page that is being covered (push) or the one being dismissed (back).
            if (!reduce && !tab && p < 0f) drawRect(androidx.compose.ui.graphics.Color.Black, alpha = 0.45f * -p)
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
