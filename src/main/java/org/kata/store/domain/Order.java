package org.kata.store.domain;

import java.math.BigDecimal;

/**
 * Pedido de la tienda. Empieza en DRAFT, su precio tiene que ser mayor que 0 y solo avanza al estado
 * siguiente, según la regla de {@link OrderStatus}.
 */
public class Order {

    private static final String PRICE_REQUIRED_MESSAGE = "Order price is required";
    private static final String NON_POSITIVE_PRICE_MESSAGE = "Order price must be greater than 0";

    private final long id;
    private final long userId;
    private final BigDecimal price;
    private OrderStatus status;

    public Order(long id, long userId, BigDecimal price) {
        this(id, userId, price, OrderStatus.DRAFT);
    }

    private Order(long id, long userId, BigDecimal price, OrderStatus status) {
        validatePrice(price);
        this.id = id;
        this.userId = userId;
        this.price = price;
        this.status = status;
    }

    public static Order restore(long id, long userId, BigDecimal price, OrderStatus status) {
        return new Order(id, userId, price, status);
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

    private static void validatePrice(BigDecimal price) {
        if (price == null) {
            throw new InvalidPriceException(PRICE_REQUIRED_MESSAGE);
        }
        if (price.signum() <= 0) {
            throw new InvalidPriceException(NON_POSITIVE_PRICE_MESSAGE);
        }
    }
}
