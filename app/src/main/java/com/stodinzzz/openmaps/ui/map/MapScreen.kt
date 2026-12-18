package com.stodinzzz.openmaps.ui.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.stodinzzz.openmaps.core.map.MapStyles
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.base.BaseStyle
import org.maplibre.spatialk.geojson.Position

@Composable
fun MapScreen() {
    MaplibreMap(
        modifier = Modifier.fillMaxSize(),
        baseStyle = BaseStyle.Uri(MapStyles.DARK),
        cameraPosition = CameraPosition(
            target = Position(4.8357, 43.6108),
            zoom = 12.0
        )
    ) {
    }
}
