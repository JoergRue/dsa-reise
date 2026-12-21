package de.joerg_ruedenauer.dsa.reise;

import android.app.backup.BackupManager;
import android.content.Context;

public class BackupManagerWrapper {

	private BackupManager wrappedInstance;

	static 
	{
	    try
	    {
	        Class.forName("android.app.backup.BackupManager");
	    }
	    catch (Exception e)
	    {
	        throw new RuntimeException(e);
	    }
	}
	public static void checkAvailable() {}

	public void dataChanged()
	{
	    wrappedInstance.dataChanged();
	}

	public BackupManagerWrapper(Context context)
	{
	    wrappedInstance = new BackupManager(context);
	}

}
