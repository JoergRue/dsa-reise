package de.joerg_ruedenauer.dsa.reise

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import de.joerg_ruedenauer.dsa.reise.groups.GroupStorage
import de.joerg_ruedenauer.dsa.reise.traveltimes.TimesActivity
import dsa.suite.reise.R

/** Hauptbildschirm mit den Ansichten Ereignisse, Wetter und Kalender (in [MainFragment]). */
class MainActivity : ActivityBase() {

    private val mainFragment: MainFragment
        get() = supportFragmentManager.findFragmentById(R.id.main_fragment) as MainFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GroupStorage.readGroups(getSharedPreferences(GroupStorage.PREFS_NAME, MODE_PRIVATE))
        initEvents()
        setContentView(R.layout.main_activity)
        registerGestures()
        initViewButtons()
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!goBackInHistory()) {
                    // kein früheres Datum mehr: normales Zurück (App verlassen)
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                    isEnabled = true
                }
            }
        })
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        mainFragment.handleIntent(intent)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        mainFragment.setListen(false)
        super.onRestoreInstanceState(savedInstanceState)
        mainFragment.setListen(true)
    }

    override fun switchToPart(part: Int) {
        if (part == TIMES_VIEW) switchToTimesActivity() else mainFragment.switchToView(part)
    }

    fun switchToTimesActivity() {
        startActivity(Intent(baseContext, TimesActivity::class.java))
        finish()
    }

    /** Springt zum vorigen Datum im Verlauf; false, wenn es keines gibt. */
    private fun goBackInHistory(): Boolean {
        if (!State.historyBack()) return false
        mainFragment.updateDateInputs(State.inputCalc, State.date)
        State.lastWeather?.let {
            State.weather = it
            State.lastWeather = null
        }
        saveDate()
        mainFragment.dateChanged()
        return true
    }

    override fun switchForward() = mainFragment.switchForward()

    override fun switchBackward() = mainFragment.switchBackward()

    override fun eventsRead() = mainFragment.eventsRead()

    override fun climateRuleSelected(item: Int) = mainFragment.climateRuleSelected(item)
}
