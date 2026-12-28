package com.knowledge.patterns.observer;

public class Main {
    public static void main(String[] args) {
        OrderEventPublisher publisher = new OrderEventPublisher();

        EmailAlertListener emailListener = new EmailAlertListener();
        InventorySyncListener inventoryListener = new InventorySyncListener();
        AuditLogListener auditListener = new AuditLogListener();

        publisher.subscribe(emailListener);
        publisher.subscribe(inventoryListener);
        publisher.subscribe(auditListener);

        publisher.updateOrderStatus("ORD-900", OrderStatus.CREATED);
        publisher.updateOrderStatus("ORD-900", OrderStatus.PAID);
        publisher.updateOrderStatus("ORD-900", OrderStatus.SHIPPED);

        publisher.unsubscribe(emailListener);
        publisher.updateOrderStatus("ORD-900", OrderStatus.DELIVERED);

        System.out.println("Emails    : " + emailListener.getSentEmails());
        System.out.println("Inventory : " + inventoryListener.getActions());
        System.out.println("Audit logs: " + auditListener.getLogs());
    }
}
