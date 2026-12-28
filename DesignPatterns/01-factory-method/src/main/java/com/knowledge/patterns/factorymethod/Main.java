package com.knowledge.patterns.factorymethod;

public class Main {
    public static void main(String[] args) {
        NotificationSender emailSender = new EmailNotificationSender();
        NotificationSender smsSender = new SmsNotificationSender();
        NotificationSender pushSender = new PushNotificationSender();

        System.out.println(emailSender.sendAlert("dev@company.com", "Server CPU > 90%"));
        System.out.println(smsSender.sendAlert("+84901234567", "OTP code is 482910"));
        System.out.println(pushSender.sendAlert("device-token-xyz", "Order #1024 has shipped"));
    }
}
