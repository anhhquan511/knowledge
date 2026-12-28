package com.knowledge.solid.s_srp.good;

/**
 * Trách nhiệm duy nhất: Điều phối quy trình xử lý hóa đơn (Orchestrator).
 * Không tự viết chi tiết công thức thuế, format chuỗi hay quản lý cấu trúc lưu trữ.
 */
public class InvoiceService {

    private final InvoiceCalculator calculator;
    private final InvoiceFormatter formatter;
    private final InMemoryInvoiceRepository repository;

    public InvoiceService(
            InvoiceCalculator calculator,
            InvoiceFormatter formatter,
            InMemoryInvoiceRepository repository
    ) {
        this.calculator = calculator;
        this.formatter = formatter;
        this.repository = repository;
    }

    public String processAndGenerateReceipt(Invoice invoice) {
        double total = calculator.calculateTotal(invoice);
        repository.save(invoice);
        return formatter.formatReceipt(invoice, total);
    }
}
