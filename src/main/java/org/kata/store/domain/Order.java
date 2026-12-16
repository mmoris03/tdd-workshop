package org.kata.store.domain;

import java.math.BigDecimal;

public class Order {

    private final OrderStatus status = OrderStatus.DRAFT;

    public Order(long id, long userId, BigDecimal price) {
    }

    public OrderStatus status() {
        return status;
    }
}
