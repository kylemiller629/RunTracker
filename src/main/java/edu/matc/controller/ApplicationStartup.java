package edu.matc.controller;

import edu.matc.util.PropertiesLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import java.util.Properties;

import static com.mysql.cj.conf.PropertyKey.logger;

/**
 * Loads Cognito, weather, and GeoNames properties when the application starts.
 */
@WebServlet(
        name = "applicationStartup",
        urlPatterns = { "/application-startup" },
        loadOnStartup = 1
)
public class ApplicationStartup extends HttpServlet implements PropertiesLoader {

    private final Logger logger = LogManager.getLogger(this.getClass());

    /**
     * Loads properties and stores them in ServletContext
     * @throws ServletException servlet exception
     */
    @Override
    public void init() throws ServletException {

        ServletContext context = getServletContext();

        logger.info("Loading application properties");

        try {
            Properties properties = loadProperties("/cognito.properties");
            context.setAttribute("cognitoProperties", properties);

            Properties weatherProperties = loadProperties("/weather.properties");
            context.setAttribute("weatherProperties", weatherProperties);

            Properties geonamesProperties = loadProperties("/geonames.properties");
            context.setAttribute("geonamesProperties", geonamesProperties);

            logger.info("Successfully loaded application properties");
        } catch (Exception e) {
            logger.info("Unable to load application properties", e);
            throw new ServletException(e);
        }


    }
}
