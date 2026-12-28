package com.knowledge.patterns.proxy;

public interface ReportService {
    String fetchReport(UserContext user, String reportId);
}
