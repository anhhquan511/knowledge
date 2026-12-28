package com.knowledge.patterns.builder;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BuilderTest {

    @Test
    void shouldBuildHttpRequestWithDefaults() {
        HttpRequest request = HttpRequest.builder(HttpMethod.GET, "https://example.com/health").build();

        assertEquals(HttpMethod.GET, request.getMethod());
        assertEquals("https://example.com/health", request.fullUrl());
        assertEquals(30, request.getTimeoutSeconds());
        assertTrue(request.isFollowRedirects());
        assertTrue(request.getHeaders().isEmpty());
    }

    @Test
    void shouldBuildFullUrlWithQueryParamsAndRemainImmutable() {
        HttpRequest request = HttpRequest.builder(HttpMethod.GET, "https://api.example.com/items")
                .queryParam("q", "java")
                .queryParam("limit", "20")
                .header("X-Client", "demo")
                .timeoutSeconds(5)
                .build();

        assertEquals("https://api.example.com/items?q=java&limit=20", request.fullUrl());
        assertThrows(UnsupportedOperationException.class, () -> request.getHeaders().put("A", "B"));
    }

    @Test
    void shouldUseDirectorPresets() {
        HttpRequest post = HttpRequestDirector.jsonPost("https://api.example.com/users", "{\"name\":\"An\"}");
        assertEquals(HttpMethod.POST, post.getMethod());
        assertEquals("application/json", post.getHeaders().get("Content-Type"));
        assertEquals("{\"name\":\"An\"}", post.getBody());

        HttpRequest authGet = HttpRequestDirector.authorizedGet("https://api.example.com/me", "secret-token");
        assertEquals("Bearer secret-token", authGet.getHeaders().get("Authorization"));
    }

    @Test
    void shouldRejectInvalidCombinationsOnBuild() {
        assertThrows(IllegalStateException.class, () ->
                HttpRequest.builder(HttpMethod.GET, "https://api.example.com")
                        .body("not allowed")
                        .build()
        );
        assertThrows(IllegalStateException.class, () ->
                HttpRequest.builder(HttpMethod.POST, "https://api.example.com")
                        .timeoutSeconds(0)
                        .build()
        );
    }
}
