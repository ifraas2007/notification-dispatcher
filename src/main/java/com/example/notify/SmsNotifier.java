package com.example.notify;

import java.util.regex.Pattern;

/**
 * Delivers notifications over SMS. Delivery is simulated on the console.
 */
public final class SmsNotifier extends AbstractNotifier {

    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9 ()\\-]{7,}$");

    public SmsNotifier() {
        super(Channel.SMS);
    }

    @Override
    protected void validate(String address, Notification notification) {
        long digits = address.chars().filter(Character::isDigit).count();
        if (!PHONE.matcher(address).matches() || digits < 7) {
            throw new NotificationException("Invalid phone number: " + address);
        }
    }

    @Override
    protected void deliver(String address, Notification notification) {
        log(address, "body=\"" + notification.body() + "\"");
    }
}
