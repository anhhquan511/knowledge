package com.knowledge.patterns.chainofresponsibility;

public class BusinessHandlerMiddleware extends RequestMiddleware {

    @Override
    public ApiResponse handle(ApiRequest request) {
        return new ApiResponse(200, "Processed " + request.path() + " with payload: " + request.payload());
    }
}
