package com.stodinzzz.openmaps.core.search

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class PhotonSearchRepository(
    private val baseUrl: String = "https://photon.komoot.io/api/"
) : SearchRepository {

    override suspend fun reverse(latitude: Double, longitude: Double): SearchResult? =
        withContext(Dispatchers.IO) {
            // endpoint reverse à la racine, pas sous /api/
            val reverseBase = baseUrl.removeSuffix("/api/").removeSuffix("/api").removeSuffix("/")
            val url = URL("$reverseBase/reverse?lat=$latitude&lon=$longitude&limit=1")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/json")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val features = JSONObject(body).optJSONArray("features") ?: return@withContext null
            if (features.length() == 0) return@withContext null
            val feature = features.getJSONObject(0)
            val props = feature.optJSONObject("properties") ?: return@withContext null
            val geometry = feature.optJSONObject("geometry") ?: return@withContext null
            val coords = geometry.optJSONArray("coordinates") ?: return@withContext null
            SearchResult(
                id = props.optString("osm_id", "rev"),
                name = props.optString("name", ""),
                street = listOfNotNull(
                    props.optString("housenumber", "").ifBlank { null },
                    props.optString("street", "").ifBlank { null }
                ).joinToString(" "),
                city = props.optString("city", props.optString("town", props.optString("village", ""))),
                country = props.optString("country", ""),
                longitude = coords.optDouble(0, 0.0).takeIf { it.isFinite() } ?: 0.0,
                latitude = coords.optDouble(1, 0.0).takeIf { it.isFinite() } ?: 0.0,
                category = props.optString("type", props.optString("category", "")),
                osmType = props.optString("osm_type", ""),
                osmId = props.optString("osm_id", "")
            )
        }

    override suspend fun search(
        query: String,
        latitude: Double?,
        longitude: Double?
    ): List<SearchResult> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()

        val params = buildString {
            append("q=").append(URLEncoder.encode(query, "UTF-8"))
            append("&limit=8")
            if (latitude != null && longitude != null) {
                append("&lat=").append(latitude).append("&lon=").append(longitude)
            }
        }
        val url = URL("$baseUrl?$params")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/json")
        }
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val features = JSONObject(body).optJSONArray("features") ?: return@withContext emptyList()

        buildList {
            for (i in 0 until features.length()) {
                val feature = features.getJSONObject(i)
                val props = feature.optJSONObject("properties") ?: continue
                val geometry = feature.optJSONObject("geometry") ?: continue
                val coords = geometry.optJSONArray("coordinates") ?: continue
                add(
                    SearchResult(
                        id = props.optString("osm_id", "$i"),
                        name = props.optString("name", ""),
                        street = listOfNotNull(
                            props.optString("housenumber", "").ifBlank { null },
                            props.optString("street", "").ifBlank { null }
                        ).joinToString(" "),
                        city = props.optString("city", props.optString("town", "")),
                        country = props.optString("country", ""),
                        longitude = coords.optDouble(0, 0.0).takeIf { it.isFinite() } ?: 0.0,
                        latitude = coords.optDouble(1, 0.0).takeIf { it.isFinite() } ?: 0.0,
                        website = props.optString("website", props.optString("url", "")),
                        phone = props.optString("phone", ""),
                        category = props.optString("type", props.optString("category", "")),
                        osmType = props.optString("osm_type", ""),
                        osmId = props.optString("osm_id", "")
                    )
                )
            }
        }
    }

    override suspend fun details(result: SearchResult): PlaceDetails? =
        withContext(Dispatchers.IO) {
            if (result.osmType.isBlank() || result.osmId.isBlank()) return@withContext null
            val osmRef = "${result.osmType.uppercase()}${result.osmId}"
            val url = URL(
                "https://nominatim.openstreetmap.org/lookup?osm_ids=$osmRef&format=json&extratags=1"
            )
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "Mozilla/5.0 openmaps-android/1.0")
            }
            val body = try {
                connection.inputStream.bufferedReader().use { it.readText() }
            } catch (e: Exception) {
                return@withContext null
            }
            val arr = org.json.JSONArray(body)
            if (arr.length() == 0) return@withContext null
            val tags = arr.getJSONObject(0).optJSONObject("extratags") ?: return@withContext null
            PlaceDetails(
                openingHours = tags.optString("opening_hours", ""),
                phone = tags.optString("phone", tags.optString("contact:phone", "")),
                website = tags.optString("website", tags.optString("contact:website", "")),
                cuisine = tags.optString("cuisine", ""),
                wheelchair = tags.optString("wheelchair", "")
            )
        }
}
