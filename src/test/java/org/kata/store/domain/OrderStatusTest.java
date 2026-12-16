package org.kata.store.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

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

    @ParameterizedTest
    @CsvSource({
            "DRAFT, PROCESSED",
            "PROCESSED, DISPATCHED",
            "DISPATCHED, DELIVERED"
    })
    void shouldChangeToTheNextStatus(OrderStatus current, OrderStatus target) {
        // Act
        OrderStatus newStatus = current.changeTo(target);

        // Assert
        assertEquals(target, newStatus);
    }

    @ParameterizedTest
    @CsvSource({
            "DRAFT, DISPATCHED",
            "DRAFT, DELIVERED",
            "PROCESSED, DELIVERED"
    })
    void shouldNotSkipAStatus(OrderStatus current, OrderStatus target) {
        // Act
        InvalidStatusTransitionException exception =
                assertThrows(InvalidStatusTransitionException.class, () -> current.changeTo(target));

        // Assert
        assertEquals("Cannot change order status from " + current + " to " + target, exception.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            "PROCESSED, DRAFT",
            "DISPATCHED, PROCESSED",
            "DISPATCHED, DRAFT",
            "PROCESSED, PROCESSED"
    })
    void shouldNotGoBackOrStayInTheSameStatus(OrderStatus current, OrderStatus target) {
        // Act
        InvalidStatusTransitionException exception =
                assertThrows(InvalidStatusTransitionException.class, () -> current.changeTo(target));

        // Assert
        assertEquals("Cannot change order status from " + current + " to " + target, exception.getMessage());
    }

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void shouldNotChangeADeliveredStatus(OrderStatus target) {
        // Act
        InvalidStatusTransitionException exception =
                assertThrows(InvalidStatusTransitionException.class, () -> OrderStatus.DELIVERED.changeTo(target));

        // Assert
        assertEquals("DELIVERED is the final status and cannot be changed", exception.getMessage());
    }
}
