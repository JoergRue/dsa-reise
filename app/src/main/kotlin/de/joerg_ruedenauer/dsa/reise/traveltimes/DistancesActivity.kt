// ProgressDialog: einfache modale Wartemeldung wie bisher
@file:Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")

package de.joerg_ruedenauer.dsa.reise.traveltimes

import android.app.Activity
import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.core.content.IntentCompat
import de.joerg_ruedenauer.dsa.reise.avespfade.KnownPoints
import de.joerg_ruedenauer.dsa.reise.avespfade.Options
import de.joerg_ruedenauer.dsa.reise.avespfade.Service
import de.joerg_ruedenauer.dsa.util.applySystemBarInsets
import de.joerg_ruedenauer.dsa.util.defaultPreferences
import dsa.suite.reise.R
import java.util.concurrent.Executors

/**
 * Eingabe von Start, Ziel und Entfernung einer Etappe. Die Entfernung kann leer bleiben (dann
 * wird sie für bekannte Orte aus [Distances] bestimmt) oder über avespfade.de als Route mit
 * mehreren Etappen berechnet werden.
 */
class DistancesActivity : Activity() {

    private lateinit var startTextView: AutoCompleteTextView
    private lateinit var endTextView: AutoCompleteTextView
    private lateinit var distanceText: EditText
    private lateinit var avesPfadeButton: ImageButton

    private var travelMode = Times.TravelMode.Fussmarsch
    private var progressDialog: ProgressDialog? = null

    /** Von avespfade.de berechnete Etappen für die aktuelle Eingabe. */
    private var routeStages: List<Stage>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.distances)
        applySystemBarInsets()

        startTextView = findViewById(R.id.startPointTextView)
        endTextView = findViewById(R.id.endpointTextView)
        distanceText = findViewById(R.id.distanceEdit)
        avesPfadeButton = findViewById(R.id.avesPfadeButton)
        avesPfadeButton.setOnClickListener { callAvesPfade() }

        travelMode = Times.TravelMode.entries.getOrElse(intent.getIntExtra(MOVEMENT_TYPE, 0)) { Times.TravelMode.Fussmarsch }

        if (KnownPoints.knownPoints == null) {
            avesPfadeButton.isEnabled = false
            progressDialog = ProgressDialog.show(this, "", "Hole Orte von avespfade.de ...", true)
            runInBackground({ Service.getKnownPoints() }) { points ->
                dismissProgress()
                if (points != null) KnownPoints.setKnownPoints(points)
                pointsRetrieved()
            }
        } else {
            pointsRetrieved()
        }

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

    override fun onDestroy() {
        dismissProgress()
        super.onDestroy()
    }

    /** Führt [work] im Hintergrund aus und [onDone] danach im UI-Thread, sofern die Activity noch lebt. */
    private fun <T> runInBackground(work: () -> T, onDone: (T) -> Unit) {
        EXECUTOR.execute {
            val result = work()
            runOnUiThread { if (!isFinishing && !isDestroyed) onDone(result) }
        }
    }

    private fun dismissProgress() {
        progressDialog?.dismiss()
        progressDialog = null
    }

    private fun toast(text: String, duration: Int = Toast.LENGTH_SHORT) = Toast.makeText(this, text, duration).show()

    /** Ortsvorschläge: von avespfade.de oder, falls nicht erreichbar, die eingebaute Ortsliste. */
    private fun pointsRetrieved() {
        var points = KnownPoints.knownPoints
        if (points == null) {
            toast("Fehler: ${Service.takeLastError()}", Toast.LENGTH_LONG)
            points = Distances.getPoints(travelMode)
            avesPfadeButton.isEnabled = false
        } else {
            avesPfadeButton.isEnabled = true
        }
        startTextView.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, points))
        endTextView.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, points))
    }

    /** Geschwindigkeiten (Meilen je Stunde bei 10 Stunden am Tag) aus den Einstellungen. */
    private fun getAvesPfadeOptions(): Options {
        val prefs = defaultPreferences()
        val times = Times()
        times.travelMode = Times.TravelMode.entries[prefs.getString("land_movement", "0")!!.toInt()]
        times.terrain = 0 // eben, offen
        times.way = 1 // normale Straße
        val landSpeed = times.milesPerDay / 10.0
        times.travelMode = Times.TravelMode.Schiff
        times.terrain = 0 // Fluss
        times.way = prefs.getString("river_movement", "0")!!.toInt()
        val riverSpeed = times.milesPerDay / 10.0
        times.terrain = 1 // Meer
        times.way = prefs.getString("sea_movement", "0")!!.toInt()
        val seaSpeed = times.milesPerDay / 10.0
        return Options(
            landSpeed = landSpeed,
            riverSpeed = riverSpeed,
            seaSpeed = seaSpeed,
            useLand = prefs.getBoolean("allow_land", true),
            useRiver = prefs.getBoolean("allow_river", true),
            useSea = prefs.getBoolean("allow_sea", true),
        )
    }

    private fun callAvesPfade() {
        if (!checkPoints()) return
        val point1 = KnownPoints.getPointId(startTextView.text.toString())
        if (point1 == -1) return toast("Unbekannter Startpunkt")
        val point2 = KnownPoints.getPointId(endTextView.text.toString())
        if (point2 == -1) return toast("Unbekannter Endpunkt")

        val options = getAvesPfadeOptions()
        val context = applicationContext
        progressDialog = ProgressDialog.show(this, "", "Hole Route von avespfade.de ...", true)
        runInBackground({ Service.getRoute(point1, point2, options, context) }) { stages ->
            dismissProgress()
            if (!stages.isNullOrEmpty()) {
                toast("Route hat ${stages.size} Etappen")
                distanceText.setText(stages.sumOf { it.miles }.toString())
                routeStages = stages
            } else {
                toast("Fehler: ${Service.takeLastError()}", Toast.LENGTH_LONG)
            }
        }
    }

    private fun checkPoints(): Boolean {
        if (startTextView.text.isNullOrEmpty()) {
            toast("Bitte einen Startpunkt eingeben")
            return false
        }
        if (endTextView.text.isNullOrEmpty()) {
            toast("Bitte einen Endpunkt eingeben")
            return false
        }
        return true
    }

    private fun checkData(): Boolean {
        if (!checkPoints()) return false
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
        val start = startTextView.text.toString()
        val end = endTextView.text.toString()
        val stages = routeStages
        val intent = Intent()
        if (stages != null && stages.isNotEmpty() && stages.first().start == start && stages.last().end == end) {
            // berechnete Route verwenden
            intent.putExtra(HAS_STAGES, true)
            intent.putExtra(STAGES, ArrayList(stages))
        } else {
            intent.putExtra(HAS_STAGES, false)
            intent.putExtra(START_POINT, start)
            intent.putExtra(END_POINT, end)
            intent.putExtra(DISTANCE, distanceText.text?.toString()?.toIntOrNull() ?: 0)
        }
        setResult(RESULT_OK, intent)
    }

    companion object {
        const val MOVEMENT_TYPE = "MovementType"
        const val START_POINT = "StartPoint"
        const val END_POINT = "EndPoint"
        const val DISTANCE = "Distance"
        const val HAS_STAGES = "HasStages"
        const val STAGES = "Stages"

        private val EXECUTOR = Executors.newSingleThreadExecutor()

        /** Die berechneten Etappen aus einem Ergebnis, oder null, wenn nur Start/Ziel/Entfernung geliefert wurden. */
        fun getStages(data: Intent): List<Stage>? {
            if (!data.getBooleanExtra(HAS_STAGES, false)) return null
            val stages = IntentCompat.getSerializableExtra(data, STAGES, ArrayList::class.java) ?: return null
            return stages.filterIsInstance<Stage>().ifEmpty { null }
        }
    }
}
