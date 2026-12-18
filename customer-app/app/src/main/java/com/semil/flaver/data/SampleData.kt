package com.semil.flaver.data

import androidx.annotation.DrawableRes
import com.semil.flaver.R

enum class KitchenType(val label: String) { Restaurant("Restaurants"), CloudKitchen("Cloud Kitchens"), HomeFood("Home Foods") }

data class Dish(
    val id: String,
    val name: String,
    val kitchenId: String,
    val price: Int,
    @DrawableRes val photo: Int,
    val veg: Boolean,
    val description: String,
    val rating: Double = 4.5,
    val ratingCount: String = "1k",
    val bestseller: Boolean = false,
    val spicy: Boolean = false,
    val mood: String = "Comfort",
)

data class Kitchen(
    val id: String,
    val name: String,
    val type: KitchenType,
    val cuisines: String,
    val area: String,
    val distanceKm: Double,
    val rating: Double,
    val ratingCount: String,
    val eta: String,
    val costForTwo: Int,
    @DrawableRes val cover: Int,
    val offer: String,
    val readyInMin: Int,
    val nextSlot: String,
    val cook: String? = null,
    val batchLeft: String? = null,
)

data class Mood(val id: String, val label: String, val tagline: String, @DrawableRes val photo: Int)
data class Cuisine(val label: String, @DrawableRes val photo: Int)

object Sample {
    val kitchens = listOf(
        Kitchen("amma", "Amma's Kitchen", KitchenType.Restaurant, "Chettinad, South Indian", "Adyar", 2.1, 4.8, "1.2k", "30–35 mins", 300, R.drawable.food_chettinad_chicken, "₹125 OFF ABOVE ₹349", 20, "6:40 PM"),
        Kitchen("kongu", "Kongu Spice Kitchen", KitchenType.Restaurant, "Biryani, Kongu, Chettinad", "Alwarpet", 1.8, 4.6, "2.3k", "25–30 mins", 350, R.drawable.place_restaurant, "FREE DELIVERY", 20, "6:30 PM"),
        Kitchen("murugan", "Murugan Tiffin Centre", KitchenType.Restaurant, "Tiffin, Filter coffee", "Adyar", 0.9, 4.7, "5.1k", "15–20 mins", 200, R.drawable.food_dosa, "ITEMS AT ₹99", 10, "6:15 PM"),
        Kitchen("ambur", "Ambur Star Biryani", KitchenType.CloudKitchen, "Biryani, Mughlai", "Besant Nagar", 2.6, 4.5, "3.4k", "30–40 mins", 400, R.drawable.food_biryani, "20% OFF UPTO ₹100", 25, "6:50 PM"),
        Kitchen("kothu", "Kothu Street Co.", KitchenType.CloudKitchen, "Street food, Parotta", "Thiruvanmiyur", 3.1, 4.4, "980", "25–35 mins", 250, R.drawable.food_kothu_parotta, "FLAT ₹60 OFF", 15, "6:35 PM"),
        Kitchen("bowlco", "Chennai Bowl Co.", KitchenType.CloudKitchen, "Rice bowls, Healthy", "Adyar", 1.6, 4.5, "1.1k", "20–25 mins", 220, R.drawable.food_lemon_rice, "BOWLS FROM ₹149", 15, "6:25 PM"),
        Kitchen("parottalab", "Parotta Lab", KitchenType.CloudKitchen, "Parotta, Salna, Kothu", "Velachery", 3.4, 4.3, "760", "30–35 mins", 260, R.drawable.food_kothu_parotta, "BUY 1 GET 1", 20, "6:55 PM"),
        Kitchen("paati", "Paati's Sunday Meals", KitchenType.HomeFood, "Home-style meals", "Kotturpuram", 1.4, 4.9, "640", "35–45 mins", 280, R.drawable.food_meals, "MADE BY KAMALA R.", 30, "7:00 PM", cook = "Kamala R.", batchLeft = "12 plates left"),
        Kitchen("ammasweets", "Amma's Sweets", KitchenType.HomeFood, "Desserts, Payasam", "Mylapore", 2.4, 4.8, "410", "30–40 mins", 180, R.drawable.food_payasam, "FRESH TODAY", 20, "6:45 PM", cook = "Lakshmi V.", batchLeft = "18 cups left"),
    )

    val dishes = listOf(
        Dish("d1", "Chettinad Chicken Curry", "amma", 289, R.drawable.food_chettinad_chicken, false, "Slow roasted with kalpasi, marathi mokku and fresh-ground pepper. Serves 1–2. Best with parotta or ghee rice.", 4.8, "1.2k", bestseller = true, spicy = true, mood = "Spicy"),
        Dish("d2", "Dindigul Chicken Biryani", "kongu", 249, R.drawable.food_biryani, false, "Seeraga samba rice, pepper chicken, served with raita and salna.", 4.7, "3.1k", bestseller = true, spicy = true, mood = "Spicy"),
        Dish("d3", "Egg Kothu Parotta", "kongu", 139, R.drawable.food_kothu_parotta, false, "Shredded parotta tossed with egg, salna and onions on a hot tawa.", 4.5, "2.3k", spicy = true, mood = "Spicy"),
        Dish("d4", "Ghee Roast Dosa", "murugan", 119, R.drawable.food_dosa, true, "Crisp golden dosa roasted in pure ghee, with sambar and three chutneys.", 4.7, "5.1k", bestseller = true, mood = "Comfort"),
        Dish("d5", "Mini Idli (12)", "murugan", 79, R.drawable.food_idli, true, "Twelve soft button idlis dunked in ghee sambar.", 4.6, "2.8k", mood = "Comfort"),
        Dish("d6", "Lemon Rice", "paati", 99, R.drawable.food_lemon_rice, true, "Tangy lemon rice with peanuts, curry leaves and appalam.", 4.6, "410", mood = "Fresh"),
        Dish("d7", "Andhra Meals", "paati", 199, R.drawable.food_meals, true, "Full banana-leaf meal with sambar, rasam, poriyal, kootu, curd and payasam.", 4.9, "640", bestseller = true, spicy = true, mood = "Comfort"),
        Dish("d8", "Paal Payasam", "kongu", 69, R.drawable.food_payasam, true, "Slow-cooked rice and milk kheer with cardamom, cashew and saffron.", 4.8, "410", mood = "Sweet"),
        Dish("d9", "Rose Milk", "kongu", 59, R.drawable.food_rose_milk, true, "Chilled rose milk with sabja seeds.", 4.5, "900", mood = "Fresh"),
        Dish("d10", "Pepper Chicken Biryani", "ambur", 249, R.drawable.food_biryani, false, "Ambur-style short-grain biryani with black pepper chicken.", 4.5, "3.4k", spicy = true, mood = "Spicy"),
    )

    val moods = listOf(
        Mood("spicy", "Spicy", "Chettinad, Andhra and pepper-forward dishes", R.drawable.food_chettinad_chicken),
        Mood("comfort", "Comfort", "Warm, familiar, made for slow evenings", R.drawable.food_idli),
        Mood("fresh", "Fresh", "Light, tangy and bright", R.drawable.food_lemon_rice),
        Mood("sweet", "Sweet", "Payasam, halwa and everything after dinner", R.drawable.food_payasam),
    )

    val cuisines = listOf(
        Cuisine("Tiffin", R.drawable.food_dosa), Cuisine("Chettinad", R.drawable.food_chettinad_chicken),
        Cuisine("Biryani", R.drawable.food_biryani), Cuisine("Street food", R.drawable.food_kothu_parotta),
        Cuisine("Meals", R.drawable.food_meals), Cuisine("Desserts", R.drawable.food_payasam),
        Cuisine("Juices", R.drawable.food_rose_milk), Cuisine("Healthy", R.drawable.food_lemon_rice),
    )

    fun kitchen(id: String) = kitchens.first { it.id == id }
    fun dish(id: String) = dishes.first { it.id == id }
    fun dishesOf(kitchenId: String) = dishes.filter { it.kitchenId == kitchenId }.ifEmpty { dishes.take(5) }
    fun mood(id: String) = moods.firstOrNull { it.id == id } ?: moods.first()
}
