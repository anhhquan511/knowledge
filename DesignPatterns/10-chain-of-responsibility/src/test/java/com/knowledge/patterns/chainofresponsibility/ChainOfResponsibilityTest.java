package com.knowledge.patterns.chainofresponsibility;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ChainOfResponsibilityTest {

    private RequestMiddleware buildPipeline(int rateLimit) {
        return RequestMiddleware.link(
                new AuthenticationMiddleware(Set.of("secret-key")),
                new AuthorizationMiddleware("ADMIN"),
                new RateLimitMiddleware(rateLimit),
                new PayloadValidationMiddleware(),
                new BusinessHandlerMiddleware()
        );
    }

    @Test
    void shouldPassThroughEntireChainForValidRequest() {
        RequestMiddleware chain = buildPipeline(5);

        ApiResponse response = chain.handle(
                new ApiRequest("/api/orders", "secret-key", "ADMIN", "192.168.1.10", "{\"item\":\"Book\"}")
        );

        assertEquals(200, response.statusCode());
        assertTrue(response.message().contains("/api/orders"));
    }

    @Test
    void shouldShortCircuitAtEachMiddlewareStage() {
        RequestMiddleware chain = buildPipeline(1);

        ApiResponse unauth = chain.handle(new ApiRequest("/api/orders", "bad-key", "ADMIN", "10.0.0.1", "{}"));
        assertEquals(401, unauth.statusCode());

        ApiResponse forbidden = chain.handle(new ApiRequest("/api/orders", "secret-key", "GUEST", "10.0.0.1", "{}"));
        assertEquals(403, forbidden.statusCode());

        ApiResponse badRequest = chain.handle(new ApiRequest("/api/orders", "secret-key", "ADMIN", "10.0.0.2", " "));
        assertEquals(400, badRequest.statusCode());

        // IP 10.0.0.2 đã dùng 1/1 lượt ở request trước, lượt thứ 2 sẽ bị RateLimit chặn trước Validation
        ApiResponse rateLimited = chain.handle(new ApiRequest("/api/orders", "secret-key", "ADMIN", "10.0.0.2", "{\"ok\":true}"));
        assertEquals(429, rateLimited.statusCode());
    }
}
