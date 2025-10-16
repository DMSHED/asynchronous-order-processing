package ru;

import ru.model.Order;
import ru.service.OrderPipeline;
import ru.service.RateLimiter;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

public class BookOrderPipeline {
    public static void main(String[] args) throws Exception {
        RateLimiter rateLimiter = new RateLimiter(5, Duration.ofMinutes(1));
        OrderPipeline pipeline = new OrderPipeline(rateLimiter);

        List<CompletableFuture<Order>> futures = IntStream.range(0, 20)
                .mapToObj(i -> {
                    var order = Order.pending(
                            "ORDER-" + i,
                            "USER-" + i,
                            "BOOK-" + (i % 5),
                            "user" + i + "@example.com"
                    );
                    return pipeline.process(order)
                            .thenApply(result -> {
                                System.out.println((result.status().equals("PROCESSED") ? "SUCCESS" : "FAILED") + " " + result);
                                return result;
                            });
                })
                .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

    }
}
