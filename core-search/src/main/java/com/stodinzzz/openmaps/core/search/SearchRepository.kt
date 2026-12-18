package com.stodinzzz.openmaps.core.search

data class SearchResult(
    val id: String,
    val name: String,
    val street: String,
    val city: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
)

interface SearchRepository {
    suspend fun search(query: String, latitude: Double? = null, longitude: Double? = null): List<SearchResult>
}
