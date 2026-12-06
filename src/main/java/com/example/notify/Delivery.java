package com.example.notify;

/**
 * Outcome of a single channel delivery attempt.
 *
 * @param channel the channel that was attempted
 * @param success whether the delivery succeeded
 * @param error   failure detail when {@code success} is {@code false}, otherwise {@code null}
 */
public record Delivery(Channel channel, boolean success, String error) {

    public static Delivery success(Channel channel) {
        return new Delivery(channel, true, null);
    }

    public static Delivery failure(Channel channel, Throwable cause) {
        String message = cause == null || cause.getMessage() == null
                ? "unknown error"
                : cause.getMessage();
        return new Delivery(channel, false, message);
    }
}
