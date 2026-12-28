package com.knowledge.patterns.factorymethod;

public class PushNotificationSender extends NotificationSender {

    @Override
    protected Notification createNotification() {
        return new PushNotification();
    }
}
