package com.harness.template.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.harness.template.domain.Task;
import com.harness.template.repository.TaskRepository;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TaskServiceTest {

    private TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService(new TaskRepository());
    }

    @Test
    void shouldCreateTaskWithGeneratedId() {
        Task created = service.create(new Task(null, "Study JUnit", "Tests", false));

        assertNotNull(created.getId());
        assertEquals("Study JUnit", created.getTitle());
        assertEquals("Tests", created.getDescription());
        assertFalse(created.isCompleted());
        assertEquals(1, service.findAll().size());
    }

    @Test
    void shouldListCreatedTasks() {
        service.create(new Task(null, "First", null, false));
        service.create(new Task(null, "Second", null, true));

        List<Task> tasks = service.findAll();

        assertEquals(2, tasks.size());
        assertEquals("First", tasks.get(0).getTitle());
        assertEquals("Second", tasks.get(1).getTitle());
    }

    @Test
    void shouldFindTaskById() {
        Task created = service.create(new Task(null, "Search", "By id", false));

        Task found = service.findById(created.getId());

        assertEquals(created.getId(), found.getId());
        assertEquals("Search", found.getTitle());
    }

    @Test
    void shouldFailToFindNonExistentId() {
        assertThrows(NoSuchElementException.class, () -> service.findById(999L));
    }

    @Test
    void shouldRejectEmptyTitle() {
        assertThrows(IllegalArgumentException.class, () -> service.create(new Task(null, "", null, false)));
        assertThrows(IllegalArgumentException.class, () -> service.create(new Task(null, "   ", null, false)));
    }

    @Test
    void shouldUpdateTask() {
        Task created = service.create(new Task(null, "Before", "Old", false));

        Task updated = service.update(created.getId(), new Task(null, "After", "New", true));

        assertEquals(created.getId(), updated.getId());
        assertEquals("After", updated.getTitle());
        assertEquals("New", updated.getDescription());
        assertTrue(updated.isCompleted());
        assertEquals("After", service.findById(created.getId()).getTitle());
    }

    @Test
    void shouldFailToUpdateNonExistentTask() {
        Task task = new Task(null, "Nonexistent", null, false);

        assertThrows(NoSuchElementException.class, () -> service.update(999L, task));
    }

    @Test
    void shouldDeleteTask() {
        Task created = service.create(new Task(null, "Delete", null, false));

        service.delete(created.getId());

        assertTrue(service.findAll().isEmpty());
        assertThrows(NoSuchElementException.class, () -> service.findById(created.getId()));
    }

    @Test
    void shouldFailToDeleteNonExistentTask() {
        assertThrows(NoSuchElementException.class, () -> service.delete(999L));
    }
}
