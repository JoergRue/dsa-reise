package de.joerg_ruedenauer.dsa.reise.traveltimes;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import de.joerg_ruedenauer.dsa.reise.ActivityBase;
import de.joerg_ruedenauer.dsa.reise.MainActivity;
import de.joerg_ruedenauer.dsa.reise.MainFragment;
import de.joerg_ruedenauer.dsa.reise.State;
import de.joerg_ruedenauer.dsa.reise.events.Events;
import de.joerg_ruedenauer.dsa.reise.groups.Groups;
import dsa.suite.reise.R;

/**
 * Created by Joerg on 27.04.14.
 */
public class TimesFragment extends Fragment {

    private boolean mListen = true;
    private Times mTimes;
    private Distances mDistances;

    @Override
    public  void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.traveltimes, container);
        return view;
    }

    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        twStrecke = (TextView)getActivity().findViewById(R.id.streckeTextView);
        twBewegung = (TextView)getActivity().findViewById(R.id.bewegungTextView);
        twGelaende = (TextView)getActivity().findViewById(R.id.gelaendeTextView);
        twWeg = (TextView)getActivity().findViewById(R.id.wegTextView);
        twWetter = (TextView)getActivity().findViewById(R.id.wetterTextView);
        twDauer = (TextView)getActivity().findViewById(R.id.dauerTextView);
        twMeilen = (TextView)getActivity().findViewById(R.id.meilenTextView);

        twZeit = (TextView)getActivity().findViewById(R.id.durationTextView);
        spBewegung = (Spinner)getActivity().findViewById(R.id.movementSpinner);
        spGelaende = (Spinner)getActivity().findViewById(R.id.gelaendeSpinner);
        etStrecke = (EditText)getActivity().findViewById(R.id.strecke);
        spWeg = (Spinner)getActivity().findViewById(R.id.waySpinner);
        spWetter = (Spinner)getActivity().findViewById(R.id.weatherSpinner);
        twMilesPerDay = (TextView)getActivity().findViewById(R.id.milesPerDayTextView);

        btManageStages = (Button)getActivity().findViewById(R.id.manageStagesButton);
        btToEvent = (ImageButton)getActivity().findViewById(R.id.toEventButton);

        if (!Events.getInstance().isReady()) {
            btToEvent.setEnabled(false);
        }

        mDistances = new Distances();
        mTimes = new Times();

        activeStageChanged();

        spBewegung.post(new Runnable() {
            public void run() {
                addEventHandlers();
            }
        });
    }

    private void addEventHandlers() {
        spBewegung.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (!mListen)
                    return;
                mListen = false;
                bewegungChanged(false, false);
                mListen = true;
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
        spGelaende.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (!mListen)
                    return;
                mListen = false;
                gelaendeChanged(false, false);
                mListen = true;
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
        spWeg.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (!mListen)
                    return;
                mListen = false;
                wegChanged(false, false);
                mListen = true;
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
        spWetter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (!mListen)
                    return;
                mListen = false;
                wetterChanged(false, false);
                mListen = true;
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
        etStrecke.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (!mListen)
                    return;
                mListen = false;
                streckeChanged(false);
                mListen = true;
            }
        });
        if (btManageStages != null) {
            btManageStages.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    manageStages();
                }
            });
        }
        btToEvent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                timeToEvent();
            }
        });
        hasAddedEventHandlers = true;
    }

    private void manageStages() {
        Intent intent = new Intent(getActivity(), StagesActivity.class);
        startActivity(intent);
    }

    private int oldActiveGroupId = 0;
    private int oldActiveStageId = 0;

    public void onPause() {
        super.onPause();
        oldActiveGroupId = Groups.getInstance().getActiveGroupId();
        oldActiveStageId = Stages.getInstance().getActiveStageId();
    }

    public void onResume() {
        super.onResume();
        if (Groups.getInstance().getActiveGroupId() != oldActiveGroupId) {
            StageStorage.readStages(getActivity().getSharedPreferences(StageStorage.PREFS_NAME, Activity.MODE_PRIVATE),
                    getActivity().getPreferences(Activity.MODE_PRIVATE));
            activeStageChanged();
        }
        else if (Stages.getInstance().getActiveStageId() != oldActiveStageId) {
            activeStageChanged();
        }
        else {
            streckeChanged(true);
        }
    }

    public void activeStageChanged() {
        mListen = false;
        Stage activeStage = Stages.getInstance().getActiveStage();

        mTimes.setTravelMode(activeStage.getTravelMode());
        mTimes.setTerrain(activeStage.getTerrain());
        mTimes.setWay(activeStage.getWayOrShip());
        mTimes.setWeather(activeStage.getWeatherOrTool());

        etStrecke.setText("" + activeStage.getMiles());
        spBewegung.setSelection(activeStage.getTravelMode().ordinal());
        bewegungChanged(true, false);
        mListen = true;
    }

    private void bewegungChanged(boolean keepSelection, boolean forceChange)
    {
        if (!keepSelection)
        {
            int newValue = spBewegung.getSelectedItemPosition();
            if (newValue == mTimes.getTravelMode().ordinal() && !forceChange)
                return;
            mTimes.setTravelMode(Times.TravelMode.values()[newValue]);
            Stage stage = Stages.getInstance().getActiveStage();
            stage.setTravelMode(Times.TravelMode.values()[newValue]);
            SharedPreferences.Editor editor = getActivity().getSharedPreferences(StageStorage.PREFS_NAME, Activity.MODE_PRIVATE).edit();
            StageStorage.storeStages(editor);
        }
        ArrayAdapter<CharSequence> adapter = new ArrayAdapter<CharSequence>(getActivity(),
                android.R.layout.simple_spinner_item,
                mTimes.getTerrains());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spGelaende.setAdapter(adapter);
        twWeg.setText(mTimes.getWayLabel());
        twWetter.setText(mTimes.getWeatherLabel());
        int terrain = keepSelection ? mTimes.getTerrain() : 0;
        spGelaende.setSelection(terrain);
        gelaendeChanged(keepSelection, true);
    }

    private void gelaendeChanged(boolean keepSelection, boolean forceChange)
    {
        if (!keepSelection)
        {
            int newValue = spGelaende.getSelectedItemPosition();
            if (newValue == mTimes.getTerrain() && !forceChange)
                return;
            mTimes.setTerrain(newValue);
            Stage stage = Stages.getInstance().getActiveStage();
            stage.setTerrain(newValue);
            SharedPreferences.Editor editor = getActivity().getSharedPreferences(StageStorage.PREFS_NAME, Activity.MODE_PRIVATE).edit();
            StageStorage.storeStages(editor);
        }
        ArrayAdapter<CharSequence> adapter = new ArrayAdapter<CharSequence>(getActivity(),
                android.R.layout.simple_spinner_item,
                mTimes.getWays());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spWeg.setAdapter(adapter);
        int way = keepSelection ? mTimes.getWay() : 0;
        spWeg.setSelection(way);
        wegChanged(keepSelection, true);
    }

    private void wegChanged(boolean keepSelection, boolean forceChange)
    {
        if (!keepSelection)
        {
            int newValue = spWeg.getSelectedItemPosition();
            if (newValue == mTimes.getWay() && !forceChange)
                return;
            mTimes.setWay(newValue);
            Stage stage = Stages.getInstance().getActiveStage();
            stage.setWayOrShip(newValue);
            SharedPreferences.Editor editor = getActivity().getSharedPreferences(StageStorage.PREFS_NAME, Activity.MODE_PRIVATE).edit();
            StageStorage.storeStages(editor);
        }
        ArrayAdapter<CharSequence> adapter = new ArrayAdapter<CharSequence>(getActivity(),
                android.R.layout.simple_spinner_item,
                mTimes.getWeatherChoices());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spWetter.setAdapter(adapter);
        int weather = keepSelection ? mTimes.getWeather() : 0;
        spWetter.setSelection(weather);
        wetterChanged(keepSelection, true);
    }

    private void wetterChanged(boolean keepSelection, boolean forceChange)
    {
        if (!keepSelection)
        {
            int newValue = spWetter.getSelectedItemPosition();
            if (newValue == mTimes.getWeather() && !forceChange)
                return;
            mTimes.setWeather(newValue);
            Stage stage = Stages.getInstance().getActiveStage();
            stage.setWeatherOrTool(newValue);
            SharedPreferences.Editor editor = getActivity().getSharedPreferences(StageStorage.PREFS_NAME, Activity.MODE_PRIVATE).edit();
            StageStorage.storeStages(editor);
        }
        twMilesPerDay.setText(String.format("%.1f", mTimes.getMilesPerDay()));
        streckeChanged(keepSelection);
    }

    private void streckeChanged(boolean keepSelection)
    {
        int val = 0;
        if (!keepSelection) {
            Editable editable = etStrecke.getText();
            String text = editable != null ? editable.toString() : "";
            try {
                val = text != null && text.length() > 0 ? Integer.parseInt(text) : 0;
                if (val < 0)
                    val = 0;
            } catch (NumberFormatException e) {
                Toast.makeText(getActivity().getBaseContext(), "Bitte eine ganze Zahl eingeben!", Toast.LENGTH_SHORT).show();
            }
            Stage stage = Stages.getInstance().getActiveStage();
            stage.setMiles(val);
            SharedPreferences.Editor editor = getActivity().getSharedPreferences(StageStorage.PREFS_NAME, Activity.MODE_PRIVATE).edit();
            StageStorage.storeStages(editor);
        }
        else {
            val = Stages.getInstance().getActiveStage().getMiles();
            etStrecke.setText("" + val);
        }
        double time = mTimes.calcTimeForWay(val);
        int days = (int) time;
        double remainder = time - days;
        time = days;
        if (remainder >= 0.25)
            if (remainder >= 0.75)
                time += 1;
            else
                time += 0.5;
        days = (int) time;
        if (Math.abs(time - (double)days) > 0.1 )
            twZeit.setText("ca. " + days + " 1/2 Tage");
        else
            twZeit.setText("ca. " + days + " Tage");
    }

    private void timeToEvent() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle(R.string.toevent);
        builder.setMessage("Ankunftsort:");
        final EditText input = new EditText(getActivity());
        Stage stage = Stages.getInstance().getActiveStage();
        if (stage.getEnd() != null && stage.getEnd().length() > 0) {
            input.setText(stage.getEnd());
        }
        builder.setView(input);
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                Editable editable = input.getText();
                String endPoint = editable != null ? editable.toString() : "";
                if (endPoint != null && endPoint.length() > 0) {
                    timeToEvent(endPoint);
                }
            }
        });
        builder.setNegativeButton("Abbrechen", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                // Canceled.
            }
        });
        builder.show();
    }

    private void timeToEvent(String endPoint) {
        State state = State.getInstance();
        int miles = Stages.getInstance().getActiveStage().getMiles();
        int days = (int)Math.ceil(mTimes.calcTimeForWay(miles));
        for (int i = 0; i < days; ++i) state.incDate(i == 0);
        String oldEvent = Events.getInstance().getEvent(State.getInstance().getDate());
        String newEvent = (oldEvent == null || oldEvent.length() == 0) ? "" : oldEvent + "\n";
        newEvent += "Ankunft: " + endPoint;
        Events.getInstance().setEvent(State.getInstance().getDate(), newEvent, true);
        Intent intent = new Intent(getActivity().getBaseContext(), MainActivity.class);
        intent.putExtra(MainFragment.VIEW_TO_SHOW, ActivityBase.EVENTS_VIEW);
        intent.setAction(MainFragment.ACTION_GO_TO_DATE);
        intent.putExtra(MainFragment.DATE_DATA_DAY, state.getDate().getDay());
        intent.putExtra(MainFragment.DATE_DATA_MONTH, state.getDate().getMonth());
        intent.putExtra(MainFragment.DATE_DATA_YEAR, state.getDate().getYear());
        startActivity(intent);
        getActivity().finish();
    }

    public void eventsRead() {
        btToEvent.setEnabled(true);
        if (!hasAddedEventHandlers) {
            addEventHandlers();
        }
    }

    private boolean hasAddedEventHandlers = false;

    TextView twStrecke;
    TextView twBewegung;
    TextView twGelaende;
    TextView twWeg;
    TextView twWetter;
    TextView twDauer;
    TextView twZeit;
    TextView twMeilen;
    TextView twMilesPerDay;

    EditText etStrecke;
    Spinner spBewegung;
    Spinner spGelaende;
    Spinner spWeg;
    Spinner spWetter;

    Button btManageStages;
    ImageButton btToEvent;
}
