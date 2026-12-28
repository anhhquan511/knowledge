package com.knowledge.patterns.singleton;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Enum Singleton (Effective Java - Joshua Bloch):
 * Ngắn gọn nhất, thread-safe sẵn, đồng thời chống tạo instance thứ 2 qua Reflection hoặc Serialization.
 */
public enum EnumConfigRegistry {
    INSTANCE;

    private final Map<String, String> features = new ConcurrentHashMap<>();

    EnumConfigRegistry() {
        features.put("darkMode", "true");
        features.put("betaSearch", "false");
    }

    public boolean isFeatureEnabled(String featureName) {
        return Boolean.parseBoolean(features.getOrDefault(featureName, "false"));
    }

    public void setFeature(String featureName, boolean enabled) {
        features.put(featureName, Boolean.toString(enabled));
    }
}
