package com.knowledge.patterns.strategy;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class StrategyTest {

    @Test
    void shouldSwitchStrategiesAtRuntime() {
        ShipmentInfo shipment = new ShipmentInfo(2.0, 10.0, new BigDecimal("300000"));
        ShippingCalculator calculator = new ShippingCalculator(new StandardShippingStrategy());

        assertEquals(new BigDecimal("25000"), calculator.calculateFee(shipment));

        calculator.setStrategy(new ExpressShippingStrategy());
        assertEquals(new BigDecimal("56000"), calculator.calculateFee(shipment));

        calculator.setStrategy(new SameDayShippingStrategy());
        assertEquals(new BigDecimal("85000"), calculator.calculateFee(shipment));
    }

    @Test
    void shouldSupportLambdaAsInlineStrategy() {
        ShipmentInfo largeOrder = new ShipmentInfo(1.5, 50.0, new BigDecimal("1000000"));
        ShippingFeeStrategy freeOver500k = info ->
                info.orderTotal().compareTo(new BigDecimal("500000")) >= 0
                        ? BigDecimal.ZERO
                        : new BigDecimal("25000");

        ShippingCalculator calculator = new ShippingCalculator(freeOver500k);
        assertEquals(BigDecimal.ZERO, calculator.calculateFee(largeOrder));
    }

    @Test
    void shouldRejectSameDayWhenDistanceExceedsLimit() {
        ShipmentInfo farShipment = new ShipmentInfo(1.0, 45.0, new BigDecimal("200000"));
        ShippingCalculator calculator = new ShippingCalculator(new SameDayShippingStrategy());

        assertThrows(IllegalArgumentException.class, () -> calculator.calculateFee(farShipment));
    }
}
