package com.ortecfinance.tasklist;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TaskList implements Runnable {
    private static final String QUIT = "quit";

    private final Map<String, List<Task>> tasks = new LinkedHashMap<>();
    private final BufferedReader in;
    private final PrintWriter out;

    private long lastId = 0;

    // Date formatter for deadlines in the format DD-MM-YYYY.
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public static void startConsole() {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter out = new PrintWriter(System.out);
        new TaskList(in, out).run();
    }

    public TaskList(BufferedReader reader, PrintWriter writer) {
        this.in = reader;
        this.out = writer;
    }

    public void run() {
        out.println("Welcome to TaskList! Type 'help' for available commands.");
        while (true) {
            out.print("> ");
            out.flush();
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

    private void show() {
        for (Map.Entry<String, List<Task>> project : tasks.entrySet()) {
            out.println(project.getKey());
            for (Task task : project.getValue()) {
                out.printf("    [%c] %d: %s%s%n", (task.isDone() ? 'x' : ' '), task.getId(), task.getDescription(),
                task.getDeadline() != null ? " - due " + task.getDeadline().format(formatter) : "");
            }
            out.println();
        }
    }

    private void today() {
        LocalDate today = LocalDate.now();
        for (Map.Entry<String, List<Task>> project : tasks.entrySet()) {
            // Find tasks with deadlines today.
            List<Task> todaysTasks = project.getValue().stream()
                    .filter(task -> today.equals(task.getDeadline()))
                    .toList();

            // If there are tasks with deadlines today, print the project name and respective tasks.
            if (!todaysTasks.isEmpty()) {
                out.println(project.getKey());
                for (Task task : todaysTasks) {
                    out.printf("    [%c] %d: %s - due %s%n", (task.isDone() ? 'x' : ' '), task.getId(), task.getDescription(),
                            task.getDeadline().format(formatter));
                }
                out.println();
            }
        }
    }

    private void viewByDeadline() {
        // Create a map to hold deadlines and their corresponding tasks.
        Map<LocalDate, Map<String, List<Task>>> deadlineMap = groupTasksByDeadline();

        // Sort the deadlines, placing null deadlines at the end.
        List<LocalDate> sortedDeadlines = sortDeadlines(deadlineMap);

        // Print tasks grouped by deadlines and projects.
        for (LocalDate deadline : sortedDeadlines) {
            Map<String, List<Task>> tasksForProject = deadlineMap.get(deadline);
            String deadlineStr = (deadline != null) ? deadline.format(formatter) : "No deadline";
            out.println(deadlineStr + ":");
            for (Map.Entry<String, List<Task>> projectTask : tasksForProject.entrySet()) {
                String projectName = projectTask.getKey();
                List<Task> tasksForDeadline = projectTask.getValue();
                out.printf("    %s:%n", projectName);
                for (Task task : tasksForDeadline) {
                    out.printf("      %d: %s%n", task.getId(), task.getDescription());
                }
            }
        }
        out.println();
    }

    private Map<LocalDate, Map<String, List<Task>>> groupTasksByDeadline() {
        // Create a map to hold deadlines and their corresponding tasks. Null deadlines are included.
        Map<LocalDate, Map<String, List<Task>>> deadlineMap = new LinkedHashMap<>();
        for (Map.Entry<String, List<Task>> project : tasks.entrySet()) {
            for (Task task : project.getValue()) {
                LocalDate deadline = task.getDeadline();
                deadlineMap.putIfAbsent(deadline, new LinkedHashMap<>());
                deadlineMap.get(deadline).putIfAbsent(project.getKey(), new ArrayList<>());
                deadlineMap.get(deadline).get(project.getKey()).add(task);
            }
        }

        return deadlineMap;
    }

    private List<LocalDate> sortDeadlines(Map<LocalDate, Map<String, List<Task>>> deadlineMap) {
        List<LocalDate> sortedDeadlines = new ArrayList<>(deadlineMap.keySet().stream()
                .filter(date -> date != null)
                .sorted()
                .toList()
        );
        
        // Add null deadline at the end.
        if (deadlineMap.containsKey(null)){
            sortedDeadlines.add(null);
        }

        return sortedDeadlines;
    }

    private void add(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String subcommand = subcommandRest[0];
        if (subcommand.equals("project")) {
            addProject(subcommandRest[1]);
        } else if (subcommand.equals("task")) {
            String[] projectTask = subcommandRest[1].split(" ", 2);
            addTask(projectTask[0], projectTask[1]);
        }
    }

    private void deadline(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String idString = subcommandRest[0];
        String deadlineString = subcommandRest[1];
        setDeadline(idString, deadlineString);
    }

    private void addProject(String name) {
        tasks.put(name, new ArrayList<Task>());
    }

    private void addTask(String project, String description) {
        List<Task> projectTasks = tasks.get(project);
        if (projectTasks == null) {
            out.printf("Could not find a project with the name \"%s\".", project);
            out.println();
            return;
        }
        projectTasks.add(new Task(nextId(), description, false));
    }

    private void setDeadline(String idString, String deadlineString){
        int id = Integer.parseInt(idString);
        LocalDate deadline = parseDeadline(deadlineString);
        
        // Find all the tasks with given input ID and set the deadline to each of them.
        for (Map.Entry<String, List<Task>> project : tasks.entrySet()) {
            for (Task task : project.getValue()) {
                if (task.getId() == id){
                    task.setDeadline(deadline);
                }
            }
        }
    }

    private LocalDate parseDeadline(String deadlineString){
        // Try-Catch Block to parse the String deadline into a LocalDate.
        try {
            return LocalDate.parse(deadlineString, formatter);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format for the deadline. Make sure to use the 'DD-MM-YYYY' format");
        }
    }

    private void check(String idString) {
        setDone(idString, true);
    }

    private void uncheck(String idString) {
        setDone(idString, false);
    }

    private void setDone(String idString, boolean done) {
        int id = Integer.parseInt(idString);
        for (Map.Entry<String, List<Task>> project : tasks.entrySet()) {
            for (Task task : project.getValue()) {
                if (task.getId() == id) {
                    task.setDone(done);
                    return;
                }
            }
        }
        out.printf("Could not find a task with an ID of %d.", id);
        out.println();
    }

    private void help() {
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

    private void error(String command) {
        out.printf("I don't know what the command \"%s\" is.", command);
        out.println();
    }

    private long nextId() {
        return ++lastId;
    }
}
