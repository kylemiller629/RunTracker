package edu.matc.controller;

import edu.matc.entity.User;
import edu.matc.persistence.GenericDao;
import edu.matc.entity.Goal;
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
 * Controller for adding a goal
 *
 * @author kmiller
 */
@WebServlet("/addGoal")
public class AddGoal extends HttpServlet {

    private final Logger logger = LogManager.getLogger(this.getClass());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        logger.debug("Received POST request to add a goal");

        // retrieve the user from the session
        User user = (User) request.getSession().getAttribute("user");

        // check whether a user is logged in
        if (user == null) {
            logger.warn("Unauthenticated user attempted to add a goal");
            response.sendRedirect(request.getContextPath() + "/logIn");
            return;
        }

        // retrieving the submitted info
        String goalType = request.getParameter("goalType");
        String target = request.getParameter("target");
        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        // declare goal object
        Goal goal;

        try {

            // create goal object and establish relationship with user
            goal = new Goal(
                    goalType,
                    Double.parseDouble(target),
                    LocalDate.parse(startDate),
                    LocalDate.parse(endDate),
                    user
            );

            // validation
            if (goalType == null || goalType.trim().isEmpty()) {
                logger.warn("No goal type provided");

                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Please select a goal type.");
                return;
            }

            if (goal.getTarget() <= 0 || !Double.isFinite(goal.getTarget())) {
                logger.warn("Invalid goal target");

                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Goal target must be greater than zero.");
                return;
            }

            if (goal.getEndDate().isBefore(goal.getStartDate())) {
                logger.warn("Goal end date is before start date");

                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "End date cannot be before start date.");
                return;
            }

        } catch (RuntimeException exception) {

            logger.warn("Invalid goal information submitted");

            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Please enter a valid target and dates.");
            return;
        }

        // inserting the goal
        GenericDao<Goal> goalDao = new GenericDao<>(Goal.class);
        goalDao.insert(goal);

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

        logger.debug("User session refreshed after adding goal");

        // redirect to viewGoals servlet
        response.sendRedirect(request.getContextPath() + "/viewGoals");
    }
}