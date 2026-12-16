package org.kata.store.service;

import org.kata.store.domain.Order;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;

import java.math.BigDecimal;

public class OrderService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public OrderService(UserRepository userRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    public Order createOrder(long orderId, long userId, BigDecimal price) {
        return null;
    }
}
