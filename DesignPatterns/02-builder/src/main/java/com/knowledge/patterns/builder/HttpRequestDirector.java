package com.knowledge.patterns.builder;

/**
 * Director (tùy chọn): đóng gói các công thức dựng HttpRequest lặp đi lặp lại.
 */
public final class HttpRequestDirector {

    private HttpRequestDirector() {
    }

    public static HttpRequest jsonPost(String url, String jsonBody) {
        return HttpRequest.builder(HttpMethod.POST, url)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .body(jsonBody)
                .timeoutSeconds(15)
                .build();
    }

    public static HttpRequest authorizedGet(String url, String bearerToken) {
        return HttpRequest.builder(HttpMethod.GET, url)
                .header("Authorization", "Bearer " + bearerToken)
                .header("Accept", "application/json")
                .timeoutSeconds(10)
                .build();
    }
}
