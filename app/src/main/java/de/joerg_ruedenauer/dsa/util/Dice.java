package de.joerg_ruedenauer.dsa.util;

import java.util.Calendar;
import java.util.Random;

public class Dice {

	  private static class RandomHolder {
		    static final Random RANDOM = new Random(Calendar.getInstance().getTimeInMillis());
		  }

		  public static int roll(int max) {
		    return RandomHolder.RANDOM.nextInt(max) + 1;
		  }
		  
		  private Dice() {
		  }
		  
}
