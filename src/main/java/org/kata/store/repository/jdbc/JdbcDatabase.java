package org.kata.store.repository.jdbc;

import org.kata.store.repository.RepositoryException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Datos de conexión a la base de datos, compartidos por los repositorios JDBC.
 */
class JdbcDatabase {

    private final String url;
    private final String user;
    private final String password;

    JdbcDatabase(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    void createTable(String createTableSql, String tableName) {
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.execute(createTableSql);
        } catch (SQLException exception) {
            throw new RepositoryException("Could not create the " + tableName + " table", exception);
        }
    }
}
