package com.example.notify;

import java.util.regex.Pattern;

/**
 * Delivers notifications over email. Delivery is simulated on the console.
 */
public final class EmailNotifier extends AbstractNotifier {

    private static final Pattern EMAIL =
            Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public EmailNotifier() {
        super(Channel.EMAIL);
    }

    @Override
    protected void validate(String address, Notification notification) {
        if (!EMAIL.matcher(address).matches()) {
            throw new NotificationException("Invalid email address: " + address);
        }
    }

    @Override
    protected void deliver(String address, Notification notification) {
        String subject = notification.subject() == null || notification.subject().isBlank()
                ? "(no subject)"
                : notification.subject();
        log(address, "subject=\"" + subject + "\" body=\"" + notification.body() + "\"");
    }
}
