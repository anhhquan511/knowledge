package com.knowledge.patterns.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Giao hàng nhanh: phí cơ bản 30,000 + 8,000 / kg + 1,000 / km.
 */
public class ExpressShippingStrategy implements ShippingFeeStrategy {

    private static final BigDecimal BASE_FEE = new BigDecimal("30000");
    private static final BigDecimal PER_KG_FEE = new BigDecimal("8000");
    private static final BigDecimal PER_KM_FEE = new BigDecimal("1000");

    @Override
    public BigDecimal calculate(ShipmentInfo shipment) {
        return BASE_FEE
                .add(PER_KG_FEE.multiply(BigDecimal.valueOf(shipment.weightKg())))
                .add(PER_KM_FEE.multiply(BigDecimal.valueOf(shipment.distanceKm())))
                .setScale(0, RoundingMode.HALF_UP);
    }
}
