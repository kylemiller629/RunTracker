package edu.matc.persistence;

import edu.matc.entity.Goal;
import edu.matc.entity.User;
import edu.matc.test.util.Database;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Tests database operations for the Goal entity using GenericDao.
 * Verifies CRUD operations and relationships between goals and users.
 *
 * @author kmiller
 */
class GoalDaoTest {

    GenericDao<Goal> goalDao;
    GenericDao<User> userDao;

    /**
     * Resets the test database and initializes the Goal and User
     * DAOs before each test.
     */
    @BeforeEach
    void setUp() {
        Database database = Database.getInstance();
        database.runSQL("cleanDB.sql");

        goalDao = new GenericDao<>(Goal.class);
        userDao = new GenericDao<>(User.class);
    }

    /**
     * Tests retrieving a goal by ID
     */
    @Test
    void getGoalByIdSuccess() {
        Goal goal = goalDao.getById(1);

        assertNotNull(goal);
        assertEquals("Weekly Distance", goal.getGoalType());
        assertEquals(25, goal.getTarget(), 0.01);
        assertEquals(LocalDate.of(2026, 9, 21), goal.getStartDate());
        assertEquals(LocalDate.of(2026, 9, 27), goal.getEndDate());
    }

    /**
     * Tests retrieving all goals from the database
     */
    @Test
    void getAllGoalsSuccess() {
        List<Goal> goals = goalDao.getAll();

        assertNotNull(goals);
        assertEquals(3, goals.size());
    }

    /**
     * Tests inserting and retrieving a goal associated with a user
     */
    @Test
    void insertGoalsSuccess() {
        User user = userDao.getById(1);
        assertNotNull(user);

        Goal goal = new Goal("Weekly Distance", 20.0,
                LocalDate.of(2026, 10, 12),
                LocalDate.of(2026, 10, 18), user);

        int id = goalDao.insert(goal);

        Goal insertedGoal = goalDao.getById(id);

        assertNotNull(insertedGoal);
        assertEquals("Weekly Distance", insertedGoal.getGoalType());
        assertNotNull(insertedGoal.getUser());
        assertEquals(user.getId(), insertedGoal.getUser().getId());
    }

    /**
     * Tests updating an existing goal
     */
    @Test
    void updateGoalSuccess() {
        Goal goal = goalDao.getById(1);

        goal.setTarget(30.0);
        goalDao.update(goal);

        Goal updatedGoal = goalDao.getById(1);

        assertNotNull(updatedGoal);
        assertEquals(30.0, updatedGoal.getTarget(), 0.01);
    }

    /**
     * Tests deleting a goal
     */
    @Test
    void deleteGoalSuccess() {
        Goal goalToDelete = goalDao.getById(1);

        assertNotNull(goalToDelete);

        goalDao.delete(goalToDelete);

        Goal deletedGoal = goalDao.getById(1);
        assertNull(deletedGoal);
    }

    /**
     * Tests that deleting a goal does not delete its user
     */
    @Test
    void deleteGoalDoesNotDeleteUser() {
        Goal goalToDelete = goalDao.getById(1);

        int userId = goalToDelete.getUser().getId();

        goalDao.delete(goalToDelete);

        assertNull(goalDao.getById(1));
        assertNotNull(userDao.getById(userId));
    }
}
