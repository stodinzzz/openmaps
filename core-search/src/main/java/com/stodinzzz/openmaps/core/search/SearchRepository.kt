package com.stodinzzz.openmaps.core.search

data class SearchResult(
    val id: String,
    val name: String,
    val street: String,
    val city: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val website: String = "",
    val phone: String = "",
    val category: String = "",
    val osmType: String = "",
    val osmId: String = "",
    val postcode: String = "",
    val osmKey: String = "",
    val osmValue: String = ""
)

/** Détails OSM d'un lieu (via Nominatim lookup extratags + Wikidata/Wikipédia/Commons). */
data class PlaceDetails(
    val openingHours: String = "",
    val phone: String = "",
    val website: String = "",
    val cuisine: String = "",
    val wheelchair: String = "",
    val photos: List<String> = emptyList(),
    val description: String = "",
    val wikiExtract: String = "",
    val wikiUrl: String = "",
    val wikidata: String = ""
)

interface SearchRepository {
    suspend fun search(query: String, latitude: Double? = null, longitude: Double? = null): List<SearchResult>

    /** Reverse geocoding : nom du lieu au point donné. */
    suspend fun reverse(latitude: Double, longitude: Double): SearchResult?

    /** Détails (horaires, tel, site...) d'un résultat via son id OSM. */
    suspend fun details(result: SearchResult): PlaceDetails? = null
}
