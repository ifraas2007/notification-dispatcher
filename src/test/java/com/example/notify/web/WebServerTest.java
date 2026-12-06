package com.example.notify.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("WebServer")
class WebServerTest {

    @Test
    @DisplayName("serves the page and dispatches over HTTP")
    void servesUiAndApi() throws Exception {
        try (WebServer server = new WebServer("127.0.0.1", 0)) {
            int port = server.start();
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();

            HttpResponse<String> page = client.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/"))
                            .timeout(Duration.ofSeconds(5))
                            .GET()
                            .build(),
                    HttpResponse.BodyHandlers.ofString());

            assertAll(
                    () -> assertEquals(200, page.statusCode()),
                    () -> assertTrue(page.body().contains("Multi-Channel Notification Dispatcher")),
                    () -> assertTrue(page.body().contains("/api/dispatch")));

            HttpResponse<String> result = client.send(
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/dispatch"))
                            .timeout(Duration.ofSeconds(5))
                            .header("Content-Type", "application/x-www-form-urlencoded")
                            .POST(HttpRequest.BodyPublishers.ofString(
                                    "body=hello&channels=EMAIL&email=alice%40example.com"))
                            .build(),
                    HttpResponse.BodyHandlers.ofString());

            assertAll(
                    () -> assertEquals(200, result.statusCode()),
                    () -> assertTrue(result.body().contains("\"succeeded\":1")),
                    () -> assertTrue(result.body().contains("\"channel\":\"EMAIL\"")));
        }
    }
}
