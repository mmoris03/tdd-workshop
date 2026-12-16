package org.kata.store.repository.jdbc;

import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.RepositoryException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class JdbcOrderRepository implements OrderRepository {

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS orders (
                id BIGINT PRIMARY KEY,
                user_id BIGINT NOT NULL,
                price NUMERIC(12, 2) NOT NULL,
                status VARCHAR(20) NOT NULL
            )""";
    private static final String UPSERT = """
            INSERT INTO orders (id, user_id, price, status) VALUES (?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET user_id = EXCLUDED.user_id, price = EXCLUDED.price,
            status = EXCLUDED.status""";
    private static final String FIND_BY_ID = "SELECT user_id, price, status FROM orders WHERE id = ?";

    private final JdbcDatabase database;

    public JdbcOrderRepository(String url, String user, String password) {
        database = new JdbcDatabase(url, user, password);
        database.createTable(CREATE_TABLE, "orders");
    }

    @Override
    public void save(Order order) {
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(UPSERT)) {
            statement.setLong(1, order.id());
            statement.setLong(2, order.userId());
            statement.setBigDecimal(3, order.price());
            statement.setString(4, order.status().name());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new RepositoryException("Could not save order " + order.id(), exception);
        }
    }

    @Override
    public Optional<Order> findById(long id) {
        try (Connection connection = database.connect();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_ID)) {
            statement.setLong(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return Optional.empty();
                }
                return Optional.of(Order.restore(id, rows.getLong("user_id"), rows.getBigDecimal("price"),
                        OrderStatus.valueOf(rows.getString("status"))));
            }
        } catch (SQLException exception) {
            throw new RepositoryException("Could not find order " + id, exception);
        }
    }
}
