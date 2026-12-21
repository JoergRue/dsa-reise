package de.joerg_ruedenauer.dsa.reise.avespfade;

/**
 * Created by Joerg on 01.05.2014.
 */
public class Luftlinie { // derzeit nicht benutzt

    private double dist;
    private int von;
    private int nach;
    private String nach_name;

    public double getDist() {
        return dist;
    }

    public void setDist(double dist) {
        this.dist = dist;
    }

    public int getVon() {
        return von;
    }

    public void setVon(int von) {
        this.von = von;
    }

    public int getNach() {
        return nach;
    }

    public void setNach(int nach) {
        this.nach = nach;
    }

    public String getNach_name() {
        return nach_name;
    }

    public void setNach_name(String nach_name) {
        this.nach_name = nach_name;
    }
}
