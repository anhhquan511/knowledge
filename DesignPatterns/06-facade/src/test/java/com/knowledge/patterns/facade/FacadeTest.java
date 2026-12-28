package com.knowledge.patterns.facade;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FacadeTest {

    @Test
    void shouldCoordinateAllSubsystemsOnSuccessfulOrder() {
        InventoryService inventory = new InventoryService();
        inventory.addStock("SKU-01", 5);
        NotificationService notification = new NotificationService();

        OrderFacade facade = new OrderFacade(
                inventory,
                new PaymentService(new BigDecimal("1000.00")),
                new ShippingService(),
                notification
        );

        OrderConfirmation confirmation = facade.placeOrder(new OrderRequest(
                "buyer@example.com", "SKU-01", 2, new BigDecimal("250.00"), "Hanoi"
        ));

        assertTrue(confirmation.success());
        assertNotNull(confirmation.trackingCode());
        assertEquals(3, inventory.getAvailableStock("SKU-01"));
        assertEquals(1, notification.getSentNotifications().size());
    }

    @Test
    void shouldFailImmediatelyWhenOutOfStock() {
        InventoryService inventory = new InventoryService();
        inventory.addStock("SKU-01", 1);
        NotificationService notification = new NotificationService();

        OrderFacade facade = new OrderFacade(
                inventory,
                new PaymentService(new BigDecimal("1000.00")),
                new ShippingService(),
                notification
        );

        OrderConfirmation confirmation = facade.placeOrder(new OrderRequest(
                "buyer@example.com", "SKU-01", 3, new BigDecimal("300.00"), "Hanoi"
        ));

        assertFalse(confirmation.success());
        assertEquals(1, inventory.getAvailableStock("SKU-01"));
        assertTrue(notification.getSentNotifications().isEmpty());
    }

    @Test
    void shouldReleaseReservedStockWhenPaymentFails() {
        InventoryService inventory = new InventoryService();
        inventory.addStock("SKU-01", 5);
        NotificationService notification = new NotificationService();

        OrderFacade facade = new OrderFacade(
                inventory,
                new PaymentService(new BigDecimal("100.00")),
                new ShippingService(),
                notification
        );

        OrderConfirmation confirmation = facade.placeOrder(new OrderRequest(
                "buyer@example.com", "SKU-01", 2, new BigDecimal("500.00"), "Hanoi"
        ));

        assertFalse(confirmation.success());
        assertEquals(5, inventory.getAvailableStock("SKU-01"), "Stock must be restored after payment failure");
        assertTrue(notification.getSentNotifications().isEmpty());
    }
}
