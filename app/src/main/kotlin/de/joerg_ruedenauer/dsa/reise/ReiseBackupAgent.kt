package de.joerg_ruedenauer.dsa.reise

import android.app.backup.BackupAgentHelper
import android.app.backup.BackupDataInput
import android.app.backup.BackupDataOutput
import android.app.backup.FileBackupHelper
import android.app.backup.SharedPreferencesBackupHelper
import android.os.ParcelFileDescriptor
import de.joerg_ruedenauer.dsa.reise.events.Events

/**
 * Sichert die Preferences der MainActivity und die Ereignis-Datenbank der ersten Gruppe
 * über den Android-Backup-Dienst.
 */
class ReiseBackupAgent : BackupAgentHelper() {

    override fun onCreate() {
        addHelper(PREFS_BACKUP_KEY, SharedPreferencesBackupHelper(this, PREFS))
        addHelper(Events.DATABASE_NAME, FileBackupHelper(this, "../databases/" + Events.DATABASE_NAME))
    }

    override fun onBackup(oldState: ParcelFileDescriptor?, data: BackupDataOutput?, newState: ParcelFileDescriptor?) {
        synchronized(Events.DATA_LOCK) { super.onBackup(oldState, data, newState) }
    }

    override fun onRestore(data: BackupDataInput?, appVersionCode: Int, newState: ParcelFileDescriptor?) {
        synchronized(Events.DATA_LOCK) { super.onRestore(data, appVersionCode, newState) }
    }

    private companion object {
        /** Name der SharedPreferences-Datei der MainActivity (Activity.getPreferences). */
        const val PREFS = "de.joerg_ruedenauer.dsa.reise.MainActivity"
        const val PREFS_BACKUP_KEY = "prefs"
    }
}
