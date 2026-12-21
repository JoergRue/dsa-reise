package de.joerg_ruedenauer.dsa.reise.avespfade;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/**
 * Created by Joerg on 01.05.2014.
 */
public class KnownPoints {

    public static KnownPoints getInstance() {
        if (sInstance == null)
            sInstance = new KnownPoints();
        return sInstance;
    }

    public String[] getKnownPoints() {
        if (mKnownPoints != null) {
            return mKnownPointKeys.toArray(new String[mKnownPointKeys.size()]);
        }
        else {
            return null;
        }
    }

    public void setKnownPoints(KnownPoint[] points) {
        mKnownPointKeys = new ArrayList<String>();
        mKnownPoints = new TreeMap<String, Integer>();
        for (KnownPoint point : points) {
            mKnownPointKeys.add(point.getLabel());
            mKnownPoints.put(point.getLabel(), point.getValue());
        }
    }

    public int getPointId(String pointName) {
        if (mKnownPoints != null) {
            if (mKnownPoints.containsKey(pointName)) {
                return mKnownPoints.get(pointName);
            }
        }
        return -1;
    }

    private List<String> mKnownPointKeys = null;
    private TreeMap<String, Integer> mKnownPoints = null;

    private static KnownPoints sInstance = null;

}
