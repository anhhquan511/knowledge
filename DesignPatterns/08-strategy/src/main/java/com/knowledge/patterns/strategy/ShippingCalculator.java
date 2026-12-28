package com.knowledge.patterns.strategy;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Context: ủy quyền việc tính phí cho ShippingFeeStrategy hiện tại.
 */
public class ShippingCalculator {

    private ShippingFeeStrategy strategy;

    public ShippingCalculator(ShippingFeeStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "ShippingFeeStrategy must not be null");
    }

    public void setStrategy(ShippingFeeStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "ShippingFeeStrategy must not be null");
    }

    public BigDecimal calculateFee(ShipmentInfo shipment) {
        Objects.requireNonNull(shipment, "ShipmentInfo must not be null");
        return strategy.calculate(shipment);
    }
}
