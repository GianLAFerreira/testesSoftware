package padroes.projeto.service;

import padroes.projeto.exception.DuplicateEmailException;
import padroes.projeto.model.User;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class UserService {

    private static final Map<Long, User> USERS = new HashMap<>();
    private static final Map<String, Long> EMAIL_INDEX = new HashMap<>();
    private static final Map<String, Long> LOGIN_INDEX = new HashMap<>();
    private static final AtomicLong SEQ = new AtomicLong(1);

    private final UserValidator validator = new UserValidator();

    public User register(User user) {
        validator.validate(user);
        String emailKey = user.getEmail().toLowerCase(Locale.ROOT);
        if (EMAIL_INDEX.containsKey(emailKey)) {
            throw new DuplicateEmailException("E-mail já cadastrado.");
        }
        long id = SEQ.getAndIncrement();
        user.setId(id);
        USERS.put(id, user);
        EMAIL_INDEX.put(emailKey, id);
        if (user.getLogin() != null) {
            LOGIN_INDEX.put(user.getLogin(), id);
        }
        return user;
    }

    public Optional<User> findByLogin(String login) {
        if (login == null) return Optional.empty();
        Long id = LOGIN_INDEX.get(login);
        if (id == null) return Optional.empty();
        return Optional.ofNullable(USERS.get(id));
    }

    public Optional<User> findById(Long id) {
        return Optional.ofNullable(USERS.get(id));
    }

    public void clearAll() {
        USERS.clear();
        EMAIL_INDEX.clear();
        LOGIN_INDEX.clear();
        SEQ.set(1);
    }
}
