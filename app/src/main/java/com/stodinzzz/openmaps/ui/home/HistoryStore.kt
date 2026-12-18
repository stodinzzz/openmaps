package com.stodinzzz.openmaps.ui.home

import android.content.Context

/** Historique des recherches (SharedPreferences, max 10 entrées, plus récent d'abord). */
class HistoryStore(context: Context) {
    private val prefs = context.getSharedPreferences("search_history", Context.MODE_PRIVATE)

    fun all(): List<String> =
        prefs.getString("queries", "")?.split("\n")?.filter { it.isNotBlank() } ?: emptyList()

    fun add(query: String) {
        val q = query.trim()
        if (q.isBlank()) return
        val list = (listOf(q) + all().filter { it != q }).take(10)
        prefs.edit().putString("queries", list.joinToString("\n")).apply()
    }

    fun remove(query: String) {
        val list = all().filter { it != query }
        prefs.edit().putString("queries", list.joinToString("\n")).apply()
    }

    fun clear() = prefs.edit().remove("queries").apply()
}
