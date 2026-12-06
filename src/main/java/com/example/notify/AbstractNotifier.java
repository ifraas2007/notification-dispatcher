package com.example.notify;

import java.util.Objects;

/**
 * Template for channel implementations: resolves the address for its channel,
 * validates it, then delegates to {@link #deliver(String, Notification)}.
 *
 * <p>This keeps the dispatch contract identical across every channel, so
 * subclasses only implement the channel-specific validation and delivery.
 */
public abstract class AbstractNotifier implements Notifier {

    private final Channel channel;

    protected AbstractNotifier(Channel channel) {
        this.channel = Objects.requireNonNull(channel, "channel");
    }

    @Override
    public final Channel channel() {
        return channel;
    }

    @Override
    public final void send(Notification notification) {
        Objects.requireNonNull(notification, "notification");
        String address = notification.recipientFor(channel)
                .orElseThrow(() -> new NotificationException(
                        "No " + channel + " recipient configured for this notification"));
        validate(address, notification);
        deliver(address, notification);
    }

    /** Validates the resolved address. Defaults to no-op. */
    protected void validate(String address, Notification notification) {
        // no-op by default
    }

    /**
     * Performs the actual delivery.
     *
     * <p>Implementations should throw {@link NotificationException} if the
     * address is invalid or the underlying provider fails.
     */
    protected abstract void deliver(String address, Notification notification);

    protected final void log(String address, String detail) {
        System.out.printf("[%-5s] -> %s | %s%n", channel, address, detail);
    }
}
