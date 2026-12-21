package de.joerg_ruedenauer.dsa.reise.traveltimes

import android.content.Intent
import android.os.Bundle
import de.joerg_ruedenauer.dsa.reise.ActivityBase
import de.joerg_ruedenauer.dsa.reise.MainActivity
import de.joerg_ruedenauer.dsa.reise.MainFragment
import de.joerg_ruedenauer.dsa.reise.groups.GroupStorage
import dsa.suite.reise.R

/** Ansicht Reisezeiten; auf großen Bildschirmen zusammen mit der Etappenliste. */
class TimesActivity : ActivityBase() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GroupStorage.readGroups(getSharedPreferences(GroupStorage.PREFS_NAME, MODE_PRIVATE))
        StageStorage.readStages(getSharedPreferences(StageStorage.PREFS_NAME, MODE_PRIVATE), getPreferences(MODE_PRIVATE))
        initEvents()
        setContentView(R.layout.traveltimes_activity)
        registerGestures()
        initViewButtons()
    }

    override fun switchToPart(part: Int) {
        if (part != TIMES_VIEW) switchToMainActivity(part)
    }

    override fun switchBackward() = switchToMainActivity(CALENDAR_VIEW)

    override fun switchForward() = Unit

    private fun switchToMainActivity(view: Int) {
        startActivity(Intent(baseContext, MainActivity::class.java).putExtra(MainFragment.VIEW_TO_SHOW, view))
        finish()
    }

    override fun eventsRead() {
        (supportFragmentManager.findFragmentById(R.id.times_fragment) as? TimesFragment)?.eventsRead()
    }
}
