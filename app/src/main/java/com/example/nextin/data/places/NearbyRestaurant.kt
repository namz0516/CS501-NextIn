package com.example.nextin.data.places

data class NearbyRestaurant(
    val id: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val primaryType: String? = null,
    val photoMetadata: com.google.android.libraries.places.api.model.PhotoMetadata? = null,
    val placeTypes: List<String> = emptyList()
)

// Shared allowlist for discovery and demo queue registration.
internal val supportedNearbyTypes = listOf(
    "restaurant", "fast_food_restaurant", "cafe", "coffee_shop", "bakery",
    "tea_house", "juice_shop", "dessert_shop", "ice_cream_shop", "donut_shop",
    "sandwich_shop", "diner", "beauty_salon", "hair_salon", "hair_care",
    "nail_salon", "barber_shop", "spa", "massage"
)

private fun classifyQueueType(type: String): com.example.nextin.data.model.BusinessType? {
    return when {
        type in setOf("bakery", "cafe", "coffee_shop", "tea_house", "bubble_tea_store", "juice_shop", "dessert_shop", "ice_cream_shop", "donut_shop", "confectionery", "chocolate_shop", "dessert_restaurant") -> com.example.nextin.data.model.BusinessType.CAFE
        type == "restaurant" || type.endsWith("_restaurant") || type in setOf("meal_takeaway", "diner", "sandwich_shop") -> com.example.nextin.data.model.BusinessType.RESTAURANT
        type in setOf("beauty_salon", "hair_salon", "hair_care", "nail_salon", "barber_shop", "spa", "massage", "massage_spa", "beautician") -> com.example.nextin.data.model.BusinessType.SALON_AND_BEAUTY
        else -> null
    }
}

fun NearbyRestaurant.demoQueueType(): com.example.nextin.data.model.BusinessType? {
    val primary = primaryType?.lowercase(java.util.Locale.ROOT)
    // A clearly unrelated primary category must not become a demo business.
    if (primary in setOf("park", "national_park", "movie_theater", "performing_arts_theater", "tourist_attraction", "museum", "shopping_mall", "school", "university", "hotel", "hospital", "airport")) return null
    return primary?.let(::classifyQueueType)
        ?: placeTypes.firstNotNullOfOrNull { classifyQueueType(it.lowercase(java.util.Locale.ROOT)) }
}
