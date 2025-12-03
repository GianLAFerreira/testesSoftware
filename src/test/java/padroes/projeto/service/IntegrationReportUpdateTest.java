package padroes.projeto.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import padroes.projeto.model.Task;
import padroes.projeto.model.TaskStatus;

import static org.junit.jupiter.api.Assertions.*;

public class IntegrationReportUpdateTest {

    private TaskService taskService;
    private ReportService reportService;

    @BeforeEach
    void setup() {
        taskService = new TaskService();
        taskService.clearAll();
        reportService = new ReportService(taskService);
    }

    @Test
    @DisplayName("CT13 – Atualização + Relatório (RF05 / RF06)")
    void ct13_deveRefletirStatusConcluidoNoRelatorioGerado() {
        Long ownerId = 1L;

        // Pré-condição: Tarefa “Implementar API” cadastrada
        Task t = taskService.createTask("Implementar API", ownerId);

        // 1) Atualizar status para “Concluída”
        taskService.updateStatus(t.getId(), TaskStatus.CONCLUIDA);

        // 2) Gerar relatório
        String json = reportService.generateReport(ownerId);

        // Resultado esperado: Relatório exibe tarefa concluída
        assertNotNull(json);
        assertTrue(json.contains("\"userId\":1"));
        assertTrue(json.contains("\"title\":\"Implementar API\""));
        assertTrue(json.contains("\"status\":\"CONCLUIDA\""));
    }
}
