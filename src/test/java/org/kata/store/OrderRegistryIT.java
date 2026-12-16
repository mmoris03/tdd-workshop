package org.kata.store;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.kata.store.domain.OrderStatus;
import org.kata.store.repository.InMemoryOrderRepository;
import org.kata.store.repository.InMemoryUserRepository;
import org.kata.store.repository.OrderRepository;
import org.kata.store.service.OrderService;
import org.kata.store.service.UserService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Prueba de integración: servicios y repositorios en memoria reales, sin mocks.
 */
class OrderRegistryIT {

    private static final long USER_ID = 1L;
    private static final long ORDER_ID = 10L;
    private static final BigDecimal PRICE = new BigDecimal("49.99");

    private OrderRepository orderRepository;
    private UserService userService;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        orderRepository = new InMemoryOrderRepository();
        userService = new UserService(userRepository);
        orderService = new OrderService(userRepository, orderRepository);
    }

    @Test
    void shouldTakeAnOrderOfARegisteredUserFromDraftToDelivered() {
        // Arrange
        userService.register(USER_ID, "Ana", "García Sánchez");
        orderService.createOrder(ORDER_ID, USER_ID, PRICE);

        // Act
        orderService.advanceOrder(ORDER_ID);
        orderService.advanceOrder(ORDER_ID);
        orderService.advanceOrder(ORDER_ID);

        // Assert
        assertEquals(OrderStatus.DELIVERED, orderRepository.findById(ORDER_ID).orElseThrow().status());
    }
}
