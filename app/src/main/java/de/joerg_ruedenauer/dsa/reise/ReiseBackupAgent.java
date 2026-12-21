package de.joerg_ruedenauer.dsa.reise;

import java.io.IOException;

import de.joerg_ruedenauer.dsa.reise.events.Events;
import android.app.backup.BackupAgentHelper;
import android.app.backup.BackupDataInput;
import android.app.backup.BackupDataOutput;
import android.app.backup.FileBackupHelper;
import android.app.backup.SharedPreferencesBackupHelper;
import android.os.ParcelFileDescriptor;

public class ReiseBackupAgent extends BackupAgentHelper {

    // The name of the SharedPreferences file
    static final String PREFS = "de.joerg_ruedenauer.dsa.reise.MainActivity";

    // A key to uniquely identify the set of backup data
    static final String PREFS_BACKUP_KEY = "prefs";

    // Allocate a helper and add it to the backup agent
    @Override
    public void onCreate() {
        SharedPreferencesBackupHelper helper = new SharedPreferencesBackupHelper(this, PREFS);
        addHelper(PREFS_BACKUP_KEY, helper);
        FileBackupHelper hosts = new FileBackupHelper(this,
        	    "../databases/" + Events.DATABASE_NAME);
        addHelper(Events.DATABASE_NAME, hosts);
    }
    
    public void onBackup(ParcelFileDescriptor oldState, BackupDataOutput data,
            ParcelFileDescriptor newState) throws IOException {
    	synchronized(Events.sDataLock) {
    		super.onBackup(oldState, data, newState);
    	}
    }
    
    public void onRestore(BackupDataInput data, int appVersionCode,
            ParcelFileDescriptor newState) throws IOException {
    	synchronized(Events.sDataLock) {
    		super.onRestore(data, appVersionCode, newState);
    	}
    }
	
}
