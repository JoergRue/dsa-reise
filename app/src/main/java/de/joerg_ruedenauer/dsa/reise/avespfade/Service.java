package de.joerg_ruedenauer.dsa.reise.avespfade;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

import de.joerg_ruedenauer.dsa.reise.traveltimes.Stage;
import de.joerg_ruedenauer.dsa.reise.traveltimes.Stages;
import de.joerg_ruedenauer.dsa.reise.traveltimes.Times;

/**
 * Created by Joerg on 01.05.2014.
 */
public class Service {

    public static KnownPoint[] getKnownPoints()
    {
        try {
            final String url = "http://avespfade.de/ajax/autocomplete.php";
            RestTemplate restTemplate = new RestTemplate();
            restTemplate.getMessageConverters().add(new MappingTextHttpMessageConverter());
            ResponseEntity<KnownPoint[]> result = restTemplate.getForEntity(url, KnownPoint[].class);
            if (result.getBody() == null) {
                sLastError = "" + result.getStatusCode();
            }
            if (result.getBody().length == 0) {
                sLastError = "Keine Orte erhalten.";
            }
            return result.getBody();
        }
        catch (Exception e) {
            sLastError = e.getLocalizedMessage();
            return null;
        }
    }

    public static List<Stage> getRoute(int startPoint, int endPoint, Options options, Context context) {
        try {
            final String url = "http://www.avespfade.de/ajax/weg.php?orte[]={ort1}&orte[]={ort2}&land={landspeed}&fluss={flussspeed}&meer={meerspeed}&opt_land={land}&opt_fluss={fluss}&opt_meer={meer}&opt_alt={alt}&opt_wechsel={wechsel}";
            RestTemplate restTemplate = new RestTemplate();
            restTemplate.getMessageConverters().add(new MappingTextHttpMessageConverter());
            ResponseEntity<Route[]> result = restTemplate.getForEntity(url, Route[].class,
                    startPoint, endPoint,
                    options.getLandSpeed(), options.getRiverSpeed(), options.getSeaSpeed(),
                    options.isUseLand(), options.isUseRiver(), options.isUseSea(),
                    false, false);
            if (result.getBody() == null || result.getBody().length == 0) {
                sLastError = "" + result.getStatusCode();
                return new ArrayList<Stage>();
            }
            if (result.getBody()[0].getGesamtweg() == null || result.getBody()[0].getGesamtweg().length < 2) {
                sLastError = "Keine Route gefunden.";
                return new ArrayList<Stage>();
            }
            return ConvertRouteToStages(result.getBody()[0], context);
        }
        catch (Exception e) {
            sLastError = e.getLocalizedMessage();
            return null;
        }
    }

    private static List<Stage> ConvertRouteToStages(Route route, Context context) {
        Times.TravelMode travelMode = getTravelMode(route.getGesamtweg()[1].getStreckentyp(), context);
        int terrain = getTerrain(route.getGesamtweg()[1].getStreckentyp(), context);
        int wayOrShip = getWayOrShip(route.getGesamtweg()[1].getStreckentyp(), context);
        double distance = route.getGesamtweg()[1].getDist();
        if (distance < 0)
            throw new IllegalArgumentException("Negative Streckenlänge (" + distance + ") erhalten");
        String start = route.getGesamtweg()[0].getName();
        if (start == null || start.length() == 0)
            start = "Unbekannt";
        List<Stage> stages = new ArrayList<Stage>();
        for (int i = 2; i < route.getGesamtweg().length; ++i) {
            int streckentyp = route.getGesamtweg()[i].getStreckentyp();
            Times.TravelMode travelMode2 = getTravelMode(streckentyp, context);
            int terrain2 = getTerrain(streckentyp, context);
            int wayOrShip2 = getWayOrShip(streckentyp, context);
            if (travelMode2 != travelMode || terrain2 != terrain || wayOrShip2 != wayOrShip) {
                // conditions changed --> new stage
                String end = route.getGesamtweg()[i-1].getName();
                if (end == null || end.length() == 0)
                    end = "Unbekannt";
                Stage stage = new Stage(Stages.getInstance().getNextId(),
                        travelMode, terrain, wayOrShip, 0,
                        start, end, (int)Math.round(distance));
                stages.add(stage);
                Stages.getInstance().setNextId(stage.getId() + 1);
                travelMode = travelMode2;
                terrain = terrain2;
                wayOrShip = wayOrShip2;
                distance = route.getGesamtweg()[i].getDist();
                start = end;
            }
            else {
                distance += route.getGesamtweg()[i].getDist();
            }
        }
        // don't forget last stage
        String end = route.getGesamtweg()[route.getGesamtweg().length-1].getName();
        if (end == null || end.length() == 0)
            end = "Unbekannt";
        Stage stage = new Stage(Stages.getInstance().getNextId(),
                travelMode, terrain, wayOrShip, 0,
                start, end, (int)Math.round(distance));
        stages.add(stage);
        Stages.getInstance().setNextId(stage.getId() + 1);
        return stages;
    }

    private static Times.TravelMode getTravelMode(int streckentyp, Context context) {
        if (streckentyp >= 1 && streckentyp <= Gesamtweg.WayType.values().length) {
            Gesamtweg.WayType wayType = Gesamtweg.WayType.values()[streckentyp-1];
            switch (wayType) {
                case Stromauf:
                case Stromab:
                case See:
                case Meer:
                    return Times.TravelMode.Schiff;
                case Reichsstrasse:
                case Strasse:
                case Weg:
                case Wald:
                case Gebirge:
                case Wueste:
                case Gelaende:
                case Gebirgspass:
                default:
                {
                    SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
                    return Times.TravelMode.values()[Integer.parseInt(prefs.getString("land_movement", "0"))];
                }
            }
        }
        else {
            throw new IllegalArgumentException("Unbekannter Streckentyp '" + streckentyp + "'");
        }
    }

    private static int getTerrain(int streckentyp, Context context) {
        Gesamtweg.WayType wayType = Gesamtweg.WayType.values()[streckentyp-1];
        switch (wayType) {
            case Stromauf:
            case Stromab:
            case See:
                return 0;
            case Meer:
                return 1;
            case Reichsstrasse:
            case Strasse:
            case Weg:
                return 0;
            case Wald:
                return 1;
            case Gebirge:
                return 3;
            case Wueste:
            {
                SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
                Times.TravelMode mode = Times.TravelMode.values()[Integer.parseInt(prefs.getString("land_movement", "0"))];
                switch (mode)
                {
                    case Wanderritt:
                        return 8;
                    default:
                        return 9;
                }
            }
            case Gelaende:
                return 0;
            case Gebirgspass:
                return 3;
            default:
                return 0;
        }
    }

    public static int getWayOrShip(int streckentyp, Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        Gesamtweg.WayType wayType = Gesamtweg.WayType.values()[streckentyp-1];
        switch (wayType) {
            case Stromauf:
                return Integer.parseInt(prefs.getString("river_movement", "0"));
            case Stromab:
                switch (Integer.parseInt(prefs.getString("river_movement", "0"))) {
                    case 6: return 6;
                    case 4: return 5;
                    case 2: return 3;
                    case 0:
                    default:
                        return 1;
                }
            case See:
                return Integer.parseInt(prefs.getString("river_movement", "0"));
            case Meer:
                return Integer.parseInt(prefs.getString("sea_movement", "0"));
            case Reichsstrasse:
                return 0;
            case Strasse:
                return 1;
            case Weg:
                return 2;
            case Wald:
                return 0;
            case Gebirge:
                return 1;
            case Wueste:
                return 0;
            case Gelaende:
                return 4;
            case Gebirgspass:
                return 0;
            default:
                return 0;
        }
    }

    public static String getLastError() {
        String result = sLastError;
        sLastError = null;
        return result;
    }

    private static String sLastError = "";
}
