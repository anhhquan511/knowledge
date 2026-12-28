package com.knowledge.patterns.singleton;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Singleton theo kỹ thuật Bill Pugh (Initialization-on-demand holder idiom):
 * - Lazy initialization: Holder chỉ được JVM load khi getInstance() được gọi lần đầu.
 * - Thread-safe tuyệt đối nhờ cơ chế class initialization của JVM, không tốn chi phí synchronized.
 */
public final class AppConfigManager {

    private final Map<String, String> settings = new ConcurrentHashMap<>();

    private AppConfigManager() {
        settings.put("app.name", "KnowledgeJavaApp");
        settings.put("app.env", "dev");
        settings.put("db.pool.size", "10");
    }

    private static final class Holder {
        private static final AppConfigManager INSTANCE = new AppConfigManager();
    }

    public static AppConfigManager getInstance() {
        return Holder.INSTANCE;
    }

    public String get(String key) {
        return settings.get(key);
    }

    public String getOrDefault(String key, String defaultValue) {
        return settings.getOrDefault(key, defaultValue);
    }

    public void set(String key, String value) {
        Objects.requireNonNull(key, "Config key must not be null");
        Objects.requireNonNull(value, "Config value must not be null");
        settings.put(key, value);
    }
}
