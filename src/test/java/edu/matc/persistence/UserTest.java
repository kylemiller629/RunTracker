package edu.matc.persistence;
import edu.matc.entity.Goal;
import edu.matc.entity.GoalProgress;
import edu.matc.entity.Run;
import edu.matc.entity.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {


    /**
     * Tests calculating the total distance of a user's run
     */
    @Test
    void calculateTotalDistance() {
        User user = new User("Test", "User", "testUser");

        Run run1 = new Run();
        run1.setDistance(5.0);

        Run run2 = new Run();
        run2.setDistance(3.1);

        Run run3 = new Run();
        run3.setDistance(6.0);

        user.addRun(run1);
        user.addRun(run2);
        user.addRun(run3);

        double actual = user.calculateTotalDistance();
        assertEquals(14.1, actual, 0.001);
    }

    /**
     * Tests getting progress information for a user's goals.
     */
    @Test
    void getGoalProgressList() {
        User user = new User("Test", "User", "testUser");

        Goal goal = new Goal("Weekly Distance", 20.0, LocalDate.of(2026, 10, 12), LocalDate.of(2026, 10, 18), user);

        user.addGoal(goal);

        Run run1 = new Run();
        run1.setDistance(5.0);
        run1.setRunDate(LocalDate.of(2026, 10, 13));

        Run run2 = new Run();
        run2.setDistance(5.0);
        run2.setRunDate(LocalDate.of(2026, 10, 15));

        user.addRun(run1);
        user.addRun(run2);

        List<GoalProgress> actual = user.getGoalProgressList();

        assertEquals(1, actual.size());
        assertEquals(goal, actual.get(0).getGoal());
        assertEquals(10.0, actual.get(0).getProgress());
        assertEquals(50.0, actual.get(0).getPercentage());
    }

    /**
     * Verify that a run can be retrieved by its ID.
     */
    @Test
    void getRunByIdSuccess() {

        User user = new User();

        Run run = new Run(LocalDate.of(2026, 12, 1), 3.0, 30, "Morning run", user);

        run.setId(1);

        user.addRun(run);

        Run retrievedRun = user.getRunById(1);

        assertNotNull(retrievedRun);
        assertEquals(run, retrievedRun);
    }

    /**
     * Verify that null is returned when a run ID does not exist.
     */
    @Test
    void getRunByIdNotFound() {

        User user = new User();

        Run run = new Run(LocalDate.of(2026, 12, 1), 3.0, 30, "Morning run", user);

        run.setId(1);

        user.addRun(run);

        Run retrievedRun = user.getRunById(99);

        assertNull(retrievedRun);
    }

    /**
     * Verify that only runs matching the specified date are returned.
     */
    @Test
    void getRunsByDateSuccess() {

        User user = new User();

        LocalDate searchDate = LocalDate.of(2026, 12, 1);

        Run run1 = new Run(searchDate, 3.0, 30, "Morning run", user);

        Run run2 = new Run(searchDate, 2.0, 20, "Evening run", user);

        Run run3 = new Run(LocalDate.of(2026, 12, 2), 5.0, 50, "Afternoon run", user);

        run1.setId(1);
        run2.setId(2);
        run3.setId(3);

        user.addRun(run1);
        user.addRun(run2);
        user.addRun(run3);

        List<Run> filteredRuns = user.getRunsByDate(searchDate);

        assertEquals(2, filteredRuns.size());
        assertTrue(filteredRuns.contains(run1));
        assertTrue(filteredRuns.contains(run2));
        assertFalse(filteredRuns.contains(run3));
    }

    /**
     * Verify that an empty list is returned when no runs match the date.
     */
    @Test
    void getRunsByDateNoMatches() {

        User user = new User();

        Run run = new Run(LocalDate.of(2026, 12, 1), 3.0, 30, "Morning run", user);

        user.addRun(run);

        List<Run> filteredRuns = user.getRunsByDate(LocalDate.of(2026, 12, 5));

        assertTrue(filteredRuns.isEmpty());
    }

    /**
     * Verify that an empty list is returned when the user has no runs.
     */
    @Test
    void getRunsByDateEmptyCollection() {

        User user = new User();

        List<Run> filteredRuns = user.getRunsByDate(LocalDate.of(2026, 12, 1));

        assertTrue(filteredRuns.isEmpty());
    }



}
