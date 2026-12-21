package de.joerg_ruedenauer.dsa.reise;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.support.v4.app.Fragment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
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

/**
 * Created by Joerg on 27.04.14.
 */
public class MainFragment extends Fragment {

    public static final String ACTION_GO_TO_DATE = "GoToDate";
    public static final String ACTION_NO_SEARCH_RESULT = "NoSearchResult";
    public static final String DATE_DATA_DAY = "Date_Day";
    public static final String DATE_DATA_MONTH = "Date_Month";
    public static final String DATE_DATA_YEAR = "Date_Year";

    private static final String CLIMATE_RULE_PREF = "ClimateRule";

    private static final String CLIMATE_ZONE = "Climate";
    private static final String RANDOM_CATEGORY = "RandomCategory";

    private static final String SHOWN_VIEW = "ViewShown";

    private static final int DATE_CALC_SELECTION_BASE = 1;
    private static final int CLIMATE_SELECTION = 50;
    private static final int RANDOM_CATEGORY_SELECTION = 51;
    private static final int DELETE_EVENT_QUESTION = 52;
    private boolean m_Listen = true;
    private boolean m_ListenForEventChange = true;
    private int m_Page = 0;

    public static final String VIEW_TO_SHOW = "View_To_Show";

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.main, container);
        return view;
    }

    public void switchToView(int targetView) {
        if (m_Page == targetView)
            return;
        viewFlipper.setDisplayedChild(targetView);
        int oldPage = m_Page;
        m_Page = targetView;
        if ((targetView == ActivityBase.CALENDAR_VIEW || targetView == ActivityBase.EVENTS_VIEW) && oldPage == ActivityBase.WEATHER_VIEW) {
            moonView.setImageResource(getMoonPicture(Weeks.getMoonIndex(State.getInstance().getDate())));
        }
        else if (targetView == ActivityBase.WEATHER_VIEW) {
            moonView.setImageResource(State.getInstance().getWeather().getImgId());
        }
        SharedPreferences.Editor editor = getActivity().getPreferences(Activity.MODE_PRIVATE).edit();
        editor.putInt(SHOWN_VIEW, targetView);
        editor.commit();
        ((MainActivity)getActivity()).requestBackup();
    }

    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        oldActiveGroupId = Groups.getInstance().getActiveGroupId();

        readClimateRule();

        forwardButton = (Button)getActivity().findViewById(R.id.nextButton);
        forwardButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                forwardDate();
            }
        });
        backButton = (Button)getActivity().findViewById(R.id.backButton);
        backButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                backwardDate();
            }
        });

        daySpinner = (Spinner)getActivity().findViewById(R.id.daySpinner);
        daySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int position, long arg3) {
                if (!m_Listen)
                    return;
                daySelected();
            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
            }
        });
        monthSpinner = (Spinner)getActivity().findViewById(R.id.monthsSpinner);
        monthSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int position, long arg3) {
                if (!m_Listen)
                    return;
                monthSelected();
            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
            }
        });
        dateCalcSpinner = (Spinner)getActivity().findViewById(R.id.timesSpinner);
        dateCalcSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> arg0, View arg1,
                                       int position, long arg3) {
                if (!m_Listen)
                    return;
                dateCalcSelected();
            }

            @Override
            public void onNothingSelected(AdapterView<?> arg0) {
            }
        });
        yearField = (EditText)getActivity().findViewById(R.id.yearField);
        yearField.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) {
                if (!m_Listen)
                    return;
                yearChanged();
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before,
                                      int count) {
            }

        });

        weekDayView = (TextView)getActivity().findViewById(R.id.weekdayText);
        moonPhaseView = (TextView)getActivity().findViewById(R.id.moonphaseText);
        moonView = (ImageView)getActivity().findViewById(R.id.moonView);

        dateViews[0] = (TextView)getActivity().findViewById(R.id.dateText1);
        dateViews[1] = (TextView)getActivity().findViewById(R.id.dateText2);
        dateViews[2] = (TextView)getActivity().findViewById(R.id.dateText3);
        dateViews[3] = (TextView)getActivity().findViewById(R.id.dateText4);
        dateViews[4] = (TextView)getActivity().findViewById(R.id.dateText5);

        for (int i = 0; i < 5; ++i) {
            final int index = i;
            dateViews[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    getActivity().showDialog(DATE_CALC_SELECTION_BASE + index);
                }
            });
        }

        readDateCalcs();
        readLastWeather();
        readRandomCategory();

        viewFlipper = (ViewFlipper)getActivity().findViewById(R.id.viewFlipper1);
        weatherView = (TextView)getActivity().findViewById(R.id.weatherText);
        windView = (TextView)getActivity().findViewById(R.id.windText);
        temperatureView = (TextView)getActivity().findViewById(R.id.tempText);
        minTempView = (TextView)getActivity().findViewById(R.id.minTempText);
        maxTempView = (TextView)getActivity().findViewById(R.id.maxTempText);
        climateView = (TextView)getActivity().findViewById(R.id.climateText);
        climateView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getActivity().showDialog(CLIMATE_SELECTION);
            }
        });

        rollWeatherButton = (ImageButton)getActivity().findViewById(R.id.rollWeatherButton);
        rollWeatherButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                newWeather();
            }
        });

        notesText = (EditText)getActivity().findViewById(R.id.notesText);
        rollRandomEventButton = (ImageButton)getActivity().findViewById(R.id.rollRandomEventButton);
        if (!Events.getInstance().isReady()) {
            notesText.setText("Lade Daten ...");
            notesText.setEnabled(false);
            rollRandomEventButton.setEnabled(false);
        }
        else {
            eventsRead();
        }
        randomCategoryView = (TextView)getActivity().findViewById(R.id.randomCategoryView);
        randomCategoryView.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                getActivity().showDialog(RANDOM_CATEGORY_SELECTION);
            }
        });
        randomCategoryView.setText(RandomEvents.getCategoryDescs()[State.getInstance().getRandomEventCategory().ordinal()]);
        holidaysText = (EditText)getActivity().findViewById(R.id.holidaysText);
        holidaysText.setKeyListener(null);

        handleIntent(getActivity().getIntent());
    }

    public void handleIntent(Intent intent) {
        int shownView = 0;
        Date date = null;
        boolean saveHistory = false;
        int viewToShow = intent.getIntExtra(VIEW_TO_SHOW, -1);
        if (ACTION_GO_TO_DATE.equals(intent.getAction())) {
            shownView = ActivityBase.EVENTS_VIEW;
            int day = intent.getIntExtra(DATE_DATA_DAY, 1);
            int month = intent.getIntExtra(DATE_DATA_MONTH, 1);
            int year = intent.getIntExtra(DATE_DATA_YEAR, 1024);
            date = new Date(day, month, year);
            saveHistory = true;
            State.getInstance().setDate(date, saveHistory);
            ((MainActivity)getActivity()).saveDate();
        }
        else if (viewToShow >= ActivityBase.EVENTS_VIEW && viewToShow <= ActivityBase.CALENDAR_VIEW) {
            shownView = viewToShow;
            date = readCurrentDate(saveHistory);
        }
        else {
            shownView = getActivity().getPreferences(Activity.MODE_PRIVATE).getInt(SHOWN_VIEW, 0);
            date = readCurrentDate(saveHistory);
        }
        readInputCalc(date);

        readClimateAndWeather(date);

        if (shownView != 0) {
            switchToView(shownView);
        }

        dateChanged();

        if (ACTION_NO_SEARCH_RESULT.equals(intent.getAction())) {
            Toast.makeText(getActivity(), "Kein passendes Ereignis gefunden.", Toast.LENGTH_LONG).show();
        }
    }

    private void readClimateRule() {
        int climateRules = getActivity().getPreferences(Activity.MODE_PRIVATE).getInt(CLIMATE_RULE_PREF + Groups.getInstance().getActiveGroupSuffix(), 0);
        if (climateRules > Climate.Rules.values().length) {
            climateRules = 0;
        }
        Climate.Rules rule = Climate.Rules.values()[climateRules];
        State.getInstance().setClimateRule(rule);
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(getActivity());
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(SettingsActivity.WEATHER_RULE_KEY, "" + rule.ordinal());
        editor.commit();
        Climate.setRules(rule);
    }

    private void readDateCalcs() {
        for (int i = 0; i < 5; ++i) {
            dateCalcs[i] = DateCalc.Calculations.values()[getActivity().getPreferences(Activity.MODE_PRIVATE).getInt(ActivityBase.DATE_PREF + i + Groups.getInstance().getActiveGroupSuffix(), i)];
        }
    }

    private void readLastWeather() {
        boolean hasLastWeather = getActivity().getPreferences(Activity.MODE_PRIVATE).getBoolean(ActivityBase.HAS_LAST_WEATHER + Groups.getInstance().getActiveGroupSuffix(), false);
        if (hasLastWeather) {
            State.getInstance().setLastWeather(Weather.load(getActivity().getPreferences(Activity.MODE_PRIVATE), ActivityBase.LAST_WEATHER + Groups.getInstance().getActiveGroupSuffix()));
        }
    }

    private void readRandomCategory() {
        int randomCategory = getActivity().getPreferences(Activity.MODE_PRIVATE).getInt(RANDOM_CATEGORY + Groups.getInstance().getActiveGroupSuffix(), 0);
        State.getInstance().setRandomEventCategory(RandomEvents.EventCategories.values()[randomCategory]);
    }

    private Date readCurrentDate(boolean saveHistory) {
        int year = getActivity().getPreferences(Activity.MODE_PRIVATE).getInt(ActivityBase.YEAR_PREF + Groups.getInstance().getActiveGroupSuffix(), 1034);
        int month = getActivity().getPreferences(Activity.MODE_PRIVATE).getInt(ActivityBase.MONTH_PREF + Groups.getInstance().getActiveGroupSuffix(), 1);
        if (month < 1 || month > 13)
            month = 1;
        int day = getActivity().getPreferences(Activity.MODE_PRIVATE).getInt(ActivityBase.DAY_PREF + Groups.getInstance().getActiveGroupSuffix(), 1);
        if (day < 1 || day > 30 || (month == 13 && day > 5))
            day = 1;
        Date date = new Date(day, month, year);
        State.getInstance().setDate(date, saveHistory);
        return date;
    }

    private void readInputCalc(Date date) {
        DateCalc.InputCalculations inputCalc = DateCalc.InputCalculations.values()
                [getActivity().getPreferences(Activity.MODE_PRIVATE).getInt(ActivityBase.DATECALC_PREF + Groups.getInstance().getActiveGroupSuffix(), 0)];
        State.getInstance().setInputCalc(inputCalc);
        updateDateInputs(inputCalc, date);
    }

    private void readClimateAndWeather(Date date)
    {
        int climate = getActivity().getPreferences(Activity.MODE_PRIVATE).getInt(CLIMATE_ZONE + Groups.getInstance().getActiveGroupSuffix(), Climate.getDefaultZone());
        State.getInstance().setClimate(climate);
        climateView.setText(Climate.getZoneTitle(climate));

        boolean hasWeather = getActivity().getPreferences(Activity.MODE_PRIVATE).getBoolean(ActivityBase.HAS_WEATHER + Groups.getInstance().getActiveGroupSuffix(), false);
        Weather weather = hasWeather ? Weather.load(getActivity().getPreferences(Activity.MODE_PRIVATE), ActivityBase.CUR_WEATHER + Groups.getInstance().getActiveGroupSuffix())
                : Climate.rollWeather(climate, date.getMonth());
        State.getInstance().setWeather(weather);
    }

    private int oldActiveGroupId = 0;

    public void onPause() {
        super.onPause();
        oldActiveGroupId = Groups.getInstance().getActiveGroupId();
    }

    public void onResume() {
        super.onResume();
        if (Groups.getInstance().getActiveGroupId() != oldActiveGroupId) {
            activeGroupChanged();
        }
    }

    public void setListen(boolean listen) {
        m_Listen = listen;
    }

    public void dateChanged() {
        updateDays();
        updateDates();
        updateWeather();
        updateEvent();
    }

    public void updateDateInputs(DateCalc.InputCalculations inputCalc, Date date) {
        DateCalc dateCalc = DateCalc.createDateCalc(inputCalc, date);
        m_Listen = false;
        daySpinner.setSelection(dateCalc.getDay() - 1, false);
        monthSpinner.setSelection(dateCalc.getMonth() - 1, false);
        dateCalcSpinner.setSelection(inputCalc.ordinal(), false);
        yearField.setText("" + dateCalc.getYear());
        m_Listen = true;
    }

    private static int getMoonPicture(int index) {
        switch (index) {
            case 0: return R.drawable.moon0;
            case 1: return R.drawable.moon1;
            case 2: return R.drawable.moon2;
            case 3: return R.drawable.moon3;
            case 4: return R.drawable.moon4;
            case 5: return R.drawable.moon5;
            case 6: return R.drawable.moon6;
            case 7: return R.drawable.moon7;
            case 8: return R.drawable.moon8;
            case 9: return R.drawable.moon9;
            case 10: return R.drawable.moon10;
            case 11: return R.drawable.moon11;
            case 12: return R.drawable.moon12;
            case 13: return R.drawable.moon13;
            case 14: return R.drawable.moon14;
            case 15: return R.drawable.moon15;
            case 16: return R.drawable.moon16;
            case 17: return R.drawable.moon17;
            case 18: return R.drawable.moon18;
            case 19: return R.drawable.moon19;
            case 20: return R.drawable.moon20;
            case 21: return R.drawable.moon21;
            case 22: return R.drawable.moon22;
            case 23: return R.drawable.moon23;
            case 24: return R.drawable.moon24;
            case 25: return R.drawable.moon25;
            case 26: return R.drawable.moon26;
            case 27: return R.drawable.moon27;
            default: return R.drawable.moon0;
        }
    }

    private void updateDays() {
        Date currentDate = State.getInstance().getDate();
        weekDayView.setText("Wochentag: " + Weeks.getWeekDayString(currentDate));
        moonPhaseView.setText(Weeks.getMoonPhase(currentDate));
        if (m_Page == ActivityBase.CALENDAR_VIEW || m_Page == ActivityBase.EVENTS_VIEW) {
            moonView.setImageResource(getMoonPicture(Weeks.getMoonIndex(currentDate)));
        }
    }

    private void updateDates() {
        Date currentDate = State.getInstance().getDate();
        for (int i = 0; i < 5; ++i) {
            dateViews[i].setText(DateCalc.formatDate(currentDate, dateCalcs[i]));
        }
    }

    private void updateWeather() {
        Weather weather = State.getInstance().getWeather();
        if (m_Page == ActivityBase.WEATHER_VIEW) {
            moonView.setImageResource(weather.getImgId());
        }
        weatherView.setText("Wetter: " + weather.getDescription());
        windView.setText("Wind: " + weather.getWindDesc());
        temperatureView.setText(weather.getAdditionalLabel() + " " + weather.getAdditionalDesc());
        minTempView.setText("Max.: " + String.format("%.1f", weather.getMaxTemp()) + "°");
        maxTempView.setText("Min.: " + String.format("%.1f", weather.getMinTemp()) + "°");
    }

    public void activeGroupChanged() {
        notesText.setEnabled(false);
        rollRandomEventButton.setEnabled(false);
        Events.getInstance().activeGroupChanged();

        readClimateRule();
        readDateCalcs();
        readLastWeather();
        readRandomCategory();
        randomCategoryView.setText(RandomEvents.getCategoryDescs()[State.getInstance().getRandomEventCategory().ordinal()]);

        Date date = readCurrentDate(false);
        readInputCalc(date);
        readClimateAndWeather(date);

        dateChanged();
        ((MainActivity)getActivity()).requestBackup();
    }

    private boolean hasAddedEventHandlers = false;

    public void eventsRead() {
        notesText.setEnabled(true);
        rollRandomEventButton.setEnabled(true);
        notesText.setText(Events.getInstance().getEvent(State.getInstance().getDate()));
        if (!hasAddedEventHandlers) {
            rollRandomEventButton.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    newRandomEvent();
                }
            });
            notesText.addTextChangedListener(new TextWatcher() {
                @Override
                public void afterTextChanged(Editable s) {
                    if (!m_Listen || !m_ListenForEventChange)
                        return;
                    Events.getInstance().setEvent(State.getInstance().getDate(), s.toString(), true);
                    ((MainActivity)getActivity()).requestBackup();
                }
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count,
                                              int after) {
                }
                @Override
                public void onTextChanged(CharSequence s, int start, int before,
                                          int count) {
                }
            });
        }
        hasAddedEventHandlers = true;
    }

    private void updateEvent() {
        if (Events.getInstance().isReady()) {
            m_ListenForEventChange = false;
            notesText.setText(Events.getInstance().getEvent(State.getInstance().getDate()));
            m_ListenForEventChange = true;
        }
        ArrayList<String> holidays = Holidays.getInstance().getHolidays(State.getInstance().getDate());
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < holidays.size(); ++i) {
            builder.append(holidays.get(i));
            if (i != holidays.size() - 1) {
                builder.append("; ");
            }
        }
        holidaysText.setText(builder.toString());
    }

    private void forwardDate() {
        State.getInstance().incDate(false);
        Date date = State.getInstance().getDate();
        updateDateInputs(State.getInstance().getInputCalc(), date);
        ((MainActivity)getActivity()).maybeChangeWeather();
        ((MainActivity)getActivity()).saveDate();
        dateChanged();
    }

    private void backwardDate() {
        State.getInstance().decDate(false);
        Date date = State.getInstance().getDate();
        updateDateInputs(State.getInstance().getInputCalc(), date);
        if (State.getInstance().getLastWeather() != null) {
            State.getInstance().setWeather(State.getInstance().getLastWeather());
            State.getInstance().setLastWeather(null);
        }
        ((MainActivity)getActivity()).saveDate();
        dateChanged();
    }

    public void switchForward() {
        if (m_Page < ActivityBase.CALENDAR_VIEW)
            switchToView(m_Page + 1);
        else
            ((MainActivity)getActivity()).switchToTimesActivity();
    }

    public void switchBackward() {
        if (m_Page > ActivityBase.EVENTS_VIEW)
            switchToView(m_Page - 1);
    }

    private void daySelected() {
        if (!parseDate()) {
            DateCalc dateCalc = DateCalc.createDateCalc(State.getInstance().getInputCalc(), State.getInstance().getDate());
            m_Listen = false;
            daySpinner.setSelection(dateCalc.getDay() - 1, false);
            m_Listen = true;
        }
    }

    private void monthSelected() {
        if (!parseDate()) {
            DateCalc dateCalc = DateCalc.createDateCalc(State.getInstance().getInputCalc(), State.getInstance().getDate());
            m_Listen = false;
            monthSpinner.setSelection(dateCalc.getMonth() - 1, false);
            m_Listen = true;
        }
    }

    private void yearChanged() {
        if (!parseDate()) {
            DateCalc dateCalc = DateCalc.createDateCalc(State.getInstance().getInputCalc(), State.getInstance().getDate());
            m_Listen = false;
            yearField.setText("" + Math.abs(dateCalc.getYear()));
            m_Listen = true;
        }
    }

    private void dateCalcSelected() {
        if (!parseDate()) {
            m_Listen = false;
            dateCalcSpinner.setSelection(State.getInstance().getInputCalc().ordinal(), false);
            m_Listen = true;
        }
    }

    private ArrayAdapter<String> m_ClimateZonesAdapter;

    public void onPrepareDialog(int id, Dialog dialog) {
        if (id == CLIMATE_SELECTION) {
            m_ClimateZonesAdapter.clear();
            String[] titles = Climate.getZoneTitles();
            // ArrayAdapter.addAll is only available since API level 11; must use add
            for (int i = 0; i < titles.length; ++i)
                m_ClimateZonesAdapter.add(titles[i]);
        }
    }

    public Dialog onCreateDialog(int id) {
        if (id == CLIMATE_SELECTION) {
            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            builder.setTitle("Klimazone");
            m_ClimateZonesAdapter = new ArrayAdapter<String>(getActivity(), android.R.layout.select_dialog_singlechoice);
            int defaultItem = State.getInstance().getClimate();
            builder.setSingleChoiceItems(m_ClimateZonesAdapter, defaultItem, new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int item) {
                    climateSelected(item);
                    dialog.dismiss();
                }
            });
            AlertDialog alert = builder.create();
            return alert;
        }
        else if (id == RANDOM_CATEGORY_SELECTION) {
            String[] items = RandomEvents.getCategoryDescs();
            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            builder.setTitle("Gebiet");
            int defaultItem = State.getInstance().getRandomEventCategory().ordinal();
            builder.setSingleChoiceItems(items, defaultItem, new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int item) {
                    randomEventCategorySelected(item);
                    dialog.dismiss();
                }
            });
            AlertDialog alert = builder.create();
            return alert;
        }
        else if (id == DELETE_EVENT_QUESTION) {
            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            builder.setMessage("Bisheriges Ereignis löschen?")
                    .setCancelable(false)
                    .setPositiveButton("Ja", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.dismiss();
                            rollRandomEvent();
                        }
                    })
                    .setNegativeButton("Nein", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int id) {
                            dialog.cancel();
                        }
                    });
            AlertDialog alert = builder.create();
            return alert;
        }
        else {
            CharSequence[] items = new CharSequence[DateCalc.Calculations.values().length];
            for (int i = 0; i < items.length; ++i) {
                items[i] = DateCalc.getTitle(DateCalc.Calculations.values()[i]);
            }
            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            builder.setTitle("Zeitrechnung");
            final int index = id - DATE_CALC_SELECTION_BASE;
            int defaultItem = dateCalcs[index].ordinal();
            builder.setSingleChoiceItems(items, defaultItem, new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int item) {
                    dateCalcDisplaySelected(item, index);
                    dialog.dismiss();
                }
            });
            AlertDialog alert = builder.create();
            return alert;
        }
    }

    private void climateSelected(int item) {
        if (item == State.getInstance().getClimate())
            return;
        State.getInstance().setClimate(item);
        climateView.setText(Climate.getZoneTitle(item));
        ((MainActivity)getActivity()).rerollWeather();
        State.getInstance().setLastWeather(null);
        SharedPreferences.Editor editor = getActivity().getPreferences(Activity.MODE_PRIVATE).edit();
        editor.putInt(CLIMATE_ZONE + Groups.getInstance().getActiveGroupSuffix(), item);
        ((MainActivity)getActivity()).saveWeather(editor);
        editor.commit();
        ((MainActivity)getActivity()).requestBackup();
        updateWeather();
    }

    public void climateRuleSelected(int item) {
        if (item == State.getInstance().getClimateRule().ordinal())
            return;
        Climate.Rules rule = Climate.Rules.values()[item];
        State.getInstance().setClimateRule(rule);
        Climate.setRules(rule);
        int zone = Climate.getDefaultZone();
        State.getInstance().setClimate(zone);
        climateView.setText(Climate.getZoneTitle(zone));
        ((MainActivity)getActivity()).rerollWeather();
        State.getInstance().setLastWeather(null);
        SharedPreferences.Editor editor = getActivity().getPreferences(Activity.MODE_PRIVATE).edit();
        editor.putInt(CLIMATE_RULE_PREF + Groups.getInstance().getActiveGroupSuffix(), item);
        editor.putInt(CLIMATE_ZONE + Groups.getInstance().getActiveGroupSuffix(), zone);
        ((MainActivity)getActivity()).saveWeather(editor);
        editor.commit();
        ((MainActivity)getActivity()).requestBackup();
        updateWeather();
    }

    private void randomEventCategorySelected(int item) {
        RandomEvents.EventCategories category = RandomEvents.EventCategories.values()[item];
        if (category == State.getInstance().getRandomEventCategory())
            return;
        State.getInstance().setRandomEventCategory(category);
        randomCategoryView.setText(RandomEvents.getCategoryDescs()[item]);
        SharedPreferences.Editor editor = getActivity().getPreferences(Activity.MODE_PRIVATE).edit();
        editor.putInt(RANDOM_CATEGORY + Groups.getInstance().getActiveGroupSuffix(), item);
        editor.commit();
        ((MainActivity)getActivity()).requestBackup();
        newRandomEvent();
    }

    private void newWeather() {
        ((MainActivity)getActivity()).rerollWeather();
        State.getInstance().setLastWeather(null);
        SharedPreferences.Editor editor = getActivity().getPreferences(Activity.MODE_PRIVATE).edit();
        ((MainActivity)getActivity()).saveWeather(editor);
        editor.commit();
        ((MainActivity)getActivity()).requestBackup();
        updateWeather();
    }

    private void newRandomEvent() {
        if (Events.getInstance().isCustomEvent(State.getInstance().getDate())) {
            getActivity().showDialog(DELETE_EVENT_QUESTION);
        }
        else
            rollRandomEvent();
    }

    private void rollRandomEvent() {
        String randomEvent = RandomEvents.getRandomEvent(State.getInstance().getRandomEventCategory());
        m_ListenForEventChange = false;
        notesText.setText(randomEvent);
        m_ListenForEventChange = true;
        Events.getInstance().setEvent(State.getInstance().getDate(), randomEvent, false);
        ((MainActivity)getActivity()).requestBackup();
    }

    private void dateCalcDisplaySelected(int item, int index) {
        dateCalcs[index] = DateCalc.Calculations.values()[item];
        dateViews[index].setText(DateCalc.formatDate(State.getInstance().getDate(), dateCalcs[index]));
        SharedPreferences.Editor editor = getActivity().getPreferences(Activity.MODE_PRIVATE).edit();
        editor.putInt(ActivityBase.DATE_PREF + index + Groups.getInstance().getActiveGroupSuffix(), item);
        editor.commit();
        ((MainActivity)getActivity()).requestBackup();
    }

    private boolean parseDate() {
        DateCalc.InputCalculations inputCalc = DateCalc.InputCalculations.values()[dateCalcSpinner.getSelectedItemPosition()];
        Date date = null;
        int day = daySpinner.getSelectedItemPosition() + 1;
        int month = monthSpinner.getSelectedItemPosition() + 1;
        String text = yearField.getText().toString();
        if (text != null && !text.equals("")) {
            int year = 0;
            try {
                year = Integer.parseInt(text);
                date = DateCalc.parseDate(inputCalc, day, month, year);
            }
            catch (NumberFormatException e) {
            }
        }
        if (date == null) {
            Toast.makeText(getActivity(), "Ungültiges Datum!", Toast.LENGTH_LONG).show();
            return false;
        }
        else {
            State.getInstance().setDate(date, true);
            State.getInstance().setInputCalc(inputCalc);
            State.getInstance().setLastWeather(null);
            ((MainActivity)getActivity()).rerollWeather();
            ((MainActivity)getActivity()).saveDate();
            dateChanged();
            return true;
        }
    }

    Button forwardButton;
    Button backButton;

    Spinner daySpinner;
    Spinner monthSpinner;
    Spinner dateCalcSpinner;
    EditText yearField;

    TextView weekDayView;
    TextView moonPhaseView;
    ImageView moonView;

    TextView[] dateViews = new TextView[5];
    DateCalc.Calculations[] dateCalcs = new DateCalc.Calculations[5];

    ViewFlipper viewFlipper;

    TextView climateView;
    TextView windView;
    TextView temperatureView;
    TextView weatherView;
    TextView minTempView;
    TextView maxTempView;
    ImageButton rollWeatherButton;

    EditText notesText;
    TextView randomCategoryView;
    ImageButton rollRandomEventButton;
    EditText holidaysText;
}
