package de.joerg_ruedenauer.dsa.reise;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemSelectedListener;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;

import java.util.ArrayList;

import de.joerg_ruedenauer.dsa.reise.dates.Date;
import de.joerg_ruedenauer.dsa.reise.dates.DateCalc;
import de.joerg_ruedenauer.dsa.reise.dates.Weeks;
import de.joerg_ruedenauer.dsa.reise.events.Events;
import de.joerg_ruedenauer.dsa.reise.events.Holidays;
import de.joerg_ruedenauer.dsa.reise.events.RandomEvents;
import de.joerg_ruedenauer.dsa.reise.groups.GroupStorage;
import de.joerg_ruedenauer.dsa.reise.groups.Groups;
import de.joerg_ruedenauer.dsa.reise.traveltimes.TimesActivity;
import de.joerg_ruedenauer.dsa.reise.weather.Climate;
import de.joerg_ruedenauer.dsa.reise.weather.Weather;
import dsa.suite.reise.R;

public class MainActivity extends ActivityBase {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_activity);
        registerGestures();
        GroupStorage.readGroups(getSharedPreferences(GroupStorage.PREFS_NAME, Activity.MODE_PRIVATE));
        initViewButtons();
        initEvents();
    }

    private MainFragment getMainFragment() {
        return (MainFragment)getSupportFragmentManager().findFragmentById(R.id.main_fragment);
    }

    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        getMainFragment().handleIntent(intent);
    }

    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        getMainFragment().setListen(false);
        super.onRestoreInstanceState(savedInstanceState);
        getMainFragment().setListen(true);
    }

    protected void switchToPart(int part) {
        if (part == TIMES_VIEW) {
            switchToTimesActivity();
        }
        else {
            getMainFragment().switchToView(part);
        }
    }

    public void switchToTimesActivity() {
        Intent intent = new Intent(getBaseContext(), TimesActivity.class);
        startActivity(intent);
        finish();
    }

    protected Dialog onCreateDialog(int id) {
        if (id == ABOUT) {
            return super.onCreateDialog(id);
        }
        else {
            return getMainFragment().onCreateDialog(id);
        }
    }

    public void onBackPressed() {
        if (State.getInstance().historyBack()) {
            Date date = State.getInstance().getDate();
            getMainFragment().updateDateInputs(State.getInstance().getInputCalc(), date);
            if (State.getInstance().getLastWeather() != null) {
                State.getInstance().setWeather(State.getInstance().getLastWeather());
                State.getInstance().setLastWeather(null);
            }
            saveDate();
            getMainFragment().dateChanged();
        }
        else {
            super.onBackPressed();
        }
    }

    protected void switchForward() {
        getMainFragment().switchForward();
    }

    protected void switchBackward() {
        getMainFragment().switchBackward();
    }

    @Override
    public void eventsRead() {
        getMainFragment().eventsRead();
    }

    @Override
    protected void climateRuleSelected(int item) {
        getMainFragment().climateRuleSelected(item);
    }

    @Override
    protected void onPrepareDialog(int id, Dialog dialog) {
        getMainFragment().onPrepareDialog(id, dialog);
    }
}