package com.ortecfinance.tasklist.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ortecfinance.tasklist.domain.Project;
import com.ortecfinance.tasklist.domain.Task;
import com.ortecfinance.tasklist.repositories.TaskRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void testGetAllProjects() {
        Map<String, Project> expectedProjects = new LinkedHashMap<>();
        expectedProjects.put("Project 1", new Project());
        expectedProjects.put("Project 2", new Project());
        
        when(taskRepository.getAllProjects()).thenReturn(expectedProjects);
        
        Map<String, Project> result = taskService.getAllProjects();
        
        assertEquals(2, result.size());
        assertTrue(result.containsKey("Project 1"));
        assertTrue(result.containsKey("Project 2"));
        verify(taskRepository).getAllProjects();
    }

    @Test
    void testGetTodaysTasks() {
        LocalDate today = LocalDate.now();
        
        Task todayTask1 = new Task(1, "Task 1", false);
        todayTask1.setDeadline(today);
        
        Task todayTask2 = new Task(2, "Task 2", false);
        todayTask2.setDeadline(today);
        
        Task futureTask = new Task(3, "Future task", false);
        futureTask.setDeadline(today.plusDays(1));
        
        Task noDeadlineTask = new Task(4, "No deadline", false);
        
        Project project1 = new Project();
        project1.addTask(todayTask1);
        project1.addTask(futureTask);
        
        Project project2 = new Project();
        project2.addTask(todayTask2);
        project2.addTask(noDeadlineTask);
        
        Map<String, Project> allProjects = new LinkedHashMap<>();
        allProjects.put("Project 1", project1);
        allProjects.put("Project 2", project2);
        
        when(taskRepository.getAllProjects()).thenReturn(allProjects);
        
        Map<String, List<Task>> todaysTasks = taskService.getTodaysTasks();
        
        assertEquals(2, todaysTasks.size());
        assertEquals(1, todaysTasks.get("Project 1").size());
        assertEquals(1, todaysTasks.get("Project 2").size());
        assertEquals("Task 1", todaysTasks.get("Project 1").get(0).getDescription());
        assertEquals("Task 2", todaysTasks.get("Project 2").get(0).getDescription());
    }

    @Test
    void testGroupTasksByDeadline() {
        LocalDate date1 = LocalDate.of(2025, 12, 25);
        LocalDate date2 = LocalDate.of(2026, 1, 15);
        
        Task task1 = new Task(1, "Task 1", false);
        task1.setDeadline(date1);
        
        Task task2 = new Task(2, "Task 2", false);
        task2.setDeadline(date2);
        
        Task task3 = new Task(3, "Task 3", false);
        task3.setDeadline(date1);
        
        Task task4 = new Task(4, "Task 4", false);
        
        Project project1 = new Project();
        project1.addTask(task1);
        project1.addTask(task2);
        
        Project project2 = new Project();
        project2.addTask(task3);
        project2.addTask(task4);
        
        Map<String, Project> allProjects = new LinkedHashMap<>();
        allProjects.put("Project 1", project1);
        allProjects.put("Project 2", project2);
        
        when(taskRepository.getAllProjects()).thenReturn(allProjects);
        
        Map<String, Map<String, List<Task>>> grouped = taskService.groupTasksByDeadline();
        
        assertEquals(3, grouped.size());
        assertTrue(grouped.containsKey("25-12-2025"));
        assertTrue(grouped.containsKey("15-01-2026"));
        assertTrue(grouped.containsKey("No Deadline"));
        
        // Check tasks grouped by first deadline
        Map<String, List<Task>> date1Tasks = grouped.get("25-12-2025");
        assertEquals(2, date1Tasks.size());
        assertEquals(1, date1Tasks.get("Project 1").size());
        assertEquals(1, date1Tasks.get("Project 2").size());
    }

    @Test
    void testGroupTasksByDeadlineInChronologicalOrder() {
        LocalDate date1 = LocalDate.of(2026, 1, 15);
        LocalDate date2 = LocalDate.of(2025, 12, 25);
        LocalDate date3 = LocalDate.of(2026, 2, 1);
        
        Task task1 = new Task(1, "Task 1", false);
        task1.setDeadline(date1);
        
        Task task2 = new Task(2, "Task 2", false);
        task2.setDeadline(date2);
        
        Task task3 = new Task(3, "Task 3", false);
        task3.setDeadline(date3);
        
        Project project = new Project();
        project.addTask(task1);
        project.addTask(task2);
        project.addTask(task3);
        
        Map<String, Project> allProjects = new LinkedHashMap<>();
        allProjects.put("Project 1", project);
        
        when(taskRepository.getAllProjects()).thenReturn(allProjects);
        
        Map<String, Map<String, List<Task>>> grouped = taskService.groupTasksByDeadline();
        
        List<String> keys = new ArrayList<>(grouped.keySet());
        assertEquals("25-12-2025", keys.get(0));
        assertEquals("15-01-2026", keys.get(1));
        assertEquals("01-02-2026", keys.get(2));
    }

    @Test
    void testAddProject() {
        taskService.addProject("Test Project");
        
        verify(taskRepository).addProject("Test Project");
    }

    @Test
    void testAddTask() {
        taskService.addTask("Test Project", "Test task description");
        
        verify(taskRepository).addTask("Test Project", "Test task description");
    }

    @Test
    void testSetTaskDeadlineWithLocalDate() {
        Task task = new Task(1, "Test task", false);
        LocalDate deadline = LocalDate.of(2025, 12, 25);
        
        when(taskRepository.findTaskById(1)).thenReturn(task);
        
        boolean result = taskService.setTaskDeadline(1, deadline);
        
        assertTrue(result);
        assertEquals(deadline, task.getDeadline());
        verify(taskRepository).findTaskById(1);
    }

    @Test
    void testSetTaskDeadlineWithString() {
        Task task = new Task(1, "Test task", false);
        
        when(taskRepository.findTaskById(1)).thenReturn(task);
        
        boolean result = taskService.setTaskDeadline(1, "25-12-2025");
        
        assertTrue(result);
        assertEquals(LocalDate.of(2025, 12, 25), task.getDeadline());
    }

    @Test
    void testSetTaskDeadlineWithInvalidFormat() {
        assertThrows(IllegalArgumentException.class, () -> {
            taskService.setTaskDeadline(1, "invalid-date");
        });
    }

    @Test
    void testSetTaskDeadlineForNonExistentTask() {
        when(taskRepository.findTaskById(999)).thenReturn(null);
        
        boolean result = taskService.setTaskDeadline(999, LocalDate.now());
        
        assertFalse(result);
    }

    @Test
    void testCheckTask() {
        Task task = new Task(1, "Test task", false);
        
        when(taskRepository.findTaskById(1)).thenReturn(task);
        
        boolean result = taskService.checkTask(1);
        
        assertTrue(result);
        assertTrue(task.isDone());
        verify(taskRepository).findTaskById(1);
    }

    @Test
    void testUncheckTask() {
        Task task = new Task(1, "Test task", true);
        
        when(taskRepository.findTaskById(1)).thenReturn(task);
        
        boolean result = taskService.uncheckTask(1);
        
        assertTrue(result);
        assertFalse(task.isDone());
        verify(taskRepository).findTaskById(1);
    }

    @Test
    void testFindTaskById() {
        Task task = new Task(1L, "Test task", false);
        
        when(taskRepository.findTaskById(1)).thenReturn(task);
        
        Task result = taskService.findTaskById(1);
        
        assertNotNull(result);
        assertEquals(task, result);
        verify(taskRepository).findTaskById(1);
    }

    @Test
    void testProjectExists() {
        when(taskRepository.projectExists("Test Project")).thenReturn(true);
        
        boolean result = taskService.projectExists("Test Project");
        
        assertTrue(result);
        verify(taskRepository).projectExists("Test Project");
    }

    @Test
    void testParseDeadlineValidFormat() {
        LocalDate result = taskService.parseDeadline("25-12-2025");
        
        assertEquals(LocalDate.of(2025, 12, 25), result);
    }

    @Test
    void testParseDeadlineInvalidFormat() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            taskService.parseDeadline("2025-12-25");
        });
        
        assertTrue(exception.getMessage().contains("Invalid date format"));
        assertTrue(exception.getMessage().contains("DD-MM-YYYY"));
    }

    @Test
    void testFormatDate() {
        LocalDate date = LocalDate.of(2025, 12, 25);
        
        String result = taskService.formatDate(date);
        
        assertEquals("25-12-2025", result);
    }

    @Test
    void testGetDateFormatter() {
        DateTimeFormatter formatter = taskService.getDateFormatter();
        
        assertNotNull(formatter);
        // Test that it formats correctly
        assertEquals("25-12-2025", LocalDate.of(2025, 12, 25).format(formatter));
    }
}
