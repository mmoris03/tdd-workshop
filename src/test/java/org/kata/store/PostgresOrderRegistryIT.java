package org.kata.store;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.RepositoryException;
import org.kata.store.repository.UserRepository;
import org.kata.store.repository.jdbc.JdbcOrderRepository;
import org.kata.store.repository.jdbc.JdbcUserRepository;
import org.kata.store.service.OrderService;
import org.kata.store.service.UserAlreadyExistsException;
import org.kata.store.service.UserService;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Prueba de integración con un PostgreSQL real levantado en Docker por Testcontainers.
 * El contenedor se comparte entre los tests de la clase, así que cada test usa sus propios ids.
 * Si no hay Docker disponible, los tests se omiten en lugar de fallar.
 */
@Testcontainers(disabledWithoutDocker = true)
class PostgresOrderRegistryIT {

    private static final BigDecimal PRICE = new BigDecimal("49.99");

    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16");

    private OrderRepository orderRepository;
    private UserService userService;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        UserRepository userRepository =
                new JdbcUserRepository(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
        orderRepository =
                new JdbcOrderRepository(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
        userService = new UserService(userRepository);
        orderService = new OrderService(userRepository, orderRepository);
    }

    @Test
    void shouldStoreAnOrderInPostgresFromDraftToDelivered() {
        // Arrange
        userService.register(1L, "Ana", "García Sánchez");
        orderService.createOrder(10L, 1L, PRICE);

        // Act
        orderService.advanceOrder(10L);
        orderService.advanceOrder(10L);
        orderService.advanceOrder(10L);

        // Assert
        Order storedOrder = orderRepository.findById(10L).orElseThrow();
        assertAll(
                () -> assertEquals(1L, storedOrder.userId()),
                () -> assertEquals(PRICE, storedOrder.price()),
                () -> assertEquals(OrderStatus.DELIVERED, storedOrder.status())
        );
    }

    @Test
    void shouldNotRegisterTheSameUserTwiceInPostgres() {
        // Arrange
        userService.register(2L, "Luis", "Pérez");

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> userService.register(2L, "Luis", "Pérez"));
    }

    @Test
    void shouldNotFindAnOrderThatWasNeverStored() {
        // Act
        Optional<Order> order = orderRepository.findById(999L);

        // Assert
        assertTrue(order.isEmpty());
    }

    @Test
    void shouldReportADatabaseThatCannotBeReached() {
        // Act
        RepositoryException exception = assertThrows(RepositoryException.class,
                () -> new JdbcUserRepository("jdbc:postgresql://localhost:1/store", "unknown", "unknown"));

        // Assert
        assertEquals("Could not create the users table", exception.getMessage());
    }
}
