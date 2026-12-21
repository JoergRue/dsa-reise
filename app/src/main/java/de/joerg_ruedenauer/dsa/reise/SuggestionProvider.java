package de.joerg_ruedenauer.dsa.reise;

import android.content.SearchRecentSuggestionsProvider;

public class SuggestionProvider extends SearchRecentSuggestionsProvider {

	public final static String AUTHORITY = "de.joerg_ruedenauer.dsa.reise.SuggestionProvider";
	public final static int MODE = DATABASE_MODE_QUERIES;
	
	public SuggestionProvider() {
		setupSuggestions(AUTHORITY, MODE);
	}
}
