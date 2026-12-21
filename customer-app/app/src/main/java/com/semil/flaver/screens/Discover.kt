package com.semil.flaver.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.semil.flaver.LocalApp
import com.semil.flaver.R
import com.semil.flaver.data.Dish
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

/** Lets a child ignore its parent's horizontal padding (full-bleed hero inside padded lists). */
fun Modifier.bleed(h: Dp) = this.layout { m, cs ->
    val extra = h.roundToPx() * 2
    val p = m.measure(cs.copy(minWidth = cs.maxWidth + extra, maxWidth = cs.maxWidth + extra))
    layout(cs.maxWidth, p.height) { p.place(-extra / 2, 0) }
}

@Composable
fun Modifier.hScroll() = this.horizontalScroll(rememberScrollState())

// ---------------------------------------------------------------- Ask AI

private data class Msg(val fromUser: Boolean, val text: String, val dishes: List<Dish> = emptyList())

@Composable
fun AskAiScreen() {
    val nav = LocalNav.current
    val app = LocalApp.current
    val msgs = remember { mutableStateListOf(Msg(true, "Something spicy under ₹300, ready in 20 min for pickup near Adyar")) }
    var thinking by remember { mutableStateOf(true) }
    var input by remember { mutableStateOf("") }
    val list = rememberLazyListState()
    LaunchedEffect(msgs.size) {
        if (msgs.last().fromUser) {
            thinking = true; delay(1300); thinking = false
            msgs += Msg(false, "Found 3 kitchens that can have it ready by 7:00 PM.", listOf(Sample.dish("d1"), Sample.dish("d3"), Sample.dish("d10")))
        }
        list.animateScrollToItem(msgs.size)
    }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF3B1A63), Amethyst.A900, Color(0xFF160A26))))) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton(Icons.Rounded.Close, bg = Color.White.copy(alpha = 0.12f), tint = Color.White) { nav.back() }
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = Amethyst.A200, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
                Text("Flaver AI", color = Color.White, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.width(40.dp))
        }
        LazyColumn(Modifier.weight(1f), state = list, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            itemsIndexed(msgs) { _, m -> if (m.fromUser) UserBubble(m.text) else AiCard(m) }
            if (thinking) item { ThinkingDots() }
        }
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("Make it veg", "Cheaper options", "Show delivery instead", "Something sweet")) { s ->
                Text(s, color = Color.White, style = MaterialTheme.typography.labelMedium, modifier = Modifier.pressScale().clip(CircleShape).border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape).clickable { msgs += Msg(true, s) }.padding(horizontal = 14.dp, vertical = 9.dp))
            }
        }
        Row(Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(50.dp).clip(R16).background(Color.White.copy(alpha = 0.1f)).border(1.dp, Color.White.copy(alpha = 0.15f), R16).padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
                if (input.isEmpty()) Text(if (app.language == "English") "Ask in Tamil or English…" else "தமிழில் கேளுங்கள்…", color = Color.White.copy(alpha = 0.5f), style = MaterialTheme.typography.bodyLarge)
                BasicTextField(input, { input = it }, singleLine = true, textStyle = TextStyle(color = Color.White, fontSize = 15.sp), cursorBrush = SolidColor(Color.White), modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.width(10.dp))
            val pulse = rememberInfiniteTransition(label = "mic").animateFloat(1f, 1.12f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "m")
            Box(Modifier.pressScale(0.85f).size(50.dp).graphicsLayer { if (input.isEmpty()) { scaleX = pulse.value; scaleY = pulse.value } }.shadow(12.dp, R16, spotColor = Amethyst.A400).clip(R16).background(Amethyst.A600)
                .clickable { if (input.isNotBlank()) { msgs += Msg(true, input); input = "" } }, contentAlignment = Alignment.Center) {
                Icon(if (input.isEmpty()) Icons.Rounded.Mic else Icons.AutoMirrored.Rounded.Send, "Send", tint = Color.White)
            }
        }
    }
}

@Composable
private fun UserBubble(text: String) {
    Box(Modifier.fillMaxWidth().riseIn(0, always = true), contentAlignment = Alignment.CenterEnd) {
        Text(text, color = Color.White, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.widthIn(max = 280.dp)
            .clip(RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)).background(Amethyst.A600).padding(horizontal = 14.dp, vertical = 10.dp))
    }
}

@Composable
private fun AiCard(m: Msg) {
    val app = LocalApp.current
    Column(Modifier.fillMaxWidth().riseIn(0, always = true).clip(R20).background(Color.White.copy(alpha = 0.08f)).border(1.dp, Color.White.copy(alpha = 0.12f), R20).padding(14.dp)) {
        Text(m.text, color = Color.White, style = MaterialTheme.typography.bodyLarge)
        Spacer(10.dp)
        Row(Modifier.hScroll(), horizontalArrangement = Arrangement.spacedBy(6.dp)) { listOf("Spicy", "Under ₹300", "Takeaway", "≤ 20 min").forEach { Pill(it, bg = Color.White.copy(alpha = 0.1f), fg = Color.White.copy(alpha = 0.85f)) } }
        m.dishes.forEachIndexed { i, d ->
            Spacer(12.dp)
            Row(Modifier.fillMaxWidth().riseIn(i + 1, always = true).pressScale(0.98f).clip(R16).background(Color.White.copy(alpha = 0.06f)).clickable { app.openDish = d }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Photo(thumb(d.photo), Modifier.size(56.dp), R12)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(d.name, color = Color.White, style = MaterialTheme.typography.titleSmall)
                    Text("${Sample.kitchen(d.kitchenId).name} · Ready 6:5${i + 2} PM", color = Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.bodySmall)
                    Text("₹${d.price}", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
                AddStepper(d, compact = true)
            }
        }
    }
}

@Composable
private fun ThinkingDots() {
    val t = rememberInfiniteTransition(label = "dots")
    Row(Modifier.clip(R16).background(Color.White.copy(alpha = 0.08f)).padding(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(3) { i ->
            val y by t.animateFloat(0f, 1f, infiniteRepeatable(tween(500, delayMillis = i * 140), RepeatMode.Reverse), label = "d$i")
            Box(Modifier.size(8.dp).graphicsLayer { translationY = -y * 6f * density; alpha = 0.4f + 0.6f * y }.clip(CircleShape).background(Color.White))
        }
    }
}

// ---------------------------------------------------------------- Explore

@Composable
fun ExploreScreen() {
    val nav = LocalNav.current
    val app = LocalApp.current
    val c = Flaver.colors
    var cuisine by remember { mutableIntStateOf(0) }
    var type by remember { mutableStateOf<KitchenType?>(null) }
    var query by remember { mutableStateOf("") }
    val ks = remember(type, query) {
        Sample.kitchens.filter { type == null || it.type == type }.filter { query.isBlank() || it.name.contains(query, true) || it.cuisines.contains(query, true) }
    }
    LazyColumn(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to (if (c.isDark) c.headerTint else Color(0xFFE6F4EE)), 0.2f to c.bg)), contentPadding = PaddingValues(bottom = 120.dp)) {
        item {
            Column(Modifier.statusBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("Explore", style = MaterialTheme.typography.displaySmall, color = c.text)
                Spacer(12.dp)
                Row(Modifier.fillMaxWidth().height(50.dp).shadow(3.dp, R16).clip(R16).background(c.surface).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Search, null, tint = c.textMuted); Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f)) {
                        if (query.isEmpty()) Text("Dishes, kitchens or cuisines", color = c.textMuted, style = MaterialTheme.typography.bodyLarge)
                        BasicTextField(query, { query = it }, singleLine = true, textStyle = TextStyle(color = c.text, fontSize = 15.sp), cursorBrush = SolidColor(c.brand), modifier = Modifier.fillMaxWidth())
                    }
                    Icon(Icons.Rounded.Mic, "Voice", tint = c.brand)
                }
            }
        }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(listOf("All", "South Indian", "Chettinad", "Biryani", "Tiffin", "Desserts")) { i, t -> FChip(t, selected = cuisine == i) { cuisine = i } }
            }
        }
        item {
            Spacer(26.dp); SectionHeader("Browse by kitchen", "Restaurants, cloud kitchens and home cooks"); Spacer(12.dp)
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(Triple(KitchenType.Restaurant, R.drawable.place_restaurant, Color(0xFF4B1E7A)), Triple(KitchenType.CloudKitchen, R.drawable.food_biryani, Color(0xFF1F5E57)), Triple(KitchenType.HomeFood, R.drawable.person_home_cook, Color(0xFF8A3A1C))).forEachIndexed { i, (t, p, col) ->
                    val sel = type == t
                    ScrimPhoto(p, Modifier.weight(1f).height(96.dp).riseIn(i).pressScale(0.97f).border(if (sel) 2.5.dp else 0.dp, if (sel) c.brand else Color.Transparent, R16).clickable { type = if (sel) null else t }, shape = R16) {
                        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, col.copy(alpha = 0.85f)))))
                        Text(t.label, color = Color.White, style = MaterialTheme.typography.titleSmall, modifier = Modifier.align(Alignment.BottomStart).padding(10.dp))
                    }
                }
            }
        }
        item { Spacer(8.dp) }
        itemsIndexed(ks, key = { _, k -> k.id }) { i, k ->
            Row(Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth().animateItem().riseIn(i).pressScale(0.97f).clip(R16).background(c.surface).clickable { nav.go(Routes.restaurant(k.id)) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Photo(thumb(k.cover), Modifier.size(76.dp), R12)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(k.name, style = MaterialTheme.typography.titleMedium, color = c.text)
                    Row(verticalAlignment = Alignment.CenterVertically) { RatingBadge(k.rating); Text("  ·  ${k.eta}", style = MaterialTheme.typography.bodySmall, color = c.textSecondary) }
                    Text(k.cuisines, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(k.type.label.removeSuffix("s"), style = MaterialTheme.typography.labelMedium, color = c.brand)
                }
                Icon(Icons.Rounded.ChevronRight, null, tint = c.textMuted)
            }
        }
        item {
            Spacer(22.dp); SectionHeader("Eat well on a budget"); Spacer(12.dp)
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(Triple("Under ₹99", "240 dishes", R.drawable.food_idli), Triple("Under ₹150", "610 dishes", R.drawable.food_kothu_parotta)).forEachIndexed { i, (t, s, p) ->
                    ScrimPhoto(p, Modifier.weight(1f).height(110.dp).riseIn(i).pressScale(0.97f).clickable { nav.go(Routes.mood("comfort")) }) {
                        Column(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                            Text(t, color = Color.White, style = MaterialTheme.typography.titleLarge)
                            Text(s, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
        item {
            Spacer(26.dp); SectionHeader("Cuisines around you"); Spacer(14.dp)
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Sample.cuisines.chunked(4).forEachIndexed { r, row ->
                    Row {
                        row.forEachIndexed { i, cu ->
                            Column(Modifier.weight(1f).riseIn(r * 4 + i).pressScale(0.97f).noRippleClick { nav.go(Routes.mood("spicy")) }, horizontalAlignment = Alignment.CenterHorizontally) {
                                Photo(thumb(cu.photo), Modifier.size(64.dp).shadow(8.dp, CircleShape), CircleShape)
                                Spacer(6.dp)
                                Text(cu.label, style = MaterialTheme.typography.labelMedium, color = c.text)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(24.dp); SectionHeader("Trending in Chennai today"); Spacer(12.dp) }
        itemsIndexed(Sample.dishes.take(6)) { i, d -> DishRow(d, Modifier.padding(horizontal = 16.dp).riseIn(i)) { app.openDish = d } }
    }
}

// ---------------------------------------------------------------- Mood

@Composable
fun MoodScreen(id: String) {
    val nav = LocalNav.current
    val app = LocalApp.current
    val mood = Sample.mood(id)
    val grid = rememberLazyGridState()
    var filter by remember { mutableIntStateOf(1) }
    val all = remember(id) {
        val dishes = Sample.dishes.filter { if (id == "spicy") it.spicy else it.mood.equals(mood.label, true) }.ifEmpty { Sample.dishes }
        dishes + Sample.dishes.filter { it !in dishes }.take(2)
    }
    // Read only while drawing, so scrolling doesn't recompose the screen.
    val scroll = { if (grid.firstVisibleItemIndex == 0) grid.firstVisibleItemScrollOffset.toFloat() else 1000f }
    // Each mood re-colours the whole screen: spicy = soft red, comfort = sky blue, fresh = green, sweet = rose.
    com.semil.flaver.ui.theme.Tinted(com.semil.flaver.ui.theme.moodTint(id)) {
    val c = Flaver.colors
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to c.headerTint, 0.6f to c.headerTint, 1f to c.bg))) {
        LazyVerticalGrid(GridCells.Fixed(2), state = grid, contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item(span = { GridItemSpan(2) }) {
                Box(Modifier.bleed(16.dp).fillMaxWidth().height(270.dp).graphicsLayer { translationY = scroll() * 0.4f }) {
                    ScrimPhoto(mood.photo, Modifier.fillMaxSize().graphicsLayer { scaleX = 1f + scroll() / 2500f; scaleY = scaleX }, shape = RoundedCornerShape(0.dp, 0.dp, 24.dp, 24.dp), strength = 0.9f) {
                        Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                            Pill("MOOD", bg = c.brand, fg = Color.White)
                            Spacer(8.dp)
                            Text(mood.label, color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp)
                            Text(mood.tagline, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            item(span = { GridItemSpan(2) }) {
                Row(Modifier.hScroll(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FChip("Filters", icon = Icons.Rounded.Tune)
                    listOf("Under ₹300", "Pure veg", "Takeaway", "Rating 4.5+").forEachIndexed { i, t -> FChip(t, selected = filter == i + 1, icon = if (i == 1) Icons.Rounded.Eco else null) { filter = i + 1 } }
                }
            }
            itemsIndexed(all) { i, d -> DishTile(d, Modifier.riseIn(i)) { app.openDish = d } }
        }
        CircleIconButton(Icons.AutoMirrored.Rounded.ArrowBack, Modifier.statusBarsPadding().padding(12.dp)) { nav.back() }
        CartBar(Modifier.align(Alignment.BottomCenter))
    }
    }
}

@Composable
fun DishTile(d: Dish, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = Flaver.colors
    Column(modifier.pressScale(0.97f).clip(R16).clickable(onClick = onClick)) {
        Box {
            Photo(d.photo, Modifier.fillMaxWidth().aspectRatio(1f))
            AddStepper(d, Modifier.align(Alignment.BottomEnd).padding(8.dp), compact = true)
        }
        Spacer(8.dp)
        Row(verticalAlignment = Alignment.CenterVertically) { VegMark(d.veg); Spacer(Modifier.width(6.dp)); Text(d.name, style = MaterialTheme.typography.titleSmall, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        Text(Sample.kitchen(d.kitchenId).name, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        Text("₹${d.price}", style = MaterialTheme.typography.labelLarge, color = c.text)
    }
}

@Composable
fun DishRow(d: Dish, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = Flaver.colors
    Column(modifier) {
        Row(Modifier.fillMaxWidth().clip(R16).clickable(onClick = onClick).padding(vertical = 4.dp)) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VegMark(d.veg)
                    if (d.bestseller) { Spacer(Modifier.width(6.dp)); Icon(Icons.Rounded.LocalFireDepartment, null, tint = Color(0xFFE0682B), modifier = Modifier.size(14.dp)); Text("Bestseller", style = MaterialTheme.typography.labelMedium, color = Color(0xFFE0682B)) }
                }
                Spacer(4.dp)
                Text(d.name, style = MaterialTheme.typography.titleMedium, color = c.text)
                Text("₹${d.price}", style = MaterialTheme.typography.titleSmall, color = c.text)
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.Star, null, tint = c.success, modifier = Modifier.size(13.dp)); Text(" ${d.rating} (${d.ratingCount})", style = MaterialTheme.typography.labelMedium, color = c.success) }
                Spacer(4.dp)
                Text(d.description, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Box(Modifier.width(124.dp).height(138.dp)) {
                Photo(d.photo, Modifier.size(124.dp))
                AddStepper(d, Modifier.align(Alignment.BottomCenter))
            }
        }
        Spacer(10.dp)
        Divider()
        Spacer(10.dp)
    }
}

/** Floating cart bar — springs up when the first item is added; count rolls on change. */
@Composable
fun CartBar(modifier: Modifier = Modifier) {
    val app = LocalApp.current
    val nav = LocalNav.current
    val c = Flaver.colors
    AnimatedVisibility(app.cartCount > 0, modifier, enter = slideInVertically(spring(dampingRatio = 0.6f, stiffness = 300f)) { it * 2 } + fadeIn(), exit = slideOutVertically { it * 2 } + fadeOut()) {
        Row(Modifier.navigationBarsPadding().padding(16.dp).fillMaxWidth().pressScale(0.98f).shadow(18.dp, R16, spotColor = c.brand).clip(R16)
            .background(Brush.horizontalGradient(listOf(androidx.compose.ui.graphics.lerp(c.brand, Color.Black, 0.28f), c.brand))).clickable { nav.go(Routes.Cart) }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                AnimatedContent(app.cartCount, transitionSpec = { (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut()) }, label = "cc") { n ->
                    Text("$n item${if (n > 1) "s" else ""} added", color = Color.White, style = MaterialTheme.typography.titleSmall)
                }
                Text("₹${app.itemTotal} · ${if (app.deliveryMode) "Delivery" else "Takeaway"}", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
            }
            Text("View cart", color = Color.White, style = MaterialTheme.typography.labelLarge)
            Icon(Icons.Rounded.ChevronRight, null, tint = Color.White)
        }
    }
}

// ---------------------------------------------------------------- Restaurant

@Composable
fun RestaurantScreen(id: String) {
    val nav = LocalNav.current
    val app = LocalApp.current
    val c = Flaver.colors
    val k = Sample.kitchen(id)
    val list = rememberLazyListState()
    var veg by remember { mutableStateOf(false) }
    var delivery by remember { mutableStateOf(true) }
    val dishes = remember(id, veg) {
        val base = Sample.dishesOf(id)
        (if (base.size < 5) base + Sample.dishes.filter { d -> d !in base }.take(5 - base.size) else base).filter { !veg || it.veg }
    }
    // Both are read only while drawing, so scrolling doesn't recompose the screen.
    val scroll = { if (list.firstVisibleItemIndex == 0) list.firstVisibleItemScrollOffset.toFloat() else 2000f }
    val bar = { ((scroll() - 380f) / 260f).coerceIn(0f, 1f) }
    val density = LocalDensity.current.density
    Box(Modifier.fillMaxSize()) {
        LazyColumn(state = list, contentPadding = PaddingValues(bottom = 150.dp)) {
            item {
                Box {
                    Photo(k.cover, Modifier.fillMaxWidth().height(280.dp).graphicsLayer { val y = scroll(); translationY = y * 0.5f; val s = 1f + y / 3000f; scaleX = s; scaleY = s; alpha = 1f - (y / 900f).coerceIn(0f, 0.6f) },
                        shape = RoundedCornerShape(0.dp))
                    Box(Modifier.matchParentSize().background(Brush.verticalGradient(0f to Color.Black.copy(alpha = 0.35f), 0.4f to Color.Transparent)))
                }
                // Info card floats over the hero and swings up on X as the page lands.
                val land = remember { Animatable(1f) }
                LaunchedEffect(Unit) { land.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = 120f)) }
                Column(Modifier.offset(y = (-70).dp).padding(horizontal = 16.dp).graphicsLayer { cameraDistance = 12f * density; rotationX = land.value * 35f; transformOrigin = TransformOrigin(0.5f, 1f); alpha = 1f - land.value }) {
                    FCard(Modifier.fillMaxWidth()) {
                        Column {
                            Text(k.name, style = MaterialTheme.typography.headlineSmall, color = c.text)
                            Spacer(4.dp)
                            Row(verticalAlignment = Alignment.CenterVertically) { RatingBadge(k.rating, "${k.ratingCount} ratings"); Text("  ·  ₹${k.costForTwo} for two", style = MaterialTheme.typography.labelMedium, color = c.text) }
                            Text(k.cuisines, style = MaterialTheme.typography.bodyMedium, color = c.brand)
                            Spacer(10.dp); Divider(); Spacer(10.dp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Outlet · ${k.area}", style = MaterialTheme.typography.titleSmall, color = c.text)
                                    Text("${k.eta} · ${k.distanceKm} km", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                }
                                Row(Modifier.clip(R12).background(c.surfaceAlt).padding(3.dp)) {
                                    listOf("Delivery", "Takeaway").forEachIndexed { i, t ->
                                        val sel = (i == 0) == delivery
                                        Text(t, style = MaterialTheme.typography.labelMedium, color = if (sel) c.text else c.textSecondary, modifier = Modifier.clip(RoundedCornerShape(9.dp)).background(if (sel) c.surface else Color.Transparent)
                                            .clickable { delivery = i == 0; app.deliveryMode = delivery; if (i == 1) nav.go(Routes.slot(id)) }.padding(horizontal = 12.dp, vertical = 7.dp))
                                    }
                                }
                            }
                        }
                    }
                    Spacer(14.dp)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("Flat ₹125 off" to "Above ₹349 · FLAVER125", "Free delivery" to "On your first 3 orders").forEach { (t, s) ->
                            Row(Modifier.weight(1f).clip(R16).background(c.surface).border(1.dp, c.border, R16).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                IconTile(Icons.Outlined.LocalOffer, size = 32.dp)
                                Spacer(Modifier.width(8.dp))
                                Column { Text(t, style = MaterialTheme.typography.labelMedium, color = c.text); Text(s, style = MaterialTheme.typography.bodySmall, fontSize = 10.sp, color = c.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            }
                        }
                    }
                    Spacer(14.dp)
                    Row(Modifier.hScroll(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.height(36.dp).clip(CircleShape).background(c.surface).border(1.dp, c.border, CircleShape).clickable { veg = !veg }.padding(start = 12.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            VegMark(true); Spacer(Modifier.width(6.dp))
                            Text(if (veg) "Veg only ✓" else "Veg", style = MaterialTheme.typography.labelMedium, color = if (veg) c.success else c.text)
                        }
                        FChip("Bestseller"); FChip("Spicy", icon = Icons.Rounded.LocalFireDepartment); FChip("Rated 4.5+")
                    }
                    Spacer(18.dp)
                    Text("Recommended (${dishes.size})", style = MaterialTheme.typography.titleLarge, color = c.text)
                }
            }
            itemsIndexed(dishes, key = { _, d -> d.id }) { i, d -> DishRow(d, Modifier.padding(horizontal = 16.dp).offset(y = (-56).dp).animateItem().riseIn(i)) { app.openDish = d } }
        }
        // Collapsing top bar: fades in solid white with the kitchen name once the hero scrolls away.
        Box(Modifier.fillMaxWidth().graphicsLayer { val b = bar(); alpha = b; shadowElevation = 6.dp.toPx() * b }.background(c.bg).statusBarsPadding().height(66.dp))
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton(Icons.AutoMirrored.Rounded.ArrowBack) { nav.back() }
            Column(Modifier.weight(1f).graphicsLayer { val b = bar(); alpha = b; translationY = (1f - b) * 14f * density }) {
                Text(k.name, style = MaterialTheme.typography.titleMedium, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(k.eta, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            }
            CircleIconButton(Icons.Rounded.Search) {}
            var fav by remember { mutableStateOf(false) }
            CircleIconButton(if (fav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder, tint = if (fav) Color(0xFFD93A30) else c.text) { fav = !fav }
        }
        Column(Modifier.align(Alignment.BottomEnd), horizontalAlignment = Alignment.End) {
            Row(Modifier.padding(end = 16.dp).pressScale().shadow(12.dp, CircleShape).clip(CircleShape).background(Color(0xFF17121F)).clickable {}.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Rounded.MenuBook, null, tint = Color.White, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("Menu", color = Color.White, style = MaterialTheme.typography.labelMedium)
            }
            CartBar()
            if (app.cartCount == 0) Spacer(Modifier.navigationBarsPadding().height(16.dp))
        }
    }
}

// ---------------------------------------------------------------- Food detail (global sheet)

@Composable
fun FoodDetailSheet() {
    val app = LocalApp.current
    val c = Flaver.colors
    val dish = app.openDish
    var last by remember { mutableStateOf<Dish?>(null) }
    if (dish != null) last = dish
    BackHandler(enabled = dish != null) { app.openDish = null }
    AnimatedVisibility(dish != null, enter = fadeIn(tween(250)), exit = fadeOut(tween(250))) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)).noRippleClick { app.openDish = null })
    }
    val d = last ?: return
    val density = LocalDensity.current.density
    AnimatedVisibility(dish != null, enter = slideInVertically(spring(dampingRatio = 0.82f, stiffness = 260f)) { it } + fadeIn(),
        exit = slideOutVertically(tween(260)) { it } + fadeOut(tween(260)), modifier = Modifier.fillMaxSize()) {
        // 3D: the sheet swings up from a tilted plane as it slides in.
        val tilt by transition.animateFloat(transitionSpec = { spring(dampingRatio = 0.7f, stiffness = 200f) }, label = "tilt") { if (it == EnterExitState.Visible) 0f else 1f }
        var qty by remember(d.id) { mutableIntStateOf(1) }
        var spice by remember(d.id) { mutableIntStateOf(2) }
        var extra by remember(d.id) { mutableStateOf(false) }
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(0.9f)
                .graphicsLayer { cameraDistance = 16f * density; rotationX = tilt * 18f; transformOrigin = TransformOrigin(0.5f, 1f) }) {
                Box(Modifier.align(Alignment.CenterHorizontally).padding(bottom = 12.dp).pressScale(0.85f).size(44.dp).clip(CircleShape).background(Color(0xFF17121F)).clickable { app.openDish = null }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Close, "Close", tint = Color.White)
                }
                Column(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(c.surface)) {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
                        Photo(d.photo, Modifier.fillMaxWidth().height(230.dp), R20)
                        Spacer(14.dp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            VegMark(d.veg); Spacer(Modifier.width(6.dp))
                            if (d.bestseller) Text("Bestseller", style = MaterialTheme.typography.labelMedium, color = Color(0xFFE0682B))
                            if (d.spicy) Text("  ·  Spicy", style = MaterialTheme.typography.labelMedium, color = c.danger)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(d.name, style = MaterialTheme.typography.headlineSmall, color = c.text, modifier = Modifier.weight(1f))
                            var fav by remember(d.id) { mutableStateOf(false) }
                            Icon(if (fav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder, "Favourite", tint = if (fav) c.danger else c.text, modifier = Modifier.pressScale(0.7f).clip(CircleShape).clickable { fav = !fav }.padding(6.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) { Text("₹${d.price}  ", style = MaterialTheme.typography.titleLarge, color = c.text); RatingBadge(d.rating, d.ratingCount) }
                        Spacer(8.dp)
                        Text(d.description, style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
                        Spacer(18.dp)
                        FCard(Modifier.fillMaxWidth()) {
                            Column {
                                Row { Text("Spice level", style = MaterialTheme.typography.titleMedium, color = c.text, modifier = Modifier.weight(1f)); Text("Required · choose 1", style = MaterialTheme.typography.bodySmall, color = c.textMuted) }
                                listOf("Mild", "Medium", "Chettinad hot").forEachIndexed { i, s ->
                                    Row(Modifier.fillMaxWidth().clip(R12).clickable { spice = i }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(s, style = MaterialTheme.typography.bodyLarge, color = c.text, modifier = Modifier.weight(1f)); RadioDot(spice == i)
                                    }
                                }
                            }
                        }
                        Spacer(12.dp)
                        FCard(Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) { Text("Extra parotta (2 pcs)", style = MaterialTheme.typography.titleSmall, color = c.text); Text("+ ₹40", style = MaterialTheme.typography.bodySmall, color = c.textSecondary) }
                                FSwitch(extra) { extra = it }
                            }
                        }
                        Spacer(20.dp)
                    }
                    BottomBarContainer {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Row(Modifier.height(52.dp).clip(R16).border(1.dp, c.border, R16).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("−", fontSize = 22.sp, color = c.brand, modifier = Modifier.clip(CircleShape).clickable { if (qty > 1) qty-- }.padding(horizontal = 10.dp))
                                AnimatedContent(qty, label = "q", transitionSpec = { (slideInVertically { if (targetState > initialState) it else -it } + fadeIn()) togetherWith (slideOutVertically { if (targetState > initialState) -it else it } + fadeOut()) }) { Text("$it", style = MaterialTheme.typography.titleMedium, color = c.text) }
                                Text("+", fontSize = 22.sp, color = c.brand, modifier = Modifier.clip(CircleShape).clickable { qty++ }.padding(horizontal = 10.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            PrimaryButton("Add item · ₹${(d.price + if (extra) 40 else 0) * qty}", Modifier.weight(1f)) { app.add(d, qty); app.openDish = null }
                        }
                    }
                }
            }
        }
    }
}
