package com.knowledge.patterns.strategy;

import java.math.BigDecimal;

@FunctionalInterface
public interface ShippingFeeStrategy {
    BigDecimal calculate(ShipmentInfo shipment);
}
