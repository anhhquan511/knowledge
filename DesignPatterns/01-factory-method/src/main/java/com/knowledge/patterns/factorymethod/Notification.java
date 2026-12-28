package com.knowledge.patterns.factorymethod;

public interface Notification {
    String channel();
    String send(String recipient, String message);
}
