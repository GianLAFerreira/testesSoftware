package padroes.projeto.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import padroes.projeto.model.User;

import static org.junit.jupiter.api.Assertions.*;

public class IntegrationUserAuthTest {

    private UserService userService;
    private AuthService authService;

    @BeforeEach
    void setup() {
        userService = new UserService();
        userService.clearAll();
        authService = new AuthService(userService);
    }


    @Test
    @DisplayName("CT11 – Cadastro + Login (RF01 / RF02)")
    void ct11_deveCadastrarUsuarioEPermitirLoginImediato() {
        // 1) Cadastrar novo usuário
        User novo = new User(null, "Ana", "ana@mail.com", "ana", "Senha123");
        userService.register(novo);

        // 2) Autenticar com credenciais recém-criadas
        String token = authService.login("ana", "Senha123");

        assertNotNull(token);
        assertFalse(token.isBlank());
    }
}

