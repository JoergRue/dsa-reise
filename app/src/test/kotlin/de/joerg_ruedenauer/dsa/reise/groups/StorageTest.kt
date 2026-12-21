package de.joerg_ruedenauer.dsa.reise.groups

import de.joerg_ruedenauer.dsa.reise.FakePreferences
import de.joerg_ruedenauer.dsa.reise.traveltimes.Stage
import de.joerg_ruedenauer.dsa.reise.traveltimes.StageStorage
import de.joerg_ruedenauer.dsa.reise.traveltimes.Stages
import de.joerg_ruedenauer.dsa.reise.traveltimes.Times
import org.junit.Assert.assertEquals
import org.junit.Test

/** Gruppen und Etappen: Schlüssel wie in der Java-Fassung, damit vorhandene Daten lesbar bleiben. */
class StorageTest {

    @Test
    fun readsGroupsStoredByOldVersion() {
        val prefs = FakePreferences()
        prefs.edit()
            .putInt("NrOfGroups", 2)
            .putInt("GroupId0", 0).putString("GroupName0", "Gruppe 1")
            .putInt("GroupId1", 3).putString("GroupName1", "Thorwaler")
            .putInt("ActiveGroup", 3)
            .putInt("NextId", 4)
            .commit()
        GroupStorage.readGroups(prefs)
        assertEquals(listOf("Gruppe 1", "Thorwaler"), Groups.getGroups().map { it.name })
        assertEquals(3, Groups.activeGroupId)
        assertEquals("3", Groups.activeGroupSuffix)
        assertEquals(4, Groups.nextId)

        val stored = FakePreferences()
        GroupStorage.storeGroups(stored.edit())
        assertEquals(prefs.values, stored.values)
    }

    @Test
    fun createsDefaultGroupAndFallsBackToFirst() {
        val prefs = FakePreferences()
        prefs.edit().putInt("ActiveGroup", 7).commit()
        GroupStorage.readGroups(prefs)
        assertEquals(listOf("Gruppe 1"), Groups.getGroups().map { it.name })
        assertEquals(0, Groups.activeGroupId)
        assertEquals("", Groups.activeGroupSuffix)
    }

    @Test
    fun stagesUseGroupSpecificKeys() {
        GroupStorage.readGroups(FakePreferences().apply {
            edit().putInt("NrOfGroups", 1).putInt("GroupId0", 2).putString("GroupName0", "B").commit()
        })
        val prefs = FakePreferences()
        prefs.edit()
            .putInt("NrOfStages2", 1)
            .putInt("StageId2_0", 5)
            .putInt("StageTravelMode2_0", Times.TravelMode.Schiff.ordinal)
            .putInt("StageTerrain2_0", 1)
            .putInt("StageWay2_0", 2)
            .putInt("StageWeather2_0", 3)
            .putInt("StageMiles2_0", 600)
            .putString("StageStart2_0", "Thorwal")
            .putString("StageEnd2_0", "Havena")
            .putInt("ActiveStage2", 5)
            .putInt("NextId2", 6)
            .commit()
        StageStorage.readStages(prefs, FakePreferences())
        val stage = Stages.activeStage
        assertEquals("Thorwal -> Havena", stage.toString())
        assertEquals(Times.TravelMode.Schiff, stage.travelMode)
        assertEquals(listOf(1, 2, 3, 600), listOf(stage.terrain, stage.wayOrShip, stage.weatherOrTool, stage.miles))

        val stored = FakePreferences()
        StageStorage.storeStages(stored.edit())
        assertEquals(prefs.values, stored.values)
    }

    @Test
    fun migratesSettingsOfVersionWithoutStages() {
        GroupStorage.readGroups(FakePreferences())
        val old = FakePreferences()
        old.edit().putInt("Bewegung", 1).putInt("Gelaende", 3).putInt("Weg", 1).putInt("Wetter_Zeit", 0).putInt("Strecke", 42).commit()
        val prefs = FakePreferences()
        StageStorage.readStages(prefs, old)
        val stage = Stages.activeStage
        assertEquals(Times.TravelMode.Wanderritt, stage.travelMode)
        assertEquals(listOf(3, 1, 0, 42), listOf(stage.terrain, stage.wayOrShip, stage.weatherOrTool, stage.miles))
        assertEquals("Unbekannt -> Unbekannt", stage.toString())
        assertEquals(1, prefs.values["NrOfStages0"]) // gleich gespeichert
    }

    @Test
    fun invalidTravelModeFallsBackToFootMarch() {
        GroupStorage.readGroups(FakePreferences())
        val prefs = FakePreferences()
        prefs.edit().putInt("NrOfStages0", 1).putInt("StageId0_0", 0).putInt("StageTravelMode0_0", 99).commit()
        StageStorage.readStages(prefs, FakePreferences())
        assertEquals(Times.TravelMode.Fussmarsch, Stages.activeStage.travelMode)
        assertEquals(Stage(0).toString(), Stages.activeStage.toString())
    }
}
