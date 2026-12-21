package de.joerg_ruedenauer.dsa.util

import android.content.Context
import android.content.SharedPreferences

/**
 * Die Standard-Einstellungen der App (dieselbe Datei wie `PreferenceManager.getDefaultSharedPreferences`,
 * ohne die veraltete Klasse zu benötigen). Hier speichert der Einstellungsbildschirm.
 */
fun Context.defaultPreferences(): SharedPreferences =
    getSharedPreferences("${packageName}_preferences", Context.MODE_PRIVATE)
