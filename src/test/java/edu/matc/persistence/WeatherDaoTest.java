package edu.matc.persistence;

import edu.matc.entity.Weather;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.ws.rs.WebApplicationException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests retrieving weather data from Open-Meteo API
 *
 * @author kmiller
 */
class WeatherDaoTest {

    private WeatherDao dao;

    /**
     * Initializes the WeatherDao before each test.
     */
    @BeforeEach
    void setUp() {
        dao = new WeatherDao("https://api.open-meteo.com/v1/forecast");
    }

    /**
     * Tests retrieving weather data for valid coordinates.
     * Verifies location, temperature, wind speed, and measurement units.
     *
     * @throws Exception if an error occurs while retrieving weather data
     */
    @Test
    void getWeatherSuccess()  throws Exception {

        Weather weather = dao.getWeather(43.07, -89.40);

        assertNotNull(weather);
        assertNotNull(weather.getCurrent());

        // verify location returned by the API
        assertEquals(43.07, (Double) weather.getLatitude(), 0.1);
        assertEquals(-89.40, (Double) weather.getLongitude(), 0.1);

        // verify weather data is in reasonable range
        double temperature = weather.getCurrent().getTemperature2m();
        double windSpeed = weather.getCurrent().getWindSpeed10m();

        assertTrue(temperature > -150 && temperature < 150);
        assertTrue(windSpeed >= 0);

        // verify units are returned by the API
        assertNotNull(weather.getCurrent());
        assertEquals("°F", weather.getCurrentUnits().getTemperature2m());
        assertEquals("mp/h", weather.getCurrentUnits().getWindSpeed10m());

    }

    /**
     * Tests that invalid coordinates result in a WebApplicationException.
     */
    @Test
    void getWeatherInvalidCoordinates() {

        assertThrows(WebApplicationException.class, () -> {
            dao.getWeather(100.0, -89.40);
        });
    }
}