package ar.uba.fi.tesis.lib.utils;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Formats {

	public static String formatTime(int miliseconds) {
		Date date = new Date(miliseconds);
		DateFormat formatter = new SimpleDateFormat("mm:ss:SSS");
		return formatter.format(date);
	}
}
