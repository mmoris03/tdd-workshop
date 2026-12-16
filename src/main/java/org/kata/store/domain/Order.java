package org.kata.store.domain;

import java.math.BigDecimal;

public class Order {

    private final long id;
    private final long userId;
    private final BigDecimal price;
    private final OrderStatus status = OrderStatus.DRAFT;

    public Order(long id, long userId, BigDecimal price) {
        this.id = id;
        this.userId = userId;
        this.price = price;
    }

    public long id() {
        return id;
    }

    public long userId() {
        return userId;
    }

    public BigDecimal price() {
        return price;
    }

    public OrderStatus status() {
        return status;
    }
}
