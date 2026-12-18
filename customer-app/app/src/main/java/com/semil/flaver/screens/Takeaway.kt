package com.semil.flaver.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PhoneIphone
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.ExperimentalFoundationApi
import com.semil.flaver.ui.theme.Tinted
import com.semil.flaver.ui.theme.TakeawayTint
import com.semil.flaver.LocalApp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.semil.flaver.LocalApp
import com.semil.flaver.R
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
import kotlin.random.Random

private val Peach = Color(0xFFFCE6D6)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TakeawayScreen() {
    val nav = LocalNav.current
    val app = LocalApp.current
    var filter by remember { mutableIntStateOf(0) }
    val kitchens = Sample.kitchens.filter { it.type != KitchenType.HomeFood }.sortedBy { it.readyInMin }
    val list = rememberLazyListState()
    val pinned by remember { derivedStateOf { list.firstVisibleItemIndex >= 1 } }
    Tinted(TakeawayTint) {
    val c = Flaver.colors
    Box(Modifier.fillMaxSize().background(c.bg)) {
    Box(Modifier.fillMaxWidth().height(260.dp).background(Brush.verticalGradient(listOf(c.headerTint, c.bg))))
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), state = list, contentPadding = PaddingValues(bottom = 120.dp)) {
        item {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("Takeaway", style = MaterialTheme.typography.displaySmall, color = c.text)
                Text("Order ahead. Walk in, pick up, go — no queue.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary)
            }
        }
        stickyHeader {
            ModeTabs(1, pinned) { pick -> if (pick != 1) { app.homeMode = pick; nav.tab(Routes.Home) } }
        }
        item { Spacer(16.dp) }
        item { ActiveTicketBanner(Modifier.padding(horizontal = 16.dp)) { nav.go(Routes.Ticket) } }
        item {
            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(Icons.Outlined.ShoppingBag to "1. Order ahead", Icons.Outlined.Schedule to "2. Pick a slot", Icons.Outlined.QrCode2 to "3. Show code").forEachIndexed { i, (ic, t) ->
                    Column(Modifier.weight(1f).riseIn(i).tilt3D(10f).clip(R16).background(c.surface).border(1.dp, c.border, R16).padding(12.dp)) {
                        Icon(ic, null, tint = c.brand, modifier = Modifier.size(22.dp)); Spacer(10.dp)
                        Text(t, style = MaterialTheme.typography.labelMedium, color = c.text)
                    }
                }
            }
        }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(listOf("Ready in 15 min", "Within 2 km", "Open now", "Pure veg")) { i, t -> FChip(t, selected = filter == i, icon = if (i == 0) Icons.Rounded.Schedule else null) { filter = i } }
            }
            Spacer(18.dp)
            Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${kitchens.size * 4} kitchens ready for pickup", style = MaterialTheme.typography.titleLarge, color = c.text, modifier = Modifier.weight(1f))
                FChip("Map", icon = Icons.Rounded.Map)
            }
            Spacer(8.dp)
        }
        itemsIndexed(kitchens) { i, k ->
            Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp).riseIn(i).tilt3D(5f, 0.98f).clip(R20).clickable { nav.go(Routes.slot(k.id)) }) {
                Box {
                    Photo(k.cover, Modifier.fillMaxWidth().height(180.dp), R20)
                    Pill("Ready in ${k.readyInMin} min", Modifier.align(Alignment.BottomStart).padding(12.dp), icon = Icons.Rounded.Schedule)
                }
                Column(Modifier.padding(horizontal = 4.dp, vertical = 10.dp)) {
                    Text(k.name, style = MaterialTheme.typography.titleLarge, color = c.text)
                    Row(verticalAlignment = Alignment.CenterVertically) { RatingBadge(k.rating); Text("  ·  ${k.distanceKm} km · ${k.area}", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary) }
                    Text("Next slot ${k.nextSlot}", style = MaterialTheme.typography.labelMedium, color = c.brand)
                }
            }
        }
    }
    Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(if (pinned) c.bg else Color.Transparent))
    }
    }
}


@Composable
fun ActiveTicketBanner(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val prog = rememberInfiniteTransition(label = "tb").animateFloat(0.35f, 0.7f, infiniteRepeatable(tween(3000), RepeatMode.Reverse), label = "p")
    Row(modifier.fillMaxWidth().tilt3D(6f).shadow(14.dp, R20, spotColor = Amethyst.A900).clip(R20).background(Amethyst.A900).clickable(onClick = onClick).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("P-042", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, modifier = Modifier.clip(R12).background(Color.White.copy(alpha = 0.12f)).padding(horizontal = 10.dp, vertical = 10.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Preparing · ready at 6:55 PM", color = Color.White, style = MaterialTheme.typography.titleSmall)
            Text("Kongu Spice Kitchen · pickup 7:00 PM", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.bodySmall)
            Spacer(6.dp)
            Box(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f))) { Box(Modifier.fillMaxWidth(prog.value).fillMaxHeight().clip(CircleShape).background(Color.White)) }
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = Color.White)
    }
}

// ---------------------------------------------------------------- Slot

private data class Slot(val time: String, val status: String)

@Composable
fun SlotScreen(id: String) {
    val nav = LocalNav.current
    val app = LocalApp.current
    val c = Flaver.colors
    val k = Sample.kitchen(id)
    var day by remember { mutableIntStateOf(0) }
    var sel by remember { mutableStateOf(app.pickupSlot) }
    val evening = listOf(Slot("6:30 PM", "Available"), Slot("6:45 PM", "Available"), Slot("7:00 PM", "Available"), Slot("7:15 PM", "2 left"), Slot("7:30 PM", "Full"), Slot("7:45 PM", "Available"))
    val night = listOf(Slot("8:00 PM", "2 left"), Slot("8:15 PM", "Available"), Slot("8:30 PM", "Available"))
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to c.headerTint, 0.3f to c.bg))) {
        TopBar("Pickup time", k.name, onBack = { nav.back() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth().riseIn(0).clip(R16).background(c.surface).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Photo(k.cover, Modifier.size(48.dp), R12); Spacer(Modifier.width(12.dp))
                Column { Text(k.name, style = MaterialTheme.typography.titleMedium, color = c.text); Text("21, TTK Road, ${k.area} · ${k.distanceKm} km", style = MaterialTheme.typography.bodySmall, color = c.textSecondary) }
            }
            Spacer(16.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Today" to dayLabel(0), "Tomorrow" to dayLabel(1)).forEachIndexed { i, (t, s) ->
                    val on = day == i
                    Column(Modifier.pressScale().clip(R16).background(if (on) Color(0xFF17121F) else c.surface).border(1.dp, if (on) Color.Transparent else c.border, R16).clickable { day = i }.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Text(t, style = MaterialTheme.typography.titleSmall, color = if (on) Color.White else c.text)
                        Text(s, style = MaterialTheme.typography.bodySmall, color = if (on) Color.White.copy(alpha = 0.7f) else c.textSecondary)
                    }
                }
            }
            Spacer(14.dp)
            Row { Icon(Icons.Outlined.Info, null, tint = c.textSecondary, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp)); Text("Food takes 20–25 min to prepare. Earliest pickup 6:30 PM.", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary) }
            Spacer(14.dp)
            Row(Modifier.fillMaxWidth().tilt3D(5f).clip(R16).background(c.brandSoft).clickable { sel = "7:00 PM" }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                val spin = rememberInfiniteTransition(label = "ai").animateFloat(0f, 360f, infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "s")
                Icon(Icons.Rounded.AutoAwesome, null, tint = c.brand, modifier = Modifier.graphicsLayer { rotationY = spin.value })
                Spacer(Modifier.width(10.dp))
                Column { Text("Suggested: 7:00 PM", style = MaterialTheme.typography.titleSmall, color = c.brand); Text("Fits your drive home from Taramani", style = MaterialTheme.typography.bodySmall, color = c.textSecondary) }
            }
            Spacer(18.dp)
            SlotGrid("Evening", evening, sel) { sel = it }
            Spacer(16.dp)
            SlotGrid("Night", night, sel) { sel = it }
            Spacer(24.dp)
        }
        BottomBarContainer { PrimaryButton("Confirm $sel pickup", Modifier.fillMaxWidth()) { app.pickupSlot = sel; app.deliveryMode = false; nav.go(Routes.Ticket) } }
    }
}

@Composable
private fun SlotGrid(title: String, slots: List<Slot>, sel: String, onPick: (String) -> Unit) {
    val c = Flaver.colors
    Text(title, style = MaterialTheme.typography.titleMedium, color = c.text)
    Spacer(10.dp)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        slots.chunked(3).forEachIndexed { r, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEachIndexed { i, s ->
                    val on = s.time == sel; val full = s.status == "Full"
                    val flip by animateFloatAsState(if (on) 0f else 180f, spring(dampingRatio = 0.6f, stiffness = 300f), label = "flip")
                    Box(Modifier.weight(1f).height(62.dp).riseIn(r * 3 + i).graphicsLayer { cameraDistance = 10f * density; rotationX = if (on) (flip / 180f) * -25f else 0f }
                        .shadow(if (on) 10.dp else 0.dp, R16, spotColor = c.brand).clip(R16)
                        .background(if (on) c.brand else c.surface).border(1.dp, if (on) c.brand else c.border, R16)
                        .clickable(enabled = !full) { onPick(s.time) }, contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(s.time, style = MaterialTheme.typography.titleSmall, color = when { on -> Color.White; full -> c.textMuted; else -> c.text })
                            Text(if (on) "Selected" else s.status, style = MaterialTheme.typography.bodySmall, fontSize = 11.sp, color = when { on -> Color.White.copy(alpha = 0.85f); full -> c.textMuted; s.status.contains("left") -> c.danger; else -> c.success })
                        }
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

// ---------------------------------------------------------------- Ticket

@Composable
fun TicketScreen() {
    val nav = LocalNav.current
    val app = LocalApp.current
    val c = Flaver.colors
    val flip = remember { Animatable(-100f) }
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { flip.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = 90f)); delay(3500); ready = true }
    Column(Modifier.fillMaxSize().background(Amethyst.A900).statusBarsPadding().navigationBarsPadding().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton(Icons.Rounded.Close, bg = Color.White.copy(alpha = 0.12f), tint = Color.White) { nav.reset(Routes.Takeaway) }
            Text("Your pickup", color = Color.White, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Text("Help", color = Color.White, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.12f)).padding(horizontal = 14.dp, vertical = 9.dp))
        }
        Spacer(20.dp)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            // Ticket swings in on Y like a card being handed over.
            Column(Modifier.fillMaxWidth().graphicsLayer { cameraDistance = 14f * density; rotationY = flip.value; alpha = 1f - (kotlin.math.abs(flip.value) / 100f) * 0.8f }
                .tilt3D(6f).shadow(30.dp, R24, spotColor = Amethyst.A400).clip(R24).background(Color.White)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    val dot = rememberInfiniteTransition(label = "dot").animateFloat(0.3f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "d")
                    Row(Modifier.clip(CircleShape).background(if (ready) Color(0xFFE3F6EA) else Color(0xFFE3F6EA)).padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(7.dp).graphicsLayer { alpha = dot.value }.clip(CircleShape).background(Color(0xFF1E9A4F))); Spacer(Modifier.width(6.dp))
                        Text(if (ready) "Ready for pickup" else "Confirmed · Preparing", style = MaterialTheme.typography.labelMedium, color = Color(0xFF1E9A4F))
                    }
                    Spacer(8.dp)
                    Text("Show this at the counter", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF5F5869))
                    Text("P-042", fontSize = 58.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF17121F), letterSpacing = (-2).sp)
                    FakeQr(Modifier.size(170.dp))
                    Spacer(6.dp)
                    Text("Illustrative QR for prototype", style = MaterialTheme.typography.bodySmall, color = Color(0xFF8D8697))
                }
                Canvas(Modifier.fillMaxWidth().height(2.dp).padding(horizontal = 20.dp)) {
                    drawLine(Color(0xFFD9D4DF), Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
                }
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Pickup time" to "Today, ${app.pickupSlot}", "Ready by" to "6:55 PM", "Order ref" to "VRD-TK-24817", "Paid" to "₹434 · UPI").forEach { (a, b) ->
                        Row { Text(a, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF5F5869), modifier = Modifier.weight(1f)); Text(b, style = MaterialTheme.typography.titleSmall, color = Color(0xFF17121F)) }
                    }
                }
            }
        }
        Spacer(12.dp)
        AnimatedVisibility(ready, enter = slideInVertically(spring(dampingRatio = 0.6f)) { it } + fadeIn()) {
            Column {
                PrimaryButton("It’s ready — see status", Modifier.fillMaxWidth(), icon = Icons.Rounded.Check) { nav.go(Routes.Ready) }
                Spacer(10.dp)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            PrimaryButton("Navigate", Modifier.weight(1f), icon = Icons.Rounded.NearMe) {}
            Spacer(Modifier.width(10.dp))
            CircleIconButton(Icons.Outlined.PhoneIphone, bg = Color.White.copy(alpha = 0.12f), tint = Color.White, size = 54.dp) {}
        }
    }
}

/** Deterministic QR-like pattern with the three finder squares (prototype only). */
@Composable
fun FakeQr(modifier: Modifier) {
    Canvas(modifier) {
        val n = 25; val cell = size.width / n
        val rnd = Random(42)
        fun finder(x: Int, y: Int) {
            drawRect(Color(0xFF17121F), Offset(x * cell, y * cell), Size(7 * cell, 7 * cell))
            drawRect(Color.White, Offset((x + 1) * cell, (y + 1) * cell), Size(5 * cell, 5 * cell))
            drawRect(Color(0xFF17121F), Offset((x + 2) * cell, (y + 2) * cell), Size(3 * cell, 3 * cell))
        }
        for (i in 0 until n) for (j in 0 until n) {
            val inFinder = (i < 8 && j < 8) || (i >= n - 8 && j < 8) || (i < 8 && j >= n - 8)
            if (!inFinder && rnd.nextFloat() < 0.48f) drawRect(Color(0xFF17121F), Offset(i * cell, j * cell), Size(cell + 0.5f, cell + 0.5f))
        }
        finder(0, 0); finder(n - 7, 0); finder(0, n - 7)
    }
}

// ---------------------------------------------------------------- Ready

@Composable
fun ReadyScreen() {
    val nav = LocalNav.current
    val c = Flaver.colors
    val drop = remember { Animatable(-1f) }
    LaunchedEffect(Unit) { delay(300); drop.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 160f)) }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to (if (c.isDark) c.successSoft else Color(0xFFD9F5E3)), 0.35f to c.bg))) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(16.dp)) {
            Spacer(84.dp)
            FCard(Modifier.fillMaxWidth().riseIn(0)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(CircleShape).background(c.success), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Check, null, tint = Color.White) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) { Text("Ready for pickup", style = MaterialTheme.typography.titleLarge, color = c.text); Text("Kept warm until 7:15 PM", style = MaterialTheme.typography.bodySmall, color = c.textSecondary) }
                    Text("P-042", color = Color.White, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF17121F)).padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }
            Spacer(12.dp)
            FCard(Modifier.fillMaxWidth().riseIn(1)) {
                Column {
                    listOf(Triple("Order confirmed", "6:31 PM", true), Triple("Being prepared", "6:33 PM", true), Triple("Ready for pickup", "6:55 PM", true), Triple("Collected", "—", false)).forEachIndexed { i, (t, time, done) ->
                        Row(verticalAlignment = Alignment.Top) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.size(20.dp).clip(CircleShape).background(if (done) c.success else Color.Transparent).border(if (done) 0.dp else 1.5.dp, c.textMuted, CircleShape), contentAlignment = Alignment.Center) {
                                    if (done) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(13.dp))
                                }
                                if (i < 3) Box(Modifier.width(2.dp).height(28.dp).background(if (done) c.success else c.border))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(t, style = MaterialTheme.typography.bodyLarge, color = if (done) c.text else c.textMuted, modifier = Modifier.weight(1f))
                            Text(time, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                        }
                    }
                }
            }
            Spacer(12.dp)
            FCard(Modifier.fillMaxWidth().riseIn(2), padding = PaddingValues(0.dp)) {
                Column {
                    val p = rememberInfiniteTransition(label = "walk").animateFloat(0.3f, 0.85f, infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "w")
                    TrackingMap(Modifier.fillMaxWidth().height(150.dp), p.value, 1f)
                    Column(Modifier.padding(16.dp)) {
                        Row { Text("Kongu Spice Kitchen", style = MaterialTheme.typography.titleSmall, color = c.text, modifier = Modifier.weight(1f)); Text("1.8 km · 7 min", style = MaterialTheme.typography.bodySmall, color = c.textSecondary) }
                        Spacer(12.dp)
                        PrimaryButton("Start navigation", Modifier.fillMaxWidth(), icon = Icons.Rounded.NearMe) {}
                        Spacer(4.dp)
                        LinkText("I’ve collected my order", Modifier.align(Alignment.CenterHorizontally)) { nav.go(Routes.Collected) }
                    }
                }
            }
            Spacer(24.dp)
        }
        // Push notification drops in from above with a 3D swing.
        Row(Modifier.statusBarsPadding().padding(12.dp).fillMaxWidth().graphicsLayer {
            translationY = drop.value * 220f * density; rotationX = drop.value * -60f; cameraDistance = 12f * density; transformOrigin = TransformOrigin(0.5f, 0f)
        }.shadow(16.dp, R20).clip(R20).background(c.surface).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            BrandMark(36.dp); Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row { Text("Flaver", style = MaterialTheme.typography.bodySmall, color = c.textSecondary, modifier = Modifier.weight(1f)); Text("now", style = MaterialTheme.typography.bodySmall, color = c.textMuted) }
                Text("P-042 is ready for pickup", style = MaterialTheme.typography.titleSmall, color = c.text)
                Text("Walk in and show your code at the counter.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            }
        }
    }
}

// ---------------------------------------------------------------- Collected

@Composable
fun CollectedScreen() {
    val nav = LocalNav.current
    val app = LocalApp.current
    val c = Flaver.colors
    val spin = remember { Animatable(-180f) }
    var stars by remember { mutableIntStateOf(4) }
    var tags by remember { mutableStateOf(setOf("Hot & fresh")) }
    LaunchedEffect(Unit) { spin.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 80f)) }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to (if (c.isDark) c.headerTint else Color(0xFFFFF1E4)), 0.5f to c.bg)).statusBarsPadding().navigationBarsPadding().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(0.5f))
        Photo(R.drawable.food_biryani, Modifier.size(130.dp).graphicsLayer { cameraDistance = 12f * density; rotationY = spin.value }.shadow(20.dp, CircleShape), CircleShape)
        Spacer(20.dp)
        Text("Enjoy your meal, Semil", style = MaterialTheme.typography.headlineMedium, color = c.text, modifier = Modifier.riseIn(0))
        Spacer(6.dp)
        Text("P-042 collected at 7:02 PM. You skipped an estimated 12-minute wait.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.riseIn(1))
        Spacer(24.dp)
        FCard(Modifier.fillMaxWidth().riseIn(2)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("How was Kongu Spice Kitchen?", style = MaterialTheme.typography.titleMedium, color = c.text)
                Spacer(12.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(5) { i ->
                        val on = i < stars
                        val s by animateFloatAsState(if (on) 1f else 0.85f, spring(dampingRatio = 0.35f, stiffness = 400f), label = "st")
                        Icon(if (on) Icons.Rounded.Star else Icons.Rounded.StarOutline, "Star ${i + 1}", tint = if (on) Color(0xFFF2A516) else c.textMuted,
                            modifier = Modifier.size(36.dp).graphicsLayer { scaleX = s; scaleY = s; rotationY = (1f - s) * 360f }.clip(CircleShape).clickable { stars = i + 1 })
                    }
                }
                Spacer(12.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Hot & fresh", "Well packed", "On time").forEach { t -> FChip(t, selected = t in tags) { tags = if (t in tags) tags - t else tags + t } }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        PrimaryButton("Order again", Modifier.fillMaxWidth(), icon = Icons.Rounded.Refresh) { app.add(Sample.dish("d2")); nav.reset(Routes.Home); }
        LinkText("Back to home") { nav.reset(Routes.Home) }
    }
}

/** "Fri, 18 Dec" for today + [offset] days (Calendar keeps minSdk 24 working without desugaring). */
private fun dayLabel(offset: Int): String {
    val cal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, offset) }
    return java.text.SimpleDateFormat("EEE, d MMM", java.util.Locale.ENGLISH).format(cal.time)
}
