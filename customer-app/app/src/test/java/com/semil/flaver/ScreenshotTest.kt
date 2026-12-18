package com.semil.flaver

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.navigation.compose.rememberNavController
import com.github.takahirom.roborazzi.captureRoboImage
import com.semil.flaver.data.Sample
import com.semil.flaver.nav.BottomNav
import com.semil.flaver.nav.LocalNav
import com.semil.flaver.nav.Nav
import com.semil.flaver.nav.Routes
import com.semil.flaver.screens.*
import com.semil.flaver.ui.theme.Flaver
import com.semil.flaver.ui.theme.FlaverTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Renders every screen on the JVM (Robolectric native graphics) into app/screenshots/. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-xxhdpi")
class ScreenshotTest {
    @get:Rule val rule = createComposeRule()

    private fun shot(name: String, dark: Boolean = false, tab: String? = null, settle: Long = 2200, setup: AppState.() -> Unit = {}, scrollPx: Float = 0f, content: @Composable () -> Unit) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            val app = remember { AppState().apply(setup) }
            val nc = rememberNavController()
            val nav = remember { Nav(nc, app) }
            CompositionLocalProvider(LocalApp provides app, LocalNav provides nav) {
                FlaverTheme(darkTheme = dark) {
                    Box(Modifier.fillMaxSize().background(Flaver.colors.bg)) {
                        content()
                        if (tab != null) Box(Modifier.align(Alignment.BottomCenter)) { BottomNav(tab) {} }
                        FoodDetailSheet()
                    }
                }
            }
        }
        rule.mainClock.advanceTimeBy(settle)
        if (scrollPx > 0f) {
            rule.onRoot().performTouchInput { swipe(androidx.compose.ui.geometry.Offset(centerX, height * 0.8f), androidx.compose.ui.geometry.Offset(centerX, height * 0.8f - scrollPx), 400) }
            rule.mainClock.advanceTimeBy(1500)
        }
        rule.onRoot().captureRoboImage("screenshots/$name.png")
    }

    @Test fun s01_splash() = shot("01_splash", settle = 1300) { SplashScreen() }
    @Test fun s02_login() = shot("02_login") { LoginScreen() }
    @Test fun s03_otp() = shot("03_otp") { OtpScreen() }
    @Test fun s04_location() = shot("04_location") { LocationScreen() }
    @Test fun s05_home() = shot("05_home", tab = Routes.Home) { HomeScreen() }
    @Test fun s06_ask_ai() = shot("06_ask_ai") { AskAiScreen() }
    @Test fun s07_explore() = shot("07_explore", tab = Routes.Explore) { ExploreScreen() }
    @Test fun s08_mood() = shot("08_mood_spicy") { MoodScreen("spicy") }
    @Test fun s09_restaurant() = shot("09_restaurant") { RestaurantScreen("kongu") }
    @Test fun s10_food() = shot("10_food_detail", setup = { openDish = Sample.dish("d1") }) { RestaurantScreen("kongu") }
    @Test fun s11_cart() = shot("11_cart") { CartScreen() }
    @Test fun s12_payment() = shot("12_payment") { PaymentScreen() }
    @Test fun s13_placed() = shot("13_order_placed", settle = 400) { PlacedScreen() }
    @Test fun s14_failed() = shot("14_payment_failed") { FailedScreen() }
    @Test fun s15_tracking() = shot("15_tracking", settle = 3000) { TrackingScreen() }
    @Test fun s16_takeaway() = shot("16_takeaway", tab = Routes.Takeaway) { TakeawayScreen() }
    @Test fun s17_slot() = shot("17_pickup_slot") { SlotScreen("kongu") }
    @Test fun s18_ticket() = shot("18_ticket_p042", settle = 4500) { TicketScreen() }
    @Test fun s19_ready() = shot("19_ready_for_pickup") { ReadyScreen() }
    @Test fun s20_collected() = shot("20_collected") { CollectedScreen() }
    @Test fun s21_orders() = shot("21_orders", tab = Routes.Orders) { OrdersScreen() }
    @Test fun s22_notifications() = shot("22_notifications") { NotificationsScreen() }
    @Test fun s23_profile() = shot("23_profile", tab = Routes.Profile) { ProfileScreen() }
    @Test fun s24_settings() = shot("24_settings") { SettingsScreen() }
    @Test fun s25_home_dark() = shot("25_home_dark", dark = true, tab = Routes.Home) { HomeScreen() }
    @Test fun s26_home_pinned() = shot("26_home_tabs_pinned", tab = Routes.Home, scrollPx = 1500f) { HomeScreen() }
    @Test fun s27_home_cloud() = shot("27_home_cloud_kitchen", tab = Routes.Home, setup = { homeMode = 2 }) { HomeScreen() }
    @Test fun s28_mood_comfort() = shot("28_mood_comfort") { MoodScreen("comfort") }
    @Test fun s29_mood_fresh() = shot("29_mood_fresh") { MoodScreen("fresh") }
    @Test fun s30_mood_sweet() = shot("30_mood_sweet") { MoodScreen("sweet") }
    @Test fun s31_restaurant_scrolled() = shot("31_restaurant_scrolled", scrollPx = 1400f) { RestaurantScreen("kongu") }
    @Test fun s32_takeaway_pinned() = shot("32_takeaway_tabs_pinned", tab = Routes.Takeaway, scrollPx = 900f) { TakeawayScreen() }
}
