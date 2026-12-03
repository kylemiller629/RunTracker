package edu.matc.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a run logged by a user
 * @author kmiller
 */
@Entity
@Table(name = "run")
public class Run {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "run_date")
    private LocalDate runDate;

    @Column(name = "distance")
    private double distance;

    @Column(name = "duration")
    private int duration;

    @Column(name = "notes")
    private String notes;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * No argument constructor
     */
    public Run() {

    }

    /**
     * Creates a new run
     * @param runDate date of run
     * @param distance distance of run
     * @param duration duration of run
     * @param notes notes about the run
     * @param user user associated with the entity
     */
    public Run(LocalDate runDate, double distance, int duration, String notes, User user) {
        this.runDate = runDate;
        this.distance = distance;
        this.duration = duration;
        this.notes = notes;
        this.user = user;
    }

    /**
     * Getter for run duration
     * @return run duration
     */
    public int getDuration() {

        return duration;

    }

    /**
     * Setter for run duration
     * @param duration duration of run
     */
    public void setDuration(int duration) {

        this.duration = duration;

    }

    /**
     * Getter for notes
     * @return run notes
     */
    public String getNotes() {

        return notes;

    }

    /**
     * Setter for run notes
     * @param notes run notes
     */
    public void setNotes(String notes) {

        this.notes = notes;

    }

    /**
     * Getter for ID
     * @return id
     */
    public int getId() {

        return id;
    }

    /**
     * Setter for ID
     * @param id id
     */
    public void setId(int id) {

        this.id = id;
    }

    /**
     * Getter for date of run
     * @return date of run
     */
    public LocalDate getRunDate() {

        return runDate;
    }

    /**
     * Setter for run date
     * @param runDate date of run
     */
    public void setRunDate(LocalDate runDate) {

        this.runDate = runDate;
    }

    /**
     *Getter for distance
     * @return run distance
     */
    public double getDistance() {

        return distance;
    }

    /**
     * Setter for distance
     * @param distance run distance
     */
    public void setDistance(double distance) {

        this.distance = distance;
    }

    /**
     * Getter for user
     *
     * @return user
     */
    public User getUser() {

        return user;
    }

    /**
     * Setter for user
     * @param user user
     */
    public void setUser(User user) {

        this.user = user;

    }

    /**
     * toString method
     * @return a string
     */
    @Override
    public String toString() {
        return "Run{" +
                "id=" + id +
                ", runDate=" + runDate +
                ", distance=" + distance +
                ", duration=" + duration +
                ", notes='" + notes + '\'' +
                '}';
    }

    /**
     * Calculates the average pace per mile
     *
     * @return pace in minutes and seconds per mile
     */
    public String getPace() {

        if (distance <= 0 || duration <= 0) {
            return "N/A";
        }

        int secondsPerMile = (int) Math.round((duration * 60.0) / distance);

        int minutes = secondsPerMile / 60;
        int seconds = secondsPerMile % 60;

        return String.format("%02d:%02d", minutes, seconds);

    }

    /**
     * Compares this run to another object for equality.
     *
     * @param o object to compare
     * @return true if the objects are equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Run run = (Run) o;

        return id == run.id
                && Double.compare(run.distance, distance) == 0
                && duration == run.duration
                && Objects.equals(runDate, run.runDate)
                && Objects.equals(notes, run.notes);
    }

    /**
     * Generates a hash code for the run.
     *
     * @return hash code for the run
     */
    @Override
    public int hashCode() {

        return Objects.hash(id, runDate, distance, duration, notes);
    }
}
