package com.stodinzzz.openmaps.core.search

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.sqrt

/** Fiche officielle d'un commerce français via l'API publique Recherche d'Entreprises (api.gouv.fr) — sans clé. */
data class BusinessInfo(
    val nomComplet: String,
    val siren: String,
    val siret: String?,
    val enseigne: String?,
    val adresse: String?,
    val codePostal: String?,
    val commune: String?,
    val nafCode: String?,
    val nafLabel: String?,
    val etat: String?,
    val natureJuridique: String?,
    val trancheEffectifs: String?,
    val dateCreation: String?,
    val nombreEtablissements: Int?
)

class GouvEntreprisesRepository(
    private val baseUrl: String = "https://recherche-entreprises.api.gouv.fr/search"
) {
    suspend fun find(
        name: String,
        postcode: String?,
        lat: Double? = null,
        lon: Double? = null
    ): BusinessInfo? = withContext(Dispatchers.IO) {
        if (name.isBlank()) return@withContext null
        val q = buildString {
            append("q=").append(URLEncoder.encode(name, "UTF-8"))
            if (!postcode.isNullOrBlank()) append("&code_postal=").append(postcode)
            append("&per_page=5&limite_matching_etablissements=5")
        }
        val c = (URL("$baseUrl?$q").openConnection() as HttpURLConnection).apply {
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "Mozilla/5.0 openmaps-android/1.0")
        }
        val body = try {
            c.inputStream.bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            return@withContext null
        }
        val results = JSONObject(body).optJSONArray("results") ?: return@withContext null
        if (results.length() == 0) return@withContext null

        // Choisir le meilleur établissement : plus proche des coordonnées du lieu
        var best: Pair<JSONObject, JSONObject?>? = null
        var bestDist = Double.MAX_VALUE
        for (i in 0 until results.length()) {
            val co = results.getJSONObject(i)
            val eps = co.optJSONArray("matching_etablissements")
            var chosen: JSONObject? = null
            if (eps != null && lat != null && lon != null) {
                for (j in 0 until eps.length()) {
                    val e = eps.getJSONObject(j)
                    val ela = e.optDouble("latitude", Double.NaN)
                    val elo = e.optDouble("longitude", Double.NaN)
                    if (ela.isFinite() && elo.isFinite()) {
                        val d = sqrt((ela - lat) * (ela - lat) + (elo - lon) * (elo - lon))
                        if (d < bestDist) { bestDist = d; best = co to e; chosen = e }
                    }
                }
            }
            if (best == null && i == 0) best = co to null
        }
        val (co, etab) = best ?: return@withContext null
        val src = etab ?: co.optJSONObject("siege") ?: JSONObject()
        val naf = src.optString("activite_principale", co.optString("activite_principale", ""))
        BusinessInfo(
            nomComplet = co.optString("nom_complet", ""),
            siren = co.optString("siren", ""),
            siret = etab?.optString("siret", null) ?: src.optString("siret", ""),
            enseigne = etab?.optJSONArray("liste_enseignes")?.let { if (it.length() > 0) it.optString(0) else null },
            adresse = src.optString("adresse", ""),
            codePostal = src.optString("code_postal", ""),
            commune = src.optString("libelle_commune", ""),
            nafCode = naf.ifBlank { null },
            nafLabel = nafLabel(naf),
            etat = src.optString("etat_administratif", "").let { if (it == "A") "Actif" else if (it == "F") "Fermé" else it },
            natureJuridique = co.optString("nature_juridique", ""),
            trancheEffectifs = co.optString("tranche_effectif_salarie", src.optString("tranche_effectif_salarie", "")),
            dateCreation = src.optString("date_creation", co.optString("date_creation", "")),
            nombreEtablissements = co.optInt("nombre_etablissements", -1).let { if (it >= 0) it else null }
        )
    }

    companion object {
        /** Libellés NAF usuels (fallback = code brut). */
        fun nafLabel(code: String): String? {
            if (code.isBlank()) return null
            val map = mapOf(
                "10.71C" to "Boulangerie-pâtisserie", "10.71A" to "Fabrication de pain",
                "56.10A" to "Restauration rapide", "56.10B" to "Cafétéria", "56.10C" to "Restauration traditionnelle",
                "56.30Z" to "Restauration (autre)", "47.11" to "Supermarché", "47.11C" to "Supérette",
                "47.19Z" to "Commerce de détail (autre)", "47.21Z" to "Commerce de fruits/légumes",
                "47.73Z" to "Pharmacie", "86.10Z" to "Hôpital", "85.59B" to "Formation (autre)",
                "96.02A" to "Coiffure", "96.04A" to "Soins de beauté", "93.13Z" to "Salle de sport",
                "55.10Z" to "Hôtel", "55.20Z" to "Hébergement touristique", "56.21Z" to "Traiteur",
                "47.64Z" to "Articles de sport", "47.51Z" to "Électroménager", "47.52" to "Quincaillerie",
                "47.78Z" to "Commerce spécialisé (autre)", "68.20B" to "Location de biens immobiliers",
                "41.20B" to "Construction", "43.99" to "Travaux spécialisés", "79.11Z" to "Agence de voyages",
                "82.99Z" to "Services administratifs", "69.10Z" to "Activités juridiques", "70.10Z" to "Siège social",
                "62.01Z" to "Programmation informatique", "63.11Z" to "Traitement de données", "64.19Z" to "Banque",
                "66.22Z" to "Assurance (auxiliaire)", "65.12Z" to "Assurance", "49.32Z" to "Transport (VTC/taxi)",
                "49.42Z" to "Déménagement", "53.20Z" to "Messagerie", "45.11Z" to "Commerce de voitures",
                "45.40Z" to "Entretien/réparation motos", "95.11Z" to "Réparation ordinateurs", "33.12Z" to "Réparation machines",
                "81.21Z" to "Nettoyage courant", "81.30Z" to "Entretien espaces verts"
            )
            val c = code.trim().uppercase()
            return map.entries.firstOrNull { c.startsWith(it.key) }?.value ?: map[c] ?: c
        }
    }
}
