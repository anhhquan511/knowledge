package com.knowledge.patterns.chainofresponsibility;

public class PayloadValidationMiddleware extends RequestMiddleware {

    @Override
    public ApiResponse handle(ApiRequest request) {
        if (request.payload() == null || request.payload().isBlank()) {
            return new ApiResponse(400, "Bad Request: payload must not be empty");
        }
        return handleNext(request);
    }
}
