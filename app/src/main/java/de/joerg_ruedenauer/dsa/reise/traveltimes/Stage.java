package de.joerg_ruedenauer.dsa.reise.traveltimes;

import java.io.Serializable;

/**
 * Created by Joerg on 27.04.2014.
 */
public class Stage implements Serializable {

    private int id;
    private Times.TravelMode travelMode;
    private int terrain;
    private int wayOrShip;
    private int weatherOrTool;

    private int miles;
    private String start;
    private String end;

    public Stage(int id, Times.TravelMode travelMode, int terrain, int wayOrShip, int weatherOrTool, String start, String end, int miles) {
        this.travelMode = travelMode;
        this.terrain = terrain;
        this.wayOrShip = wayOrShip;
        this.weatherOrTool = weatherOrTool;
        this.start = start;
        this.end = end;
        this.miles = miles;
        this.id = id;
    }

    public Stage(int id)
    {
        travelMode = Times.TravelMode.Fussmarsch;
        terrain = 0;
        wayOrShip = 0;
        weatherOrTool = 0;
        miles = 0;
        this.id = id;
        start = "";
        end = "";
    }

    public String toString() {
        String result = start.length() == 0 ? "Unbekannt" : start;
        result +=  " -> ";
        result += end.length() == 0 ? "Unbekannt" : end;
        return result;
    }

    public int getId() {
        return id;
    }

    public int getMiles() {
        return miles;
    }

    public void setMiles(int miles) {
        this.miles = miles;
    }

    public Times.TravelMode getTravelMode() {
        return travelMode;
    }

    public void setTravelMode(Times.TravelMode travelMode) {
        this.travelMode = travelMode;
    }

    public int getTerrain() {
        return terrain;
    }

    public void setTerrain(int terrain) {
        this.terrain = terrain;
    }

    public int getWayOrShip() {
        return wayOrShip;
    }

    public void setWayOrShip(int wayOrShip) {
        this.wayOrShip = wayOrShip;
    }

    public int getWeatherOrTool() {
        return weatherOrTool;
    }

    public void setWeatherOrTool(int weatherOrTool) {
        this.weatherOrTool = weatherOrTool;
    }

    public String getStart() {
        return start;
    }

    public void setStart(String start) {
        this.start = start;
    }

    public String getEnd() {
        return end;
    }

    public void setEnd(String end) {
        this.end = end;
    }
}
