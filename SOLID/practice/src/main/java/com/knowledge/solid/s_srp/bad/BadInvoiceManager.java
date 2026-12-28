package com.knowledge.solid.s_srp.bad;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * VÍ DỤ VI PHẠM SRP (Single Responsibility Principle):
 * Class này ôm đồm 3 lý do thay đổi khác nhau:
 * 1. Luật tính tiền & thuế VAT (bộ phận Kế toán).
 * 2. Định dạng mẫu hóa đơn in ra (bộ phận Vận hành/CSKH).
 * 3. Cách lưu trữ dữ liệu hóa đơn (team Hạ tầng/DB).
 */
public class BadInvoiceManager {

    private final List<String> savedRecords = new ArrayList<>();

    public double calculateTotal(List<Double> itemPrices, double taxRate) {
        double subtotal = 0;
        for (double price : itemPrices) {
            subtotal += price;
        }
        return subtotal * (1 + taxRate);
    }

    public String formatReceipt(String invoiceId, String customerName, List<Double> itemPrices, double taxRate) {
        double total = calculateTotal(itemPrices, taxRate);
        return "INVOICE #" + invoiceId + " | Customer: " + customerName + " | Total: " + String.format(Locale.US, "%.2f", total);
    }

    public void saveToDatabase(String invoiceId, String customerName, List<Double> itemPrices, double taxRate) {
        double total = calculateTotal(itemPrices, taxRate);
        savedRecords.add(invoiceId + "|" + customerName + "|" + String.format(Locale.US, "%.2f", total));
    }

    public List<String> getSavedRecords() {
        return Collections.unmodifiableList(savedRecords);
    }
}
