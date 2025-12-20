package br.com.archivium.archiviumapi.utility;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateUtility {
	
	/**
	 * Formato: dd/MM/yyyy HH:mm:ss
	 */
	public final static String FORMATO_01 = "dd/MM/yyyy HH:mm:ss";
	
	/**
	 * Formato: ddMMyyyyHHmmss
	 */
	public final static String FORMATO_02 = "ddMMyyyyHHmmss";
	
	public static String formatarDataHora(LocalDateTime date, String formato) {
		DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(formato);
		return dateTimeFormatter.format(date);
		
	}
	

}
