package edu.matc.controller;

import edu.matc.entity.Run;
import edu.matc.entity.User;
import edu.matc.persistence.GenericDao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Controller for adding a run
 *
 * @author kmiller
 */
@WebServlet("/addRun")
public class AddRun extends HttpServlet {

    private final Logger logger = LogManager.getLogger(this.getClass());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        logger.debug("Received POST request to add a run");

        // retrieve the user from the session
        User user = (User) request.getSession().getAttribute("user");

        // check whether a user is logged in
        if (user == null) {
            logger.warn("Unauthenticated user attempted to add a run");
            response.sendRedirect(request.getContextPath() + "/logIn");
            return;
        }

        // retrieve run information from the form
        String runDate = request.getParameter("runDate");
        String distance = request.getParameter("distance");
        String duration = request.getParameter("duration");
        String notes = request.getParameter("notes");

        Run run;

        try {

            // create a run associated with the logged in user
            run = new Run(
                    LocalDate.parse(runDate),
                    Double.parseDouble(distance),
                    Integer.parseInt(duration),
                    notes,
                    user
            );

            // validate distance and duration
            if (run.getDistance() <= 0 || !Double.isFinite(run.getDistance())
                    || run.getDuration() <= 0) {

                logger.warn("Invalid run distance or duration");

                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Distance and duration must be greater than zero.");
                return;
            }

        } catch (RuntimeException exception) {

            logger.warn("Invalid run information submitted");

            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Please enter a valid date, distance, and duration.");
            return;
        }

        // insert the run into the database
        GenericDao<Run> runDao = new GenericDao<>(Run.class);

        runDao.insert(run);

        // retrieve the updated user from the database
        GenericDao<User> userDao = new GenericDao<>(User.class);
        User updatedUser = userDao.getById(user.getId());

        // invalidate the session if the user no longer exists
        if (updatedUser == null) {
            logger.warn("Unable to retrieve updated user");
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + "/logIn");
            return;
        }

        // refresh the session with the updated user information
        request.getSession().setAttribute("user", updatedUser);

        logger.debug("User session refreshed after adding run");

        // redirect to the view runs page
        response.sendRedirect(request.getContextPath() + "/viewRuns");
    }
}