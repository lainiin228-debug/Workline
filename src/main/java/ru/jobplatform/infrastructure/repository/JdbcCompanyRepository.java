package ru.jobplatform.infrastructure.repository;

import ru.jobplatform.application.CompanyRepository;
import ru.jobplatform.domain.Company;
import ru.jobplatform.infrastructure.db.ConnectionFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcCompanyRepository implements CompanyRepository {
    private final ConnectionFactory connections;

    public JdbcCompanyRepository(ConnectionFactory connections) { this.connections = connections; }

    @Override public List<Company> findAll() throws SQLException {
        List<Company> companies = new ArrayList<Company>();
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id, name FROM hiring.companies ORDER BY name");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) companies.add(new Company(result.getLong("id"), result.getString("name")));
        }
        return companies;
    }

    @Override public void create(String name, String city, String industry) throws SQLException {
        String sql = "INSERT INTO hiring.companies(name, city, industry) VALUES (?, ?, ?)";
        try (Connection connection = connections.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, city);
            statement.setString(3, industry);
            statement.executeUpdate();
        }
    }

    @Override public void update(long id, String name, String city, String industry) throws SQLException {
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE hiring.companies SET name = ? WHERE id = ?")) {
            statement.setString(1, name);
            statement.setLong(2, id);
            if (statement.executeUpdate() == 0) throw new SQLException("Компания не найдена.");
        }
    }

    @Override public void delete(long id) throws SQLException {
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM hiring.companies WHERE id = ?")) {
            statement.setLong(1, id);
            if (statement.executeUpdate() == 0) throw new SQLException("Компания не найдена.");
        }
    }
}
