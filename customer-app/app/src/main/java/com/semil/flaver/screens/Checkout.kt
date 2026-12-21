package com.semil.flaver.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.semil.flaver.LocalApp
import com.semil.flaver.R
import com.semil.flaver.data.Dish
import com.semil.flaver.data.Sample
import com.semil.flaver.nav.LocalNav
import com.semil.flaver.nav.Routes
import com.semil.flaver.ui.components.*
import com.semil.flaver.ui.motion.pressScale
import com.semil.flaver.ui.motion.riseIn
import com.semil.flaver.ui.theme.Flaver
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CartScreen() {
    val nav = LocalNav.current
    val app = LocalApp.current
    val c = Flaver.colors
    val k = app.cartKitchen ?: Sample.kitchen("kongu")
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to c.headerTint, 0.25f to c.bg))) {
        if (app.cartCount == 0) TopBar("Your cart", "Nothing added yet", onBack = { nav.back() })
        else TopBar(k.name, if (app.deliveryMode) "${k.eta} to Home" else "Pickup ${app.pickupSlot} · ${k.area}", onBack = { nav.back() })
        if (app.cartCount == 0) {
            Column(Modifier.weight(1f).fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                IconTile(Icons.Outlined.ShoppingBag, size = 72.dp)
                Spacer(16.dp)
                Text("Your cart is empty", style = MaterialTheme.typography.titleLarge, color = c.text)
                Text("Add something tasty to get started", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
                Spacer(20.dp)
                PrimaryButton("Browse kitchens", Modifier.fillMaxWidth()) { nav.reset(Routes.Home) }
            }
            return@Column
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            DeliveryToggle(app.deliveryMode) { app.deliveryMode = it; if (!it) nav.go(Routes.slot(k.id)) }
            Spacer(12.dp)
            FCard(Modifier.fillMaxWidth().riseIn(0)) {
                Column {
                    app.cart.keys.toList().forEach { id ->
                        val d = Sample.dish(id)
                        CartLine(d)
                    }
                    Divider()
                    Row(Modifier.fillMaxWidth().clip(R12).clickable { nav.back() }.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Add, null, tint = c.brand, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
                        Text("Add more items", style = MaterialTheme.typography.labelLarge, color = c.brand)
                    }
                }
            }
            Spacer(20.dp)
            Text("Complete your meal", style = MaterialTheme.typography.titleLarge, color = c.text)
            Spacer(10.dp)
            LazyRow(Modifier.bleed(16.dp), contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                itemsIndexed(listOf("d9", "d6", "d5", "d8").map(Sample::dish)) { i, d ->
                    Column(Modifier.width(132.dp).riseIn(i).clip(R16).background(c.surface).border(1.dp, c.border, R16).padding(8.dp)) {
                        Photo(d.photo, Modifier.fillMaxWidth().height(96.dp), R12)
                        Spacer(6.dp)
                        Text(d.name, style = MaterialTheme.typography.titleSmall, color = c.text, maxLines = 1)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("₹${d.price}", style = MaterialTheme.typography.labelLarge, color = c.text, modifier = Modifier.weight(1f))
                            if (app.qty(d) == 0) Text("ADD", style = MaterialTheme.typography.labelLarge, color = c.brand, modifier = Modifier.pressScale(0.85f).clip(R12).clickable { app.add(d) }.padding(6.dp))
                            else Text("×${app.qty(d)}", style = MaterialTheme.typography.labelLarge, color = c.success, modifier = Modifier.padding(6.dp))
                        }
                    }
                }
            }
            Spacer(16.dp)
            FCard(Modifier.fillMaxWidth().riseIn(1)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(Icons.Outlined.LocalOffer, tint = c.success, bg = c.successSoft)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (app.couponApplied) "₹125 saved with FLAVER125" else "Apply coupon", style = MaterialTheme.typography.titleSmall, color = c.text)
                        Text(if (app.couponApplied) "Applied · View more coupons" else "FLAVER125 · ₹125 off above ₹349", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    Text(if (app.couponApplied) "Remove" else "Apply", style = MaterialTheme.typography.labelLarge, color = if (app.couponApplied) c.danger else c.brand, modifier = Modifier.clip(R12).clickable { app.couponApplied = !app.couponApplied }.padding(6.dp))
                }
            }
            Spacer(12.dp)
            FCard(Modifier.fillMaxWidth().riseIn(2)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Bill details", style = MaterialTheme.typography.titleMedium, color = c.text)
                    BillRow("Item total", "₹${app.itemTotal}")
                    BillRow(if (app.deliveryMode) "Delivery fee · 2.1 km" else "Packing charges", "₹${app.fees - 10}")
                    BillRow("Platform fee", "₹10")
                    if (app.discount > 0) BillRow("Coupon discount", "−₹${app.discount}", c.success)
                    Divider()
                    Row { Text("To pay", style = MaterialTheme.typography.titleMedium, color = c.text, modifier = Modifier.weight(1f)); RollingAmount(app.toPay) }
                }
            }
            Spacer(12.dp)
            FCard(Modifier.fillMaxWidth().riseIn(3)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoLine(Icons.Rounded.DeliveryDining, if (app.deliveryMode) "Delivery in ${k.eta}" else "Pickup at ${app.pickupSlot}", if (app.deliveryMode) "Home · 12/4, 2nd Cross St, Adyar" else "${k.name} · ${k.area}")
                    InfoLine(Icons.Outlined.Phone, "Semil, +91 98765 43210", "Rider will call on arrival")
                }
            }
            Spacer(24.dp)
        }
        BottomBarContainer {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(0.9f).clip(R12).clickable { nav.go(Routes.Payment) }) {
                    Overline("Pay using")
                    Row(verticalAlignment = Alignment.CenterVertically) { Text("${app.paymentMethod} UPI", style = MaterialTheme.typography.titleSmall, color = c.text); Icon(Icons.Rounded.KeyboardArrowDown, null, tint = c.text) }
                }
                PrimaryButton("Pay ₹${app.toPay}", Modifier.weight(1.2f)) { nav.go(Routes.Payment) }
            }
        }
    }
}

@Composable
fun DeliveryToggle(delivery: Boolean, onChange: (Boolean) -> Unit) {
    val c = Flaver.colors
    BoxWithConstraints(Modifier.fillMaxWidth().height(48.dp).clip(R16).background(c.surface).border(1.dp, c.border, R16).padding(4.dp)) {
        val w = maxWidth / 2
        val x by animateDpAsState(if (delivery) 0.dp else w, spring(dampingRatio = 0.7f, stiffness = 400f), label = "dt")
        Box(Modifier.offset(x = x).width(w).fillMaxHeight().clip(R12).background(Color(0xFF17121F)))
        Row(Modifier.fillMaxSize()) {
            listOf(Icons.Rounded.TwoWheeler to "Delivery", Icons.Outlined.ShoppingBag to "Takeaway").forEachIndexed { i, (ic, t) ->
                val sel = (i == 0) == delivery
                Row(Modifier.weight(1f).fillMaxHeight().noRippleClick { onChange(i == 0) }, horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(ic, null, tint = if (sel) Color.White else c.textSecondary, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp))
                    Text(t, style = MaterialTheme.typography.labelLarge, color = if (sel) Color.White else c.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun CartLine(d: Dish) {
    val app = LocalApp.current
    val c = Flaver.colors
    Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalAlignment = Alignment.Top) {
        VegMark(d.veg, Modifier.padding(top = 3.dp)); Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(d.name, style = MaterialTheme.typography.titleSmall, color = c.text)
            Text("Customise", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
        }
        Column(horizontalAlignment = Alignment.End) {
            Row(Modifier.clip(R12).background(c.brandSoft).border(1.dp, c.brand.copy(alpha = 0.25f), R12), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Remove, "Less", tint = c.brand, modifier = Modifier.clickable { app.remove(d) }.padding(7.dp).size(14.dp))
                AnimatedContent(app.qty(d), label = "cq", transitionSpec = { fadeIn(tween(120)) togetherWith fadeOut(tween(120)) }) { Text("$it", style = MaterialTheme.typography.labelLarge, color = c.brand) }
                Icon(Icons.Rounded.Add, "More", tint = c.brand, modifier = Modifier.clickable { app.add(d) }.padding(7.dp).size(14.dp))
            }
            Spacer(4.dp)
            Text("₹${d.price * app.qty(d)}", style = MaterialTheme.typography.labelLarge, color = c.text)
        }
    }
}

@Composable
private fun BillRow(label: String, value: String, valueColor: Color = Flaver.colors.text) {
    Row { Text(label, style = MaterialTheme.typography.bodyMedium, color = Flaver.colors.textSecondary, modifier = Modifier.weight(1f)); Text(value, style = MaterialTheme.typography.bodyMedium, color = valueColor) }
}

@Composable
private fun RollingAmount(v: Int) {
    AnimatedContent(v, label = "amt", transitionSpec = { (androidx.compose.animation.slideInVertically { if (targetState > initialState) it else -it } + fadeIn()) togetherWith (androidx.compose.animation.slideOutVertically { if (targetState > initialState) -it else it } + fadeOut()) }) {
        Text("₹$it", style = MaterialTheme.typography.titleMedium, color = Flaver.colors.text)
    }
}

@Composable
fun InfoLine(icon: ImageVector, title: String, sub: String) {
    val c = Flaver.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconTile(icon, tint = c.text, bg = c.surfaceAlt, size = 36.dp); Spacer(Modifier.width(12.dp))
        Column { Text(title, style = MaterialTheme.typography.titleSmall, color = c.text); Text(sub, style = MaterialTheme.typography.bodySmall, color = c.textSecondary) }
    }
}

// ---------------------------------------------------------------- Payment

private data class PayOpt(val group: String, val badge: String, val name: String, val sub: String?)

@Composable
fun PaymentScreen() {
    val nav = LocalNav.current
    val app = LocalApp.current
    val c = Flaver.colors
    val opts = listOf(
        PayOpt("UPI", "GPay", "Google Pay", "semil@okaxis"), PayOpt("UPI", "PPe", "PhonePe", null), PayOpt("UPI", "PTM", "Paytm UPI", null),
        PayOpt("Cards", "VISA", "HDFC Bank Credit •• 4417", "Saved card"),
        PayOpt("More options", "NB", "Netbanking", "All major banks"), PayOpt("More options", "COD", "Pay on delivery", "Cash or UPI to the rider"),
    )
    val groups = remember { opts.groupBy { it.group }.entries.toList() }
    var sel by remember { mutableStateOf(opts.indexOfFirst { it.name == app.paymentMethod }.coerceAtLeast(0)) }
    var paying by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val count = app.cartCount
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to c.headerTint, 0.25f to c.bg))) {
            TopBar("Payment options", "$count items · Total ₹${app.toPay}", onBack = { nav.back() })
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                groups.forEachIndexed { gi, (g, list) ->
                    FCard(Modifier.fillMaxWidth().riseIn(gi), padding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
                        Column {
                            Overline(g)
                            list.forEach { o ->
                                val i = opts.indexOf(o)
                                Row(Modifier.fillMaxWidth().clip(R12).clickable { sel = i }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(width = 44.dp, height = 32.dp).clip(RoundedCornerShape(8.dp)).border(1.dp, c.border, RoundedCornerShape(8.dp)).background(c.surfaceAlt), contentAlignment = Alignment.Center) {
                                        Text(o.badge, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = c.textSecondary)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(o.name, style = MaterialTheme.typography.titleSmall, color = c.text)
                                        if (o.sub != null) Text(o.sub, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                                    }
                                    RadioDot(sel == i)
                                }
                            }
                            Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (g != "More options") {
                                    Icon(Icons.Rounded.Add, null, tint = c.brand, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp))
                                    Text(if (g == "UPI") "Pay with any UPI ID" else "Add credit or debit card", style = MaterialTheme.typography.labelLarge, color = c.brand)
                                }
                            }
                        }
                    }
                }
                Spacer(8.dp)
            }
            BottomBarContainer {
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, null, tint = c.success, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(4.dp))
                        Text("100% secure payments · prototype, no real charge", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                    }
                    Spacer(10.dp)
                    PrimaryButton("Pay ₹${app.toPay} with ${opts[sel].name.substringBefore(" ••")}", Modifier.fillMaxWidth()) {
                        app.paymentMethod = opts[sel].name
                        paying = true
                        scope.launch { delay(1400); paying = false; if (opts[sel].badge == "PPe") nav.replace(Routes.Failed) else nav.replace(Routes.Placed) }
                    }
                }
            }
        }
        if (paying) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)).noRippleClick {}, contentAlignment = Alignment.Center) {
            FCard {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = c.brand, strokeWidth = 3.dp)
                    Spacer(12.dp)
                    Text("Waiting for ${opts[sel].name}…", style = MaterialTheme.typography.titleSmall, color = c.text)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Placed / Failed

/** Status badge that flips in on Y like a coin, with an expanding ring. */
@Composable
private fun StatusBadge(icon: ImageVector, color: Color, shake: Boolean = false) {
    val flip = remember { Animatable(180f) }
    val ring = rememberInfiniteTransition(label = "ring").animateFloat(0f, 1f, infiniteRepeatable(tween(1600)), label = "r")
    val shakeX = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        flip.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = 120f))
        if (shake) shakeX.animateTo(0f, keyframes { durationMillis = 420; -14f at 60; 12f at 120; -8f at 200; 6f at 280; 0f at 420 })
    }
    Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(84.dp).graphicsLayer { scaleX = 1f + ring.value * 0.5f; scaleY = scaleX; alpha = 1f - ring.value }.clip(CircleShape).background(color.copy(alpha = 0.3f)))
        Box(Modifier.size(84.dp).graphicsLayer { cameraDistance = 10f * density; rotationY = flip.value; translationX = shakeX.value * density }
            .shadow(16.dp, CircleShape, spotColor = color).clip(CircleShape).background(Brush.verticalGradient(listOf(color.copy(alpha = 0.85f), color))), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(44.dp))
        }
    }
}

@Composable
fun PlacedScreen() {
    val nav = LocalNav.current
    androidx.activity.compose.BackHandler { nav.reset(Routes.Home) }
    val app = LocalApp.current
    val c = Flaver.colors
    val total = remember { app.toPay }
    val saved = remember { app.discount }
    val items = remember { app.cartCount }
    LaunchedEffect(Unit) { delay(600); app.cart.clear() }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to (if (c.isDark) c.successSoft else Color(0xFFD9F5E3)), 0.45f to c.bg)).statusBarsPadding().navigationBarsPadding().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(0.6f))
        StatusBadge(Icons.Rounded.Check, c.success)
        Spacer(16.dp)
        Text("Order placed", style = MaterialTheme.typography.displaySmall, color = c.text, modifier = Modifier.riseIn(1))
        Spacer(8.dp)
        Text("Kongu Spice Kitchen has accepted your order and started cooking.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.riseIn(2))
        Spacer(24.dp)
        FCard(Modifier.fillMaxWidth().riseIn(3)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Photo(R.drawable.food_biryani_thumb, Modifier.size(52.dp), R12); Spacer(Modifier.width(12.dp))
                    Column { Text("Arriving by 7:42 PM", style = MaterialTheme.typography.titleMedium, color = c.text); Text("Order #VRD-24910 · $items items", style = MaterialTheme.typography.bodySmall, color = c.textSecondary) }
                }
                Divider()
                BillRow("Paid via ${app.paymentMethod}", "₹$total")
                if (saved > 0) BillRow("You saved", "₹$saved", c.success)
            }
        }
        Spacer(Modifier.weight(1f))
        PrimaryButton("Track order", Modifier.fillMaxWidth(), icon = Icons.Rounded.TwoWheeler) { nav.replace(Routes.Tracking) }
        LinkText("Back to home") { nav.reset(Routes.Home) }
    }
}

@Composable
fun FailedScreen() {
    val nav = LocalNav.current
    val app = LocalApp.current
    val c = Flaver.colors
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to (if (c.isDark) c.dangerSoft else Color(0xFFFDE3E0)), 0.45f to c.bg)).statusBarsPadding().navigationBarsPadding().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(0.6f))
        StatusBadge(Icons.Rounded.Close, c.danger, shake = true)
        Spacer(16.dp)
        Text("Payment didn’t go through", style = MaterialTheme.typography.headlineMedium, color = c.text, textAlign = TextAlign.Center, modifier = Modifier.riseIn(1))
        Spacer(8.dp)
        Text("${app.paymentMethod} timed out. Your cart is saved and the kitchen will hold your order for 5 minutes.", style = MaterialTheme.typography.bodyLarge, color = c.textSecondary, textAlign = TextAlign.Center, modifier = Modifier.riseIn(2))
        Spacer(24.dp)
        FCard(Modifier.fillMaxWidth().riseIn(3)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BillRow("Amount", "₹${app.toPay}")
                BillRow("Reference", "pay_N8x2…41")
                Row(Modifier.fillMaxWidth().clip(R12).background(c.warningSoft).padding(10.dp)) {
                    Icon(Icons.Outlined.Info, null, tint = c.warning, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp))
                    Text("If money was debited, it is refunded within 3–5 working days.", style = MaterialTheme.typography.bodySmall, color = c.warning)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        PrimaryButton("Retry payment", Modifier.fillMaxWidth(), icon = Icons.Rounded.Refresh) { app.paymentMethod = "Google Pay"; nav.replace(Routes.Payment) }
        LinkText("Choose another payment method") { nav.replace(Routes.Payment) }
    }
}

// ---------------------------------------------------------------- Tracking

@Composable
fun TrackingScreen() {
    val nav = LocalNav.current
    val c = Flaver.colors
    val ride = rememberInfiniteTransition(label = "ride").animateFloat(0.15f, 0.62f, infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Restart), label = "p")
    val draw = remember { Animatable(0f) }
    LaunchedEffect(Unit) { draw.animateTo(1f, tween(1400)) }
    var mins by remember { mutableIntStateOf(14) }
    LaunchedEffect(Unit) { while (mins > 9) { delay(6000); mins-- } }
    // The order is already placed: leaving tracking always returns Home, never to the (now empty) cart.
    androidx.activity.compose.BackHandler { nav.reset(Routes.Home) }
    Box(Modifier.fillMaxSize().background(c.bg)) {
        TrackingMap(Modifier.fillMaxWidth().fillMaxHeight(0.52f), { ride.value }, { draw.value })
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            CircleIconButton(Icons.AutoMirrored.Rounded.ArrowBack) { nav.reset(Routes.Home) }
            Spacer(Modifier.weight(1f))
            Text("Help", style = MaterialTheme.typography.labelLarge, color = c.text, modifier = Modifier.shadow(4.dp, CircleShape).clip(CircleShape).background(c.surface).clickable {}.padding(horizontal = 16.dp, vertical = 10.dp))
        }
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(0.54f).shadow(24.dp, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)).background(c.surface)) {
            Box(Modifier.align(Alignment.CenterHorizontally).padding(top = 10.dp).size(40.dp, 4.dp).clip(CircleShape).background(c.border))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp)) {
                AnimatedContent(mins, label = "mins", transitionSpec = { (androidx.compose.animation.slideInVertically { -it } + fadeIn()) togetherWith (androidx.compose.animation.slideOutVertically { it } + fadeOut()) }) {
                    Text("Arriving in $it mins", style = MaterialTheme.typography.headlineMedium, color = c.text)
                }
                Text("Karthik picked up your order · on time", style = MaterialTheme.typography.bodyMedium, color = c.success)
                Spacer(16.dp)
                val pulse = rememberInfiniteTransition(label = "seg").animateFloat(0.2f, 0.85f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "s")
                ProgressSegments(4, 2, { pulse.value })
                Spacer(6.dp)
                Row { listOf("Placed", "Cooked", "On the way", "Delivered").forEachIndexed { i, s -> Text(s, style = MaterialTheme.typography.bodySmall, color = if (i <= 2) c.text else c.textMuted, modifier = Modifier.weight(1f)) } }
                Spacer(18.dp)
                FCard(Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(48.dp).clip(CircleShape).background(c.brandSoft), contentAlignment = Alignment.Center) { Text("K", style = MaterialTheme.typography.titleLarge, color = c.brand) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Karthik", style = MaterialTheme.typography.titleMedium, color = c.text)
                            Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Rounded.Star, null, tint = c.warning, modifier = Modifier.size(12.dp)); Text(" 4.9 · Electric scooter · TN07", style = MaterialTheme.typography.bodySmall, color = c.textSecondary) }
                        }
                        CircleIconButton(Icons.Outlined.ChatBubbleOutline, bg = c.brandSoft, tint = c.brand, size = 40.dp) {}
                        Spacer(Modifier.width(8.dp))
                        CircleIconButton(Icons.Outlined.Phone, bg = c.brandSoft, tint = c.brand, size = 40.dp) {}
                    }
                }
                Spacer(12.dp)
                FCard(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Kongu Spice Kitchen · #VRD-24910", style = MaterialTheme.typography.titleSmall, color = c.text)
                        BillRow("1 × Dindigul Chicken Biryani", "₹249"); BillRow("1 × Egg Kothu Parotta", "₹139"); BillRow("2 × Paal Payasam", "₹138")
                    }
                }
                Spacer(12.dp)
                InfoLine(Icons.Outlined.Home, "Delivering to Home", "12/4, 2nd Cross St, Adyar, Chennai")
                Spacer(16.dp)
            }
        }
    }
}

/** Stylised city map: blocks, roads, a route that draws itself and a rider that follows it. */
@Composable
fun TrackingMap(modifier: Modifier, progress: () -> Float, drawn: () -> Float) {
    val c = Flaver.colors
    val block = if (c.isDark) Color(0xFF241A33) else Color(0xFFE9E6EE)
    val road = if (c.isDark) Color(0xFF15101E) else Color.White
    val park = if (c.isDark) Color(0xFF1C3326) else Color(0xFFD6EEDC)
    val water = if (c.isDark) Color(0xFF17263A) else Color(0xFFDCE9F7)
    val brand = c.brand
    Canvas(modifier.background(road)) {
        val w = size.width; val h = size.height
        val cols = listOf(0f, 0.26f, 0.52f, 0.78f, 1.04f); val rows = listOf(0f, 0.22f, 0.46f, 0.7f, 0.94f)
        for (i in 0 until cols.size - 1) for (j in 0 until rows.size - 1) {
            val col = when { i == 1 && j == 0 -> park; i == 3 && j == 3 -> water; else -> block }
            drawRoundRect(col, Offset(cols[i] * w + 10f, rows[j] * h + 10f), Size((cols[i + 1] - cols[i]) * w - 20f, (rows[j + 1] - rows[j]) * h - 20f), CornerRadius(14f))
        }
        drawLine(road, Offset(0f, h * 0.3f), Offset(w, h * 0.12f), strokeWidth = 26f)
        val path = Path().apply {
            moveTo(w * 0.26f, h * 0.98f); lineTo(w * 0.26f, h * 0.7f); lineTo(w * 0.78f, h * 0.7f); lineTo(w * 0.78f, h * 0.22f); lineTo(w * 0.52f, h * 0.22f)
        }
        val pm = PathMeasure().apply { setPath(path, false) }
        val seg = Path(); pm.getSegment(0f, pm.length * drawn(), seg, true)
        drawPath(seg, brand.copy(alpha = 0.25f), style = Stroke(22f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(seg, brand, style = Stroke(9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        // home + kitchen pins
        val home = pm.getPosition(0f); val kitchen = pm.getPosition(pm.length)
        drawCircle(Color(0xFF17121F), 20f, home); drawCircle(Color.White, 8f, home)
        drawCircle(Color.White, 24f, kitchen); drawCircle(Color(0xFF17121F), 16f, kitchen)
        // rider travels from kitchen towards home
        val pos = pm.getPosition(pm.length * (1f - progress()))
        drawCircle(brand.copy(alpha = 0.22f), 46f, pos)
        drawCircle(Color.White, 26f, pos)
        drawCircle(brand, 18f, pos)
    }
}
