package com.knowledge.patterns.facade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NotificationService {

    private final List<String> sentNotifications = new ArrayList<>();

    public void sendOrderConfirmation(String email, String trackingCode) {
        sentNotifications.add("To: " + email + " | Order confirmed, tracking=" + trackingCode);
    }

    public List<String> getSentNotifications() {
        return Collections.unmodifiableList(sentNotifications);
    }
}
