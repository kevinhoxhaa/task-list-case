package com.ortecfinance.tasklist.domain;

import java.time.LocalDate;

/**
 * Represents a task with an ID, description, completion status, and optional deadline.
 */
public final class Task {
    private final long id;
    private final String description;
    private boolean done;
    private LocalDate deadline;


    /**
     * Construct a new Task.
     * @param id - ID of the task
     * @param description - Description of the task
     * @param done - Whether the task is done
     */
    public Task(long id, String description, boolean done) {
        this.id = id;
        this.description = description;
        this.done = done;
        this.deadline = null;
    }

    /**
     * Get the task ID.
     * @return the task ID
     */
    public long getId() {
        return id;
    }

    /**
     * Get the task description.
     * @return the task description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Check if the task is done.
     * @return true if the task is done, false otherwise
     */
    public boolean isDone() {
        return done;
    }

    /**
     * Set the task's done status.
     * @param done - true to mark the task as done, false otherwise
     */
    public void setDone(boolean done) {
        this.done = done;
    }

    /**
     * Get the task deadline.
     * @return the task deadline, or null if not set
     */
    public LocalDate getDeadline() {
        return deadline;
    }

    /**
     * Set the task deadline.
     * @param deadline - the deadline to set
     */
    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }
}
