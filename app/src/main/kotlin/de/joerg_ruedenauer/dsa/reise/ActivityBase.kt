package de.joerg_ruedenauer.dsa.reise

import android.app.Dialog
import android.app.SearchManager
import android.app.backup.BackupManager
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.SharedPreferences
import android.gesture.GestureLibraries
import android.gesture.GestureOverlayView
import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.ImageButton
import android.widget.SearchView
import android.widget.Toast
import androidx.core.net.toUri
import androidx.fragment.app.FragmentActivity
import de.joerg_ruedenauer.dsa.reise.events.Events
import de.joerg_ruedenauer.dsa.reise.groups.Groups
import de.joerg_ruedenauer.dsa.reise.weather.Climate
import de.joerg_ruedenauer.dsa.util.applySystemBarInsets
import de.joerg_ruedenauer.dsa.util.defaultPreferences
import dsa.suite.reise.R

/**
 * Gemeinsame Basis von [MainActivity] und [de.joerg_ruedenauer.dsa.reise.traveltimes.TimesActivity]:
 * Umschalten zwischen den Ansichten, Optionsmenü, Wischgesten, Speichern von Datum und Wetter.
 */
abstract class ActivityBase :
    FragmentActivity(),
    Events.IEventsConsumer,
    SharedPreferences.OnSharedPreferenceChangeListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        defaultPreferences().registerOnSharedPreferenceChangeListener(this)
    }

    override fun onContentChanged() {
        super.onContentChanged()
        applySystemBarInsets()
    }

    protected fun initEvents() {
        Events.createInstance(this, this, true)
    }

    override fun onDestroy() {
        defaultPreferences().unregisterOnSharedPreferenceChangeListener(this)
        Events.destroyInstance()
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        Events.createInstance(this, this, false)
    }

    protected fun initViewButtons() {
        findViewById<ImageButton?>(R.id.calendarButton)?.setOnClickListener { switchToPart(CALENDAR_VIEW) }
        findViewById<ImageButton?>(R.id.weatherButton)?.setOnClickListener { switchToPart(WEATHER_VIEW) }
        findViewById<ImageButton?>(R.id.eventsButton)?.setOnClickListener { switchToPart(EVENTS_VIEW) }
        findViewById<ImageButton?>(R.id.timesButton)?.setOnClickListener { switchToPart(TIMES_VIEW) }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.optionsmenu, menu)
        val searchView = menu.findItem(R.id.searchMenuItem)?.actionView as? SearchView
        val searchManager = getSystemService(SEARCH_SERVICE) as SearchManager
        searchView?.setSearchableInfo(searchManager.getSearchableInfo(componentName))
        return true
    }

    protected abstract fun switchToPart(part: Int)
    protected abstract fun switchForward()
    protected abstract fun switchBackward()

    /** Wischen nach links/rechts schaltet zur nächsten/vorigen Ansicht. */
    protected fun registerGestures() {
        val gestureLibrary = GestureLibraries.fromRawResource(this, R.raw.gestures)
        gestureLibrary.load()
        val overlay = findViewById<GestureOverlayView>(R.id.gestureOverlayView1) ?: return
        overlay.uncertainGestureColor = Color.TRANSPARENT
        overlay.gestureColor = Color.TRANSPARENT
        overlay.addOnGesturePerformedListener { _, gesture ->
            val prediction = gestureLibrary.recognize(gesture).firstOrNull { it.score > 1.0 }
            when (prediction?.name) {
                "swipe_left" -> switchForward()
                "swipe_right" -> switchBackward()
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            // Ansichts-Einträge gibt es nur im Menü für sehr große Bildschirme
            R.id.eventsMenuItem -> switchToPart(EVENTS_VIEW)
            R.id.weatherMenuItem -> switchToPart(WEATHER_VIEW)
            R.id.calendarMenuItem -> switchToPart(CALENDAR_VIEW)
            R.id.timesMenuItem -> switchToPart(TIMES_VIEW)
            R.id.aboutMenuItem -> showAboutDialog()
            R.id.privacyMenuItem -> openPrivacyPolicy()
            R.id.searchMenuItem -> onSearchRequested()
            R.id.exitMenuItem -> finish()
            R.id.prefsMenuItem -> startActivity(Intent(this, SettingsActivity::class.java))
            R.id.groupsMenuItem -> startActivity(Intent(this, GroupActivity::class.java))
        }
        return super.onOptionsItemSelected(item)
    }

    /** Öffnet die Datenschutzerklärung im Browser (die App selbst hat keinen Internetzugriff). */
    private fun openPrivacyPolicy() {
        val intent = Intent(Intent.ACTION_VIEW, getString(R.string.privacy_url).toUri())
            .addCategory(Intent.CATEGORY_BROWSABLE)
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_browser, Toast.LENGTH_LONG).show()
        }
    }

    private fun showAboutDialog() {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.about)
        dialog.setTitle(R.string.app_name)
        dialog.findViewById<Button>(R.id.okButton).setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    protected open fun climateRuleSelected(item: Int) = Unit

    override fun onSharedPreferenceChanged(prefs: SharedPreferences, key: String?) {
        if (key == SettingsActivity.WEATHER_RULE_KEY) {
            climateRuleSelected(prefs.getString(key, "0")!!.toInt())
        }
    }

    fun saveWeather(editor: SharedPreferences.Editor) {
        val suffix = Groups.activeGroupSuffix
        editor.putBoolean(HAS_WEATHER + suffix, true)
        State.weather.save(editor, CUR_WEATHER + suffix)
        val oldWeather = State.lastWeather
        editor.putBoolean(HAS_LAST_WEATHER + suffix, oldWeather != null)
        oldWeather?.save(editor, LAST_WEATHER + suffix)
    }

    /** Speichert Datum, Eingabe-Zeitrechnung und Wetter der aktiven Gruppe. */
    fun saveDate() {
        val date = State.date
        val suffix = Groups.activeGroupSuffix
        val editor = getPreferences(MODE_PRIVATE).edit()
        editor.putInt(YEAR_PREF + suffix, date.year)
        editor.putInt(MONTH_PREF + suffix, date.month)
        editor.putInt(DAY_PREF + suffix, date.day)
        editor.putInt(DATECALC_PREF + suffix, State.inputCalc.ordinal)
        saveWeather(editor)
        editor.commit()
        requestBackup()
    }

    /** Würfelt das Wetter für den nächsten Tag aus; das bisherige wird für "zurück" gemerkt. */
    fun maybeChangeWeather() {
        val oldWeather = State.weather
        val newWeather = Climate.changeWeather(oldWeather, State.climate, State.date.month)
        if (newWeather !== oldWeather) {
            State.lastWeather = oldWeather
            State.weather = newWeather
        }
    }

    fun rerollWeather() {
        State.weather = Climate.rollWeather(State.climate, State.date.month)
    }

    fun requestBackup() {
        BackupManager(applicationContext).dataChanged()
    }

    companion object {
        const val EVENTS_VIEW = 0
        const val WEATHER_VIEW = 1
        const val CALENDAR_VIEW = 2
        const val TIMES_VIEW = 3

        // Schlüssel in den Preferences der Activity; jeweils mit Gruppen-Suffix
        const val YEAR_PREF = "Year"
        const val MONTH_PREF = "Month"
        const val DATECALC_PREF = "DateCalc"
        const val DAY_PREF = "Day"
        const val DATE_PREF = "Date"

        const val HAS_WEATHER = "HasWeather"
        const val CUR_WEATHER = "_CUR"
        const val HAS_LAST_WEATHER = "HasLastWeather"
        const val LAST_WEATHER = "_LAST"
    }
}
