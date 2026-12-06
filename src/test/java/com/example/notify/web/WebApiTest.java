package com.example.notify.web;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("WebApi")
class WebApiTest {

    private final WebApi api = new WebApi();
    private PrintStream originalOut;

    @BeforeEach
    void muteDeliveryLogs() {
        originalOut = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
    }

    @AfterEach
    void restoreDeliveryLogs() {
        System.setOut(originalOut);
    }

    private static Map<String, List<String>> params(String... keyValues) {
        Map<String, List<String>> form = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            form.computeIfAbsent(keyValues[i], key -> new ArrayList<>()).add(keyValues[i + 1]);
        }
        return form;
    }

    @Test
    @DisplayName("dispatches a broadcast to every selected channel")
    void broadcastSucceeds() {
        WebApi.Response response = api.dispatch(params(
                "body", "hello",
                "subject", "Hi",
                "channels", "EMAIL",
                "channels", "SMS",
                "channels", "PUSH",
                "email", "alice@example.com",
                "phone", "+1 (555) 010-2030",
                "token", "device-token-abc123"));

        assertAll(
                () -> assertEquals(200, response.status()),
                () -> assertTrue(response.body().contains("\"succeeded\":3")),
                () -> assertTrue(response.body().contains("\"failed\":0")),
                () -> assertTrue(response.body().contains("\"channel\":\"PUSH\"")));
    }

    @Test
    @DisplayName("reports one bad address without stopping the others")
    void failureIsIsolated() {
        WebApi.Response response = api.dispatch(params(
                "body", "hello",
                "channels", "EMAIL",
                "channels", "SMS",
                "email", "not-an-email",
                "phone", "+1 (555) 010-2030"));

        assertAll(
                () -> assertEquals(200, response.status()),
                () -> assertTrue(response.body().contains("\"ok\":false")),
                () -> assertTrue(response.body().contains("\"succeeded\":1")),
                () -> assertTrue(response.body().contains("\"failed\":1")),
                () -> assertTrue(response.body().contains("Invalid email address: not-an-email")));
    }

    @Test
    @DisplayName("reports a missing recipient for a selected channel")
    void missingRecipientIsReported() {
        WebApi.Response response = api.dispatch(params(
                "body", "hello",
                "channels", "EMAIL",
                "channels", "SMS",
                "phone", "+1 (555) 010-2030"));

        assertAll(
                () -> assertEquals(200, response.status()),
                () -> assertTrue(response.body().contains("\"failed\":1")),
                () -> assertTrue(response.body().contains("No EMAIL recipient configured")));
    }

    @Test
    @DisplayName("rejects a blank message body")
    void rejectsBlankBody() {
        WebApi.Response response = api.dispatch(params(
                "body", "   ",
                "channels", "EMAIL",
                "email", "alice@example.com"));

        assertAll(
                () -> assertEquals(400, response.status()),
                () -> assertTrue(response.body().contains("Message body is required")));
    }

    @Test
    @DisplayName("rejects a request with no channels")
    void rejectsNoChannels() {
        WebApi.Response response = api.dispatch(params(
                "body", "hello",
                "email", "alice@example.com"));

        assertAll(
                () -> assertEquals(400, response.status()),
                () -> assertTrue(response.body().contains("Select at least one channel")));
    }

    @Test
    @DisplayName("rejects a request with no recipient")
    void rejectsNoRecipient() {
        WebApi.Response response = api.dispatch(params(
                "body", "hello",
                "channels", "EMAIL"));

        assertAll(
                () -> assertEquals(400, response.status()),
                () -> assertTrue(response.body().contains("Enter an address")));
    }

    @Test
    @DisplayName("rejects an unknown channel")
    void rejectsUnknownChannel() {
        WebApi.Response response = api.dispatch(params(
                "body", "hello",
                "channels", "FAX",
                "email", "alice@example.com"));

        assertAll(
                () -> assertEquals(400, response.status()),
                () -> assertTrue(response.body().contains("Unknown channel: FAX")));
    }
}
