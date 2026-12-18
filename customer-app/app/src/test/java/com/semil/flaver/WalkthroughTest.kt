package com.semil.flaver

import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asAndroidBitmap
import com.github.takahirom.roborazzi.captureRoboImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.geometry.Offset
import androidx.navigation.compose.rememberNavController
import com.semil.flaver.data.Sample
import com.semil.flaver.nav.LocalNav
import com.semil.flaver.nav.Nav
import com.semil.flaver.nav.Routes
import com.semil.flaver.nav.Shell
import com.semil.flaver.ui.theme.FlaverTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/** Drives the real app shell with a virtual clock and saves every frame to build/walkthrough/. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-hdpi")
class WalkthroughTest {
    @get:Rule val rule = createComposeRule()
    private val dir = File("build/walkthrough").apply { deleteRecursively(); mkdirs() }
    private var frame = 0
    private val step = 40L

    private fun hold(ms: Long) {
        var t = 0L
        while (t < ms) {
            rule.mainClock.advanceTimeBy(step); t += step
            rule.onRoot().captureRoboImage(File(dir, "f%05d.png".format(frame++)))
        }
    }

    private fun swipe(fromY: Float, toY: Float, ms: Long) {
        rule.onRoot().performTouchInput { swipe(Offset(centerX, height * fromY), Offset(centerX, height * toY), ms) }
    }

    @Test fun walkthrough() {
        rule.mainClock.autoAdvance = false
        lateinit var app: AppState
        lateinit var nav: Nav
        rule.setContent {
            app = remember { AppState() }
            val nc = rememberNavController()
            nav = remember(nc) { Nav(nc, app) }
            CompositionLocalProvider(LocalApp provides app, LocalNav provides nav) {
                FlaverTheme(darkTheme = app.themeMode == ThemeMode.Dark) { Shell(nc, nav, app) }
            }
        }
        fun act(block: () -> Unit) = rule.runOnUiThread(block)

        hold(2900)                                   // splash → login (auto)
        act { nav.go(Routes.Otp) }; hold(1500)
        act { nav.go(Routes.Location) }; hold(1500)
        act { nav.reset(Routes.Home) }; hold(2200)
        swipe(0.75f, 0.25f, 600); hold(1600)
        swipe(0.75f, 0.30f, 600); hold(1400)
        swipe(0.2f, 0.95f, 300); swipe(0.2f, 0.95f, 300); hold(900)
        act { nav.go(Routes.restaurant("kongu")) }; hold(1800)
        act { app.openDish = Sample.dish("d1") }; hold(1800)
        act { app.openDish = null }; hold(700)
        act { nav.go(Routes.Cart) }; hold(1600)
        act { nav.go(Routes.Payment) }; hold(1200)
        act { nav.replace(Routes.Placed) }; hold(2000)
        act { nav.go(Routes.Tracking) }; hold(3000)
        act { nav.reset(Routes.Home) }; hold(900)
        act { nav.tab(Routes.Takeaway) }; hold(1500)
        act { nav.go(Routes.slot("kongu")) }; hold(1300)
        act { nav.go(Routes.Ticket) }; hold(2600)
        act { nav.back() }; hold(700)
        act { nav.back() }; hold(900)
        act { nav.tab(Routes.Orders) }; hold(1300)
        act { nav.tab(Routes.Profile) }; hold(1200)
        act { nav.go(Routes.Settings) }; hold(1000)
        act { app.themeMode = ThemeMode.Dark }; hold(600)
        act { nav.reset(Routes.Home) }; hold(2200)
    }
}
