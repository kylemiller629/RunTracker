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

/**
 * Controller for deleting a run.
 *
 * @author kmiller
 */
@WebServlet("/deleteRun")
public class DeleteRun extends HttpServlet {

    private final Logger logger = LogManager.getLogger(this.getClass());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        logger.debug("Received POST request to delete a run");

        // retrieve the user from the session
        User user = (User) request.getSession().getAttribute("user");

        // check whether a user is logged in
        if (user == null) {
            logger.warn("Unauthenticated user attempted to delete a run");
            response.sendRedirect(request.getContextPath() + "/logIn");
            return;
        }

        // retrieve the ID of the run being deleted
        int id;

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

        // delete the run from the database
        runDao.delete(run);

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

        logger.debug("User session refreshed after deleting run");

        // redirect to ViewRuns servlet
        response.sendRedirect(request.getContextPath() + "/viewRuns");
    }
}
