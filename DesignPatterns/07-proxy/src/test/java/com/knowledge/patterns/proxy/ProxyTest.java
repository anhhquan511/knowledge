package com.knowledge.patterns.proxy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProxyTest {

    @Test
    void shouldCacheReportAndAvoidRepeatedDatabaseQueries() {
        DatabaseReportService realService = new DatabaseReportService();
        ReportServiceProxy proxy = new ReportServiceProxy(realService);
        UserContext admin = new UserContext("admin", UserRole.ADMIN);

        String first = proxy.fetchReport(admin, "SALES-2026");
        String second = proxy.fetchReport(admin, "SALES-2026");

        assertEquals(first, second);
        assertEquals(1, realService.getQueryCount(), "Second call must be served from cache");

        proxy.clearCache();
        proxy.fetchReport(admin, "SALES-2026");
        assertEquals(2, realService.getQueryCount(), "After clearing cache, real DB should be queried again");
    }

    @Test
    void shouldDenyUnauthorizedUsersWithoutTouchingRealService() {
        DatabaseReportService realService = new DatabaseReportService();
        ReportService proxy = new ReportServiceProxy(realService);
        UserContext guest = new UserContext("guest01", UserRole.GUEST);

        assertThrows(SecurityException.class, () -> proxy.fetchReport(guest, "SALES-2026"));
        assertEquals(0, realService.getQueryCount(), "Unauthorized request must never reach real service");
    }
}
