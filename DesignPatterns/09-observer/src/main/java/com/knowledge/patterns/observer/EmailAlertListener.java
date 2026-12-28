package com.knowledge.patterns.observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EmailAlertListener implements OrderEventListener {

    private final List<String> sentEmails = new ArrayList<>();

    @Override
    public void onOrderEvent(OrderEvent event) {
        if (event.status() == OrderStatus.PAID || event.status() == OrderStatus.SHIPPED) {
            sentEmails.add("Email sent: Order " + event.orderId() + " is now " + event.status());
        }
    }

    public List<String> getSentEmails() {
        return Collections.unmodifiableList(sentEmails);
    }
}
