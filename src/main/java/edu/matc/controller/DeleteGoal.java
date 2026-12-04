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

/**
 * Controller for deleting a goal
 *
 * @author kmiller
 */
@WebServlet("/deleteGoal")
public class DeleteGoal extends HttpServlet {

    private final Logger logger = LogManager.getLogger(this.getClass());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        logger.debug("Received POST request to delete a goal");

        // authentication - retrieve the user from the session
        User user = (User) request.getSession().getAttribute("user");

        if (user == null) {
            logger.warn("Unauthenticated user attempted to delete a goal");
            response.sendRedirect(request.getContextPath() + "/logIn");
            return;
        }

        // retrieving the goal id
        int id;

        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            logger.warn("Invalid goal ID provided");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // retrieve the goal and check ownership
        GenericDao<Goal> goalDao = new GenericDao<>(Goal.class);
        Goal goal = goalDao.getById(id);

        if (goal == null || goal.getUser() == null || goal.getUser().getId() != user.getId()) {
            logger.warn("Goal does not exist or does not belong to the user");
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // delete goal
        goalDao.delete(goal);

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

        logger.debug("User session refreshed after deleting goal");

        // redirect to viewGoals servlet
        response.sendRedirect(request.getContextPath() + "/viewGoals");
    }
}
