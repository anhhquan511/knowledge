package com.knowledge.solid.d_dip.good;

/**
 * Abstraction gửi thông báo — có thể là Email, SMS, Zalo hoặc Fake khi test.
 */
public interface NotificationSender {
    String send(String recipient, String message);
}
