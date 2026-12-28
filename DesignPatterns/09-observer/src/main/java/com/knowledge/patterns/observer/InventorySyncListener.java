package com.knowledge.patterns.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InventorySyncListener implements OrderEventListener {

    private final List<String> actions = new ArrayList<>();

    @Override
    public void onOrderEvent(OrderEvent event) {
        if (event.status() == OrderStatus.PAID) {
            actions.add("Deduct stock for " + event.orderId());
        } else if (event.status() == OrderStatus.CANCELLED) {
            actions.add("Restock items for " + event.orderId());
        }
    }

    public List<String> getActions() {
        return Collections.unmodifiableList(actions);
    }
}
