package com.knowledge.patterns.chainofresponsibility;

/**
 * Base Handler cho chuỗi xử lý HTTP Middleware.
 */
public abstract class RequestMiddleware {

    private RequestMiddleware next;

    public static RequestMiddleware link(RequestMiddleware first, RequestMiddleware... chain) {
        RequestMiddleware head = first;
        for (RequestMiddleware nextInChain : chain) {
            head.next = nextInChain;
            head = nextInChain;
        }
        return first;
    }

    public abstract ApiResponse handle(ApiRequest request);

    protected final ApiResponse handleNext(ApiRequest request) {
        if (next == null) {
            return new ApiResponse(200, "Passed all middleware checks");
        }
        return next.handle(request);
    }
}
