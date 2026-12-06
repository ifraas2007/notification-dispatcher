package com.example.notify;

import java.util.List;

/**
 * Demonstrates the dispatcher end to end.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        NotificationDispatcher dispatcher = new NotificationDispatcher()
                .registerAll(new EmailNotifier(), new SmsNotifier(), new PushNotifier());

        System.out.println("Registered channels: " + dispatcher.channels());
        System.out.println();

        System.out.println("== 1. Single channel (EMAIL) ==");
        dispatcher.dispatch(Channel.EMAIL, Notification.builder()
                        .subject("Welcome aboard")
                        .body("Thanks for signing up!")
                        .to(Channel.EMAIL, "alice@example.com")
                        .build())
                .printSummary();
        System.out.println();

        System.out.println("== 2. Broadcast to every channel ==");
        dispatcher.dispatchAll(Notification.builder()
                        .subject("Maintenance window")
                        .body("Scheduled maintenance tonight at 22:00 UTC.")
                        .to(Channel.EMAIL, "bob@example.com")
                        .to(Channel.SMS, "+1 (555) 010-2030")
                        .to(Channel.PUSH, "device-token-abc123")
                        .build())
                .printSummary();
        System.out.println();

        System.out.println("== 3. Targeted multi-channel (SMS + PUSH) ==");
        dispatcher.dispatchTo(List.of(Channel.SMS, Channel.PUSH), Notification.builder()
                        .body("Your verification code is 4821.")
                        .to(Channel.SMS, "+1 (555) 010-2030")
                        .to(Channel.PUSH, "device-token-abc123")
                        .build())
                .printSummary();
        System.out.println();

        System.out.println("== 4. Failure isolation (one bad address) ==");
        DispatchResult result = dispatcher.dispatchAll(Notification.builder()
                .body("This request has one invalid address.")
                .to(Channel.EMAIL, "not-an-email")
                .to(Channel.SMS, "+1 (555) 010-2030")
                .to(Channel.PUSH, "device-token-abc123")
                .build());
        result.printSummary();
        System.out.printf("Succeeded %d/%d, failed %d%n",
                result.successes().size(), result.deliveries().size(), result.failures().size());
        System.out.println();

        System.out.println("== 5. Unregistered channel ==");
        new NotificationDispatcher()
                .register(new EmailNotifier())
                .dispatch(Channel.SMS, Notification.builder()
                        .body("No SMS notifier is registered here.")
                        .to(Channel.SMS, "+1 (555) 010-2030")
                        .build())
                .printSummary();
        System.out.println();

        System.out.println("== 6. Missing recipient for a targeted channel ==");
        dispatcher.dispatch(Channel.EMAIL, Notification.builder()
                        .body("This notification has no email recipient.")
                        .to(Channel.SMS, "+1 (555) 010-2030")
                        .build())
                .printSummary();
    }
}
