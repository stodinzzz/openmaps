package com.stodinzzz.openmaps.ui.map

import android.graphics.Bitmap
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import com.stodinzzz.openmaps.R
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.interaction.MapInteractions
import org.maplibre.compose.map.MapState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.MissingImageResolver
import org.maplibre.compose.map.ResolvedStyleImage
import androidx.core.content.ContextCompat

@Composable
fun MapScreen(
    mapState: MapState,
    onMapTap: ((latitude: Double, longitude: Double) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Fournit l'icône pin au style quand il la demande (style pas encore chargé au lancement)
    LaunchedEffect(mapState) {
        mapState.missingImageResolver = MissingImageResolver { request ->
            if (request.id == "pin") {
                // vector drawable -> bitmap via Canvas (BitmapFactory ne décode pas les vectors)
                val size = 96
                val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                val d = ContextCompat.getDrawable(context, R.drawable.ic_pin)!!
                d.setBounds(0, 0, size, size)
                d.draw(android.graphics.Canvas(bmp))
                ResolvedStyleImage.fromBitmap(bmp.asImageBitmap())
            } else if (request.id.startsWith("cat_")) {
                // Icône de catégorie : cercle coloré + pictogramme (emoji système, pas d'asset Google)
                val icon = iconByKey(request.id.removePrefix("cat_"))
                val size = 96
                val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(bmp)
                val circle = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = icon.color.hashCode() // placeholder, remplacé ci-dessous
                }
                circle.color = icon.color.value.toLong().toInt()
                canvas.drawCircle(48f, 48f, 46f, circle)
                val tp = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 56f
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                val fm = tp.fontMetrics
                canvas.drawText(icon.emoji, 48f, 48f - (fm.ascent + fm.descent) / 2f, tp)
                ResolvedStyleImage.fromBitmap(bmp.asImageBitmap())
            } else {
                ResolvedStyleImage.fromBitmap(ImageBitmap(1, 1))
            }
        }
    }

    MaplibreMap(
        modifier = modifier.fillMaxSize(),
        state = mapState,
        interactions = if (onMapTap != null) {
            MapInteractions {
                callbacks {
                    click {
                        onEvent { ev ->
                            ev.position?.let { onMapTap(it.latitude, it.longitude) }
                            ClickResult.Consume
                        }
                    }
                }
            }
        } else {
            MapInteractions.Standard
        }
    ) {
        // Les sources/layers custom (route, markers) sont dans le styleContent de
        // rememberMapState (voir HomeScreen) — les déclarer ici crashe.
    }
}
