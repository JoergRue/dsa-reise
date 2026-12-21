package de.joerg_ruedenauer.dsa.reise.events

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.database.sqlite.SQLiteQueryBuilder
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import de.joerg_ruedenauer.dsa.reise.dates.Date
import de.joerg_ruedenauer.dsa.reise.groups.Groups
import java.util.ArrayDeque
import java.util.TreeMap
import java.util.concurrent.ExecutionException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.Future

/**
 * Ereignisse je Datum, gespeichert in einer SQLite-Datenbank je Gruppe.
 *
 * Lesen, Schreiben und Suchen laufen nacheinander auf einem Hintergrund-Thread; die Ergebnisse
 * werden auf dem Haupt-Thread gemeldet. Eine Instanz wird von allen Activities gemeinsam genutzt
 * ([createInstance]/[destroyInstance] zählen die Nutzer).
 */
class Events private constructor(context: Context, private var eventsConsumer: IEventsConsumer?) {

    /** Anwendungskontext (nicht die Activity), da die Instanz Activities überlebt. */
    private val context: Context = context.applicationContext

    fun interface IEventsConsumer {
        fun eventsRead()
    }

    fun interface ISearchResultHandler {
        /** [results] enthält die Spalten day, month, year, text, _id oder ist null, wenn nichts gefunden wurde. */
        fun searchFinished(results: Cursor?)
    }

    private class EventData(val text: String, val isCustom: Boolean)

    private class TableEntry(val date: Date, val eventData: EventData)

    private class DatabaseHelper(context: Context) :
        SQLiteOpenHelper(context, DATABASE_NAME + Groups.activeGroupSuffix, null, DATABASE_VERSION) {

        override fun onCreate(db: SQLiteDatabase) = db.execSQL(DATABASE_CREATE)

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit // noch nicht nötig
    }

    private var events = newEventMap()
    private var dbHelper = DatabaseHelper(context)
    private var db: SQLiteDatabase? = null

    /** true, sobald die Ereignisse der aktiven Gruppe geladen sind. */
    var isReady = false
        private set

    private val executor: ExecutorService = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var currentTask: Future<*>? = null
    private val entriesToWrite = ArrayDeque<TableEntry>()
    private var searchHandler: ISearchResultHandler? = null

    init {
        readEvents()
    }

    fun getEvent(date: Date): String = if (isReady) events[date]?.text ?: "" else ""

    fun isCustomEvent(date: Date): Boolean = isReady && events[date]?.isCustom == true

    fun setEvent(date: Date, text: String, isCustom: Boolean) {
        check(isReady) { "DB not loaded yet" }
        // Datum kopieren, damit spätere inc()/dec() am Original den Schlüssel nicht verändern
        val storedDate = date.copy()
        if (text.isNotEmpty()) {
            val data = EventData(text, isCustom)
            events[storedDate] = data
            writeData(storedDate, data)
        } else if (events.containsKey(date)) {
            events.remove(storedDate)
            writeData(storedDate, EventData(text, false))
        }
    }

    fun resetSearchResultHandler() {
        searchHandler = null
    }

    fun findEvents(query: String, resultHandler: ISearchResultHandler) {
        waitForSync()
        searchHandler = resultHandler
        startTask(
            background = {
                try {
                    doFindEvents(query)
                } catch (_: Exception) {
                    null
                }
            },
            onDone = { result ->
                currentTask = null
                if (entriesToWrite.isNotEmpty()) writeNextEntry()
                searchHandler?.let {
                    it.searchFinished(result)
                    searchHandler = null
                }
            },
        )
    }

    fun activeGroupChanged() {
        waitForSync()
        isReady = false
        closeDB()
        events = newEventMap()
        dbHelper = DatabaseHelper(context)
        readEvents()
    }

    // ------------------------------------------------------------------ Hintergrundaufgaben

    /** Führt [background] auf dem Hintergrund-Thread aus und danach [onDone] auf dem Haupt-Thread. */
    private fun <T> startTask(background: () -> T, onDone: (T) -> Unit) {
        currentTask = executor.submit {
            val result = background()
            mainHandler.post { onDone(result) }
        }
    }

    /** Wartet auf die laufende Aufgabe und schreibt danach alle noch ausstehenden Einträge direkt. */
    private fun waitForSync() {
        val task = currentTask ?: return
        try {
            task.get()
            while (entriesToWrite.isNotEmpty()) {
                doWriteData(entriesToWrite.removeFirst())
            }
        } catch (e: InterruptedException) {
            showError(e.message)
        } catch (e: ExecutionException) {
            showError(e.message)
        }
    }

    private fun showError(message: String?) {
        if (message != null) Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    private fun readEvents() {
        startTask(
            background = {
                try {
                    doReadEvents()
                    null
                } catch (e: Exception) {
                    e.message ?: e.toString()
                }
            },
            onDone = { error ->
                showError(error)
                currentTask = null
                isReady = true
                if (entriesToWrite.isNotEmpty()) writeNextEntry()
                eventsConsumer?.eventsRead()
            },
        )
    }

    private fun writeData(date: Date, eventData: EventData) {
        entriesToWrite.add(TableEntry(date, eventData))
        if (currentTask == null) writeNextEntry()
    }

    private fun writeNextEntry() {
        val entry = entriesToWrite.removeFirst()
        startTask(
            background = {
                try {
                    doWriteData(entry)
                    null
                } catch (e: Exception) {
                    e.message ?: e.toString()
                }
            },
            onDone = { error ->
                showError(error)
                currentTask = null
                if (entriesToWrite.isNotEmpty()) writeNextEntry()
            },
        )
    }

    private fun closeDB() {
        dbHelper.close()
    }

    private fun shutdown() {
        closeDB()
        executor.shutdown()
    }

    // ------------------------------------------------------------------ Datenbankzugriffe

    private fun doReadEvents() = synchronized(DATA_LOCK) {
        val database = dbHelper.writableDatabase.also { db = it }
        database.query(DATABASE_TABLE, arrayOf(KEY_DAY, KEY_MONTH, KEY_YEAR, KEY_TEXT, KEY_CUSTOM), null, null, null, null, null)
            ?.use { cursor ->
                while (cursor.moveToNext()) {
                    val date = Date(cursor.getInt(0), cursor.getInt(1), cursor.getInt(2))
                    events[date] = EventData(cursor.getString(3), cursor.getInt(4) == 1)
                }
            }
    }

    private fun doFindEvents(query: String): Cursor? = synchronized(DATA_LOCK) {
        val builder = SQLiteQueryBuilder().apply { tables = DATABASE_TABLE }
        val result = builder.query(
            db,
            arrayOf(KEY_DAY, KEY_MONTH, KEY_YEAR, KEY_TEXT, KEY_ROWID),
            "$KEY_TEXT LIKE ?", arrayOf("%$query%"), null, null,
            "$KEY_YEAR ASC, $KEY_MONTH ASC, $KEY_DAY ASC",
        ) ?: return null
        if (!result.moveToFirst()) {
            result.close()
            return null
        }
        result
    }

    private fun doWriteData(entry: TableEntry) = synchronized(DATA_LOCK) {
        val database = db ?: dbHelper.writableDatabase.also { db = it }
        val date = entry.date
        val where = "$KEY_DAY=${date.day} AND $KEY_MONTH=${date.month} AND $KEY_YEAR=${date.year}"
        if (entry.eventData.text.isEmpty()) {
            // leeres Ereignis: Eintrag entfernen
            database.delete(DATABASE_TABLE, where, null)
            return@synchronized
        }
        val values = ContentValues().apply {
            put(KEY_DAY, date.day)
            put(KEY_MONTH, date.month)
            put(KEY_YEAR, date.year)
            put(KEY_TEXT, entry.eventData.text)
            put(KEY_CUSTOM, entry.eventData.isCustom)
        }
        val existingId = database.query(DATABASE_TABLE, arrayOf(KEY_ROWID), where, null, null, null, null)
            ?.use { cursor -> if (cursor.moveToNext()) cursor.getInt(0) else null }
        if (existingId != null) {
            database.update(DATABASE_TABLE, values, "$KEY_ROWID=$existingId", null)
        } else {
            database.insert(DATABASE_TABLE, null, values)
        }
    }

    companion object {
        private const val KEY_ROWID = "_id"
        const val KEY_DAY = "day"
        const val KEY_MONTH = "month"
        const val KEY_YEAR = "year"
        const val KEY_TEXT = "text"
        private const val KEY_CUSTOM = "custom"

        const val DATABASE_NAME = "eventsDB"
        private const val DATABASE_TABLE = "customEvents"
        private const val DATABASE_VERSION = 1

        private const val DATABASE_CREATE =
            "create table $DATABASE_TABLE ($KEY_ROWID integer primary key autoincrement, " +
                "$KEY_DAY integer, $KEY_MONTH integer, $KEY_YEAR integer, $KEY_TEXT text, $KEY_CUSTOM integer);"

        /** Sperre für alle Zugriffe auf die Datenbankdateien (auch durch den Backup-Agenten). */
        val DATA_LOCK = Any()

        private var instance: Events? = null
        private var clientCount = 0

        fun createInstance(ctx: Context, eventsConsumer: IEventsConsumer?, isNewInstance: Boolean) {
            val existing = instance
            if (existing == null) {
                instance = Events(ctx, eventsConsumer)
            } else {
                existing.eventsConsumer = eventsConsumer
            }
            if (isNewInstance) ++clientCount
        }

        fun destroyInstance() {
            if (--clientCount == 0) {
                instance?.let {
                    it.waitForSync()
                    it.shutdown()
                }
                instance = null
            }
        }

        /** Die gemeinsame Instanz; null, solange keine Activity sie angelegt hat. */
        fun getInstance(): Events? = instance

        private fun newEventMap() = TreeMap<Date, EventData>(compareBy<Date>({ it.year }, { it.month }, { it.day }))
    }
}
