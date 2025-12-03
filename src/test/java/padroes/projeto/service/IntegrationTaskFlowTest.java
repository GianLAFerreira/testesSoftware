package padroes.projeto.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import padroes.projeto.model.Task;

import static org.junit.jupiter.api.Assertions.*;

public class IntegrationTaskFlowTest {

    private TaskService taskService;

    @BeforeEach
    void setup() {
        taskService = new TaskService();
        taskService.clearAll();
    }


    @Test
    @DisplayName("CT12 – Criação + Atribuição de Tarefa (RF03 / RF04)")
    void ct12_deveCriarETambemAtribuirTarefaAOutroUsuario() {
        Long ownerId = 1L;
        Long outroUsuarioId = 2L;

        // 1) Criar tarefa
        Task t = taskService.createTask("Revisar código", ownerId);
        assertNotNull(t.getId());
        assertEquals(ownerId, t.getOwnerId());
        assertEquals("Revisar código", t.getTitle());

        // 2) Atribuir tarefa a outro usuário
        Task atribuida = taskService.assign(t.getId(), outroUsuarioId);

        assertEquals(outroUsuarioId, atribuida.getAssigneeId());
    }
}
