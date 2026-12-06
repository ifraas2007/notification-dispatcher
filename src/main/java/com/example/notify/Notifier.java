package com.example.notify;

/**
 * A single delivery channel.
 *
 * <p>Implementations are expected to be stateless and thread-safe so one
 * instance can serve many concurrent dispatches.
 *
 * <p>Concrete implementations live in {@link EmailNotifier},
 * {@link SmsNotifier} and {@link PushNotifier}.
 */
public interface Notifier {

    /** The channel handled by this notifier. */
    Channel channel();

    /**
     * Delivers the notification through this channel.
     *
     * @throws NotificationException if delivery fails
     */
    void send(Notification notification);
}
