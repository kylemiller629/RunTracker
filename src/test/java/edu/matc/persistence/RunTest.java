
package edu.matc.persistence;

import edu.matc.entity.Run;
import edu.matc.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RunTest {

    private Run run;

    @BeforeEach
    void setUp() {

        User user = new User("Kyle", "M", "test");

        run = new Run(
                LocalDate.of(2026, 11, 15),
                3.0,
                30,
                "Morning run",
                user
        );
    }


    /**
     * Tests calculating the average pace per mile
     */
    @Test
    void calculatePace() {
        User user = new User("Kyle", "M", "test");

        Run run = new Run(
                LocalDate.of(2026, 11, 15),
                3.0,
                30,
                "Morning run",
                user
        );

        String actual = run.getPace();

        assertEquals("10:00", actual);
    }

    /**
     * Tests calculating pace with an invalid distance
     */
    @Test
    void calculatePaceWithZeroDistance() {

        User user = new User("Kyle", "M", "test");
        Run run = new Run(
                LocalDate.of(2026, 11, 15),
                0.0,
                30,
                "Morning run",
                user
        );

        String actual = run.getPace();

        assertEquals("N/A", actual);
    }

    /**
     * Tests calculating pace with a negative distance
     */
    @Test
    void calculatePaceWithNegativeDistance() {

        run.setDistance(-3.0);

        String actual = run.getPace();

        assertEquals("N/A", actual);
    }

    /**
     * Tests calculating pace with a duration of zero
     */
    @Test
    void calculatePaceWithZeroDuration() {

        run.setDuration(0);

        String actual = run.getPace();

        assertEquals("N/A", actual);
    }

    /**
     * Tests calculating pace with a negative duration
     */
    @Test
    void calculatePaceWithNegativeDuration() {

        run.setDuration(-30);

        String actual = run.getPace();

        assertEquals("N/A", actual);
    }

    /**
     * Tests calculating pace with a fractional distance
     */
    @Test
    void calculatePaceWithFractionalDistance() {

        run.setDistance(2.5);
        run.setDuration(24);

        String actual = run.getPace();

        assertEquals("09:36", actual);
    }

    /**
     * Tests rounding pace to the nearest second
     */
    @Test
    void calculatePaceWithRounding() {

        run.setDistance(7.0);
        run.setDuration(60);

        String actual = run.getPace();

        assertEquals("08:34", actual);
    }

    /**
     * Tests formatting pace with single digit minutes
     * and seconds
     */
    @Test
    void calculatePaceWithLeadingZeros() {

        run.setDistance(12.0);
        run.setDuration(97);

        String actual = run.getPace();

        assertEquals("08:05", actual);
    }

    /**
     * Tests calculating pace for a distance of one mile
     */
    @Test
    void calculatePaceWithOneMile() {

        run.setDistance(1.0);
        run.setDuration(8);

        String actual = run.getPace();

        assertEquals("08:00", actual);
    }
}
