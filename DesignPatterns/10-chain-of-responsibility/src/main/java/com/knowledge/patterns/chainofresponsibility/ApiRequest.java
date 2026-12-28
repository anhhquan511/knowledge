package com.knowledge.patterns.chainofresponsibility;

public record ApiRequest(
        String path,
        String apiKey,
        String role,
        String clientIp,
        String payload
) {
}
