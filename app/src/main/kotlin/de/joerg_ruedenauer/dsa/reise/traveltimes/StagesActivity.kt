package de.joerg_ruedenauer.dsa.reise.traveltimes

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import de.joerg_ruedenauer.dsa.reise.groups.GroupStorage
import de.joerg_ruedenauer.dsa.util.applySystemBarInsets
import dsa.suite.reise.R

/** Etappenliste auf kleinen Bildschirmen (auf großen ist sie Teil von [TimesActivity]). */
class StagesActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GroupStorage.readGroups(getSharedPreferences(GroupStorage.PREFS_NAME, MODE_PRIVATE))
        // Die alten Einstellungen (vor den Etappen) lagen in den Preferences der TimesActivity
        StageStorage.readStages(
            getSharedPreferences(StageStorage.PREFS_NAME, MODE_PRIVATE),
            getSharedPreferences(TimesActivity::class.java.name, MODE_PRIVATE),
        )
        setContentView(R.layout.stages_activity)
        applySystemBarInsets()
    }
}
