package com.ortecfinance.tasklist.repositories;

import org.springframework.stereotype.Repository;

import com.ortecfinance.tasklist.domain.Project;
import com.ortecfinance.tasklist.domain.Task;

import java.util.*;

/**
 * Repository for managing projects and tasks.
 */
@Repository
public class TaskRepository {
    private final Map<String, Project> projects = new LinkedHashMap<>();
    private long lastId = 0;

    /**
     * Get all projects.
     * @return A map of project names to Project objects
     */
    public Map<String, Project> getAllProjects() {
        return new LinkedHashMap<>(projects);
    }

    /**
     * Check if a project exists.
     * @param projectName - The name of the project
     * @return true if the project exists, false otherwise
     */
    public boolean projectExists(String projectName) {
        return projects.containsKey(projectName);
    }

    /**
     * Add a new project.
     * @param name The name of the project
     */
    public void addProject(String name) {
        projects.putIfAbsent(name, new Project());
    }

    /**
     * Add a task to a project.
     * @param projectName - The name of the project
     * @param description - The description of the task
     */
    public void addTask(String projectName, String description) {
        Project project = projects.get(projectName);
        if (project != null) {
            Task task = new Task(nextId(), description, false);
            project.addTask(task);
        }
    }

    /**
     * Find a task by its ID.
     * @param taskId - The ID of the task
     * @return The task if found, null otherwise
     */
    public Task findTaskById(long taskId) {
        for (Project project : projects.values()) {
            for (Task task : project.getTasks()) {
                if (task.getId() == taskId) {
                    return task;
                }
            }
        }
        return null;
    }

    /**
     * Generate the next unique task ID.
     * @return the next task ID
     */
    private long nextId() {
        return ++lastId;
    }
}
