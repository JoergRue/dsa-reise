package de.joerg_ruedenauer.dsa.reise.traveltimes;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.support.v4.app.FragmentActivity;

import de.joerg_ruedenauer.dsa.reise.groups.GroupStorage;
import dsa.suite.reise.R;

/**
 * Created by Joerg on 27.04.2014.
 */
public class StagesActivity extends FragmentActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.stages_activity);
        GroupStorage.readGroups(getSharedPreferences(GroupStorage.PREFS_NAME, Activity.MODE_PRIVATE));
        StageStorage.readStages(getSharedPreferences(StageStorage.PREFS_NAME, Activity.MODE_PRIVATE), getPreferences(MODE_PRIVATE));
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
        return null;
    }

}
