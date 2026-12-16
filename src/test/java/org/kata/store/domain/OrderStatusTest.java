package org.kata.store.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @Test
    void shouldNotAdvanceFromDeliveredBecauseItIsTheFinalStatus() {
        // Act
        InvalidStatusTransitionException exception =
                assertThrows(InvalidStatusTransitionException.class, OrderStatus.DELIVERED::next);

        // Assert
        assertEquals("DELIVERED is the final status and cannot be changed", exception.getMessage());
    }
}
