package com.knowledge.patterns.factorymethod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FactoryMethodTest {

    @Test
    void shouldSendViaEmailChannel() {
        NotificationSender sender = new EmailNotificationSender();

        String result = sender.sendAlert("user@example.com", "Disk almost full");

        assertEquals("[EMAIL] To: user@example.com | Subject: System Alert | Body: [ALERT] Disk almost full", result);
    }

    @Test
    void shouldSendViaSmsAndPushChannels() {
        NotificationSender smsSender = new SmsNotificationSender();
        NotificationSender pushSender = new PushNotificationSender();

        assertTrue(smsSender.sendAlert("0901234567", "OTP 123456").startsWith("[SMS]"));
        assertTrue(pushSender.sendAlert("token-abc", "New message").startsWith("[PUSH]"));
    }

    @Test
    void shouldExtendWithNewChannelWithoutModifyingCreator() {
        NotificationSender slackSender = new NotificationSender() {
            @Override
            protected Notification createNotification() {
                return new Notification() {
                    @Override
                    public String channel() {
                        return "SLACK";
                    }

                    @Override
                    public String send(String recipient, String message) {
                        return "[SLACK] Channel: " + recipient + " | Msg: " + message;
                    }
                };
            }
        };

        String result = slackSender.sendAlert("#ops-alerts", "Deployment completed");
        assertEquals("[SLACK] Channel: #ops-alerts | Msg: [ALERT] Deployment completed", result);
    }

    @Test
    void shouldValidateRecipientAndMessage() {
        NotificationSender sender = new EmailNotificationSender();
        assertThrows(IllegalArgumentException.class, () -> sender.sendAlert("  ", "Hello"));
        assertThrows(IllegalArgumentException.class, () -> sender.sendAlert("a@b.com", ""));
    }
}
