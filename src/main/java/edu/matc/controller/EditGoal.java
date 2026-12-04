package edu.matc.controller;

import edu.matc.entity.Goal;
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
 * Controller for editing a goal
 *
 * @author kmiller
 */
@WebServlet("/editGoal")
public class EditGoal extends HttpServlet {

    private final Logger logger = LogManager.getLogger(this.getClass());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        logger.debug("Received GET request to edit a goal");

        // get stored user from session from Auth
        User user = (User) request.getSession().getAttribute("user");

        // check whether a user is logged in
        if (user == null) {
            logger.warn("Unauthenticated user attempted to edit a goal");
            response.sendRedirect(request.getContextPath() + "/logIn");
            return;
        }

        // retrieve the goal ID when user clicks edit
        int id;

        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException ex) {
            logger.warn("Invalid goal ID provided");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // retrieve the goal
        GenericDao<Goal> goalDao = new GenericDao<>(Goal.class);
        Goal goal = goalDao.getById(id);

        // verify ownership
        if (goal == null || goal.getUser() == null || goal.getUser().getId() != user.getId()) {
            logger.warn("Goal does not exist or does not belong to the user");
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // display information and forward to editGoal JSP
        request.setAttribute("goal", goal);

        logger.debug("Forwarding request to editGoal.jsp");
        request.getRequestDispatcher("/editGoal.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        logger.debug("Received POST request to update a goal");

        // get stored user from session from Auth
        User user = (User) request.getSession().getAttribute("user");

        // check whether a user is logged in
        if (user == null) {
            logger.warn("Unauthenticated user attempted to update a goal");
            response.sendRedirect(request.getContextPath() + "/logIn");
            return;
        }

        // retrieve goal ID from submitted form
        int id;

        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException ex) {
            logger.warn("Invalid goal ID provided");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // retrieve the goal
        GenericDao<Goal> goalDao = new GenericDao<>(Goal.class);
        Goal goal = goalDao.getById(id);

        // verify ownership
        if (goal == null || goal.getUser() == null || goal.getUser().getId() != user.getId()) {
            logger.warn("Goal does not exist or does not belong to the user");
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // retrieve the updated information
        String goalType = request.getParameter("goalType");
        String target = request.getParameter("target");
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        try {

            // parse the updated values
            double targetValue = Double.parseDouble(target);
            LocalDate startDateValue = LocalDate.parse(startDate);
            LocalDate endDateValue = LocalDate.parse(endDate);

            // validate the updated info
            if (goalType == null || goalType.trim().isEmpty()) {

                logger.warn("No goal type provided");

                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Please select a goal type.");
                return;
            }

            if (targetValue <= 0 || !Double.isFinite(targetValue)) {

                logger.warn("Invalid goal target");

                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Goal target must be greater than zero.");
                return;
            }

            if (endDateValue.isBefore(startDateValue)) {

                logger.warn("Goal end date is before start date");

                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "End date cannot be before start date.");
                return;
            }

            // update the Goal object
            goal.setGoalType(goalType);
            goal.setTarget(targetValue);
            goal.setStartDate(startDateValue);
            goal.setEndDate(endDateValue);

        } catch (RuntimeException exception) {

            logger.warn("Invalid goal information submitted");

            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Please enter a valid target and dates.");
            return;
        }

        // persist changes
        goalDao.update(goal);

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

        logger.debug("User session refreshed after editing goal");

        // redirect to ViewGoals servlet
        response.sendRedirect(request.getContextPath() + "/viewGoals");
    }
}