package de.joerg_ruedenauer.dsa.reise.avespfade;

/**
 * Created by Joerg on 01.05.2014.
 */
public class Options {

    double landSpeed;
    double seaSpeed;
    double riverSpeed;

    boolean useLand;
    boolean useSea;
    boolean useRiver;

    public double getLandSpeed() {
        return landSpeed;
    }

    public void setLandSpeed(double landSpeed) {
        this.landSpeed = landSpeed;
    }

    public double getSeaSpeed() {
        return seaSpeed;
    }

    public void setSeaSpeed(double seaSpeed) {
        this.seaSpeed = seaSpeed;
    }

    public double getRiverSpeed() {
        return riverSpeed;
    }

    public void setRiverSpeed(double riverSpeed) {
        this.riverSpeed = riverSpeed;
    }

    public boolean isUseLand() {
        return useLand;
    }

    public void setUseLand(boolean useLand) {
        this.useLand = useLand;
    }

    public boolean isUseSea() {
        return useSea;
    }

    public void setUseSea(boolean useSea) {
        this.useSea = useSea;
    }

    public boolean isUseRiver() {
        return useRiver;
    }

    public void setUseRiver(boolean useRiver) {
        this.useRiver = useRiver;
    }
}
