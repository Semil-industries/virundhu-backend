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
import com.semil.flaver.ui.motion.tilt3D
import com.semil.flaver.ui.theme.Amethyst
import com.semil.flaver.ui.theme.Flaver
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen() {
    val nav = LocalNav.current
    val c = Flaver.colors
    val list = rememberLazyListState()
    LazyColumn(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to c.headerTint, 0.18f to c.bg, 1f to c.bg)), state = list, contentPadding = PaddingValues(bottom = 120.dp)) {
        item { HomeHeader() }
        item {
            // Hero tilts back in 3D as it scrolls away.
            val tilt = if (list.firstVisibleItemIndex > 1) 1f else if (list.firstVisibleItemIndex == 1) (list.firstVisibleItemScrollOffset / 600f).coerceIn(0f, 1f) else 0f
            AiHero(Modifier.padding(horizontal = 16.dp).graphicsLayer {
                cameraDistance = 14f * density; rotationX = tilt * 28f; alpha = 1f - tilt * 0.6f
                transformOrigin = TransformOrigin(0.5f, 1f); scaleX = 1f - tilt * 0.06f; scaleY = scaleX
            }) { nav.go(Routes.AskAi) }
        }
        item { ModeSwitch(Modifier.padding(16.dp)) { if (it == 1) nav.tab(Routes.Takeaway) } }
        item { OfferCarousel() }
        item { Spacer(24.dp); SectionHeader("What’s your mood today?", "Curated by taste, not just cuisine"); Spacer(14.dp); MoodRow() }
        item { Spacer(28.dp); SectionHeader("Explore Flaver", "Every world has its own flavour"); Spacer(14.dp); ExploreGrid() }
        item { Spacer(28.dp); SectionHeader("Takeaway near you", "Order ahead, collect without the queue", action = "See all") { nav.tab(Routes.Takeaway) }; Spacer(14.dp) }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                itemsIndexed(Sample.kitchens.filter { it.type != KitchenType.HomeFood }) { i, k -> TakeawayMini(k, Modifier.riseIn(i)) { nav.go(Routes.slot(k.id)) } }
            }
        }
        item { Spacer(28.dp); SectionHeader("From home kitchens", "Cooked fresh today in small batches", action = "See all") { nav.tab(Routes.Explore) }; Spacer(14.dp) }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                itemsIndexed(Sample.kitchens.filter { it.type == KitchenType.HomeFood }) { i, k -> HomeKitchenCard(k, Modifier.riseIn(i)) { nav.go(Routes.restaurant(k.id)) } }
            }
        }
        item {
            Spacer(24.dp)
            var sel by remember { mutableIntStateOf(-1) }
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FChip("Filters", icon = Icons.Rounded.Tune) }
                itemsIndexed(listOf("Fast delivery", "Rating 4.0+", "Pure veg", "Offers", "Under ₹300")) { i, t -> FChip(t, selected = sel == i) { sel = if (sel == i) -1 else i } }
            }
            Spacer(20.dp)
            SectionHeader("Restaurants to explore", "312 open now around Adyar")
            Spacer(14.dp)
        }
        itemsIndexed(Sample.kitchens.filter { it.type != KitchenType.HomeFood }) { i, k ->
            KitchenCard(k, Modifier.padding(horizontal = 16.dp, vertical = 10.dp).riseIn(i)) { nav.go(Routes.restaurant(k.id)) }
        }
    }
}

@Composable
private fun HomeHeader() {
    val c = Flaver.colors
    val nav = LocalNav.current
    Row(Modifier.fillMaxWidth().statusBarsPadding().padding(start = 20.dp, end = 16.dp, top = 10.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).clip(R12).clickable { nav.go(Routes.Location) }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.LocationOn, null, tint = c.brand, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(4.dp))
                Text("Home", style = MaterialTheme.typography.titleLarge, color = c.text)
                Icon(Icons.Rounded.KeyboardArrowDown, null, tint = c.text)
            }
            Text("12/4, 2nd Cross St, Adyar, Chennai", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
        }
        CircleIconButton(Icons.Outlined.Notifications, size = 42.dp) { nav.go(Routes.Notifications) }
        Spacer(Modifier.width(10.dp))
        Box(Modifier.pressScale(0.9f).size(42.dp).shadow(4.dp, CircleShape).clip(CircleShape).background(c.surface).clickable { nav.tab(Routes.Profile) }, contentAlignment = Alignment.Center) {
            Text("SR", style = MaterialTheme.typography.labelLarge, color = c.text)
        }
    }
}

/** The Flaver AI hero — food orbs orbit a glowing core on a tilted 3D ellipse. */
@Composable
fun AiHero(modifier: Modifier = Modifier, onTap: () -> Unit) {
    val app = LocalApp.current
    val t = rememberInfiniteTransition(label = "orbit")
    val angle by t.animateFloat(0f, (2 * Math.PI).toFloat(), infiniteRepeatable(tween(if (app.reduceMotion) 60000 else 14000, easing = LinearEasing)), label = "a")
    val breathe by t.animateFloat(0.92f, 1.06f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "b")
    val spark by t.animateFloat(0f, 360f, infiniteRepeatable(tween(6000, easing = LinearEasing)), label = "s")
    val orbs = listOf(R.drawable.food_chettinad_chicken, R.drawable.food_idli, R.drawable.food_dosa, R.drawable.food_payasam, R.drawable.food_biryani, R.drawable.food_lemon_rice)
    Box(
        modifier.fillMaxWidth().height(250.dp).tilt3D(4f, 0.98f)
            .shadow(20.dp, R24, spotColor = Amethyst.A600, ambientColor = Amethyst.A800)
            .clip(R24)
            .background(Brush.linearGradient(listOf(Color(0xFF3A1766), Amethyst.A600, Color(0xFF9A5ED6))))
            .drawBehind {
                drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.22f), Color.Transparent), center = center.copy(y = size.height * 0.38f), radius = size.width * 0.45f))
            }
            .clickable(onClick = onTap),
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Pill("FLAVER AI", bg = Color.White.copy(alpha = 0.16f), fg = Color.White, icon = Icons.Rounded.AutoAwesome)
            Pill("தமிழ் · EN", bg = Color.White.copy(alpha = 0.16f), fg = Color.White, icon = Icons.Outlined.Translate)
        }
        BoxWithConstraints(Modifier.fillMaxWidth().height(150.dp).padding(top = 22.dp)) {
            val cx = maxWidth / 2; val cy = 62.dp
            orbs.forEachIndexed { i, res ->
                val a = angle + i * (2 * Math.PI / orbs.size).toFloat()
                val depth = (sin(a) + 1f) / 2f // 0 = back, 1 = front
                val x = cx + (maxWidth * 0.38f) * cos(a)
                val y = cy + 30.dp * sin(a)
                val s = lerp(22f, 46f, depth).dp
                Box(Modifier.zIndex(depth * 10f).offset(x = x - s / 2, y = y - s / 2).size(s).graphicsLayer { alpha = 0.55f + 0.45f * depth }
                    .shadow((depth * 8).dp, CircleShape).clip(CircleShape).border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape)) {
                    Photo(res, Modifier.fillMaxSize(), CircleShape)
                }
            }
            Box(Modifier.zIndex(5f).offset(x = cx - 36.dp, y = cy - 36.dp).size(72.dp).graphicsLayer { scaleX = breathe; scaleY = breathe }
                .shadow(24.dp, CircleShape, spotColor = Color.White).clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color.White, Amethyst.A200, Amethyst.A400))), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = Amethyst.A600, modifier = Modifier.size(30.dp).graphicsLayer { rotationZ = spark; cameraDistance = 8f * density; rotationY = spark })
            }
        }
        Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("What's your mood now?", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp)
            Spacer(8.dp)
            Pill("Tap to ask Flaver", bg = Color.White.copy(alpha = 0.18f), fg = Color.White, icon = Icons.Rounded.AutoAwesome, modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape))
        }
    }
}

@Composable
private fun ModeSwitch(modifier: Modifier = Modifier, onPick: (Int) -> Unit) {
    val c = Flaver.colors
    var sel by remember { mutableIntStateOf(0) }
    val items = listOf(Icons.Rounded.RamenDining to "Food", Icons.Outlined.ShoppingBag to "Takeaway", Icons.Outlined.SoupKitchen to "Home kitchen")
    BoxWithConstraints(modifier.fillMaxWidth().height(48.dp).clip(R16).background(c.surfaceAlt).padding(4.dp)) {
        val w = maxWidth / 3
        val x by animateDpAsState(w * sel, androidx.compose.animation.core.spring(dampingRatio = 0.7f, stiffness = 400f), label = "seg")
        Box(Modifier.offset(x = x).width(w).fillMaxHeight().shadow(4.dp, R12).clip(R12).background(c.surface))
        Row(Modifier.fillMaxSize()) {
            items.forEachIndexed { i, (ic, t) ->
                Row(Modifier.weight(1f).fillMaxHeight().noRippleClick { sel = i; onPick(i) }, horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(ic, null, tint = if (sel == i) c.text else c.textSecondary, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(t, style = MaterialTheme.typography.labelMedium, color = if (sel == i) c.text else c.textSecondary, fontWeight = if (sel == i) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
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
        Offer("HOME KITCHENS", "Sunday meals\nby Paati", "12 plates left", R.drawable.food_meals),
    )
    val pager = rememberPagerState { offers.size }
    LaunchedEffect(pager) { while (true) { delay(4200); pager.animateScrollToPage((pager.currentPage + 1) % offers.size) } }
    HorizontalPager(pager, contentPadding = PaddingValues(horizontal = 16.dp), pageSpacing = 12.dp) { page ->
        val o = offers[page]
        val off = (pager.currentPage - page) + pager.currentPageOffsetFraction
        ScrimPhoto(o.photo, Modifier.fillMaxWidth().height(180.dp).graphicsLayer {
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
        itemsIndexed(Sample.moods + Sample.moods.take(2).map { it.copy(id = it.id) }) { i, m ->
            Column(Modifier.riseIn(i).tilt3D(10f, 0.92f).noRippleClick { nav.go(Routes.mood(m.id)) }, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(76.dp).shadow(10.dp, CircleShape, spotColor = Color(0x55000000)).clip(CircleShape).border(2.dp, c.surface, CircleShape)) { Photo(m.photo, Modifier.fillMaxSize(), CircleShape) }
                Spacer(8.dp)
                Text(m.label, style = MaterialTheme.typography.labelMedium, color = c.text)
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
                    Box(Modifier.weight(1f).height(118.dp).riseIn(r * 3 + i).tilt3D(9f).shadow(8.dp, R16, spotColor = t.b).clip(R16)
                        .background(Brush.verticalGradient(listOf(t.a, t.b)))
                        .clickable { if (t.go == Routes.Takeaway) nav.tab(t.go) else if (t.go == Routes.Explore) nav.tab(t.go) else nav.go(t.go) }) {
                        Photo(t.photo, Modifier.size(78.dp).align(Alignment.BottomEnd).offset(x = 14.dp, y = 14.dp).graphicsLayer { rotationZ = -8f }, CircleShape)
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
    Column(modifier.width(220.dp).tilt3D().clip(R16).clickable(onClick = onClick)) {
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
    Column(modifier.width(170.dp).tilt3D().clip(R16).clickable(onClick = onClick)) {
        Photo(k.cover, Modifier.fillMaxWidth().height(120.dp))
        Spacer(8.dp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Photo(R.drawable.person_home_cook, Modifier.size(20.dp), CircleShape)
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
    Column(modifier.fillMaxWidth().tilt3D(5f, 0.98f).clip(R20).clickable(onClick = onClick)) {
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
