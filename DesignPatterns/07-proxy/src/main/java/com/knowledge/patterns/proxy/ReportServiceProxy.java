package com.knowledge.patterns.proxy;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Protection + Caching Proxy:
 * - Chặn người dùng không đủ quyền trước khi chạm tới DatabaseReportService.
 * - Cache kết quả theo reportId để tránh query lại database nhiều lần.
 */
public class ReportServiceProxy implements ReportService {

    private final ReportService realService;
    private final Map<String, String> cache = new ConcurrentHashMap<>();

    public ReportServiceProxy(ReportService realService) {
        this.realService = Objects.requireNonNull(realService, "Real ReportService must not be null");
    }

    @Override
    public String fetchReport(UserContext user, String reportId) {
        Objects.requireNonNull(user, "UserContext must not be null");
        if (reportId == null || reportId.isBlank()) {
            throw new IllegalArgumentException("reportId must not be blank");
        }
        if (user.role() != UserRole.ADMIN && user.role() != UserRole.ANALYST) {
            throw new SecurityException("Access denied for user '" + user.username() + "' with role " + user.role());
        }

        return cache.computeIfAbsent(reportId, id -> realService.fetchReport(user, id));
    }

    public void clearCache() {
        cache.clear();
    }
}
