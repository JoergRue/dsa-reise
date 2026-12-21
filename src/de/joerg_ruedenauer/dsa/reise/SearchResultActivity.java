package de.joerg_ruedenauer.dsa.reise;

import de.joerg_ruedenauer.dsa.reise.dates.Date;
import de.joerg_ruedenauer.dsa.reise.dates.DateCalc;
import de.joerg_ruedenauer.dsa.reise.events.Events;
import de.joerg_ruedenauer.dsa.reise.events.Events.IEventsConsumer;
import de.joerg_ruedenauer.dsa.reise.events.Events.ISearchResultHandler;
import android.R;
import android.app.ListActivity;
import android.app.ProgressDialog;
import android.app.SearchManager;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.SearchRecentSuggestions;
//import android.text.TextPaint;
import android.view.View;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.SimpleCursorAdapter.ViewBinder;
import android.widget.TextView;

public class SearchResultActivity extends ListActivity implements IEventsConsumer, ISearchResultHandler {
	
	private String mQuery;
	private ProgressDialog mProgressDialog;

	/** Called when the activity is first created. */
	@Override
	public void onCreate(Bundle savedInstanceState) {
	    super.onCreate(savedInstanceState);
	
	    Events.createInstance(this, this, true);
	    handleIntent(getIntent());
	}
	
	protected void onNewIntent(Intent intent) {
		Events.createInstance(this, this, false);
	    setIntent(intent);
	    handleIntent(intent);
	}

	private void handleIntent(Intent intent) {
	    if (Intent.ACTION_SEARCH.equals(intent.getAction())) {
		      String query = intent.getStringExtra(SearchManager.QUERY);
		      SearchRecentSuggestions suggestions = new SearchRecentSuggestions(this,
		                SuggestionProvider.AUTHORITY, SuggestionProvider.MODE);
		      suggestions.saveRecentQuery(query, null);
		      mQuery = query;
	    	  mProgressDialog = ProgressDialog.show(this, "", "Suche Ereignisse ...", true);
	    	  if (Events.getInstance().isReady()) {
		    	  doSearch();
		      }
	    }
	    else {
	    	finish();
	    }
	}

	private void doSearch() {
		Events.getInstance().findEvents(mQuery, this);
	}
	
	public void searchFinished(Cursor results) {
		if (results == null || results.getCount() == 0) {
			if (results != null)
				results.close();
			openMainActivity(null);
			finish();
		}
		else if (results.getCount() == 1) {
			Date date = getDate(results);
			results.close();
			openMainActivity(date);
			finish();
		}
		else {
			String[] from = { Events.KEY_DAY, Events.KEY_TEXT };
			int[] to = { R.id.text2, R.id.text1 };
			this.startManagingCursor(results);
			SimpleCursorAdapter adapter = new SimpleCursorAdapter(this, R.layout.two_line_list_item, results, from, to);
			adapter.setViewBinder(new ViewBinder() {
				public boolean setViewValue(View view, Cursor cursor, int columnIndex) {
					if (columnIndex == 0) {
						TextView textView = (TextView)view;
						String text = cursor.getString(3);
						//text = fitTextToView(textView, text);
						textView.setText(text);
						return true;
					}
					else if (columnIndex == 3) {
						Date date = getDate(cursor);
						((TextView)view).setText(DateCalc.formatDate(date, DateCalc.Calculations.BF));
						return true;
					}
					else 
						return false;
				}
			});
			setListAdapter(adapter);
		}
		mProgressDialog.dismiss();
	}
	
	protected void onStop() {
		super.onStop();
		Events.getInstance().resetSearchResultHandler();
	}
	
	protected void onListItemClick(ListView view, View v, int position, long id) {
		Cursor cursor = ((SimpleCursorAdapter)getListView().getAdapter()).getCursor();
		if (cursor.moveToPosition(position)) {
			openMainActivity(getDate(cursor));
		}
	}
	
	private Date getDate(Cursor cursor) {
		return new Date(cursor.getInt(0), cursor.getInt(1), cursor.getInt(2));
	}
	
	private void openMainActivity(Date date) {
		Intent intent = new Intent(getApplicationContext(), MainActivity.class);
		if (date != null) {
			intent.setAction(MainFragment.ACTION_GO_TO_DATE);
			intent.putExtra(MainFragment.DATE_DATA_DAY, date.getDay());
			intent.putExtra(MainFragment.DATE_DATA_MONTH, date.getMonth());
			intent.putExtra(MainFragment.DATE_DATA_YEAR, date.getYear());
		}
		else {
			intent.setAction(MainFragment.ACTION_NO_SEARCH_RESULT);
		}
		intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
		startActivity(intent);
	}

    protected void onDestroy() {
		Events.destroyInstance();
    	super.onDestroy();
    }

	@Override
	public void eventsRead() {
		doSearch();
	}

	/*
	private String fitTextToView(TextView textView, String text) {
		int width = textView.getWidth();
		TextPaint paint = textView.getPaint();
		if (paint.measureText(text) >= width) {
			int firstIndex = text.indexOf(mQuery);
			if (firstIndex == -1)
				firstIndex = 0;
			int lastIndex = firstIndex + mQuery.length();
			if (lastIndex > text.length())
				lastIndex = text.length();
			String testText = shortenText(text, firstIndex, lastIndex);
			if (paint.measureText(testText) >= width) {
				do {
					--lastIndex;
					if (firstIndex < lastIndex) {
						testText = shortenText(text, firstIndex, lastIndex);
					}
					else break;
				}
				while (paint.measureText(testText) >= width);
				return testText;
			}
			else {
				String oldText = text;
				boolean left = (firstIndex > 0);
				do {
					if (left) {
						--firstIndex;
						left = false;
					}
					else {
						++lastIndex;
						left = (firstIndex > 0);
					}
					if (lastIndex == text.length())
						break;
					oldText = testText;
					testText = shortenText(text, firstIndex, lastIndex);
				}
				while (paint.measureText(testText) < width);
				return oldText;
			}
		}
		else
			return text;
	}
	

	private String shortenText(String text, int firstIndex, int lastIndex) {
		String testText = text.substring(firstIndex, lastIndex);
		if (firstIndex > 0)
			testText = "..." + testText;
		if (lastIndex < text.length())
			testText = testText + "...";
		return testText;
	}
	*/
}
