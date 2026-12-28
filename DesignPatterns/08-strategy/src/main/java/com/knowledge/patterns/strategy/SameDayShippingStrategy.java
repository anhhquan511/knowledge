package com.knowledge.patterns.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Giao hỏa tốc trong ngày: đồng giá 60,000 + 2,500 / km (chỉ hỗ trợ <= 30 km).
 */
public class SameDayShippingStrategy implements ShippingFeeStrategy {

    private static final BigDecimal BASE_FEE = new BigDecimal("60000");
    private static final BigDecimal PER_KM_FEE = new BigDecimal("2500");

    @Override
    public BigDecimal calculate(ShipmentInfo shipment) {
        if (shipment.distanceKm() > 30) {
            throw new IllegalArgumentException("Same-day shipping is only available within 30 km");
        }
        return BASE_FEE
                .add(PER_KM_FEE.multiply(BigDecimal.valueOf(shipment.distanceKm())))
                .setScale(0, RoundingMode.HALF_UP);
    }
}
