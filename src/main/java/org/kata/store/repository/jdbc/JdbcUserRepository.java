package org.kata.store.repository.jdbc;

import org.kata.store.domain.User;
import org.kata.store.repository.RepositoryException;
import org.kata.store.repository.UserRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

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

    private final String url;
    private final String user;
    private final String password;

    public JdbcUserRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.execute(CREATE_TABLE);
        } catch (SQLException exception) {
            throw new RepositoryException("Could not create the users table", exception);
        }
    }

    @Override
    public void save(User userToSave) {
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(UPSERT)) {
            statement.setLong(1, userToSave.id());
            statement.setString(2, userToSave.name());
            statement.setString(3, userToSave.surname());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RepositoryException("Could not save user " + userToSave.id(), exception);
        }
    }

    @Override
    public boolean existsById(long id) {
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(EXISTS)) {
            statement.setLong(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        } catch (SQLException exception) {
            throw new RepositoryException("Could not check user " + id, exception);
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
