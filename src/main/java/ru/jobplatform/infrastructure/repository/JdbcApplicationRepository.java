package ru.jobplatform.infrastructure.repository;

import ru.jobplatform.application.ApplicationRepository;
import ru.jobplatform.domain.ApplicationRecord;
import ru.jobplatform.infrastructure.db.ConnectionFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcApplicationRepository implements ApplicationRepository {
    private final ConnectionFactory connections;

    public JdbcApplicationRepository(ConnectionFactory connections) { this.connections = connections; }

    @Override public List<ApplicationRecord> findAll() throws SQLException {
        String sql = "SELECT a.id, v.title, u.full_name, u.email, a.status, " +
                "to_char(a.applied_at, 'DD.MM.YYYY HH24:MI') " +
                "FROM hiring.applications a " +
                "JOIN hiring.vacancies v ON v.id = a.vacancy_id " +
                "JOIN hiring.users u ON u.id = a.candidate_id " +
                "ORDER BY a.applied_at DESC LIMIT 1000";
        List<ApplicationRecord> applications = new ArrayList<ApplicationRecord>();
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                applications.add(new ApplicationRecord(
                        result.getLong(1), result.getString(2), result.getString(3),
                        result.getString(4), result.getString(5), result.getString(6)));
            }
        }
        return applications;
    }

    @Override public void changeStatus(long id, String status) throws SQLException {
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE hiring.applications SET status = ? WHERE id = ?")) {
            statement.setString(1, status);
            statement.setLong(2, id);
            if (statement.executeUpdate() == 0) throw new SQLException("Отклик не найден.");
        }
    }
    @Override public void submit(long vacancyId, long candidateId, String coverLetter) throws SQLException {
        String createProfile = "INSERT INTO hiring.candidate_profiles(user_id) VALUES (?) ON CONFLICT (user_id) DO NOTHING";
        String createApplication = "INSERT INTO hiring.applications(vacancy_id, candidate_id, cover_letter) " +
                "SELECT v.id, ?, ? FROM hiring.vacancies v " +
                "WHERE v.id = ? AND v.status = 'published' " +
                "AND (v.expires_at IS NULL OR v.expires_at > now())";
        try (Connection connection = connections.open()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement profile = connection.prepareStatement(createProfile)) {
                    profile.setLong(1, candidateId);
                    profile.executeUpdate();
                }
                try (PreparedStatement application = connection.prepareStatement(createApplication)) {
                    application.setLong(1, candidateId);
                    application.setString(2, coverLetter);
                    application.setLong(3, vacancyId);
                    if (application.executeUpdate() == 0) {
                        throw new SQLException("Вакансия не найдена, закрыта или срок её публикации истёк.");
                    }
                }
                connection.commit();
            } catch (SQLException error) {
                connection.rollback();
                if ("23505".equals(error.getSQLState())) {
                    throw new SQLException("Вы уже откликнулись на эту вакансию.", error);
                }
                throw error;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }
}
