package edu.matc.persistence;
import edu.matc.entity.Goal;
import edu.matc.entity.GoalProgress;
import edu.matc.entity.Run;
import edu.matc.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    private User user;
    private Run run1;
    private Run run2;
    private Run run3;
    private Goal goal;

    @BeforeEach
    void setUp() {
        user = new User("Test", "USer", "testUser");

        run1 = new Run();
        run2 = new Run();
        run3 = new Run();
        goal = new Goal();
    }


    /**
     * Tests calculating the total distance of a user's run
     */
    @Test
    void calculateTotalDistance() {


        run1.setDistance(5.0);

        run2.setDistance(3.1);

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

        goal.setGoalType("Weekly Distance");
        goal.setTarget(20.0);
        goal.setStartDate(LocalDate.of(2026, 10, 12));
        goal.setEndDate(LocalDate.of(2026, 10, 18));

        user.addGoal(goal);

        run1.setDistance(5.0);
        run1.setRunDate(LocalDate.of(2026, 10, 13));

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

        run1.setRunDate(LocalDate.of(2026, 12, 1));
        run1.setDistance(3.0);
        run1.setDuration(30);
        run1.setNotes("Morning run");
        run1.setId(1);

        user.addRun(run1);

        Run retrievedRun = user.getRunById(1);

        assertNotNull(retrievedRun);
        assertEquals(run1, retrievedRun);
    }

    /**
     * Verify that null is returned when a run ID does not exist.
     */
    @Test
    void getRunByIdNotFound() {

        run1.setRunDate(LocalDate.of(2026, 12, 1));
        run1.setDistance(3.0);
        run1.setDuration(30);
        run1.setNotes("Morning run");
        run1.setId(1);

        user.addRun(run1);

        Run retrievedRun = user.getRunById(99);

        assertNull(retrievedRun);
    }

    /**
     * Verify that only runs matching the specified date are returned.
     */
    @Test
    void getRunsByDateSuccess() {


        LocalDate searchDate = LocalDate.of(2026, 12, 1);

        run1.setRunDate(searchDate);
        run1.setDistance(3.0);
        run1.setDuration(30);
        run1.setNotes("Morning run");
        run1.setId(1);

        run2.setRunDate(searchDate);
        run2.setDistance(2.0);
        run2.setDuration(20);
        run2.setNotes("Evening run");
        run2.setId(2);

        run3.setRunDate(LocalDate.of(2026, 12, 2));
        run3.setDistance(5.0);
        run3.setDuration(50);
        run3.setNotes("Afternoon run");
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

        run1.setRunDate(LocalDate.of(2026, 12, 1));
        run1.setDistance(3.0);
        run1.setDuration(30);
        run1.setNotes("Morning run");

        user.addRun(run1);

        List<Run> filteredRuns = user.getRunsByDate(LocalDate.of(2026, 12, 5));

        assertTrue(filteredRuns.isEmpty());
    }

    /**
     * Verify that an empty list is returned when the user has no runs.
     */
    @Test
    void getRunsByDateEmptyCollection() {

        List<Run> filteredRuns = user.getRunsByDate(LocalDate.of(2026, 12, 1));

        assertTrue(filteredRuns.isEmpty());
    }



}
