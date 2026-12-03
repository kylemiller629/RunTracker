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
 * Handles requests to the home page.
 * Redirects authenticated users to the dashboard and
 * forwards unauthenticated users to the index page.
 *
 * @author kmiller
 */
@WebServlet("/home")
public class Home extends HttpServlet {

    private final Logger logger = LogManager.getLogger(this.getClass());

    /**
     * Handles GET requests to the home page.
     *
     * @param req the HTTP request
     * @param resp the HTTP response
     * @throws ServletException if a servlet error occurs
     * @throws IOException if an input or output error occurs
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        logger.debug("Received GET request for home page");

        User user = (User) req.getSession().getAttribute("user");

        if (user != null) {
            logger.debug("Authenticated user redirected to dashboard");
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        logger.debug("Unauthenticated user forwarded to index page");

        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }
}