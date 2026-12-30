package net.mrbt0907.thetitans.util;

public class StringUtil
{
	private static final String[] SUFFIXES = {"Million", "Billion", "Trillion", "Quadrillion", "Quintillion", "Sextillion", "Septillion", "Octillion", "Nonillion", "Decillion"};

	/**Shortens large numbers into a readable format. 1500000 becomes 1.5 Million*/
	public static String parseDouble(double value)
	{
		if (value >= 1.0E36D)
			return "Infinity (" + (int) Math.floor((value / Double.MAX_VALUE) * 100) + "%)";
		if (value < 1.0E6D)
			return String.valueOf((int) Math.floor(value));

		int index = 0;
		double unit = 1.0E6D;
		while (index < SUFFIXES.length - 1 && value >= unit * 1000.0D)
		{
			unit *= 1000.0D;
			index++;
		}
		return Math.floor(value / unit * 10.0D) / 10.0D + " " + SUFFIXES[index];
	}
}
