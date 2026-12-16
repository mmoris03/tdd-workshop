package org.kata.store.repository.jdbc;

import org.kata.store.domain.User;
import org.kata.store.repository.RepositoryException;
import org.kata.store.repository.UserRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcUserRepository implements UserRepository {

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS users (
                id BIGINT PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                surname VARCHAR(100) NOT NULL
            )""";
    private static final String UPSERT = """
            INSERT INTO users (id, name, surname) VALUES (?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, surname = EXCLUDED.surname""";
    private static final String EXISTS = "SELECT 1 FROM users WHERE id = ?";

    private final JdbcDatabase database;

    public JdbcUserRepository(String url, String user, String password) {
        database = new JdbcDatabase(url, user, password);
        database.createTable(CREATE_TABLE, "users");
    }

    @Override
    public void save(User user) {
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(UPSERT)) {
            statement.setLong(1, user.id());
            statement.setString(2, user.name());
            statement.setString(3, user.surname());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RepositoryException("Could not save user " + user.id(), exception);
        }
    }

    @Override
    public boolean existsById(long id) {
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(EXISTS)) {
            statement.setLong(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        } catch (SQLException exception) {
            throw new RepositoryException("Could not check user " + id, exception);
        }
    }
}
