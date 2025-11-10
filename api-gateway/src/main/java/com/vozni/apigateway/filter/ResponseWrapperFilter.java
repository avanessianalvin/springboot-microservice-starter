package com.vozni.apigateway.filter;

import org.reactivestreams.Publisher;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.http.server.reactive.ServerHttpResponseDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
@Order(-2000)
@Component
public class ResponseWrapperFilter implements GlobalFilter{

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String serviceName = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR) != null ?
                ((Route) exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR)).getId() :
                "unknown-service";

        ServerHttpResponse originalResponse = exchange.getResponse();
        DataBufferFactory bufferFactory = originalResponse.bufferFactory();

        ServerHttpResponseDecorator decoratedResponse = new ServerHttpResponseDecorator(originalResponse) {
            @Override
            public Mono<Void> writeWith(Publisher<? extends DataBuffer> body) {
                if (exchange.getResponse().isCommitted()) {
                    return super.writeWith(body);
                }

                if (body instanceof Flux) {
                    return DataBufferUtils.join(Flux.from(body))
                            .flatMap(dataBuffer -> {
                                byte[] content = new byte[dataBuffer.readableByteCount()];
                                dataBuffer.read(content);
                                DataBufferUtils.release(dataBuffer);

                                String originalBody = new String(content, StandardCharsets.UTF_8);
                                String timestamp = java.time.Instant.now().toString();

                                String wrappedBody;
                                if (getStatusCode() != null && getStatusCode().is2xxSuccessful()) {
                                    wrappedBody = """
                                            {
                                              "success": true,
                                              "data": %s,
                                              "error": null,
                                              "timestamp": "%s",
                                              "serviceName": "%s"
                                            }
                                            """.formatted(originalBody, timestamp, serviceName);
                                } else {
                                    String errorMessage = originalBody.isBlank()
                                            ? (getStatusCode() != null ? getStatusCode().toString() : "Unknown Error")
                                            : originalBody;
                                    wrappedBody = """
                                            {
                                              "success": false,
                                              "data": null,
                                              "error": "%s",
                                              "timestamp": "%s",
                                              "serviceName": "%s"
                                            }
                                            """.formatted(errorMessage, timestamp, serviceName);
                                }

                                byte[] newContent = wrappedBody.getBytes(StandardCharsets.UTF_8);
                                getHeaders().setContentType(MediaType.APPLICATION_JSON);
                                getHeaders().setContentLength(newContent.length);
                                DataBuffer buffer = bufferFactory.wrap(newContent);

                                return super.writeWith(Mono.just(buffer));
                            });
                }

                return super.writeWith(body); // fallback
            }
        };

        return chain.filter(exchange.mutate().response(decoratedResponse).build());
    }
}
