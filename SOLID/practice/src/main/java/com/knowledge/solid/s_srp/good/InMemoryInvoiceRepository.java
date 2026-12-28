package com.knowledge.solid.s_srp.good;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Trách nhiệm duy nhất: Lưu trữ và truy vấn hóa đơn (tầng lưu trữ).
 */
public class InMemoryInvoiceRepository {

    private final Map<String, Invoice> storage = new LinkedHashMap<>();

    public void save(Invoice invoice) {
        storage.put(invoice.id(), invoice);
    }

    public Optional<Invoice> findById(String invoiceId) {
        return Optional.ofNullable(storage.get(invoiceId));
    }

    public int count() {
        return storage.size();
    }
}
