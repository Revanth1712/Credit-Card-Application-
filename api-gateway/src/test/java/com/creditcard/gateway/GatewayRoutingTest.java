package com.creditcard.gateway;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.time.Duration;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.sun.net.httpserver.HttpServer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewayRoutingTest {

    // Stands in for the real services and replies with the path it was asked for
    private static final HttpServer FAKE_SERVICE = startFakeService();

    @Value("${local.server.port}")
    private int port;

    private WebTestClient client;

    @DynamicPropertySource
    static void serviceUrls(DynamicPropertyRegistry registry) {
        String fakeUrl = "http://localhost:" + FAKE_SERVICE.getAddress().getPort();
        registry.add("APPLICATION_SERVICE_URL", () -> fakeUrl);
        registry.add("CARD_SERVICE_URL", () -> fakeUrl);
        registry.add("PIN_SERVICE_URL", () -> fakeUrl);
        registry.add("RATING_SERVICE_URL", () -> "http://localhost:1"); // nothing runs here
    }

    @BeforeEach
    void createClient() {
        client = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .responseTimeout(Duration.ofSeconds(20))
                .build();
    }

    @AfterAll
    static void stopFakeService() {
        FAKE_SERVICE.stop(0);
    }

    @ParameterizedTest
    @CsvSource({
            "/api/v1/applications,       /api/v1/applications",
            "/api/v1/applications/APP-1, /api/v1/applications/APP-1",
            "/api/v1/cards/APP-1,        /api/cards/APP-1",
            "/api/v1/pins/setup,         /api/pins/setup"
    })
    void sendsEachRequestToTheRightPath(String requested, String forwarded) {
        client.get().uri(requested).exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo(forwarded);
    }

    @Test
    void doesNotExposeInternalEndpoints() {
        client.get().uri("/api/v1/internal/credit-scores/calculate").exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void allowsTheFrontend() {
        preflightFrom("http://localhost:5173")
                .expectStatus().isOk()
                .expectHeader().valueEquals("Access-Control-Allow-Origin", "http://localhost:5173");
    }

    @Test
    void blocksOtherWebsites() {
        preflightFrom("http://evil.example").expectStatus().isForbidden();
    }

    @Test
    void explainsWhenAServiceIsDown() {
        client.get().uri("/api/v1/credit-scores/CUS1001").exchange()
                .expectStatus().isEqualTo(503)
                .expectBody().jsonPath("$.error").isEqualTo("Service Unavailable");
    }

    private WebTestClient.ResponseSpec preflightFrom(String origin) {
        return client.options().uri("/api/v1/applications")
                .header("Origin", origin)
                .header("Access-Control-Request-Method", "POST")
                .exchange();
    }

    private static HttpServer startFakeService() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/", exchange -> {
                byte[] path = exchange.getRequestURI().getPath().getBytes();
                exchange.sendResponseHeaders(200, path.length);
                exchange.getResponseBody().write(path);
                exchange.close();
            });
            server.start();
            return server;
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}