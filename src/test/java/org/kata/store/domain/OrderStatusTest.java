package org.kata.store.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderStatusTest {

    @ParameterizedTest
    @CsvSource({
            "DRAFT, PROCESSED",
            "PROCESSED, DISPATCHED",
            "DISPATCHED, DELIVERED"
    })
    void shouldAdvanceToTheNextStatus(OrderStatus current, OrderStatus expectedNext) {
        // Act
        OrderStatus next = current.next();

        // Assert
        assertEquals(expectedNext, next);
    }
}
