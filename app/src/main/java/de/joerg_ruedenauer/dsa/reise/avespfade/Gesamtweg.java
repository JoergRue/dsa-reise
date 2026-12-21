package de.joerg_ruedenauer.dsa.reise.avespfade;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Created by Joerg on 01.05.2014.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Gesamtweg {
    private String typ; // kurz fuer Metropole, grossstadt, stadt, dorf, etc -> unwichtig
    private String name;
    private int streckentyp; // strasse, weg, etc -> wichtig
    private String typ2; // Metropole, grossstadt, stadt, dorf, etc -> unwichtig
    private int id; // unwichtig, da Name vorhanden
    private int x; // koordinate, unwichtig
    private int y; // koordinate, unwichtig
    private double dist; // Distanz, wichtig
    private double time; // Zeit, unwichtig, weil hier selbst berechnet
    private double wechselstrafe; // derzeit unwichtig
    private boolean zwischenziel; // derzeit unwichtig

    public enum WayType {
        Reichsstrasse,
        Strasse,
        Weg,
        Wald,
        Gebirge,
        Wueste,
        Stromauf,
        Stromab,
        Meer,
        Gelaende,
        Gebirgspass,
        See
    }

    public String getTyp() {
        return typ;
    }

    public void setTyp(String typ) {
        this.typ = typ;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getStreckentyp() {
        return streckentyp;
    }

    public void setStreckentyp(int streckentyp) {
        this.streckentyp = streckentyp;
    }

    public String getTyp2() {
        return typ2;
    }

    public void setTyp2(String typ2) {
        this.typ2 = typ2;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public double getDist() {
        return dist;
    }

    public void setDist(double dist) {
        this.dist = dist;
    }

    public double getTime() {
        return time;
    }

    public void setTime(double time) {
        this.time = time;
    }

    public double getWechselstrafe() {
        return wechselstrafe;
    }

    public void setWechselstrafe(double wechselstrafe) {
        this.wechselstrafe = wechselstrafe;
    }

    public boolean isZwischenziel() {
        return zwischenziel;
    }

    public void setZwischenziel(boolean zwischenziel) {
        this.zwischenziel = zwischenziel;
    }
}
