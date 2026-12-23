package ru.jobplatform;

import ru.jobplatform.infrastructure.db.ConnectionFactory;
import ru.jobplatform.infrastructure.db.PasswordHasher;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

/** One-time local setup utility for creating or promoting a global administrator. */
public class AdminSetup {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminSetup().showForm());
    }

    private void showForm() {
        JTextField name = new JTextField("Администратор Workline", 24);
        JTextField email = new JTextField(24);
        JPasswordField password = new JPasswordField(24);
        JPasswordField confirmation = new JPasswordField(24);
        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.setBorder(new EmptyBorder(12, 16, 12, 16));
        addField(form, "Имя", name);
        addField(form, "Email администратора", email);
        addField(form, "Новый пароль (не менее 8 символов)", password);
        addField(form, "Повторите пароль", confirmation);

        int answer = JOptionPane.showConfirmDialog(null, form, "Создание администратора",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return;
        String plainPassword = new String(password.getPassword());
        if (email.getText().trim().isEmpty() || plainPassword.length() < 8) {
            showError("Укажите email и пароль минимум из 8 символов.");
            return;
        }
        if (!plainPassword.equals(new String(confirmation.getPassword()))) {
            showError("Пароли не совпадают.");
            return;
        }
        try {
            createOrPromoteAdmin(name.getText().trim(), email.getText().trim(), plainPassword);
            JOptionPane.showMessageDialog(null,
                    "Администратор создан или обновлён. Теперь войдите в приложение с этим email и паролем.",
                    "Готово", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception error) {
            showError("Не удалось создать администратора. Проверьте подключение и миграцию БД.\n" + error.getMessage());
        }
    }

    private void addField(JPanel form, String label, JComponent field) {
        form.add(new JLabel(label));
        form.add(field);
    }

    private void createOrPromoteAdmin(String fullName, String email, String password) throws SQLException {
        String normalizedEmail = email.toLowerCase();
        String passwordHash = PasswordHasher.hash(password);
        try (Connection connection = new ConnectionFactory().open()) {
            connection.setAutoCommit(false);
            try {
                long userId = findUserId(connection, normalizedEmail);
                if (userId == 0) {
                    userId = insertUser(connection, fullName, normalizedEmail, passwordHash);
                } else {
                    updateUser(connection, userId, fullName, passwordHash);
                }
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO hiring.platform_admins(user_id) VALUES (?) ON CONFLICT (user_id) DO NOTHING")) {
                    statement.setLong(1, userId);
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (SQLException | RuntimeException error) {
                connection.rollback();
                throw error;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private long findUserId(Connection connection, String email) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id FROM hiring.users WHERE lower(email) = lower(?)")) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getLong(1) : 0;
            }
        }
    }

    private long insertUser(Connection connection, String name, String email, String passwordHash) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO hiring.users(email, password_hash, full_name) VALUES (?, ?, ?) RETURNING id")) {
            statement.setString(1, email);
            statement.setString(2, passwordHash);
            statement.setString(3, name);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) throw new SQLException("Не удалось создать пользователя.");
                return result.getLong(1);
            }
        }
    }

    private void updateUser(Connection connection, long userId, String name, String passwordHash) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE hiring.users SET full_name = ?, password_hash = ?, is_active = true WHERE id = ?")) {
            statement.setString(1, name);
            statement.setString(2, passwordHash);
            statement.setLong(3, userId);
            statement.executeUpdate();
        }
    }

    private String describeError(Throwable error) {
        Throwable current = error;
        while (current != null) {
            if (current instanceof SQLException) {
                String state = ((SQLException) current).getSQLState();
                if ("28P01".equals(state) || (state != null && state.startsWith("28"))) {
                    return "Пароль PostgreSQL не задан или неверный. Задайте DB_PASSWORD в этом окне PowerShell и повторите запуск.";
                }
                if (state != null && state.startsWith("08")) {
                    return "Не удалось подключиться к PostgreSQL. Проверьте DB_URL, DB_USER и доступность сервера.";
                }
                if ("42P01".equals(state) || "3F000".equals(state)) {
                    return "Таблица администраторов не найдена. Сначала примените V2__platform_admins.sql.";
                }
                return "Ошибка БД (код " + state + "): " + current.getMessage();
            }
            current = current.getCause();
        }
        return "Не удалось создать администратора: " + error.getMessage();
    }
    private void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}

