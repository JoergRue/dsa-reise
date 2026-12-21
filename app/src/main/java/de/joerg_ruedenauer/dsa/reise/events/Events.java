package de.joerg_ruedenauer.dsa.reise.events;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.TreeMap;
import java.util.concurrent.ExecutionException;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteQueryBuilder;
import android.os.AsyncTask;
import android.widget.Toast;

import de.joerg_ruedenauer.dsa.reise.dates.Date;
import de.joerg_ruedenauer.dsa.reise.groups.Groups;

public class Events {

	private static Events sInstance = null;
	private static int sClientCount = 0;
	
	public static interface IEventsConsumer
	{
		void eventsRead();
	}
	
	public static void createInstance(Context ctx, IEventsConsumer eventsConsumer, boolean isNewInstance)
	{
		if (sInstance == null) {
			sInstance = new Events(ctx, eventsConsumer);
		}
		else {
			sInstance.mContext = ctx;
			sInstance.mEventsConsumer = eventsConsumer;
		}
		if (isNewInstance)
			++sClientCount;
	}
	
	public static void destroyInstance()
	{
		if (--sClientCount == 0) {
			sInstance.waitForSync();
			sInstance.closeDB();
			sInstance = null;
		}
	}
	
	public static Events getInstance()
	{
		return sInstance;
	}
	
	private static class EventData
	{
		private String text;
		private boolean isCustom;
		
		public EventData(String text, boolean isCustom) {
			this.text = text;
			this.isCustom = isCustom;
		}
		
		public boolean isCustom() {
			return isCustom;
		}
		
		public String getText() {
			return text;
		}
	}
	
	private TreeMap<Date, EventData> mEvents;
	
	public String getEvent(Date date) {
		if (!mEventsRead)
			return "";
		if (mEvents.containsKey(date)) {
			return mEvents.get(date).getText();
		}
		else
			return "";
	}
	
	public void setEvent(Date date, String text, boolean isCustom) {
		if (!mEventsRead) 
			throw new IllegalStateException("DB not loaded yet");
		if (text.length() > 0) {
			// clone the date to prevent aliasing effect (inc / dec)
			Date storedDate = new Date(date.getDay(), date.getMonth(), date.getYear());
			EventData data = new EventData(text, isCustom); 
			mEvents.put(storedDate, data);
			writeData(storedDate, data);
		}
		else if (mEvents.containsKey(date)) {
			// clone the date to prevent aliasing effect (inc / dec)
			Date storedDate = new Date(date.getDay(), date.getMonth(), date.getYear());
			mEvents.remove(storedDate);
			writeData(storedDate, new EventData(text, false));
		}		
	}
	
	public boolean isReady() {
		return mEventsRead;
	}
	
	public boolean isCustomEvent(Date date) {
		if (!mEventsRead)
			return false;
		if (mEvents.containsKey(date)) {
			return mEvents.get(date).isCustom();
		}
		else
			return false;
	}
	
	private static class DateComparator implements Comparator<Date> {
		public int compare(Date lhs, Date rhs) {
			int yearDiff = lhs.getYear() - rhs.getYear();
			if (yearDiff != 0)
				return yearDiff;
			int monthDiff = lhs.getMonth() - rhs.getMonth();
			if (monthDiff != 0)
				return monthDiff;
			return lhs.getDay() - rhs.getDay();
		}
	}
	
	private static final String KEY_ROWID = "_id";
	public static final String KEY_DAY = "day";
	public static final String KEY_MONTH = "month";
	public static final String KEY_YEAR = "year";
	public static final String KEY_TEXT = "text";
	private static final String KEY_CUSTOM = "custom";
	
	public static final String DATABASE_NAME = "eventsDB";
	private static final String DATABASE_TABLE = "customEvents";
	private static final int DATABASE_VERSION = 1;
	
	private static final String DATABASE_CREATE =
		"create table " + DATABASE_TABLE + " (" 
		+ KEY_ROWID + " integer primary key autoincrement, "
		+ KEY_DAY + " integer, "
		+ KEY_MONTH + " integer, "
		+ KEY_YEAR + " integer, "
		+ KEY_TEXT + " text, "
		+ KEY_CUSTOM + " integer);";
	
	private static class DatabaseHelper extends SQLiteOpenHelper
	{
		DatabaseHelper(Context context)
		{
			super(context, DATABASE_NAME + Groups.getInstance().getActiveGroupSuffix(), null, DATABASE_VERSION);
		}
		
		public void onCreate(SQLiteDatabase db)
		{
			db.execSQL(DATABASE_CREATE);
		}
		
		public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion)
		{
			// not needed yet
		}
		
	}
	
	private DatabaseHelper mDBHelper;
	private SQLiteDatabase mDB;
	private boolean mEventsRead;
	private IEventsConsumer mEventsConsumer;
	
	@SuppressWarnings("rawtypes")
	private AsyncTask mCurrentTask;
	
	private Context mContext;
	
	public static interface ISearchResultHandler {
		void searchFinished(Cursor results);
	}
	
	public void resetSearchResultHandler() {
		mSearchHandler = null;
	}
	
	public void findEvents(String query, ISearchResultHandler resultHandler) {
		waitForSync();
		SearchTask task = new SearchTask();
		mCurrentTask = task;
		mSearchHandler = resultHandler;
		task.execute(query);
	}
	
	public void activeGroupChanged() {
		waitForSync();
		mEventsRead = false;
		closeDB();
		mEvents = new TreeMap<Date, EventData>(new DateComparator());
		mDBHelper = new DatabaseHelper(mContext);
		readEvents();
	}
	
	private Cursor doFindEvents(String query) {
		synchronized(sDataLock) {
			SQLiteQueryBuilder builder = new SQLiteQueryBuilder();
			builder.setTables(DATABASE_TABLE);
			Cursor result = builder.query(mDB, 
				new String[] { KEY_DAY, KEY_MONTH, KEY_YEAR, KEY_TEXT, KEY_ROWID}, 
				KEY_TEXT + " LIKE '%" + query + "%'", null, null, null, 
				KEY_YEAR + " ASC, " + KEY_MONTH + " ASC, " + KEY_DAY + " ASC");
			if (result == null)
				return null;
			else if (!result.moveToFirst()) {
				result.close();
				return null;
			}
			return result;
		}
	}
	
	private ISearchResultHandler mSearchHandler;
	
	public static final Object[] sDataLock = new Object[0];
	
	private void waitForSync() {
		if (mCurrentTask != null) {
			try {
				mCurrentTask.get();
				while (!mEntriesToWrite.isEmpty()) {
					doWriteData(mEntriesToWrite.removeFirst());
				}
			} catch (InterruptedException e) {
				Toast.makeText(mContext, e.getMessage(), Toast.LENGTH_SHORT).show();
			} catch (ExecutionException e) {
				Toast.makeText(mContext, e.getMessage(), Toast.LENGTH_SHORT).show();
			}
			
		}
	}
	
	private void closeDB() {
		mDBHelper.close();
	}
	
	private class TableEntry
	{
		private Date date;
		private EventData eventData;
		
		public Date getDate() { return date; }
		public EventData getEventData() { return eventData; }
		
		public TableEntry(Date date, EventData eventData)
		{
			this.date = date;
			this.eventData = eventData;
		}
	}
	
	private void doWriteData(TableEntry... entries) {
		synchronized(sDataLock) {
			for (TableEntry entry : entries) {
				if (entry.getEventData().getText().length() != 0) {
					ContentValues values = new ContentValues();
					values.put(KEY_DAY, entry.getDate().getDay());
					values.put(KEY_MONTH, entry.getDate().getMonth());
					values.put(KEY_YEAR, entry.getDate().getYear());
					values.put(KEY_TEXT, entry.getEventData().getText());
					values.put(KEY_CUSTOM, entry.getEventData().isCustom());
					Cursor cursor = mDB.query(DATABASE_TABLE, new String[] {KEY_ROWID}, 
							KEY_DAY + "=" + entry.getDate().getDay() + " AND " +
							KEY_MONTH + "=" + entry.getDate().getMonth() + " AND " +
							KEY_YEAR + "=" + entry.getDate().getYear(), null, null, null, null);
					if (cursor != null) {
						if (cursor.moveToNext()) {
							// existing record, update
							mDB.update(DATABASE_TABLE, values, KEY_ROWID + "=" + cursor.getInt(0), null);
						}
						else {
							// new record, insert
							mDB.insert(DATABASE_TABLE, null, values);
						}
						cursor.close();
					}
					else {
						// new record, insert
						mDB.insert(DATABASE_TABLE, null, values);
					}
				}
				else {
					// empty event, remove
					mDB.delete(DATABASE_TABLE, 
							KEY_DAY + "=" + entry.getDate().getDay() + " AND " +
							KEY_MONTH + "=" + entry.getDate().getMonth() + " AND " +
							KEY_YEAR + "=" + entry.getDate().getYear(), null);
				}
			}
		}
	}
	
	private void doReadEvents() {
		synchronized(sDataLock) {
			mDB = mDBHelper.getWritableDatabase();
			Cursor cursor = mDB.query(DATABASE_TABLE, new String[] {KEY_DAY, KEY_MONTH, KEY_YEAR, KEY_TEXT, KEY_CUSTOM}, 
					null, null, null, null, null);
			if (cursor != null) {
				while (cursor.moveToNext()) {
					Date date = new Date(cursor.getInt(0), cursor.getInt(1), cursor.getInt(2));
					EventData data = new EventData(cursor.getString(3), cursor.getInt(4) == 1);
					mEvents.put(date, data);
				}
				cursor.close();
			}
		}
	}
	
	private LinkedList<TableEntry> mEntriesToWrite = new LinkedList<TableEntry>();
	
	private void writeData(Date date, EventData eventData) {
		mEntriesToWrite.add(new TableEntry(date, eventData));
		if (mCurrentTask == null) {
			writeNextEntry();
		}
	}
	
	private class WriteEntryTask extends AsyncTask<TableEntry, Void, String> {
		protected String doInBackground(TableEntry... param) {
			try {
				doWriteData(param);
				return null;
			}
			catch (SQLiteException e) {
				return e.getMessage();
			}
		}
		
		protected void onPostExecute(String result) {
			if (result != null) {
				Toast.makeText(mContext, result, Toast.LENGTH_SHORT).show();
			}
			mCurrentTask = null;
			if (!mEntriesToWrite.isEmpty())
				writeNextEntry();
		}
		
	}
	
	private class SearchTask extends AsyncTask<String, Void, Cursor> {
		protected Cursor doInBackground(String... param) {
			try {
				return doFindEvents(param[0]);
			}
			catch (SQLiteException e) {
				return null;
			}
		}
		
		protected void onPostExecute(Cursor result) {
			mCurrentTask = null;
			if (!mEntriesToWrite.isEmpty())
				writeNextEntry();
			if (mSearchHandler != null) {
				mSearchHandler.searchFinished(result);
				mSearchHandler = null;
			}
		}
		
	}

	private void writeNextEntry() {
		WriteEntryTask task = new WriteEntryTask();
		mCurrentTask = task;
		task.execute(mEntriesToWrite.removeFirst());
	}
	
	
	private Events(Context ctx, IEventsConsumer eventsConsumer) {
		mEvents = new TreeMap<Date, EventData>(new DateComparator());
		mDBHelper = new DatabaseHelper(ctx);
		mEventsConsumer = eventsConsumer;
		mContext = ctx;
		readEvents();
	}
	
	private class ReadEntryTask extends AsyncTask<Void, Void, String> {
		protected String doInBackground(Void... param) {
			try {
				doReadEvents();
				return null;
			}
			catch (SQLiteException e) {
				return e.getMessage();
			}
		}
		
		protected void onPostExecute(String result) {
			if (result != null) {
				Toast.makeText(mContext, result, Toast.LENGTH_SHORT).show();
			}
			mCurrentTask = null;
			mEventsRead = true;
			if (!mEntriesToWrite.isEmpty())
				writeNextEntry();
			if (mEventsConsumer != null) 
				mEventsConsumer.eventsRead();
		}
	}
	
	private void readEvents()
	{
		ReadEntryTask task = new ReadEntryTask();
		mCurrentTask = task;
		task.execute();
	}
	
}
