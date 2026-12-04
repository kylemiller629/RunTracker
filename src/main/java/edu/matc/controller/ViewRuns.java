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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for displaying runs
 *
 * @author kmiller
 */
@WebServlet("/viewRuns")
public class ViewRuns extends HttpServlet {

    private final Logger logger = LogManager.getLogger(this.getClass());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        logger.debug("Received GET request to view runs");

        // retrieve the user from the session
        User user = (User) request.getSession().getAttribute("user");

        // check whether a user is logged in
        if (user == null) {
            logger.debug("Unauthenticated user redirected to login");
            response.sendRedirect(request.getContextPath() + "/logIn");
            return;
        }

        // retrieve the search date from the form
        String searchDate = request.getParameter("searchDate");

        // create a list to store the filtered runs
        List<Run> filteredRuns = new ArrayList<>();

        // check whether a search date was provided
        if (searchDate != null && !searchDate.isEmpty()) {

            logger.debug("Filtering runs by search date");

            try {

                // convert the search date to a LocalDate
                LocalDate date = LocalDate.parse(searchDate);

                // loop through the user's runs
                for (Run run : user.getRuns()) {

                    // add runs that match the search date
                    if (run.getRunDate().equals(date)) {
                        filteredRuns.add(run);
                    }
                }

            } catch (DateTimeParseException exception) {

                logger.warn("Invalid search date submitted");

                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Please enter a valid search date.");
                return;
            }

        } else {

            // display all runs if no search date was provided
            filteredRuns.addAll(user.getRuns());
        }

        // make the user and filtered runs available to the jsp
        request.setAttribute("user", user);
        request.setAttribute("filteredRuns", filteredRuns);
        request.setAttribute("searchDate", searchDate);

        // forward the request to the runs jsp
        logger.debug("Forwarding request to runs.jsp");
        request.getRequestDispatcher("/runs.jsp").forward(request, response);
    }
}