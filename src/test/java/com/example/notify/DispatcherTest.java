package com.example.notify;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("NotificationDispatcher")
class DispatcherTest {

    private PrintStream originalOut;

    /** Keeps the simulated delivery logs out of the JUnit report. */
    @BeforeEach
    void muteDeliveryLogs() {
        originalOut = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
    }

    @AfterEach
    void restoreDeliveryLogs() {
        System.setOut(originalOut);
    }

    private static NotificationDispatcher allChannels() {
        return new NotificationDispatcher()
                .registerAll(new EmailNotifier(), new SmsNotifier(), new PushNotifier());
    }

    private static Notification notification(String email, String phone, String token) {
        Notification.Builder builder = Notification.builder().body("test body");
        if (email != null) {
            builder.to(Channel.EMAIL, email);
        }
        if (phone != null) {
            builder.to(Channel.SMS, phone);
        }
        if (token != null) {
            builder.to(Channel.PUSH, token);
        }
        return builder.build();
    }

    @Nested
    @DisplayName("registration")
    class Registration {

        @Test
        @DisplayName("registers all three channels")
        void registersAllChannels() {
            assertEquals(Set.of(Channel.EMAIL, Channel.SMS, Channel.PUSH), allChannels().channels());
        }

        @Test
        @DisplayName("rejects duplicate registration")
        void rejectsDuplicateRegistration() {
            NotificationDispatcher dispatcher = new NotificationDispatcher().register(new EmailNotifier());
            assertThrows(IllegalStateException.class, () -> dispatcher.register(new EmailNotifier()));
        }

        @Test
        @DisplayName("reports which channels are supported")
        void reportsSupportedChannels() {
            NotificationDispatcher dispatcher = new NotificationDispatcher().register(new EmailNotifier());
            assertAll(
                    () -> assertTrue(dispatcher.supports(Channel.EMAIL)),
                    () -> assertFalse(dispatcher.supports(Channel.SMS)));
        }
    }

    @Nested
    @DisplayName("single-channel delivery")
    class SingleChannel {

        @Test
        @DisplayName("delivers email to a valid address")
        void emailSucceeds() {
            DispatchResult result = new NotificationDispatcher()
                    .register(new EmailNotifier())
                    .dispatch(Channel.EMAIL, notification("alice@example.com", null, null));
            assertTrue(result.allSucceeded());
        }

        @Test
        @DisplayName("rejects an invalid email address")
        void invalidEmailFails() {
            DispatchResult result = new NotificationDispatcher()
                    .register(new EmailNotifier())
                    .dispatch(Channel.EMAIL, notification("not-an-email", null, null));
            assertAll(
                    () -> assertFalse(result.allSucceeded()),
                    () -> assertTrue(result.failures().get(0).error().contains("Invalid email")));
        }

        @Test
        @DisplayName("delivers sms to a valid phone number")
        void smsSucceeds() {
            DispatchResult result = new NotificationDispatcher()
                    .register(new SmsNotifier())
                    .dispatch(Channel.SMS, notification(null, "+1 (555) 010-2030", null));
            assertTrue(result.allSucceeded());
        }

        @Test
        @DisplayName("rejects an invalid phone number")
        void invalidPhoneFails() {
            DispatchResult result = new NotificationDispatcher()
                    .register(new SmsNotifier())
                    .dispatch(Channel.SMS, notification(null, "12345", null));
            assertAll(
                    () -> assertFalse(result.allSucceeded()),
                    () -> assertTrue(result.failures().get(0).error().contains("Invalid phone number")));
        }

        @Test
        @DisplayName("delivers push to a valid device token")
        void pushSucceeds() {
            DispatchResult result = new NotificationDispatcher()
                    .register(new PushNotifier())
                    .dispatch(Channel.PUSH, notification(null, null, "device-token-123"));
            assertTrue(result.allSucceeded());
        }

        @Test
        @DisplayName("rejects an invalid device token")
        void invalidTokenFails() {
            DispatchResult result = new NotificationDispatcher()
                    .register(new PushNotifier())
                    .dispatch(Channel.PUSH, notification(null, null, "short"));
            assertAll(
                    () -> assertFalse(result.allSucceeded()),
                    () -> assertTrue(result.failures().get(0).error().contains("Invalid device token")));
        }
    }

    @Nested
    @DisplayName("multi-channel delivery")
    class MultiChannel {

        @Test
        @DisplayName("broadcast reaches every channel")
        void broadcastReachesEveryChannel() {
            DispatchResult result = allChannels()
                    .dispatchAll(notification("alice@example.com", "+1 (555) 010-2030", "device-token-123"));
            assertAll(
                    () -> assertEquals(3, result.deliveries().size()),
                    () -> assertTrue(result.allSucceeded()));
        }

        @Test
        @DisplayName("targeted dispatch reaches only the selected channels")
        void targetedSubset() {
            DispatchResult result = allChannels().dispatchTo(
                    List.of(Channel.SMS, Channel.PUSH),
                    notification("alice@example.com", "+1 (555) 010-2030", "device-token-123"));
            assertAll(
                    () -> assertEquals(2, result.deliveries().size()),
                    () -> assertTrue(result.allSucceeded()));
        }

        @Test
        @DisplayName("one failing channel does not stop the others")
        void failureIsIsolated() {
            DispatchResult result = allChannels()
                    .dispatchAll(notification("bad", "+1 (555) 010-2030", "device-token-123"));
            assertAll(
                    () -> assertTrue(result.anySucceeded()),
                    () -> assertFalse(result.allSucceeded()),
                    () -> assertEquals(1, result.failures().size()),
                    () -> assertEquals(Channel.EMAIL, result.failures().get(0).channel()));
        }
    }

    @Nested
    @DisplayName("error reporting")
    class ErrorReporting {

        @Test
        @DisplayName("reports a channel with no registered notifier")
        void unregisteredChannelIsReported() {
            DispatchResult result = new NotificationDispatcher()
                    .register(new EmailNotifier())
                    .dispatch(Channel.SMS, notification(null, "+1 (555) 010-2030", null));
            assertAll(
                    () -> assertFalse(result.allSucceeded()),
                    () -> assertTrue(result.failures().get(0).error().contains("No notifier")));
        }

        @Test
        @DisplayName("reports a missing recipient for a targeted channel")
        void missingRecipientIsReported() {
            DispatchResult result = new NotificationDispatcher()
                    .register(new EmailNotifier())
                    .dispatch(Channel.EMAIL, notification(null, "+1 (555) 010-2030", null));
            assertAll(
                    () -> assertFalse(result.allSucceeded()),
                    () -> assertTrue(result.failures().get(0).error().contains("No EMAIL recipient")));
        }
    }

    @Nested
    @DisplayName("Notification builder")
    class Builder {

        @Test
        @DisplayName("requires a body")
        void requiresBody() {
            assertThrows(IllegalArgumentException.class,
                    () -> Notification.builder().to(Channel.EMAIL, "alice@example.com").build());
        }

        @Test
        @DisplayName("requires at least one recipient")
        void requiresRecipient() {
            assertThrows(IllegalArgumentException.class,
                    () -> Notification.builder().body("hi").build());
        }

        @Test
        @DisplayName("rejects a blank address")
        void rejectsBlankAddress() {
            assertThrows(IllegalArgumentException.class,
                    () -> Notification.builder().body("hi").to(Channel.EMAIL, "  "));
        }

        @Test
        @DisplayName("keeps recipients per channel")
        void keepsRecipientsPerChannel() {
            Notification notification =
                    notification("alice@example.com", "+1 (555) 010-2030", "device-token-123");
            assertAll(
                    () -> assertEquals("alice@example.com",
                            notification.recipientFor(Channel.EMAIL).orElseThrow()),
                    () -> assertEquals("+1 (555) 010-2030",
                            notification.recipientFor(Channel.SMS).orElseThrow()),
                    () -> assertEquals("device-token-123",
                            notification.recipientFor(Channel.PUSH).orElseThrow()));
        }
    }
}
