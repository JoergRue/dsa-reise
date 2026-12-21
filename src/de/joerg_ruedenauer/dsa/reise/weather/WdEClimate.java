package de.joerg_ruedenauer.dsa.reise.weather;

import dsa.suite.reise.R;
import de.joerg_ruedenauer.dsa.util.Dice;

class WegeDesEntdeckersClimate extends Climate
{
	public enum Zones 
	{
		EwigesEis,
		EhernesSchwert,
		HoherNorden,
		TundraTaiga,
		BornlandThorwal,
		StreitendeReiche,
		ZentralesMittelreich,
		NoerdlichesHorasreich,
		AlmadaAranien,
		Rashtulswall,
		SuedlichesHorasreich,
		ReichDerErstenSonne,
		Khom,
		EchsensuempfeMeridiana,
		AltoumSuedmeer
	};
	
	private static String[] zoneTitles = 
	{
		"Ewiges Eis",
		"Ehernes Schwert",
		"Hoher Norden",
		"Tundra und Taiga",
		"Bornland, Thorwal",
		"Streitende Königreiche",
		"Zentrales Mittelreich",
		"Nördliches Horasreich",
		"Almada, Aranien",
		"Rashtulswall",
		"Südliches Horasreich",
		"Reich der Ersten Sonne",
		"Khôm",
		"Echsensümpfe, Meridiana",
		"Altoum, Südmeer"
	};
	
	@Override
	protected String[] doGetZoneTitles() {
		return zoneTitles;
	}
	
	protected int doGetDefaultZone() {
		return Zones.ZentralesMittelreich.ordinal();
	}
	
	private class MinMaxTemp {
		public MinMaxTemp(int min, int max) {
			m_Min = min;
			m_Max = max;
		}
		
		public int getMin() { return m_Min; }
		public int getMax() { return m_Max; }
		
		private int m_Min;
		private int m_Max;
	}

	@Override
	protected Weather doRollWeather(int zone, int month) {
		int clouds = calcClouds(zone);
		int wind = calcWind(month);
		MinMaxTemp temp = calcMinMaxTemp(zone, month, clouds, wind);
		int precipitation = calcPrecipitation(clouds, wind, temp.getMax());
		int imgId = calcImgId(clouds, wind, precipitation);
		return new WegeDesEntdeckersWeather(clouds, wind, precipitation, imgId, temp.getMin(), temp.getMax());
	}
	
	@Override
	protected Weather doChangeWeather(Weather oldWeather, int zone, int month) {
		if (!(oldWeather instanceof WegeDesEntdeckersWeather)) {
			return doRollWeather(zone, month);
		}
		WegeDesEntdeckersWeather oldW = (WegeDesEntdeckersWeather)oldWeather;
		switch (month) {
		// summer / winter
		case 1:
		case 2:
		case 6:
		case 7:
		case 8:
		case 12:
		case 13:
			switch (Dice.roll(20)) {
			case 10:
				return changeWind(oldW, zone, month, false);
			case 11:
				return changeTemp(oldW, zone, month);
			case 12:
				return changePrec(oldW, zone, month, false);
			case 13:
				return changePrec(changeCloud(oldW, zone, month, false), zone, month, false);
			case 14:
				return changeWind(oldW, zone, month, true);
			case 15:
				return changePrec(changeWind(oldW, zone, month, false), zone, month, false);
			case 16:
				return changePrec(oldW, zone, month, true);
			case 17:
				return changePrec(changeWind(oldW, zone, month, true), zone, month, true);
			case 18:
				return changePrec(changeCloud(oldW, zone, month, true), zone, month, true);
			case 19:
				return changePrec(changeWind(changeCloud(oldW, zone, month, false), zone, month, false), zone, month, false);
			case 20:
				return doRollWeather(zone, month);
			default:
				return oldWeather;
			}
		// spring / autumn
		default:
			switch (Dice.roll(20)) {
			case 5:
				return changeWind(oldW, zone, month, false);
			case 6:
				return changeTemp(oldW, zone, month);
			case 7:
				return changePrec(oldW, zone, month, false);
			case 8:
			case 9:
				return changePrec(changeCloud(oldW, zone, month, false), zone, month, false);
			case 10:
			case 11:
				return changeWind(oldW, zone, month, true);
			case 12:
			case 13:
				return changePrec(changeWind(oldW, zone, month, false), zone, month, false);
			case 14:
			case 15:
				return changePrec(oldW, zone, month, true);
			case 16:
				return changePrec(changeWind(oldW, zone, month, true), zone, month, true);
			case 17:
				return changePrec(changeCloud(oldW, zone, month, true), zone, month, true);
			case 18:
				return changePrec(changeWind(changeCloud(oldW, zone, month, false), zone, month, false), zone, month, false);
			case 19:
			case 20:
				return doRollWeather(zone, month);
			default:
				return oldWeather;
			}
		}
	}
	
	protected int doGetImageId(Weather weather, int defaultId)
	{
		if (!(weather instanceof WegeDesEntdeckersWeather))
			return defaultId;
		WegeDesEntdeckersWeather wdeWeather = (WegeDesEntdeckersWeather)weather;
		return calcImgId(wdeWeather.getClouds(), wdeWeather.getWind(), wdeWeather.getPrecipitation());
	}
	
	private WegeDesEntdeckersWeather changeCloud(WegeDesEntdeckersWeather oldWeather, int zone, int month, boolean changeTemp) {
		int newClouds = calcClouds(zone);
		MinMaxTemp temp = null;
		if (changeTemp) {
			temp = calcMinMaxTemp(zone, month, newClouds, oldWeather.getWind());
		}
		else {
			temp = new MinMaxTemp((int)oldWeather.getMinTemp(), (int)oldWeather.getMaxTemp());
		}
		return new WegeDesEntdeckersWeather(newClouds, oldWeather.getWind(), oldWeather.getPrecipitation(), 
				calcImgId(newClouds, oldWeather.getWind(), oldWeather.getPrecipitation()), temp.getMin(), temp.getMax());
	}
	
	private WegeDesEntdeckersWeather changeWind(WegeDesEntdeckersWeather oldWeather, int zone, int month, boolean changeTemp) {
		int newWind = calcWind(month);
		MinMaxTemp temp = null;
		if (changeTemp) {
			temp = calcMinMaxTemp(zone, month, oldWeather.getClouds(), newWind);
		}
		else {
			temp = new MinMaxTemp((int)oldWeather.getMinTemp(), (int)oldWeather.getMaxTemp());
		}
		return new WegeDesEntdeckersWeather(oldWeather.getClouds(), newWind, oldWeather.getPrecipitation(), 
				calcImgId(oldWeather.getClouds(), newWind, oldWeather.getPrecipitation()), temp.getMin(), temp.getMax());		
	}
	
	private WegeDesEntdeckersWeather changeTemp(WegeDesEntdeckersWeather oldWeather, int zone, int month) {
		MinMaxTemp temp = calcMinMaxTemp(zone, month, oldWeather.getClouds(), oldWeather.getWind());
		return new WegeDesEntdeckersWeather(oldWeather.getClouds(), oldWeather.getWind(), oldWeather.getPrecipitation(),
				oldWeather.getImgId(), temp.getMin(), temp.getMax());
	}
	
	private WegeDesEntdeckersWeather changePrec(WegeDesEntdeckersWeather oldWeather, int zone, int month, boolean changeTemp) {
		MinMaxTemp temp = null;
		if (changeTemp) {
			temp = calcMinMaxTemp(zone, month, oldWeather.getClouds(), oldWeather.getWind());
		}
		else {
			temp = new MinMaxTemp((int)oldWeather.getMinTemp(), (int)oldWeather.getMaxTemp());
		}
		int newPrec = calcPrecipitation(oldWeather.getClouds(), oldWeather.getWind(), temp.getMax());
		return new WegeDesEntdeckersWeather(oldWeather.getClouds(), oldWeather.getWind(), newPrec, 
				calcImgId(oldWeather.getClouds(), oldWeather.getWind(), newPrec), temp.getMin(), temp.getMax());				
	}
	
	private int calcImgId(int clouds, int wind, int precipitation) {
		int imgId = 0;
		switch (clouds) {
		case 0:
			imgId = R.drawable.klar;
			break;
		case 1:
			switch (precipitation) {
			case 0:
				imgId = R.drawable.wenigwolken;
				break;
			case 1:
				imgId = R.drawable.leichterregen;
				break;
			case 2:
			case 3:
				imgId = wind == 6 ? R.drawable.sturm : R.drawable.regen;
				break;
			case 4:
				imgId = R.drawable.leichterschnee;
				break;
			case 5:
			case 6:
			default:
				imgId = wind == 6 ? R.drawable.sturm : R.drawable.schnee;
				break;
			}
			break;
		case 2:
		case 3:
		default:
			switch (precipitation) {
			case 0:
				imgId = R.drawable.bedeckt;
				break;
			case 1:
				imgId = R.drawable.leichterregen;
				break;
			case 2:
			case 3:
				imgId = wind == 6 ? R.drawable.sturm : R.drawable.regen;
				break;
			case 4:
				imgId = R.drawable.leichterschnee;
				break;
			case 5:
			case 6:
			default:
				imgId = wind == 6 ? R.drawable.sturm : R.drawable.schnee;
				break;
			}
			break;
		}
		return imgId;
	}
	
	private MinMaxTemp calcMinMaxTemp(int zone, int month, int clouds, int wind) {
		int maxTemp = getMaxTemp(zone, month);
		int minTemp = maxTemp - Dice.roll(20) - 5;
		switch (clouds) {
		case 0:
			maxTemp += 10;
			break;
		case 1:
			maxTemp += 5;
			minTemp -= 5;
			break;
		case 2:
			break;
		case 3:
			maxTemp -= 5;
			minTemp += 5;
			break;
		default:
			break;
		}
		switch (wind) {
		case 0:
			maxTemp += 4;
			minTemp += 4;
			break;
		case 1:
			maxTemp += 2;
			minTemp += 2;
			break;
		case 2:
		case 3:
			break;
		case 4:
			maxTemp -= 2;
			minTemp -= 2;
			break;
		case 5:
			maxTemp -= 4;
			minTemp -= 4;
			break;
		case 6:
			maxTemp -= 6;
			minTemp -= 6;
			break;
		default:
			break;
		}
		if (minTemp > maxTemp) // could happen with clouds == 3
		{
			minTemp = maxTemp;
		}
		return new MinMaxTemp(minTemp, maxTemp);
	}
	
	private int[][] sPrecipitationBounds = 
	{
			{ 12, 19 },
			{ 9, 18 },
			{ 7, 17 },
			{ 5, 16 },
			{ 3, 15 },
			{ 2, 13 },
			{ 1, 10 }
	};
	
	private int calcPrecipitation(int clouds, int wind, int maxTemp) {
		switch (clouds) {
		case 0:
			return 0;
		case 1:
			if (Dice.roll(20) > 1)
				return 0;
			break;
		case 2:
			if (Dice.roll(20) > 4)
				return 0;
			break;
		case 3:
		default:
			if (Dice.roll(20) > 10)
				return 0;
			break;
		}
		// there is precipitation. Which kind?
		int precRoll = Dice.roll(20);
		int prec = 0;
		if (precRoll > sPrecipitationBounds[wind][0]) {
			if (precRoll > sPrecipitationBounds[wind][1]) {
				prec = 3;
			}
			else {
				prec = 2;
			}
		}
		else {
			prec = 1;
		}
		if (maxTemp < 0) {
			prec += 3;
		}
		return prec;
	}
	
	private static int[][] sMaxTemps = 
	{
		{ -20, -30, -40 },
		{ -10, -20, -30 },
		{ 0, -10, -20 },
		{ 5, 0, -5 },
		{ 10, 3, -5 },
		{ 10, 5, 0 },
		{ 15, 10, 5 },
		{ 20, 15, 10 },
		{ 20, 15, 10 },
		{ 5, 0, -10 },
		{ 25, 20, 15 },
		{ 25, 20, 15 },
		{ 40, 35, 30 },
		{ 30, 25, 20 },
		{ 35, 30, 25 }
	};
	
	private int getMaxTemp(int zone, int month) {
		switch (month) {
		// summer:
		case 1:
		case 2:
		case 12:
		case 13:
			return sMaxTemps[zone][0];
		// winter:
		case 6:
		case 7:
		case 8:
			return sMaxTemps[zone][2];
		// spring, autumn
		default:
			return sMaxTemps[zone][1];
		}
	}
	
	private int calcWind(int month) {
		switch (month) {
		// autumn
		case 3:
		case 4:
		case 5:
		{
			switch (Dice.roll(20)) {
			case 1:
			case 2:
			case 3:
				return 0;
			case 4:
			case 5:
				return 1;
			case 6:
			case 7:
				return 2;
			case 8:
			case 9:
			case 10:
				return 3;
			case 11:
			case 12:
			case 13:
			case 14:
				return 4;
			case 15:
			case 16:
			case 17:
			case 18:
				return 5;
			default:
				return 6;
			}
		}
		// others
		default:
			switch (Dice.roll(20)) {
			case 1:
			case 2:
			case 3:
			case 4:
				return 0;
			case 5:
			case 6:
			case 7:
				return 1;
			case 8:
			case 9:
			case 10:
				return 2;
			case 11:
			case 12:
			case 13:
				return 3;
			case 14:
			case 15:
			case 16:
				return 4;
			case 17:
			case 18:
			case 19:
				return 5;
			default:
				return 6;
			}
		}
	}

	private int calcClouds(int zone) {
		if (zone == Zones.Khom.ordinal()) {
			switch (Dice.roll(20)) {
			case 17:
			case 18:
				return 1;
			case 19:
				return 2;
			case 20:
				return 3;
			default:
				return 0;
			}
		}
		else {
			switch (Dice.roll(20)) {
			case 1:
			case 2:
			case 3:
			case 4:
				return 0;
			case 5:
			case 6:
			case 7:
			case 8:
			case 9:
			case 10:
				return 1;
			case 11:
			case 12:
			case 13:
			case 14:
			case 15:
			case 16:
				return 2;
			default:
				return 3;
			}
		}
	}

	
}