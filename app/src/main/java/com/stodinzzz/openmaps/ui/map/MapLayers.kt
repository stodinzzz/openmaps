package com.stodinzzz.openmaps.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.stodinzzz.openmaps.core.routing.Route
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.image
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource

private fun valid(p: com.stodinzzz.openmaps.core.routing.LatLng) =
    p.latitude.isFinite() && p.longitude.isFinite() && p.latitude in -90.0..90.0 && p.longitude in -180.0..180.0

private fun routeToGeoJson(route: Route?): String {
    if (route == null || route.geometry.isEmpty()) return """{"type":"FeatureCollection","features":[]}"""
    val coords = route.geometry.filter { valid(it) }.joinToString(",") { "[${it.longitude},${it.latitude}]" }
    return """{"type":"FeatureCollection","features":[{"type":"Feature","properties":{},"geometry":{"type":"LineString","coordinates":[$coords]}}]}"""
}

private fun pointsToGeoJson(points: List<Pair<Double, Double>>): String {
    if (points.isEmpty()) return """{"type":"FeatureCollection","features":[]}"""
    val feats = points.joinToString(",") { (lat, lon) ->
        """{"type":"Feature","properties":{},"geometry":{"type":"Point","coordinates":[$lon,$lat]}}"""
    }
    return """{"type":"FeatureCollection","features":[$feats]}"""
}

/**
 * Couches custom (itinéraire + markers + ma position) — à appeler dans le styleContent de
 * rememberMapState, PAS dans le content lambda de MaplibreMap (crash sinon).
 */
@Composable
fun MapOverlays(
    route: Route?,
    markers: List<MapMarker>,
    myLocation: Pair<Double, Double>? = null
) {
    val routeGeoJson = remember(route) { routeToGeoJson(route) }
    val routeSource = rememberGeoJsonSource(GeoJsonData.JsonString(routeGeoJson))
    val hasRoute = route != null && route.geometry.isNotEmpty()
    // Casing blanc sous la ligne (style Google Maps)
    LineLayer(
        id = "route-casing",
        source = routeSource,
        color = const(Color.White),
        width = const(11.dp),
        visible = hasRoute
    )
    LineLayer(
        id = "route-line",
        source = routeSource,
        color = const(androidx.compose.material3.MaterialTheme.colorScheme.primary),
        width = const(7.dp),
        visible = hasRoute
    )

    // Markers groupés par icône de catégorie : une source + un SymbolLayer par groupe
    val groups = remember(markers) { markers.groupBy { it.iconKey } }
    groups.forEach { (iconKey, list) ->
        val geoJson = remember(iconKey, list) { pointsToGeoJson(list.map { it.lat to it.lon }) }
        val source = rememberGeoJsonSource(GeoJsonData.JsonString(geoJson))
        SymbolLayer(
            id = "markers-$iconKey",
            source = source,
            iconImage = image(if (iconKey == "pin") "pin" else "cat_$iconKey"),
            iconSize = const(if (iconKey == "pin") 1.6f else 0.9f),
            visible = list.isNotEmpty()
        )
    }

    // Point bleu "ma position"
    if (myLocation != null) {
        val (lat, lon) = myLocation
        val locJson = """{"type":"FeatureCollection","features":[{"type":"Feature","properties":{},"geometry":{"type":"Point","coordinates":[$lon,$lat]}}]}"""
        val locSource = rememberGeoJsonSource(GeoJsonData.JsonString(locJson))
        CircleLayer(
            id = "my-location-halo",
            source = locSource,
            radius = const(14.dp),
            color = const(androidx.compose.material3.MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            visible = true
        )
        CircleLayer(
            id = "my-location-dot",
            source = locSource,
            radius = const(7.dp),
            color = const(androidx.compose.material3.MaterialTheme.colorScheme.primary),
            strokeColor = const(Color.White),
            strokeWidth = const(2.5.dp),
            visible = true
        )
    }
}
