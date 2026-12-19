package com.stodinzzz.openmaps.ui.home

import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Attractions
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lens
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import kotlinx.coroutines.delay
import com.stodinzzz.openmaps.core.map.MapStyleKind
import com.stodinzzz.openmaps.designsystem.theme.OpenMapsTheme
import com.stodinzzz.openmaps.core.routing.TravelMode
import com.stodinzzz.openmaps.ui.map.MapOverlays
import com.stodinzzz.openmaps.ui.map.MapScreen
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position
import kotlin.math.roundToInt

private val SheetPeekHeight = 132.dp
private val SheetFullHeight = 360.dp

private data class Category(val label: String, val icon: ImageVector)

private val Categories = listOf(
    Category("Restaurants", Icons.Default.Restaurant),
    Category("Cafés", Icons.Default.LocalCafe),
    Category("Bars", Icons.Default.LocalBar),
    Category("Essence", Icons.Default.LocalGasStation),
    Category("Hôtels", Icons.Default.Hotel),
    Category("Courses", Icons.Default.ShoppingBag),
    Category("Pharmacie", Icons.Default.LocalPharmacy),
    Category("Attractions", Icons.Default.Attractions),
)

/**
 * Écran d'accueil façon Google Maps (Material 3 Expressive) :
 * carte plein écran (style embarqué façon Google), search bar fonctionnelle
 * (Photon), chips de catégories, calques (clair/sombre/satellite), ma position
 * (GPS natif), FAB itinéraire (Valhalla) et bottom sheet résultats.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("DEPRECATION")
@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    val vm = remember(dark) {
        HomeViewModel(historyStore = HistoryStore(context), favoritesStore = FavoritesStore(context))
            .apply { style = if (dark) MapStyleKind.DARK else MapStyleKind.LIGHT }
    }
    // Le thème UI suit le style de carte : clair -> UI claire, sombre -> UI sombre, satellite -> système
    val uiDark = when (vm.style) {
        MapStyleKind.LIGHT -> false
        MapStyleKind.DARK -> true
        MapStyleKind.SATELLITE -> dark
    }
    OpenMapsTheme(darkTheme = uiDark) {
        HomeContent(vm, uiDark)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("DEPRECATION")
@Composable
private fun HomeContent(
    vm: HomeViewModel,
    dark: Boolean
) {
    val context = LocalContext.current
    val styleJson = remember(vm.style) {
        context.assets.open(vm.style.assetPath).bufferedReader().use { it.readText() }
    }

    var layersMenu by remember { mutableStateOf(false) }
    var sheetExpanded by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    val hasContent = vm.results.isNotEmpty() || vm.categoryResults.isNotEmpty() ||
        vm.selectedResult != null || vm.route != null
    val sheetHeight by animateDpAsState(
        targetValue = if (sheetExpanded || hasContent) SheetFullHeight else SheetPeekHeight
    )

    // Recherche live avec debounce pendant la frappe
    LaunchedEffect(vm.query, vm.searchActive) {
        if (vm.searchActive && vm.query.isNotBlank()) {
            delay(450)
            vm.searchNow()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) vm.locate(context) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fond carte (recréée quand le style change)
        key(vm.style) {
            val mapState = rememberMapState(
                baseStyle = BaseStyle.Json(styleJson),
                initialCameraPosition = CameraPosition(
                    center = Position(longitude = vm.cameraLon, latitude = vm.cameraLat),
                    zoom = vm.cameraZoom
                )
            ) {
                // styleContent : les couches custom (route + markers) vivent ici
                MapOverlays(route = vm.route, markers = vm.markers, myLocation = vm.lastLocation?.let { it.latitude to it.longitude })
            }
            LaunchedEffect(mapState) { vm.mapState = mapState }
            MapScreen(
                mapState = mapState,
                onMapTap = { lat, lon -> vm.onMapTap(lat, lon) }
            )
        }

        // --- Haut : search bar + avatar (mode docked, quand la recherche est inactive) ---
        if (!vm.searchActive) Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                SearchBar(
                    query = vm.query,
                    onQueryChange = { vm.query = it },
                    onSearch = {
                        vm.searchActive = true
                        vm.searchNow(recordHistory = true)
                    },
                    active = vm.searchActive,
                    onActiveChange = {
                        vm.searchActive = it
                        if (!it) vm.results = emptyList()
                    },
                    placeholder = { Text("Rechercher ici") },
                    trailingIcon = {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(onClick = { vm.searchNow() }) {
                                Icon(Icons.Default.Mic, contentDescription = "Recherche vocale")
                            }
                            IconButton(onClick = { vm.searchNow() }) {
                                Icon(Icons.Default.Lens, contentDescription = "Recherche visuelle")
                            }
                        }
                    },
                    colors = SearchBarDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    SearchBarContent(vm)
                }
                // Tap sur la barre inactive -> active la recherche (affiche historique + clavier)
                if (!vm.searchActive) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { vm.searchActive = true }
                    )
                }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profil", modifier = Modifier.size(40.dp))
                    }
                }
            }

            // --- Chips catégories ---
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(Categories, key = { it.label }) { category ->
                    FilterChip(
                        selected = selectedCategory == category.label,
                        onClick = {
                            selectedCategory =
                                if (selectedCategory == category.label) null else category.label
                            if (selectedCategory != null) vm.searchCategory(category.label)
                            else vm.categoryResults = emptyList()
                        },
                        label = { Text(category.label) },
                        leadingIcon = {
                            Icon(category.icon, contentDescription = null,
                                modifier = Modifier.size(FilterChipDefaults.IconSize))
                        },
                        modifier = Modifier.height(32.dp)
                    )
                }
            }
        }

        // --- Haut droite : boussole + calques (menu) + ma position ---
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 132.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.End
        ) {
            val bearing by remember { derivedStateOf { vm.mapState?.cameraPosition?.bearing ?: 0.0 } }
            if (kotlin.math.abs(bearing) > 3.0) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(onClick = { vm.resetBearing() }, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            Icons.Default.Explore,
                            contentDescription = "Nord en haut",
                            modifier = Modifier.rotate(-bearing.toFloat())
                        )
                    }
                }
            }
            Box {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(onClick = { layersMenu = true }, modifier = Modifier.fillMaxSize()) {
                        Icon(Icons.Default.Layers, contentDescription = "Calques")
                    }
                }
                DropdownMenu(
                    expanded = layersMenu,
                    onDismissRequest = { layersMenu = false }
                ) {
                    MapStyleKind.entries.forEach { kind ->
                        DropdownMenuItem(
                            text = { Text(kind.label) },
                            onClick = { vm.style = kind; layersMenu = false }
                        )
                    }
                }
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = 2.dp,
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = { permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = "Ma position")
                }
            }
        }

        // --- Bas droite : FAB itinéraire ---
        SmallFloatingActionButton(
            onClick = { vm.routeToSelected() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = SheetFullHeight + 16.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Default.Navigation, contentDescription = "Itinéraire")
        }

        // --- Bas : bottom sheet résultats ---
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(sheetHeight),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = 3.dp,
            tonalElevation = 3.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .align(Alignment.CenterHorizontally)
                        .size(width = 48.dp, height = 24.dp)
                        .pointerInput(Unit) {
                            var totalY = 0f
                            detectDragGestures(
                                onDragEnd = {
                                    if (totalY < -60f) sheetExpanded = true
                                    else if (totalY > 60f) sheetExpanded = false
                                    totalY = 0f
                                }
                            ) { change, drag ->
                                totalY += drag.y
                                change.consume()
                            }
                        }
                        .clickable { sheetExpanded = !sheetExpanded }
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(width = 32.dp, height = 4.dp)
                            .background(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                when {
                    vm.route != null -> {
                        val r = vm.route!!
                        Text("Itinéraire", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${(r.distanceMeters / 1000.0).roundToInt() / 10.0} km • ${(r.durationSeconds / 60).roundToInt()} min",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Étapes intermédiaires
                        if (vm.waypoints.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                vm.waypoints.forEach { w ->
                                    AssistChip(
                                        onClick = { },
                                        label = { Text(w.name.ifBlank { w.city }) },
                                        leadingIcon = { Icon(Icons.Default.Flag, contentDescription = null) },
                                        trailingIcon = {
                                            IconButton(onClick = {
                                                vm.waypoints.remove(w)
                                                vm.routeToSelected()
                                            }, modifier = Modifier.size(18.dp)) {
                                                Icon(Icons.Default.Close, contentDescription = "Retirer",
                                                    modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        OutlinedButton(onClick = {
                            vm.addingWaypoint = true
                            vm.query = ""
                            vm.results = emptyList()
                            vm.searchActive = true
                        }) {
                            Icon(Icons.Default.AddLocationAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ajouter une étape")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        // Liste des étapes (turn-by-turn)
                        if (r.steps.isNotEmpty()) {
                            r.steps.take(12).forEach { step ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Navigation,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        step.instruction.ifBlank { "Continuer" } +
                                            "  ·  ${(step.distanceMeters / 1000.0).let { if (it >= 1) "${it.roundToInt()} km" else "${it.times(1000).roundToInt()} m" }}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    vm.selectedResult != null -> {
                        val s = vm.selectedResult!!
                        val address = listOf(s.street, s.city, s.country)
                            .filter { it.isNotBlank() }.joinToString(", ")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                s.name.ifBlank { s.city },
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { vm.toggleFavoriteSelected() }) {
                                Icon(
                                    if (vm.isFavorite(s.id)) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "Favori",
                                    tint = if (vm.isFavorite(s.id)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { vm.clearSelection() }) {
                                Icon(Icons.Default.Close, contentDescription = "Fermer",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(
                            address.ifBlank { "Lieu" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (s.category.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                s.category.replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        // Horaires (Nominatim extratags) + cuisine
                        val d = vm.details
                        if (d != null && (d.openingHours.isNotBlank() || d.cuisine.isNotBlank())) {
                            Spacer(modifier = Modifier.height(8.dp))
                            if (d.openingHours.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Schedule,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        formatOpeningHours(d.openingHours),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (d.cuisine.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Cuisine : ${d.cuisine.replace(";", ", ")}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        // Modes de transport (M3 Expressive segmented)
                        val modes = listOf(
                            Triple(TravelMode.AUTO, "Voiture", Icons.Default.DirectionsCar),
                            Triple(TravelMode.PEDESTRIAN, "À pied", Icons.Default.DirectionsWalk),
                            Triple(TravelMode.BICYCLE, "Vélo", Icons.Default.DirectionsBike)
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            modes.forEachIndexed { index, (mode, label, icon) ->
                                SegmentedButton(
                                    selected = vm.travelMode == mode,
                                    onClick = {
                                        vm.travelMode = mode
                                        vm.routeToSelected()
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                                    icon = { Icon(icon, contentDescription = null) },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(onClick = { vm.routeToSelected() }) {
                                Icon(Icons.Default.DirectionsCar, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Itinéraire")
                            }
                            if (s.phone.isNotBlank()) {
                                FilledTonalButton(onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_DIAL, "tel:${s.phone}".toUri())
                                        )
                                    }
                                }) {
                                    Icon(Icons.Default.Call, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Appeler")
                                }
                            }
                            if (s.website.isNotBlank()) {
                                FilledTonalButton(onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, s.website.toUri())
                                        )
                                    }
                                }) {
                                    Icon(Icons.Default.Language, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Site web")
                                }
                            }
                            OutlinedButton(onClick = {
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${s.name.ifBlank { s.city }}\n$address")
                                }
                                context.startActivity(Intent.createChooser(share, "Partager"))
                            }) {
                                Icon(Icons.Default.Share, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Partager")
                            }
                        }
                    }
                    vm.categoryResults.isNotEmpty() -> {
                        Text("${vm.categoryResults.size} résultats", style = MaterialTheme.typography.titleLarge)
                        LazyColumn(modifier = Modifier.fillMaxWidth()) {
                            items(vm.categoryResults, key = { it.id }) { r ->
                                ListItem(
                                    headlineContent = { Text(r.name.ifBlank { r.city }) },
                                    supportingContent = {
                                        Text(listOf(r.street, r.city).filter { it.isNotBlank() }.joinToString(", "))
                                    },
                                    leadingContent = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                                    modifier = Modifier.clickable { vm.selectResult(r) }
                                )
                            }
                        }
                    }
                    else -> {
                        if (vm.favorites.isNotEmpty()) {
                            Text("Favoris", style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))
                            vm.favorites.forEach { f ->
                                ListItem(
                                    headlineContent = { Text(f.name.ifBlank { f.city }) },
                                    supportingContent = {
                                        Text(listOf(f.street, f.city).filter { it.isNotBlank() }.joinToString(", "))
                                    },
                                    leadingContent = {
                                        Icon(Icons.Default.Star, contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary)
                                    },
                                    modifier = Modifier.clickable { vm.selectResult(f) }
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Text("Explorer autour de ${vm.cityName.ifBlank { "ici" }}", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            vm.statusMessage ?: "Restaurants, cafés et plus à proximité",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
        // --- Recherche plein écran (active) ---
        if (vm.searchActive) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp)
                ) {
                    val focusRequester = remember { FocusRequester() }
                    LaunchedEffect(vm.searchActive) {
                        if (vm.searchActive) {
                            delay(150)
                            focusRequester.requestFocus()
                        }
                    }
                    TextField(
                        value = vm.query,
                        onValueChange = { vm.query = it },
                        singleLine = true,
                        placeholder = { Text("Rechercher ici") },
                        leadingIcon = {
                            IconButton(onClick = {
                                vm.searchActive = false
                                vm.results = emptyList()
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                            }
                        },
                        trailingIcon = {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(onClick = { vm.searchNow(recordHistory = true) }) {
                                    Icon(Icons.Default.Mic, contentDescription = "Recherche vocale")
                                }
                                IconButton(onClick = { vm.searchNow(recordHistory = true) }) {
                                    Icon(Icons.Default.Lens, contentDescription = "Recherche visuelle")
                                }
                            }
                        },
                        shape = RoundedCornerShape(28.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { vm.searchNow(recordHistory = true) }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .focusRequester(focusRequester)
                    )
                    HorizontalDivider()
                    SearchBarContent(vm)
                }
            }
        }

}

/** Contenu de la SearchBar : historique (champ vide) puis résultats live. */
@Composable
private fun SearchBarContent(vm: HomeViewModel) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        if (vm.query.isBlank() && vm.history.isNotEmpty()) {
            item {
                Text(
                    "Récent",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp)
                )
            }
            items(vm.history) { h ->
                ListItem(
                    headlineContent = { Text(h) },
                    leadingContent = { Icon(Icons.Default.History, contentDescription = null) },
                    trailingContent = {
                        IconButton(onClick = { vm.removeHistory(h) }) {
                            Icon(Icons.Default.Close, contentDescription = "Supprimer")
                        }
                    },
                    modifier = Modifier.clickable {
                        vm.query = h
                        vm.searchNow()
                    }
                )
            }
        }
        if (vm.busy) {
            item { ListItem(headlineContent = { Text("Recherche en cours…") }) }
        }
        items(vm.results) { r ->
            ListItem(
                headlineContent = { Text(r.name.ifBlank { r.city }) },
                supportingContent = {
                    Text(
                        listOf(r.street, r.city, r.country)
                            .filter { it.isNotBlank() }
                            .joinToString(", ")
                    )
                },
                leadingContent = { Icon(Icons.Default.Place, contentDescription = null) },
                modifier = Modifier.clickable { vm.selectResult(r) }
            )
        }

    }
}

/** Formate les horaires OSM (24/7 -> 'Ouvert 24h/24', sinon texte tel quel tronqué). */
private fun formatOpeningHours(raw: String): String {
    val t = raw.trim()
    if (t.equals("24/7", ignoreCase = true)) return "Ouvert 24h/24"
    return t.replace(";", ",")
}
