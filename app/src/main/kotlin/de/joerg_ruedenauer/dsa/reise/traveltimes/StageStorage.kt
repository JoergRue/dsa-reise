package de.joerg_ruedenauer.dsa.reise.traveltimes

import android.content.SharedPreferences
import de.joerg_ruedenauer.dsa.reise.groups.Groups

/** Speichert die Etappen je Gruppe in den SharedPreferences [PREFS_NAME]. */
object StageStorage {

    const val PREFS_NAME = "dsa_reise_stages"

    fun storeStages(editor: SharedPreferences.Editor) {
        val stages = Stages.getStages()
        val groupId = Groups.activeGroupId
        editor.putInt("NrOfStages$groupId", stages.size)
        stages.forEachIndexed { i, stage ->
            val suffix = "${groupId}_$i"
            editor.putInt("StageId$suffix", stage.id)
            editor.putInt("StageTravelMode$suffix", stage.travelMode.ordinal)
            editor.putInt("StageTerrain$suffix", stage.terrain)
            editor.putInt("StageWay$suffix", stage.wayOrShip)
            editor.putInt("StageWeather$suffix", stage.weatherOrTool)
            editor.putInt("StageMiles$suffix", stage.miles)
            editor.putString("StageStart$suffix", stage.start)
            editor.putString("StageEnd$suffix", stage.end)
        }
        editor.putInt("ActiveStage$groupId", Stages.activeStageId)
        editor.putInt("NextId$groupId", Stages.nextId)
        editor.commit()
    }

    /**
     * Liest die Etappen der aktiven Gruppe. Gibt es noch keine, wird aus den Einstellungen
     * der alten App-Version ([oldPrefs], nur eine Etappe) eine erste Etappe erzeugt.
     */
    fun readStages(prefs: SharedPreferences, oldPrefs: SharedPreferences) {
        Stages.removeAllStages()
        val groupId = Groups.activeGroupId
        val stageCount = prefs.getInt("NrOfStages$groupId", 0)
        repeat(stageCount) { i -> Stages.addStage(readStage(prefs, i, groupId)) }
        if (stageCount == 0) {
            val modes = Times.TravelMode.values()
            val stage = Stage(
                id = 0,
                travelMode = modes.getOrElse(oldPrefs.getInt("Bewegung", 0)) { Times.TravelMode.Fussmarsch },
                terrain = oldPrefs.getInt("Gelaende", 0),
                wayOrShip = oldPrefs.getInt("Weg", 0),
                weatherOrTool = oldPrefs.getInt("Wetter_Zeit", 0),
                miles = oldPrefs.getInt("Strecke", 0),
            )
            Stages.addStage(stage)
            Stages.activeStage = stage
            storeStages(prefs.edit())
        }
        val activeStageId = prefs.getInt("ActiveStage$groupId", 0)
        Stages.activeStage = Stages.getStages().firstOrNull { it.id == activeStageId }
            ?: Stages.getStages().first()
        val nextId = prefs.getInt("NextId$groupId", 0)
        if (nextId != 0) Stages.nextId = nextId
    }

    private fun readStage(prefs: SharedPreferences, i: Int, groupId: Int): Stage {
        val suffix = "${groupId}_$i"
        val modes = Times.TravelMode.values()
        val mode = prefs.getInt("StageTravelMode$suffix", Times.TravelMode.Fussmarsch.ordinal)
        return Stage(
            id = prefs.getInt("StageId$suffix", Stages.getStages().size),
            travelMode = modes.getOrElse(mode) { Times.TravelMode.Fussmarsch },
            terrain = prefs.getInt("StageTerrain$suffix", 0),
            wayOrShip = prefs.getInt("StageWay$suffix", 0),
            weatherOrTool = prefs.getInt("StageWeather$suffix", 0),
            start = prefs.getString("StageStart$suffix", null) ?: "",
            end = prefs.getString("StageEnd$suffix", null) ?: "",
            miles = prefs.getInt("StageMiles$suffix", 0),
        )
    }
}
