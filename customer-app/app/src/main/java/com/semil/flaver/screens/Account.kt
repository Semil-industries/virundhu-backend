package com.semil.flaver.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.TwoWheeler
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.semil.flaver.LocalApp
import com.semil.flaver.R
import com.semil.flaver.ThemeMode
import com.semil.flaver.data.Sample
import com.semil.flaver.nav.LocalNav
import com.semil.flaver.nav.Routes
import com.semil.flaver.ui.components.*
import com.semil.flaver.ui.motion.pressScale
import com.semil.flaver.ui.motion.riseIn
import com.semil.flaver.ui.motion.tilt3D
import com.semil.flaver.ui.theme.Amethyst
import com.semil.flaver.ui.theme.Flaver

private val BlueTint = Color(0xFFE2E9FB)

// ---------------------------------------------------------------- Orders

@Composable
fun OrdersScreen() {
    val nav = LocalNav.current
    val app = LocalApp.current
    val c = Flaver.colors
    var f by remember { mutableIntStateOf(0) }
    LazyColumn(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to (if (c.isDark) c.headerTint else BlueTint), 0.25f to c.bg)), contentPadding = PaddingValues(bottom = 120.dp)) {
        item {
            Text("Your orders", style = MaterialTheme.typography.displaySmall, color = c.text, modifier = Modifier.statusBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(listOf(null to "All", Icons.Rounded.TwoWheeler to "Delivery", Icons.Outlined.ShoppingBag to "Takeaway", Icons.Rounded.Schedule to "Scheduled")) { i, (ic, t) -> FChip(t, selected = f == i, icon = ic) { f = i } }
            }
            Spacer(18.dp)
            Overline("Active", Modifier.padding(horizontal = 20.dp))
            Spacer(8.dp)
        }
        if (f != 2) item {
            FCard(Modifier.padding(horizontal = 16.dp).fillMaxWidth().riseIn(0).tilt3D(4f)) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Photo(R.drawable.food_chettinad_chicken, Modifier.size(52.dp), R12); Spacer(Modifier.width(12.dp))
                        Column { Text("Chettinad Mess", style = MaterialTheme.typography.titleMedium, color = c.text); Text("Arriving in 18 min · Rider Karthik", style = MaterialTheme.typography.bodySmall, color = c.success) }
                    }
                    Spacer(12.dp)
                    ProgressSegments(1, 0, 0.62f)
                    Spacer(12.dp)
                    SecondaryButton("Track order", Modifier.fillMaxWidth(), icon = Icons.Rounded.NearMe) { nav.go(Routes.Tracking) }
                }
            }
            Spacer(12.dp)
        }
        if (f != 1) item { ActiveTicketBanner(Modifier.padding(horizontal = 16.dp).riseIn(1)) { nav.go(Routes.Ticket) } }
        item { Spacer(22.dp); Overline("Past orders", Modifier.padding(horizontal = 20.dp)); Spacer(8.dp) }
        val past = listOf(
            Triple("ambur", "Mutton Biryani × 1, Raita", "28 Nov · 8:14 PM · ₹389" to "Delivered"),
            Triple("murugan", "Ghee Roast × 2, Filter Coffee", "25 Nov · 9:02 AM · ₹236" to "Takeaway · P-017"),
            Triple("amma", "Chettinad Chicken × 1, Parotta × 2", "19 Nov · 1:30 PM · ₹349" to "Delivered"),
            Triple("paati", "Sunday Meals × 2", "16 Nov · 12:45 PM · ₹398" to "Delivered"),
        ).filter { f == 0 || (f == 2) == it.third.second.startsWith("Takeaway") || f == 3 }
        itemsIndexed(past) { i, (kid, items, meta) ->
            val k = Sample.kitchen(kid)
            Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp).riseIn(i + 2).clip(R20).background(c.surface).border(1.dp, c.border, R20).padding(14.dp)) {
                Row {
                    Photo(k.cover, Modifier.size(56.dp), R12); Spacer(Modifier.width(12.dp))
                    Column { Text(k.name, style = MaterialTheme.typography.titleMedium, color = c.text); Text(items, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary); Text(meta.first, style = MaterialTheme.typography.bodySmall, color = c.textMuted) }
                }
                Spacer(12.dp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Check, null, tint = c.success, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp))
                    Text(meta.second, style = MaterialTheme.typography.labelMedium, color = c.text, modifier = Modifier.weight(1f))
                    Text("Rate", style = MaterialTheme.typography.labelMedium, color = c.text, modifier = Modifier.clip(R12).border(1.dp, c.border, R12).clickable { nav.go(Routes.Collected) }.padding(horizontal = 14.dp, vertical = 8.dp))
                    Spacer(Modifier.width(8.dp))
                    Row(Modifier.pressScale().clip(R12).background(Color(0xFF17121F)).clickable { app.add(Sample.dishesOf(kid).first()); nav.go(Routes.Cart) }.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Refresh, null, tint = Color.White, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(4.dp))
                        Text("Reorder", style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Notifications

private data class Note(val icon: ImageVector, val tint: Color, val title: String, val body: String, val time: String, val unread: Boolean, val type: String, val go: String?)

@Composable
fun NotificationsScreen() {
    val nav = LocalNav.current
    val c = Flaver.colors
    var f by remember { mutableIntStateOf(0) }
    val today = listOf(
        Note(Icons.Outlined.ShoppingBag, c.success, "P-042 is ready for pickup", "Walk in and show your code at Kongu Spice Kitchen.", "2m", true, "Takeaway", Routes.Ticket),
        Note(Icons.Rounded.TwoWheeler, c.brand, "Karthik picked up your order", "Chettinad Mess · arriving in 18 min", "14m", true, "Orders", Routes.Tracking),
        Note(Icons.Outlined.LocalOffer, c.warning, "40% off on biryani till 11 PM", "Code BIRYANI40 · on orders above ₹299", "1h", false, "Offers", Routes.mood("spicy")),
    )
    val earlier = listOf(
        Note(Icons.Rounded.StarOutline, c.textSecondary, "Rate Murugan Tiffin Centre", "Tell us how your ghee roast was", "Yesterday", false, "Orders", Routes.Collected),
        Note(Icons.Rounded.AutoAwesome, c.brand, "Your taste profile is ready", "Ask AI now knows you like spicy, Chettinad and dosa", "2d", false, "Account", Routes.AskAi),
        Note(Icons.Outlined.AccountBalanceWallet, c.textSecondary, "Refund of ₹120 processed", "To your UPI account, 2–3 days", "4d", false, "Account", null),
    )
    val tabs = listOf("All", "Orders", "Offers", "Takeaway", "Account")
    fun keep(n: Note) = f == 0 || n.type == tabs[f]
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to c.headerTint, 0.25f to c.bg))) {
        TopBar("Notifications", onBack = { nav.back() })
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) { itemsIndexed(tabs) { i, t -> FChip(t, selected = f == i) { f = i } } }
        Spacer(12.dp)
        LazyColumn(contentPadding = PaddingValues(bottom = 40.dp)) {
            item { Overline("Today", Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) }
            itemsIndexed(today.filter(::keep)) { i, n -> NoteRow(n, i) { n.go?.let(nav::go) } }
            item { Overline("Earlier", Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) }
            itemsIndexed(earlier.filter(::keep)) { i, n -> NoteRow(n, i + 3) { n.go?.let(nav::go) } }
        }
    }
}

@Composable
private fun NoteRow(n: Note, i: Int, onClick: () -> Unit) {
    val c = Flaver.colors
    Row(Modifier.fillMaxWidth().riseIn(i).background(if (n.unread) c.surface else Color.Transparent).clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 14.dp)) {
        IconTile(n.icon, tint = n.tint, bg = n.tint.copy(alpha = 0.12f), size = 38.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(n.title, style = MaterialTheme.typography.titleSmall, color = c.text)
            Text(n.body, style = MaterialTheme.typography.bodyMedium, color = c.textSecondary)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(n.time, style = MaterialTheme.typography.bodySmall, color = c.textMuted)
            if (n.unread) { Spacer(6.dp); Box(Modifier.size(8.dp).clip(CircleShape).background(c.brand)) }
        }
    }
}

// ---------------------------------------------------------------- Profile

@Composable
fun ProfileScreen() {
    val nav = LocalNav.current
    val c = Flaver.colors
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to c.headerTint, 0.3f to c.bg)).verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 16.dp)) {
        Spacer(16.dp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(64.dp).tilt3D(15f).shadow(10.dp, CircleShape).clip(CircleShape).background(Color(0xFF17121F)), contentAlignment = Alignment.Center) { Text("S", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) { Text("Semil", style = MaterialTheme.typography.headlineSmall, color = c.text); Text("+91 98xxx xx210 · Chennai", style = MaterialTheme.typography.bodyMedium, color = c.textSecondary) }
            Text("Edit", style = MaterialTheme.typography.labelLarge, color = c.text, modifier = Modifier.clip(R12).clickable {}.padding(8.dp))
        }
        Spacer(20.dp)
        Row {
            listOf("42" to "Orders", "₹1,240" to "Saved", "12" to "Favourites").forEachIndexed { i, (a, b) ->
                Column(Modifier.weight(1f).riseIn(i)) { Text(a, style = MaterialTheme.typography.titleLarge, color = c.text); Text(b, style = MaterialTheme.typography.bodySmall, color = c.textSecondary) }
            }
        }
        Spacer(20.dp)
        Row(Modifier.fillMaxWidth().riseIn(3).tilt3D(6f).shadow(16.dp, R20, spotColor = Amethyst.A900).clip(R20).background(Brush.linearGradient(listOf(Amethyst.A900, Color(0xFF3A1766)))).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("FLAVER PLUS", style = MaterialTheme.typography.labelSmall, color = Amethyst.A200)
                Text("Free delivery + priority pickup", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text("₹99/month · saved you ₹640 this month", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
            }
            Text("Manage", style = MaterialTheme.typography.labelMedium, color = Color(0xFF17121F), modifier = Modifier.pressScale().clip(CircleShape).background(Color.White).clickable {}.padding(horizontal = 14.dp, vertical = 8.dp))
        }
        Spacer(24.dp)
        Overline("Account"); Spacer(8.dp)
        MenuGroup(listOf(
            MenuItem(Icons.Outlined.LocationOn, "Saved addresses", "Home, Work + 1") { nav.go(Routes.Location) },
            MenuItem(Icons.Outlined.AccountBalanceWallet, "Payments & refunds", "UPI · 2 cards") { nav.go(Routes.Payment) },
            MenuItem(Icons.Outlined.FavoriteBorder, "Favourites", "12 dishes, 5 kitchens") { nav.tab(Routes.Explore) },
            MenuItem(Icons.AutoMirrored.Outlined.ReceiptLong, "Order history", null) { nav.tab(Routes.Orders) },
        ))
        Spacer(20.dp)
        Overline("More"); Spacer(8.dp)
        MenuGroup(listOf(
            MenuItem(Icons.Outlined.Settings, "Settings", "Theme, language, notifications") { nav.go(Routes.Settings) },
            MenuItem(Icons.Outlined.Notifications, "Notifications", "2 unread") { nav.go(Routes.Notifications) },
            MenuItem(Icons.Outlined.HelpOutline, "Help & support", null) {},
            MenuItem(Icons.Outlined.Logout, "Log out", null) { nav.reset(Routes.Login) },
        ))
        Spacer(120.dp)
    }
}

private data class MenuItem(val icon: ImageVector, val title: String, val sub: String?, val onClick: () -> Unit)

@Composable
private fun MenuGroup(items: List<MenuItem>) {
    val c = Flaver.colors
    FCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = 4.dp)) {
        Column {
            items.forEachIndexed { i, m ->
                Row(Modifier.fillMaxWidth().riseIn(i).clickable(onClick = m.onClick).padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconTile(m.icon, tint = c.text, bg = c.surfaceAlt, size = 38.dp); Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) { Text(m.title, style = MaterialTheme.typography.titleSmall, color = c.text); if (m.sub != null) Text(m.sub, style = MaterialTheme.typography.bodySmall, color = c.textSecondary) }
                    Icon(Icons.Rounded.ChevronRight, null, tint = c.textMuted)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Settings

@Composable
fun SettingsScreen() {
    val nav = LocalNav.current
    val app = LocalApp.current
    val c = Flaver.colors
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to c.headerTint, 0.25f to c.bg))) {
        TopBar("Settings", onBack = { nav.back() })
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Overline("Appearance"); Spacer(8.dp)
            FCard(Modifier.fillMaxWidth()) {
                Column {
                    Text("Theme", style = MaterialTheme.typography.titleSmall, color = c.text); Spacer(8.dp)
                    Segmented(ThemeMode.entries.map { it.name }, ThemeMode.entries.indexOf(app.themeMode)) { app.themeMode = ThemeMode.entries[it] }
                    Spacer(16.dp)
                    Text("Language", style = MaterialTheme.typography.titleSmall, color = c.text); Spacer(8.dp)
                    Segmented(listOf("English", "தமிழ்"), if (app.language == "English") 0 else 1) { app.language = if (it == 0) "English" else "Tamil" }
                }
            }
            Spacer(20.dp)
            Overline("Food preferences"); Spacer(8.dp)
            FCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = 4.dp)) {
                Column {
                    SettingRow(Icons.Outlined.Spa, "Diet", "Veg & non-veg") { Icon(Icons.Rounded.ChevronRight, null, tint = c.textMuted) }
                    SettingRow(Icons.Rounded.LocalFireDepartment, "Spice level", "Medium-hot · used by Ask AI") { Icon(Icons.Rounded.ChevronRight, null, tint = c.textMuted) }
                }
            }
            Spacer(20.dp)
            Overline("Experience"); Spacer(8.dp)
            FCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = 4.dp)) {
                Column {
                    SettingRow(Icons.Outlined.Mic, "Tamil voice ordering", "Talk to Ask AI in Tamil") { FSwitch(app.tamilVoice) { app.tamilVoice = it } }
                    SettingRow(Icons.Outlined.Vibration, "Haptics", "Feedback on add to cart") { FSwitch(app.haptics) { app.haptics = it } }
                    SettingRow(Icons.Rounded.AllInclusive, "Reduce motion", "Simpler transitions, no 3D") { FSwitch(app.reduceMotion) { app.reduceMotion = it } }
                }
            }
            Spacer(20.dp)
            Overline("Notifications"); Spacer(8.dp)
            FCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = 4.dp)) {
                Column {
                    SettingRow(Icons.AutoMirrored.Outlined.ReceiptLong, "Order updates", "Status, rider and pickup alerts") { FSwitch(app.orderUpdates) { app.orderUpdates = it } }
                    var offers by remember { mutableStateOf(false) }
                    SettingRow(Icons.Outlined.LocalOffer, "Offers & deals", "At most one a day") { FSwitch(offers) { offers = it } }
                }
            }
            Spacer(24.dp)
            Text("Flaver 1.0 · prototype build", style = MaterialTheme.typography.bodySmall, color = c.textMuted, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(32.dp)
        }
    }
}

@Composable
private fun SettingRow(icon: ImageVector, title: String, sub: String, trailing: @Composable () -> Unit) {
    val c = Flaver.colors
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        IconTile(icon, tint = c.text, bg = c.surfaceAlt, size = 38.dp); Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) { Text(title, style = MaterialTheme.typography.titleSmall, color = c.text); Text(sub, style = MaterialTheme.typography.bodySmall, color = c.textSecondary) }
        trailing()
    }
}

@Composable
private fun Segmented(options: List<String>, selected: Int, onPick: (Int) -> Unit) {
    val c = Flaver.colors
    BoxWithConstraints(Modifier.fillMaxWidth().height(44.dp).clip(R12).background(c.surfaceAlt).padding(4.dp)) {
        val w = maxWidth / options.size
        val x by animateDpAsState(w * selected, spring(dampingRatio = 0.7f, stiffness = 400f), label = "seg")
        Box(Modifier.offset(x = x).width(w).fillMaxHeight().shadow(3.dp, R12).clip(R12).background(c.surface))
        Row(Modifier.fillMaxSize()) {
            options.forEachIndexed { i, o ->
                Box(Modifier.weight(1f).fillMaxHeight().noRippleClick { onPick(i) }, contentAlignment = Alignment.Center) {
                    Text(o, style = MaterialTheme.typography.labelMedium, color = if (i == selected) c.text else c.textSecondary, fontWeight = if (i == selected) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}
