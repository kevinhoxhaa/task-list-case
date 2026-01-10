package com.ortecfinance.tasklist.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ortecfinance.tasklist.TaskService;
import com.ortecfinance.tasklist.Project;
import com.ortecfinance.tasklist.Task;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/projects")
public class ProjectController {

    private final TaskService taskService;

    /**
     * Construct a new TaskController.
     * @param taskService - the task service
     */
    public ProjectController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * Get all projects and underlying tasks.
     * @return list of project names with their tasks
     */
    @GetMapping
    public Map<String, Project> getProjects() {
        return taskService.getAllProjects();
    }

    /**
     * Create a new project.
     * @param projectName - name of the project
     * @return confirmation message
     */
    @PostMapping
    public String createProject(@RequestParam String projectName) {
        taskService.addProject(projectName);
        return "Project created: " + projectName;
    }

    /**
     * Create a new task in a project.
     * @param projectId - ID of the project
     * @param taskDescription - description of the task
     * @return confirmation message
     */
    @PostMapping("/{project_id}/tasks")
    public String createTask(@PathVariable("project_id") String projectId, @RequestParam String taskDescription) {
        taskService.addTask(projectId, taskDescription);
        return "Task created in project " + projectId + ": " + taskDescription;
    }

    /**
     * Update the deadline of a task.
     * @param projectId - ID of the project
     * @param taskId - ID of the task
     * @param deadline - new deadline for the task
     * @return confirmation message
     */
    @PutMapping("/{project_id}/tasks/{task_id}")
    public String updateTaskDeadline(@PathVariable("project_id") String projectId,@PathVariable("task_id") String taskId, @RequestParam String deadline) {
        boolean success = taskService.setTaskDeadline(Long.parseLong(taskId), deadline);
        if (!success) {
            return "Could not find a task with an ID of " + taskId + ".";
        }
        return "Task " + taskId + " in project " + projectId + " updated with deadline: " + deadline;
    }

    /**
     * View tasks grouped by deadline.
     * @return map of deadline strings to maps of project names to lists of tasks
     */
    @GetMapping("/view_by_deadline")
    public Map<String, Map<String, List<Task>>> viewTasksByDeadline() {
        return taskService.groupTasksByDeadline();
    }

    /**
     * View today's tasks.
     * @return map of project names to lists of today's tasks
     */
    @GetMapping("/today")
    public Map<String, List<Task>> viewTodaysTasks() {
        return taskService.getTodaysTasks();
    }
}
