package com.knowledge.patterns.factorymethod;

public class SmsNotification implements Notification {

    @Override
    public String channel() {
        return "SMS";
    }

    @Override
    public String send(String recipient, String message) {
        return "[SMS] To: " + recipient + " | Text: " + message;
    }
}
