package padroes.projeto.service;

import static org.junit.jupiter.api.Assertions.*;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import padroes.projeto.model.Task;
import padroes.projeto.model.TaskStatus;


public class ReportServiceTest {

    private TaskService taskService;
    private ReportService reportService;

    @BeforeEach
    void setup() {
        taskService = new TaskService();
        taskService.clearAll();
        reportService = new ReportService(taskService);

        // tarefas do usuário 1
        Task t1 = taskService.createTask("Implementar API", 1L);
        taskService.updateStatus(t1.getId(), TaskStatus.EM_ANDAMENTO);

        Task t2 = taskService.createTask("Escrever testes", 1L);
        taskService.updateStatus(t2.getId(), TaskStatus.CONCLUIDA);

        // tarefa de outro usuário
        taskService.createTask("Reunião", 2L);
    }


    @Test
    @DisplayName("CT08 – Geração de relatório JSON")
    void deveGerarRelatorioJsonValido() {
        String json = reportService.generateReport(1L);
        assertNotNull(json);
        assertTrue(json.startsWith("{"));
        assertTrue(json.contains("\"userId\":1"));
        assertTrue(json.contains("\"tasks\":["));
        assertTrue(json.contains("\"title\":\"Implementar API\""));
        assertTrue(json.contains("\"title\":\"Escrever testes\""));

        // não deve incluir tarefa do usuário 2
        assertFalse(json.contains("\"title\":\"Reunião\""));
    }
}
