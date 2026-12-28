package com.knowledge.patterns.factorymethod;

public class EmailNotification implements Notification {

    @Override
    public String channel() {
        return "EMAIL";
    }

    @Override
    public String send(String recipient, String message) {
        return "[EMAIL] To: " + recipient + " | Subject: System Alert | Body: " + message;
    }
}
