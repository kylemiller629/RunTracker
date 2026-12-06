package edu.matc.persistence;

import edu.matc.entity.Goal;
import edu.matc.entity.Run;
import edu.matc.entity.User;
import edu.matc.test.util.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Tests database operations for the User entity using GenericDao.
 * Verifies CRUD operations, username searches, entity relationships, and cascading insert and delete operations for runs and goals.
 *
 * @author kmiller
 */
class UserDaoTest {

    GenericDao<User> userDao;
    GenericDao<Run> runDao;
    GenericDao<Goal> goalDao;

    /**
     * Resets the test database and initializes the User, Run,
     * and Goal DAOs before each test.
     */
    @BeforeEach
    void setUp() {
        Database database = Database.getInstance();
        database.runSQL("cleanDB.sql");

        userDao = new GenericDao<>(User.class);
        runDao = new GenericDao<>(Run.class);
        goalDao = new GenericDao<>(Goal.class);
    }

    /**
     * Tests retrieving a user by ID
     */
    @Test
    void getUserByIdSuccess() {
        User user = userDao.getById(1);

        assertNotNull(user);
        assertEquals(1, user.getId());
    }

    /**
     * Tests retrieving all users from the database
     */
    @Test
    void getAllUsersSuccess() {
        List<User> users = userDao.getAll();

        assertNotNull(users);
        assertEquals(2, users.size());
    }

    /**
     * Tests inserting a new user
     */
    @Test
    void insertUserSuccess() {
        User newUser = new User("Kyle", "Miller", "test");

        int id = userDao.insert(newUser);

        User retrievedUser = userDao.getById(id);

        assertNotNull(retrievedUser);
        assertEquals("Kyle", retrievedUser.getFirstName());
        assertEquals("Miller", retrievedUser.getLastName());
        assertEquals("test", retrievedUser.getUserName());
    }

    /**
     * Tests updating an existing user
     */
    @Test
    void updateUserSuccess() {
        User user = userDao.getById(1);

        user.setUserName("new name");

        userDao.update(user);

        User updatedUser = userDao.getById(1);

        assertEquals("new name", updatedUser.getUserName());
    }

    /**
     * Tests deleting a user from the database
     */
    @Test
    void deleteUserSuccess() {
        User userToDelete = userDao.getById(2);

        assertNotNull(userToDelete);

        userDao.delete(userToDelete);

        User deletedUser = userDao.getById(2);

        assertNull(deletedUser);
    }

    /**
     * Tests finding a user by username
     */
    @Test
    void findUserByUserNameSuccess() {
        User user = userDao.getById(1);

        List<User> users = userDao.findByPropertyEqual(
                "userName", user.getUserName());

        assertEquals(1, users.size());
        assertEquals(user.getId(), users.get(0).getId());
    }

    /**
     * Tests retrieving the runs associated with a user
     */
    @Test
    void getUserRunsSuccess() {
        User user = userDao.getById(1);

        assertNotNull(user);
        assertEquals(2, user.getRuns().size());
    }

    /**
     * Tests retrieving the goals associated with a user
     */
    @Test
    void getUserGoalsSuccess() {
        User user = userDao.getById(1);

        assertNotNull(user);
        assertEquals(2, user.getGoals().size());
    }

    /**
     * Tests inserting a user with associated runs
     */
    @Test
    void insertUserWithRunsSuccess() {
        User newUser = new User("Kyle", "Miller", "test");

        Run run1 = new Run(LocalDate.of(2026, 9, 28),
                3.1, 1440, "Easy Run", newUser);

        Run run2 = new Run(LocalDate.of(2026, 9, 29),
                5.0, 2250, "Morning Run", newUser);

        newUser.addRun(run1);
        newUser.addRun(run2);

        int id = userDao.insert(newUser);

        User retrievedUser = userDao.getById(id);

        assertNotNull(retrievedUser);
        assertEquals(2, retrievedUser.getRuns().size());
    }

    /**
     * Tests inserting a user with associated goals
     */
    @Test
    void insertedUserWithGoalsSuccess() {
        User newUser = new User("Kyle", "Miller", "test");

        Goal goal1 = new Goal("Weekly Distance", 30.0, LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 11), newUser);

        Goal goal2 = new Goal("Monthly Distance", 120.0, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31), newUser);

        newUser.addGoal(goal1);
        newUser.addGoal(goal2);

        int id = userDao.insert(newUser);

        User retrievedUser = userDao.getById(id);

        assertNotNull(retrievedUser);
        assertEquals(2, retrievedUser.getGoals().size());
    }

    /**
     * Tests deleting a user and their associated runs
     */
    @Test
    void deleteUserWithRunsSuccess() {
        User userToDelete = userDao.getById(1);

        List<Run> runs = userToDelete.getRuns();

        int runId1 = runs.get(0).getId();
        int runId2 = runs.get(1).getId();

        userDao.delete(userToDelete);

        assertNull(userDao.getById(1));
        assertNull(runDao.getById(runId1));
        assertNull(runDao.getById(runId2));
    }

    /**
     * Tests deleting a user and their associated goals
     */
    @Test
    void deleteUserWithGoalsSuccess() {
        User userToDelete = userDao.getById(1);

        List<Goal> goals = userToDelete.getGoals();

        int goalId1 = goals.get(0).getId();
        int goalId2 = goals.get(1).getId();

        userDao.delete(userToDelete);

        assertNull(userDao.getById(1));
        assertNull(goalDao.getById(goalId1));
        assertNull(goalDao.getById(goalId2));
    }
}
