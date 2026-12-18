package com.stodinzzz.openmaps.ui.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.MaplibreMap

@Composable
fun MapScreen(
    mapState: MapState,
    modifier: Modifier = Modifier
) {
    MaplibreMap(
        modifier = modifier.fillMaxSize(),
        state = mapState
    )
}
