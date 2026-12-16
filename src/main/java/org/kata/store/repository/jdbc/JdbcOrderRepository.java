package org.kata.store.repository.jdbc;

import org.kata.store.domain.Order;
import org.kata.store.repository.OrderRepository;

import java.util.Optional;

public class JdbcOrderRepository implements OrderRepository {

    public JdbcOrderRepository(String url, String user, String password) {
    }

    @Override
    public void save(Order order) {
    }

    @Override
    public Optional<Order> findById(long id) {
        return Optional.empty();
    }
}
