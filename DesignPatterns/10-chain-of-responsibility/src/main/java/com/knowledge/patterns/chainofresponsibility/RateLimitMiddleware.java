package com.knowledge.patterns.chainofresponsibility;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class RateLimitMiddleware extends RequestMiddleware {

    private final int maxRequestsPerIp;
    private final Map<String, AtomicInteger> countersByIp = new ConcurrentHashMap<>();

    public RateLimitMiddleware(int maxRequestsPerIp) {
        this.maxRequestsPerIp = maxRequestsPerIp;
    }

    @Override
    public ApiResponse handle(ApiRequest request) {
        int currentCount = countersByIp
                .computeIfAbsent(request.clientIp(), ip -> new AtomicInteger(0))
                .incrementAndGet();

        if (currentCount > maxRequestsPerIp) {
            return new ApiResponse(429, "Too Many Requests from IP " + request.clientIp());
        }
        return handleNext(request);
    }
}
