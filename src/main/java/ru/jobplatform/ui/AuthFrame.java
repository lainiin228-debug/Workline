package ru.jobplatform.ui;

import ru.jobplatform.auth.AuthenticationService;
import ru.jobplatform.domain.UserSession;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.Consumer;
import java.sql.SQLException;

public class AuthFrame extends JFrame {
    private final AuthenticationService authentication;
    private final Consumer<UserSession> onAuthenticated;
    private final JTextField loginEmail = new JTextField(24);
    private final JPasswordField loginPassword = new JPasswordField(24);
    private final JTextField registerName = new JTextField(24);
    private final JTextField registerEmail = new JTextField(24);
    private final JPasswordField registerPassword = new JPasswordField(24);
    private final JPasswordField registerConfirmation = new JPasswordField(24);
    private final JLabel message = new JLabel(" ");
    private final JButton loginButton = AppStyle.button("Войти", true);
    private final JButton registerButton = AppStyle.button("Создать аккаунт", true);

    public AuthFrame(AuthenticationService authentication, Consumer<UserSession> onAuthenticated) {
        super("Workline • Вход");
        this.authentication = authentication;
        this.onAuthenticated = onAuthenticated;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(520, 500);
        setResizable(false);
        setLocationRelativeTo(null);
        getContentPane().setBackground(AppStyle.BACKGROUND);
        add(createContent());
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(AppStyle.BACKGROUND);
        content.setBorder(new EmptyBorder(26, 32, 24, 32));

        JLabel title = AppStyle.heading("Workline");
        JLabel subtitle = new JLabel("Войдите или создайте аккаунт кандидата");
        subtitle.setFont(AppStyle.BODY);
        subtitle.setForeground(AppStyle.MUTED);
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);
        content.add(heading, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(AppStyle.BODY);
        tabs.addTab("Вход", loginForm());
        tabs.addTab("Регистрация", registrationForm());
        content.add(tabs, BorderLayout.CENTER);
        message.setFont(AppStyle.BODY);
        message.setForeground(AppStyle.MUTED);
        content.add(message, BorderLayout.SOUTH);
        return content;
    }

    private JPanel loginForm() {
        JPanel form = formPanel();
        addField(form, "Email", loginEmail);
        addField(form, "Пароль", loginPassword);
        form.add(loginButton);
        loginButton.addActionListener(event -> login());
        loginPassword.addActionListener(event -> login());
        return form;
    }

    private JPanel registrationForm() {
        JPanel form = formPanel();
        addField(form, "Имя и фамилия", registerName);
        addField(form, "Email", registerEmail);
        addField(form, "Пароль (не менее 8 символов)", registerPassword);
        addField(form, "Повторите пароль", registerConfirmation);
        form.add(registerButton);
        registerButton.addActionListener(event -> register());
        registerConfirmation.addActionListener(event -> register());
        return form;
    }

    private JPanel formPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.setBackground(AppStyle.SURFACE);
        panel.setBorder(new EmptyBorder(20, 22, 20, 22));
        return panel;
    }

    private void addField(JPanel form, String label, JComponent field) {
        JLabel caption = new JLabel(label);
        caption.setFont(AppStyle.LABEL);
        caption.setForeground(AppStyle.INK);
        form.add(caption);
        form.add(field);
    }

    private void login() {
        setBusy(true, "Проверяю данные…");
        String email = loginEmail.getText();
        String password = new String(loginPassword.getPassword());
        new DbTask<UserSession>("login", () -> authentication.login(email, password), new DbTask.Callback<UserSession>() {
            @Override public void success(UserSession session) { authenticated(session); }
            @Override public void failure(Exception error) { setBusy(false, error.getMessage()); }
        }).start();
    }

    private void register() {
        setBusy(true, "Создаю аккаунт…");
        String fullName = registerName.getText();
        String email = registerEmail.getText();
        String password = new String(registerPassword.getPassword());
        String confirmation = new String(registerConfirmation.getPassword());
        new DbTask<UserSession>("register-candidate", () -> {
            authentication.registerCandidate(fullName, email, password, confirmation);
            return authentication.login(email, password);
        }, new DbTask.Callback<UserSession>() {
            @Override public void success(UserSession session) { authenticated(session); }
            @Override public void failure(Exception error) {
                setBusy(false, readableError(error));
            }
        }).start();
    }

    private String readableError(Exception error) {
        Throwable current = error;
        while (current != null) {
            if (current instanceof SQLException) {
                SQLException sqlError = (SQLException) current;
                String state = sqlError.getSQLState();
                if (state != null && state.startsWith("28")) {
                    return "PostgreSQL отклонил пароль для пользователя базы данных. Проверьте DB_USER и DB_PASSWORD.";
                }
                if (state != null && state.startsWith("08")) {
                    return "Не удалось подключиться к PostgreSQL. Проверьте, что сервер запущен, и проверьте DB_URL.";
                }
                if ("3D000".equals(state)) {
                    return "База job_platform не найдена. Создайте её и примените schema.sql.";
                }
                if ("3F000".equals(state) || "42P01".equals(state)) {
                    return "Таблицы приложения не найдены. Примените schema.sql к базе job_platform.";
                }
                if ("23505".equals(state)) {
                    return "Аккаунт с таким email уже существует.";
                }
                return "Ошибка PostgreSQL (код " + (state == null ? "неизвестен" : state) + "). Проверьте настройки базы.";
            }
            current = current.getCause();
        }
        String message = error.getMessage();
        return message == null || message.trim().isEmpty() ? "Не удалось выполнить операцию." : message;
    }
    private void setBusy(boolean busy, String text) {
        loginButton.setEnabled(!busy);
        registerButton.setEnabled(!busy);
        message.setText(text == null ? "Не удалось выполнить операцию." : text);
    }

    private void authenticated(UserSession session) {
        dispose();
        onAuthenticated.accept(session);
    }
}

