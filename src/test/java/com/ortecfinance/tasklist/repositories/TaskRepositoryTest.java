package com.ortecfinance.tasklist.repositories;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ortecfinance.tasklist.domain.Project;
import com.ortecfinance.tasklist.domain.Task;

import static org.junit.jupiter.api.Assertions.*;

class TaskRepositoryTest {

    private TaskRepository repository;

    @BeforeEach
    void setUp() {
        repository = new TaskRepository();
    }

    @Test
    void testNewRepositoryIsEmpty() {
        assertTrue(repository.getAllProjects().isEmpty());
    }

    @Test
    void testAddProject() {
        repository.addProject("Test Project");
        
        assertTrue(repository.projectExists("Test Project"));
        assertEquals(1, repository.getAllProjects().size());
    }

    @Test
    void testAddMultipleProjects() {
        repository.addProject("Project 1");
        repository.addProject("Project 2");
        repository.addProject("Project 3");
        
        assertEquals(3, repository.getAllProjects().size());
        assertTrue(repository.projectExists("Project 1"));
        assertTrue(repository.projectExists("Project 2"));
        assertTrue(repository.projectExists("Project 3"));
    }

    @Test
    void testAddDuplicateProject() {
        repository.addProject("Test Project");
        repository.addProject("Test Project");
        
        assertEquals(1, repository.getAllProjects().size());
    }

    @Test
    void testProjectExistsReturnsFalseForNonExistentProject() {
        assertFalse(repository.projectExists("Non-existent Project"));
    }

    @Test
    void testAddTaskToProject() {
        repository.addProject("Test Project");
        repository.addTask("Test Project", "Test task");
        
        Project project = repository.getAllProjects().get("Test Project");
        assertNotNull(project);
        assertEquals(1, project.getTasks().size());
        assertEquals("Test task", project.getTasks().get(0).getDescription());
    }

    @Test
    void testAddMultipleTasksToProject() {
        repository.addProject("Test Project");
        repository.addTask("Test Project", "Task 1");
        repository.addTask("Test Project", "Task 2");
        repository.addTask("Test Project", "Task 3");
        
        Project project = repository.getAllProjects().get("Test Project");
        assertEquals(3, project.getTasks().size());
    }

    @Test
    void testAddTaskToNonExistentProject() {
        repository.addTask("Non-existent Project", "Test task");
        assertFalse(repository.projectExists("Non-existent Project"));
    }

    @Test
    void testTasksHaveSequentialIds() {
        repository.addProject("Test Project");
        repository.addTask("Test Project", "Task 1");
        repository.addTask("Test Project", "Task 2");
        repository.addTask("Test Project", "Task 3");
        
        Project project = repository.getAllProjects().get("Test Project");
        assertEquals(1, project.getTasks().get(0).getId());
        assertEquals(2, project.getTasks().get(1).getId());
        assertEquals(3, project.getTasks().get(2).getId());
    }

    @Test
    void testTaskIdsAreUniqueAcrossProjects() {
        repository.addProject("Project 1");
        repository.addProject("Project 2");
        
        repository.addTask("Project 1", "Task in Project 1");
        repository.addTask("Project 2", "Task in Project 2");
        repository.addTask("Project 1", "Another task in Project 1");
        
        Project project1 = repository.getAllProjects().get("Project 1");
        Project project2 = repository.getAllProjects().get("Project 2");
        
        assertEquals(1, project1.getTasks().get(0).getId());
        assertEquals(2, project2.getTasks().get(0).getId());
        assertEquals(3, project1.getTasks().get(1).getId());
    }

    @Test
    void testFindTaskById() {
        repository.addProject("Test Project");
        repository.addTask("Test Project", "Task 1");
        repository.addTask("Test Project", "Task 2");
        
        Task task = repository.findTaskById(1);
        assertNotNull(task);
        assertEquals("Task 1", task.getDescription());
        
        Task task2 = repository.findTaskById(2);
        assertNotNull(task2);
        assertEquals("Task 2", task2.getDescription());
    }

    @Test
    void testFindTaskByIdReturnsNullForNonExistentTask() {
        repository.addProject("Test Project");
        repository.addTask("Test Project", "Task 1");
        
        Task task = repository.findTaskById(999);
        assertNull(task);
    }

    @Test
    void testNewTasksAreNotDoneByDefault() {
        repository.addProject("Test Project");
        repository.addTask("Test Project", "Test task");
        
        Task task = repository.findTaskById(1L);
        assertNotNull(task);
        assertFalse(task.isDone());
    }
}
