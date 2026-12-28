package com.knowledge.patterns.factorymethod;

public class EmailNotificationSender extends NotificationSender {

    @Override
    protected Notification createNotification() {
        return new EmailNotification();
    }
}
