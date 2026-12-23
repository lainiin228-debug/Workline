package ru.jobplatform.infrastructure.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Creates JDBC connections from environment configuration. */
public class ConnectionFactory {
    private final String url;
    private final String user;
    private final String password;

    public ConnectionFactory() {
        this.url = environment("DB_URL", "jdbc:postgresql://localhost:5432/job_platform");
        this.user = environment("DB_USER", "postgres");
        this.password = environment("DB_PASSWORD", "115599335577");
    }

    private String environment(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    public Connection open() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
