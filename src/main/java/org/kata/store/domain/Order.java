package org.kata.store.domain;

import java.math.BigDecimal;

public class Order {

    private final long id;
    private final long userId;
    private final BigDecimal price;
    private OrderStatus status = OrderStatus.DRAFT;

    public Order(long id, long userId, BigDecimal price) {
        if (price == null) {
            throw new InvalidPriceException("Order price is required");
        }
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPriceException("Order price must be greater than 0");
        }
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

    public void advance() {
        status = status.next();
    }

    public void changeStatusTo(OrderStatus newStatus) {
        status = status.changeTo(newStatus);
    }
}
