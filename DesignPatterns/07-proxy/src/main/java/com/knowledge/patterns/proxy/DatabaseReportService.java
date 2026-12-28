package com.knowledge.patterns.proxy;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * RealSubject: giả lập truy vấn báo cáo tốn tài nguyên từ Database.
 */
public class DatabaseReportService implements ReportService {

    private final AtomicInteger queryCount = new AtomicInteger(0);

    @Override
    public String fetchReport(UserContext user, String reportId) {
        int currentQuery = queryCount.incrementAndGet();
        return "Report[" + reportId + "] (loaded from DB, query #" + currentQuery + ")";
    }

    public int getQueryCount() {
        return queryCount.get();
    }
}
