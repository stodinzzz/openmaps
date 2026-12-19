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
                category = categoryOf(props),
                osmType = props.optString("osm_type", ""),
                osmId = props.optString("osm_id", ""),
                postcode = props.optString("postcode", ""),
                osmKey = props.optString("osm_key", ""),
                osmValue = props.optString("osm_value", "")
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
                        category = categoryOf(props),
                        osmType = props.optString("osm_type", ""),
                        osmId = props.optString("osm_id", ""),
                        postcode = props.optString("postcode", ""),
                        osmKey = props.optString("osm_key", ""),
                        osmValue = props.optString("osm_value", "")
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
            val obj = arr.getJSONObject(0)
            val tags = obj.optJSONObject("extratags") ?: JSONObject()
            val wikidata = tags.optString("wikidata", "")
            val wikipedia = tags.optString("wikipedia", "")
            val imageTag = tags.optString("image", tags.optString("wikimedia_commons", ""))

            // Photos : tag image OSM + claim P18 de Wikidata + pageimage Wikipédia.
            // On exclut toute URL hébergée par Google (photos.app.goo.gl...) : l'app reste "sans Google".
            val photos = mutableListOf<String>()
            if (imageTag.isNotBlank() && !imageTag.contains("google", true) && !imageTag.contains("goo.gl", true)) photos.add(commonsFileUrl(imageTag))
            if (wikidata.isNotBlank()) {
                wikidataP18(wikidata)?.let { if (!it.contains("google", true) && !it.contains("goo.gl", true)) photos.add(it) }
            }
            var wikiExtract = ""
            var wikiUrl = ""
            var description = wikidataDescription(wikidata)
            if (wikipedia.isNotBlank()) {
                val wp = wikipediaExtract(wikipedia)
                if (wp != null) {
                    wikiExtract = wp.first
                    wikiUrl = wp.second
                    if (wp.third.isNotBlank() && !wp.third.contains("google", true) && !wp.third.contains("goo.gl", true)) photos.add(wp.third)
                }
            }
            PlaceDetails(
                openingHours = tags.optString("opening_hours", ""),
                phone = tags.optString("phone", tags.optString("contact:phone", "")),
                website = tags.optString("website", tags.optString("contact:website", "")),
                cuisine = tags.optString("cuisine", ""),
                wheelchair = tags.optString("wheelchair", ""),
                photos = photos.distinct()
                    .filter { !it.contains("goo.gl", true) && !it.contains("google", true) }
                    .sortedByDescending { if (it.contains("wikimedia", true)) 1 else 0 }
                    .also { android.util.Log.d("DETAILS", "photos=$it") },
                description = description,
                wikiExtract = wikiExtract,
                wikiUrl = wikiUrl,
                wikidata = wikidata
            )
        }

    /** Catégorie lisible : osm_value (attraction, restaurant...) si le type est une adresse, sinon le type. */
    private fun categoryOf(props: JSONObject): String {
        val type = props.optString("type", props.optString("category", ""))
        if (type != "house" && type != "address" && type != "yes") return type
        val v = props.optString("osm_value", "")
        if (v.isNotBlank() && v != "yes") return v
        val k = props.optString("osm_key", "")
        return if (k.isNotBlank() && k != "type") k else type
    }

    private fun getJson(urlStr: String, timeoutMs: Int = 8_000): String? = try {
        val c = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Mozilla/5.0 openmaps-android/1.0")
        }
        c.inputStream.bufferedReader().use { it.readText() }
    } catch (e: Exception) {
        null
    }

    /** Transforme un tag image OSM (URL ou "File:xxx.jpg" ou "xxx.jpg") en URL Commons Special:FilePath. */
    private fun commonsFileUrl(image: String): String {
        var f = image.trim()
        // URL de page fichier Wikipédia -> Special:FilePath de Commons
        val wikiFile = Regex("https?://[^/]*wikipedia\\.org/wiki/(?:File|Fichier):(.+)").find(f)
        if (wikiFile != null) f = wikiFile.groupValues[1]
        else if (f.startsWith("http", true) && !f.contains("/wiki/")) return f
        f = f.removePrefix("File:").removePrefix("Image:").removePrefix("Category:")
        if (!f.contains("://")) f = "https://commons.wikimedia.org/wiki/Special:FilePath/" +
            java.net.URLEncoder.encode(f, "UTF-8").replace("+", "%20") + "?width=1000"
        return f
    }

    /** Claim P18 (image) d'une entité Wikidata -> URL Commons. */
    private fun wikidataP18(qid: String): String? {
        val body = getJson(
            "https://www.wikidata.org/w/api.php?action=wbgetentities&ids=$qid&format=json&props=claims"
        ) ?: return null
        val claims = org.json.JSONObject(body)
            .optJSONObject("entities")?.optJSONObject(qid)?.optJSONObject("claims") ?: return null
        val p18 = claims.optJSONArray("P18") ?: return null
        val file = p18.optJSONObject(0)?.optJSONObject("mainsnak")
            ?.optJSONObject("datavalue")?.optString("value", "") ?: ""
        return if (file.isNotBlank()) commonsFileUrl(file) else null
    }

    private fun wikidataDescription(qid: String): String {
        if (qid.isBlank()) return ""
        val body = getJson(
            "https://www.wikidata.org/w/api.php?action=wbgetentities&ids=$qid&format=json&props=descriptions&languages=fr|en"
        ) ?: return ""
        val d = org.json.JSONObject(body)
            .optJSONObject("entities")?.optJSONObject(qid)?.optJSONObject("descriptions") ?: return ""
        return d.optJSONObject("fr")?.optString("value", "")
            ?: d.optJSONObject("en")?.optString("value", "") ?: ""
    }

    /** Extrait Wikipédia (exintro) + pageimage. Entrée : tag wikipedia "fr:Tour Eiffel". Retourne (extract, url, imageUrl). */
    private fun wikipediaExtract(tag: String): Triple<String, String, String>? {
        val parts = tag.split(":", limit = 2)
        if (parts.size != 2) return null
        val lang = parts[0].trim()
        val title = parts[1].trim()
        val api = "https://$lang.wikipedia.org/w/api.php?action=query&format=json&redirects=1" +
            "&prop=extracts|pageimages&exintro=1&explaintext=1&pithumbsize=1000" +
            "&titles=" + java.net.URLEncoder.encode(title, "UTF-8")
        val body = getJson(api) ?: return null
        val pages = org.json.JSONObject(body).optJSONObject("query")?.optJSONObject("pages") ?: return null
        val page = pages.keys().asSequence().firstOrNull()?.let { pages.optJSONObject(it) } ?: return null
        val extract = page.optString("extract", "")
        val thumb = page.optJSONObject("thumbnail")?.optString("source", "") ?: ""
        val url = "https://$lang.wikipedia.org/wiki/" + java.net.URLEncoder.encode(title, "UTF-8").replace("%3A", ":")
        return Triple(extract, url, thumb)
    }
}
