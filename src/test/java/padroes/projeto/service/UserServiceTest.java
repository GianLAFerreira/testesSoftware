package padroes.projeto.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import padroes.projeto.exception.DuplicateEmailException;
import padroes.projeto.model.User;

import static org.junit.jupiter.api.Assertions.*;

public class UserServiceTest {

    private UserService userService;

    @BeforeEach
    void setup() {
        userService = new UserService();
        userService.clearAll();
    }

    @Test
    @DisplayName("CT01 – Validação de e-mail único")
    void deveLancarExcecaoAoCadastrarEmailDuplicado() {
        User u1 = new User(null, "João", "joao@mail.com", "joao", "123");
        userService.register(u1);

        User u2 = new User(null, "João 2", "joao@mail.com", "joao2", "abc");

        assertThrows(DuplicateEmailException.class, () -> userService.register(u2));
    }
}
