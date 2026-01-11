package com.ortecfinance.tasklist.domain;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a project containing a list of tasks.
 */
public class Project {
    private final List<Task> tasks;

    /**
     * Construct a new Project.
     */
    public Project() {
        this.tasks = new ArrayList<>();
    } 

    /**
     * Get the list of tasks in the project.
     * @return the list of tasks
     */
    public List<Task> getTasks() {
        return tasks;
    }

    /**
     * Add a task to the project.
     * @param task - the task to add
     */
    public void addTask(Task task) {
        tasks.add(task);
    }
}
