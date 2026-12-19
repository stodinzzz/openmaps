package com.stodinzzz.openmaps.ui.home

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.stodinzzz.openmaps.core.map.MapStyleKind
import androidx.compose.runtime.mutableStateListOf
import com.stodinzzz.openmaps.core.routing.LatLng
import com.stodinzzz.openmaps.core.routing.Route
import com.stodinzzz.openmaps.core.routing.RoutingRepository
import com.stodinzzz.openmaps.core.routing.TravelMode
import com.stodinzzz.openmaps.core.routing.ValhallaRoutingRepository
import com.stodinzzz.openmaps.core.search.PhotonSearchRepository
import com.stodinzzz.openmaps.core.search.BusinessInfo
import com.stodinzzz.openmaps.core.search.GouvEntreprisesRepository
import com.stodinzzz.openmaps.core.search.SearchRepository
import com.stodinzzz.openmaps.core.search.PlaceDetails
import com.stodinzzz.openmaps.core.search.SearchResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.map.MapState
import org.maplibre.spatialk.geojson.Position
import kotlin.time.Duration.Companion.milliseconds

private const val VALHALLA_DEMO = "https://valhalla1.openstreetmap.de"

class HomeViewModel(
    private val search: SearchRepository = PhotonSearchRepository(),
    private val routing: RoutingRepository = ValhallaRoutingRepository(VALHALLA_DEMO),
    private val historyStore: HistoryStore? = null,
    private val favoritesStore: FavoritesStore? = null,
    private val gouv: GouvEntreprisesRepository = GouvEntreprisesRepository()
) {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    val history = mutableStateListOf<String>()
    val favorites = mutableStateListOf<SearchResult>()
    var travelMode by mutableStateOf(TravelMode.AUTO)

    init {
        history.addAll(historyStore?.all() ?: emptyList())
        favorites.addAll(favoritesStore?.all() ?: emptyList())
        scope.launch {
            cityName = try {
                search.reverse(cameraLat, cameraLon)?.city?.ifBlank { "" } ?: ""
            } catch (e: Exception) { "" }
        }
    }

    fun isFavorite(id: String): Boolean = favorites.any { it.id == id }

    fun toggleFavoriteSelected(): Boolean {
        val r = selectedResult ?: return false
        val nowFav = favoritesStore?.toggle(r) ?: false
        favorites.clear(); favorites.addAll(favoritesStore?.all() ?: emptyList())
        return nowFav
    }

    var query by mutableStateOf("")
    var searchActive by mutableStateOf(false)
    var results by mutableStateOf<List<SearchResult>>(emptyList())
    var categoryResults by mutableStateOf<List<SearchResult>>(emptyList())
    var selectedResult by mutableStateOf<SearchResult?>(null)
    var details by mutableStateOf<PlaceDetails?>(null)
    var business by mutableStateOf<BusinessInfo?>(null)
    val waypoints = mutableStateListOf<SearchResult>()
    var addingWaypoint by mutableStateOf(false)
    var style by mutableStateOf(MapStyleKind.LIGHT)
    var route by mutableStateOf<Route?>(null)
    var busy by mutableStateOf(false)
    var statusMessage by mutableStateOf<String?>(null)
    var cityName by mutableStateOf("")

    var cameraLat = 43.6108
    var cameraLon = 4.8357
    var cameraZoom = 12.0
    var lastLocation by mutableStateOf<LatLng?>(null)
    /** Point de départ des itinéraires (position GPS si dispo, sinon centre initial). */
    var startLat = 43.6108
    var startLon = 4.8357

    @Volatile
    var mapState: MapState? = null

    /** Résultats à afficher en markers sur la carte (icône par catégorie). */
    val markers: List<com.stodinzzz.openmaps.ui.map.MapMarker>
        get() = (results + categoryResults).map {
            com.stodinzzz.openmaps.ui.map.MapMarker(
                it.latitude, it.longitude,
                com.stodinzzz.openmaps.ui.map.iconFor(it.osmKey, it.osmValue, it.category).key
            )
        }
    /** Marker du lieu sélectionné (grosse pin). */
    val selectedMarker: com.stodinzzz.openmaps.ui.map.MapMarker?
        get() = selectedResult?.let {
            com.stodinzzz.openmaps.ui.map.MapMarker(it.latitude, it.longitude, "pin")
        }

    fun onCameraMoved(lat: Double, lon: Double, zoom: Double) {
        cameraLat = lat; cameraLon = lon; cameraZoom = zoom
    }

    fun searchNow(recordHistory: Boolean = false) {
        val q = query.trim()
        if (q.isBlank()) return
        if (recordHistory) {
            historyStore?.add(q)
            history.clear(); history.addAll(historyStore?.all() ?: listOf(q))
        }
        scope.launch {
            busy = true
            results = try {
                search.search(q, cameraLat, cameraLon)
            } catch (e: Exception) {
                statusMessage = "Recherche indisponible : ${e.message}"
                emptyList()
            }
            busy = false
        }
    }

    /** Remet le nord en haut (bearing = 0) en gardant centre/zoom/pitch. */
    fun resetBearing() {
        val s = mapState ?: return
        val c = s.cameraPosition
        scope.launch {
            try {
                s.animateCamera(
                    CameraPosition(
                        center = c.center,
                        zoom = c.zoom,
                        bearing = 0.0,
                        pitch = c.pitch
                    ).toCameraUpdate()
                )
            } catch (_: Exception) { }
        }
    }

    fun clearSelection() {
        selectedResult = null
        details = null
        business = null
        route = null
        waypoints.clear()
        addingWaypoint = false
        results = emptyList()
        categoryResults = emptyList()
    }

    fun removeHistory(q: String) {
        historyStore?.remove(q)
        history.clear(); history.addAll(historyStore?.all() ?: emptyList())
    }

    fun selectResult(r: SearchResult) {
        if (addingWaypoint) {
            addingWaypoint = false
            waypoints.add(r)
            results = emptyList()
            searchActive = false
            routeToSelected()
            return
        }
        selectedResult = r
        details = null
        results = emptyList()
        searchActive = false
        query = r.name
        moveCamera(r.latitude, r.longitude, 15.0)
        scope.launch {
            details = try { search.details(r) } catch (e: Exception) { null }
        }
        // Fiche officielle Sirene (commerces français) — API publique api.gouv.fr, sans clé
        if (r.country.contains("france", ignoreCase = true)) {
            scope.launch {
                business = try {
                    gouv.find(r.name.ifBlank { r.city }, r.postcode.ifBlank { null }, r.latitude, r.longitude)
                } catch (e: Exception) { null }
            }
        } else {
            business = null
        }
    }

    fun searchCategory(label: String) {
        val q = when (label) {
            "Restaurants" -> "restaurants"
            "Cafés" -> "coffee shop"
            "Bars" -> "bar"
            "Essence" -> "fuel station"
            "Hôtels" -> "hotel"
            "Courses" -> "supermarket"
            "Pharmacie" -> "pharmacy"
            "Attractions" -> "tourist attraction"
            else -> label
        }
        scope.launch {
            busy = true
            categoryResults = try {
                search.search(q, cameraLat, cameraLon)
            } catch (e: Exception) {
                statusMessage = "Recherche indisponible : ${e.message}"
                emptyList()
            }
            busy = false
        }
    }

    /** Tap sur la carte → reverse geocode Photon → fiche lieu. */
    fun onMapTap(lat: Double, lon: Double) {
        scope.launch {
            busy = true
            val r = try {
                search.reverse(lat, lon)
            } catch (e: Exception) {
                null
            }
            busy = false
            if (r != null && (r.name.isNotBlank() || r.street.isNotBlank() || r.city.isNotBlank())) {
                selectedResult = r
                query = r.name.ifBlank { r.city }
                moveCamera(lat, lon, 16.0)
            } else {
                statusMessage = "Aucun lieu trouvé ici"
            }
        }
    }

    fun moveCamera(lat: Double, lon: Double, zoom: Double) {
        if (!lat.isFinite() || !lon.isFinite() || lat < -90 || lat > 90 || lon < -180 || lon > 180) return
        cameraLat = lat; cameraLon = lon; cameraZoom = zoom
        val state = mapState ?: return
        scope.launch {
            try {
                state.animateCamera(
                    CameraPosition(
                        center = Position(longitude = lon, latitude = lat),
                        zoom = zoom
                    ).toCameraUpdate()
                )
            } catch (_: Exception) { }
        }
    }

    fun locate(context: Context) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            statusMessage = "Permission localisation refusée"
            return
        }
        @Suppress("DEPRECATION")
        lm.requestSingleUpdate(LocationManager.GPS_PROVIDER, { loc ->
            lastLocation = LatLng(loc.latitude, loc.longitude)
            startLat = loc.latitude
            startLon = loc.longitude
            moveCamera(loc.latitude, loc.longitude, 15.0)
            statusMessage = null
        }, null)
        // filet de sécurité : dernière position connue
        @Suppress("DEPRECATION")
        val last = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        if (last != null && lastLocation == null) {
            lastLocation = LatLng(last.latitude, last.longitude)
            startLat = last.latitude
            startLon = last.longitude
        }
        // Si la position est déjà connue, recentre immédiatement
        lastLocation?.let { moveCamera(it.latitude, it.longitude, 15.0) }
    }

    fun routeToSelected() {
        val target = selectedResult ?: run {
            statusMessage = "Choisis d'abord une destination dans la recherche"
            return
        }
        val from = lastLocation ?: LatLng(startLat, startLon)
        val locations = listOf(from) + waypoints.map { LatLng(it.latitude, it.longitude) } + LatLng(target.latitude, target.longitude)
        scope.launch {
            busy = true
            route = try {
                if (locations.size > 2) routing.routeMulti(locations, travelMode)
                else routing.route(from, LatLng(target.latitude, target.longitude), travelMode)
            } catch (e: Exception) {
                statusMessage = "Itinéraire indisponible : ${e.message}"
                null
            }
            busy = false
            // Ajuste la caméra sur l'itinéraire (comme Google Maps)
            val r = route
            val state = mapState
            val pts = r?.geometry?.filter { it.latitude.isFinite() && it.longitude.isFinite() && it.latitude in -90.0..90.0 && it.longitude in -180.0..180.0 } ?: emptyList()
            if (pts.size >= 2 && state != null) {
                val lats = pts.map { it.latitude }
                val lons = pts.map { it.longitude }
                val midLat = (lats.min() + lats.max()) / 2
                val midLon = (lons.min() + lons.max()) / 2
                val span = maxOf(lons.max() - lons.min(), (lats.max() - lats.min()) * 1.8, 0.004)
                // zoom pour que l'emprise tienne dans ~80% de l'écran (1008px de large)
                val zoom = (kotlin.math.ln(0.8 * 1008.0 * 360.0 / (span * 256.0)) / kotlin.math.ln(2.0))
                try {
                    state.animateCamera(
                        CameraPosition(
                            center = Position(longitude = midLon, latitude = midLat),
                            zoom = zoom.coerceIn(3.0, 18.0)
                        ).toCameraUpdate()
                    )
                } catch (_: Exception) { }
            }
        }
    }
}
