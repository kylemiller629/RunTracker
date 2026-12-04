package edu.matc.controller;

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
 * Controller for viewing a user's goals
 *
 * @author kmiller
 */
@WebServlet("/viewGoals")
public class ViewGoals extends HttpServlet {

    private final Logger logger = LogManager.getLogger(this.getClass());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        logger.debug("Received GET request to view goals");

        // retrieve the user from the session
        User user = (User) request.getSession().getAttribute("user");

        // check whether a user is logged in
        if (user == null) {
            logger.debug("Unauthenticated user redirected to login");
            response.sendRedirect(request.getContextPath() + "/logIn");
            return;
        }

        // make the user object available to the jsp
        request.setAttribute("user", user);

        // forward the request to the goals jsp
        logger.debug("Forwarding request to goals.jsp");
        request.getRequestDispatcher("/goals.jsp").forward(request, response);
    }
}