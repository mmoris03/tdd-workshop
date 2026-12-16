package org.kata.store.domain;

/**
 * Estados por los que pasa un pedido, en este orden: DRAFT -> PROCESSED -> DISPATCHED -> DELIVERED.
 * Un pedido solo puede avanzar al estado siguiente y DELIVERED es el estado final.
 */
public enum OrderStatus {
    DRAFT,
    PROCESSED,
    DISPATCHED,
    DELIVERED;

    private static final String FINAL_STATUS_MESSAGE = "%s is the final status and cannot be changed";
    private static final String INVALID_TRANSITION_MESSAGE = "Cannot change order status from %s to %s";

    public OrderStatus next() {
        if (isFinal()) {
            throw new InvalidStatusTransitionException(FINAL_STATUS_MESSAGE.formatted(this));
        }
        return values()[ordinal() + 1];
    }

    public OrderStatus changeTo(OrderStatus target) {
        if (target != next()) {
            throw new InvalidStatusTransitionException(INVALID_TRANSITION_MESSAGE.formatted(this, target));
        }
        return target;
    }

    private boolean isFinal() {
        return this == DELIVERED;
    }
}
