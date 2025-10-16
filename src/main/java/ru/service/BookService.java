package ru.service;

import ru.model.Order;

import java.util.Random;
import java.util.concurrent.CompletableFuture;

public class BookService {
    private final Random random = new Random();

    CompletableFuture<Order> enrich(Order order) {
        if (random.nextDouble() < 0.15) {
            return CompletableFuture.failedFuture(new RuntimeException("Book service timeout"));
        }
        return CompletableFuture.completedFuture(order.enriched("Book Title", 299.99));
    }
}
