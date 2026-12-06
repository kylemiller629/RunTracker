package edu.matc.persistence;

import edu.matc.entity.Goal;
import edu.matc.entity.Run;
import edu.matc.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
/**
 * Unit tests for the Goal entity.
 * Verifies progress calculations, completion percentages,
 * date boundaries, and edge cases.
 *
 * @author kmiller
 */
public class GoalTest {

    private Goal goal;
    private Run run1;
    private Run run2;
    private List<Run> runs;

    /**
     * Initializes a goal and sample runs before each test.
     */
    @BeforeEach
    void setUp() {

        User user = new User("Kyle", "Miller", "test");

        goal = new Goal("Weekly Distance", 15.0, LocalDate.of(2026, 10, 12), LocalDate.of(2026, 10, 18), user);

        run1 = new Run();
        run1.setRunDate(LocalDate.of(2026, 10, 13));
        run1.setDistance(5.0);

        run2 = new Run();
        run2.setRunDate(LocalDate.of(2026, 10, 14));
        run2.setDistance(3.0);

        runs = new ArrayList<>();
        runs.add(run1);
        runs.add(run2);
    }


    /**
     * Tests calculating the total distance toward a goal
     */
    @Test
    void calculateProgress() {

        double actual = goal.calculateProgress(runs);

        assertEquals(8.0, actual, 0.001);
    }

    /**
     * Tests calculating the percentage complete toward a goal
     */
    @Test
    void calculatePercentage() {

        goal.setTarget(20.0);
        run2.setDistance(5.0);

        double progress = goal.calculateProgress(runs);
        double actual = goal.calculatePercentage(progress);

        assertEquals(50.0, actual, 0.001);
    }

    /**
     * Tests calculating progress when the user has no runs
     */
    @Test
    void calculateProgressNoRuns() {

        runs.clear();

        double actual = goal.calculateProgress(runs);

        assertEquals(0.0, actual, 0.001);
    }

    /**
     * Tests excluding a run before the goal's start date
     */
    @Test
    void calculateProgressBeforeStartDate() {

        run1.setRunDate(goal.getStartDate().minusDays(1));

        double actual = goal.calculateProgress(runs);

        assertEquals(3.0, actual, 0.001);
    }

    /**
     * Tests excluding a run after the goal's end date
     */
    @Test
    void calculateProgressAfterEndDate() {

        run1.setRunDate(goal.getEndDate().plusDays(1));

        double actual = goal.calculateProgress(runs);

        assertEquals(3.0, actual, 0.001);
    }

    /**
     * Tests including a run on the goal's start date
     */
    @Test
    void calculateProgressOnStartDate() {

        run1.setRunDate(goal.getStartDate());

        double actual = goal.calculateProgress(runs);

        assertEquals(8.0, actual, 0.001);
    }

    /**
     * Tests including a run on the goal's end date
     */
    @Test
    void calculateProgressOnEndDate() {

        run1.setRunDate(goal.getEndDate());

        double actual = goal.calculateProgress(runs);

        assertEquals(8.0, actual, 0.001);
    }

    /**
     * Tests calculating the percentage when a goal is completed
     */
    @Test
    void calculatePercentageCompleted() {

        double actual = goal.calculatePercentage(15.0);

        assertEquals(100.0, actual, 0.001);
    }

    /**
     * Tests calculating the percentage when a goal is exceeded
     */
    @Test
    void calculatePercentageExceeded() {

        double actual = goal.calculatePercentage(18.0);

        assertEquals(120.0, actual, 0.001);
    }

    /**
     * Tests rounding the percentage to one decimal place
     */
    @Test
    void calculatePercentageRounding() {

        double actual = goal.calculatePercentage(8.0);

        assertEquals(53.3, actual, 0.001);
    }

    /**
     * Tests calculating the percentage with a target of zero
     */
    @Test
    void calculatePercentageZeroTarget() {

        goal.setTarget(0.0);

        double actual = goal.calculatePercentage(8.0);

        assertEquals(0.0, actual, 0.001);
    }

    /**
     * Tests calculating the percentage with a negative target
     */
    @Test
    void calculatePercentageNegativeTarget() {

        goal.setTarget(-5.0);

        double actual = goal.calculatePercentage(8.0);

        assertEquals(0.0, actual, 0.001);
    }
}
