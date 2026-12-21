package com.semil.flaver.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Length of a page change. */
const val NAV_MS = 250

/** Material "emphasized" curve: quick launch, long soft landing. */
val Emphasized = androidx.compose.animation.core.CubicBezierEasing(0.2f, 0f, 0f, 1f)

/** Set once a screen has finished its entrance, so rows scrolled into view later don't animate. */
class Entrance { var done = false }

val LocalEntrance = staticCompositionLocalOf { Entrance() }

/**
 * Light press effect for buttons, chips and cards. Observes only, so clicks still pass through,
 * and it stays still when the finger is scrolling rather than pressing.
 */
fun Modifier.pressScale(to: Float = 0.95f): Modifier = composed {
    val sc = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    this.pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val press = scope.launch { delay(60); sc.animateTo(to, tween(90)) }
            var scrolled = false
            do {
                val ev = awaitPointerEvent(PointerEventPass.Initial)
                if (ev.changes.any { (it.position - down.position).getDistance() > viewConfiguration.touchSlop }) scrolled = true
            } while (!scrolled && ev.changes.any { it.pressed })
            press.cancel()
            scope.launch {
                // A quick tap ends before the press has shown, so play it now.
                if (!scrolled && sc.value == 1f) sc.animateTo(to, tween(60))
                sc.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 500f))
            }
        }
    }.graphicsLayer { scaleX = sc.value; scaleY = sc.value }
}

/**
 * Staggered rise-in for list items. Plays only while the screen is first appearing;
 * pass [always] for content that arrives later, such as a new chat message.
 */
fun Modifier.riseIn(index: Int, always: Boolean = false): Modifier = composed {
    val entrance = LocalEntrance.current
    val play = remember { always || !entrance.done }
    if (!play) return@composed this
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay((index.coerceAtMost(6) * 40).toLong())
        a.animateTo(1f, tween(220, easing = Emphasized))
    }
    this.graphicsLayer {
        val t = a.value
        alpha = t
        translationY = (1f - t) * 24f * density
    }
}
