package padroes.projeto.service;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import padroes.projeto.exception.ValidationException;
import padroes.projeto.model.Task;
import padroes.projeto.model.TaskStatus;

public class TaskServiceTest {

    private TaskService taskService;

    @BeforeEach
    void setup() {
        taskService = new TaskService();
        taskService.clearAll();
    }

    @Test
    @DisplayName("CT03 – Criação de tarefa válida")
    void deveCriarTarefaComTituloValido() {
        Task t = taskService.createTask("Implementar API", 1L);
        assertNotNull(t.getId());
        assertTrue(t.getId() > 0);
        assertEquals("Implementar API", t.getTitle());
    }

    @Test
    @DisplayName("CT04 – Criação de tarefa sem título")
    void deveFalharAoCriarTarefaSemTitulo() {
        ValidationException ex = assertThrows(ValidationException.class, () -> taskService.createTask("   ", 1L));
        assertEquals("Título obrigatório.", ex.getMessage());
    }

    @Test
    @DisplayName("CT05 – Atualização de status")
    void deveAtualizarStatusDaTarefa() {
        Task t = taskService.createTask("Implementar API", 1L);
        Task atualizado = taskService.updateStatus(t.getId(), TaskStatus.CONCLUIDA);
        assertEquals(TaskStatus.CONCLUIDA, atualizado.getStatus());
    }

    @Test
    @DisplayName("CT09 – Atribuir tarefa")
    void deveAtribuirTarefaAOutroUsuario() {
        Task t = taskService.createTask("Implementar API", 1L);
        Task atrib = taskService.assign(t.getId(), 2L);
        assertEquals(2L, atrib.getAssigneeId());
    }

    @Test
    @DisplayName("CT10 – Limite de caracteres (100)")
    void deveFalharQuandoTituloUltrapassa100Caracteres() {
        String titulo150 = "x".repeat(150);
        ValidationException ex = assertThrows(ValidationException.class, () -> taskService.createTask(titulo150, 1L));
        assertTrue(ex.getMessage().contains("100"));
    }
}
