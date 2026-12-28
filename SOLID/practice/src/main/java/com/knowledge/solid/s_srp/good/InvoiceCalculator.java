package com.knowledge.solid.s_srp.good;

/**
 * Trách nhiệm duy nhất: Tính toán số tiền hóa đơn (luật Kế toán).
 */
public class InvoiceCalculator {

    public double calculateSubtotal(Invoice invoice) {
        return invoice.items().stream()
                .mapToDouble(Invoice.LineItem::lineTotal)
                .sum();
    }

    public double calculateTax(Invoice invoice) {
        return calculateSubtotal(invoice) * invoice.taxRate();
    }

    public double calculateTotal(Invoice invoice) {
        return calculateSubtotal(invoice) + calculateTax(invoice);
    }
}
