package com.knowledge.solid.s_srp.good;

import java.util.Locale;

/**
 * Trách nhiệm duy nhất: Định dạng hóa đơn để hiển thị/in ấn (mẫu của CSKH/Vận hành).
 */
public class InvoiceFormatter {

    public String formatReceipt(Invoice invoice, double totalAmount) {
        return String.format(
                Locale.US,
                "INVOICE #%s | Customer: %s | Total: %.2f",
                invoice.id(),
                invoice.customerName(),
                totalAmount
        );
    }
}
