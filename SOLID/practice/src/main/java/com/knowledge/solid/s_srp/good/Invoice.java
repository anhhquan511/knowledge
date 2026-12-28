package com.knowledge.solid.s_srp.good;

import java.util.List;

/**
 * Domain model biểu diễn hóa đơn (Java 17 record).
 */
public record Invoice(String id, String customerName, List<LineItem> items, double taxRate) {

    public record LineItem(String productName, double unitPrice, int quantity) {
        public double lineTotal() {
            return unitPrice * quantity;
        }
    }
}
