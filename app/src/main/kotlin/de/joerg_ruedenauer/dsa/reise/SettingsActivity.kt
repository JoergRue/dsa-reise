// framework-Preferences: einfache Liste ohne zusätzliche Bibliothek
@file:Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")

package de.joerg_ruedenauer.dsa.reise

import android.os.Bundle
import android.preference.ListPreference
import android.preference.Preference
import android.preference.PreferenceActivity
import android.preference.PreferenceCategory
import de.joerg_ruedenauer.dsa.util.applySystemBarInsets
import de.joerg_ruedenauer.dsa.util.defaultPreferences
import dsa.suite.reise.R

/**
 * Einstellungen: Wetterregeln und Vorgaben für die Routensuche über avesmaps.de, in einer
 * einzigen Liste. Die Werte liegen in den Standard-Preferences ([defaultPreferences]).
 */
class SettingsActivity : PreferenceActivity() {

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        addPreferencesFromResource(R.xml.pref_general)
        bindSummaryToValue(findPreference(WEATHER_RULE_KEY))

        val routingHeader = PreferenceCategory(this)
        routingHeader.setTitle(R.string.pref_header_routing)
        preferenceScreen.addPreference(routingHeader)
        addPreferencesFromResource(R.xml.pref_routing)
        listOf("land_movement", "river_movement", "sea_movement").forEach { bindSummaryToValue(findPreference(it)) }
    }

    override fun onContentChanged() {
        super.onContentChanged()
        applySystemBarInsets()
    }

    /** Zeigt den gewählten Wert als Zusammenfassung unter dem Titel an und hält ihn aktuell. */
    private fun bindSummaryToValue(preference: Preference?) {
        preference ?: return
        preference.onPreferenceChangeListener = SUMMARY_UPDATER
        SUMMARY_UPDATER.onPreferenceChange(preference, defaultPreferences().getString(preference.key, ""))
    }

    companion object {
        const val WEATHER_RULE_KEY = "wetterregeln"

        private val SUMMARY_UPDATER = Preference.OnPreferenceChangeListener { preference, value ->
            val text = value.toString()
            preference.summary = if (preference is ListPreference) {
                preference.entries.getOrNull(preference.findIndexOfValue(text))
            } else {
                text
            }
            true
        }
    }
}
