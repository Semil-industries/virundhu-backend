package com.semil.flaver

import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.semil.flaver.data.Dish
import com.semil.flaver.data.Sample

enum class ThemeMode { Light, Dark, System }

@Stable
class AppState {
    val cart = mutableStateMapOf<String, Int>()
    var themeMode by mutableStateOf(ThemeMode.Light)
    /** Home feed mode: 0 = Food, 1 = Takeaway, 2 = Cloud kitchen. */
    var homeMode by mutableStateOf(0)
    var reduceMotion by mutableStateOf(false)
    var tamilVoice by mutableStateOf(true)
    var haptics by mutableStateOf(true)
    var orderUpdates by mutableStateOf(true)
    var language by mutableStateOf("English")
    var openDish by mutableStateOf<Dish?>(null)
    var deliveryMode by mutableStateOf(true)
    var pickupSlot by mutableStateOf("7:00 PM")
    var couponApplied by mutableStateOf(true)
    var paymentMethod by mutableStateOf("Google Pay")

    /** true while the latest navigation was a back/pop — drives 3D transition direction. */
    var isPop by mutableStateOf(false)
    /** +1 when switching to a tab on the right, -1 to the left: drives the cube turn. */
    var tabDir by mutableStateOf(1f)

    val cartCount by derivedStateOf { cart.values.sum() }
    val itemTotal by derivedStateOf { cart.entries.sumOf { (id, q) -> Sample.dish(id).price * q } }
    val cartKitchen by derivedStateOf { cart.keys.firstOrNull()?.let { Sample.kitchen(Sample.dish(it).kitchenId) } }
    val discount by derivedStateOf { if (couponApplied && itemTotal >= 349) 125 else 0 }
    val fees by derivedStateOf { if (itemTotal == 0) 0 else if (deliveryMode) 54 else 15 }
    val toPay by derivedStateOf { (itemTotal - discount + fees).coerceAtLeast(0) }

    fun qty(d: Dish) = cart[d.id] ?: 0
    fun add(d: Dish, n: Int = 1) { cart[d.id] = (cart[d.id] ?: 0) + n }
    fun remove(d: Dish) {
        val q = (cart[d.id] ?: 0) - 1
        if (q <= 0) cart.remove(d.id) else cart[d.id] = q
    }

    init {
        // Seed a realistic cart so checkout screens have content in the prototype.
        cart["d2"] = 1; cart["d3"] = 1; cart["d8"] = 2
    }
}

val LocalApp = staticCompositionLocalOf<AppState> { error("AppState not provided") }
