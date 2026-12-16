package org.kata.store.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.kata.store.domain.InvalidPriceException;
import org.kata.store.domain.InvalidStatusTransitionException;
import org.kata.store.domain.Order;
import org.kata.store.domain.OrderStatus;
import org.kata.store.repository.OrderRepository;
import org.kata.store.repository.UserRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

    @Test
    void shouldCreateOrderInDraftForExistingUser() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(true);

        // Act
        Order order = orderService.createOrder(ORDER_ID, USER_ID, PRICE);

        // Assert
        assertAll(
                () -> assertEquals(ORDER_ID, order.id()),
                () -> assertEquals(USER_ID, order.userId()),
                () -> assertEquals(PRICE, order.price()),
                () -> assertEquals(OrderStatus.DRAFT, order.status())
        );
    }

    @Test
    void shouldSaveTheCreatedOrder() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(true);

        // Act
        Order order = orderService.createOrder(ORDER_ID, USER_ID, PRICE);

        // Assert
        verify(orderRepository).save(order);
    }

    @Test
    void shouldNotSaveOrderWhenUserDoesNotExist() {
        // Act
        assertThrows(UserNotFoundException.class, () -> orderService.createOrder(ORDER_ID, USER_ID, PRICE));

        // Assert
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldRejectOrderWithInvalidPriceWithoutSavingIt() {
        // Arrange
        when(userRepository.existsById(USER_ID)).thenReturn(true);

        // Act
        assertThrows(InvalidPriceException.class, () -> orderService.createOrder(ORDER_ID, USER_ID, BigDecimal.ZERO));

        // Assert
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldAdvanceOrderToTheNextStatus() {
        // Arrange
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(draftOrder()));

        // Act
        Order order = orderService.advanceOrder(ORDER_ID);

        // Assert
        assertEquals(OrderStatus.PROCESSED, order.status());
    }

    @Test
    void shouldSaveTheOrderAfterAdvancingIt() {
        // Arrange
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(draftOrder()));

        // Act
        Order order = orderService.advanceOrder(ORDER_ID);

        // Assert
        verify(orderRepository).save(order);
    }

    @Test
    void shouldRejectAdvancingAnUnknownOrder() {
        // Arrange
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        // Act
        OrderNotFoundException exception =
                assertThrows(OrderNotFoundException.class, () -> orderService.advanceOrder(ORDER_ID));

        // Assert
        assertEquals("Order with id 10 does not exist", exception.getMessage());
    }

    @Test
    void shouldChangeOrderStatusToTheNextOne() {
        // Arrange
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(draftOrder()));

        // Act
        Order order = orderService.changeOrderStatus(ORDER_ID, OrderStatus.PROCESSED);

        // Assert
        assertEquals(OrderStatus.PROCESSED, order.status());
    }

    @Test
    void shouldSaveTheOrderAfterChangingItsStatus() {
        // Arrange
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(draftOrder()));

        // Act
        Order order = orderService.changeOrderStatus(ORDER_ID, OrderStatus.PROCESSED);

        // Assert
        verify(orderRepository).save(order);
    }

    @Test
    void shouldRejectInvalidStatusTransitionWithoutSavingIt() {
        // Arrange
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(draftOrder()));

        // Act
        assertThrows(InvalidStatusTransitionException.class,
                () -> orderService.changeOrderStatus(ORDER_ID, OrderStatus.DISPATCHED));

        // Assert
        verify(orderRepository, never()).save(any());
    }

    private static Order draftOrder() {
        return new Order(ORDER_ID, USER_ID, PRICE);
    }
}
