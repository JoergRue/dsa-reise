package de.joerg_ruedenauer.dsa.reise.weather;

import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;

class WegeDesEntdeckersWeather extends Weather {

	private static String[] sCloudDescs = 
	{
		"völlig wolkenlos",
		"einzelne Wolken",
		"bewölkt mit Wolkenlücken",
		"geschlossene Wolkendecke"
	};
	
	private static String[] sWindDescs = 
	{
		"windstill",
		"leichter Wind",
		"sanfte Brise",
		"frische Brise",
		"steife Brise",
		"starker Wind",
		"Sturm"
	};
	
	private static String[] sPrecipitationDescs = 
	{
		"keiner",
		"Nieselregen",
		"ergiebiger Regen",
		"Wolkenbruch",
		"ein paar Flocken",
		"ergiebiger Schneefall",
		"Dauerschnee"
	};
	
	private int m_Clouds;
	private int m_Wind;
	private int m_Precipitation;
	private double m_MinTemp;
	private double m_MaxTemp;
	private int m_ImgId;

	private static String CLOUD = "WEATHER_CLOUD";
	private static String WIND = "WEATHER_WIND";
	private static String PREC = "WEATHER_PREC";
	private static String IMG = "WEATHER_IMG";
	private static String MINTEMP = "WEATHER_MINTEMP";
	private static String MAXTEMP = "WEATHER_MAXTEMP";
	
	public void save(Editor editor, String prefix) {
		editor.putInt(RULES + prefix, 1);
		editor.putInt(CLOUD + prefix, m_Clouds);
		editor.putInt(WIND + prefix, m_Wind);
		editor.putInt(PREC + prefix, m_Precipitation);
		editor.putInt(IMG + prefix, m_ImgId);
		editor.putFloat(MINTEMP + prefix, (float)m_MinTemp);
		editor.putFloat(MAXTEMP + prefix, (float)m_MaxTemp);
	}
	
	public static WegeDesEntdeckersWeather load(SharedPreferences prefs, String prefix) {
		int clouds = prefs.getInt(CLOUD + prefix, 0);
		int wind = prefs.getInt(WIND + prefix, 0);
		int prec = prefs.getInt(PREC + prefix, 0);
		int img = prefs.getInt(IMG + prefix, 0);
		double minTemp = prefs.getFloat(MINTEMP + prefix, 10.0f);
		double maxTemp = prefs.getFloat(MAXTEMP + prefix, 20.0f);
		WegeDesEntdeckersWeather weather = new WegeDesEntdeckersWeather(clouds, wind, prec, img, minTemp, maxTemp);
		weather.setImgId(Climate.getImageId(weather, img));
		return weather;
	}
	
	private void setImgId(int id) {
		m_ImgId = id;
	}
	
	public WegeDesEntdeckersWeather(int clouds, int wind, int precipitation, int imgId, double minTemp, double maxTemp) {
		m_Clouds = clouds;
		m_Wind = wind;
		m_Precipitation = precipitation;
		m_ImgId = imgId;
		m_MinTemp = minTemp;
		m_MaxTemp = maxTemp;
	}

	@Override
	public String getDescription() {
		return sCloudDescs[m_Clouds];
	}

	@Override
	public int getImgId() {
		return m_ImgId;
	}

	@Override
	public double getMaxTemp() {
		return m_MaxTemp;
	}

	@Override
	public double getMinTemp() {
		return m_MinTemp;
	}

	@Override
	public String getWindDesc() {
		return sWindDescs[m_Wind];
	}

	@Override
	public String getAdditionalLabel() {
		return "Niederschlag:";
	}

	@Override
	public String getAdditionalDesc() {
		return sPrecipitationDescs[m_Precipitation];
	}
	
	public int getClouds() {
		return m_Clouds;
	}
	
	public int getWind() {
		return m_Wind;
	}
	
	public int getPrecipitation() {
		return m_Precipitation;
	}
}
