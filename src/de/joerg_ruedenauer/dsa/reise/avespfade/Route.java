package de.joerg_ruedenauer.dsa.reise.avespfade;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Created by Joerg on 01.05.2014.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Route {

    private String Fehler;
    private Luftlinie[] Luftlinie; // derzeit nicht benutzt
    private Gesamtweg[] Gesamtweg;
    private Strecken[] Strecken; // derzeit nicht benutzt
    private double Gesamtzeit; // derzeit nicht benutzt

    public String getFehler() {
        return Fehler;
    }

    @JsonProperty("Fehler")
    public void setFehler(String fehler) {
        Fehler = fehler;
    }

    public Luftlinie[] getLuftlinie() {
        return Luftlinie;
    }

    @JsonProperty("Luftlinie")
    public void setLuftlinie(Luftlinie[] luftlinie) {
        this.Luftlinie = luftlinie;
    }

    public Gesamtweg[] getGesamtweg() {
        return Gesamtweg;
    }

    @JsonProperty("Gesamtweg")
    public void setGesamtweg(Gesamtweg[] gesamtweg) {
        this.Gesamtweg = gesamtweg;
    }

    public Strecken[] getStrecken() {
        return Strecken;
    }

    @JsonProperty("Strecken")
    public void setStrecken(Strecken[] strecken) {
        this.Strecken = strecken;
    }

    public double getGesamtzeit() {
        return Gesamtzeit;
    }

    @JsonProperty("Gesamtzeit")
    public void setGesamtzeit(double gesamtzeit) {
        this.Gesamtzeit = gesamtzeit;
    }
}
