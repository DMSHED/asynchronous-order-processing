package ru.service;

import ru.model.Order;
import ru.validator.OrderValidator;

import java.util.concurrent.CompletableFuture;

public class OrderPipeline {
    private final OrderValidator validator = new OrderValidator();
    private final BookService bookService = new BookService();
    private final BusinessRules rules = new BusinessRules();
    private final RateLimiter rateLimiter;

    public OrderPipeline(RateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    public CompletableFuture<Order> process(Order order) {
        return CompletableFuture.completedFuture(order)
                .thenApply(o -> {
                    try {
                        rateLimiter.acquire();
                        return validator.validate(o);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                })
                .thenCompose(this::enrichWithRetry)
                .thenApply(rules::apply)
                .exceptionally(throwable -> order.withError(throwable.getCause().getMessage()));
    }

    private CompletableFuture<Order> enrichWithRetry(Order order) {
        return RetryUtils.retry(
                () -> bookService.enrich(order),
                3,
                100
        );
    }
}
