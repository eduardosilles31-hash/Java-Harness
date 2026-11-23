package com.harness.template.repository;

import com.harness.template.domain.Task;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

public class TaskRepository {

    private final ConcurrentMap<Long, Task> tasks = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public List<Task> findAll() {
        return tasks.values().stream().sorted(Comparator.comparing(Task::getId)).toList();
    }

    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public Task save(Task task) {
        if (task.getId() == null) {
            task.setId(sequence.incrementAndGet());
        }
        tasks.put(task.getId(), task);
        return task;
    }

    public boolean deleteById(Long id) {
        return tasks.remove(id) != null;
    }

    public boolean existsById(Long id) {
        return tasks.containsKey(id);
    }
}
