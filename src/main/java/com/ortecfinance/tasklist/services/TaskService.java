package com.ortecfinance.tasklist.services;

import org.springframework.stereotype.Service;

import com.ortecfinance.tasklist.domain.Project;
import com.ortecfinance.tasklist.domain.Task;
import com.ortecfinance.tasklist.repositories.TaskRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Core business logic service for managing tasks and projects.
 */
@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final DateTimeFormatter dateFormatter;

    /**
     * Construct a new TaskService with a default TaskRepository.
     * @param taskRepository - the repository to use for data storage
     */
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
        this.dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    }

    /**
     * Get all projects with their tasks.
     * @return a map of project names to Project objects
     */
    public Map<String, Project> getAllProjects() {
        return taskRepository.getAllProjects();
    }

    /**
     * Get tasks that are due today across all projects.
     * @return a map of project names to lists of today's tasks
     */
    public Map<String, List<Task>> getTodaysTasks() {
        LocalDate today = LocalDate.now();
        Map<String, List<Task>> todaysTasks = new LinkedHashMap<>();
        
        Map<String, Project> allProjects = taskRepository.getAllProjects();
        for (Map.Entry<String, Project> entry : allProjects.entrySet()) {
            List<Task> tasksForToday = entry.getValue().getTasks().stream()
                    .filter(task -> today.equals(task.getDeadline()))
                    .toList();
            
            if (!tasksForToday.isEmpty()) {
                todaysTasks.put(entry.getKey(), tasksForToday);
            }
        }
        
        return todaysTasks;
    }

    /**
     * Group all tasks by their deadline in chronological order.
     * Includes tasks with no deadline under the key "No Deadline".
     * @return a map of deadline strings to maps of project names to lists of tasks
     */
    public Map<String, Map<String, List<Task>>> groupTasksByDeadline() {
        Map<LocalDate, Map<String, List<Task>>> deadlineMap = new LinkedHashMap<>();
        Map<String, List<Task>> noDeadlineMap = new LinkedHashMap<>();
        Map<String, Project> allProjects = taskRepository.getAllProjects();
        
        // Group tasks by deadline
        for (Map.Entry<String, Project> entry : allProjects.entrySet()) {
            String projectName = entry.getKey();
            for (Task task : entry.getValue().getTasks()) {
                LocalDate deadline = task.getDeadline();
                if (deadline != null) {
                    deadlineMap.putIfAbsent(deadline, new LinkedHashMap<>());
                    deadlineMap.get(deadline).putIfAbsent(projectName, new ArrayList<>());
                    deadlineMap.get(deadline).get(projectName).add(task);
                } else {
                    noDeadlineMap.putIfAbsent(projectName, new ArrayList<>());
                    noDeadlineMap.get(projectName).add(task);
                }
            }
        }
        
        // Sort the map by deadline and convert to String keys
        Map<String, Map<String, List<Task>>> sortedMap = new LinkedHashMap<>();
        List<LocalDate> sortedDeadlines = deadlineMap.keySet().stream()
                .sorted()
                .toList();
        
        for (LocalDate deadline : sortedDeadlines) {
            sortedMap.put(deadline.format(dateFormatter), deadlineMap.get(deadline));
        }
        
        // Add tasks with no deadline at the end
        if (!noDeadlineMap.isEmpty()) {
            sortedMap.put("No Deadline", noDeadlineMap);
        }
        
        return sortedMap;
    }

    /**
     * Add a new project.
     * @param projectName - name of the project
     */
    public void addProject(String projectName) {
        taskRepository.addProject(projectName);
    }

    /**
     * Add a task to a project.
     * @param projectName - name of the project
     * @param description - description of the task
     */
    public void addTask(String projectName, String description) {
        taskRepository.addTask(projectName, description);
    }

    /**
     * Set the deadline for a task.
     * @param taskId - ID of the task
     * @param deadline - the deadline to set
     * @return true if successful, false if task not found
     */
    public boolean setTaskDeadline(long taskId, LocalDate deadline) {
        Task task = taskRepository.findTaskById(taskId);
        if (task != null) {
            task.setDeadline(deadline);
            return true;
        }
        return false;
    }

    /**
     * Set the deadline for a task using a string in DD-MM-YYYY format.
     * @param taskId - ID of the task
     * @param deadlineString - deadline date string
     * @return true if successful, false if task not found
     * @throws IllegalArgumentException if the date format is invalid
     */
    public boolean setTaskDeadline(long taskId, String deadlineString) {
        LocalDate deadline = parseDeadline(deadlineString);
        return setTaskDeadline(taskId, deadline);
    }

    /**
     * Mark a task as done.
     * @param taskId - ID of the task
     * @return true if successful, false if task not found
     */
    public boolean checkTask(long taskId) {
        return setTaskDoneStatus(taskId, true);
    }

    /**
     * Mark a task as not done.
     * @param taskId - ID of the task
     * @return true if successful, false if task not found
     */
    public boolean uncheckTask(long taskId) {
        return setTaskDoneStatus(taskId, false);
    }

    /**
     * Find a task by ID.
     * @param taskId - ID of the task
     * @return the Task if found, null otherwise
     */
    public Task findTaskById(long taskId) {
        return taskRepository.findTaskById(taskId);
    }

    /**
     * Check if a project exists.
     * @param projectName - name of the project
     * @return true if the project exists, false otherwise
     */
    public boolean projectExists(String projectName) {
        return taskRepository.projectExists(projectName);
    }

    /**
     * Parse a date string in DD-MM-YYYY format.
     * @param deadlineString - the date string to parse
     * @return the parsed LocalDate
     * @throws IllegalArgumentException if the format is invalid
     */
    public LocalDate parseDeadline(String deadlineString) {
        try {
            return LocalDate.parse(deadlineString, dateFormatter);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format for the deadline. Make sure to use the 'DD-MM-YYYY' format");
        }
    }

    /**
     * Format a date for display.
     * @param date - the date to format
     * @return formatted date string
     */
    public String formatDate(LocalDate date) {
        return date != null ? date.format(dateFormatter) : null;
    }

    /**
     * Get the date formatter used by this service.
     * @return the DateTimeFormatter
     */
    public DateTimeFormatter getDateFormatter() {
        return dateFormatter;
    }

    /**
     * Set the done status of a task.
     * @param taskId - ID of the task
     * @param done - true to mark as done, false to mark as not done
     * @return true if successful, false if task not found
     */
    private boolean setTaskDoneStatus(long taskId, boolean done) {
        Task task = taskRepository.findTaskById(taskId);
        if (task != null) {
            task.setDone(done);
            return true;
        }
        return false;
    }
}
