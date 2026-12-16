package org.kata.store.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
