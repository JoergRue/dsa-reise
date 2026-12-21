package de.joerg_ruedenauer.dsa.reise.traveltimes

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import de.joerg_ruedenauer.dsa.reise.ActivityBase
import de.joerg_ruedenauer.dsa.reise.MainActivity
import de.joerg_ruedenauer.dsa.reise.MainFragment
import de.joerg_ruedenauer.dsa.reise.State
import de.joerg_ruedenauer.dsa.reise.events.Events
import de.joerg_ruedenauer.dsa.reise.groups.Groups
import dsa.suite.reise.R
import java.util.Locale
import kotlin.math.ceil

/** Reisezeit der aktiven Etappe: Fortbewegung, Gelände, Weg, Wetter und Strecke. */
class TimesFragment : Fragment() {

    /** false, während die Eingaben programmatisch gesetzt werden. */
    private var listen = true
    private val times = Times()
    private var oldActiveGroupId = 0
    private var oldActiveStageId = 0
    private var hasAddedEventHandlers = false

    private lateinit var twWeg: TextView
    private lateinit var twWetter: TextView
    private lateinit var twZeit: TextView
    private lateinit var twMilesPerDay: TextView
    private lateinit var etStrecke: EditText
    private lateinit var spBewegung: Spinner
    private lateinit var spGelaende: Spinner
    private lateinit var spWeg: Spinner
    private lateinit var spWetter: Spinner
    private var btManageStages: Button? = null
    private lateinit var btToEvent: ImageButton

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.traveltimes, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        twWeg = view.findViewById(R.id.wegTextView)
        twWetter = view.findViewById(R.id.wetterTextView)
        twZeit = view.findViewById(R.id.durationTextView)
        twMilesPerDay = view.findViewById(R.id.milesPerDayTextView)
        spBewegung = view.findViewById(R.id.movementSpinner)
        spGelaende = view.findViewById(R.id.gelaendeSpinner)
        etStrecke = view.findViewById(R.id.strecke)
        spWeg = view.findViewById(R.id.waySpinner)
        spWetter = view.findViewById(R.id.weatherSpinner)
        btManageStages = view.findViewById(R.id.manageStagesButton) // nur auf kleinen Bildschirmen
        btToEvent = view.findViewById(R.id.toEventButton)

        btToEvent.isEnabled = Events.getInstance()?.isReady == true

        activeStageChanged()

        // erst nach dem ersten Layout, damit die initiale Auswahl keine Änderung auslöst
        spBewegung.post { addEventHandlers() }
    }

    private fun Spinner.onItemSelected(action: () -> Unit) {
        onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = guarded(action)
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    /** Führt eine Benutzeraktion aus; Änderungen an anderen Eingaben lösen dabei keine weiteren aus. */
    private inline fun guarded(action: () -> Unit) {
        if (!listen) return
        listen = false
        action()
        listen = true
    }

    private fun addEventHandlers() {
        if (hasAddedEventHandlers || view == null) return
        hasAddedEventHandlers = true
        spBewegung.onItemSelected { bewegungChanged(keepSelection = false, forceChange = false) }
        spGelaende.onItemSelected { gelaendeChanged(keepSelection = false, forceChange = false) }
        spWeg.onItemSelected { wegChanged(keepSelection = false, forceChange = false) }
        spWetter.onItemSelected { wetterChanged(keepSelection = false, forceChange = false) }
        etStrecke.doAfterTextChanged { guarded { streckeChanged(keepSelection = false) } }
        btManageStages?.setOnClickListener { startActivity(Intent(activity, StagesActivity::class.java)) }
        btToEvent.setOnClickListener { timeToEvent() }
    }

    override fun onPause() {
        super.onPause()
        oldActiveGroupId = Groups.activeGroupId
        oldActiveStageId = Stages.activeStageId
    }

    override fun onResume() {
        super.onResume()
        when {
            Groups.activeGroupId != oldActiveGroupId -> {
                StageStorage.readStages(stagePrefs(), requireActivity().getPreferences(Activity.MODE_PRIVATE))
                activeStageChanged()
            }
            Stages.activeStageId != oldActiveStageId -> activeStageChanged()
            else -> streckeChanged(keepSelection = true)
        }
    }

    private fun stagePrefs() = requireActivity().getSharedPreferences(StageStorage.PREFS_NAME, Activity.MODE_PRIVATE)

    private fun storeStages() = StageStorage.storeStages(stagePrefs().edit())

    /** Übernimmt alle Werte der (neuen) aktiven Etappe in die Eingaben. */
    fun activeStageChanged() {
        listen = false
        val stage = Stages.activeStage
        times.travelMode = stage.travelMode
        times.terrain = stage.terrain
        times.way = stage.wayOrShip
        times.weather = stage.weatherOrTool
        etStrecke.setText(stage.miles.toString())
        spBewegung.setSelection(stage.travelMode.ordinal)
        bewegungChanged(keepSelection = true, forceChange = false)
        listen = true
    }

    private fun setChoices(spinner: Spinner, choices: Array<String>, selection: Int) {
        val adapter = ArrayAdapter<CharSequence>(requireActivity(), android.R.layout.simple_spinner_item, choices)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        spinner.setSelection(selection)
    }

    // Jede Auswahl bestimmt die Wahlmöglichkeiten der folgenden; ohne keepSelection wird dort
    // der erste Eintrag gewählt.

    private fun bewegungChanged(keepSelection: Boolean, forceChange: Boolean) {
        if (!keepSelection) {
            val newValue = Times.TravelMode.entries[spBewegung.selectedItemPosition]
            if (newValue == times.travelMode && !forceChange) return
            times.travelMode = newValue
            Stages.activeStage.travelMode = newValue
            storeStages()
        }
        twWeg.text = times.wayLabel
        twWetter.text = times.weatherLabel
        setChoices(spGelaende, times.terrains, if (keepSelection) times.terrain else 0)
        gelaendeChanged(keepSelection, forceChange = true)
    }

    private fun gelaendeChanged(keepSelection: Boolean, forceChange: Boolean) {
        if (!keepSelection) {
            val newValue = spGelaende.selectedItemPosition
            if (newValue == times.terrain && !forceChange) return
            times.terrain = newValue
            Stages.activeStage.terrain = newValue
            storeStages()
        }
        setChoices(spWeg, times.ways, if (keepSelection) times.way else 0)
        wegChanged(keepSelection, forceChange = true)
    }

    private fun wegChanged(keepSelection: Boolean, forceChange: Boolean) {
        if (!keepSelection) {
            val newValue = spWeg.selectedItemPosition
            if (newValue == times.way && !forceChange) return
            times.way = newValue
            Stages.activeStage.wayOrShip = newValue
            storeStages()
        }
        setChoices(spWetter, times.weatherChoices, if (keepSelection) times.weather else 0)
        wetterChanged(keepSelection, forceChange = true)
    }

    private fun wetterChanged(keepSelection: Boolean, forceChange: Boolean) {
        if (!keepSelection) {
            val newValue = spWetter.selectedItemPosition
            if (newValue == times.weather && !forceChange) return
            times.weather = newValue
            Stages.activeStage.weatherOrTool = newValue
            storeStages()
        }
        twMilesPerDay.text = String.format(Locale.GERMAN, "%.1f", times.milesPerDay)
        streckeChanged(keepSelection)
    }

    private fun streckeChanged(keepSelection: Boolean) {
        val miles: Int
        if (!keepSelection) {
            val text = etStrecke.text?.toString().orEmpty()
            val parsed = if (text.isEmpty()) 0 else text.toIntOrNull()
            if (parsed == null) {
                Toast.makeText(requireContext(), "Bitte eine ganze Zahl eingeben!", Toast.LENGTH_SHORT).show()
            }
            miles = (parsed ?: 0).coerceAtLeast(0)
            Stages.activeStage.miles = miles
            storeStages()
        } else {
            miles = Stages.activeStage.miles
            etStrecke.setText(miles.toString())
        }
        twZeit.text = formatDuration(times.calcTimeForWay(miles))
    }

    private fun timeToEvent() {
        val input = EditText(requireActivity())
        Stages.activeStage.end.takeIf { it.isNotEmpty() }?.let { input.setText(it) }
        AlertDialog.Builder(requireActivity())
            .setTitle(R.string.toevent)
            .setMessage("Ankunftsort:")
            .setView(input)
            .setPositiveButton("OK") { _, _ ->
                val endPoint = input.text?.toString().orEmpty()
                if (endPoint.isNotEmpty()) timeToEvent(endPoint)
            }
            .setNegativeButton("Abbrechen", null)
            .show()
    }

    /** Rückt das Datum um die Reisedauer vor und trägt dort die Ankunft als Ereignis ein. */
    private fun timeToEvent(endPoint: String) {
        val events = Events.getInstance() ?: return
        val days = ceil(times.calcTimeForWay(Stages.activeStage.miles)).toInt()
        for (i in 0 until days) State.incDate(i == 0)
        val date = State.date
        val oldEvent = events.getEvent(date)
        val newEvent = (if (oldEvent.isEmpty()) "" else oldEvent + "\n") + "Ankunft: " + endPoint
        events.setEvent(date, newEvent, true)
        val intent = Intent(requireContext(), MainActivity::class.java)
            .setAction(MainFragment.ACTION_GO_TO_DATE)
            .putExtra(MainFragment.VIEW_TO_SHOW, ActivityBase.EVENTS_VIEW)
            .putExtra(MainFragment.DATE_DATA_DAY, date.day)
            .putExtra(MainFragment.DATE_DATA_MONTH, date.month)
            .putExtra(MainFragment.DATE_DATA_YEAR, date.year)
        startActivity(intent)
        requireActivity().finish()
    }

    fun eventsRead() {
        if (view == null) return
        btToEvent.isEnabled = true
        addEventHandlers()
    }

    companion object {
        /** Reisedauer auf halbe Tage gerundet (ab einem Viertel aufwärts), z. B. "ca. 2 1/2 Tage". */
        fun formatDuration(days: Double): String {
            val fullDays = days.toInt()
            val remainder = days - fullDays
            return when {
                remainder >= 0.75 -> "ca. ${fullDays + 1} Tage"
                remainder >= 0.25 -> "ca. $fullDays 1/2 Tage"
                else -> "ca. $fullDays Tage"
            }
        }
    }
}
