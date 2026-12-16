package org.kata.store.repository;

import org.kata.store.domain.Order;

import java.util.Optional;

public class InMemoryOrderRepository implements OrderRepository {

    @Override
    public void save(Order order) {
    }

    @Override
    public Optional<Order> findById(long id) {
        return Optional.empty();
    }
}
