package org.kata.store.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final long ORDER_ID = 10L;
    private static final long USER_ID = 1L;
    private static final BigDecimal PRICE = new BigDecimal("49.99");

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderRepository orderRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(userRepository, orderRepository);
    }

    @Test
    void shouldRejectOrderForUnknownUser() {
        // Act
        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> orderService.createOrder(ORDER_ID, USER_ID, PRICE));

        // Assert
        assertEquals("User with id 1 does not exist", exception.getMessage());
    }
}
