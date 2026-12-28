package com.knowledge.patterns.proxy;

public class Main {
    public static void main(String[] args) {
        DatabaseReportService realService = new DatabaseReportService();
        ReportService proxy = new ReportServiceProxy(realService);

        UserContext analyst = new UserContext("minh", UserRole.ANALYST);
        UserContext guest = new UserContext("visitor", UserRole.GUEST);

        System.out.println("1st call (cache miss): " + proxy.fetchReport(analyst, "Q4-REVENUE"));
        System.out.println("2nd call (cache hit) : " + proxy.fetchReport(analyst, "Q4-REVENUE"));
        System.out.println("Total real DB queries: " + realService.getQueryCount());

        try {
            proxy.fetchReport(guest, "Q4-REVENUE");
        } catch (SecurityException ex) {
            System.out.println("Blocked unauthorized call: " + ex.getMessage());
        }
    }
}
