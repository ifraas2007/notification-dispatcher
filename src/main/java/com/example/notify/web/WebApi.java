package com.example.notify.web;

import com.example.notify.Channel;
import com.example.notify.Delivery;
import com.example.notify.DispatchResult;
import com.example.notify.EmailNotifier;
import com.example.notify.Notification;
import com.example.notify.NotificationDispatcher;
import com.example.notify.PushNotifier;
import com.example.notify.SmsNotifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Stateless request handling for the web UI.
 *
 * <p>Form fields are read from a parsed {@code application/x-www-form-urlencoded}
 * body, converted into a {@link Notification}, and dispatched through the same
 * {@link NotificationDispatcher} used by the console demo. Keeping this logic
 * separate from the HTTP server makes it directly unit-testable.
 */
public final class WebApi {

    private final NotificationDispatcher dispatcher;

    public WebApi() {
        this(new NotificationDispatcher()
                .registerAll(new EmailNotifier(), new SmsNotifier(), new PushNotifier()));
    }

    public WebApi(NotificationDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    /**
     * Handles one dispatch request.
     *
     * @param form form fields; keys may repeat (for example {@code channels})
     * @return an HTTP status and JSON body
     */
    public Response dispatch(Map<String, List<String>> form) {
        String body = value(form, "body").trim();
        String subject = value(form, "subject").trim();

        List<Channel> channels = new ArrayList<>();
        for (String raw : form.getOrDefault("channels", List.of())) {
            for (String part : raw.split(",")) {
                String name = part.trim().toUpperCase(Locale.ROOT);
                if (name.isEmpty()) {
                    continue;
                }
                try {
                    Channel channel = Channel.valueOf(name);
                    if (!channels.contains(channel)) {
                        channels.add(channel);
                    }
                } catch (IllegalArgumentException error) {
                    return error(400, "Unknown channel: " + part.trim());
                }
            }
        }
        channels.sort(Comparator.comparingInt(Enum::ordinal));

        if (channels.isEmpty()) {
            return error(400, "Select at least one channel.");
        }
        if (body.isEmpty()) {
            return error(400, "Message body is required.");
        }

        Notification.Builder builder = Notification.builder().body(body);
        if (!subject.isEmpty()) {
            builder.subject(subject);
        }

        boolean hasRecipient = false;
        for (Channel channel : channels) {
            String address = value(form, fieldFor(channel)).trim();
            if (!address.isEmpty()) {
                builder.to(channel, address);
                hasRecipient = true;
            }
        }
        if (!hasRecipient) {
            return error(400, "Enter an address for at least one selected channel.");
        }

        Notification notification;
        try {
            notification = builder.build();
        } catch (IllegalArgumentException invalid) {
            return error(400, invalid.getMessage());
        }

        return new Response(200, toJson(dispatcher.dispatchTo(channels, notification)));
    }

    private static String fieldFor(Channel channel) {
        return switch (channel) {
            case EMAIL -> "email";
            case SMS -> "phone";
            case PUSH -> "token";
        };
    }

    private static String value(Map<String, List<String>> form, String key) {
        List<String> values = form.get(key);
        return values == null || values.isEmpty() ? "" : values.get(0);
    }

    private static Response error(int status, String message) {
        return new Response(status, "{\"ok\":false,\"error\":\"" + escape(message) + "\"}");
    }

    private static String toJson(DispatchResult result) {
        StringBuilder json = new StringBuilder(256);
        json.append("{\"ok\":").append(result.failures().isEmpty())
                .append(",\"succeeded\":").append(result.successes().size())
                .append(",\"failed\":").append(result.failures().size())
                .append(",\"total\":").append(result.deliveries().size())
                .append(",\"deliveries\":[");
        for (int i = 0; i < result.deliveries().size(); i++) {
            if (i > 0) {
                json.append(',');
            }
            Delivery delivery = result.deliveries().get(i);
            json.append("{\"channel\":\"").append(delivery.channel().name()).append('"')
                    .append(",\"success\":").append(delivery.success());
            if (!delivery.success()) {
                json.append(",\"error\":\"").append(escape(delivery.error())).append('"');
            }
            json.append('}');
        }
        return json.append("]}").toString();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder escaped = new StringBuilder(value.length() + 16);
        for (char character : value.toCharArray()) {
            switch (character) {
                case '"' -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> {
                    if (character < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
                }
            }
        }
        return escaped.toString();
    }

    /** An HTTP status plus a JSON body. */
    public record Response(int status, String body) {
    }
}
