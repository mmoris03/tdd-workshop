package org.kata.store.service;

import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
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
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("User with id " + userId + " does not exist");
        }
        Order order = new Order(orderId, userId, price);
        orderRepository.save(order);
        return order;
    }

    public Order advanceOrder(long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order with id " + orderId + " does not exist"));
        order.advance();
        orderRepository.save(order);
        return order;
    }

    public Order changeOrderStatus(long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order with id " + orderId + " does not exist"));
        order.changeStatusTo(newStatus);
        orderRepository.save(order);
        return order;
    }
}
