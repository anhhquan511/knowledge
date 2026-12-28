package com.knowledge.solid.s_srp;

import com.knowledge.solid.s_srp.bad.BadInvoiceManager;
import com.knowledge.solid.s_srp.good.InMemoryInvoiceRepository;
import com.knowledge.solid.s_srp.good.Invoice;
import com.knowledge.solid.s_srp.good.InvoiceCalculator;
import com.knowledge.solid.s_srp.good.InvoiceFormatter;
import com.knowledge.solid.s_srp.good.InvoiceService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SrpExampleTest {

    @Test
    void goodDesignSeparatesCalculationFormattingAndPersistence() {
        Invoice invoice = new Invoice(
                "INV-001",
                "Nguyen Van A",
                List.of(
                        new Invoice.LineItem("Clean Code Book", 200_000, 1),
                        new Invoice.LineItem("Notebook", 50_000, 2)
                ),
                0.10
        );

        InvoiceCalculator calculator = new InvoiceCalculator();
        InvoiceFormatter formatter = new InvoiceFormatter();
        InMemoryInvoiceRepository repository = new InMemoryInvoiceRepository();
        InvoiceService service = new InvoiceService(calculator, formatter, repository);

        String receipt = service.processAndGenerateReceipt(invoice);

        assertEquals(330_000.0, calculator.calculateTotal(invoice), 0.01);
        assertEquals("INVOICE #INV-001 | Customer: Nguyen Van A | Total: 330000.00", receipt);
        assertTrue(repository.findById("INV-001").isPresent());
        assertEquals(1, repository.count());
    }

    @Test
    void badManagerCombinesAllResponsibilitiesInOneClass() {
        BadInvoiceManager badManager = new BadInvoiceManager();
        List<Double> prices = List.of(200_000.0, 100_000.0);

        String receipt = badManager.formatReceipt("INV-001", "Nguyen Van A", prices, 0.10);
        badManager.saveToDatabase("INV-001", "Nguyen Van A", prices, 0.10);

        assertEquals("INVOICE #INV-001 | Customer: Nguyen Van A | Total: 330000.00", receipt);
        assertEquals(1, badManager.getSavedRecords().size());
    }
}
