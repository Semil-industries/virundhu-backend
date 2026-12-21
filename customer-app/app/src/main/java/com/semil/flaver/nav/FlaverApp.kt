package com.semil.flaver.nav

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.IntOffset
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.semil.flaver.AppState
import com.semil.flaver.LocalApp
import com.semil.flaver.ThemeMode
import com.semil.flaver.screens.*
import com.semil.flaver.ui.components.noRippleClick
import com.semil.flaver.ui.motion.NAV_MS
import com.semil.flaver.ui.motion.Emphasized
import com.semil.flaver.ui.motion.Entrance
import com.semil.flaver.ui.motion.LocalEntrance
import com.semil.flaver.ui.theme.Flaver
import com.semil.flaver.ui.theme.FlaverTheme
import kotlinx.coroutines.delay

object Routes {
    const val Splash = "splash"; const val Login = "login"; const val Otp = "otp"; const val Location = "location"
    const val Home = "home"; const val Explore = "explore"; const val Takeaway = "takeaway"; const val Orders = "orders"; const val Profile = "profile"
    const val AskAi = "ask_ai"; const val Mood = "mood/{id}"; const val Restaurant = "restaurant/{id}"
    const val Cart = "cart"; const val Payment = "payment"; const val Placed = "placed"; const val Failed = "failed"; const val Tracking = "tracking"
    const val Slot = "slot/{id}"; const val Ticket = "ticket"; const val Ready = "ready"; const val Collected = "collected"
    const val Notifications = "notifications"; const val Settings = "settings"
    val tabs = listOf(Home, Explore, Takeaway, Orders, Profile)
    fun mood(id: String) = "mood/$id"; fun restaurant(id: String) = "restaurant/$id"; fun slot(id: String) = "slot/$id"
}

// [app] stays in the constructor for the screenshot tests.
class Nav(private val nc: NavHostController, @Suppress("UNUSED_PARAMETER") app: AppState) {
    fun go(route: String) { nc.navigate(route) { launchSingleTop = true } }
    fun back() { nc.popBackStack() }
    fun tab(route: String) {
        if (nc.currentDestination?.route == route) return
        nc.navigate(route) { popUpTo(Routes.Home) { saveState = true }; launchSingleTop = true; restoreState = true }
    }
    /** Clear the stack and land on [route] (after login, after an order). */
    fun reset(route: String) { nc.navigate(route) { popUpTo(0) { inclusive = true }; launchSingleTop = true } }
    fun replace(route: String) { val cur = nc.currentDestination?.route; nc.navigate(route) { if (cur != null) popUpTo(cur) { inclusive = true } } }
}

val LocalNav = staticCompositionLocalOf<Nav> { error("Nav not provided") }

@Composable
fun FlaverApp() {
    val app = remember { AppState() }
    val dark = when (app.themeMode) { ThemeMode.Light -> false; ThemeMode.Dark -> true; ThemeMode.System -> isSystemInDarkTheme() }
    val nc = rememberNavController()
    val nav = remember(nc) { Nav(nc, app) }
    // Dark status-bar icons on the white theme, light icons in dark mode (whatever the phone's own setting is).
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.SideEffect {
        val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
        androidx.core.view.WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !dark; isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(LocalApp provides app, LocalNav provides nav) {
        FlaverTheme(darkTheme = dark) { Shell(nc, nav, app) }
    }
}

@Composable
internal fun Shell(nc: NavHostController, nav: Nav, app: AppState) {
    val c = Flaver.colors
    val entry by nc.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    Box(Modifier.fillMaxSize().background(c.bg)) {
        NavHost(
            nc, startDestination = Routes.Splash, modifier = Modifier.fillMaxSize(),
            enterTransition = { pageEnter(direction(pop = false), app.reduceMotion) },
            exitTransition = { pageExit(direction(pop = false), app.reduceMotion) },
            popEnterTransition = { pageEnter(direction(pop = true), app.reduceMotion) },
            popExitTransition = { pageExit(direction(pop = true), app.reduceMotion) },
        ) {
            screen(Routes.Splash) { SplashScreen() }
            screen(Routes.Login) { LoginScreen() }
            screen(Routes.Otp) { OtpScreen() }
            screen(Routes.Location) { LocationScreen() }
            screen(Routes.Home) { HomeScreen() }
            screen(Routes.Explore) { ExploreScreen() }
            screen(Routes.Takeaway) { TakeawayScreen() }
            screen(Routes.Orders) { OrdersScreen() }
            screen(Routes.Profile) { ProfileScreen() }
            screen(Routes.AskAi) { AskAiScreen() }
            screen(Routes.Mood) { MoodScreen(it.arguments?.getString("id") ?: "spicy") }
            screen(Routes.Restaurant) { RestaurantScreen(it.arguments?.getString("id") ?: "kongu") }
            screen(Routes.Cart) { CartScreen() }
            screen(Routes.Payment) { PaymentScreen() }
            screen(Routes.Placed) { PlacedScreen() }
            screen(Routes.Failed) { FailedScreen() }
            screen(Routes.Tracking) { TrackingScreen() }
            screen(Routes.Slot) { SlotScreen(it.arguments?.getString("id") ?: "kongu") }
            screen(Routes.Ticket) { TicketScreen() }
            screen(Routes.Ready) { ReadyScreen() }
            screen(Routes.Collected) { CollectedScreen() }
            screen(Routes.Notifications) { NotificationsScreen() }
            screen(Routes.Settings) { SettingsScreen() }
        }

        // Back always routes through Nav so the 3D transition knows it is a pop.
        BackHandler(enabled = app.openDish == null && nc.previousBackStackEntry != null) { nav.back() }

        AnimatedVisibility(
            visible = route in Routes.tabs,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(spring(dampingRatio = 0.75f, stiffness = 300f)) { it } + fadeIn(),
            exit = slideOutVertically(tween(220)) { it } + fadeOut(tween(220)),
        ) { BottomNav(route ?: Routes.Home) { nav.tab(it) } }

        FoodDetailSheet()
    }
}

/** +1 when the new page comes from the right, -1 from the left. Tabs follow their bottom-bar order. */
private fun AnimatedContentTransitionScope<NavBackStackEntry>.direction(pop: Boolean): Int {
    val from = Routes.tabs.indexOf(initialState.destination.route)
    val to = Routes.tabs.indexOf(targetState.destination.route)
    return when {
        from >= 0 && to >= 0 -> if (to > from) 1 else -1
        pop -> -1
        else -> 1
    }
}

private fun pageEnter(dir: Int, reduce: Boolean): EnterTransition =
    if (reduce) fadeIn(tween(NAV_MS))
    else slideInHorizontally(tween(NAV_MS, easing = Emphasized)) { dir * it / 5 } + fadeIn(tween(NAV_MS))

private fun pageExit(dir: Int, reduce: Boolean): ExitTransition =
    if (reduce) fadeOut(tween(NAV_MS))
    else slideOutHorizontally(tween(NAV_MS, easing = Emphasized)) { -dir * it / 10 } + fadeOut(tween(NAV_MS))

private fun NavGraphBuilder.screen(route: String, content: @Composable (NavBackStackEntry) -> Unit) {
    composable(route) { entry ->
        val entrance = remember { Entrance() }
        LaunchedEffect(Unit) { delay(600); entrance.done = true }
        CompositionLocalProvider(LocalEntrance provides entrance) {
            Box(Modifier.fillMaxSize().background(Flaver.colors.bg)) { content(entry) }
        }
    }
}

private data class TabItem(val route: String, val label: String, val on: ImageVector, val off: ImageVector)

private val tabItems = listOf(
    TabItem(Routes.Home, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    TabItem(Routes.Explore, "Explore", Icons.Rounded.Explore, Icons.Outlined.Explore),
    TabItem(Routes.Takeaway, "Takeaway", Icons.Rounded.ShoppingBag, Icons.Outlined.ShoppingBag),
    TabItem(Routes.Orders, "Orders", Icons.AutoMirrored.Rounded.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong),
    TabItem(Routes.Profile, "Profile", Icons.Rounded.Person, Icons.Outlined.Person),
)

/** Floating glass-style bottom nav with a spring-sliding indicator and 3D icon pop. */
@Composable
fun BottomNav(current: String, onSelect: (String) -> Unit) {
    val c = Flaver.colors
    val idx = tabItems.indexOfFirst { it.route == current }.coerceAtLeast(0)
    Box(
        Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 16.dp, vertical = 10.dp)
            .shadow(24.dp, RoundedCornerShape(26.dp), spotColor = Color(0x40240F3D), ambientColor = Color(0x30240F3D))
            .clip(RoundedCornerShape(26.dp)).background(c.surface.copy(alpha = 0.97f))
            .border(1.dp, c.border, RoundedCornerShape(26.dp)).height(68.dp).padding(6.dp),
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val w = maxWidth / tabItems.size
            val x = animateDpAsState(w * idx, spring(dampingRatio = 0.68f, stiffness = 380f), label = "ind")
            Box(Modifier.offset { IntOffset(x.value.roundToPx(), 0) }.width(w).fillMaxHeight().padding(horizontal = 2.dp).shadow(10.dp, RoundedCornerShape(20.dp), spotColor = c.brand)
                .clip(RoundedCornerShape(20.dp)).background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(c.brand.copy(alpha = 0.9f), c.brand))))
            Row(Modifier.fillMaxSize()) {
                tabItems.forEachIndexed { i, t ->
                    val sel = i == idx
                    val lift by animateFloatAsState(if (sel) 1f else 0f, spring(dampingRatio = 0.45f, stiffness = 300f), label = "lift")
                    Column(
                        Modifier.weight(1f).fillMaxHeight().noRippleClick { onSelect(t.route) },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    ) {
                        Icon(if (sel) t.on else t.off, t.label, tint = if (sel) c.onBrand else c.textMuted,
                            modifier = Modifier.size(23.dp).graphicsLayer {
                                cameraDistance = 8f * density
                                rotationY = if (sel) (1f - lift) * 180f else 0f
                                scaleX = 1f + 0.12f * lift; scaleY = scaleX
                                translationY = -2f * density * lift
                            })
                        Text(t.label, fontSize = 10.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, color = if (sel) c.onBrand else c.textMuted, style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp))
                    }
                }
            }
        }
    }
}

private fun Modifier.fillMaxHeight() = this.then(Modifier.fillMaxSize())
