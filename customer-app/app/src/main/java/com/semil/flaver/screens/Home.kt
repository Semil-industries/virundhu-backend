package com.semil.flaver.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SoupKitchen
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.RamenDining
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import com.semil.flaver.LocalApp
import com.semil.flaver.R
import com.semil.flaver.data.Kitchen
import com.semil.flaver.data.KitchenType
import com.semil.flaver.data.Sample
import com.semil.flaver.nav.LocalNav
import com.semil.flaver.nav.Routes
import com.semil.flaver.ui.components.*
import com.semil.flaver.ui.motion.pressScale
import com.semil.flaver.ui.motion.riseIn
import com.semil.flaver.ui.theme.Amethyst
import com.semil.flaver.ui.theme.Flaver
import kotlinx.coroutines.delay
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.ui.text.style.TextOverflow
import com.semil.flaver.ui.theme.CloudTint
import com.semil.flaver.ui.theme.FoodTint
import com.semil.flaver.ui.theme.TakeawayTint
import com.semil.flaver.ui.theme.Tint
import com.semil.flaver.ui.theme.Tinted
import com.semil.flaver.ui.theme.moodTint
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val TABS_INDEX = 3

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen() {
    val nav = LocalNav.current
    val app = LocalApp.current
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val mode = if (app.homeMode == 2) 2 else 0
    val pinned by remember { derivedStateOf { list.firstVisibleItemIndex >= TABS_INDEX } }
    Tinted(if (mode == 2) CloudTint else FoodTint) {
        val c = Flaver.colors
        Box(Modifier.fillMaxSize().background(c.bg)) {
            // Soft brand wash behind the header that fades as the page scrolls.
            Box(Modifier.fillMaxWidth().height(260.dp).graphicsLayer {
                alpha = if (list.firstVisibleItemIndex > 0) 0f else 1f - (list.firstVisibleItemScrollOffset / 400f).coerceIn(0f, 1f)
            }.background(Brush.verticalGradient(listOf(c.headerTint, c.bg))))
            LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), state = list, contentPadding = PaddingValues(bottom = 120.dp)) {
                item(key = "header") { HomeHeader() }
                item(key = "search") { SearchBar(Modifier.padding(horizontal = 16.dp)) { nav.tab(Routes.Explore) } }
                item(key = "ads") { Spacer(16.dp); OfferCarousel(); Spacer(8.dp) }
                stickyHeader(key = "tabs") {
                    ModeTabs(mode, pinned) { pick ->
                        when (pick) {
                            1 -> nav.tab(Routes.Takeaway)
                            else -> if (pick != mode) {
                                app.homeMode = pick
                                if (pinned) scope.launch { list.animateScrollToItem(TABS_INDEX) }
                            }
                        }
                    }
                }
                if (mode == 0) foodFeed(nav) else cloudFeed(nav)
            }
            // Keeps the status-bar strip solid once content scrolls under it.
            Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(if (pinned) c.bg else Color.Transparent))
        }
    }
}

private val feedIn = tween<Float>(320)

private val homeCooks = Sample.kitchens.filter { it.type == KitchenType.HomeFood }
private val restaurants = Sample.kitchens.filter { it.type == KitchenType.Restaurant }
private val cloud = Sample.kitchens.filter { it.type == KitchenType.CloudKitchen }

private fun LazyListScope.foodFeed(nav: com.semil.flaver.nav.Nav) {
    item(key = "f-mood") {
        Column(Modifier.animateItem(fadeInSpec = feedIn)) {
            Spacer(20.dp); SectionHeader("What’s on your mind?", "Pick a mood, the app changes colour with it"); Spacer(14.dp); MoodRow()
        }
    }
    item(key = "f-explore") { Column(Modifier.animateItem(fadeInSpec = feedIn)) { Spacer(28.dp); SectionHeader("Explore Flaver", "Every world has its own flavour"); Spacer(14.dp); ExploreGrid() } }
    item(key = "f-home") {
        Column(Modifier.animateItem(fadeInSpec = feedIn)) {
            Spacer(28.dp); SectionHeader("From home kitchens", "Cooked fresh today in small batches", action = "See all") { nav.tab(Routes.Explore) }; Spacer(14.dp)
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                itemsIndexed(homeCooks) { i, k -> HomeKitchenCard(k, Modifier.riseIn(i)) { nav.go(Routes.restaurant(k.id)) } }
            }
        }
    }
    item(key = "f-chips") {
        Column(Modifier.animateItem(fadeInSpec = feedIn)) {
            Spacer(24.dp)
            FilterRow(listOf("Fast delivery", "Rating 4.0+", "Pure veg", "Offers", "Under ₹300"))
            Spacer(20.dp)
            SectionHeader("Restaurants to explore", "312 open now around Adyar")
            Spacer(6.dp)
        }
    }
    itemsIndexed(restaurants, key = { _, k -> "f-${k.id}" }) { i, k ->
        KitchenCard(k, Modifier.animateItem(fadeInSpec = feedIn).padding(horizontal = 16.dp, vertical = 10.dp).riseIn(i)) { nav.go(Routes.restaurant(k.id)) }
    }
}

private fun LazyListScope.cloudFeed(nav: com.semil.flaver.nav.Nav) {
    item(key = "c-intro") {
        val c = Flaver.colors
        Row(Modifier.animateItem(fadeInSpec = feedIn).padding(16.dp).fillMaxWidth().clip(R20).background(c.brandSoft).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Cloud kitchens", style = MaterialTheme.typography.titleLarge, color = c.text)
                Spacer(2.dp)
                Text("Delivery-only brands cooking from hygienic central kitchens near you.", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
            }
            Spacer(Modifier.width(12.dp))
            Box(Modifier.size(56.dp).clip(CircleShape).background(c.brand), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.SoupKitchen, null, tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }
    }
    item(key = "c-brands") {
        val c = Flaver.colors
        Column(Modifier.animateItem(fadeInSpec = feedIn)) {
            SectionHeader("Top brands", "Most ordered this week")
            Spacer(14.dp)
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                itemsIndexed(cloud) { i, k ->
                    Column(Modifier.width(84.dp).riseIn(i).pressScale(0.97f).noRippleClick { nav.go(Routes.restaurant(k.id)) }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(76.dp).shadow(8.dp, CircleShape, spotColor = c.brand).clip(CircleShape).border(2.dp, c.brand, CircleShape).padding(3.dp)) { Photo(thumb(k.cover), Modifier.fillMaxSize(), CircleShape) }
                        Spacer(8.dp)
                        Text(k.name, style = MaterialTheme.typography.labelMedium, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
    item(key = "c-chips") {
        Column(Modifier.animateItem(fadeInSpec = feedIn)) {
            Spacer(24.dp)
            FilterRow(listOf("Under 30 mins", "Rating 4.0+", "Bowls", "Biryani", "Offers"))
            Spacer(20.dp)
            SectionHeader("All cloud kitchens", "${cloud.size * 18} delivering to Adyar")
            Spacer(6.dp)
        }
    }
    itemsIndexed(cloud, key = { _, k -> "c-${k.id}" }) { i, k ->
        KitchenCard(k, Modifier.animateItem(fadeInSpec = feedIn).padding(horizontal = 16.dp, vertical = 10.dp).riseIn(i)) { nav.go(Routes.restaurant(k.id)) }
    }
}

@Composable
private fun FilterRow(labels: List<String>) {
    var sel by remember { mutableIntStateOf(-1) }
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item { FChip("Filters", icon = Icons.Rounded.Tune) }
        itemsIndexed(labels) { i, t -> FChip(t, selected = sel == i) { sel = if (sel == i) -1 else i } }
    }
}

@Composable
private fun HomeHeader() {
    val c = Flaver.colors
    val nav = LocalNav.current
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 10.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).clip(R12).clickable { nav.go(Routes.Location) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocationOn, null, tint = c.brand, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(4.dp))
                Text("Home", style = MaterialTheme.typography.titleLarge, color = c.text)
                Icon(Icons.Rounded.KeyboardArrowDown, null, tint = c.text)
            }
            Text("12/4, 2nd Cross St, Adyar, Chennai", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        AiButton { nav.go(Routes.AskAi) }
        Spacer(Modifier.width(10.dp))
        CircleIconButton(Icons.Outlined.Notifications, size = 42.dp) { nav.go(Routes.Notifications) }
        Spacer(Modifier.width(10.dp))
        Box(Modifier.pressScale(0.9f).size(42.dp).shadow(4.dp, CircleShape).clip(CircleShape).background(c.surface).clickable { nav.tab(Routes.Profile) }, contentAlignment = Alignment.Center) {
            Text("SR", style = MaterialTheme.typography.labelLarge, color = c.text)
        }
    }
}

/** Compact entry to Flaver AI: a purple orb whose light ring slowly turns, with a sparkle. */
@Composable
fun AiButton(onClick: () -> Unit) {
    val app = LocalApp.current
    val t = rememberInfiniteTransition(label = "ai")
    val turn by t.animateFloat(0f, 360f, infiniteRepeatable(tween(if (app.reduceMotion) 20000 else 3200, easing = LinearEasing)), label = "turn")
    val glow by t.animateFloat(0.85f, 1f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "glow")
    Box(Modifier.pressScale(0.88f).size(42.dp).noRippleClick(onClick), contentAlignment = Alignment.Center) {
        Box(Modifier.matchParentSize().graphicsLayer { rotationZ = turn }.clip(CircleShape)
            .background(Brush.sweepGradient(listOf(Amethyst.A400, Color(0xFFFFB86B), Amethyst.A200, Amethyst.A600, Amethyst.A400))))
        Box(Modifier.size(36.dp).graphicsLayer { scaleX = glow; scaleY = glow }.shadow(6.dp, CircleShape, spotColor = Amethyst.A600).clip(CircleShape)
            .background(Brush.linearGradient(listOf(Amethyst.A800, Amethyst.A600))), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.AutoAwesome, "Ask Flaver AI", tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun SearchBar(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = Flaver.colors
    val hints = listOf("biryani", "dosa", "Chettinad chicken", "payasam")
    var i by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { while (true) { delay(2600); i = (i + 1) % hints.size } }
    Row(modifier.fillMaxWidth().height(50.dp).shadow(3.dp, R16, spotColor = Color(0x22000000)).clip(R16).background(c.surface).border(1.dp, c.border, R16).clickable(onClick = onClick).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.Search, null, tint = c.textSecondary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Text("Search for ", style = MaterialTheme.typography.bodyLarge, color = c.textMuted)
        // Rolling hint, like Swiggy's search bar.
        androidx.compose.animation.AnimatedContent(hints[i], transitionSpec = {
            (androidx.compose.animation.slideInVertically { it } + androidx.compose.animation.fadeIn()) togetherWith (androidx.compose.animation.slideOutVertically { -it } + androidx.compose.animation.fadeOut())
        }, label = "hint", modifier = Modifier.weight(1f)) { h -> Text("‘$h’", style = MaterialTheme.typography.bodyLarge, color = c.textMuted) }
        Box(Modifier.width(1.dp).height(22.dp).background(c.border))
        Spacer(Modifier.width(12.dp))
        Icon(Icons.Rounded.Mic, "Voice search", tint = c.brand, modifier = Modifier.size(22.dp))
    }
}

data class ModeItem(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val tint: Tint)

val Modes = listOf(
    ModeItem("Food", Icons.Rounded.RamenDining, FoodTint),
    ModeItem("Takeaway", Icons.Outlined.ShoppingBag, TakeawayTint),
    ModeItem("Cloud kitchen", Icons.Outlined.SoupKitchen, CloudTint),
)

/**
 * Food / Takeaway / Cloud kitchen switch. Used as a sticky header on Home and Takeaway: while it
 * scrolls normally the icons sit in coloured tiles; once it pins to the top the tiles fold away
 * and it becomes a slim tab bar with a sliding underline in the selected mode's colour.
 */
@Composable
fun ModeTabs(selected: Int, pinned: Boolean, onPick: (Int) -> Unit) {
    val c = Flaver.colors
    val fold = animateFloatAsState(if (pinned) 1f else 0f, spring(dampingRatio = 0.85f, stiffness = 380f), label = "fold")
    val showIcons by remember { derivedStateOf { fold.value > 0.5f } }
    val accent by animateColorAsState(Modes[selected].tint.accent, tween(300), label = "accent")
    Column(Modifier.fillMaxWidth().graphicsLayer { shadowElevation = 8.dp.toPx() * fold.value.coerceAtLeast(0f); spotShadowColor = Color(0x33000000) }.background(c.bg)) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            val w = maxWidth / 3
            val x = animateDpAsState(w * selected, spring(dampingRatio = 0.72f, stiffness = 420f), label = "x")
            Row(Modifier.fillMaxWidth()) {
                Modes.forEachIndexed { i, m ->
                    val on = i == selected
                    val lift = animateFloatAsState(if (on) 1f else 0f, spring(dampingRatio = 0.6f, stiffness = 500f), label = "lift")
                    Column(Modifier.weight(1f).pressScale(0.94f).noRippleClick { onPick(i) }.padding(top = 9.dp, bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Column(Modifier.collapse { fold.value }, horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.size(54.dp).graphicsLayer {
                                    translationY = -lift.value * 3f * density
                                    shadowElevation = 8.dp.toPx() * lift.value.coerceAtLeast(0f); shape = R16; spotShadowColor = m.tint.accent
                                }.clip(R16)
                                .background(if (on) Brush.linearGradient(listOf(m.tint.accent, m.tint.deep)) else Brush.linearGradient(listOf(m.tint.soft, m.tint.soft))),
                                contentAlignment = Alignment.Center) {
                                Icon(m.icon, null, tint = if (on) Color.White else m.tint.accent, modifier = Modifier.size(26.dp))
                            }
                            Spacer(6.dp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (showIcons) { Icon(m.icon, null, tint = if (on) m.tint.accent else c.textSecondary, modifier = Modifier.size(16.dp).graphicsLayer { alpha = ((fold.value - 0.5f) * 2f).coerceIn(0f, 1f) }); Spacer(Modifier.width(5.dp)) }
                            Text(m.label, style = MaterialTheme.typography.labelLarge, fontSize = 14.sp,
                                color = if (on) m.tint.accent else c.textSecondary, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
            }
            Box(Modifier.align(Alignment.BottomStart).offset { IntOffset((x.value + w * 0.2f).roundToPx(), 0) }.width(w * 0.6f).height(3.dp).clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)).background(accent))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.border))
    }
}

/** Shrinks and fades its content to nothing as [progress] goes to 1, without recomposing. */
private fun Modifier.collapse(progress: () -> Float) = layout { measurable, constraints ->
    val p = measurable.measure(constraints)
    val k = (1f - progress()).coerceIn(0f, 1f)
    layout(p.width, (p.height * k).roundToInt()) {
        p.placeWithLayer(0, 0) { alpha = k; scaleX = k; scaleY = k; transformOrigin = TransformOrigin(0.5f, 0f) }
    }
}

private data class Offer(val over: String, val title: String, val code: String, val photo: Int)

/** Cover-flow banner carousel: neighbouring pages rotate away in 3D and scale down. */
@Composable
private fun OfferCarousel() {
    val nav = LocalNav.current
    val c = Flaver.colors
    val offers = listOf(
        Offer("TODAY ONLY", "Flat 40% off\nChettinad specials", "Use FLAVER40", R.drawable.food_chettinad_chicken),
        Offer("TAKEAWAY", "Skip the queue,\nsave ₹60", "Pickup from 6:30 PM", R.drawable.place_restaurant),
        Offer("CLOUD KITCHENS", "Rice bowls\nfrom ₹149", "Delivered in 25 mins", R.drawable.food_biryani),
    )
    val pager = rememberPagerState { offers.size }
    LaunchedEffect(pager) { while (true) { delay(4200); pager.animateScrollToPage((pager.currentPage + 1) % offers.size) } }
    HorizontalPager(pager, contentPadding = PaddingValues(horizontal = 16.dp), pageSpacing = 12.dp) { page ->
        val o = offers[page]
        ScrimPhoto(o.photo, Modifier.fillMaxWidth().height(180.dp).graphicsLayer {
            val off = (pager.currentPage - page) + pager.currentPageOffsetFraction
            cameraDistance = 12f * density
            rotationY = off.coerceIn(-1f, 1f) * 22f
            val s = 1f - 0.08f * abs(off).coerceIn(0f, 1f); scaleX = s; scaleY = s
        }.clickable { nav.go(Routes.restaurant("amma")) }, strength = 0.85f) {
            Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(0f to Color.Black.copy(alpha = 0.7f), 0.7f to Color.Transparent)))
            Column(Modifier.align(Alignment.CenterStart).padding(18.dp)) {
                Text(o.over, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                Spacer(4.dp)
                Text(o.title, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 25.sp)
                Spacer(4.dp)
                Text(o.code, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                Spacer(10.dp)
                Text("Order now", style = MaterialTheme.typography.labelMedium, color = Color(0xFF17121F), modifier = Modifier.clip(CircleShape).background(Color.White).padding(horizontal = 14.dp, vertical = 7.dp))
            }
        }
    }
    Spacer(10.dp)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        repeat(offers.size) { i ->
            val w by animateDpAsState(if (pager.currentPage == i) 18.dp else 6.dp, label = "dot")
            Box(Modifier.padding(horizontal = 3.dp).width(w).height(6.dp).clip(CircleShape).background(if (pager.currentPage == i) c.text else c.border))
        }
    }
}

@Composable
private fun MoodRow() {
    val nav = LocalNav.current
    val c = Flaver.colors
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        itemsIndexed(Sample.moods) { i, m ->
            val mt = moodTint(m.id)
            Column(Modifier.riseIn(i).pressScale(0.97f).noRippleClick { nav.go(Routes.mood(m.id)) }, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(80.dp).shadow(10.dp, CircleShape, spotColor = mt.accent).clip(CircleShape).background(mt.soft).border(2.5.dp, mt.accent, CircleShape).padding(4.dp)) { Photo(thumb(m.photo), Modifier.fillMaxSize(), CircleShape) }
                Spacer(8.dp)
                Text(m.label, style = MaterialTheme.typography.labelMedium, color = mt.accent, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private data class Tile(val title: String, val sub: String, val photo: Int, val a: Color, val b: Color, val go: String)

@Composable
private fun ExploreGrid() {
    val nav = LocalNav.current
    val tiles = listOf(
        Tile("Restaurants", "1,240 near you", R.drawable.food_chettinad_chicken, Color(0xFF4B1E7A), Color(0xFF24103D), Routes.Explore),
        Tile("Cloud kitchens", "310 brands", R.drawable.food_biryani, Color(0xFF1F5E57), Color(0xFF0F2F2C), Routes.Explore),
        Tile("Home food", "Made by moms", R.drawable.person_home_cook, Color(0xFF8A3A1C), Color(0xFF45190B), Routes.restaurant("paati")),
        Tile("Takeaway", "Skip the queue", R.drawable.place_restaurant, Color(0xFF243A6B), Color(0xFF111C36), Routes.Takeaway),
        Tile("Under ₹150", "Pocket-friendly", R.drawable.food_idli, Color(0xFF2E6B33), Color(0xFF15341A), Routes.mood("comfort")),
        Tile("Late night", "Open till 3 AM", R.drawable.food_rose_milk, Color(0xFF3A2470), Color(0xFF1A1036), Routes.mood("sweet")),
    )
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        tiles.chunked(3).forEachIndexed { r, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEachIndexed { i, t ->
                    Box(Modifier.weight(1f).height(118.dp).riseIn(r * 3 + i).pressScale(0.97f).shadow(8.dp, R16, spotColor = t.b).clip(R16)
                        .background(Brush.verticalGradient(listOf(t.a, t.b)))
                        .clickable { if (t.go == Routes.Takeaway) nav.tab(t.go) else if (t.go == Routes.Explore) nav.tab(t.go) else nav.go(t.go) }) {
                        Photo(thumb(t.photo), Modifier.size(78.dp).align(Alignment.BottomEnd).offset(x = 14.dp, y = 14.dp).graphicsLayer { rotationZ = -8f }, CircleShape)
                        Column(Modifier.padding(10.dp)) {
                            Text(t.title, color = Color.White, style = MaterialTheme.typography.titleSmall, lineHeight = 17.sp)
                            Text(t.sub, color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.bodySmall, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TakeawayMini(k: Kitchen, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = Flaver.colors
    Column(modifier.width(220.dp).pressScale(0.97f).clip(R16).clickable(onClick = onClick)) {
        Box(Modifier.fillMaxWidth().height(130.dp)) {
            Photo(k.cover, Modifier.fillMaxSize())
            Pill("Ready in ${k.readyInMin} min", Modifier.align(Alignment.BottomStart).padding(8.dp), icon = Icons.Rounded.Schedule)
        }
        Spacer(8.dp)
        Text(k.name, style = MaterialTheme.typography.titleSmall, color = c.text)
        Row(verticalAlignment = Alignment.CenterVertically) { RatingBadge(k.rating); Text("  ·  ${k.distanceKm} km · Pickup", style = MaterialTheme.typography.bodySmall, color = c.textSecondary) }
    }
}

@Composable
fun HomeKitchenCard(k: Kitchen, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = Flaver.colors
    Column(modifier.width(170.dp).pressScale(0.97f).clip(R16).clickable(onClick = onClick)) {
        Photo(k.cover, Modifier.fillMaxWidth().height(120.dp))
        Spacer(8.dp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Photo(R.drawable.person_home_cook_thumb, Modifier.size(20.dp), CircleShape)
            Spacer(Modifier.width(6.dp))
            Text(k.cook ?: "", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        }
        Spacer(4.dp)
        Text(k.name, style = MaterialTheme.typography.titleSmall, color = c.text)
        Spacer(6.dp)
        Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(c.border)) { Box(Modifier.fillMaxWidth(0.45f).fillMaxHeight().background(c.brand)) }
        Spacer(4.dp)
        Text(k.batchLeft ?: "", style = MaterialTheme.typography.labelMedium, color = c.brand)
    }
}

@Composable
fun KitchenCard(k: Kitchen, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = Flaver.colors
    var fav by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth().pressScale(0.98f).clip(R20).clickable(onClick = onClick)) {
        ScrimPhoto(k.cover, Modifier.fillMaxWidth().height(190.dp)) {
            Text(k.offer, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.3).sp, modifier = Modifier.align(Alignment.BottomStart).padding(14.dp))
            Box(Modifier.align(Alignment.TopEnd).padding(10.dp).pressScale(0.8f).size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.9f)).clickable { fav = !fav }, contentAlignment = Alignment.Center) {
                Icon(if (fav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder, "Favourite", tint = if (fav) Color(0xFFD93A30) else Color(0xFF17121F), modifier = Modifier.size(18.dp))
            }
            Pill(k.type.label.removeSuffix("s"), Modifier.align(Alignment.TopStart).padding(10.dp), bg = Color.Black.copy(alpha = 0.45f), fg = Color.White)
        }
        Column(Modifier.padding(horizontal = 4.dp, vertical = 10.dp)) {
            Text(k.name, style = MaterialTheme.typography.titleLarge, color = c.text)
            Row(verticalAlignment = Alignment.CenterVertically) { RatingBadge(k.rating, k.ratingCount); Text("  ·  ${k.eta}", style = MaterialTheme.typography.labelMedium, color = c.text) }
            Text("${k.cuisines} · ${k.area} · ${k.distanceKm} km", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
        }
    }
}
