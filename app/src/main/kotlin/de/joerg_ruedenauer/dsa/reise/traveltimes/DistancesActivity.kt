package de.joerg_ruedenauer.dsa.reise.traveltimes

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import de.joerg_ruedenauer.dsa.util.applySystemBarInsets
import dsa.suite.reise.R

/**
 * Eingabe von Start, Ziel und Entfernung einer Etappe. Die Orte werden aus der eingebauten
 * Ortsliste vorgeschlagen; bleibt die Entfernung leer, wird sie für bekannte Orte aus [Distances]
 * bestimmt.
 *
 * Die frühere Routenberechnung über avespfade.de ist entfernt (Dienst abgeschaltet); der Knopf
 * dafür ist im Layout nur ausgeblendet (`avesPfadeButton`).
 */
class DistancesActivity : Activity() {

    private lateinit var startTextView: AutoCompleteTextView
    private lateinit var endTextView: AutoCompleteTextView
    private lateinit var distanceText: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.distances)
        applySystemBarInsets()

        startTextView = findViewById(R.id.startPointTextView)
        endTextView = findViewById(R.id.endpointTextView)
        distanceText = findViewById(R.id.distanceEdit)

        val travelMode = Times.TravelMode.entries.getOrElse(intent.getIntExtra(MOVEMENT_TYPE, 0)) { Times.TravelMode.Fussmarsch }
        val points = Distances.getPoints(travelMode)
        startTextView.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, points))
        endTextView.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, points))

        startTextView.setText(intent.getStringExtra(START_POINT))
        endTextView.setText(intent.getStringExtra(END_POINT))
        val distance = intent.getIntExtra(DISTANCE, 0)
        if (distance != 0) distanceText.setText(distance.toString())

        findViewById<Button>(R.id.cancelButton).setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
        findViewById<Button>(R.id.okButton).setOnClickListener {
            if (checkData()) {
                setOkResult()
                finish()
            }
        }
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_SHORT).show()

    private fun checkData(): Boolean {
        if (startTextView.text.isNullOrEmpty()) {
            toast("Bitte einen Startpunkt eingeben")
            return false
        }
        if (endTextView.text.isNullOrEmpty()) {
            toast("Bitte einen Endpunkt eingeben")
            return false
        }
        val distText = distanceText.text?.toString().orEmpty()
        if (distText.isEmpty()) return true
        val distance = distText.toIntOrNull()
        if (distance == null || distance < 0) {
            toast("Die Distanz muss eine positive ganze Zahl sein")
            return false
        }
        return true
    }

    private fun setOkResult() {
        val intent = Intent()
            .putExtra(START_POINT, startTextView.text.toString())
            .putExtra(END_POINT, endTextView.text.toString())
            .putExtra(DISTANCE, distanceText.text?.toString()?.toIntOrNull() ?: 0)
        setResult(RESULT_OK, intent)
    }

    companion object {
        const val MOVEMENT_TYPE = "MovementType"
        const val START_POINT = "StartPoint"
        const val END_POINT = "EndPoint"
        const val DISTANCE = "Distance"
    }
}
