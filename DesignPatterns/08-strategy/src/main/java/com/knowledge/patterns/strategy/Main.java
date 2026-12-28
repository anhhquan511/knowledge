package com.knowledge.patterns.strategy;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        ShipmentInfo shipment = new ShipmentInfo(2.5, 12.0, new BigDecimal("850000"));

        ShippingCalculator calculator = new ShippingCalculator(new StandardShippingStrategy());
        System.out.println("Standard fee : " + calculator.calculateFee(shipment) + " VND");

        calculator.setStrategy(new ExpressShippingStrategy());
        System.out.println("Express fee  : " + calculator.calculateFee(shipment) + " VND");

        calculator.setStrategy(new SameDayShippingStrategy());
        System.out.println("Same-day fee : " + calculator.calculateFee(shipment) + " VND");

        // Tận dụng Java Lambda cho một chiến lược khuyến mãi ngắn gọn
        calculator.setStrategy(info ->
                info.orderTotal().compareTo(new BigDecimal("500000")) >= 0
                        ? BigDecimal.ZERO
                        : new BigDecimal("20000")
        );
        System.out.println("Promo lambda : " + calculator.calculateFee(shipment) + " VND");
    }
}
