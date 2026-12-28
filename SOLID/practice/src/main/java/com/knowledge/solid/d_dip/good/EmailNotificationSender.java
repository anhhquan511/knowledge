package com.knowledge.solid.d_dip.good;

public class EmailNotificationSender implements NotificationSender {

    @Override
    public String send(String recipient, String message) {
        return "EMAIL_TO[" + recipient + "]: " + message;
    }
}
