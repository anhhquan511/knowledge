package com.knowledge.patterns.builder;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Immutable HttpRequest được khởi tạo thông qua Fluent Builder.
 */
public final class HttpRequest {

    private final HttpMethod method;
    private final String url;
    private final Map<String, String> headers;
    private final Map<String, String> queryParams;
    private final String body;
    private final int timeoutSeconds;
    private final boolean followRedirects;

    private HttpRequest(Builder builder) {
        this.method = builder.method;
        this.url = builder.url;
        this.headers = Collections.unmodifiableMap(new LinkedHashMap<>(builder.headers));
        this.queryParams = Collections.unmodifiableMap(new LinkedHashMap<>(builder.queryParams));
        this.body = builder.body;
        this.timeoutSeconds = builder.timeoutSeconds;
        this.followRedirects = builder.followRedirects;
    }

    public static Builder builder(HttpMethod method, String url) {
        return new Builder(method, url);
    }

    public HttpMethod getMethod() {
        return method;
    }

    public String getUrl() {
        return url;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public Map<String, String> getQueryParams() {
        return queryParams;
    }

    public String getBody() {
        return body;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public boolean isFollowRedirects() {
        return followRedirects;
    }

    public String fullUrl() {
        if (queryParams.isEmpty()) {
            return url;
        }
        String queryString = queryParams.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining("&"));
        return url + (url.contains("?") ? "&" : "?") + queryString;
    }

    @Override
    public String toString() {
        return method + " " + fullUrl()
                + " | headers=" + headers
                + " | timeout=" + timeoutSeconds + "s"
                + " | followRedirects=" + followRedirects
                + (body != null ? " | body=" + body : "");
    }

    public static final class Builder {
        private final HttpMethod method;
        private final String url;
        private final Map<String, String> headers = new LinkedHashMap<>();
        private final Map<String, String> queryParams = new LinkedHashMap<>();
        private String body;
        private int timeoutSeconds = 30;
        private boolean followRedirects = true;

        private Builder(HttpMethod method, String url) {
            this.method = Objects.requireNonNull(method, "HttpMethod must not be null");
            if (url == null || url.isBlank()) {
                throw new IllegalArgumentException("URL must not be blank");
            }
            this.url = url.trim();
        }

        public Builder header(String name, String value) {
            Objects.requireNonNull(name, "Header name must not be null");
            Objects.requireNonNull(value, "Header value must not be null");
            this.headers.put(name, value);
            return this;
        }

        public Builder queryParam(String key, String value) {
            Objects.requireNonNull(key, "Query param key must not be null");
            Objects.requireNonNull(value, "Query param value must not be null");
            this.queryParams.put(key, value);
            return this;
        }

        public Builder body(String body) {
            this.body = body;
            return this;
        }

        public Builder timeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
            return this;
        }

        public Builder followRedirects(boolean followRedirects) {
            this.followRedirects = followRedirects;
            return this;
        }

        public HttpRequest build() {
            if (timeoutSeconds <= 0) {
                throw new IllegalStateException("Timeout must be greater than 0");
            }
            if (method == HttpMethod.GET && body != null && !body.isBlank()) {
                throw new IllegalStateException("GET request must not contain a request body");
            }
            return new HttpRequest(this);
        }
    }
}
