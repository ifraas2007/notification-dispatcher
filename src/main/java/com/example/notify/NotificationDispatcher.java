package com.example.notify;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Routes notifications to the {@link Notifier} registered for a channel.
 *
 * <p>Registration is explicit and happens once at start-up; registering two
 * notifiers for the same channel is rejected so misconfiguration fails fast.
 * A failing notifier never stops delivery to the other channels: each attempt
 * is reported independently in the returned {@link DispatchResult}.
 */
public final class NotificationDispatcher {

    private final Map<Channel, Notifier> notifiers = new EnumMap<>(Channel.class);

    /** Registers a notifier, returning this dispatcher for chaining. */
    public NotificationDispatcher register(Notifier notifier) {
        Objects.requireNonNull(notifier, "notifier");
        Channel channel = notifier.channel();
        if (notifiers.putIfAbsent(channel, notifier) != null) {
            throw new IllegalStateException("A notifier is already registered for " + channel);
        }
        return this;
    }

    /** Registers several notifiers, returning this dispatcher for chaining. */
    public NotificationDispatcher registerAll(Notifier... notifiersToRegister) {
        for (Notifier notifier : notifiersToRegister) {
            register(notifier);
        }
        return this;
    }

    public boolean supports(Channel channel) {
        return notifiers.containsKey(channel);
    }

    /** Immutable snapshot of the registered channels, in enum order. */
    public Set<Channel> channels() {
        return notifiers.isEmpty()
                ? Collections.emptySet()
                : Collections.unmodifiableSet(EnumSet.copyOf(notifiers.keySet()));
    }

    /** Dispatches to a single channel. */
    public DispatchResult dispatch(Channel channel, Notification notification) {
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(notification, "notification");
        Notifier notifier = notifiers.get(channel);
        if (notifier == null) {
            return new DispatchResult(List.of(Delivery.failure(channel,
                    new NotificationException("No notifier registered for " + channel))));
        }
        return new DispatchResult(List.of(send(notifier, notification)));
    }

    /** Dispatches to every registered channel. */
    public DispatchResult dispatchAll(Notification notification) {
        return dispatchTo(notifiers.keySet(), notification);
    }

    /**
     * Dispatches to the given channels. Channels without a registered notifier,
     * or without a recipient configured on the notification, are reported as
     * failures rather than aborting the batch.
     */
    public DispatchResult dispatchTo(Collection<Channel> channels, Notification notification) {
        Objects.requireNonNull(channels, "channels");
        Objects.requireNonNull(notification, "notification");
        List<Delivery> deliveries = channels.stream()
                .distinct()
                .map(channel -> {
                    Notifier notifier = notifiers.get(channel);
                    if (notifier == null) {
                        return Delivery.failure(channel,
                                new NotificationException("No notifier registered for " + channel));
                    }
                    return send(notifier, notification);
                })
                .toList();
        return new DispatchResult(deliveries);
    }

    private Delivery send(Notifier notifier, Notification notification) {
        try {
            notifier.send(notification);
            return Delivery.success(notifier.channel());
        } catch (RuntimeException error) {
            return Delivery.failure(notifier.channel(), error);
        }
    }
}
