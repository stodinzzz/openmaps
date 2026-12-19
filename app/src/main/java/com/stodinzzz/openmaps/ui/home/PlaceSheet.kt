package com.stodinzzz.openmaps.ui.home

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Accessible
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Reviews
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.stodinzzz.openmaps.core.routing.TravelMode
import com.stodinzzz.openmaps.core.search.OpeningHours
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/** Cache mémoire simple pour les images distantes. */
private object ImageCache {
    val map = HashMap<String, ImageBitmap?>()
}

@Composable
private fun RemoteImage(
    url: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    var bmp by remember(url) { mutableStateOf(ImageCache.map[url]) }
    LaunchedEffect(url) {
        if (ImageCache.map.containsKey(url)) return@LaunchedEffect
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val c = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    setRequestProperty("User-Agent", "Mozilla/5.0 openmaps-android/1.0")
                }
                BitmapFactory.decodeStream(c.inputStream)?.asImageBitmap()
            }.getOrNull()
        }
        ImageCache.map[url] = loaded
        bmp = loaded
    }
    if (bmp != null) {
        Image(bmp!!, contentDescription, modifier = modifier, contentScale = ContentScale.Crop)
    } else {
        Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest))
    }
}

/**
 * Fiche lieu façon Google Maps (M3 Expressive) : carrousel photo, titre + favori + fermer,
 * statut d'ouverture, actions, infos dépliables, à propos, avis.
 * À afficher dans une Column scrollable.
 */
@Composable
fun PlaceSheetContent(vm: HomeViewModel, context: Context) {
    val s = vm.selectedResult ?: return
    val d = vm.details
    val address = listOf(s.street, s.city, s.country).filter { it.isNotBlank() }.joinToString(", ")
    var hoursExpanded by remember { mutableStateOf(false) }

    // --- Carrousel photos ---
    val photos = d?.photos ?: emptyList()
    if (photos.isNotEmpty()) {
        val pagerState = rememberPagerState { photos.size.coerceAtMost(8) }
        Box(modifier = Modifier.fillMaxWidth()) {
            HorizontalPager(state = pagerState, contentPadding = PaddingValues(0.dp)) { page ->
                RemoteImage(
                    photos[page],
                    Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentDescription = s.name
                )
            }
            // indicateur de page
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.45f), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(photos.size.coerceAtMost(8)) { i ->
                    Box(
                        Modifier
                            .size(if (i == pagerState.currentPage) 6.dp else 5.dp)
                            .background(
                                if (i == pagerState.currentPage) Color.White else Color.White.copy(alpha = 0.5f),
                                CircleShape
                            )
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }

    // --- Titre + favori + fermer ---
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
                tint = if (vm.isFavorite(s.id)) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = { vm.clearSelection() }) {
            Icon(Icons.Default.Close, contentDescription = "Fermer",
                tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    // catégorie · ville
    Text(
        listOf(s.category.replaceFirstChar { it.uppercase() }, s.city).filter { it.isNotBlank() }.joinToString(" · "),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    if (d?.description.isNullOrBlank().not() && d?.wikiExtract.isNullOrBlank() ?: true) {
        // rien
    }
    if (!d?.description.isNullOrBlank()) {
        Text(d!!.description, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary)
    }

    // --- Statut d'ouverture + horaires d'aujourd'hui ---
    val oh = d?.openingHours ?: ""
    if (oh.isNotBlank()) {
        Spacer(modifier = Modifier.height(8.dp))
        val status = OpeningHours.statusNow(oh)
        val today = OpeningHours.todayString(oh)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AccessTime, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            if (status != null) {
                Text(
                    status.second,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (status.first) Color(0xFF1E8E3E) else Color(0xFFD93025)
                )
                if (today.isNotBlank() && !today.startsWith("Ouvert 24")) {
                    Text("  ·  $today", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Text(formatOpeningHours(oh), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { hoursExpanded = !hoursExpanded }, modifier = Modifier.size(24.dp)) {
                Icon(
                    if (hoursExpanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight,
                    contentDescription = "Déplier les horaires"
                )
            }
        }
        if (hoursExpanded) {
            Spacer(modifier = Modifier.height(4.dp))
            HoursTable(oh)
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // --- Actions : Itinéraire + boutons circulaires ---
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(onClick = { vm.routeToSelected() }) {
            Icon(Icons.Default.DirectionsCar, null)
            Spacer(Modifier.width(6.dp))
            Text("Itinéraire")
        }
        val actions = buildList {
            if (!d?.phone.isNullOrBlank()) add("tel" to d!!.phone)
            if (!d?.website.isNullOrBlank()) add("web" to d!!.website)
            add("share" to "")
        }
        actions.forEach { (kind, value) ->
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                IconButton(onClick = {
                    when (kind) {
                        "tel" -> runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$value"))) }
                        "web" -> runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(value))) }
                        "share" -> {
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "${s.name.ifBlank { s.city }}\\n$address")
                            }
                            context.startActivity(Intent.createChooser(share, "Partager"))
                        }
                    }
                }, modifier = Modifier.size(44.dp)) {
                    Icon(
                        when (kind) {
                            "tel" -> Icons.Default.Call
                            "web" -> Icons.Default.Language
                            else -> Icons.Default.Share
                        },
                        contentDescription = when (kind) {
                            "tel" -> "Appeler"; "web" -> "Site web"; else -> "Partager"
                        }
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // --- Modes de transport ---
    val modes = listOf(
        Triple(TravelMode.AUTO, "Voiture", Icons.Default.DirectionsCar),
        Triple(TravelMode.PEDESTRIAN, "À pied", Icons.Default.DirectionsCar), // icône changée plus bas
        Triple(TravelMode.BICYCLE, "Vélo", Icons.Default.DirectionsCar)
    )
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        modes.forEachIndexed { index, (mode, label, _) ->
            SegmentedButton(
                selected = vm.travelMode == mode,
                onClick = { vm.travelMode = mode; vm.routeToSelected() },
                shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                icon = {
                    Icon(
                        when (mode) {
                            TravelMode.AUTO -> Icons.Default.DirectionsCar
                            TravelMode.PEDESTRIAN -> Icons.Default.DirectionsWalk
                            TravelMode.BICYCLE -> Icons.Default.DirectionsBike
                        }, contentDescription = null
                    )
                },
                label = { Text(label) }
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))
    HorizontalDivider()
    Spacer(modifier = Modifier.height(4.dp))

    // --- Infos : adresse, téléphone, site, horaires, cuisine, accessibilité ---
    InfoRow(Icons.Default.LocationOn, "Adresse", address.ifBlank { "Non renseignée" })
    if (!d?.phone.isNullOrBlank()) InfoRow(Icons.Default.Phone, "Téléphone", d!!.phone)
    if (!d?.website.isNullOrBlank()) InfoRow(Icons.Default.Public, "Site web", d!!.website)
    if (oh.isNotBlank()) InfoRow(Icons.Default.AccessTime, "Horaires", formatOpeningHours(oh))
    if (!d?.cuisine.isNullOrBlank()) InfoRow(Icons.Default.Restaurant, "Cuisine", d!!.cuisine.replace(";", ", "))
    if (!d?.wheelchair.isNullOrBlank()) {
        val acc = when (d!!.wheelchair) {
            "yes" -> "Accessible en fauteuil roulant"
            "no" -> "Non accessible en fauteuil roulant"
            "limited" -> "Partiellement accessible en fauteuil roulant"
            else -> d.wheelchair
        }
        InfoRow(Icons.Default.Accessible, "Accessibilité", acc)
    }

    // --- À propos (Wikipédia) ---
    if (!d?.wikiExtract.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Info, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text("À propos", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            d!!.wikiExtract!!,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 8,
            overflow = TextOverflow.Ellipsis
        )
        if (d.wikiUrl.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(onClick = {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(d.wikiUrl))) }
            }) {
                Icon(Icons.Default.Language, null)
                Spacer(Modifier.width(6.dp))
                Text("Lire sur Wikipédia")
            }
        }
    }

    // --- Fiche officielle (API Recherche d'Entreprises / Sirene) ---
    val b = vm.business
    if (b != null) {
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Business, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text("Fiche officielle — Sirene (api.gouv.fr)", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(modifier = Modifier.height(4.dp))
        if (!b.enseigne.isNullOrBlank()) InfoRow(Icons.Default.Storefront, "Enseigne", b.enseigne!!)
        InfoRow(Icons.Default.Badge, "Nom légal", b.nomComplet)
        if (!b.siret.isNullOrBlank()) InfoRow(Icons.Default.Numbers, "SIRET", b.siret!!)
        InfoRow(Icons.Default.Numbers, "SIREN", b.siren)
        if (!b.nafLabel.isNullOrBlank()) InfoRow(Icons.Default.Work, "Activité (NAF)", b.nafLabel!! + (if (!b.nafCode.isNullOrBlank()) " (${b.nafCode})" else ""))
        if (!b.etat.isNullOrBlank()) InfoRow(Icons.Default.CheckCircle, "État", b.etat!!)
        if (!b.natureJuridique.isNullOrBlank()) InfoRow(Icons.Default.Gavel, "Forme juridique (code)", b.natureJuridique!!)
        if (!b.trancheEffectifs.isNullOrBlank() && b.trancheEffectifs != "NN") InfoRow(Icons.Default.People, "Effectifs (tranche)", b.trancheEffectifs!!)
        if (!b.dateCreation.isNullOrBlank()) InfoRow(Icons.Default.CalendarMonth, "Création", b.dateCreation!!)
        if (b.nombreEtablissements != null) InfoRow(Icons.Default.Storefront, "Établissements", b.nombreEtablissements.toString())
    }

    // --- Avis ---
    Spacer(modifier = Modifier.height(8.dp))
    HorizontalDivider()
    Spacer(modifier = Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Reviews, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Text("Avis", style = MaterialTheme.typography.titleMedium)
    }
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        "Aucune source d'avis ouverte et gratuite n'existe pour ce lieu (les avis Google/Yelp/TripAdvisor " +
            "nécessitent des API propriétaires). Cette section affichera les avis dès qu'une source libre sera branchée.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Icon(icon, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(14.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Table des horaires de la semaine à partir d'opening_hours. */
@Composable
private fun HoursTable(raw: String) {
    val rules = OpeningHours.parse(raw)
    val dayNames = listOf("Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche")
    val todayIdx = intArrayOf(0, 6, 0, 1, 2, 3, 4, 5)[java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK)]
    Column(modifier = Modifier.padding(start = 26.dp, top = 4.dp)) {
        dayNames.forEachIndexed { i, name ->
            val dayRules = rules.filter { it.days.contains(i) }
            val txt = if (dayRules.isEmpty()) "Fermé"
            else dayRules.flatMap { it.slots }.sortedBy { it.open }
                .joinToString(", ") { slot ->
                    val o = slot.open % (24 * 60); val c = slot.close % (24 * 60)
                    "%02d:%02d-%02d:%02d".format(o / 60, o % 60, c / 60, c % 60)
                }
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                Text(
                    name + if (i == todayIdx) " (aujourd'hui)" else "",
                    style = if (i == todayIdx) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                    color = if (i == todayIdx) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(150.dp)
                )
                Text(txt, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun formatOpeningHours(raw: String): String {
    val t = raw.trim()
    if (t.equals("24/7", ignoreCase = true)) return "Ouvert 24h/24"
    return t.replace(";", ",")
}
