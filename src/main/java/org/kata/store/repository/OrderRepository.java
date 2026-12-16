package org.kata.store.repository;

import org.kata.store.domain.Order;

public interface OrderRepository {

    void save(Order order);
}
