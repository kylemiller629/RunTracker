package edu.matc.rest;
import edu.matc.entity.Run;
import edu.matc.persistence.GenericDao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Response;
import java.util.List;
/**
 * REST resource that provides access to run data.
 *
 * @author kmiller
 */
@Path("/runs")
public class RunResource {

    private final Logger logger = LogManager.getLogger(this.getClass());


    @GET
    @Produces("application/json")
    public Response getRuns() {

        logger.debug("Received request to retrieve runs");
        try {
            GenericDao<Run> dao = new GenericDao<>(Run.class);

            List<Run> runs = dao.getAll();

            logger.debug("Retrieved runs from database");

            return Response.status(Response.Status.OK).entity(runs).build();
        } catch (RuntimeException e) {
            logger.error("Unable to retrieve runs", e);
            throw e;
        }
    }
}
