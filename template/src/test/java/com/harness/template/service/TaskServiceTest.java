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
    void deveCriarTarefaComIdGerado() {
        Task created = service.create(new Task(null, "Estudar JUnit", "Testes puros", false));

        assertNotNull(created.getId());
        assertEquals("Estudar JUnit", created.getTitle());
        assertEquals("Testes puros", created.getDescription());
        assertFalse(created.isCompleted());
        assertEquals(1, service.findAll().size());
    }

    @Test
    void deveListarTarefasCriadas() {
        service.create(new Task(null, "Primeira", null, false));
        service.create(new Task(null, "Segunda", null, true));

        List<Task> tasks = service.findAll();

        assertEquals(2, tasks.size());
        assertEquals("Primeira", tasks.get(0).getTitle());
        assertEquals("Segunda", tasks.get(1).getTitle());
    }

    @Test
    void deveProcurarTarefaPorId() {
        Task created = service.create(new Task(null, "Procurar", "Por id", false));

        Task found = service.findById(created.getId());

        assertEquals(created.getId(), found.getId());
        assertEquals("Procurar", found.getTitle());
    }

    @Test
    void deveFalharAoProcurarIdInexistente() {
        assertThrows(NoSuchElementException.class, () -> service.findById(999L));
    }

    @Test
    void deveRejeitarTituloVazio() {
        assertThrows(IllegalArgumentException.class, () -> service.create(new Task(null, "", null, false)));
        assertThrows(IllegalArgumentException.class, () -> service.create(new Task(null, "   ", null, false)));
    }

    @Test
    void deveAtualizarTarefa() {
        Task created = service.create(new Task(null, "Antes", "Descricao antiga", false));

        Task updated = service.update(created.getId(), new Task(null, "Depois", "Descricao nova", true));

        assertEquals(created.getId(), updated.getId());
        assertEquals("Depois", updated.getTitle());
        assertEquals("Descricao nova", updated.getDescription());
        assertTrue(updated.isCompleted());
        assertEquals("Depois", service.findById(created.getId()).getTitle());
    }

    @Test
    void deveFalharAoAtualizarTarefaInexistente() {
        Task task = new Task(null, "Inexistente", null, false);

        assertThrows(NoSuchElementException.class, () -> service.update(999L, task));
    }

    @Test
    void deveApagarTarefa() {
        Task created = service.create(new Task(null, "Apagar", null, false));

        service.delete(created.getId());

        assertTrue(service.findAll().isEmpty());
        assertThrows(NoSuchElementException.class, () -> service.findById(created.getId()));
    }

    @Test
    void deveFalharAoApagarTarefaInexistente() {
        assertThrows(NoSuchElementException.class, () -> service.delete(999L));
    }
}
