package com.knowledge.patterns.chainofresponsibility;

import java.util.Set;

public class Main {
    public static void main(String[] args) {
        RequestMiddleware pipeline = RequestMiddleware.link(
                new AuthenticationMiddleware(Set.of("key-123")),
                new AuthorizationMiddleware("ADMIN"),
                new RateLimitMiddleware(2),
                new PayloadValidationMiddleware(),
                new BusinessHandlerMiddleware()
        );

        System.out.println("1. Missing key  -> " + pipeline.handle(new ApiRequest("/admin/users", null, "ADMIN", "10.0.0.1", "{}")));
        System.out.println("2. Wrong role   -> " + pipeline.handle(new ApiRequest("/admin/users", "key-123", "USER", "10.0.0.1", "{}")));
        System.out.println("3. Valid #1     -> " + pipeline.handle(new ApiRequest("/admin/users", "key-123", "ADMIN", "10.0.0.1", "{\"name\":\"An\"}")));
        System.out.println("4. Empty body   -> " + pipeline.handle(new ApiRequest("/admin/users", "key-123", "ADMIN", "10.0.0.1", "   ")));
        System.out.println("5. Rate limited -> " + pipeline.handle(new ApiRequest("/admin/users", "key-123", "ADMIN", "10.0.0.1", "{\"name\":\"Binh\"}")));
    }
}
