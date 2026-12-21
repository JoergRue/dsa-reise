package de.joerg_ruedenauer.dsa.reise.traveltimes;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import java.util.List;

import de.joerg_ruedenauer.dsa.reise.avespfade.KnownPoint;
import de.joerg_ruedenauer.dsa.reise.avespfade.KnownPoints;
import de.joerg_ruedenauer.dsa.reise.avespfade.Options;
import de.joerg_ruedenauer.dsa.reise.avespfade.Service;
import dsa.suite.reise.R;

/**
 * Created by Joerg on 28.12.13.
 */
public class DistancesActivity extends Activity {

    public static final String MOVEMENT_TYPE = "MovementType";

    public static final String START_POINT = "StartPoint";
    public static final String END_POINT = "EndPoint";
    public static final String DISTANCE = "Distance";
    public static final String HAS_STAGES = "HasStages";
    public static final String STAGES = "Stages";

    private ProgressDialog mProgressDialog;

    private class KnownPointsRetrieval extends AsyncTask<Void, Void, KnownPoint[]> {
        protected KnownPoint[] doInBackground(Void... params) {
            return Service.getKnownPoints();
        }

        protected void onPostExecute(KnownPoint[] points) {
            mProgressDialog.dismiss();
            if (points != null) {
                KnownPoints.getInstance().setKnownPoints(points);
            }
            pointsRetrieved();
        }
    }

    private KnownPointsRetrieval mKnownPointsRetrievalTask;

    private void pointsRetrieved() {
        String[] points = KnownPoints.getInstance().getKnownPoints();
        if (points == null) {
            Toast.makeText(getBaseContext(), "Fehler: " + Service.getLastError(), Toast.LENGTH_LONG).show();
            points = Distances.getPoints(Times.TravelMode.values()[movementType]);
            avesPfadeButton.setEnabled(false);
        }
        else {
            avesPfadeButton.setEnabled(true);
        }
        ArrayAdapter<CharSequence> adapter = new ArrayAdapter<CharSequence>(this,
                android.R.layout.simple_dropdown_item_1line,
                points);
        startTextView.setAdapter(adapter);
        ArrayAdapter<CharSequence> adapter2 = new ArrayAdapter<CharSequence>(this,
                android.R.layout.simple_dropdown_item_1line,
                points);
        endTextView.setAdapter(adapter2);
        mKnownPointsRetrievalTask = null;
    }

    private int movementType;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.distances);

        startTextView = (AutoCompleteTextView)findViewById(R.id.startPointTextView);
        endTextView = (AutoCompleteTextView)findViewById(R.id.endpointTextView);

        Intent intent = getIntent();

        movementType = intent.getIntExtra(MOVEMENT_TYPE, 0);
        String start = intent.getStringExtra(START_POINT);
        String end = intent.getStringExtra(END_POINT);
        int distance = intent.getIntExtra(DISTANCE, 0);
        if (movementType < 0 || movementType >= Times.TravelMode.values().length)
            movementType = 0;

        avesPfadeButton = (ImageButton)findViewById(R.id.avesPfadeButton);
        avesPfadeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                callAvesPfade();
            }
        });

        String[] points = KnownPoints.getInstance().getKnownPoints();
        if (points == null) {
            avesPfadeButton.setEnabled(false);
            mProgressDialog = ProgressDialog.show(this, "", "Hole Orte von avespfade.de ...", true);
            mKnownPointsRetrievalTask = new KnownPointsRetrieval();
            mKnownPointsRetrievalTask.execute();
        }
        else {
            pointsRetrieved();
        }

        startTextView.setText(start);
        endTextView.setText(end);

        distanceText = (EditText)findViewById(R.id.distanceEdit);
        if (distance != 0)
            distanceText.setText("" + distance);

        cancelButton = (Button)findViewById(R.id.cancelButton);
        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setResult(RESULT_CANCELED);
                finish();
            }
        });
        okButton = (Button)findViewById(R.id.okButton);
        okButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (checkData()) {
                    setOKResult();
                    finish();
                }
            }
        });
    }

    private Options getAvesPfadeOptions() {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);

        Options options = new Options();
        options.setUseLand(prefs.getBoolean("allow_land", true));
        options.setUseRiver(prefs.getBoolean("allow_river", true));
        options.setUseSea(prefs.getBoolean("allow_sea", true));
        Times times = new Times();
        times.setTravelMode(Times.TravelMode.values()[Integer.parseInt(prefs.getString("land_movement", "0"))]);
        times.setWeather(0);
        times.setTerrain(0); // eben, offen
        times.setWay(1); // normale strasse
        options.setLandSpeed(times.getMilesPerDay() / 10.0);
        times.setTravelMode(Times.TravelMode.Schiff);
        times.setWeather(0);
        times.setTerrain(0); // fluss
        times.setWay(Integer.parseInt(prefs.getString("river_movement", "0")));
        options.setRiverSpeed(times.getMilesPerDay() / 10.0);
        times.setTerrain(1); // meer
        times.setWay(Integer.parseInt(prefs.getString("sea_movement", "0")));
        options.setSeaSpeed(times.getMilesPerDay() / 10.0);
        return options;
    }

    private class RouteRetrieval extends AsyncTask<Object, Void, List<Stage>> {
        protected List<Stage> doInBackground(Object... params) {
            return Service.getRoute((int)(Integer)params[0], (int)(Integer)params[1], (Options)params[2], getBaseContext());
        }

        protected void onPostExecute(List<Stage> stages) {
            stagesRetrieved(stages);
        }
    }

    private RouteRetrieval mRouteRetrievalTask;

    private List<Stage> mStages = null;

    private void stagesRetrieved(List<Stage> stages) {
        mProgressDialog.dismiss();
        mProgressDialog = null;
        mRouteRetrievalTask = null;
        if (stages != null && stages.size() > 0) {
            int distance = 0;
            for (Stage stage : stages) {
                distance += stage.getMiles();
            }
            Toast.makeText(getBaseContext(), "Route hat " + stages.size() + " Etappen", Toast.LENGTH_SHORT).show();
            distanceText.setText("" + distance);
            mStages = stages;
        }
        else {
            Toast.makeText(getBaseContext(), "Fehler: " + Service.getLastError(), Toast.LENGTH_LONG).show();
        }
    }

    private void callAvesPfade() {
        if (startTextView.getText() == null || startTextView.getText().length() == 0) {
            Toast.makeText(getBaseContext(), "Bitte einen Startpunkt eingeben", Toast.LENGTH_SHORT).show();
            return;
        }
        if (endTextView.getText() == null || endTextView.getText().length() == 0) {
            Toast.makeText(getBaseContext(), "Bitte einen Endpunkt eingeben", Toast.LENGTH_SHORT).show();
            return;
        }
        String pointName1 = startTextView.getText().toString();
        String pointName2 = endTextView.getText().toString();
        int point1 = KnownPoints.getInstance().getPointId(pointName1);
        if (point1 == -1) {
            Toast.makeText(getBaseContext(), "Unbekannter Startpunkt", Toast.LENGTH_SHORT).show();
            return;
        }
        int point2 = KnownPoints.getInstance().getPointId(pointName2);
        if (point2 == -1) {
            Toast.makeText(getBaseContext(), "Unbekannter Endpunkt", Toast.LENGTH_SHORT).show();
            return;
        }

        mProgressDialog = ProgressDialog.show(this, "", "Hole Route von avespfade.de ...", true);
        mRouteRetrievalTask = new RouteRetrieval();
        mRouteRetrievalTask.execute(new Integer(point1), new Integer(point2), getAvesPfadeOptions());
    }

    private boolean checkData() {
        if (startTextView.getText() == null || startTextView.getText().length() == 0) {
            Toast.makeText(getBaseContext(), "Bitte einen Startpunkt eingeben", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (endTextView.getText() == null || endTextView.getText().length() == 0) {
            Toast.makeText(getBaseContext(), "Bitte einen Endpunkt eingeben", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            String distText = distanceText.getText().toString();
            if (distText == null || distText.length() == 0)
                return true;
            int distance = Integer.parseInt(distText);
            if (distance < 0) {
                Toast.makeText(getBaseContext(), "Die Distanz muss eine positive ganze Zahl sein", Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        catch (NumberFormatException e) {
            Toast.makeText(getBaseContext(), "Die Distanz muss eine positive ganze Zahl sein", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void setOKResult() {
        Intent intent = new Intent(getBaseContext(), TimesActivity.class);

        String start = startTextView.getText().toString();
        String end = endTextView.getText().toString();
        if (mStages != null && mStages.size() > 0 && mStages.get(0).getStart().equals(start) && mStages.get(mStages.size() - 1).getEnd().equals(end)) {
            // use calculated stages
            intent.putExtra(HAS_STAGES, true);
            intent.putExtra(STAGES, mStages.toArray(new Stage[mStages.size()]));
        }
        else {
            intent.putExtra(HAS_STAGES, false);
            intent.putExtra(START_POINT, start);
            intent.putExtra(END_POINT, end);
            String distText = distanceText.getText().toString();
            int distance = 0;
            if (distText != null && distText.length() > 0) {
                distance = Integer.parseInt(distText);
            }
            intent.putExtra(DISTANCE, distance);
        }
        setResult(RESULT_OK, intent);
    }

    AutoCompleteTextView startTextView;
    AutoCompleteTextView endTextView;
    EditText distanceText;
    ImageButton avesPfadeButton;
    Button okButton;
    Button cancelButton;
}
