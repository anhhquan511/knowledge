package com.knowledge.patterns.chainofresponsibility;

public class AuthorizationMiddleware extends RequestMiddleware {

    private final String requiredRole;

    public AuthorizationMiddleware(String requiredRole) {
        this.requiredRole = requiredRole;
    }

    @Override
    public ApiResponse handle(ApiRequest request) {
        if (request.role() == null || !requiredRole.equalsIgnoreCase(request.role())) {
            return new ApiResponse(403, "Forbidden: requires role " + requiredRole);
        }
        return handleNext(request);
    }
}
