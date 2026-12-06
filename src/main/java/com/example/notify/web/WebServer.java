package com.example.notify.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Small HTTP front end for the dispatcher, built on the JDK's own
 * {@link HttpServer} so the project needs no extra dependencies.
 *
 * <p>Binds to loopback by default. Override with the {@code HOST} environment
 * variable and the port with the first argument or {@code PORT}.
 */
public final class WebServer implements AutoCloseable {

    public static final int DEFAULT_PORT = 8080;
    private static final int MAX_REQUEST_BYTES = 16 * 1024;
    private static final String SECURITY_POLICY =
            "default-src 'self'; style-src 'unsafe-inline'; script-src 'unsafe-inline'; "
                    + "connect-src 'self'; img-src 'self' data:; base-uri 'none'; form-action 'self'";

    private final HttpServer server;
    private final ExecutorService executor;
    private final WebApi api;

    public WebServer(String host, int port) throws IOException {
        this.api = new WebApi();
        this.server = HttpServer.create(new InetSocketAddress(host, port), 0);
        this.executor = Executors.newFixedThreadPool(4, runnable -> {
            Thread thread = new Thread(runnable, "notification-web");
            thread.setDaemon(true);
            return thread;
        });

        server.setExecutor(executor);
        server.createContext("/", this::handleIndex);
        server.createContext("/api/dispatch", this::handleDispatch);
        server.createContext("/api/health", this::handleHealth);
    }

    /** Starts serving and returns the actual bound port (useful when port 0 was requested). */
    public int start() {
        server.start();
        return server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
        executor.shutdownNow();
    }

    private void handleIndex(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"ok\":false,\"error\":\"Method not allowed\"}");
            return;
        }
        exchange.getResponseHeaders().set("Content-Security-Policy", SECURITY_POLICY);
        byte[] html = WebUi.HTML.getBytes(StandardCharsets.UTF_8);
        send(exchange, 200, "text/html; charset=utf-8", html);
    }

    private void handleHealth(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"ok\":false,\"error\":\"Method not allowed\"}");
            return;
        }
        sendJson(exchange, 200, "{\"ok\":true,\"channels\":[\"EMAIL\",\"SMS\",\"PUSH\"]}");
    }

    private void handleDispatch(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"ok\":false,\"error\":\"Method not allowed\"}");
            return;
        }

        byte[] raw;
        try (InputStream input = exchange.getRequestBody()) {
            raw = input.readNBytes(MAX_REQUEST_BYTES + 1);
        }
        if (raw.length > MAX_REQUEST_BYTES) {
            sendJson(exchange, 413, "{\"ok\":false,\"error\":\"Request is too large\"}");
            return;
        }

        Map<String, List<String>> form;
        try {
            form = parseForm(new String(raw, StandardCharsets.UTF_8));
        } catch (IllegalArgumentException malformed) {
            sendJson(exchange, 400, "{\"ok\":false,\"error\":\"Malformed form data\"}");
            return;
        }

        try {
            WebApi.Response response = api.dispatch(form);
            sendJson(exchange, response.status(), response.body());
        } catch (RuntimeException unexpected) {
            String message = unexpected.getMessage() == null ? "Unexpected error" : unexpected.getMessage();
            sendJson(exchange, 500, "{\"ok\":false,\"error\":\"" + message.replace("\"", "'") + "\"}");
        }
    }

    private static Map<String, List<String>> parseForm(String body) {
        Map<String, List<String>> parameters = new LinkedHashMap<>();
        if (body.isEmpty()) {
            return parameters;
        }
        for (String pair : body.split("&")) {
            if (pair.isEmpty()) {
                continue;
            }
            int equals = pair.indexOf('=');
            String rawName = equals < 0 ? pair : pair.substring(0, equals);
            String rawValue = equals < 0 ? "" : pair.substring(equals + 1);
            String name = URLDecoder.decode(rawName, StandardCharsets.UTF_8);
            String value = URLDecoder.decode(rawValue, StandardCharsets.UTF_8);
            parameters.computeIfAbsent(name, key -> new ArrayList<>()).add(value);
        }
        return parameters;
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        send(exchange, status, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    private static void send(HttpExchange exchange, int status, String contentType, byte[] body)
            throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.sendResponseHeaders(status, body.length == 0 ? -1 : body.length);
        if (body.length > 0) {
            try (OutputStream output = exchange.getResponseBody()) {
                output.write(body);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        String host = System.getenv().getOrDefault("HOST", "127.0.0.1");
        String configuredPort = args.length > 0 ? args[0] : System.getenv("PORT");
        int port = DEFAULT_PORT;
        if (configuredPort != null && !configuredPort.isBlank()) {
            try {
                port = Integer.parseInt(configuredPort.trim());
            } catch (NumberFormatException invalid) {
                System.err.println("Invalid port: " + configuredPort);
                System.exit(2);
                return;
            }
        }

        WebServer server;
        try {
            server = new WebServer(host, port);
        } catch (IOException bindError) {
            System.err.println("Could not start the web UI on " + host + ":" + port
                    + " (" + bindError.getMessage() + ")");
            System.exit(1);
            return;
        }

        int actualPort = server.start();
        String displayHost = "0.0.0.0".equals(host) || "::".equals(host) ? "localhost" : host;
        System.out.println("Notification Dispatcher web UI: http://" + displayHost + ":" + actualPort);
        System.out.println("Bound to " + host + ":" + actualPort + " - press Ctrl+C to stop.");
        Runtime.getRuntime().addShutdownHook(new Thread(server::close, "notification-web-shutdown"));
        new CountDownLatch(1).await();
    }
}
