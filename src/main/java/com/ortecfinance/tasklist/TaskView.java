package com.ortecfinance.tasklist;

import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Handles formatting and display of task information.
 */
public class TaskView {
    private final PrintWriter out;
    private final DateTimeFormatter dateFormatter;

    /**
     * Construct a new TaskView.
     * @param out - output writer
     * @param dateFormatter - date formatter for deadlines
     */
    public TaskView(PrintWriter out, DateTimeFormatter dateFormatter) {
        this.out = out;
        this.dateFormatter = dateFormatter;
    }

    /**
     * Display all projects with their tasks.
     * @param projects - map of project names to Project objects
     */
    public void displayAllProjects(Map<String, Project> projects) {
        for (Map.Entry<String, Project> entry : projects.entrySet()) {
            out.println(entry.getKey());
            for (Task task : entry.getValue().getTasks()) {
                displayTask(task);
            }
            out.println();
        }
    }

    /**
     * Display tasks grouped by project for today.
     * @param todaysTasks - map of project names to lists of today's tasks
     */
    public void displayTodaysTasks(Map<String, List<Task>> todaysTasks) {
        if (todaysTasks.isEmpty()) {
            out.println("No tasks due today.");
            out.println();
            return;
        }

        for (Map.Entry<String, List<Task>> entry : todaysTasks.entrySet()) {
            out.println(entry.getKey());
            for (Task task : entry.getValue()) {
                displayTask(task);
            }
            out.println();
        }
    }

    /**
     * Display tasks grouped by deadline.
     * @param tasksByDeadline - map of deadlines to maps of project names to lists of tasks
     */
    public void displayTasksByDeadline(Map<LocalDate, Map<String, List<Task>>> tasksByDeadline) {
        for (Map.Entry<LocalDate, Map<String, List<Task>>> deadlineEntry : tasksByDeadline.entrySet()) {
            LocalDate deadline = deadlineEntry.getKey();
            String deadlineStr = (deadline != null) ? deadline.format(dateFormatter) : "No deadline";
            out.println(deadlineStr + ":");
            
            for (Map.Entry<String, List<Task>> projectEntry : deadlineEntry.getValue().entrySet()) {
                String projectName = projectEntry.getKey();
                List<Task> tasks = projectEntry.getValue();
                out.printf("    %s:%n", projectName);
                for (Task task : tasks) {
                    out.printf("      %d: %s%n", task.getId(), task.getDescription());
                }
            }
        }
        out.println();
    }

    /**
     * Display a single task with formatting.
     * @param task - the task to display
     */
    public void displayTask(Task task) {
        out.printf("    [%c] %d: %s%s%n", 
            (task.isDone() ? 'x' : ' '), 
            task.getId(), 
            task.getDescription(),
            task.getDeadline() != null ? " - due " + task.getDeadline().format(dateFormatter) : "");
    }

    /**
     * Display welcome message.
     */
    public void displayWelcome() {
        out.println("Welcome to TaskList! Type 'help' for available commands.");
    }

    /**
     * Display command prompt.
     */
    public void displayPrompt() {
        out.print("> ");
        out.flush();
    }

    /**
     * Display help message with all available commands.
     */
    public void displayHelp() {
        out.println("Commands:");
        out.println("  show");
        out.println("  today");
        out.println("  view-by-deadline");
        out.println("  add project <project name>");
        out.println("  add task <project name> <task description>");
        out.println("  deadline <task ID> <deadline in DD-MM-YYYY>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println();
    }

    /**
     * Display error message for unknown command.
     * @param command - the unknown command
     */
    public void displayUnknownCommand(String command) {
        out.printf("I don't know what the command \"%s\" is.", command);
        out.println();
    }

    /**
     * Display error message for task not found.
     * @param taskId - the ID of the task not found
     */
    public void displayTaskNotFound(long taskId) {
        out.printf("Could not find a task with an ID of %d.", taskId);
        out.println();
    }

    /**
     * Display a custom message.
     * @param message - the message to display
     */
    public void displayMessage(String message) {
        out.println(message);
    }

    /**
     * Flush the output.
     */
    public void flush() {
        out.flush();
    }
}
