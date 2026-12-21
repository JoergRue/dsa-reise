package de.joerg_ruedenauer.dsa.reise

import android.content.SearchRecentSuggestionsProvider

/** Speichert die letzten Suchbegriffe als Vorschläge für die Ereignissuche. */
class SuggestionProvider : SearchRecentSuggestionsProvider() {

    init {
        setupSuggestions(AUTHORITY, MODE)
    }

    companion object {
        const val AUTHORITY = "de.joerg_ruedenauer.dsa.reise.SuggestionProvider"
        const val MODE = DATABASE_MODE_QUERIES
    }
}
