// ListActivity und ProgressDialog wie bisher
@file:Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")

package de.joerg_ruedenauer.dsa.reise

import android.app.ListActivity
import android.app.ProgressDialog
import android.app.SearchManager
import android.content.Intent
import android.database.Cursor
import android.os.Bundle
import android.provider.SearchRecentSuggestions
import android.view.View
import android.widget.ListView
import android.widget.SimpleCursorAdapter
import android.widget.TextView
import de.joerg_ruedenauer.dsa.reise.dates.Date
import de.joerg_ruedenauer.dsa.reise.dates.DateCalc
import de.joerg_ruedenauer.dsa.reise.events.Events
import de.joerg_ruedenauer.dsa.util.applySystemBarInsets

/**
 * Suche in den Ereignissen. Bei genau einem Treffer wird direkt zu dessen Datum gesprungen,
 * bei mehreren erscheint eine Liste.
 */
class SearchResultActivity : ListActivity(), Events.IEventsConsumer, Events.ISearchResultHandler {

    private var query: String? = null
    private var progressDialog: ProgressDialog? = null
    private var cursor: Cursor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Events.createInstance(this, this, true)
        handleIntent(intent)
    }

    override fun onContentChanged() {
        super.onContentChanged()
        applySystemBarInsets()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Events.createInstance(this, this, false)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent) {
        if (intent.action != Intent.ACTION_SEARCH) {
            finish()
            return
        }
        val query = intent.getStringExtra(SearchManager.QUERY).orEmpty()
        SearchRecentSuggestions(this, SuggestionProvider.AUTHORITY, SuggestionProvider.MODE).saveRecentQuery(query, null)
        this.query = query
        progressDialog = ProgressDialog.show(this, "", "Suche Ereignisse ...", true)
        if (Events.getInstance()?.isReady == true) doSearch()
    }

    private fun doSearch() {
        val query = query ?: return
        Events.getInstance()?.findEvents(query, this)
    }

    override fun searchFinished(results: Cursor?) {
        progressDialog?.dismiss()
        progressDialog = null
        when {
            results == null || results.count == 0 -> {
                results?.close()
                openMainActivity(null)
                finish()
            }
            results.count == 1 -> {
                val date = getDate(results)
                results.close()
                openMainActivity(date)
                finish()
            }
            else -> showResults(results)
        }
    }

    private fun showResults(results: Cursor) {
        cursor?.close()
        cursor = results
        // Spalten: day, month, year, text, _id; oben (text1) das Datum, darunter (text2) das Ereignis
        val adapter = SimpleCursorAdapter(
            this, android.R.layout.two_line_list_item, results,
            arrayOf(Events.KEY_DAY, Events.KEY_TEXT), intArrayOf(android.R.id.text2, android.R.id.text1), 0,
        )
        adapter.viewBinder = SimpleCursorAdapter.ViewBinder { view: View, row: Cursor, columnIndex: Int ->
            when (columnIndex) {
                0 -> (view as TextView).text = row.getString(3)
                3 -> (view as TextView).text = DateCalc.formatDate(getDate(row), DateCalc.Calculations.BF)
                else -> return@ViewBinder false
            }
            true
        }
        listAdapter = adapter
    }

    override fun onStop() {
        super.onStop()
        Events.getInstance()?.resetSearchResultHandler()
    }

    override fun onListItemClick(listView: ListView, view: View, position: Int, id: Long) {
        val results = cursor ?: return
        if (results.moveToPosition(position)) openMainActivity(getDate(results))
    }

    private fun getDate(cursor: Cursor) = Date(cursor.getInt(0), cursor.getInt(1), cursor.getInt(2))

    private fun openMainActivity(date: Date?) {
        val intent = Intent(applicationContext, MainActivity::class.java)
        if (date != null) {
            intent.action = MainFragment.ACTION_GO_TO_DATE
            intent.putExtra(MainFragment.DATE_DATA_DAY, date.day)
            intent.putExtra(MainFragment.DATE_DATA_MONTH, date.month)
            intent.putExtra(MainFragment.DATE_DATA_YEAR, date.year)
        } else {
            intent.action = MainFragment.ACTION_NO_SEARCH_RESULT
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(intent)
    }

    override fun onDestroy() {
        progressDialog?.dismiss()
        cursor?.close()
        Events.destroyInstance()
        super.onDestroy()
    }

    override fun eventsRead() = doSearch()
}
