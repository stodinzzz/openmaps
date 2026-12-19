package com.stodinzzz.openmaps.core.search

import java.util.Calendar

/**
 * Parser pragmatique d'opening_hours OSM.
 * Gère : "24/7", "Mo-Fr 09:00-18:00", "Sa 10:00-14:00,18:00-22:00", "Su off",
 * groupes de jours "Mo,We,Fr", "PH", règles séparées par ";".
 */
object OpeningHours {

    private val DAY_NAMES = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
    // Calendar.DAY_OF_WEEK: 1=dimanche..7=samedi -> index 0=lundi..6=dimanche
    private val CAL_TO_IDX = intArrayOf(0, 6, 0, 1, 2, 3, 4, 5)

    data class Slot(val open: Int, val close: Int) // minutes depuis minuit (close peut dépasser 24h)

    data class Rule(val days: Set<Int>, val slots: List<Slot>)

    private fun parseMinutes(t: String): Int? {
        val m = Regex("^(\\d{1,2}):(\\d{2})$").find(t.trim()) ?: return null
        return m.groupValues[1].toInt() * 60 + m.groupValues[2].toInt()
    }

    private fun expandDays(spec: String): Set<Int> {
        val out = mutableSetOf<Int>()
        spec.split(",").forEach { part ->
            val p = part.trim()
            val range = Regex("^([A-Za-z]{2})\\s*-\\s*([A-Za-z]{2})$").find(p)
            if (range != null) {
                val a = DAY_NAMES.indexOfFirst { it.equals(range.groupValues[1], true) }
                val b = DAY_NAMES.indexOfFirst { it.equals(range.groupValues[2], true) }
                if (a >= 0 && b >= 0) {
                    var d = a
                    while (true) {
                        out.add(d)
                        if (d == b) break
                        d = (d + 1) % 7
                    }
                }
            } else {
                val i = DAY_NAMES.indexOfFirst { it.equals(p, true) }
                if (i >= 0) out.add(i)
                if (p.equals("PH", true) || p.equals("SH", true)) out.add(-1) // jours fériés -> traité comme "tous"
            }
        }
        if (out.contains(-1)) return (0..6).toSet()
        return out
    }

    fun parse(raw: String): List<Rule> {
        if (raw.isBlank()) return emptyList()
        if (raw.trim().equals("24/7", true)) return listOf(Rule((0..6).toSet(), listOf(Slot(0, 24 * 60))))
        return raw.split(";").mapNotNull { ruleStr ->
            val parts = ruleStr.trim().split(Regex("\\s+"), limit = 2)
            if (parts.size < 2) return@mapNotNull null
            val days = expandDays(parts[0])
            val slots = parts[1].split(",").mapNotNull { seg ->
                if (seg.trim().equals("off", true) || seg.trim().equals("closed", true)) return@mapNotNull null
                val r = Regex("^(\\d{1,2}:\\d{2})\\s*-\\s*(\\d{1,2}:\\d{2})$").find(seg.trim()) ?: return@mapNotNull null
                val o = parseMinutes(r.groupValues[1]) ?: return@mapNotNull null
                var c = parseMinutes(r.groupValues[2]) ?: return@mapNotNull null
                if (c <= o) c += 24 * 60 // ex. 18:00-02:00
                Slot(o, c)
            }
            if (days.isEmpty() || slots.isEmpty()) null else Rule(days, slots)
        }
    }

    private fun fmt(min: Int): String {
        val m = ((min % (24 * 60)) + 24 * 60) % (24 * 60)
        return "%02d:%02d".format(m / 60, m % 60)
    }

    /** Horaires d'aujourd'hui : "11:30-14:00, 18:30-22:00" ou "Fermé". */
    fun todayString(raw: String, cal: Calendar = Calendar.getInstance()): String {
        val rules = parse(raw)
        if (rules.isEmpty()) return ""
        if (rules.any { it.slots.any { s -> s.open == 0 && s.close == 24 * 60 } && it.days.size == 7 }) return "Ouvert 24h/24"
        val today = CAL_TO_IDX[cal.get(Calendar.DAY_OF_WEEK)]
        val todayRules = rules.filter { it.days.contains(today) }
        if (todayRules.isEmpty()) return "Fermé aujourd'hui"
        return todayRules.flatMap { it.slots }.sortedBy { it.open }
            .joinToString(", ") { "${fmt(it.open)}-${fmt(it.close)}" }
    }

    /** (ouvertMaintenant, texte statut) ex. (true, "Ouvert · ferme à 22:00"). */
    fun statusNow(raw: String, cal: Calendar = Calendar.getInstance()): Pair<Boolean, String>? {
        val rules = parse(raw)
        if (rules.isEmpty()) return null
        if (rules.any { it.slots.any { s -> s.open == 0 && s.close == 24 * 60 } && it.days.size == 7 })
            return true to "Ouvert 24h/24"
        val now = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val today = CAL_TO_IDX[cal.get(Calendar.DAY_OF_WEEK)]
        // ouvert si dans un slot d'aujourd'hui (ou d'hier soir qui déborde)
        for (r in rules) {
            for (s in r.slots) {
                if (r.days.contains(today) && now >= s.open && now < s.close)
                    return true to "Ouvert · ferme à ${fmt(s.close)}"
            }
        }
        // slot d'hier qui déborde past minuit
        val yesterday = (today + 6) % 7
        for (r in rules.filter { it.days.contains(yesterday) }) {
            for (s in r.slots) {
                if (s.close > 24 * 60 && now < s.close - 24 * 60)
                    return true to "Ouvert · ferme à ${fmt(s.close)}"
            }
        }
        // prochain créneau aujourd'hui
        val laterToday = rules.filter { it.days.contains(today) }.flatMap { it.slots }
            .filter { it.open > now }.minByOrNull { it.open }
        if (laterToday != null) return false to "Fermé · ouvre à ${fmt(laterToday.open)}"
        // demain
        val tomorrow = (today + 1) % 7
        val tmrw = rules.filter { it.days.contains(tomorrow) }.flatMap { it.slots }.minByOrNull { it.open }
        if (tmrw != null) return false to "Fermé · ouvre demain à ${fmt(tmrw.open)}"
        return false to "Fermé"
    }
}
