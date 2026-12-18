package com.stodinzzz.openmaps.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Attractions
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lens
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.stodinzzz.openmaps.ui.map.MapScreen

/** Hauteur du bottom sheet "Explorer" replié (état initial de l'accueil). */
private val SheetPeekHeight = 132.dp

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
 * Écran d'accueil inspiré de Google Maps (édition M3 Expressive 2026) :
 * carte plein écran, search bar pill en haut + avatar, chips de catégories,
 * floating toolbar verticale à droite (calques / ma position),
 * petit FAB en bas à droite, bottom sheet « Explorer » replié en bas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fond : la carte plein écran (edge-to-edge)
        MapScreen()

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
                    query = query,
                    onQueryChange = { query = it },
                    onSearch = { },
                    active = false,
                    onActiveChange = { },
                    placeholder = { Text("Rechercher ici") },
                    trailingIcon = {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(onClick = { /* micro */ }) {
                                Icon(Icons.Default.Mic, contentDescription = "Recherche vocale")
                            }
                            IconButton(onClick = { /* lens */ }) {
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
                    // Résultats de recherche (non actif ici)
                }

                // Avatar profil (40 dp, cercle, couleur primaire container)
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profil",
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }

            // --- Chips de catégories (32 dp, scroll horizontal) ---
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(Categories, key = { it.label }) { category ->
                    FilterChip(
                        selected = selectedCategory == category.label,
                        onClick = {
                            selectedCategory =
                                if (selectedCategory == category.label) null else category.label
                        },
                        label = { Text(category.label) },
                        leadingIcon = {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                modifier = Modifier.size(FilterChipDefaults.IconSize)
                            )
                        },
                        modifier = Modifier.height(32.dp)
                    )
                }
            }
        }

        // --- Haut droite : 2 boutons circulaires flottants (calques, ma position) ---
        // Positionnés sous la search bar + les chips, comme l'accueil Maps.
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 132.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.End
        ) {
            listOf(
                Icons.Default.Layers to "Calques",
                Icons.Default.MyLocation to "Ma position"
            ).forEach { (icon, desc) ->
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shadowElevation = 2.dp,
                    tonalElevation = 0.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(onClick = { /* $desc */ }, modifier = Modifier.fillMaxSize()) {
                        Icon(icon, contentDescription = desc)
                    }
                }
            }
        }

        // --- Bas droite : petit FAB navigation (blanc, icône primaire, style Maps) ---
        SmallFloatingActionButton(
            onClick = { /* démarrer itinéraire */ },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = SheetPeekHeight + 16.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Default.Navigation, contentDescription = "Itinéraire")
        }

        // --- Bas : bottom sheet « Explorer » replié (coins 28 dp, handle 32x4) ---
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(SheetPeekHeight),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = 3.dp,
            tonalElevation = 3.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // Drag handle : 32 x 4 dp, couleur onSurfaceVariant à 40 %
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .align(Alignment.CenterHorizontally)
                        .size(width = 32.dp, height = 4.dp)
                        .background(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(2.dp)
                        )
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Explorer autour de Marseille",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Restaurants, cafés et plus à proximité",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
