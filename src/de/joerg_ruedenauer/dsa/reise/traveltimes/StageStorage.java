package de.joerg_ruedenauer.dsa.reise.traveltimes;

import android.content.SharedPreferences;

import java.util.List;

import de.joerg_ruedenauer.dsa.reise.groups.Groups;

/**
 * Created by Joerg on 27.04.2014.
 */
public class StageStorage {

    public static final String PREFS_NAME = "dsa_reise_stages";

    public static void storeStages(SharedPreferences.Editor editor) {
        List<Stage> stages = Stages.getInstance().getStages();
        int activeGroupId = Groups.getInstance().getActiveGroupId();
        editor.putInt("NrOfStages" + activeGroupId, stages.size());
        for (int i = 0; i < stages.size(); i++) {
            storeStage(editor, i, stages.get(i), activeGroupId);
        }
        editor.putInt("ActiveStage" + activeGroupId, Stages.getInstance().getActiveStageId());
        editor.putInt("NextId" + activeGroupId, Stages.getInstance().getNextId());
        editor.commit();
    }

    private static void storeStage(SharedPreferences.Editor editor, int i, Stage stage, int activeGroupId) {
        editor.putInt("StageId" + activeGroupId + "_" +  i, stage.getId());
        editor.putInt("StageTravelMode" + activeGroupId + "_" +i, stage.getTravelMode().ordinal());
        editor.putInt("StageTerrain" + activeGroupId + "_" +i, stage.getTerrain());
        editor.putInt("StageWay" + activeGroupId + "_" +i, stage.getWayOrShip());
        editor.putInt("StageWeather" + activeGroupId + "_" +i, stage.getWeatherOrTool());
        editor.putInt("StageMiles" + activeGroupId + "_" +i, stage.getMiles());
        editor.putString("StageStart" + activeGroupId + "_" +i, stage.getStart());
        editor.putString("StageEnd" + activeGroupId + "_" +i, stage.getEnd());
    }

    public static void readStages(SharedPreferences prefs, SharedPreferences oldPrefs) {
        Stages.getInstance().removeAllStages();
        int activeGroupId = Groups.getInstance().getActiveGroupId();
        int stageNr = prefs.getInt("NrOfStages" + activeGroupId, 0);
        for (int i = 0; i < stageNr; ++i) {
            Stages.getInstance().addStage(readStage(prefs, i, activeGroupId));
        }
        if (stageNr == 0) {
            final String BEWEGUNG = "Bewegung";
            final String GELAENDE = "Gelaende";
            final String WEG = "Weg";
            final String WETTER = "Wetter_Zeit";
            final String STRECKE = "Strecke";
            final String ENDPOINT = "Endpunkt";

            int bewegung = oldPrefs.getInt(BEWEGUNG, 0);
            int gelaende = oldPrefs.getInt(GELAENDE, 0);
            int weg = oldPrefs.getInt(WEG, 0);
            int wetter = oldPrefs.getInt(WETTER, 0);
            int strecke = oldPrefs.getInt(STRECKE, 0);

            Stages.getInstance().addStage(new Stage(0, Times.TravelMode.values()[bewegung], gelaende, weg, wetter, "", "", strecke));
            Stages.getInstance().setActiveStage(Stages.getInstance().getStages().get(0));
            storeStages(prefs.edit());
        }
        int activeStage = prefs.getInt("ActiveStage" + activeGroupId, 0);
        List<Stage> stages = Stages.getInstance().getStages();
        boolean found = false;
        for (int i = 0; i < stages.size(); i++) {
            if (stages.get(i).getId() == activeStage) {
                found = true;
                Stages.getInstance().setActiveStage(stages.get(i));
                break;
            }
        }
        if (!found) {
            if (stages.size() == 0) { // shouldn't happen
                Stages.getInstance().addStage(new Stage(0));
            }
            Stages.getInstance().setActiveStage(Stages.getInstance().getStages().get(0));
        }
        int nextId = prefs.getInt("NextId" + activeGroupId, 0);
        if (nextId != 0) {
            Stages.getInstance().setNextId(nextId);
        }
    }

    private static Stage readStage(SharedPreferences prefs, int i, int activeGroupId) {
        int id = prefs.getInt("StageId" + activeGroupId + "_" + i, Stages.getInstance().getStages().size());
        int mode = prefs.getInt("StageTravelMode" + activeGroupId + "_" + i, Times.TravelMode.Fussmarsch.ordinal());
        if (mode < Times.TravelMode.Fussmarsch.ordinal() || mode > Times.TravelMode.Schnee.ordinal())
            mode = Times.TravelMode.Fussmarsch.ordinal();
        Times.TravelMode travelMode = Times.TravelMode.values()[mode];
        int terrain = prefs.getInt("StageTerrain" + activeGroupId + "_" + i, 0);
        int way = prefs.getInt("StageWay" + activeGroupId + "_" + i, 0);
        int weather = prefs.getInt("StageWeather" + activeGroupId + "_" + i, 0);
        int miles = prefs.getInt("StageMiles" + activeGroupId + "_" + i, 0);
        String start = prefs.getString("StageStart" + activeGroupId + "_" + i, "");
        String end = prefs.getString("StageEnd" + activeGroupId + "_" + i, "");
        return new Stage(id, travelMode, terrain, way, weather, start, end, miles);
    }

    private StageStorage() {
    }
}
