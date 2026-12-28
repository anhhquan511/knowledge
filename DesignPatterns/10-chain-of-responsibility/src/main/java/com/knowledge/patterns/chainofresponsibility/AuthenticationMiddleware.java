package com.knowledge.patterns.chainofresponsibility;

import java.util.Set;

public class AuthenticationMiddleware extends RequestMiddleware {

    private final Set<String> validApiKeys;

    public AuthenticationMiddleware(Set<String> validApiKeys) {
        this.validApiKeys = Set.copyOf(validApiKeys);
    }

    @Override
    public ApiResponse handle(ApiRequest request) {
        if (request.apiKey() == null || !validApiKeys.contains(request.apiKey())) {
            return new ApiResponse(401, "Unauthorized: invalid or missing API key");
        }
        return handleNext(request);
    }
}
