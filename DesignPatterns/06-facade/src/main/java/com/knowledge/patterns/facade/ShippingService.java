package com.knowledge.patterns.facade;

import java.util.concurrent.atomic.AtomicInteger;

public class ShippingService {

    private final AtomicInteger sequence = new AtomicInteger(1000);

    public String createShipment(String productSku, int quantity, String address) {
        return "SHIP-" + productSku + "-" + sequence.incrementAndGet();
    }
}
