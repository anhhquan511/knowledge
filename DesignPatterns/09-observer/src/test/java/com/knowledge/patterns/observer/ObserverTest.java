package com.knowledge.patterns.observer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ObserverTest {

    @Test
    void shouldNotifyAllSubscribedListenersOnStatusChange() {
        OrderEventPublisher publisher = new OrderEventPublisher();
        EmailAlertListener emailListener = new EmailAlertListener();
        InventorySyncListener inventoryListener = new InventorySyncListener();
        AuditLogListener auditListener = new AuditLogListener();

        publisher.subscribe(emailListener);
        publisher.subscribe(inventoryListener);
        publisher.subscribe(auditListener);

        publisher.updateOrderStatus("ORD-1", OrderStatus.CREATED);
        publisher.updateOrderStatus("ORD-1", OrderStatus.PAID);
        publisher.updateOrderStatus("ORD-1", OrderStatus.CANCELLED);

        assertEquals(1, emailListener.getSentEmails().size());
        assertEquals(2, inventoryListener.getActions().size());
        assertEquals(3, auditListener.getLogs().size());
    }

    @Test
    void shouldStopNotifyingAfterUnsubscribe() {
        OrderEventPublisher publisher = new OrderEventPublisher();
        AuditLogListener auditListener = new AuditLogListener();

        publisher.subscribe(auditListener);
        publisher.updateOrderStatus("ORD-2", OrderStatus.CREATED);

        publisher.unsubscribe(auditListener);
        publisher.updateOrderStatus("ORD-2", OrderStatus.PAID);

        assertEquals(1, auditListener.getLogs().size());
    }
}
