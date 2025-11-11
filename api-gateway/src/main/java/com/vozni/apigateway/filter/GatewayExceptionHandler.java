package com.vozni.apigateway.filter;

import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

/**
 * To handle exceptions like 'service is not available'.
 */

@Component
@Order(-1000) // must run before the default Spring handler
public class GatewayExceptionHandler implements ErrorWebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        DataBufferFactory bufferFactory = exchange.getResponse().bufferFactory();

        HttpStatus status;
        String message = ex.getMessage();

        // classify errors
        if (message != null && ( message.contains("Not Found") || message.contains("NOT_FOUND"))) {
            status = HttpStatus.SERVICE_UNAVAILABLE;
            message = "Target service not available";
        } else if (message != null && message.contains("Connection refused")) {
            status = HttpStatus.BAD_GATEWAY;
            message = "Service unreachable";
        } else {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            message = "Unexpected error: " + message;
        }

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String serviceName = exchange.getRequest().getPath().contextPath().value();
        String body = """
                {
                  "success": false,
                  "data": null,
                  "error": "%s",
                  "timestamp": "%s",
                  "serviceName": "%s"
                }
                """.formatted(message, Instant.now(), serviceName);

        DataBuffer buffer = bufferFactory.wrap(body.getBytes(StandardCharsets.UTF_8));
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }
}
