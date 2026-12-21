package de.joerg_ruedenauer.dsa.util

import android.app.Activity
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Seit targetSdk 35 zeichnet Android Inhalte unter Status-, Navigations- und Aktionsleiste
 * (Edge-to-Edge). Setzt die Abstände der Systemleisten (und der Bildschirmtastatur) als
 * Innenabstand der Inhaltsansicht, damit nichts verdeckt wird. Die Abstände enthalten bereits
 * die Höhe der Aktionsleiste.
 *
 * Nach `setContentView` aufrufen.
 */
fun Activity.applySystemBarInsets() {
    val content = findViewById<ViewGroup>(android.R.id.content) ?: return
    val root = content.getChildAt(0) ?: return
    val left = root.paddingLeft
    val top = root.paddingTop
    val right = root.paddingRight
    val bottom = root.paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.ime(),
        )
        view.setPadding(left + bars.left, top + bars.top, right + bars.right, bottom + bars.bottom)
        WindowInsetsCompat.CONSUMED
    }
    ViewCompat.requestApplyInsets(root)
}
