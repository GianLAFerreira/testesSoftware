package padroes.projeto.service;


import padroes.projeto.exception.AuthException;
import padroes.projeto.model.User;

import java.util.Base64;

public class AuthService {

    private final UserService userService;

    public AuthService(UserService userService) {
        this.userService = userService;
    }

    public String login(String login, String password) {
        User u = userService.findByLogin(login).orElseThrow(() -> new AuthException("Credenciais inválidas."));
        if (!u.getPassword().equals(password)) {
            throw new AuthException("Credenciais inválidas.");
        }
        // token simples para fins de teste
        return Base64.getEncoder().encodeToString((u.getId() + ":" + u.getLogin()).getBytes());
    }
}
