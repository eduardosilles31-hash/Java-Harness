package com.harness.template.service;

import com.harness.template.domain.Task;
import com.harness.template.repository.TaskRepository;
import java.util.List;
import java.util.NoSuchElementException;

public class TaskService {

    private final TaskRepository repository;

    public TaskService() {
        this(new TaskRepository());
    }

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<Task> findAll() {
        return repository.findAll();
    }

    public Task findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Task %d not found".formatted(id)));
    }

    public Task create(Task task) {
        validateTitle(task);
        task.setId(null);
        return repository.save(task);
    }

    public Task update(Long id, Task task) {
        validateTitle(task);
        Task existing = findById(id);
        existing.setTitle(task.getTitle());
        existing.setDescription(task.getDescription());
        existing.setCompleted(task.isCompleted());
        return repository.save(existing);
    }

    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new NoSuchElementException("Task %d not found".formatted(id));
        }
    }

    private static void validateTitle(Task task) {
        if (task.getTitle() == null || task.getTitle().isBlank()) {
            throw new IllegalArgumentException("Task title must not be blank");
        }
    }
}
