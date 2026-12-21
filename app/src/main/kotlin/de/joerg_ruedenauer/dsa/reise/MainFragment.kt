package de.joerg_ruedenauer.dsa.reise

import android.app.AlertDialog
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import android.widget.ViewFlipper
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import de.joerg_ruedenauer.dsa.reise.dates.Date
import de.joerg_ruedenauer.dsa.reise.dates.DateCalc
import de.joerg_ruedenauer.dsa.reise.dates.Weeks
import de.joerg_ruedenauer.dsa.reise.events.Events
import de.joerg_ruedenauer.dsa.reise.events.Holidays
import de.joerg_ruedenauer.dsa.reise.events.RandomEvents
import de.joerg_ruedenauer.dsa.reise.groups.Groups
import de.joerg_ruedenauer.dsa.reise.weather.Climate
import de.joerg_ruedenauer.dsa.reise.weather.Weather
import de.joerg_ruedenauer.dsa.util.defaultPreferences
import dsa.suite.reise.R
import java.util.Locale

/** Ansichten Ereignisse, Wetter und Kalender, zwischen denen ein ViewFlipper umschaltet. */
class MainFragment : Fragment() {

    /** false, während Eingabefelder programmatisch gesetzt werden. */
    private var listen = true
    private var listenForEventChange = true
    private var page = ActivityBase.EVENTS_VIEW
    private var oldActiveGroupId = 0
    private var hasAddedEventHandlers = false

    private lateinit var daySpinner: Spinner
    private lateinit var monthSpinner: Spinner
    private lateinit var dateCalcSpinner: Spinner
    private lateinit var yearField: EditText
    private lateinit var weekDayView: TextView
    private lateinit var moonPhaseView: TextView
    private lateinit var moonView: ImageView
    private lateinit var dateViews: List<TextView>
    private val dateCalcs = Array(DATE_VIEW_COUNT) { DateCalc.Calculations.entries[it] }
    private lateinit var viewFlipper: ViewFlipper
    private lateinit var climateView: TextView
    private lateinit var windView: TextView
    private lateinit var temperatureView: TextView
    private lateinit var weatherView: TextView
    private lateinit var minTempView: TextView
    private lateinit var maxTempView: TextView
    private lateinit var notesText: EditText
    private lateinit var randomCategoryView: TextView
    private lateinit var rollRandomEventButton: ImageButton
    private lateinit var holidaysText: EditText

    private val mainActivity: MainActivity get() = requireActivity() as MainActivity

    /** Preferences der MainActivity (Datum, Wetter usw. je Gruppe). */
    private val prefs: SharedPreferences get() = requireActivity().getPreferences(android.app.Activity.MODE_PRIVATE)

    private val groupSuffix: String get() = Groups.activeGroupSuffix

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.main, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        oldActiveGroupId = Groups.activeGroupId
        readClimateRule()

        view.findViewById<Button>(R.id.nextButton).setOnClickListener { forwardDate() }
        view.findViewById<Button>(R.id.backButton).setOnClickListener { backwardDate() }

        daySpinner = view.findViewById(R.id.daySpinner)
        daySpinner.onItemSelected { daySelected() }
        monthSpinner = view.findViewById(R.id.monthsSpinner)
        monthSpinner.onItemSelected { monthSelected() }
        dateCalcSpinner = view.findViewById(R.id.timesSpinner)
        dateCalcSpinner.onItemSelected { dateCalcSelected() }
        yearField = view.findViewById(R.id.yearField)
        yearField.doAfterTextChanged { if (listen) yearChanged() }

        weekDayView = view.findViewById(R.id.weekdayText)
        moonPhaseView = view.findViewById(R.id.moonphaseText)
        moonView = view.findViewById(R.id.moonView)

        dateViews = listOf(R.id.dateText1, R.id.dateText2, R.id.dateText3, R.id.dateText4, R.id.dateText5)
            .map { view.findViewById(it) }
        dateViews.forEachIndexed { index, textView ->
            textView.setOnClickListener { showDateCalcDialog(index) }
        }

        readDateCalcs()
        readLastWeather()
        readRandomCategory()

        viewFlipper = view.findViewById(R.id.viewFlipper1)
        weatherView = view.findViewById(R.id.weatherText)
        windView = view.findViewById(R.id.windText)
        temperatureView = view.findViewById(R.id.tempText)
        minTempView = view.findViewById(R.id.minTempText)
        maxTempView = view.findViewById(R.id.maxTempText)
        climateView = view.findViewById(R.id.climateText)
        climateView.setOnClickListener { showClimateDialog() }
        view.findViewById<ImageButton>(R.id.rollWeatherButton).setOnClickListener { newWeather() }

        notesText = view.findViewById(R.id.notesText)
        rollRandomEventButton = view.findViewById(R.id.rollRandomEventButton)
        randomCategoryView = view.findViewById(R.id.randomCategoryView)
        randomCategoryView.setOnClickListener { showRandomCategoryDialog() }
        randomCategoryView.text = State.randomEventCategory.title
        holidaysText = view.findViewById(R.id.holidaysText)
        holidaysText.keyListener = null

        if (Events.getInstance()?.isReady == true) {
            eventsRead()
        } else {
            notesText.setText("Lade Daten ...")
            notesText.isEnabled = false
            rollRandomEventButton.isEnabled = false
        }

        handleIntent(requireActivity().intent)
    }

    /** Auswahl-Listener, der programmatische Änderungen ([listen] == false) ignoriert. */
    private fun Spinner.onItemSelected(action: () -> Unit) {
        onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (listen) action()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    fun switchToView(targetView: Int) {
        if (page == targetView) return
        viewFlipper.displayedChild = targetView
        val oldPage = page
        page = targetView
        if ((targetView == ActivityBase.CALENDAR_VIEW || targetView == ActivityBase.EVENTS_VIEW) &&
            oldPage == ActivityBase.WEATHER_VIEW
        ) {
            moonView.setImageResource(moonPicture(Weeks.getMoonIndex(State.date)))
        } else if (targetView == ActivityBase.WEATHER_VIEW) {
            moonView.setImageResource(State.weather.imgId)
        }
        prefs.edit().putInt(SHOWN_VIEW, targetView).commit()
        mainActivity.requestBackup()
    }

    fun handleIntent(intent: Intent) {
        val viewToShow = intent.getIntExtra(VIEW_TO_SHOW, -1)
        val shownView: Int
        val date: Date
        if (intent.action == ACTION_GO_TO_DATE) {
            shownView = ActivityBase.EVENTS_VIEW
            date = Date(
                intent.getIntExtra(DATE_DATA_DAY, 1),
                intent.getIntExtra(DATE_DATA_MONTH, 1),
                intent.getIntExtra(DATE_DATA_YEAR, 1024),
            )
            State.setDate(date, true)
            mainActivity.saveDate()
        } else {
            shownView = if (viewToShow in ActivityBase.EVENTS_VIEW..ActivityBase.CALENDAR_VIEW) {
                viewToShow
            } else {
                prefs.getInt(SHOWN_VIEW, 0)
            }
            date = readCurrentDate()
        }
        readInputCalc(date)
        readClimateAndWeather(date)
        if (shownView != 0) switchToView(shownView)
        dateChanged()

        if (intent.action == ACTION_NO_SEARCH_RESULT) {
            Toast.makeText(activity, "Kein passendes Ereignis gefunden.", Toast.LENGTH_LONG).show()
        }
    }

    // ------------------------------------------------------------------ Lesen der gespeicherten Werte

    private fun readClimateRule() {
        val index = prefs.getInt(CLIMATE_RULE_PREF + groupSuffix, 0)
        val rule = Climate.Rules.entries.getOrElse(index) { Climate.Rules.entries[0] }
        State.climateRule = rule
        // Einstellungsbildschirm auf die Regel der aktiven Gruppe setzen
        requireContext().defaultPreferences().edit()
            .putString(SettingsActivity.WEATHER_RULE_KEY, rule.ordinal.toString())
            .commit()
        Climate.setRules(rule)
    }

    private fun readDateCalcs() {
        for (i in 0 until DATE_VIEW_COUNT) {
            dateCalcs[i] = DateCalc.Calculations.entries[prefs.getInt(ActivityBase.DATE_PREF + i + groupSuffix, i)]
        }
    }

    private fun readLastWeather() {
        if (prefs.getBoolean(ActivityBase.HAS_LAST_WEATHER + groupSuffix, false)) {
            State.lastWeather = Weather.load(prefs, ActivityBase.LAST_WEATHER + groupSuffix)
        }
    }

    private fun readRandomCategory() {
        State.randomEventCategory = RandomEvents.EventCategories.entries[prefs.getInt(RANDOM_CATEGORY + groupSuffix, 0)]
    }

    private fun readCurrentDate(): Date {
        val year = prefs.getInt(ActivityBase.YEAR_PREF + groupSuffix, 1034)
        var month = prefs.getInt(ActivityBase.MONTH_PREF + groupSuffix, 1)
        if (month !in 1..13) month = 1
        var day = prefs.getInt(ActivityBase.DAY_PREF + groupSuffix, 1)
        if (day !in 1..30 || (month == 13 && day > 5)) day = 1
        val date = Date(day, month, year)
        State.setDate(date, false)
        return date
    }

    private fun readInputCalc(date: Date) {
        val inputCalc = DateCalc.InputCalculations.entries[prefs.getInt(ActivityBase.DATECALC_PREF + groupSuffix, 0)]
        State.inputCalc = inputCalc
        updateDateInputs(inputCalc, date)
    }

    private fun readClimateAndWeather(date: Date) {
        val climate = prefs.getInt(CLIMATE_ZONE + groupSuffix, Climate.getDefaultZone())
        State.climate = climate
        climateView.text = Climate.getZoneTitle(climate)
        State.weather = if (prefs.getBoolean(ActivityBase.HAS_WEATHER + groupSuffix, false)) {
            Weather.load(prefs, ActivityBase.CUR_WEATHER + groupSuffix)
        } else {
            Climate.rollWeather(climate, date.month)
        }
    }

    // ------------------------------------------------------------------ Lebenszyklus

    override fun onPause() {
        super.onPause()
        oldActiveGroupId = Groups.activeGroupId
    }

    override fun onResume() {
        super.onResume()
        if (Groups.activeGroupId != oldActiveGroupId) activeGroupChanged()
    }

    fun setListen(listen: Boolean) {
        this.listen = listen
    }

    // ------------------------------------------------------------------ Anzeige

    fun dateChanged() {
        updateDays()
        updateDates()
        updateWeather()
        updateEvent()
    }

    fun updateDateInputs(inputCalc: DateCalc.InputCalculations, date: Date) {
        val dateCalc = DateCalc.createDateCalc(inputCalc, date)
        listen = false
        daySpinner.setSelection(dateCalc.day - 1, false)
        monthSpinner.setSelection(dateCalc.month - 1, false)
        dateCalcSpinner.setSelection(inputCalc.ordinal, false)
        yearField.setText(dateCalc.year.toString())
        listen = true
    }

    private fun updateDays() {
        val date = State.date
        weekDayView.text = "Wochentag: ${Weeks.getWeekDayString(date)}"
        moonPhaseView.text = Weeks.getMoonPhase(date)
        if (page == ActivityBase.CALENDAR_VIEW || page == ActivityBase.EVENTS_VIEW) {
            moonView.setImageResource(moonPicture(Weeks.getMoonIndex(date)))
        }
    }

    private fun updateDates() {
        dateViews.forEachIndexed { i, view -> view.text = DateCalc.formatDate(State.date, dateCalcs[i]) }
    }

    private fun updateWeather() {
        val weather = State.weather
        if (page == ActivityBase.WEATHER_VIEW) moonView.setImageResource(weather.imgId)
        weatherView.text = "Wetter: ${weather.description}"
        windView.text = "Wind: ${weather.windDesc}"
        temperatureView.text = "${weather.additionalLabel} ${weather.additionalDesc}"
        // Die Felder heißen vertauscht; das Layout zeigt "Max." zuerst.
        minTempView.text = "Max.: ${formatTemperature(weather.maxTemp)}°"
        maxTempView.text = "Min.: ${formatTemperature(weather.minTemp)}°"
    }

    private fun formatTemperature(value: Double) = String.format(Locale.GERMAN, "%.1f", value)

    private fun activeGroupChanged() {
        notesText.isEnabled = false
        rollRandomEventButton.isEnabled = false
        Events.getInstance()?.activeGroupChanged()

        readClimateRule()
        readDateCalcs()
        readLastWeather()
        readRandomCategory()
        randomCategoryView.text = State.randomEventCategory.title
        val date = readCurrentDate()
        readInputCalc(date)
        readClimateAndWeather(date)

        dateChanged()
        mainActivity.requestBackup()
    }

    fun eventsRead() {
        val events = Events.getInstance() ?: return
        notesText.isEnabled = true
        rollRandomEventButton.isEnabled = true
        listenForEventChange = false
        notesText.setText(events.getEvent(State.date))
        listenForEventChange = true
        if (!hasAddedEventHandlers) {
            rollRandomEventButton.setOnClickListener { newRandomEvent() }
            notesText.doAfterTextChanged { text ->
                if (listen && listenForEventChange) {
                    Events.getInstance()?.setEvent(State.date, text?.toString() ?: "", true)
                    mainActivity.requestBackup()
                }
            }
            hasAddedEventHandlers = true
        }
    }

    private fun updateEvent() {
        val events = Events.getInstance()
        if (events?.isReady == true) {
            listenForEventChange = false
            notesText.setText(events.getEvent(State.date))
            listenForEventChange = true
        }
        holidaysText.setText(Holidays.getHolidays(State.date).joinToString("; "))
    }

    // ------------------------------------------------------------------ Datum ändern

    private fun forwardDate() {
        State.incDate(false)
        updateDateInputs(State.inputCalc, State.date)
        mainActivity.maybeChangeWeather()
        mainActivity.saveDate()
        dateChanged()
    }

    private fun backwardDate() {
        State.decDate(false)
        updateDateInputs(State.inputCalc, State.date)
        State.lastWeather?.let {
            State.weather = it
            State.lastWeather = null
        }
        mainActivity.saveDate()
        dateChanged()
    }

    fun switchForward() {
        if (page < ActivityBase.CALENDAR_VIEW) switchToView(page + 1) else mainActivity.switchToTimesActivity()
    }

    fun switchBackward() {
        if (page > ActivityBase.EVENTS_VIEW) switchToView(page - 1)
    }

    private fun currentDateCalc() = DateCalc.createDateCalc(State.inputCalc, State.date)

    /** Setzt ein Eingabefeld zurück, ohne die Listener auszulösen. */
    private inline fun resetInput(action: () -> Unit) {
        listen = false
        action()
        listen = true
    }

    private fun daySelected() {
        if (!parseDate()) resetInput { daySpinner.setSelection(currentDateCalc().day - 1, false) }
    }

    private fun monthSelected() {
        if (!parseDate()) resetInput { monthSpinner.setSelection(currentDateCalc().month - 1, false) }
    }

    private fun yearChanged() {
        if (!parseDate()) resetInput { yearField.setText(Math.abs(currentDateCalc().year).toString()) }
    }

    private fun dateCalcSelected() {
        if (!parseDate()) resetInput { dateCalcSpinner.setSelection(State.inputCalc.ordinal, false) }
    }

    /** Übernimmt das eingegebene Datum; false (mit Meldung), wenn es ungültig ist. */
    private fun parseDate(): Boolean {
        val inputCalc = DateCalc.InputCalculations.entries[dateCalcSpinner.selectedItemPosition]
        val day = daySpinner.selectedItemPosition + 1
        val month = monthSpinner.selectedItemPosition + 1
        val date = yearField.text?.toString()?.toIntOrNull()?.let { year ->
            DateCalc.parseDate(inputCalc, day, month, year)
        }
        if (date == null) {
            Toast.makeText(activity, "Ungültiges Datum!", Toast.LENGTH_LONG).show()
            return false
        }
        // Spinner melden auch programmatische Auswahl (z. B. aus updateDateInputs), aber erst verzögert,
        // wenn listen schon wieder true ist. Ohne echte Datumsänderung daher weder Historie noch Wetter anfassen.
        val current = State.date
        if (date.day == current.day && date.month == current.month && date.year == current.year) {
            if (inputCalc != State.inputCalc) {
                State.inputCalc = inputCalc
                mainActivity.saveDate()
                dateChanged()
            }
            return true
        }
        State.setDate(date, true)
        State.inputCalc = inputCalc
        State.lastWeather = null
        mainActivity.rerollWeather()
        mainActivity.saveDate()
        dateChanged()
        return true
    }

    // ------------------------------------------------------------------ Auswahldialoge

    private fun showSingleChoiceDialog(title: String, items: Array<out CharSequence>, selected: Int, onSelected: (Int) -> Unit) {
        AlertDialog.Builder(requireActivity())
            .setTitle(title)
            .setSingleChoiceItems(items, selected) { dialog, item ->
                dialog.dismiss()
                onSelected(item)
            }
            .show()
    }

    private fun showClimateDialog() =
        showSingleChoiceDialog("Klimazone", Climate.getZoneTitles(), State.climate, ::climateSelected)

    private fun showRandomCategoryDialog() = showSingleChoiceDialog(
        "Gebiet", RandomEvents.getCategoryDescs(), State.randomEventCategory.ordinal, ::randomEventCategorySelected,
    )

    private fun showDateCalcDialog(index: Int) {
        val items = DateCalc.Calculations.entries.map { DateCalc.getTitle(it) }.toTypedArray()
        showSingleChoiceDialog("Zeitrechnung", items, dateCalcs[index].ordinal) { item ->
            dateCalcDisplaySelected(item, index)
        }
    }

    private fun climateSelected(item: Int) {
        if (item == State.climate) return
        State.climate = item
        climateView.text = Climate.getZoneTitle(item)
        mainActivity.rerollWeather()
        State.lastWeather = null
        val editor = prefs.edit()
        editor.putInt(CLIMATE_ZONE + groupSuffix, item)
        mainActivity.saveWeather(editor)
        editor.commit()
        mainActivity.requestBackup()
        updateWeather()
    }

    /** Aufgerufen, wenn in den Einstellungen andere Wetterregeln gewählt wurden. */
    fun climateRuleSelected(item: Int) {
        if (item == State.climateRule.ordinal) return
        val rule = Climate.Rules.entries[item]
        State.climateRule = rule
        Climate.setRules(rule)
        val zone = Climate.getDefaultZone()
        State.climate = zone
        climateView.text = Climate.getZoneTitle(zone)
        mainActivity.rerollWeather()
        State.lastWeather = null
        val editor = prefs.edit()
        editor.putInt(CLIMATE_RULE_PREF + groupSuffix, item)
        editor.putInt(CLIMATE_ZONE + groupSuffix, zone)
        mainActivity.saveWeather(editor)
        editor.commit()
        mainActivity.requestBackup()
        updateWeather()
    }

    private fun randomEventCategorySelected(item: Int) {
        val category = RandomEvents.EventCategories.entries[item]
        if (category == State.randomEventCategory) return
        State.randomEventCategory = category
        randomCategoryView.text = category.title
        prefs.edit().putInt(RANDOM_CATEGORY + groupSuffix, item).commit()
        mainActivity.requestBackup()
        newRandomEvent()
    }

    private fun newWeather() {
        mainActivity.rerollWeather()
        State.lastWeather = null
        val editor = prefs.edit()
        mainActivity.saveWeather(editor)
        editor.commit()
        mainActivity.requestBackup()
        updateWeather()
    }

    private fun newRandomEvent() {
        if (Events.getInstance()?.isCustomEvent(State.date) == true) {
            AlertDialog.Builder(requireActivity())
                .setMessage("Bisheriges Ereignis löschen?")
                .setCancelable(false)
                .setPositiveButton("Ja") { dialog, _ ->
                    dialog.dismiss()
                    rollRandomEvent()
                }
                .setNegativeButton("Nein") { dialog, _ -> dialog.cancel() }
                .show()
        } else {
            rollRandomEvent()
        }
    }

    private fun rollRandomEvent() {
        val randomEvent = RandomEvents.getRandomEvent(State.randomEventCategory)
        listenForEventChange = false
        notesText.setText(randomEvent)
        listenForEventChange = true
        Events.getInstance()?.setEvent(State.date, randomEvent, false)
        mainActivity.requestBackup()
    }

    private fun dateCalcDisplaySelected(item: Int, index: Int) {
        dateCalcs[index] = DateCalc.Calculations.entries[item]
        dateViews[index].text = DateCalc.formatDate(State.date, dateCalcs[index])
        prefs.edit().putInt(ActivityBase.DATE_PREF + index + groupSuffix, item).commit()
        mainActivity.requestBackup()
    }

    companion object {
        const val ACTION_GO_TO_DATE = "GoToDate"
        const val ACTION_NO_SEARCH_RESULT = "NoSearchResult"
        const val DATE_DATA_DAY = "Date_Day"
        const val DATE_DATA_MONTH = "Date_Month"
        const val DATE_DATA_YEAR = "Date_Year"
        const val VIEW_TO_SHOW = "View_To_Show"

        private const val CLIMATE_RULE_PREF = "ClimateRule"
        private const val CLIMATE_ZONE = "Climate"
        private const val RANDOM_CATEGORY = "RandomCategory"
        private const val SHOWN_VIEW = "ViewShown"

        private const val DATE_VIEW_COUNT = 5

        private val MOON_PICTURES = intArrayOf(
            R.drawable.moon0, R.drawable.moon1, R.drawable.moon2, R.drawable.moon3, R.drawable.moon4,
            R.drawable.moon5, R.drawable.moon6, R.drawable.moon7, R.drawable.moon8, R.drawable.moon9,
            R.drawable.moon10, R.drawable.moon11, R.drawable.moon12, R.drawable.moon13, R.drawable.moon14,
            R.drawable.moon15, R.drawable.moon16, R.drawable.moon17, R.drawable.moon18, R.drawable.moon19,
            R.drawable.moon20, R.drawable.moon21, R.drawable.moon22, R.drawable.moon23, R.drawable.moon24,
            R.drawable.moon25, R.drawable.moon26, R.drawable.moon27,
        )

        private fun moonPicture(index: Int) = MOON_PICTURES.getOrElse(index) { MOON_PICTURES[0] }
    }
}
