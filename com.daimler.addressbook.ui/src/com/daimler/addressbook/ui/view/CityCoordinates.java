package com.daimler.addressbook.ui.view;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Built-in coordinates for common cities, so the map works for them without any
 * online lookup. Unknown cities are looked up online by the map page (Nominatim).
 */
final class CityCoordinates {

	private static final Map<String, double[]> CITIES = new HashMap<>();

	static {
		put("Chennai", 13.0827, 80.2707);
		put("Bangalore", 12.9716, 77.5946);
		put("Bengaluru", 12.9716, 77.5946);
		put("Pune", 18.5204, 73.8567);
		put("Mumbai", 19.0760, 72.8777);
		put("Delhi", 28.6139, 77.2090);
		put("New Delhi", 28.6139, 77.2090);
		put("Hyderabad", 17.3850, 78.4867);
		put("Kolkata", 22.5726, 88.3639);
		put("Coimbatore", 11.0168, 76.9558);
		put("Madurai", 9.9252, 78.1198);
		put("Mysore", 12.2958, 76.6394);
		put("Stuttgart", 48.7758, 9.1829);
		put("Berlin", 52.5200, 13.4050);
		put("Munich", 48.1351, 11.5820);
		put("Frankfurt", 50.1109, 8.6821);
	}

	private CityCoordinates() {
	}

	private static void put(String city, double lat, double lon) {
		CITIES.put(city.toLowerCase(Locale.ROOT), new double[] { lat, lon });
	}

	/** {lat, lon} or null if the city is not known. */
	static double[] lookup(String city) {
		return city == null ? null : CITIES.get(city.trim().toLowerCase(Locale.ROOT));
	}
}
