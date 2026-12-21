package de.joerg_ruedenauer.dsa.reise.traveltimes;

/**
 * Created by Joerg on 26.12.13.
 */
public class Times {

    public enum TravelMode
    {
        Fussmarsch,
        Wanderritt,
        Karren,
        Fuhrwerk,
        Kutsche,
        Schiff,
        Schnee
    }

    private TravelMode mTravelMode;
    private int mTerrain;
    private int mWay;
    private int mWeather;

    public Times() {
        mTravelMode = TravelMode.Fussmarsch;
        mTerrain = 0;
        mWay = 0;
        mWeather = 0;
    }

    public void setTravelMode(TravelMode mode) {
        mTravelMode = mode;
    }

    public TravelMode getTravelMode() {
        return mTravelMode;
    }

    public String[] getTerrains() {
        return sTerrains[mTravelMode.ordinal()];
    }

    public void setTerrain(int terrain) {
        mTerrain = terrain;
    }

    public int getTerrain() {
        return mTerrain;
    }

    public String[] getWays() {
        switch (mTravelMode)
        {
            case Fussmarsch:
                switch (mTerrain)
                {
                    case 0: /*eben / offen*/ return new String[] {"Straße, gepflastert", "Straße, normal", "Weg", "Pfad", "Querfeldein"};
                    case 3: /*Gebirge*/ return new String[] {"Straße / Weg", "Pfad", "Querfeldein"};
                    case 5: /*Sumpf*/ return new String[] {"Weg / Knüppeldamm", "Pfad", "Querfeldein"};
                    case 6: /*Dschungel*/ return new String[] {"Pfad", "Querfeldein"};
                    case 1: /*lichter Wald*/
                    case 2: /*dichter Wald*/
                    case 4: /*Hochgebirge*/
                    case 7: /*Dschungel, bergig*/
                    case 8: /*Geröllwüste*/
                    case 9: /*Sandwüste*/
                    case 10: /*Gletscher*/
                    default:
                        return new String[] {"Querfeldein"};
                }
            case Wanderritt:
                switch (mTerrain)
                {
                    case 0: /*eben, offen */ return new String[] {"Straße, gepflastert", "Straße, normal", "Weg", "Pfad", "Querfeldein"};
                    case 3: /*Gebirge*/ return new String[] {"Straße / Weg", "Pfad", "Querfeldein"};
                    case 4: /*Sumpf*/ return new String[] {"Weg / Knüppeldamm", "Pfad", "Querfeldein"};
                    case 5: /*Dschungel*/ return new String[] {"Pfad", "Querfeldein"};
                    case 1: /*lichter Wald*/
                    case 2: /*dichter Wald*/
                    case 6: /*Dschungel, bergig*/
                    case 7: /*Geröllwüste*/
                    case 8: /*Sandwüste*/
                    case 9: /*Gletscher*/
                    default:
                        return new String[] {"Querfeldein"};
                }
            case Schnee:
                switch (mTerrain)
                {
                    case 0: /* Eben, offen*/ return new String[] {"Straße", "Weg", "Querfeldein", "Tiefschnee"};
                    case 1: /*Lichter Wald*/ return new String[] {"Querfeldein"};
                    case 2: /*Gebirge*/ return new String[] {"Straße / Weg", "Querfeldein"};
                    case 3: /*Huegelig*/ return new String[] {"Straße", "Weg", "Querfeldein"};
                    case 4: /*Sumpf*/ return new String[] {"Weg", "Querfeldein"};
                    case 5: /*Eis*/
                    default:
                        return new String[] {"Querfeldein"};
                }
            case Schiff:
                switch (mTerrain)
                {
                    case 0: /* Fluss */ return new String[] { "Kahn stromauf", "Kahn stromab", "Segler stromauf", "Segler stromab", "Galeere stromauf", "Galeere stromab", "Ruderboot"};
                    case 1: /* Meer */
                    default:
                        return new String[] { "Lastensegler", "Schnellsegler 12h", "Schnellsegler 24h", "Galeere", "Galeere, eilig", "Kurierdromone"};
                }
            case Karren:
            case Fuhrwerk:
            case Kutsche:
            default:
                switch (mTerrain)
                {
                    case 0: /*Eben, offen*/ return new String[] {"Straße, gepflastert", "Straße, normal", "Weg", "Querfeldein"};
                    case 2: /*Gebirge*/ return new String[] {"Straße / Weg"};
                    case 3: /*Sumpf*/ return new String[] {"Weg / Knüppeldamm"};
                    case 1: /*Lichter Wald*/
                    case 4: /*Geröllwüste*/
                    default:
                        return new String[] { "Querfeldein"};
                }
        }
    }

    public String getWayLabel() {
        return mTravelMode == TravelMode.Schiff ? "Fahrzeug:" : "Weg:";
    }

    public String getWeatherLabel() {
        return mTravelMode == TravelMode.Schnee ? "Hilfsmittel:" : "Wetter:";
    }

    public void setWay(int way) {
        mWay = way;
    }

    public int getWay() {
        return mWay;
    }

    public String[] getWeatherChoices() {
        if (mTravelMode == TravelMode.Schnee) {
            switch (mTerrain) {
                case 0: /*Eben, offen*/
                case 1: /*Lichter Wald*/
                case 3: /*Huegelig*/
                    return new String [] {"Kaleschka", "Dachsschlitten", "Hundeschlitten", "Skier", "Schneeschuhe"};
                case 2: /*Gebirge*/
                case 4: /*Sumpf*/
                    if (mWay == 0) // Straße / Weg
                        return new String [] {"Kaleschka", "Dachsschlitten", "Hundeschlitten", "Skier", "Schneeschuhe"};
                    else
                        return new String [] { "Dachsschlitten", "Hundeschlitten", "Skier", "Schneeschuhe"};
                case 5: /*Eis*/
                default:
                    return new String [] { "Dachsschlitten", "Hundeschlitten", "Skier", "Schneeschuhe"};
            }
        }
        else if (mTravelMode == TravelMode.Schiff) {
            if (mTerrain == 0) { /* Fluss */
                switch (mWay) {
                    case 0: /* Flusskahn */
                    case 1:
                        return new String[] { "Gut", "Nieselregen", "Schnee", "Dauerregen"};
                    case 2: /* Segler */
                    case 3:
                        return new String[] { "Guter Wind", "Flaute", "Schwacher Wind", "Gegenwind", "Starker Wind", "Nieselregen", "Schnee", "Dauerregen"};
                    case 4: /* Galeere */
                    case 5:
                    case 6: /* Ruderboot */
                    default:
                        return new String[] { "Gut", "Starker Wind", "Nieselregen", "Schnee", "Dauerregen"};
                }
            }
            else { /* Meer */
                switch (mWay) {
                    case 0: /* Lastensegler */
                    case 1: /* Schnellsegler 12h*/
                    case 2: /* Schnellsegler 24h*/
                        return new String[] { "Guter Wind", "Flaute", "Schwacher Wind", "Gegenwind", "Starker Wind", "Nieselregen", "Schnee", "Dauerregen"};
                    case 3: /* Galeere */
                    case 4: /* Galeere, eilig */
                    case 5: /* Kurierdromone */
                    default:
                        return new String[] { "Gut", "Starker Wind", "Nieselregen", "Schnee", "Dauerregen"};
                }
            }
        }
        if (mTravelMode == TravelMode.Fussmarsch && mTerrain == 0 /*eben, offen*/ && mWay == 4 /*Querfeldein*/)
            return new String[] { "Trocken", "Nass / Regen", "Verschneit", "Tiefschnee"};
        if (mTravelMode == TravelMode.Fussmarsch && mTerrain == 3 /*Gebirge*/ && mWay == 2 /*Querfeldein*/)
            return new String[] { "Trocken", "Nass / Regen", "Verschneit", "Tiefschnee"};
        if (mTravelMode == TravelMode.Fussmarsch && mTerrain == 4 /*Hochgebirge*/ && mWay == 0 /*Querfeldein*/)
            return new String[] { "Trocken", "Nass / Regen", "Verschneit", "Tiefschnee"};
        if (mTravelMode == TravelMode.Wanderritt && mTerrain == 0 /*eben, offen*/ && mWay == 4 /*Querfeldein*/)
            return new String[] { "Trocken", "Nass / Regen", "Verschneit", "Tiefschnee"};
        if (mTravelMode == TravelMode.Wanderritt && mTerrain == 3 /*Gebirge*/ && mWay == 2 /*Querfeldein*/)
            return new String[] { "Trocken", "Nass / Regen", "Verschneit", "Tiefschnee"};
        switch (mTravelMode) {
            case Fussmarsch:
                if (mTerrain == 6 || mTerrain == 7) /*Dschungel*/
                    return new String[] {"Wie immer"};
                if (mTerrain == 8 || mTerrain == 9) /*Wüste*/
                    return new String[] {"Trocken"};
                if (mTerrain == 10) /* Gletscher / Eis */
                    return new String[] {"Egal"};
                break;
            case Wanderritt:
                if (mTerrain == 5 || mTerrain == 6) /*Dschungel*/
                    return new String[] {"Wie immer"};
                if (mTerrain == 7 || mTerrain == 8) /*Wüste*/
                    return new String[] {"Trocken"};
                if (mTerrain == 9) /* Gletscher / Eis */
                    return new String[] {"Egal"};
                break;
            case Fuhrwerk:
            case Karren:
            case Kutsche:
                if (mTerrain == 0 /*eben, offen*/ && mWay == 3 /*Querfeldein*/)
                    return new String[] { "Trocken", "Nass / Regen", "Verschneit", "Tiefschnee"};
                if (mTerrain == 4) // Geröllwüste
                    return new String[] { "Trocken"};
                break;
            default:
                break;
        }
        // default
        return new String[] {"Trocken", "Nass / Regen", "Verschneit"};
    }

    public void setWeather(int weather) {
        mWeather = weather;
    }

    public int getWeather() {
        return mWeather;
    }

    public double calcTimeForWay(int miles) {
        return miles / getMilesPerDay();
    }

    public double getMilesPerDay() {
        switch (mTravelMode)
        {
            case Schiff:
                switch (mTerrain)
                {
                    case 0: // Fluss
                        switch (mWay)
                        {
                            case 0: /* Kahn stromauf */
                                switch (mWeather)
                                {
                                    case 0: return 20;
                                    case 1: return 20 * 0.9;
                                    case 2: return 20 * 0.9;
                                    case 3:
                                    default:
                                        return 20 * 0.7;
                                }
                            case 1: /* Kahn, stromab */
                                switch (mWeather)
                                {
                                    case 0: return 40;
                                    case 1: return 40 * 0.9;
                                    case 2: return 40 * 0.9;
                                    case 3:
                                    default:
                                        return 40 * 0.7;
                                }
                            case 2: /* Segler, stromauf  */
                                switch (mWeather)
                                {
                                    case 0: return 30;
                                    case 1: return 30 * 0.05;
                                    case 2: return 30 * 0.6;
                                    case 3: return 30 * 0.2;
                                    case 4: return 30 * 1.1;
                                    case 5: return 30 * 0.9;
                                    case 6: return 30 * 0.9;
                                    case 7:
                                    default:
                                        return 30 * 0.7;
                                }
                            case 3: /* Segler, stromab */
                                switch (mWeather)
                                {
                                    case 0: return 60;
                                    case 1: return 60 * 0.05;
                                    case 2: return 60 * 0.6;
                                    case 3: return 60 * 0.2;
                                    case 4: return 60 * 1.1;
                                    case 5: return 60 * 0.9;
                                    case 6: return 60 * 0.9;
                                    case 7:
                                    default:
                                        return 60 * 0.7;
                                }
                            case 4: /* Galeere, stromauf */
                                switch (mWeather)
                                {
                                    case 0: return 35;
                                    case 1: return 35 * 0.8;
                                    case 2: return 35 * 0.9;
                                    case 3: return 35 * 0.9;
                                    case 4:
                                    default:
                                        return 35 * 0.7;
                                }
                            case 5: /* Galeere, stromab */
                                switch (mWeather)
                                {
                                    case 0: return 75;
                                    case 1: return 75 * 0.8;
                                    case 2: return 75 * 0.9;
                                    case 3: return 75 * 0.9;
                                    case 4:
                                    default:
                                        return 75 * 0.7;
                                }
                            case 6: /* Ruderboot */
                            default:
                                switch (mWeather)
                                {
                                    case 0: return 25;
                                    case 1: return 25 * 0.8;
                                    case 2: return 25 * 0.9;
                                    case 3: return 25 * 0.9;
                                    case 4:
                                    default:
                                        return 25 * 0.7;
                                }
                        }
                    case 1: // Meer
                    default:
                        switch (mWay)
                        {
                            case 0: /* Lastensegler */
                                switch (mWeather)
                                {
                                    case 0: return 120;
                                    case 1: return 120 * 0.05;
                                    case 2: return 120 * 0.6;
                                    case 3: return 120 * 0.2;
                                    case 4: return 120 * 1.1;
                                    case 5: return 120 * 0.9;
                                    case 6: return 120 * 0.9;
                                    case 7:
                                    default:
                                        return 120 * 0.7;
                                }
                            case 1: /* Schnellsegler 12h */
                                switch (mWeather)
                                {
                                    case 0: return 140;
                                    case 1: return 140 * 0.05;
                                    case 2: return 140 * 0.6;
                                    case 3: return 140 * 0.2;
                                    case 4: return 140 * 1.1;
                                    case 5: return 140 * 0.9;
                                    case 6: return 140 * 0.9;
                                    case 7:
                                    default:
                                        return 140 * 0.7;
                                }
                            case 2: /* Schnellsegler 24h */
                                switch (mWeather)
                                {
                                    case 0: return 250;
                                    case 1: return 250 * 0.05;
                                    case 2: return 250 * 0.6;
                                    case 3: return 250 * 0.2;
                                    case 4: return 250 * 1.1;
                                    case 5: return 250 * 0.9;
                                    case 6: return 250 * 0.9;
                                    case 7:
                                    default:
                                        return 250 * 0.7;
                                }
                            case 3: /* Galeere */
                                switch (mWeather)
                                {
                                    case 0: return 70;
                                    case 1: return 70 * 0.8;
                                    case 2: return 70 * 0.9;
                                    case 3: return 70 * 0.9;
                                    case 4:
                                    default:
                                        return 70 * 0.7;
                                }
                            case 4: /* Galeere, eilig */
                                switch (mWeather)
                                {
                                    case 0: return 100;
                                    case 1: return 100 * 0.8;
                                    case 2: return 100 * 0.9;
                                    case 3: return 100 * 0.9;
                                    case 4:
                                    default:
                                        return 100 * 0.7;
                                }
                            case 5: /* Kurierdromone */
                            default:
                                switch (mWeather)
                                {
                                    case 0: return 200;
                                    case 1: return 200 * 0.8;
                                    case 2: return 200 * 0.9;
                                    case 3: return 200 * 0.9;
                                    case 4:
                                    default:
                                        return 200 * 0.7;
                                }
                        }
                }
            case Schnee:
                switch (mTerrain)
                {
                    case 0: /* Eben, offen */
                        switch (mWay)
                        {
                            case 0: /* Strasse */
                                switch (mWeather)
                                {
                                    case 0: /* Kaleschka*/ return 42;
                                    case 1: /* Dachsschlitten */ return 20;
                                    case 2: /* Hundeschlitten */ return 30;
                                    case 3: /* Skier */ return 18;
                                    case 4: /* Schneeschuhe */
                                    default:
                                        return 15;
                                }
                            case 1: /* Weg */
                                switch (mWeather)
                                {
                                    case 0: /* Kaleschka*/ return 35;
                                    case 1: /* Dachsschlitten */ return 20;
                                    case 2: /* Hundeschlitten */ return 30;
                                    case 3: /* Skier */ return 18;
                                    case 4: /* Schneeschuhe */
                                    default:
                                        return 15;
                                }
                            case 2: /* Querfeldein */
                                switch (mWeather)
                                {
                                    case 0: /* Kaleschka*/ return 20;
                                    case 1: /* Dachsschlitten */ return 20;
                                    case 2: /* Hundeschlitten */ return 30;
                                    case 3: /* Skier */ return 18;
                                    case 4: /* Schneeschuhe */
                                    default:
                                        return 15;
                                }
                            case 3: /* Tiefschnee */
                            default:
                                switch (mWeather)
                                {
                                    case 0: /* Kaleschka*/ return 10;
                                    case 1: /* Dachsschlitten */ return 20;
                                    case 2: /* Hundeschlitten */ return 30;
                                    case 3: /* Skier */ return 18;
                                    case 4: /* Schneeschuhe */
                                    default:
                                        return 15;
                                }
                        }
                    case 1: /* Lichter Wald */
                        switch (mWeather)
                        {
                            case 0: /* Kaleschka*/ return 8;
                            case 1: /* Dachsschlitten */ return 8;
                            case 2: /* Hundeschlitten */ return 8;
                            case 3: /* Skier */ return 18;
                            case 4: /* Schneeschuhe */
                            default:
                                return 15;
                        }
                    case 2: /* Gebirge */
                        switch (mWay)
                        {
                            case 0: /* Weg */
                                switch (mWeather)
                                {
                                    case 0: /* Kaleschka*/ return 6;
                                    case 1: /* Dachsschlitten */ return 5;
                                    case 2: /* Hundeschlitten */ return 5;
                                    case 3: /* Skier */ return 6;
                                    case 4: /* Schneeschuhe */
                                    default:
                                        return 6;
                                }
                            case 1: /* Querfeldein */
                            default:
                                switch (mWeather)
                                {
                                    case 0: /* Dachsschlitten */ return 5;
                                    case 1: /* Hundeschlitten */ return 5;
                                    case 2: /* Skier */ return 6;
                                    case 3: /* Schneeschuhe */
                                    default:
                                        return 6;
                                }
                        }
                    case 3: /* Hügelig */
                        switch (mWay)
                        {
                            case 0: /* Strasse */
                                switch (mWeather)
                                {
                                    case 0: /* Kaleschka*/ return 42;
                                    case 1: /* Dachsschlitten */ return 20;
                                    case 2: /* Hundeschlitten */ return 30;
                                    case 3: /* Skier */ return 12;
                                    case 4: /* Schneeschuhe */
                                    default:
                                        return 12;
                                }
                            case 1: /* Weg */
                                switch (mWeather)
                                {
                                    case 0: /* Kaleschka*/ return 35;
                                    case 1: /* Dachsschlitten */ return 20;
                                    case 2: /* Hundeschlitten */ return 30;
                                    case 3: /* Skier */ return 12;
                                    case 4: /* Schneeschuhe */
                                    default:
                                        return 12;
                                }
                            case 2: /* Querfeldein */
                            default:
                                switch (mWeather)
                                {
                                    case 0: /* Kaleschka*/ return 20;
                                    case 1: /* Dachsschlitten */ return 20;
                                    case 2: /* Hundeschlitten */ return 30;
                                    case 3: /* Skier */ return 12;
                                    case 4: /* Schneeschuhe */
                                    default:
                                        return 12;
                                }
                        }
                    case 4: /* Sumpf */
                        switch (mWay)
                        {
                            case 0: /* Weg */
                                switch (mWeather)
                                {
                                    case 0: /* Kaleschka*/ return 10;
                                    case 1: /* Dachsschlitten */ return 20;
                                    case 2: /* Hundeschlitten */ return 30;
                                    case 3: /* Skier */ return 18;
                                    case 4: /* Schneeschuhe */
                                    default:
                                        return 15;
                                }
                            case 1: /* Querfeldein */
                            default:
                                switch (mWeather)
                                {
                                    case 0: /* Dachsschlitten */ return 20;
                                    case 1: /* Hundeschlitten */ return 30;
                                    case 2: /* Skier */ return 18;
                                    case 3: /* Schneeschuhe */
                                    default:
                                        return 15;
                                }
                        }
                    case 5: /* Eis */
                    default:
                        switch (mWeather)
                        {
                            case 0: /* Dachsschlitten */ return 5;
                            case 1: /* Hundeschlitten */ return 5;
                            case 2: /* Skier */ return 6;
                            case 3: /* Schneeschuhe */
                            default:
                                return 6;
                        }
                }
            case Fussmarsch:
                switch (mTerrain)
                {
                    case 0: /*eben, offen*/
                        switch (mWay)
                        {
                            case 0: /*gepflastert*/
                                switch (mWeather)
                                {
                                    case 0: return 33;
                                    case 1: return 33; // kann nicht matschig werden
                                    default: return 25;
                                }
                            case 1: /*strasse*/
                                switch (mWeather)
                                {
                                    case 0: return 30;
                                    default: return 25;
                                }
                            case 2: /* Weg*/
                                switch (mWeather)
                                {
                                    case 0: return 24;
                                    default: return 20;
                                }
                            case 3: /* Pfad */
                                switch (mWeather)
                                {
                                    case 0: return 24;
                                    default: return 20;
                                }
                            case 4: /* Querfeldein */
                            default:
                                switch (mWeather)
                                {
                                    case 0: return 21;
                                    case 1: return 18;
                                    case 2: return 12;
                                    default: return 6; // tiefschnee
                                }
                        }
                    case 1: /* Lichter Wald */
                        switch (mWeather) // Weg nur Querfeldein
                        {
                            case 0: return 18;
                            case 1: return 18;
                            default: return 12;
                        }
                    case 2: /* Dichter Wald */
                        switch (mWeather) // Weg nur Querfeldein
                        {
                            case 0: return 12;
                            case 1: return 12;
                            default: return 9;
                        }
                    case 3: /* Gebirge */
                        switch (mWay)
                        {
                            case 0: /* Weg */
                                switch (mWeather)
                                {
                                    case 0: return 12;
                                    default: return 8;
                                }
                            case 1: /* Pfad */
                                switch (mWeather)
                                {
                                    case 0: return 9;
                                    default: return 6;
                                }
                            case 2: /* Querfeldein */
                            default:
                                switch (mWeather)
                                {
                                    case 0: return 6;
                                    case 1: return 4;
                                    case 2: return 4;
                                    default: return 2; // tiefschnee
                                }
                        }
                    case 4: /*Hochgebirge*/
                        switch (mWeather) // Weg nur Querfeldein
                        {
                            case 0: return 2;
                            case 1: return 1.5;
                            case 2: return 1.5;
                            default: return 1; // tiefschnee
                        }
                    case 5: /* Sumpf */
                        switch (mWay)
                        {
                            case 0: /* Weg */
                                switch (mWeather)
                                {
                                    case 0: return 15;
                                    default: return 10;
                                }
                            case 1: /* Pfad */
                                switch (mWeather)
                                {
                                    case 0: return 9;
                                    default: return 6;
                                }
                            case 2: /* Querfeldein */
                            default:
                                switch (mWeather)
                                {
                                    case 0: return 3;
                                    default: return 2;
                                }
                        }
                    case 6: /*Dschungel*/
                        switch (mWay)
                        {
                            case 0: /*Pfad*/ return 12; // Wetter immer gleich
                            case 1: /*Querfeldein*/
                            default: return 5; // Wetter immer gleich
                        }
                    case 7: /*Dschungel, bergig*/
                        return 2; // Wetter immer gleich, keine Pfade
                    case 8: /*Geröllwüste*/
                        return 18; // Wetter immer gleich, keine Wege
                    case 9: /*Sandwüste*/
                        return 15; // Wetter immer gleich, keine Wege
                    case 10: /*Gletscher / Eis */
                    default:
                        return 3; // Wetter egal, keine Wege
                }
            case Wanderritt:
                switch (mTerrain)
                {
                    case 0: /*eben, offen*/
                        switch (mWay)
                        {
                            case 0: /*gepflastert*/
                                switch (mWeather)
                                {
                                    case 0: return 39;
                                    case 1: return 39; // kann nicht matschig werden
                                    default: return 28;
                                }
                            case 1: /*strasse*/
                                switch (mWeather)
                                {
                                    case 0: return 35;
                                    default: return 28;
                                }
                            case 2: /* Weg*/
                                switch (mWeather)
                                {
                                    case 0: return 28;
                                    default: return 22;
                                }
                            case 3: /* Pfad */
                                switch (mWeather)
                                {
                                    case 0: return 28;
                                    default: return 22;
                                }
                            case 4: /* Querfeldein */
                            default:
                                switch (mWeather)
                                {
                                    case 0: return 23;
                                    case 1: return 18;
                                    case 2: return 12;
                                    default: return 6; // tiefschnee
                                }
                        }
                    case 1: /* Lichter Wald */
                        switch (mWeather) // Weg nur Querfeldein
                        {
                            case 0: return 18;
                            case 1: return 18;
                            default: return 12;
                        }
                    case 2: /* Dichter Wald */
                        switch (mWeather) // Weg nur Querfeldein
                        {
                            case 0: return 12;
                            case 1: return 12;
                            default: return 9;
                        }
                    case 3: /* Gebirge */
                        switch (mWay)
                        {
                            case 0: /* Weg */
                                switch (mWeather)
                                {
                                    case 0: return 12;
                                    default: return 8;
                                }
                            case 1: /* Pfad */
                                switch (mWeather)
                                {
                                    case 0: return 7;
                                    default: return 5;
                                }
                            case 2: /* Querfeldein */
                            default:
                                switch (mWeather)
                                {
                                    case 0: return 3;
                                    case 1: return 2;
                                    case 2: return 2;
                                    default: return 1; // tiefschnee
                                }
                        }
                    case 4: /* Sumpf */
                        switch (mWay)
                        {
                            case 0: /* Weg */
                                switch (mWeather)
                                {
                                    case 0: return 15;
                                    default: return 10;
                                }
                            case 1: /* Pfad */
                                switch (mWeather)
                                {
                                    case 0: return 9;
                                    default: return 6;
                                }
                            case 2: /* Querfeldein */
                            default:
                                switch (mWeather)
                                {
                                    case 0: return 3;
                                    default: return 2;
                                }
                        }
                    case 5: /*Dschungel*/
                        switch (mWay)
                        {
                            case 0: /*Pfad*/ return 12; // Wetter immer gleich
                            case 1: /*Querfeldein*/
                            default: return 4; // Wetter immer gleich
                        }
                    case 6: /*Dschungel, bergig*/
                        return 1; // Wetter immer gleich, keine Pfade
                    case 7: /*Geröllwüste*/
                        return 21; // Wetter immer gleich, keine Wege
                    case 8: /*Sandwüste*/
                        return 18; // Wetter immer gleich, keine Wege
                    case 9: /*Gletscher / Eis */
                    default:
                        return 1; // Wetter egal, keine Wege
                }
            case Karren:
                switch (mTerrain)
                {
                    case 0: /* eben, offen */
                        switch (mWay)
                        {
                            case 0: /* gepflastert */
                                switch (mWeather)
                                {
                                    case 0: return 27.5;
                                    case 1: return 27.5;
                                    default: return 20;
                                }
                            case 1: /* strasse */
                                switch (mWeather)
                                {
                                    case 0: return 25;
                                    default: return 20;
                                }
                            case 2: /* weg */
                                switch (mWeather)
                                {
                                    case 0: return 20;
                                    default: return 15;
                                }
                            case 3: /* querfeldein */
                            default:
                                switch (mWeather)
                                {
                                    case 0: return 12;
                                    case 1: return 9;
                                    case 2: return 8;
                                    default: return 4; // tiefschnee
                                }
                        }
                    case 1: /* lichter wald */
                        switch (mWeather) // nur querfeldein
                        {
                            case 0: return 8;
                            case 1: return 8;
                            default: return 6;
                        }
                    case 2: /* Gebirge */
                        switch (mWeather) // nur mit weg
                        {
                            case 0: return 5;
                            default: return 3;
                        }
                    case 3: /* Sumpf */
                        switch (mWeather) // nur mit weg
                        {
                            case 0: return 12.5;
                            default: return 7;
                        }
                    case 4: /* Geröllwüste */
                    default:
                        return 15; // immer trocken, keine wege
                }
            case Fuhrwerk:
                switch (mTerrain)
                {
                    case 0: /* eben, offen */
                        switch (mWay)
                        {
                            case 0: /* gepflastert */
                                switch (mWeather)
                                {
                                    case 0: return 36;
                                    case 1: return 36;
                                    default: return 24;
                                }
                            case 1: /* strasse */
                                switch (mWeather)
                                {
                                    case 0: return 30;
                                    default: return 24;
                                }
                            case 2: /* weg */
                                switch (mWeather)
                                {
                                    case 0: return 24;
                                    default: return 18;
                                }
                            case 3: /* querfeldein */
                            default:
                                switch (mWeather)
                                {
                                    case 0: return 18;
                                    case 1: return 12;
                                    case 2: return 10;
                                    default: return 4; // tiefschnee
                                }
                        }
                    case 1: /* lichter wald */
                        switch (mWeather) // nur querfeldein
                        {
                            case 0: return 8;
                            case 1: return 8;
                            default: return 6;
                        }
                    case 2: /* Gebirge */
                        switch (mWeather) // nur mit weg
                        {
                            case 0: return 6;
                            default: return 3;
                        }
                    case 3: /* Sumpf */
                        switch (mWeather) // nur mit weg
                        {
                            case 0: return 15;
                            default: return 8;
                        }
                    case 4: /* Geröllwüste */
                    default:
                        return 18; // immer trocken, keine wege
                }
            case Kutsche:
            default:
                switch (mTerrain)
                {
                    case 0: /* eben, offen */
                        switch (mWay)
                        {
                            case 0: /* gepflastert */
                                switch (mWeather)
                                {
                                    case 0: return 60;
                                    case 1: return 60;
                                    default: return 36;
                                }
                            case 1: /* strasse */
                                switch (mWeather)
                                {
                                    case 0: return 50;
                                    default: return 36;
                                }
                            case 2: /* weg */
                                switch (mWeather)
                                {
                                    case 0: return 40;
                                    default: return 30;
                                }
                            case 3: /* querfeldein */
                            default:
                                switch (mWeather)
                                {
                                    case 0: return 18;
                                    case 1: return 12;
                                    case 2: return 10;
                                    default: return 4; // tiefschnee
                                }
                        }
                    case 1: /* lichter wald */
                        switch (mWeather) // nur querfeldein
                        {
                            case 0: return 8;
                            case 1: return 8;
                            default: return 6;
                        }
                    case 2: /* Gebirge */
                        switch (mWeather) // nur mit weg
                        {
                            case 0: return 10;
                            default: return 4;
                        }
                    case 3: /* Sumpf */
                        switch (mWeather) // nur mit weg
                        {
                            case 0: return 18;
                            default: return 8;
                        }
                    case 4: /* Geröllwüste */
                    default:
                        return 21; // immer trocken, keine wege
                }
        }
    }

    private static final String[][] sTerrains =
            {
                    // Fussmarsch
                    {"Eben, offen", "Lichter Wald", "Dichter Wald", "Gebirge", "Hochgebirge", "Sumpf",
                     "Dschungel", "Dschungel, bergig", "Geröllwüste", "Sandwüste", "Gletscher / Eis"},
                    // Wanderritt
                    {"Eben, offen", "Lichter Wald", "Dichter Wald", "Gebirge", "Sumpf",
                     "Dschungel", "Dschungel, bergig", "Geröllwüste", "Sandwüste", "Gletscher / Eis"},
                    // Karren
                    {"Eben, offen", "Lichter Wald", "Gebirge", "Sumpf", "Geröllwüste"},
                    // Fuhrwerk
                    {"Eben, offen", "Lichter Wald", "Gebirge", "Sumpf", "Geröllwüste"},
                    // Kutsche
                    {"Eben, offen", "Lichter Wald", "Gebirge", "Sumpf", "Geröllwüste"},
                    // Schiff
                    {"Fluss / See", "Meer"},
                    // Schnee
                    {"Eben, offen", "Lichter Wald", "Gebirge", "Hügelig", "Sumpf", "Gletscher / Eis"}
            };
}
