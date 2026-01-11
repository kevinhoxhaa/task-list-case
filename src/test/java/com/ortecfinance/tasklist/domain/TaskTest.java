package com.ortecfinance.tasklist.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    @Test
    void testTaskCreation() {
        Task task = new Task(1, "Test task", false);
        
        assertEquals(1, task.getId());
        assertEquals("Test task", task.getDescription());
        assertFalse(task.isDone());
        assertNull(task.getDeadline());
    }

    @Test
    void testTaskCreationWithDoneStatus() {
        Task task = new Task(2, "Completed task", true);
        
        assertEquals(2, task.getId());
        assertEquals("Completed task", task.getDescription());
        assertTrue(task.isDone());
    }

    @Test
    void testSetDone() {
        Task task = new Task(1, "Test task", false);
        
        assertFalse(task.isDone());
        
        task.setDone(true);
        assertTrue(task.isDone());
        
        task.setDone(false);
        assertFalse(task.isDone());
    }

    @Test
    void testSetDeadline() {
        Task task = new Task(1, "Test task", false);
        LocalDate deadline = LocalDate.of(2025, 12, 25);
        
        assertNull(task.getDeadline());
        
        task.setDeadline(deadline);
        assertEquals(deadline, task.getDeadline());
    }

    @Test
    void testTaskWithMultipleUpdates() {
        Task task = new Task(1, "Test task", false);
        LocalDate deadline1 = LocalDate.of(2025, 12, 25);
        LocalDate deadline2 = LocalDate.of(2026, 1, 15);
        
        task.setDeadline(deadline1);
        task.setDone(true);
        
        assertTrue(task.isDone());
        assertEquals(deadline1, task.getDeadline());
        
        task.setDeadline(deadline2);
        assertEquals(deadline2, task.getDeadline());
        assertTrue(task.isDone());
    }
}
