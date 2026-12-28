package com.knowledge.patterns.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AuditLogListener implements OrderEventListener {

    private final List<String> logs = new ArrayList<>();

    @Override
    public void onOrderEvent(OrderEvent event) {
        logs.add("AUDIT: order=" + event.orderId() + ", status=" + event.status());
    }

    public List<String> getLogs() {
        return Collections.unmodifiableList(logs);
    }
}
