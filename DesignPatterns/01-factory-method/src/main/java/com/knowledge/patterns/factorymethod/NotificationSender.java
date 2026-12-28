package com.knowledge.patterns.factorymethod;

import java.util.Objects;

/**
 * Creator: định nghĩa luồng gửi cảnh báo chung, nhưng ủy quyền việc tạo Notification cụ thể
 * cho các lớp con thông qua Factory Method {@link #createNotification()}.
 */
public abstract class NotificationSender {

    public final String sendAlert(String recipient, String message) {
        if (recipient == null || recipient.isBlank()) {
            throw new IllegalArgumentException("Recipient must not be blank");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message must not be blank");
        }

        Notification notification = Objects.requireNonNull(
                createNotification(),
                "Factory method must not return null"
        );
        String formattedMessage = "[ALERT] " + message.trim();
        return notification.send(recipient.trim(), formattedMessage);
    }

    /**
     * Factory Method — lớp con override để chọn Concrete Product.
     */
    protected abstract Notification createNotification();
}
