package padroes.projeto.service;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import padroes.projeto.exception.ValidationException;
import padroes.projeto.model.User;

import static org.junit.jupiter.api.Assertions.*;

public class UserValidatorTest {

    private UserValidator validator;

    @BeforeEach
    void setup() {
        validator = new UserValidator();
    }

    @Test
    @DisplayName("CT02 – Validação de campos obrigatórios (nome vazio)")
    void deveFalharQuandoNomeVazio() {
        User u = new User(null, "", "a@a.com", "login", "senha");
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.validate(u));
        assertEquals("Campo nome obrigatório.", ex.getMessage());
    }
}
