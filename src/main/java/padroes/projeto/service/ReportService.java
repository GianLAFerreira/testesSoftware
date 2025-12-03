package padroes.projeto.service;


import padroes.projeto.model.Task;

import java.util.List;
import java.util.stream.Collectors;

public class ReportService {

    private final TaskService taskService;

    public ReportService(TaskService taskService) {
        this.taskService = taskService;
    }

    public String generateReport(Long userId) {
        // Como não temos listagem, simulamos varrendo possíveis IDs.
        // Em cenário real, teríamos repositório/consulta.
        List<Task> tasks = java.util.stream.LongStream.rangeClosed(1, 1000)
                .mapToObj(taskService::findById)
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .filter(t -> userId.equals(t.getOwnerId()))
                .collect(Collectors.toList());

        String itens = tasks.stream()
                .map(t -> String.format(
                        "{\"id\":%d,\"title\":\"%s\",\"status\":\"%s\",\"ownerId\":%d,\"assigneeId\":%s}",
                        t.getId(),
                        escape(t.getTitle()),
                        t.getStatus().name(),
                        t.getOwnerId(),
                        t.getAssigneeId() == null ? "null" : t.getAssigneeId().toString()
                ))
                .collect(Collectors.joining(","));

        return String.format("{\"userId\":%d,\"tasks\":[%s]}", userId, itens);
    }

    private String escape(String s) {
        return s.replace("\"", "\\\"");
    }
}
