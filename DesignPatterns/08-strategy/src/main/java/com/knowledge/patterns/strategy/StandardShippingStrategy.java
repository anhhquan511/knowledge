package com.knowledge.patterns.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Giao hàng tiêu chuẩn: phí cơ bản 15,000 + 5,000 / kg.
 */
public class StandardShippingStrategy implements ShippingFeeStrategy {

    private static final BigDecimal BASE_FEE = new BigDecimal("15000");
    private static final BigDecimal PER_KG_FEE = new BigDecimal("5000");

    @Override
    public BigDecimal calculate(ShipmentInfo shipment) {
        return BASE_FEE
                .add(PER_KG_FEE.multiply(BigDecimal.valueOf(shipment.weightKg())))
                .setScale(0, RoundingMode.HALF_UP);
    }
}
