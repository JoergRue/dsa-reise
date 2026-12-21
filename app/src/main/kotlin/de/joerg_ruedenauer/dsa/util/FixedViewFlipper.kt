package de.joerg_ruedenauer.dsa.util

import android.content.Context
import android.util.AttributeSet
import android.widget.ViewFlipper

/** ViewFlipper, der einen bekannten Absturz beim Entfernen aus dem Fenster abfängt. */
class FixedViewFlipper @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : ViewFlipper(context, attrs) {

    override fun onDetachedFromWindow() {
        try {
            super.onDetachedFromWindow()
        } catch (_: IllegalArgumentException) {
            stopFlipping()
        }
    }
}
