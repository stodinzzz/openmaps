package com.stodinzzz.openmaps.ui.home

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Attractions
import androidx.compose.material.icons.filled.DirectionsCar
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
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.stodinzzz.openmaps.core.map.MapStyleKind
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
        HomeViewModel().apply { style = if (dark) MapStyleKind.DARK else MapStyleKind.LIGHT }
    }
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
            )
            LaunchedEffect(mapState) { vm.mapState = mapState }
            MapScreen(mapState = mapState)
        }

        // --- Haut : search bar + avatar ---
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SearchBar(
                    query = vm.query,
                    onQueryChange = { vm.query = it },
                    onSearch = { vm.searchNow() },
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
                        .weight(1f)
                        .height(56.dp)
                ) {
                    // Résultats de recherche
                    if (vm.busy) {
                        ListItem(headlineContent = { Text("Recherche en cours…") })
                    }
                    vm.results.forEach { r ->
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

        // --- Haut droite : calques (menu) + ma position ---
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 132.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.End
        ) {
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
                        .size(width = 32.dp, height = 4.dp)
                        .background(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(2.dp)
                        )
                        .clickable { sheetExpanded = !sheetExpanded }
                )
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
                    }
                    vm.selectedResult != null -> {
                        val s = vm.selectedResult!!
                        Text(s.name.ifBlank { s.city }, style = MaterialTheme.typography.titleLarge)
                        Text(
                            listOf(s.street, s.city, s.country).filter { it.isNotBlank() }
                                .joinToString(", "),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { vm.routeToSelected() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.DirectionsCar, contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary)
                                Text("Itinéraire", color = MaterialTheme.colorScheme.onPrimary)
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
                        Text("Explorer autour de Marseille", style = MaterialTheme.typography.titleLarge)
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
}
