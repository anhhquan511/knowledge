package com.knowledge.patterns.builder;

public class Main {
    public static void main(String[] args) {
        HttpRequest searchRequest = HttpRequest.builder(HttpMethod.GET, "https://api.shop.vn/products")
                .queryParam("category", "laptop")
                .queryParam("page", "1")
                .header("Accept", "application/json")
                .timeoutSeconds(10)
                .followRedirects(false)
                .build();

        HttpRequest createOrder = HttpRequestDirector.jsonPost(
                "https://api.shop.vn/orders",
                "{\"productId\": 42, \"quantity\": 2}"
        );

        System.out.println(searchRequest);
        System.out.println(createOrder);
    }
}
