package com.example.notify;

/**
 * Delivers notifications over push (device tokens). Delivery is simulated on
 * the console.
 */
public final class PushNotifier extends AbstractNotifier {

    private static final int MIN_TOKEN_LENGTH = 8;

    public PushNotifier() {
        super(Channel.PUSH);
    }

    @Override
    protected void validate(String address, Notification notification) {
        if (address.length() < MIN_TOKEN_LENGTH) {
            throw new NotificationException("Invalid device token: " + address);
        }
    }

    @Override
    protected void deliver(String address, Notification notification) {
        log(address, "body=\"" + notification.body() + "\"");
    }
}
