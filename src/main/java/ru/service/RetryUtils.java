package ru.service;

import java.util.concurrent.*;
import java.util.function.Supplier;

public class RetryUtils {
    private static final Executor VIRTUAL_THREAD_EXECUTOR = Executors.newVirtualThreadPerTaskExecutor();

    public static <T> CompletableFuture<T> retry(
            Supplier<CompletableFuture<T>> operation,
            int maxRetries,
            long baseDelayMs
    ) {
        return retryInternal(operation, maxRetries, baseDelayMs, 0);
    }

    private static <T> CompletableFuture<T> retryInternal(
            Supplier<CompletableFuture<T>> operation,
            int maxRetries,
            long baseDelayMs,
            int attempt
    ) {
        if (attempt > maxRetries) {
            return CompletableFuture.failedFuture(new RuntimeException("Max retries exceeded"));
        }

        try {
            return operation.get().handle((result, ex) -> {
                if (ex == null) {
                    return CompletableFuture.completedFuture(result);
                }
                if (attempt >= maxRetries) {
                    return CompletableFuture.<T>failedFuture(ex);
                }
                long delay = baseDelayMs * (2L << attempt) + ThreadLocalRandom.current().nextLong(100);
                return sleep(delay).thenCompose(ignored ->
                        retryInternal(operation, maxRetries, baseDelayMs, attempt + 1)
                );
            }).thenCompose(f -> f);
        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    private static CompletableFuture<Void> sleep(long millis) {
        return CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(millis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }, VIRTUAL_THREAD_EXECUTOR);
    }
}
