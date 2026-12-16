package org.kata.store.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderTest {

    private static final long ORDER_ID = 10L;
    private static final long USER_ID = 1L;
    private static final BigDecimal PRICE = new BigDecimal("49.99");

    @Test
    void shouldStartInDraftStatus() {
        // Act
        Order order = new Order(ORDER_ID, USER_ID, PRICE);

        // Assert
        assertEquals(OrderStatus.DRAFT, order.status());
    }

    @Test
    void shouldKeepOrderIdUserIdAndPrice() {
        // Act
        Order order = new Order(ORDER_ID, USER_ID, PRICE);

        // Assert
        assertAll(
                () -> assertEquals(ORDER_ID, order.id()),
                () -> assertEquals(USER_ID, order.userId()),
                () -> assertEquals(PRICE, order.price())
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-0.01", "-1", "-100.50"})
    void shouldRejectPriceLowerOrEqualThanZero(BigDecimal invalidPrice) {
        // Act
        InvalidPriceException exception =
                assertThrows(InvalidPriceException.class, () -> new Order(ORDER_ID, USER_ID, invalidPrice));

        // Assert
        assertEquals("Order price must be greater than 0", exception.getMessage());
    }

    @Test
    void shouldRejectNullPrice() {
        // Act
        InvalidPriceException exception =
                assertThrows(InvalidPriceException.class, () -> new Order(ORDER_ID, USER_ID, null));

        // Assert
        assertEquals("Order price is required", exception.getMessage());
    }

    @Test
    void shouldAcceptTheSmallestPositivePrice() {
        // Arrange
        BigDecimal oneCent = new BigDecimal("0.01");

        // Act
        Order order = new Order(ORDER_ID, USER_ID, oneCent);

        // Assert
        assertEquals(oneCent, order.price());
    }

    @Test
    void shouldMoveFromDraftToProcessedWhenAdvanced() {
        // Arrange
        Order order = new Order(ORDER_ID, USER_ID, PRICE);

        // Act
        order.advance();

        // Assert
        assertEquals(OrderStatus.PROCESSED, order.status());
    }

    @Test
    void shouldChangeStatusToTheNextOne() {
        // Arrange
        Order order = new Order(ORDER_ID, USER_ID, PRICE);

        // Act
        order.changeStatusTo(OrderStatus.PROCESSED);

        // Assert
        assertEquals(OrderStatus.PROCESSED, order.status());
    }
}
