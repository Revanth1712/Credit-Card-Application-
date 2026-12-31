package com.creditcard.gateway;

import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;

import reactor.core.publisher.Mono;

// Runs before Spring Boot's own handler, which would answer 500 when a service is down
@Component
@Order(-2)
public class ServiceUnavailableHandler implements WebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();
        if (!(ex instanceof ConnectException) || response.isCommitted()) {
            return Mono.error(ex);
        }
        String json = """
                {"timestamp":"%s","status":503,"error":"Service Unavailable",\
                "message":"This service is not available right now. Please try again.","errors":{}}"""
                .formatted(Instant.now());
        response.setStatusCode(HttpStatus.SERVICE_UNAVAILABLE);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        DataBuffer body = response.bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(body));
    }
}