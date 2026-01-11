package com.ortecfinance.tasklist.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ProjectTest {

    private Project project;

    @BeforeEach
    void setUp() {
        project = new Project();
    }

    @Test
    void testNewProjectHasEmptyTaskList() {
        assertTrue(project.getTasks().isEmpty());
    }

    @Test
    void testAddSingleTask() {
        Task task = new Task(1, "Test task", false);
        
        project.addTask(task);
        
        assertEquals(1, project.getTasks().size());
        assertTrue(project.getTasks().contains(task));
    }

    @Test
    void testAddMultipleTasks() {
        Task task1 = new Task(1, "First task", false);
        Task task2 = new Task(2, "Second task", false);
        Task task3 = new Task(3, "Third task", true);
        
        project.addTask(task1);
        project.addTask(task2);
        project.addTask(task3);
        
        assertEquals(3, project.getTasks().size());
        assertTrue(project.getTasks().contains(task1));
        assertTrue(project.getTasks().contains(task2));
        assertTrue(project.getTasks().contains(task3));
    }

    @Test
    void testTasksAreInOrderAdded() {
        Task task1 = new Task(1, "First task", false);
        Task task2 = new Task(2, "Second task", false);
        Task task3 = new Task(3, "Third task", false);
        
        project.addTask(task1);
        project.addTask(task2);
        project.addTask(task3);
        
        assertEquals(task1, project.getTasks().get(0));
        assertEquals(task2, project.getTasks().get(1));
        assertEquals(task3, project.getTasks().get(2));
    }

    @Test
    void testAddTaskWithDeadline() {
        Task task = new Task(1, "Task with deadline", false);
        task.setDeadline(LocalDate.of(2025, 12, 25));
        
        project.addTask(task);
        
        assertEquals(1, project.getTasks().size());
        assertEquals(LocalDate.of(2025, 12, 25), project.getTasks().get(0).getDeadline());
    }

    @Test
    void testAddMixedTasks() {
        Task completedTask = new Task(1, "Completed task", true);
        Task pendingTask = new Task(2, "Pending task", false);
        Task taskWithDeadline = new Task(3, "Task with deadline", false);
        taskWithDeadline.setDeadline(LocalDate.of(2025, 12, 25));
        
        project.addTask(completedTask);
        project.addTask(pendingTask);
        project.addTask(taskWithDeadline);
        
        assertEquals(3, project.getTasks().size());
        assertTrue(project.getTasks().get(0).isDone());
        assertFalse(project.getTasks().get(1).isDone());
        assertNotNull(project.getTasks().get(2).getDeadline());
    }

    @Test
    void testGetTasks() {
        Task task = new Task(1L, "Test task", false);
        project.addTask(task);
        
        // Verify we get the same list (modifying it affects the project)
        project.getTasks().add(new Task(2, "Another task", false));
        assertEquals(2, project.getTasks().size());
    }
}
