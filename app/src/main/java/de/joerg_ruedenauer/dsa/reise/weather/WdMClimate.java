package de.joerg_ruedenauer.dsa.reise.weather;

import java.util.Arrays;
import java.util.TreeMap;

import de.joerg_ruedenauer.dsa.util.Dice;
import dsa.suite.reise.R;

class WegeDesMeistersClimate extends Climate {
	
	public enum Zones {
		EwigesEis,
		Tundra,
		Taiga,
		Gemaessigt,
		Subtropisch,
		Wueste,
		Tropen
	}
	
	private static String[] zoneTitles = 
	{
		"Ewiges Eis",
		"Tundra",
		"Taiga / Gemäßigt Kalt",
		"Gemäßigtes Klima",
		"Subtropisches Klima",
		"Wüste",
		"Tropen"
	};
	
	protected String[] doGetZoneTitles() {
		return zoneTitles;
	}
	
	protected int doGetDefaultZone() {
		return Zones.Gemaessigt.ordinal();
	}
	
	protected Weather doRollWeather(int zone, int month) {
		return getClimate(Zones.values()[zone], month).rollWeather(month);
	}
	
	protected int doGetImageId(Weather weather, int defaultId) {
		if (!(weather instanceof WegeDesMeistersWeather))
			return defaultId;
		WegeDesMeistersWeather wdmWeather = (WegeDesMeistersWeather)weather;
		TreeMap<String, Integer> imgMap = getNamesToImgs(wdmWeather.getMaxTemp());
		if (imgMap.containsKey(wdmWeather.getDescription())) {
			return imgMap.get(wdmWeather.getDescription());
		}
		else {
			return defaultId;
		}
	}
	
	protected Weather doChangeWeather(Weather oldWeather, int zone, int month) {
		if (!(oldWeather instanceof WegeDesMeistersWeather)) {
			return doRollWeather(zone, month);
		}
    	switch (Dice.roll(6)) {
	    	case 1:
	    	case 2:
	    	case 3:
	    		return oldWeather;
	    	case 4:
	    	{
				Weather newWeather1 = doRollWeather(zone, month);
				Weather newWeather2 = doRollWeather(zone, month);
				if (newWeather1.getDescription().equals(oldWeather.getDescription())) {
					return newWeather1;
				}
				else if (newWeather2.getDescription().equals(oldWeather.getDescription())) {
					return newWeather2;
				}
				else {
					int dist1 = Math.abs(((WegeDesMeistersWeather)oldWeather).getDiceRoll() - ((WegeDesMeistersWeather)newWeather1).getDiceRoll());
					int dist2 = Math.abs(((WegeDesMeistersWeather)oldWeather).getDiceRoll() - ((WegeDesMeistersWeather)newWeather2).getDiceRoll());
					return dist1 < dist2 ? newWeather1 : newWeather2;
				}
	    	}
	    	case 5:
	    	case 6:
	    		return doRollWeather(zone, month);
			default:
		    	return oldWeather;
    	}
	}
	
	private static WdMClimateZone[] climates = null;
	
	private static TreeMap<String, Integer> sNamesToImgsPos = null;
	private static TreeMap<String, Integer> sNamesToImgsNeg = null;
	
	static String[] sDescs = 
	{
		/*  0 */"klar",
		/*  1 */"bedeckt",
		/*  2 */"bedeckt, leichter Schneefall",
		/*  3 */"bedeckt, stetiger Schneefall",
		/*  4 */"heftiger Schneefall",
		/*  5 */"bedeckt, leichter Niederschlag",
		/*  6 */"bedeckt, stetiger Niederschlag",
		/*  7 */"stürmisch",
		/*  8 */"bedeckt, starker Niederschlag",
		/*  9 */"starker Dauerregen",
		/* 10 */"neblig",
		/* 11 */"Wolkenbruch",
		/* 12 */"schwül, dunstig",
		/* 13 */"einzelne Wolken"
	};
	                      
	static TreeMap<String, Integer> getNamesToImgs(double maxTemp) {
		if (maxTemp >= 0) {
			if (sNamesToImgsPos == null) {
				sNamesToImgsPos = new TreeMap<String, Integer>();
				sNamesToImgsPos.put(sDescs[0], R.drawable.klar);
				sNamesToImgsPos.put(sDescs[1], R.drawable.bedeckt);
				sNamesToImgsPos.put(sDescs[2], R.drawable.leichterschnee);
				sNamesToImgsPos.put(sDescs[3], R.drawable.schnee);
				sNamesToImgsPos.put(sDescs[4], R.drawable.schnee);
				sNamesToImgsPos.put(sDescs[5], R.drawable.leichterregen);
				sNamesToImgsPos.put(sDescs[6], R.drawable.regen);
				sNamesToImgsPos.put(sDescs[7], R.drawable.sturm);
				sNamesToImgsPos.put(sDescs[8], R.drawable.regen);
				sNamesToImgsPos.put(sDescs[9], R.drawable.regen);
				sNamesToImgsPos.put(sDescs[10], R.drawable.nebel);
				sNamesToImgsPos.put(sDescs[11], R.drawable.sturm);
				sNamesToImgsPos.put(sDescs[12], R.drawable.wenigwolken);
				sNamesToImgsPos.put(sDescs[13], R.drawable.wenigwolken);
			}
			return sNamesToImgsPos;
		}
		else {
			if (sNamesToImgsNeg == null) {
				sNamesToImgsNeg = new TreeMap<String, Integer>();
				sNamesToImgsNeg.put(sDescs[0], R.drawable.klar);
				sNamesToImgsNeg.put(sDescs[1], R.drawable.bedeckt);
				sNamesToImgsNeg.put(sDescs[2], R.drawable.leichterschnee);
				sNamesToImgsNeg.put(sDescs[3], R.drawable.schnee);
				sNamesToImgsNeg.put(sDescs[4], R.drawable.schnee);
				sNamesToImgsNeg.put(sDescs[5], R.drawable.leichterschnee);
				sNamesToImgsNeg.put(sDescs[6], R.drawable.schnee);
				sNamesToImgsNeg.put(sDescs[7], R.drawable.sturm);
				sNamesToImgsNeg.put(sDescs[8], R.drawable.schnee);
				sNamesToImgsNeg.put(sDescs[9], R.drawable.regen);
				sNamesToImgsNeg.put(sDescs[10], R.drawable.nebel);
				sNamesToImgsNeg.put(sDescs[11], R.drawable.sturm);
				sNamesToImgsNeg.put(sDescs[12], R.drawable.wenigwolken);
				sNamesToImgsNeg.put(sDescs[13], R.drawable.wenigwolken);
			}
			return sNamesToImgsNeg;
		}
	}
	
	private static WdMClimateZone[] getClimates() {
		if (climates == null) {
			climates = new WdMClimateZone[7];
			climates[0] = new WdMClimateZone(
					new int[][]{{1,2,3,4},{5,6,7,8,9,10,11,12},{13,14,15},{16,17,18},{19,20}}, 
					new double[] {3, 3, 1, -3, -6, -7, -7, -6, -3, 0, 1, 3, 3}, // Esperanza, Antarktis (Praios = Januar) 
					new double[] {-2, -3, -6, -11, -13, -15, -15, -15, -11, -7, -5, -2, -2}, 
					null, 
					null, 
					new int[]{0, 1, 2, 3, 4 },
					new int[]{2, 1, 2, 3, 5},
					new int[]{0, 1, 1, 1, 0});
			climates[1] = new WdMClimateZone(
					new int[][]{{1,2,3,4,5,6},{7,8,9,10,11,12},{13,14,15,16},{17,18,19},{20}}, 
					new double[] {11.6, 10.8, 7.1, 1.9, -1.1, -3.4, -4.6, -4.8, -4.6, -0.3, 4.6, 8.7, 11.6}, // Nuuk, Grönland 
					new double[] {4.5, 4.5, 2.1, -2.5, -6.1, -9, -10.5, -11.1, -10.8, -6, -0.8, 2, 4.5}, 
					null, 
					null, 
					new int[]{0, 1, 5, 6, 7},
					new int[]{2, 1, 2, 3, 5},
					new int[]{0, 1, 1, 1, 0});
			climates[2] = new WdMClimateZone(
					new int[][]{{1,2,3,4,5,6,7,8},{9,10},{11,12,13},{14,15},{16,17,18,19,20}}, 
					new double[] {21.3, 20, 15.1, 10, 4.6, 1.3, -0.5, -0.6, 2.9, 8.2, 15, 20, 21.3}, // Göteborg, Schweden 
					new double[] {13, 12.4, 8.9, 5.2, 0.7, -3.1, -4.8, -5.3, -2.8, 0.8, 5.8, 10.8, 13}, 
					new int[][]{{1,2,3,4,5,6},{7,8,9,10,11,12},{13,14,15},{16,17,18},{19,20}}, 
					new int[]{3,4,5,6,7,8,9,10,11}, 
					new int[]{0, 1, 5, 8, 9},
					new int[]{2, 1, 2, 3, 5},
					new int[]{3, 2, 1, 0, 0});
			climates[3] = new WdMClimateZone(
					new int[][]{{1,2,3,4,5,6,7},{8,9,10,11,12},{},{13,14,15},{16,17,18},{19,20}}, 
					new double[] {22.3, 22.4, 19.1, 14.6, 8.5, 5.2, 4.2, 5.6, 8.9, 13.1, 17.8, 20.8, 22.3}, // Essen, Deutschland
					new double[] {13.4, 13.4, 11.1, 8, 3.7, 1.1, -0.2, 0.2, 2.4, 4.9, 8.8, 11.8, 13.4}, 
					new int[][]{{1,2,3,4,5,6},{7,8},{9,10},{11,12,13,14},{15,16,17},{18,19,20}}, 
					new int[]{3,4,5,9,10,11}, 
					new int[]{0, 1, 10, 5, 8, 11},
					new int[]{2, 1, 0, 2, 3, 5},
					new int[]{4, 3, 1, 2, 0, 1});
			climates[4] = new WdMClimateZone(
					new int[][]{{1,2,3,4,5,6},{7},{8,9,10,11,12},{13,14,15,16},{17,18,19},{20}}, 
					new double[] {32.4, 32.2, 30.7, 29.9, 29.4, 29, 29.4, 30.3, 31, 31.4, 31.7, 31.9, 32.4 }, // Daressalam, Tansania (Praios = Februar) 
					new double[] {23.1, 22.7, 22.7, 21.4, 19.5, 18.7, 18.5, 18.7, 20, 21.4, 22.8, 23.3, 23.1}, 
					new int[][]{{1,2},{3,4,5,6,7},{},{8,9,10,11},{12,13,14,15,16,17},{18,19,20}}, 
					new int[]{2,3,8,9}, 
					new int[]{0, 12, 1, 5, 8, 9},
					new int[]{1, 0, 1, 2, 3, 5},
					new int[]{6, 6, 1, 3, 2, 2});
			climates[5] = new WdMClimateZone(
					new int[][]{{1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16},{17,18},{19},{20}},
					new double[] {44.6, 43.9, 40.2, 34, 27.2, 22, 21.6, 25.1, 28.6, 33.3, 38, 43.4, 44.6}, // In Salah, Algerien
					new double[] {29, 28.6, 25.7, 19.6, 13, 7.8, 7, 9.9, 13.2, 17.1, 22, 27.5, 29},
					null, 
					null, 
					new int[]{0, 13, 1, 8},
					new int[]{0, 1, 2, 5},
					new int[]{6, 4, 3, 2});
			climates[6] = new WdMClimateZone(
					new int[][]{{1,2,3,4},{5,6,7,8,9,10,11,12,13,14,15},{16,17,18,19},{20}, {}},
					new double[] {27.6, 28.8, 30.2, 29.9, 29.5, 29.6, 30, 30.8, 31.2, 31.2, 30.6, 28.5, 27.6}, // Kinshasa, Kongo
					new double[] {17.7, 19, 20.4, 21.4, 21.4, 21.6, 21.6, 21.6, 21.9, 21.5, 21.8, 19.2, 17.7}, 
					new int[][]{{1,2},{3,4,5,6},{7,8},{9,10,11,12,13,14},{15,16,17,18,19,20}}, 
					new int[]{2,3,8,9}, 
					new int[]{0, 12, 1, 5, 8},
					new int[]{1, 0, 2, 2, 5},
					new int[]{5, 5, 3, 2, 2});			
		}
		return climates;
	}
	
	private static WdMClimateZone getClimate(Zones zone, int month) {
		if (zone == Zones.Gemaessigt && (month == 6 || month == 7 || month == 8)) {
			zone = Zones.Taiga;
		}
		return getClimates()[zone.ordinal()];
	}
}

class WdMClimateZone {
	
	public Weather rollWeather(int month) {
		int[][] probs = m_Probs1;
		if (m_Months2 != null && m_Probs2 != null && Arrays.binarySearch(m_Months2, month) >= 0) {
			probs = m_Probs2;
		}
		int roll = Dice.roll(20);
		int index = 0;
		for (int i = 0; i < probs.length; ++i) {
			if (Arrays.binarySearch(probs[i], roll) >= 0) {
				index = i;
				break;
			}
		}
		int wind = Dice.roll(6) + m_Winds[index];
		int temp = Dice.roll(6) + m_Temps[index];
		double tempChange = 0.0;
		double tempVar = (Dice.roll(20) - 10) / 10.0;
		switch (temp) {
		case 1:
			tempChange = tempVar - 8.0;
			break;
		case 2:
			tempChange = tempVar - 5.0;
			break;
		case 3:
		case 4:
			tempChange = tempVar - 2.5;
			break;
		case 5:
		case 6:
			tempChange = tempVar;
			break;
		case 7:
		case 8:
			tempChange = tempVar + 2.5;
			break;
		case 9:
			tempChange = tempVar + 5;
			break;
		case 10:
			tempChange = tempVar + 7.5;
			break;
		case 11:
		case 12:
			tempChange = tempVar + 10;
			break;
		default:
			tempChange = tempVar;
			break;
		}
		double maxTemp = m_MaxTemps[month-1] + tempChange;
		String desc = WegeDesMeistersClimate.sDescs[m_DescIndices[index]];
		if (m_DescIndices[index] == 9 /*starker Dauerregen*/ && maxTemp < 0)
			desc = WegeDesMeistersClimate.sDescs[4]; // starker Schneefall
		int imgId = WegeDesMeistersClimate.getNamesToImgs(maxTemp).get(desc);
		return new WegeDesMeistersWeather(desc, imgId, wind, temp, roll, m_MinTemps[month - 1] + tempChange, maxTemp);
	}
	
	public WdMClimateZone(int[][] probs1, double[] maxs, double[] mins, int[][] probs2, int[] months2, int[] descs, int[] wind, int[] temp) {
		m_Probs1 = probs1;
		m_Probs2 = probs2;
		if (m_Probs2 != null && m_Probs2.length != m_Probs1.length) throw new IllegalArgumentException("Wrong number of second probs!");
		m_MaxTemps = maxs;
		if (m_MaxTemps.length != 13) throw new IllegalArgumentException("Wrong number of max temps!");
		m_MinTemps = mins;
		if (m_MinTemps.length != 13) throw new IllegalArgumentException("Wrong number of min temps!");
		m_Months2 = months2;
		m_DescIndices = descs;
		if (m_DescIndices.length != m_Probs1.length) throw new IllegalArgumentException("Wrong number of descs!");
		m_Winds = wind;
		if (m_Winds.length != m_Probs1.length) throw new IllegalArgumentException("Wrong number of winds!");
		m_Temps = temp;
		if (m_Temps.length != m_Probs1.length) throw new IllegalArgumentException("Wrong number of temps!");
	}
	
	private int[][] m_Probs1;
	private int[][] m_Probs2;
	private int[] m_Months2;
	private int[] m_DescIndices;
	private int[] m_Winds;
	private int[] m_Temps;
	private double[] m_MaxTemps;
	private double[] m_MinTemps;
}
