package de.joerg_ruedenauer.dsa.reise.weather;

import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;

class WegeDesMeistersWeather extends Weather {
	
	private static String[] s_TempDescs = 
	{
			"sehr kalt",
			"kalt",
			"kühl",
			"normal",
			"warm",
			"sehr warm",
			"heiß",
			"sehr heiß"
	};
	
	private static String[] s_WindDescs = 
	{
			"windstill",
			"laues Lüftchen",
			"leichte Brise",
			"frische Brise",
			"steife Brise",
			"Sturm",
			"starker Sturm",
			"Orkan"
	};
	
	private String m_Desc;
	private int m_Wind;
	private int m_Temp;
	private int m_ImgId;
	private int m_DiceRoll;
	private double m_Min;
	private double m_Max;
	
	private static String DESC = "WEATHER_DESC";
	private static String WIND = "WEATHER_WIND";
	private static String TEMP = "WEATHER_TEMP";
	private static String IMG = "WEATHER_IMG";
	private static String ROLL = "WEATHER_ROLL";
	private static String MINTEMP = "WEATHER_MINTEMP";
	private static String MAXTEMP = "WEATHER_MAXTEMP";
	
	public void save(Editor editor, String prefix) {
		editor.putInt(RULES + prefix, 0);
		editor.putString(DESC + prefix, m_Desc);
		editor.putInt(WIND + prefix, m_Wind);
		editor.putInt(TEMP + prefix, m_Temp);
		editor.putInt(IMG + prefix, m_ImgId);
		editor.putInt(ROLL + prefix, m_DiceRoll);
		editor.putFloat(MINTEMP + prefix, (float)m_Min);
		editor.putFloat(MAXTEMP + prefix, (float)m_Max);
	}
	
	public String getDescription() {
		return m_Desc;
	}
	
	public int getTemperature() {
		return m_Temp;
	}
	
	public int getWind() {
		return m_Wind;
	}
	
	public int getImgId() {
		return m_ImgId;
	}
	
	public String getAdditionalLabel() {
		return "Rel. Temperatur:";
	}
	
	public String getAdditionalDesc() {
		return s_TempDescs[m_Temp];
	}
	
	public String getWindDesc() {
		return s_WindDescs[m_Wind];
	}
	
	public int getDiceRoll() {
		return m_DiceRoll;
	}
	
	public double getMaxTemp() {
		return m_Max;
	}
	
	public double getMinTemp() {
		return m_Min;
	}
	
	public static WegeDesMeistersWeather load(SharedPreferences prefs, String prefix) {
		String desc = prefs.getString(DESC + prefix, "");
		int wind = prefs.getInt(WIND + prefix, 0);
		int temp = prefs.getInt(TEMP + prefix, 0);
		int img = prefs.getInt(IMG + prefix, 0);
		int roll = prefs.getInt(ROLL + prefix, 0);
		double minTemp = prefs.getFloat(MINTEMP + prefix, 10.0f);
		double maxTemp = prefs.getFloat(MAXTEMP + prefix, 20.0f);
		WegeDesMeistersWeather weather = new WegeDesMeistersWeather(desc, img, wind, temp, roll, minTemp, maxTemp, true);
		weather.setImageId(Climate.getImageId(weather, img));
		return weather;
	}
	
	private void setImageId(int imageId) {
		m_ImgId = imageId;
	}
	
	public WegeDesMeistersWeather(String desc, int imgId, int wind, int temp, int diceRoll, double min, double max) {
		m_Desc = desc;
		m_ImgId = imgId;
		switch (temp) {
		case 1:
			m_Temp = 0;
			break;
		case 2:
			m_Temp = 1;
			break;
		case 3:
		case 4:
			m_Temp = 2;
			break;
		case 5:
		case 6:
			m_Temp = 3;
			break;
		case 7:
		case 8:
			m_Temp = 4;
			break;
		case 9:
			m_Temp = 5;
			break;
		case 10:
			m_Temp = 6;
			break;
		case 11:
		case 12:
			m_Temp = 7;
			break;
		default:
			m_Temp = 3;
			break;
		}
		switch (wind) {
		case 1:
		case 2: 
		case 3:
			m_Wind = 0;
			break;
		case 4:
			m_Wind = 1;
			break;
		case 5:
			m_Wind = 2;
			break;
		case 6:
			m_Wind = 3;
			break;
		case 7:
			m_Wind = 4;
			break;
		case 8:
			m_Wind = 5;
			break;
		case 9:
		case 10:
			m_Wind = 6;
			break;
		case 11:
			m_Wind = 7;
			break;
		default:
			m_Wind = 1;
			break;
		}
		
		m_DiceRoll = diceRoll;
		m_Min = min;
		m_Max = max;
	}
	
	private WegeDesMeistersWeather(String desc, int imgId, int wind, int temp, int diceRoll, double min, double max, boolean flag) {
		m_Desc = desc;
		m_ImgId = imgId;
		m_Temp = temp;
		m_Wind = wind;
		m_DiceRoll = diceRoll;
		m_Min = min;
		m_Max = max;
	}
}
