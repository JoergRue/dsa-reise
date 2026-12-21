// ProgressDialog: einfache modale Wartemeldung wie im übrigen alten UI
@file:Suppress("DEPRECATION")

package de.joerg_ruedenauer.dsa.reise.traveltimes

import android.app.Activity
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.core.content.IntentCompat
import de.joerg_ruedenauer.dsa.reise.avesmaps.AvesmapsCancelledException
import de.joerg_ruedenauer.dsa.reise.avesmaps.AvesmapsClient
import de.joerg_ruedenauer.dsa.reise.avesmaps.AvesmapsException
import de.joerg_ruedenauer.dsa.reise.avesmaps.Messages
import de.joerg_ruedenauer.dsa.reise.avesmaps.NoRoute
import de.joerg_ruedenauer.dsa.reise.avesmaps.Route
import de.joerg_ruedenauer.dsa.reise.avesmaps.RouteAnswer
import de.joerg_ruedenauer.dsa.reise.avesmaps.RoutePreferences
import de.joerg_ruedenauer.dsa.reise.avesmaps.Wegart
import de.joerg_ruedenauer.dsa.reise.avesmaps.routeToStages
import de.joerg_ruedenauer.dsa.util.applySystemBarInsets
import de.joerg_ruedenauer.dsa.util.defaultPreferences
import dsa.suite.reise.R
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Eingabe von Start, Ziel und Entfernung einer Etappe. Die Orte werden aus der eingebauten
 * Ortsliste vorgeschlagen; bleibt die Entfernung leer, wird sie für bekannte Orte aus [Distances]
 * bestimmt. Alternativ sucht avesmaps.de eine Route, die dann als eine oder mehrere Etappen
 * übernommen wird.
 */
class DistancesActivity : Activity() {

    private lateinit var startTextView: AutoCompleteTextView
    private lateinit var endTextView: AutoCompleteTextView
    private lateinit var distanceText: EditText

    private var progressDialog: ProgressDialog? = null
    private var searchCancelled: AtomicBoolean? = null

    /** Von avesmaps.de berechnete Etappen und die Eingaben (Start, Ziel), für die sie gelten. */
    private var routeStages: List<Stage>? = null
    private var routeQuery: Pair<String, String>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.distances)
        applySystemBarInsets()

        startTextView = findViewById(R.id.startPointTextView)
        endTextView = findViewById(R.id.endpointTextView)
        distanceText = findViewById(R.id.distanceEdit)
        findViewById<Button>(R.id.avesmapsButton).setOnClickListener { searchRoute() }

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

    override fun onDestroy() {
        searchCancelled?.set(true)
        dismissProgress()
        super.onDestroy()
    }

    private fun dismissProgress() {
        progressDialog?.dismiss()
        progressDialog = null
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_SHORT).show()

    private fun isAlive() = !isFinishing && !isDestroyed

    /** Längere Meldungen (Fehler, Hinweise) als Dialog, da Toasts nach zwei Zeilen abgeschnitten werden. */
    private fun showMessage(text: String) {
        AlertDialog.Builder(this).setMessage(text).setPositiveButton(R.string.ok, null).show()
    }

    /** Sucht die Route über avesmaps.de im Hintergrund; das Ergebnis füllt die Entfernung. */
    private fun searchRoute() {
        if (!checkPoints()) return
        val prefs = defaultPreferences()
        val ways = buildSet {
            if (prefs.getBoolean("allow_land", true)) add(Wegart.Land)
            if (prefs.getBoolean("allow_river", true)) add(Wegart.Fluss)
            if (prefs.getBoolean("allow_sea", true)) add(Wegart.See)
        }
        if (ways.isEmpty()) return showMessage(Messages.NO_WAYS_ALLOWED)
        val routePrefs = RoutePreferences(
            landMode = Times.TravelMode.entries.getOrElse(prefs.getString("land_movement", "0")!!.toIntOrNull() ?: 0) {
                Times.TravelMode.Fussmarsch
            },
            riverVehicle = prefs.getString("river_movement", "0")!!.toIntOrNull() ?: 0,
            seaVehicle = prefs.getString("sea_movement", "0")!!.toIntOrNull() ?: 0,
        )
        val from = startTextView.text.toString().trim()
        val to = endTextView.text.toString().trim()
        val cancelled = AtomicBoolean(false)
        searchCancelled = cancelled
        val dialog = ProgressDialog.show(this, "", "Suche Route bei avesmaps.de ...", true, true) { cancelled.set(true) }
        progressDialog = dialog

        val client = AvesmapsClient(AvesmapsClient.userAgent(versionName()))
        EXECUTOR.execute {
            val result: Result<RouteAnswer> = try {
                Result.success(
                    client.getRoute(
                        from, to, ways,
                        onWait = { seconds -> runOnUiThread { if (isAlive()) dialog.setMessage(Messages.waiting(seconds)) } },
                        isCancelled = { cancelled.get() },
                    ),
                )
            } catch (e: AvesmapsException) {
                Result.failure(e)
            } catch (e: AvesmapsCancelledException) {
                Result.failure(e)
            }
            runOnUiThread {
                if (!isAlive() || cancelled.get()) return@runOnUiThread
                dismissProgress()
                routeFound(result, from, to, routePrefs)
            }
        }
    }

    private fun routeFound(result: Result<RouteAnswer>, from: String, to: String, prefs: RoutePreferences) {
        val answer = result.getOrElse { error ->
            if (error is AvesmapsException) showMessage(error.message)
            return
        }
        when (answer) {
            is NoRoute -> showMessage(Messages.noRoute(answer))
            is Route -> {
                val stages = routeToStages(answer, prefs) { Stages.nextId.also { Stages.nextId = it + 1 } }
                routeStages = stages
                routeQuery = from to to
                distanceText.setText(stages.sumOf { it.miles }.toString())
                val summary = if (stages.size == 1) "Route gefunden: 1 Etappe" else "Route gefunden: ${stages.size} Etappen"
                val hints = Messages.hints(answer)
                if (hints.isEmpty()) toast(summary) else showMessage((listOf("$summary.") + hints).joinToString("\n"))
            }
        }
    }

    private fun versionName(): String? = try {
        packageManager.getPackageInfo(packageName, 0).versionName
    } catch (_: Exception) {
        null
    }

    private fun checkPoints(): Boolean {
        if (startTextView.text.isNullOrBlank()) {
            toast("Bitte einen Startpunkt eingeben")
            return false
        }
        if (endTextView.text.isNullOrBlank()) {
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
        val start = startTextView.text.toString().trim()
        val end = endTextView.text.toString().trim()
        val distance = distanceText.text?.toString()?.toIntOrNull() ?: 0
        val stages = routeStages
        val intent = Intent()
        if (stages != null && stages.isNotEmpty() && routeQuery == (start to end) && distance == stages.sumOf { it.miles }) {
            // berechnete Route verwenden (Start, Ziel und Entfernung unverändert)
            intent.putExtra(HAS_STAGES, true)
            intent.putExtra(STAGES, ArrayList(stages))
        } else {
            intent.putExtra(HAS_STAGES, false)
            intent.putExtra(START_POINT, start)
            intent.putExtra(END_POINT, end)
            intent.putExtra(DISTANCE, distance)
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
