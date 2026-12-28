package com.knowledge.patterns.facade;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        InventoryService inventory = new InventoryService();
        inventory.addStock("MACBOOK-M3", 3);

        NotificationService notification = new NotificationService();
        OrderFacade orderFacade = new OrderFacade(
                inventory,
                new PaymentService(new BigDecimal("5000.00")),
                new ShippingService(),
                notification
        );

        OrderConfirmation result = orderFacade.placeOrder(new OrderRequest(
                "alice@example.com",
                "MACBOOK-M3",
                1,
                new BigDecimal("1999.00"),
                "123 Nguyen Hue, HCMC"
        ));

        System.out.println("Confirmation: " + result);
        System.out.println("Remaining stock: " + inventory.getAvailableStock("MACBOOK-M3"));
        System.out.println("Notifications: " + notification.getSentNotifications());
    }
}
