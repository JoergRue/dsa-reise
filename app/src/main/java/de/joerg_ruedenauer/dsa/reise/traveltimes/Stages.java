package de.joerg_ruedenauer.dsa.reise.traveltimes;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Joerg on 27.04.2014.
 */
public class Stages {

    private static Stages sInstance;

    public static Stages getInstance() {
        if (sInstance == null) {
            sInstance = new Stages();
        }
        return sInstance;
    }

    public List<Stage> getStages() {
        return new ArrayList<Stage>(mStages);
    }

    public void addStage(Stage stage) {
        mStages.add(stage);
        if (stage.getId() >= mNextId) {
            mNextId = stage.getId() + 1;
        }
    }

    public void removeStage(Stage stage) {
        mStages.remove(stage);
    }

    public void removeAllStages() {
        mStages.clear();
        mNextId = 1;
    }

    public int getActiveStageId() {
        return mActiveStage.getId();
    }

    public Stage getActiveStage() {
        return mActiveStage;
    }

    public void setActiveStage(Stage group) {
        mActiveStage = group;
    }

    public String getActiveStageSuffix() {
        int id = mActiveStage.getId();
        if (id == 0) {
            return "";
        }
        else {
            return "" + id;
        }
    }

    public int getNextId() {
        return mNextId;
    }

    public void setNextId(int id) {
        mNextId = id;
    }

    private int mNextId = 1;

    private List<Stage> mStages;

    private Stage mActiveStage;

    private Stages() {
        mStages = new ArrayList<Stage>();
    }}
