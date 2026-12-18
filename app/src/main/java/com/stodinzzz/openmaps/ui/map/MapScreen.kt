package com.stodinzzz.openmaps.ui.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.stodinzzz.openmaps.core.map.MapStyles
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

@Composable
fun MapScreen() {
    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri(MapStyles.DARK),
        initialCameraPosition = CameraPosition(
            center = Position(longitude = 4.8357, latitude = 43.6108),
            zoom = 12.0
        )
    )
    MaplibreMap(
        modifier = Modifier.fillMaxSize(),
        state = mapState
    )
}
