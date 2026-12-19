package com.stodinzzz.openmaps.ui.map

import androidx.compose.ui.graphics.Color

/**
 * Icônes de catégories façon Google Maps (pictogramme + couleur), dessinées nous-mêmes
 * (emoji système + cercle coloré), sans aucun asset Google.
 * Clé = identifiant d'icône utilisé pour le nom d'image de style ("cat_<key>").
 */
data class CategoryIcon(val key: String, val emoji: String, val color: Color)

/** Un marker carte : position + clé d'icône de style ("pin" ou "cat_<key>"). */
data class MapMarker(val lat: Double, val lon: Double, val iconKey: String)

private val RESTAURANT = CategoryIcon("food", "🍽️", Color(0xFFD23F31))
private val CAFE = CategoryIcon("coffee", "☕", Color(0xFF795548))
private val BAR = CategoryIcon("bar", "🍺", Color(0xFF8D6E63))
private val FASTFOOD = CategoryIcon("fastfood", "🍔", Color(0xFFE8710A))
private val BAKERY = CategoryIcon("bakery", "🥐", Color(0xFFF29900))
private val GROCERY = CategoryIcon("grocery", "🛒", Color(0xFF188038))
private val PHARMACY = CategoryIcon("pharmacy", "💊", Color(0xFF12A5AF))
private val HOSPITAL = CategoryIcon("hospital", "🏥", Color(0xFFD23F31))
private val DOCTOR = CategoryIcon("doctor", "🩺", Color(0xFF1A73E8))
private val GAS = CategoryIcon("gas", "⛽", Color(0xFF5F6368))
private val HOTEL = CategoryIcon("hotel", "🏨", Color(0xFF1A73E8))
private val PARKING = CategoryIcon("parking", "🅿️", Color(0xFF1A73E8))
private val GYM = CategoryIcon("gym", "🏋️", Color(0xFF7B1FA2))
private val CINEMA = CategoryIcon("cinema", "🎬", Color(0xFF7B1FA2))
private val MUSEUM = CategoryIcon("museum", "🏛️", Color(0xFF8D6E63))
private val PARK = CategoryIcon("park", "🌳", Color(0xFF188038))
private val CHURCH = CategoryIcon("worship", "⛪", Color(0xFF8D6E63))
private val SCHOOL = CategoryIcon("school", "🎓", Color(0xFF1A73E8))
private val BANK = CategoryIcon("bank", "🏦", Color(0xFF5F6368))
private val TRAIN = CategoryIcon("transit", "🚉", Color(0xFF1A73E8))
private val BEAUTY = CategoryIcon("beauty", "💇", Color(0xFFE91E63))
private val SHOP = CategoryIcon("shop", "🛍️", Color(0xFFE8710A))
private val DEFAULT = CategoryIcon("poi", "📍", Color(0xFF1A73E8))

/** Mappe un POI OSM (osm_key/osm_value, sinon category texte) vers une icône. */
fun iconFor(osmKey: String, osmValue: String, category: String): CategoryIcon {
    val k = osmKey.lowercase()
    val v = osmValue.lowercase()
    val c = category.lowercase()
    return when {
        k == "amenity" -> when (v) {
            "restaurant" -> RESTAURANT
            "fast_food" -> FASTFOOD
            "cafe" -> CAFE
            "bar", "pub" -> BAR
            "pharmacy" -> PHARMACY
            "hospital" -> HOSPITAL
            "clinic", "doctors" -> DOCTOR
            "fuel" -> GAS
            "parking" -> PARKING
            "cinema" -> CINEMA
            "theatre" -> CINEMA
            "place_of_worship" -> CHURCH
            "school", "university" -> SCHOOL
            "bank", "atm" -> BANK
            "train_station", "bus_station" -> TRAIN
            "gym", "fitness_centre" -> GYM
            "beauty_salon", "barber" -> BEAUTY
            "bakery" -> BAKERY
            else -> when {
                v.contains("restaur") || v.contains("food") -> RESTAURANT
                v.contains("cafe") || v.contains("coffee") -> CAFE
                v.contains("bar") || v.contains("pub") -> BAR
                v.contains("pharm") -> PHARMACY
                v.contains("hospital") || v.contains("clinic") || v.contains("doctor") -> HOSPITAL
                v.contains("fuel") || v.contains("gas") -> GAS
                v.contains("hotel") || v.contains("hostel") || v.contains("motel") -> HOTEL
                v.contains("parking") -> PARKING
                v.contains("gym") || v.contains("fitness") || v.contains("sport") -> GYM
                v.contains("cinema") || v.contains("theatre") -> CINEMA
                v.contains("museum") || v.contains("gallery") || v.contains("attraction") -> MUSEUM
                v.contains("park") || v.contains("playground") -> PARK
                v.contains("church") || v.contains("worship") || v.contains("cathedral") -> CHURCH
                v.contains("school") || v.contains("university") -> SCHOOL
                v.contains("bank") || v.contains("atm") -> BANK
                v.contains("station") || v.contains("transit") -> TRAIN
                v.contains("salon") || v.contains("barber") || v.contains("beauty") -> BEAUTY
                v.contains("bakery") -> BAKERY
                else -> DEFAULT
            }
        }
        k == "shop" -> when {
            v.contains("supermarket") || v.contains("convenience") || v.contains("grocery") -> GROCERY
            v.contains("bakery") -> BAKERY
            v.contains("pharmacy") -> PHARMACY
            v.contains("clothes") || v.contains("mall") || v.contains("department") -> SHOP
            v.contains("electronics") || v.contains("computer") -> SHOP
            v.contains("hardware") || v.contains("doityourself") -> SHOP
            v.contains("books") -> SHOP
            else -> GROCERY
        }
        k == "tourism" -> when (v) {
            "hotel", "hostel", "motel", "guest_house" -> HOTEL
            "museum", "gallery" -> MUSEUM
            "attraction" -> MUSEUM
            "viewpoint" -> PARK
            else -> DEFAULT
        }
        k == "leisure" -> when (v) {
            "park", "playground", "garden" -> PARK
            "fitness_centre", "gym", "sports_centre" -> GYM
            else -> DEFAULT
        }
        k == "historic" || k == "office" -> MUSEUM
        else -> when {
            c.contains("restaur") || c.contains("food") -> RESTAURANT
            c.contains("café") || c.contains("cafe") || c.contains("coffee") -> CAFE
            c.contains("bar") -> BAR
            c.contains("boulanger") || c.contains("bakery") -> BAKERY
            c.contains("supermarché") || c.contains("supermarket") || c.contains("épicerie") || c.contains("course") || c.contains("grocery") -> GROCERY
            c.contains("pharma") -> PHARMACY
            c.contains("hôpital") || c.contains("hopital") || c.contains("hospital") -> HOSPITAL
            c.contains("essence") || c.contains("fuel") -> GAS
            c.contains("hôtel") || c.contains("hotel") -> HOTEL
            c.contains("salle") && c.contains("sport") -> GYM
            c.contains("cinéma") -> CINEMA
            c.contains("parc") || c.contains("park") -> PARK
            else -> DEFAULT
        }
    }
}

private val BY_KEY = listOf(
    RESTAURANT, CAFE, BAR, FASTFOOD, BAKERY, GROCERY, PHARMACY, HOSPITAL, DOCTOR, GAS,
    HOTEL, PARKING, GYM, CINEMA, MUSEUM, PARK, CHURCH, SCHOOL, BANK, TRAIN, BEAUTY, SHOP, DEFAULT
).associateBy { it.key }

fun iconByKey(key: String): CategoryIcon = BY_KEY[key] ?: DEFAULT
