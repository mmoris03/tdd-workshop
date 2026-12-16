package org.kata.store.domain;

import java.math.BigDecimal;

public class Order {

    private final OrderStatus status = OrderStatus.DRAFT;

    public Order(long id, long userId, BigDecimal price) {
    }

    public long id() {
        return 0;
    }

    public long userId() {
        return 0;
    }

    public BigDecimal price() {
        return null;
    }

    public OrderStatus status() {
        return status;
    }
}
