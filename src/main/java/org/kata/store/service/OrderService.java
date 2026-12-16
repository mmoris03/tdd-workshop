package org.kata.store.service;

import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;

import java.math.BigDecimal;

/**
 * Registro de pedidos: crea pedidos para usuarios existentes y los hace avanzar por sus estados.
 */
public class OrderService {

    private static final String USER_NOT_FOUND_MESSAGE = "User with id %d does not exist";
    private static final String ORDER_NOT_FOUND_MESSAGE = "Order with id %d does not exist";

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public OrderService(UserRepository userRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    public Order createOrder(long orderId, long userId, BigDecimal price) {
        ensureUserExists(userId);
        Order order = new Order(orderId, userId, price);
        orderRepository.save(order);
        return order;
    }

    public Order advanceOrder(long orderId) {
        Order order = findOrder(orderId);
        order.advance();
        orderRepository.save(order);
        return order;
    }

    public Order changeOrderStatus(long orderId, OrderStatus newStatus) {
        Order order = findOrder(orderId);
        order.changeStatusTo(newStatus);
        orderRepository.save(order);
        return order;
    }

    private void ensureUserExists(long userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(USER_NOT_FOUND_MESSAGE.formatted(userId));
        }
    }

    private Order findOrder(long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(ORDER_NOT_FOUND_MESSAGE.formatted(orderId)));
    }
}
