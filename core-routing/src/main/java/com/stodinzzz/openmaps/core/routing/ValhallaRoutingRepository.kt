package com.stodinzzz.openmaps.core.routing

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ValhallaRoutingRepository(
    private val baseUrl: String = "https://valhalla.example.com"
) : RoutingRepository {

    override suspend fun routeMulti(locations: List<LatLng>, mode: TravelMode): Route =
        withContext(Dispatchers.IO) {
            if (locations.size < 2) throw IllegalArgumentException("2 points minimum")
            val payload = JSONObject().apply {
                put(
                    "locations",
                    JSONArray().apply {
                        locations.forEach {
                            put(JSONObject().put("lat", it.latitude).put("lon", it.longitude))
                        }
                    }
                )
                put("costing", mode.valhallaCosting)
                put(
                    "directions_options",
                    JSONObject().put("units", "kilometers").put("language", "fr-FR")
                )
            }
            val connection = (URL("$baseUrl/route").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 20_000
                readTimeout = 20_000
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
            }
            connection.outputStream.use { it.write(payload.toString().toByteArray()) }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val trip = JSONObject(body).getJSONObject("trip")
            val legs = trip.getJSONArray("legs")
            val allGeometry = mutableListOf<LatLng>()
            val allSteps = mutableListOf<RouteStep>()
            var totalLen = 0.0
            var totalTime = 0.0
            for (i in 0 until legs.length()) {
                val leg = legs.getJSONObject(i)
                val summary = leg.getJSONObject("summary")
                totalLen += summary.optDouble("length", 0.0) * 1000.0
                totalTime += summary.optDouble("time", 0.0)
                allGeometry.addAll(decodePolyline(leg.getString("shape")))
                val maneuvers = leg.getJSONArray("maneuvers")
                for (j in 0 until maneuvers.length()) {
                    val m = maneuvers.getJSONObject(j)
                    allSteps.add(
                        RouteStep(
                            instruction = m.optString("instruction", ""),
                            distanceMeters = m.optDouble("length", 0.0) * 1000.0,
                            durationSeconds = m.optDouble("time", 0.0)
                        )
                    )
                }
            }
            Route(distanceMeters = totalLen, durationSeconds = totalTime, geometry = allGeometry, steps = allSteps)
        }

    override suspend fun route(from: LatLng, to: LatLng, mode: TravelMode): Route =
        withContext(Dispatchers.IO) {
            val payload = JSONObject().apply {
                put(
                    "locations",
                    JSONArray().apply {
                        put(JSONObject().put("lat", from.latitude).put("lon", from.longitude))
                        put(JSONObject().put("lat", to.latitude).put("lon", to.longitude))
                    }
                )
                put("costing", mode.valhallaCosting)
                put(
                    "directions_options",
                    JSONObject().put("units", "kilometers").put("language", "fr-FR")
                )
            }
            val connection = (URL("$baseUrl/route").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15_000
                readTimeout = 15_000
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
            }
            connection.outputStream.use { it.write(payload.toString().toByteArray()) }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val trip = JSONObject(body).getJSONObject("trip")
            val legs = trip.getJSONArray("legs")
            val leg = legs.getJSONObject(0)
            val summary = leg.getJSONObject("summary")
            val geometry = decodePolyline(leg.getString("shape"))
            val steps = buildList {
                val maneuvers = leg.getJSONArray("maneuvers")
                for (i in 0 until maneuvers.length()) {
                    val m = maneuvers.getJSONObject(i)
                    add(
                        RouteStep(
                            instruction = m.optString("instruction", ""),
                            distanceMeters = m.optDouble("length", 0.0) * 1000.0,
                            durationSeconds = m.optDouble("time", 0.0)
                        )
                    )
                }
            }
            Route(
                distanceMeters = summary.optDouble("length", 0.0) * 1000.0,
                durationSeconds = summary.optDouble("time", 0.0),
                geometry = geometry,
                steps = steps
            )
        }

    private fun decodePolyline(encoded: String): List<LatLng> {
        val points = mutableListOf<LatLng>()
        var index = 0
        var lat = 0
        var lng = 0
        while (index < encoded.length) {
            var result = 0
            var shift = 0
            var b: Int
            do {
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20)
            lat += if (result and 1 != 0) (result shr 1).inv() else result shr 1

            result = 0
            shift = 0
            do {
                b = encoded[index++].code - 63
                result = result or ((b and 0x1f) shl shift)
                shift += 5
            } while (b >= 0x20)
            lng += if (result and 1 != 0) (result shr 1).inv() else result shr 1

            points.add(LatLng(lat / 1e6, lng / 1e6))
        }
        return points
    }
}
