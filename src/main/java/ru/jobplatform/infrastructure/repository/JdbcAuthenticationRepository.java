package ru.jobplatform.infrastructure.repository;

import ru.jobplatform.auth.AuthenticationRepository;
import ru.jobplatform.domain.UserSession;
import ru.jobplatform.infrastructure.db.ConnectionFactory;
import ru.jobplatform.infrastructure.db.PasswordHasher;
import java.sql.*;

public class JdbcAuthenticationRepository implements AuthenticationRepository {
    private final ConnectionFactory connections;

    public JdbcAuthenticationRepository(ConnectionFactory connections) { this.connections = connections; }

    @Override public UserSession login(String email, String password) throws SQLException {
        String sql = "SELECT u.id, u.full_name, u.email, u.password_hash, u.is_active, " +
                "EXISTS (SELECT 1 FROM hiring.candidate_profiles cp WHERE cp.user_id = u.id) AS is_candidate, " +
                "EXISTS (SELECT 1 FROM hiring.company_members cm WHERE cm.user_id = u.id) AS is_recruiter, " +
                "EXISTS (SELECT 1 FROM hiring.platform_admins pa WHERE pa.user_id = u.id) AS is_admin " +
                "FROM hiring.users u WHERE lower(u.email) = lower(?)";
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next() || !result.getBoolean("is_active")) return null;
                String hash = result.getString("password_hash");
                if (hash == null || !PasswordHasher.verify(password, hash)) return null;
                return new UserSession(result.getLong("id"), result.getString("full_name"),
                        result.getString("email"), result.getBoolean("is_candidate"),
                        result.getBoolean("is_recruiter"), result.getBoolean("is_admin"));
            }
        }
    }

    @Override public void registerCandidate(String fullName, String email, String password) throws SQLException {
        String createUser = "INSERT INTO hiring.users(email, password_hash, full_name) VALUES (?, ?, ?) RETURNING id";
        try (Connection connection = connections.open()) {
            connection.setAutoCommit(false);
            try (PreparedStatement userStatement = connection.prepareStatement(createUser)) {
                userStatement.setString(1, email);
                userStatement.setString(2, PasswordHasher.hash(password));
                userStatement.setString(3, fullName);
                long userId;
                try (ResultSet result = userStatement.executeQuery()) {
                    if (!result.next()) throw new SQLException("Не удалось создать пользователя.");
                    userId = result.getLong(1);
                }
                try (PreparedStatement profileStatement = connection.prepareStatement(
                        "INSERT INTO hiring.candidate_profiles(user_id) VALUES (?)")) {
                    profileStatement.setLong(1, userId);
                    profileStatement.executeUpdate();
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
}
