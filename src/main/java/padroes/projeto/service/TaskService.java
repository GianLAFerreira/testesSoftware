package padroes.projeto.service;

import padroes.projeto.exception.ValidationException;
import padroes.projeto.model.Task;
import padroes.projeto.model.TaskStatus;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class TaskService {

    private static final Map<Long, Task> TASKS = new HashMap<>();
    private static final AtomicLong SEQ = new AtomicLong(1);

    public Task createTask(String title, Long ownerId) {
        if (title == null || title.trim().isEmpty()) {
            throw new ValidationException("Título obrigatório.");
        }
        if (title.length() > 100) {
            throw new ValidationException("Título excede o limite de 100 caracteres.");
        }
        Task t = new Task();
        t.setId(SEQ.getAndIncrement());
        t.setTitle(title);
        t.setOwnerId(ownerId);
        t.setStatus(TaskStatus.NOVA);
        TASKS.put(t.getId(), t);
        return t;
    }

    public Task updateStatus(Long taskId, TaskStatus status) {
        Task t = TASKS.get(taskId);
        if (t == null) {
            throw new ValidationException("Tarefa não encontrada.");
        }
        t.setStatus(status);
        return t;
    }

    public Task assign(Long taskId, Long userId) {
        Task t = TASKS.get(taskId);
        if (t == null) {
            throw new ValidationException("Tarefa não encontrada.");
        }
        t.setAssigneeId(userId);
        return t;
    }

    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(TASKS.get(id));
    }

    public void clearAll() {
        TASKS.clear();
        SEQ.set(1);
    }
}

