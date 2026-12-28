package com.knowledge.patterns.factorymethod;

public class PushNotification implements Notification {

    @Override
    public String channel() {
        return "PUSH";
    }

    @Override
    public String send(String recipient, String message) {
        return "[PUSH] DeviceToken: " + recipient + " | Payload: " + message;
    }
}
