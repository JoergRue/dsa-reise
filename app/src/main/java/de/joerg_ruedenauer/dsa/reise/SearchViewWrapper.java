package de.joerg_ruedenauer.dsa.reise;

import android.app.SearchManager;
import android.content.ComponentName;
import android.view.MenuItem;
import android.widget.SearchView;

public class SearchViewWrapper {

	static 
	{
	    try
	    {
	        Class.forName("android.widget.SearchView");
	    }
	    catch (Exception e)
	    {
	        throw new RuntimeException(e);
	    }
	}
	public static void checkAvailable() {}

	public static void configureSearchView(MenuItem menuItem, SearchManager searchManager, ComponentName componentName)
	{
		SearchView searchView = ((SearchView)menuItem.getActionView());
		searchView.setSearchableInfo(searchManager.getSearchableInfo(componentName));
		// searchView.setIconifiedByDefault(false);
	}
}
