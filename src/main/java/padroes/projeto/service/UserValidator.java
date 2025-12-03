package padroes.projeto.service;


import padroes.projeto.exception.ValidationException;
import padroes.projeto.model.User;

public class UserValidator {

    public void validate(User user) {
        if (user == null) {
            throw new ValidationException("Usuário inválido.");
        }
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new ValidationException("Campo nome obrigatório.");
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new ValidationException("Campo senha obrigatório.");
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new ValidationException("Campo e-mail obrigatório.");
        }
    }
}
