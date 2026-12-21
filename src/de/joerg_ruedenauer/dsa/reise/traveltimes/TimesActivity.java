package de.joerg_ruedenauer.dsa.reise.traveltimes;

import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import de.joerg_ruedenauer.dsa.reise.ActivityBase;
import de.joerg_ruedenauer.dsa.reise.MainActivity;
import de.joerg_ruedenauer.dsa.reise.MainFragment;
import de.joerg_ruedenauer.dsa.reise.State;
import de.joerg_ruedenauer.dsa.reise.events.Events;
import de.joerg_ruedenauer.dsa.reise.groups.GroupStorage;
import dsa.suite.reise.R;

import android.app.AlertDialog;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class TimesActivity extends ActivityBase {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.traveltimes_activity);
        registerGestures();
        GroupStorage.readGroups(getSharedPreferences(GroupStorage.PREFS_NAME, Activity.MODE_PRIVATE));
        StageStorage.readStages(getSharedPreferences(StageStorage.PREFS_NAME, Activity.MODE_PRIVATE), getPreferences(MODE_PRIVATE));
        initViewButtons();
        initEvents();
    }

    protected Dialog onCreateDialog(int id) {
        if (id == StagesFragment.REALLY_DELETE) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage(R.string.reallyDeleteStage)
                    .setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int id) {
                            StagesFragment fragment = (StagesFragment)getSupportFragmentManager().findFragmentById(R.id.stages_fragment);
                            fragment.doDeleteStage();
                        }
                    })
                    .setNegativeButton(R.string.no, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int id) {
                        }
                    });
            AlertDialog alert = builder.create();
            return alert;
        }
        else if (id == ABOUT) {
            return super.onCreateDialog(id);
        }
        return null;
    }

    protected void switchToPart(int part) {
        if (part != TIMES_VIEW)
            switchToMainActivity(part);
    }

    protected void switchBackward() {
        switchToMainActivity(CALENDAR_VIEW);
    }

    protected void switchForward() {
    }

    private void switchToMainActivity(int view) {
        Intent intent = new Intent(getBaseContext(), MainActivity.class);
        intent.putExtra(MainFragment.VIEW_TO_SHOW, view);
        startActivity(intent);
        finish();
    }

    @Override
    public void eventsRead() {
        TimesFragment fragment = (TimesFragment)getSupportFragmentManager().findFragmentById(R.id.times_fragment);
        fragment.eventsRead();
    }
}
