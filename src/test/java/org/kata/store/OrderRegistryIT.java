package org.kata.store;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.kata.store.domain.InvalidStatusTransitionException;
import org.kata.store.domain.OrderStatus;
import org.kata.store.repository.InMemoryOrderRepository;
import org.kata.store.repository.InMemoryUserRepository;
import org.kata.store.repository.OrderRepository;
import org.kata.store.service.OrderService;
import org.kata.store.service.UserAlreadyExistsException;
import org.kata.store.service.UserNotFoundException;
import org.kata.store.service.UserService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void shouldNotRegisterTheSameUserTwice() {
        // Arrange
        userService.register(USER_ID, "Ana", "García Sánchez");

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> userService.register(USER_ID, "Luis", "Pérez"));
    }

    @Test
    void shouldNotStoreAnOrderOfAUserThatWasNeverRegistered() {
        // Act
        assertThrows(UserNotFoundException.class, () -> orderService.createOrder(ORDER_ID, USER_ID, PRICE));

        // Assert
        assertTrue(orderRepository.findById(ORDER_ID).isEmpty());
    }

    @Test
    void shouldKeepADeliveredOrderDelivered() {
        // Arrange
        userService.register(USER_ID, "Ana", "García Sánchez");
        orderService.createOrder(ORDER_ID, USER_ID, PRICE);
        orderService.changeOrderStatus(ORDER_ID, OrderStatus.PROCESSED);
        orderService.changeOrderStatus(ORDER_ID, OrderStatus.DISPATCHED);
        orderService.changeOrderStatus(ORDER_ID, OrderStatus.DELIVERED);

        // Act
        assertThrows(InvalidStatusTransitionException.class, () -> orderService.advanceOrder(ORDER_ID));

        // Assert
        assertEquals(OrderStatus.DELIVERED, orderRepository.findById(ORDER_ID).orElseThrow().status());
    }
}
