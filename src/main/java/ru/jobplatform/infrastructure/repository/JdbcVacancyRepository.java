package ru.jobplatform.infrastructure.repository;

import ru.jobplatform.application.VacancyRepository;
import ru.jobplatform.domain.Company;
import ru.jobplatform.domain.Vacancy;
import ru.jobplatform.domain.VacancyDraft;
import ru.jobplatform.infrastructure.db.ConnectionFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcVacancyRepository implements VacancyRepository {
    private static final String SELECT_VACANCIES =
            "SELECT v.id, v.company_id, c.name, v.title, v.employment_type, v.work_format, " +
            "v.city, v.salary_min, v.salary_max, v.currency_code, v.status, v.published_at " +
            "FROM hiring.vacancies v JOIN hiring.companies c ON c.id = v.company_id ";

    private final ConnectionFactory connections;

    public JdbcVacancyRepository(ConnectionFactory connections) { this.connections = connections; }

    @Override public List<Vacancy> search(String query, boolean publishedOnly) throws SQLException {
        String sql = SELECT_VACANCIES +
                "WHERE (? = false OR v.status = 'published') " +
                "AND (? = '' OR v.title ILIKE ? OR c.name ILIKE ? OR COALESCE(v.city, '') ILIKE ?) " +
                "ORDER BY v.updated_at DESC LIMIT 500";
        String pattern = "%" + query + "%";
        List<Vacancy> vacancies = new ArrayList<Vacancy>();
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, publishedOnly);
            statement.setString(2, query);
            statement.setString(3, pattern);
            statement.setString(4, pattern);
            statement.setString(5, pattern);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) vacancies.add(map(result));
            }
        }
        return vacancies;
    }
    @Override public List<Company> findCompanies() throws SQLException {
        List<Company> companies = new ArrayList<Company>();
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id, name FROM hiring.companies ORDER BY name");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) companies.add(new Company(result.getLong(1), result.getString(2)));
        }
        return companies;
    }

    @Override public void create(VacancyDraft draft) throws SQLException {
        String sql = "INSERT INTO hiring.vacancies(company_id, title, description, employment_type, " +
                "work_format, city, salary_min, salary_max, currency_code, status, published_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CASE WHEN ? = 'published' THEN now() ELSE NULL END)";
        try (Connection connection = connections.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            bindDraft(statement, draft);
            statement.setString(11, draft.status);
            statement.executeUpdate();
        }
    }

    @Override public void update(long id, VacancyDraft draft) throws SQLException {
        String sql = "UPDATE hiring.vacancies SET company_id=?, title=?, description=?, employment_type=?, " +
                "work_format=?, city=?, salary_min=?, salary_max=?, currency_code=?, status=?, " +
                "published_at=CASE WHEN ?='published' AND published_at IS NULL THEN now() " +
                "WHEN ?<>'published' THEN NULL ELSE published_at END WHERE id=?";
        try (Connection connection = connections.open(); PreparedStatement statement = connection.prepareStatement(sql)) {
            bindDraft(statement, draft);
            statement.setString(11, draft.status);
            statement.setString(12, draft.status);
            statement.setLong(13, id);
            if (statement.executeUpdate() == 0) throw new SQLException("Вакансия уже удалена или не найдена.");
        }
    }

    private void bindDraft(PreparedStatement statement, VacancyDraft draft) throws SQLException {
        statement.setLong(1, draft.companyId);
        statement.setString(2, draft.title);
        statement.setString(3, draft.description);
        statement.setString(4, draft.employmentType);
        statement.setString(5, draft.workFormat);
        statement.setString(6, draft.city);
        statement.setBigDecimal(7, draft.salaryMin);
        statement.setBigDecimal(8, draft.salaryMax);
        statement.setString(9, draft.currency);
        statement.setString(10, draft.status);
    }

    @Override public void delete(long id) throws SQLException {
        try (Connection connection = connections.open();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM hiring.vacancies WHERE id = ?")) {
            statement.setLong(1, id);
            if (statement.executeUpdate() == 0) throw new SQLException("Вакансия не найдена.");
        }
    }

    private Vacancy map(ResultSet result) throws SQLException {
        Timestamp published = result.getTimestamp("published_at");
        return new Vacancy(
                result.getLong("id"), result.getLong("company_id"), result.getString("name"),
                result.getString("title"), result.getString("employment_type"), result.getString("work_format"),
                result.getString("city"), result.getBigDecimal("salary_min"), result.getBigDecimal("salary_max"),
                result.getString("currency_code"), result.getString("status"),
                published == null ? null : published.toInstant().atOffset(java.time.ZoneOffset.UTC));
    }
}


