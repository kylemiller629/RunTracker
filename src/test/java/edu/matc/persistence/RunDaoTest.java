package edu.matc.persistence;

import edu.matc.entity.Run;
import edu.matc.entity.User;
import edu.matc.test.util.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Tests database operations for the Run entity using GenericDao.
 * Verifies CRUD operations, property-based searches, and relationships between runs and users.
 *
 * @author kmiller
 */
class RunDaoTest {

    GenericDao<Run> runDao;
    GenericDao<User> userDao;

    /**
     * Resets the test database and initializes the Run and User DAOs before each test.
     *
     */
    @BeforeEach
    void setUp() {
        Database database = Database.getInstance();
        database.runSQL("cleanDB.sql");

        runDao = new GenericDao<>(Run.class);
        userDao = new GenericDao<>(User.class);
    }

    /**
     * Tests retrieving a run by its ID
     */
    @Test
    void getByIdSuccess() {
        Run run = runDao.getById(1);

        assertNotNull(run);
        assertEquals(1, run.getId());
        assertEquals(5.0, run.getDistance(), 0.01);
    }

    /**
     * Tests retrieving all runs from the database
     */
    @Test
    void getAllSuccess() {
        List<Run> runs = runDao.getAll();

        assertNotNull(runs);
        assertEquals(3, runs.size());
    }

    /**
     * Tests inserting a new run associated with a user
     */
    @Test
    void insertSuccess() {
        User user = userDao.getById(1);
        assertNotNull(user);

        Run run = new Run(LocalDate.of(2026, 10, 15), 5.0, 1800, "Test", user);

        int id = runDao.insert(run);

        Run insertedRun = runDao.getById(id);

        assertNotNull(insertedRun);
        assertEquals(5.0, insertedRun.getDistance(), 0.01);
        assertEquals(1800, insertedRun.getDuration());
        assertEquals("Test", insertedRun.getNotes());
        assertNotNull(insertedRun.getUser());
        assertEquals(user.getId(), insertedRun.getUser().getId());
    }

    /**
     * Tests updating an existing run
     */
    @Test
    void updateSuccess() {
        Run run = runDao.getById(1);

        run.setDistance(7.0);
        run.setNotes("Updated");

        runDao.update(run);

        Run updatedRun = runDao.getById(1);

        assertEquals(7.0, updatedRun.getDistance(), 0.01);
        assertEquals("Updated", updatedRun.getNotes());
    }

    /**
     * Tests deleting a run from the database
     */
    @Test
    void deleteSuccess() {
        Run run = runDao.getById(1);

        assertNotNull(run);

        runDao.delete(run);

        Run deletedRun = runDao.getById(1);
        assertNull(deletedRun);
    }

    /**
     * Tests finding a run by one of its properties
     */
    @Test
    void findByPropertyEqualSuccess() {
        List<Run> runs = runDao.findByPropertyEqual("distance", 5.0);

        assertNotNull(runs);
        assertEquals(1, runs.size());
        assertEquals(5.0, runs.get(0).getDistance(), 0.01);
    }

    /**
     * Tests that deleting a run does not delete its user
     */
    @Test
    void deleteRunDoesNotDeleteUser() {
        Run runToDelete = runDao.getById(1);

        int userId = runToDelete.getUser().getId();

        runDao.delete(runToDelete);

        assertNull(runDao.getById(1));
        assertNotNull(userDao.getById(userId));
    }
}
