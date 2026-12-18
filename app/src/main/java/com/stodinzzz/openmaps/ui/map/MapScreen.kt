package com.stodinzzz.openmaps.ui.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.stodinzzz.openmaps.core.routing.Route
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource

private fun routeToGeoJson(route: Route): String {
    val coords = route.geometry.joinToString(",") { "[${it.longitude},${it.latitude}]" }
    return """{"type":"FeatureCollection","features":[{"type":"Feature","properties":{},"geometry":{"type":"LineString","coordinates":[$coords]}}]}"""
}

@Composable
fun MapScreen(
    mapState: MapState,
    route: Route? = null,
    modifier: Modifier = Modifier
) {
    MaplibreMap(
        modifier = modifier.fillMaxSize(),
        state = mapState
    ) {
        if (route != null && route.geometry.isNotEmpty()) {
            val geoJson = remember(route) { routeToGeoJson(route) }
            val source = rememberGeoJsonSource(GeoJsonData.JsonString(geoJson))
            LineLayer(
                id = "route-line",
                source = source,
                color = const(Color(0xFF0B57D0)),
                width = const(7.dp)
            )
        }
    }
}
