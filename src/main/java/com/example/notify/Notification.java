package com.example.notify;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable notification payload.
 *
 * <p>A notification carries one body and a per-channel recipient address.
 * Email, SMS and push each use a different address format, so the address is
 * supplied per channel through {@link Builder#to(Channel, String)}. This lets a
 * single notification be fanned out to several channels, each with the right
 * destination.
 */
public final class Notification {

    private final String subject;
    private final String body;
    private final Map<Channel, String> recipients;

    private Notification(Builder builder) {
        this.subject = builder.subject;
        this.body = builder.body;
        this.recipients = Collections.unmodifiableMap(new EnumMap<>(builder.recipients));
    }

    /** Optional subject line; mainly used by email. May be {@code null}. */
    public String subject() {
        return subject;
    }

    /** The message body. Never blank. */
    public String body() {
        return body;
    }

    /** Returns the address configured for the given channel, if any. */
    public Optional<String> recipientFor(Channel channel) {
        Objects.requireNonNull(channel, "channel");
        return Optional.ofNullable(recipients.get(channel));
    }

    /** Immutable view of every configured recipient, keyed by channel. */
    public Map<Channel, String> recipients() {
        return recipients;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for {@link Notification}. */
    public static final class Builder {

        private String subject;
        private String body;
        private final Map<Channel, String> recipients = new EnumMap<>(Channel.class);

        private Builder() {
        }

        public Builder subject(String subject) {
            this.subject = subject;
            return this;
        }

        public Builder body(String body) {
            this.body = body;
            return this;
        }

        public Builder to(Channel channel, String address) {
            Objects.requireNonNull(channel, "channel");
            Objects.requireNonNull(address, "address");
            if (address.isBlank()) {
                throw new IllegalArgumentException("address must not be blank");
            }
            recipients.put(channel, address);
            return this;
        }

        public Notification build() {
            if (body == null || body.isBlank()) {
                throw new IllegalArgumentException("body must not be blank");
            }
            if (recipients.isEmpty()) {
                throw new IllegalArgumentException("at least one recipient is required");
            }
            return new Notification(this);
        }
    }
}
