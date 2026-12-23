package ru.jobplatform.auth;

import ru.jobplatform.domain.UserSession;

public class AuthenticationService {
    private final AuthenticationRepository repository;

    public AuthenticationService(AuthenticationRepository repository) { this.repository = repository; }

    public UserSession login(String email, String password) throws Exception {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Введите email и пароль.");
        }
        UserSession session = repository.login(email.trim(), password);
        if (session == null) throw new IllegalArgumentException("Неверный email или пароль.");
        return session;
    }

    public void registerCandidate(String fullName, String email, String password, String confirmation) throws Exception {
        if (fullName == null || fullName.trim().length() < 2) {
            throw new IllegalArgumentException("Укажите имя (минимум 2 символа).");
        }
        if (email == null || !email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Введите корректный email.");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Пароль должен содержать не менее 8 символов.");
        }
        if (!password.equals(confirmation)) {
            throw new IllegalArgumentException("Пароли не совпадают.");
        }
        repository.registerCandidate(fullName.trim(), email.trim().toLowerCase(), password);
    }
}
