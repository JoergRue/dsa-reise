package de.joerg_ruedenauer.dsa.util

import kotlin.random.Random

object Dice {

    /** Liefert eine Zufallszahl von 0 bis zum Argument (ausschließlich); in Tests austauschbar. */
    internal var source: (Int) -> Int = { Random.nextInt(it) }

    /** Würfelt einen Wert von 1 bis [max]. */
    fun roll(max: Int): Int = source(max) + 1
}
