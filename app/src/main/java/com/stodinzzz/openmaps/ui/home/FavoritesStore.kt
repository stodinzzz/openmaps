package com.stodinzzz.openmaps.ui.home

import android.content.Context
import com.stodinzzz.openmaps.core.search.SearchResult
import org.json.JSONArray
import org.json.JSONObject

/** Favoris enregistrés localement (SharedPreferences, JSON). */
class FavoritesStore(context: Context) {
    private val prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)

    fun all(): List<SearchResult> {
        val raw = prefs.getString("places", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                SearchResult(
                    id = o.optString("id"),
                    name = o.optString("name"),
                    street = o.optString("street"),
                    city = o.optString("city"),
                    country = o.optString("country"),
                    latitude = o.optDouble("lat", 0.0).takeIf { it.isFinite() } ?: 0.0,
                    longitude = o.optDouble("lon", 0.0).takeIf { it.isFinite() } ?: 0.0,
                    website = o.optString("website"),
                    phone = o.optString("phone"),
                    category = o.optString("category")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun isFavorite(id: String): Boolean = all().any { it.id == id }

    /** Ajoute si absent, retire si présent. Retourne true si maintenant favori. */
    fun toggle(p: SearchResult): Boolean {
        val list = all().toMutableList()
        val existing = list.indexOfFirst { it.id == p.id }
        val nowFav = if (existing >= 0) {
            list.removeAt(existing)
            false
        } else {
            list.add(0, p)
            true
        }
        val arr = JSONArray()
        list.forEach { r ->
            arr.put(
                JSONObject().apply {
                    put("id", r.id); put("name", r.name); put("street", r.street)
                    put("city", r.city); put("country", r.country)
                    put("lat", r.latitude); put("lon", r.longitude)
                    put("website", r.website); put("phone", r.phone); put("category", r.category)
                }
            )
        }
        prefs.edit().putString("places", arr.toString()).apply()
        return nowFav
    }
}
