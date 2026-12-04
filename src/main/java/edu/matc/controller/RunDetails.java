package edu.matc.controller;

import edu.matc.entity.Run;
import edu.matc.entity.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Controller for viewing details of a run
 *
 * @author kmiller
 */
@WebServlet("/runDetails")
public class RunDetails extends HttpServlet {

    private final Logger logger = LogManager.getLogger(this.getClass());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        logger.debug("Received GET request to view run details");

        // retrieve the user from the session
        User user = (User) request.getSession().getAttribute("user");

        // check whether a user is logged in
        if (user == null) {
            logger.warn("Unauthenticated user attempted to view run details");
            response.sendRedirect(request.getContextPath() + "/logIn");
            return;
        }

        // retrieve the ID of the requested run
        int id;

        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            logger.warn("Invalid run ID provided");
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // retrieve the run from the user's collection of runs
        Run run = user.getRunById(id);

        // verify that the requested run exists in the user's collection
        if (run == null) {
            logger.warn("Run does not exist in the user's collection");
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // make the run available to the jsp
        request.setAttribute("run", run);

        // forward to the run details jsp
        logger.debug("Forwarding request to runDetails.jsp");
        request.getRequestDispatcher("/runDetails.jsp").forward(request, response);
    }
}
