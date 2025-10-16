package ru.model;


public record Order (
        String id,
        String userId,
        String bookId,
        String email,
        String status,
        String error
) {
    public static Order pending(String id, String userId, String bookId, String email) {
        return new Order(id, userId, bookId, email, "PENDING", null);
    }

    public Order withStatus(String status) {
        return new Order(id, userId, bookId, email, status, error);
    }

    public Order withError(String error) {
        return new Order(id, userId, bookId, email, "FAILED", error);
    }

    public Order enriched(String title, double price) {
        // Для простоты не храним title/price, но можно добавить поля
        return new Order(id, userId, bookId, email, "ENRICHED", null);
    }

    public Order processed() {
        return new Order(id, userId, bookId, email, "PROCESSED", null);
    }
}
