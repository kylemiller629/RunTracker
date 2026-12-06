package edu.matc.persistence;

import edu.matc.entity.PostalCodesItem;
import edu.matc.entity.Response;
import edu.matc.util.PropertiesLoader;
import java.util.Properties;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests retrieving location information from the GeoNames API.
 *
 * @author kmiller
 */
class LocationDaoTest {

    private LocationDao dao;

    /**
     * Loads GeoNames configuration properties and initializes
     * the LocationDao before each test.
     *
     * @throws Exception if an error occurs during setup
     */
    @BeforeEach
    void setUp() throws Exception {

        PropertiesLoader loader = new PropertiesLoader() {};
        Properties properties = loader.loadProperties("/geonames.properties");

        dao = new LocationDao(
                properties.getProperty("geonames.api.url"),
                properties.getProperty("geonames.username")
        );
    }


    /**
     * Tests retrieving location information for a valid ZIP code.
     */
    @Test
    void getLocationSuccess() throws Exception {

        Response response = dao.getLocation("54166");

        assertNotNull(response);
        assertNotNull(response.getPostalCodes());
        assertFalse(response.getPostalCodes().isEmpty());

        PostalCodesItem location = response.getPostalCodes().get(0);

        assertEquals("54166", location.getPostalCode());
        assertEquals("Shawano", location.getPlaceName());
        assertEquals(44.785133, location.getLat(), 0.01);
        assertEquals(-88.603599, location.getLng(), 0.01);
    }

    /**
     * Tests retrieving location information for a nonexistent ZIP code.
     */
    @Test
    void getLocationNotFound() throws Exception {

        Response response = dao.getLocation("00000");

        assertNotNull(response);
        assertNotNull(response.getPostalCodes());
        assertTrue(response.getPostalCodes().isEmpty());
    }
}