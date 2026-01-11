package com.ortecfinance.tasklist;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

import com.ortecfinance.tasklist.domain.Project;
import com.ortecfinance.tasklist.domain.Task;
import com.ortecfinance.tasklist.repositories.TaskRepository;
import com.ortecfinance.tasklist.services.TaskService;

/**
 * Command-line interface for the task list application.
 */
public final class TaskList implements Runnable {
    private static final String QUIT = "quit";

    private final TaskService taskService;
    private final TaskView taskView;
    private final BufferedReader in;

    /**
     * Start the console application.
     */
    public static void startConsole() {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(System.out);
        new TaskList(in, out).run();
    }

    /**
     * Construct a new TaskList application.
     * @param reader - input reader
     * @param writer - output writer
     */
    public TaskList(BufferedReader reader, PrintWriter writer) {
        this(new TaskService(new TaskRepository()), reader, writer);
    }

    /**
     * Construct a new TaskList application.
     * @param taskService - the task service
     * @param reader - input reader
     * @param writer - output writer
     */
    public TaskList(TaskService taskService, BufferedReader reader, PrintWriter writer) {
        this.taskService = taskService;
        this.taskView = new TaskView(writer, taskService.getDateFormatter());
        this.in = reader;
    }

    /**
     * Run the main application loop.
     */
    public void run() {
        taskView.displayWelcome();
        while (true) {
            taskView.displayPrompt();
            String command;
            try {
                command = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (command.equals(QUIT)) {
                break;
            }
            execute(command);
        }
    }

    /**
     * Execute a command line.
     * @param commandLine - the command line to execute
     */
    private void execute(String commandLine) {
        String[] commandRest = commandLine.split(" ", 2);
        String command = commandRest[0];
        switch (command) {
            case "show":
                show();
                break;
            case "today":
                today();
                break;
            case "view-by-deadline":
                viewByDeadline();
                break;
            case "add":
                add(commandRest[1]);
                break;
            case "deadline":
                deadline(commandRest[1]);
                break;
            case "check":
                check(commandRest[1]);
                break;
            case "uncheck":
                uncheck(commandRest[1]);
                break;
            case "help":
                help();
                break;
            default:
                error(command);
                break;
        }
    }

    /**
     * Show all projects with their tasks.
     */
    private void show() {
        Map<String, Project> allProjects = taskService.getAllProjects();
        taskView.displayAllProjects(allProjects);
    }

    /**
     * Show today's tasks.
     */
    private void today() {
        Map<String, List<Task>> todaysTasks = taskService.getTodaysTasks();
        taskView.displayTodaysTasks(todaysTasks);
    }

    /**
     * Show tasks grouped by deadline and project.
     */
    private void viewByDeadline() {
        Map<String, Map<String, List<Task>>> tasksByDeadline = taskService.groupTasksByDeadline();
        taskView.displayTasksByDeadline(tasksByDeadline);
    }

    /**
     * Add a project or task.
     * @param commandLine - the command line containing subcommand and arguments
     */
    private void add(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String subcommand = subcommandRest[0];
        if (subcommand.equals("project")) {
            taskService.addProject(subcommandRest[1]);
        } else if (subcommand.equals("task")) {
            String[] projectTask = subcommandRest[1].split(" ", 2);
            taskService.addTask(projectTask[0], projectTask[1]);
        }
    }

    /**
     * Set deadline for a task.
     * @param commandLine - the command line containing task ID and deadline
     */
    private void deadline(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String idString = subcommandRest[0];
        String deadlineString = subcommandRest[1];
        setDeadline(idString, deadlineString);
    }

    /**
     * Set deadline for a task.
     * @param idString - task ID as string
     * @param deadlineString - deadline date string
     */
    private void setDeadline(String idString, String deadlineString) {
        int id = Integer.parseInt(idString);
        boolean success = taskService.setTaskDeadline(id, deadlineString);
        if (!success) {
            taskView.displayTaskNotFound(id);
        }
    }

    /**
     * Mark a task as done.
     * @param idString - task ID as string
     */
    private void check(String idString) {
        setDone(idString, true);
    }

    /**
     * Mark a task as not done.
     * @param idString - task ID as string
     */
    private void uncheck(String idString) {
        setDone(idString, false);
    }

    /**
     * Set done status for a task.
     * @param idString - task ID as string
     * @param done - done status to set
     */
    private void setDone(String idString, boolean done) {
        int id = Integer.parseInt(idString);
        boolean success = done ? taskService.checkTask(id) : taskService.uncheckTask(id);
        if (!success) {
            taskView.displayTaskNotFound(id);
        }
    }

    /**
     * Display help information.
     */
    private void help() {
        taskView.displayHelp();
    }

    /**
     * Display error for unknown command.
     * @param command - the unknown command
     */
    private void error(String command) {
        taskView.displayUnknownCommand(command);
    }
}
