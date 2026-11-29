package edu.matc.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import edu.matc.entity.Response;
import edu.matc.entity.PostalCodesItem;
import edu.matc.persistence.LocationDao;
import edu.matc.entity.User;
import edu.matc.entity.Weather;
import edu.matc.persistence.GenericDao;
import edu.matc.persistence.WeatherDao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.WebApplicationException;
import java.io.IOException;
import java.util.Properties;

/**
 * Controller to retrieve the logged in user's display information
 *
 * @author kmiller
 */
@WebServlet("/dashboard")
public class Dashboard  extends HttpServlet {

    private final Logger logger = LogManager.getLogger(this.getClass());

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        //check whether a user is logged in
        Integer userId = (Integer)req.getSession().getAttribute("userId");

        if (userId == null){
            resp.sendRedirect(req.getContextPath()+"/logIn");
            return;
        }


        // retrieve the user from db
        GenericDao<User> userDao = new GenericDao<>(User.class);
        User user = userDao.getById(userId);

        // if user doesn't exist redirect to login
        if (user == null) {
            req.getSession().invalidate();
            resp.sendRedirect(req.getContextPath()+"/logIn");
            return;
        }

        // pass user object to jsp
        req.setAttribute("user", user);

        //retrieve zip code from index form
        String zipCode = req.getParameter("zipCode");

        //retrieve api configs
        Properties locationProperties = (Properties)req.getServletContext().getAttribute("geonamesProperties");

        Properties weatherProperties = (Properties)req.getServletContext().getAttribute("weatherProperties");

        // create API DAO objects
        LocationDao locationDao = new LocationDao(locationProperties.getProperty("geonames.api.url"), locationProperties.getProperty("geonames.username"));
        WeatherDao weatherDao = new WeatherDao(weatherProperties.getProperty("weather.api.url"));

        // check whether a zip code was provided
        if (zipCode != null && !zipCode.trim().isEmpty()) {
            try {
                Response locationResponse = locationDao.getLocation(zipCode);

                if (locationResponse.getPostalCodes() != null && !locationResponse.getPostalCodes().isEmpty()) {

                    //extract lat and long
                    PostalCodesItem location = locationResponse.getPostalCodes().get(0);

                    double latitude = location.getLat();
                    double longitude = location.getLng();

                    // call open meteo through weatherdao
                    Weather weather = weatherDao.getWeather(latitude, longitude);

                    // make weather available to the jsp
                    req.setAttribute("weather", weather);
                    req.setAttribute("location", location);
                } else {
                    req.setAttribute("weatherError", "No location found for that ZIP code.");
                }
            } catch (WebApplicationException e) {
                logger.error("Weather service HTTP error", e);
                req.setAttribute("weatherError", "The weather service is currently unavailable. Please try again later.");

            } catch (JsonProcessingException e) {
                logger.error("Error processing weather API response", e);
                req.setAttribute("weatherError", "Unable to process weather information right now.");

            } catch (Exception e) {
                logger.error("Unable to retrieve weather", e);
                req.setAttribute("weatherError", "Unable to retrieve weather right now. Please try again later.");
            }

        }

        req.getRequestDispatcher("index.jsp").forward(req, resp);
    }
}
