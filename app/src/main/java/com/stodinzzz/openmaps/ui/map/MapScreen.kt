package com.stodinzzz.openmaps.ui.map

import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.stodinzzz.openmaps.R
import com.stodinzzz.openmaps.core.routing.Route
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.image
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.MissingImageResolver
import org.maplibre.compose.map.ResolvedStyleImage
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource

private fun routeToGeoJson(route: Route): String {
    val coords = route.geometry.joinToString(",") { "[${it.longitude},${it.latitude}]" }
    return """{"type":"FeatureCollection","features":[{"type":"Feature","properties":{},"geometry":{"type":"LineString","coordinates":[$coords]}}]}"""
}

private fun pointsToGeoJson(points: List<Pair<Double, Double>>): String {
    val feats = points.joinToString(",") { (lat, lon) ->
        """{"type":"Feature","properties":{},"geometry":{"type":"Point","coordinates":[$lon,$lat]}}"""
    }
    return """{"type":"FeatureCollection","features":[$feats]}"""
}

@Composable
fun MapScreen(
    mapState: MapState,
    route: Route? = null,
    markers: List<Pair<Double, Double>> = emptyList(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Fournit l'icône pin au style quand il la demande (style pas encore chargé au lancement)
    LaunchedEffect(mapState) {
        mapState.missingImageResolver = MissingImageResolver { request ->
            if (request.id == "pin") {
                val bmp = BitmapFactory.decodeResource(context.resources, R.drawable.ic_pin)
                ResolvedStyleImage.fromBitmap(bmp.asImageBitmap())
            } else {
                ResolvedStyleImage.fromBitmap(ImageBitmap(1, 1))
            }
        }
    }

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
        if (markers.isNotEmpty()) {
            val geoJson = remember(markers) { pointsToGeoJson(markers) }
            val source = rememberGeoJsonSource(GeoJsonData.JsonString(geoJson))
            SymbolLayer(
                id = "markers",
                source = source,
                iconImage = image("pin"),
                iconSize = const(1.4f)
            )
        }
    }
}
