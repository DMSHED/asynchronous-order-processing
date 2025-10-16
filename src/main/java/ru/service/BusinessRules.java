package ru.service;

import ru.model.Order;

public class BusinessRules {
    Order apply(Order order) {
        System.out.println("Applying business rules" + order.id());
        return order.processed();
    }
}
