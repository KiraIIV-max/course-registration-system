
package com.courseregistration.gateway.filter;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

@Component
public class AccountStatusFilter
        implements GlobalFilter, Ordered {

    private static final String VALIDATION_URL =
            "http://auth-service/internal/auth/validate-account";

    private static final Duration VALIDATION_TIMEOUT =
            Duration.ofSeconds(5);

    private final WebClient webClient;

    private final ObjectMapper objectMapper;

    public AccountStatusFilter(
            @LoadBalanced WebClient.Builder webClientBuilder,
            ObjectMapper objectMapper
    ) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain
    ) {

        String path = exchange.getRequest()
                .getPath()
                .value();

        HttpMethod method = exchange.getRequest()
                .getMethod();

        // Keep documentation and non-business routes unchanged.

        if (!isProtectedApi(path, method)) {
            return chain.filter(exchange);
        }

        String authorization = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        if (authorization == null
                || !authorization.regionMatches(
                        true, 0, "Bearer ", 0, 7
                )
                || authorization.substring(7).isBlank()) {

            return writeError(
                    exchange,
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required or token is invalid"
            );
        }

        Mono<Integer> validationResult = webClient

                .get()

                .uri(VALIDATION_URL)

                .header(
                        HttpHeaders.AUTHORIZATION,
                        authorization
                )

                .exchangeToMono(response ->
                        response.releaseBody()
                                .thenReturn(
                                        response.statusCode().value()
                                )
                )

                .timeout(VALIDATION_TIMEOUT)

                .onErrorReturn(
                        HttpStatus.SERVICE_UNAVAILABLE.value()
                );

        return validationResult.flatMap(status -> {

            if (status == HttpStatus.NO_CONTENT.value()) {

                return chain.filter(exchange);
            }

            if (status == HttpStatus.UNAUTHORIZED.value()) {

                return writeError(
                        exchange,
                        HttpStatus.UNAUTHORIZED,
                        "Authentication is required or token is invalid"
                );
            }

            if (status == HttpStatus.FORBIDDEN.value()) {

                return writeError(
                        exchange,
                        HttpStatus.FORBIDDEN,
                        "Account is inactive or access is denied"
                );
            }

            // Fail closed when account validation is unavailable.

            return writeError(
                    exchange,
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Account validation service is unavailable"
            );
        });
    }

    private boolean isProtectedApi(
            String path,
            HttpMethod method
    ) {

        // Public registration and login.

        if (HttpMethod.POST.equals(method)
                && (
                     "/api/auth/login".equals(path)
                     || "/api/auth/register".equals(path)
                )) {

            return false;
        }

        return path.equals("/api")
                || path.startsWith("/api/");
    }

    private Mono<Void> writeError(
            ServerWebExchange exchange,
            HttpStatus status,
            String message
    ) {

        var response = exchange.getResponse();

        response.setStatusCode(status);

        response.getHeaders().setContentType(
                MediaType.APPLICATION_JSON
        );

        response.getHeaders().set(
                HttpHeaders.CACHE_CONTROL,
                "no-store"
        );

        if (status == HttpStatus.UNAUTHORIZED) {

            response.getHeaders().set(
                    HttpHeaders.WWW_AUTHENTICATE,
                    "Bearer"
            );
        }

        Map<String, Object> errorResponse = Map.of(
                "timestamp", Instant.now().toString(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", message,
                "path", exchange.getRequest().getPath().value(),
                "fieldErrors", Map.of()
        );

        byte[] body = objectMapper.writeValueAsBytes(
                errorResponse
        );

        response.getHeaders().setContentLength(
                body.length
        );

        DataBuffer buffer = response.bufferFactory()
                .wrap(body);

        return response.writeWith(
                Mono.just(buffer)
        );
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
