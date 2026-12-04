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
 * Controller for editing a run
 *
 * @author kmiller
 */
@WebServlet("/editRun")
public class EditRun extends HttpServlet {

    private final Logger logger = LogManager.getLogger(this.getClass());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        logger.debug("Received GET request to edit a run");

        // retrieve the user from the session
        User user = (User) request.getSession().getAttribute("user");

        // check whether a user is logged in
        if (user == null) {
            logger.warn("Unauthenticated user attempted to edit a run");
            response.sendRedirect(request.getContextPath() + "/logIn");
            return;
        }

        int id;

        // retrieve the id of the run being edited
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            logger.warn("Invalid run ID provided");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // retrieve the run from the database
        GenericDao<Run> runDao = new GenericDao<>(Run.class);
        Run run = runDao.getById(id);

        // verify that the run exists and belongs to the logged in user
        if (run == null || run.getUser() == null || run.getUser().getId() != user.getId()) {
            logger.warn("Run does not exist or does not belong to the user");
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // make the run available to the jsp
        request.setAttribute("run", run);

        // forward the request to the edit run jsp
        logger.debug("Forwarding request to editRun.jsp");
        request.getRequestDispatcher("/editRun.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        logger.debug("Received POST request to update a run");

        // retrieve the user from the session
        User user = (User) request.getSession().getAttribute("user");

        // check whether a user is logged in
        if (user == null) {
            logger.warn("Unauthenticated user attempted to update a run");
            response.sendRedirect(request.getContextPath() + "/logIn");
            return;
        }

        int id;

        // retrieve the id of the run being updated
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            logger.warn("Invalid run ID provided");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // retrieve the submitted information
        String runDate = request.getParameter("runDate");
        String distance = request.getParameter("distance");
        String duration = request.getParameter("duration");
        String notes = request.getParameter("notes");

        // retrieve the run from the database
        GenericDao<Run> runDao = new GenericDao<>(Run.class);
        Run run = runDao.getById(id);

        // verify that the run exists and belongs to the logged in user
        if (run == null || run.getUser() == null || run.getUser().getId() != user.getId()) {
            logger.warn("Run does not exist or does not belong to the user");
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {

            // assign the updated values to the existing run
            run.setRunDate(LocalDate.parse(runDate));
            run.setDistance(Double.parseDouble(distance));
            run.setDuration(Integer.parseInt(duration));
            run.setNotes(notes);

            // validate distance and duration
            if (run.getDistance() <= 0 || !Double.isFinite(run.getDistance()) || run.getDuration() <= 0) {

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

        // update the run in the database
        runDao.update(run);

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

        logger.debug("User session refreshed after editing run");

        // redirect to viewRuns servlet
        response.sendRedirect(request.getContextPath() + "/viewRuns");
    }
}