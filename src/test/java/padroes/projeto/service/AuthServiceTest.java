package padroes.projeto.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import padroes.projeto.exception.AuthException;
import padroes.projeto.model.User;

import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceTest {

    private UserService userService;
    private AuthService authService;

    @BeforeEach
    void setup() {
        userService = new UserService();
        userService.clearAll();
        authService = new AuthService(userService);

        userService.register(new User(null, "João", "joao@mail.com", "joao", "123"));
    }

    @Test
    @DisplayName("CT06 – Login válido")
    void deveAutenticarComCredenciaisValidas() {
        String token = authService.login("joao", "123");
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    @DisplayName("CT07 – Login inválido (senha errada)")
    void deveFalharComSenhaIncorreta() {
        AuthException ex = assertThrows(AuthException.class, () -> authService.login("joao", "errada"));
        assertEquals("Credenciais inválidas.", ex.getMessage());
    }
}
