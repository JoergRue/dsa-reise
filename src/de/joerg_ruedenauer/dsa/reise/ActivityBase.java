package de.joerg_ruedenauer.dsa.reise;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.SearchManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.gesture.Gesture;
import android.gesture.GestureLibraries;
import android.gesture.GestureLibrary;
import android.gesture.GestureOverlayView;
import android.gesture.Prediction;
import android.graphics.Color;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceManager;
import android.support.v4.app.FragmentActivity;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

import java.util.ArrayList;

import de.joerg_ruedenauer.dsa.reise.dates.Date;
import de.joerg_ruedenauer.dsa.reise.events.Events;
import de.joerg_ruedenauer.dsa.reise.groups.Groups;
import de.joerg_ruedenauer.dsa.reise.weather.Climate;
import de.joerg_ruedenauer.dsa.reise.weather.Weather;
import dsa.suite.reise.R;

/**
 * Created by Joerg on 26.12.13.
 */
public abstract class ActivityBase extends FragmentActivity implements Events.IEventsConsumer, SharedPreferences.OnSharedPreferenceChangeListener {

    private static Boolean sSearchViewAvailable = null;

    public static final int TIMES_VIEW = 3;
    public static final int CALENDAR_VIEW = 2;
    public static final int WEATHER_VIEW = 1;
    public static final int EVENTS_VIEW = 0;

    protected static final int ABOUT = 53;

    protected static final String YEAR_PREF = "Year";
    protected static final String MONTH_PREF = "Month";
    protected static final String DATECALC_PREF = "DateCalc";
    protected static final String DAY_PREF = "Day";
    protected static final String DATE_PREF = "Date";

    protected static final String HAS_WEATHER = "HasWeather";
    protected static final String CUR_WEATHER = "_CUR";
    protected static final String HAS_LAST_WEATHER = "HasLastWeather";
    protected static final String LAST_WEATHER = "_LAST";

    protected ImageButton calendarButton;
    protected ImageButton weatherButton;
    protected ImageButton eventsButton;
    protected ImageButton timesButton;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        prefs.registerOnSharedPreferenceChangeListener(this);
    }

    protected void initEvents() {
        Events.createInstance(this, this, true);
    }

    protected void onDestroy() {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        prefs.unregisterOnSharedPreferenceChangeListener(this);
        Events.destroyInstance();
        super.onDestroy();
    }

    protected void onNewIntent(Intent intent) {
        Events.createInstance(this, this, false);
    }

    protected void initViewButtons() {
        calendarButton = (ImageButton)doFindViewById(R.id.calendarButton);
        calendarButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchToPart(CALENDAR_VIEW);
            }
        });
        weatherButton = (ImageButton)doFindViewById(R.id.weatherButton);
        weatherButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchToPart(WEATHER_VIEW);
            }
        });
        eventsButton = (ImageButton)doFindViewById(R.id.eventsButton);
        eventsButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                switchToPart(EVENTS_VIEW);
            }
        });
        timesButton = (ImageButton)doFindViewById(R.id.timesButton);
        timesButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                switchToPart(TIMES_VIEW);
            }
        });
    }

    protected View doFindViewById(int id) {
        return findViewById(id);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.optionsmenu, menu);

        if (sSearchViewAvailable == null) {
            try {
                SearchViewWrapper.checkAvailable();
                sSearchViewAvailable = true;
            }
            catch (Throwable t) {
                sSearchViewAvailable = false;
            }
        }

        if (sSearchViewAvailable == true) {
            SearchManager searchManager = (SearchManager) getSystemService(Context.SEARCH_SERVICE);
            SearchViewWrapper.configureSearchView(menu.findItem(R.id.searchMenuItem), searchManager, getComponentName());
        }

        return true;
    }

    protected abstract void switchToPart(int part);
    protected abstract void switchForward();
    protected abstract void switchBackward();

    protected void registerGestures()	{
        final GestureLibrary gesturelib = GestureLibraries.fromRawResource(this, R.raw.gestures);
        gesturelib.load();
        GestureOverlayView gestureOverlay = (GestureOverlayView)findViewById(R.id.gestureOverlayView1);
        gestureOverlay.setUncertainGestureColor(Color.TRANSPARENT);
        gestureOverlay.setGestureColor(Color.TRANSPARENT);
        gestureOverlay.addOnGesturePerformedListener(new GestureOverlayView.OnGesturePerformedListener() {
            @Override
            public void onGesturePerformed(GestureOverlayView overlay, Gesture gesture) {
                ArrayList<Prediction> predictions = gesturelib.recognize(gesture);
                for (Prediction prediction : predictions) {
                    if (prediction.score > 1.0) {
                        if (prediction.name.equals("swipe_left")) {
                            switchForward();
                        }
                        else if (prediction.name.equals("swipe_right")) {
                            switchBackward();
                        }
                        break;
                    }
                }
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        switch (menuItem.getItemId())
        {
            case R.id.eventsMenuItem:
                switchToPart(EVENTS_VIEW);
                break;
            case R.id.weatherMenuItem:
                switchToPart(WEATHER_VIEW);
                break;
            case R.id.calendarMenuItem:
                switchToPart(CALENDAR_VIEW);
                break;
            case R.id.timesMenuItem:
                switchToPart(TIMES_VIEW);
                break;
            case R.id.aboutMenuItem:
                showDialog(ABOUT);
                break;
            case R.id.searchMenuItem:
                onSearchRequested();
                break;
            case R.id.exitMenuItem:
                finish();
                break;
            case R.id.prefsMenuItem: {
                Intent intent = new Intent(this, SettingsActivity.class);
                startActivity(intent);
                break;
            }
            case R.id.groupsMenuItem:
            {
                Intent intent = new Intent(this, GroupActivity.class);
                startActivity(intent);
            }
            break;
            default:
                break;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    protected void climateRuleSelected(int item) {
    }

    public void onSharedPreferenceChanged(SharedPreferences prefs, String key) {
        if (key.equals(SettingsActivity.WEATHER_RULE_KEY)) {
            SharedPreferences myPrefs = PreferenceManager.getDefaultSharedPreferences(this);
            climateRuleSelected(Integer.parseInt(myPrefs.getString(key, "0")));
        }
    }

    protected Dialog onCreateDialog(int id) {
        if (id == ABOUT) {
            final Dialog dialog = new Dialog(this);
            dialog.setContentView(R.layout.about);
            dialog.setTitle(R.string.app_name);
            Button okButton = (Button)dialog.findViewById(R.id.okButton);
            okButton.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });
            return dialog;
        }
        else {
            return super.onCreateDialog(id);
        }
    }

    private static Boolean sBackupManagerAvailable = null;
    private BackupManagerWrapper mBackupManagerWrapper = null;

    public void saveWeather(SharedPreferences.Editor editor) {
        editor.putBoolean(HAS_WEATHER + Groups.getInstance().getActiveGroupSuffix(), true);
        State.getInstance().getWeather().save(editor, CUR_WEATHER + Groups.getInstance().getActiveGroupSuffix());
        Weather oldWeather = State.getInstance().getLastWeather();
        editor.putBoolean(HAS_LAST_WEATHER + Groups.getInstance().getActiveGroupSuffix(), oldWeather != null);
        if (oldWeather != null) {
            oldWeather.save(editor, LAST_WEATHER + Groups.getInstance().getActiveGroupSuffix());
        }
    }

    public void saveDate() {
        Date date = State.getInstance().getDate();
        SharedPreferences.Editor editor = getPreferences(MODE_PRIVATE).edit();
        editor.putInt(YEAR_PREF + Groups.getInstance().getActiveGroupSuffix(), date.getYear());
        editor.putInt(MONTH_PREF + Groups.getInstance().getActiveGroupSuffix(), date.getMonth());
        editor.putInt(DAY_PREF + Groups.getInstance().getActiveGroupSuffix(), date.getDay());
        editor.putInt(DATECALC_PREF + Groups.getInstance().getActiveGroupSuffix(), State.getInstance().getInputCalc().ordinal());
        saveWeather(editor);
        editor.commit();
        requestBackup();
    }

    public void maybeChangeWeather() {
        Weather oldWeather = State.getInstance().getWeather();
        Weather newWeather = Climate.changeWeather(oldWeather,
                State.getInstance().getClimate(), State.getInstance().getDate().getMonth());
        if (newWeather != oldWeather) {
            State.getInstance().setLastWeather(oldWeather);
            State.getInstance().setWeather(newWeather);
        }
    }

    public void rerollWeather() {
        Weather newWeather = Climate.rollWeather(State.getInstance().getClimate(), State.getInstance().getDate().getMonth());
        State.getInstance().setWeather(newWeather);
    }

    public void requestBackup() {
        if (sBackupManagerAvailable == null) {
            try {
                BackupManagerWrapper.checkAvailable();
                sBackupManagerAvailable = true;
            }
            catch (Throwable t) {
                sBackupManagerAvailable = false;
            }
        }

        if (sBackupManagerAvailable == true) {
            if (mBackupManagerWrapper == null) {
                mBackupManagerWrapper = new BackupManagerWrapper(this.getApplicationContext());
            }
            mBackupManagerWrapper.dataChanged();
        }
    }

}
