package com.harness.template;

import com.harness.template.domain.Task;
import com.harness.template.service.TaskService;

public final class Main {

    private Main() {}

    public static void main(String[] args) {
        TaskService service = new TaskService();

        Task created = service.create(new Task(null, "ArchUnit", "Garantir as regras de arquitetura", false));

        System.out.printf(
                "Tarefa criada: id=%d, titulo=%s, descricao=%s, concluida=%s%n",
                created.getId(), created.getTitle(), created.getDescription(), created.isCompleted());
        System.out.println("Total de tarefas: " + service.findAll().size());
    }
}
