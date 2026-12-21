package de.joerg_ruedenauer.dsa.reise.traveltimes

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.ListView
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import de.joerg_ruedenauer.dsa.reise.groups.Groups
import dsa.suite.reise.R

/** Liste der Etappen der aktiven Gruppe: auswählen, hinzufügen, bearbeiten, löschen. */
class StagesFragment : Fragment() {

    private lateinit var listView: ListView
    private lateinit var deleteButton: ImageButton

    /** true: Ergebnis von [DistancesActivity] als neue Etappe anhängen, sonst aktive Etappe ändern. */
    private var addStageAfterDialog = false
    private var oldActiveGroupId = 0

    private val distanceLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        distanceResult(result)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.stages, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<ImageButton>(R.id.stagesAddButton).setOnClickListener {
            addStageAfterDialog = true
            getDistance()
        }
        view.findViewById<ImageButton>(R.id.stagesEditButton).setOnClickListener {
            addStageAfterDialog = false
            getDistance()
        }
        deleteButton = view.findViewById(R.id.stagesDeleteButton)
        deleteButton.setOnClickListener { confirmDeleteStage() }
        listView = view.findViewById(R.id.stagesList)
        listView.setOnItemClickListener { _, _, position, _ ->
            setActiveStage(position)
            refreshStagesList()
        }
        refreshStagesList()
    }

    private fun stagePrefs() = requireActivity().getSharedPreferences(StageStorage.PREFS_NAME, Activity.MODE_PRIVATE)

    private fun storeStages() = StageStorage.storeStages(stagePrefs().edit())

    /** Öffnet die Eingabe von Start, Ziel und Entfernung. */
    private fun getDistance() {
        val stage = Stages.activeStage
        val intent = Intent(requireContext(), DistancesActivity::class.java)
            .putExtra(DistancesActivity.MOVEMENT_TYPE, stage.travelMode.ordinal)
        if (addStageAfterDialog) {
            intent.putExtra(DistancesActivity.START_POINT, stage.end)
        } else {
            intent.putExtra(DistancesActivity.START_POINT, stage.start)
            intent.putExtra(DistancesActivity.END_POINT, stage.end)
            intent.putExtra(DistancesActivity.DISTANCE, stage.miles)
        }
        distanceLauncher.launch(intent)
    }

    /** Übernimmt Start, Ziel und Entfernung in die aktive bzw. eine neue Etappe. */
    private fun applyDistance(data: Intent) {
        val firstPoint = data.getStringExtra(DistancesActivity.START_POINT).orEmpty()
        val secondPoint = data.getStringExtra(DistancesActivity.END_POINT).orEmpty()
        val stage = Stages.activeStage
        var distance = data.getIntExtra(DistancesActivity.DISTANCE, 0)
        if (distance == 0) {
            // bekannte Orte: Entfernung aus der Tabelle
            val points = Distances.getPoints(stage.travelMode)
            val first = points.indexOf(firstPoint)
            val second = points.indexOf(secondPoint)
            if (first >= 0 && second >= 0) distance = Distances().getMiles(stage.travelMode, first, second)
        }
        if (addStageAfterDialog) {
            val newStage = Stage(
                Stages.nextId, stage.travelMode, stage.terrain, stage.wayOrShip, stage.weatherOrTool,
                firstPoint, secondPoint, distance,
            )
            Stages.addStage(newStage)
            Stages.activeStage = newStage
        } else {
            stage.start = firstPoint
            stage.end = secondPoint
            stage.miles = distance
        }
    }

    private fun distanceResult(result: ActivityResult) {
        val data = result.data
        if (result.resultCode != Activity.RESULT_OK || data == null) return
        val routeStages = DistancesActivity.getStages(data)
        if (routeStages != null) {
            // Route von avesmaps.de: ersetzt die aktive Etappe an ihrer Stelle bzw. wird angehängt
            if (addStageAfterDialog) routeStages.forEach(Stages::addStage)
            else Stages.replaceStage(Stages.activeStage, routeStages)
            Stages.activeStage = routeStages.first()
        } else {
            applyDistance(data)
        }
        addStageAfterDialog = false
        storeStages()
        updateTimesFragment()
        refreshStagesList()
    }

    private fun confirmDeleteStage() {
        AlertDialog.Builder(requireActivity())
            .setMessage(R.string.reallyDeleteStage)
            .setPositiveButton(R.string.yes) { _, _ -> doDeleteStage() }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun setActiveStage(position: Int) {
        val stage = Stages.getStages().getOrNull(position) ?: return
        if (stage !== Stages.activeStage) {
            Stages.activeStage = stage
            storeStages()
            updateTimesFragment()
        }
    }

    private fun doDeleteStage() {
        if (Stages.getStages().size < 2) return
        Stages.removeStage(Stages.activeStage)
        Stages.activeStage = Stages.getStages().first()
        storeStages()
        updateTimesFragment()
        refreshStagesList()
    }

    private fun refreshStagesList() {
        val stages = Stages.getStages()
        val activeId = Stages.activeStageId
        val active = getString(R.string.active)
        val entries = stages.map { if (it.id == activeId) "$it $active" else it.toString() }
        listView.adapter = ArrayAdapter(requireActivity(), R.layout.group_list_item, entries)
        val activePosition = stages.indexOfFirst { it.id == activeId }
        if (activePosition != -1) listView.setSelection(activePosition)
        deleteButton.isEnabled = stages.size >= 2
    }

    /** Auf großen Bildschirmen zeigt dieselbe Activity auch die Reisezeit an. */
    private fun updateTimesFragment() {
        (parentFragmentManager.findFragmentById(R.id.times_fragment) as? TimesFragment)?.activeStageChanged()
    }

    override fun onPause() {
        super.onPause()
        oldActiveGroupId = Groups.activeGroupId
    }

    override fun onResume() {
        super.onResume()
        if (Groups.activeGroupId != oldActiveGroupId) {
            StageStorage.readStages(stagePrefs(), requireActivity().getPreferences(Activity.MODE_PRIVATE))
            refreshStagesList()
        }
    }
}
