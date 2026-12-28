package com.knowledge.patterns.facade;

import java.math.BigDecimal;

public class PaymentService {

    private final BigDecimal maxAllowedAmount;

    public PaymentService(BigDecimal maxAllowedAmount) {
        this.maxAllowedAmount = maxAllowedAmount;
    }

    public boolean charge(String customerEmail, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        return amount.compareTo(maxAllowedAmount) <= 0;
    }
}
