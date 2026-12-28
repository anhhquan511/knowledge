package com.knowledge.patterns.factorymethod;

public class SmsNotificationSender extends NotificationSender {

    @Override
    protected Notification createNotification() {
        return new SmsNotification();
    }
}
