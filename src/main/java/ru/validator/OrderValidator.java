package ru.validator;

import ru.model.Order;

public class OrderValidator {
    public Order validate(Order order) {
        var errors = new StringBuilder();
        if (order.id() == null || order.id().isBlank()) errors.append("ID required; ");
        if (order.userId() == null || order.userId().isBlank()) errors.append("UserId required; ");
        if (order.bookId() == null || order.bookId().isBlank()) errors.append("BookId required; ");
        if (order.email() == null || !order.email().contains("@")) errors.append("Valid email required; ");

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(errors.toString().trim());
        }
        return order.withStatus("VALIDATED");
    }
}
