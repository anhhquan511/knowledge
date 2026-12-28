package com.knowledge.solid.s_srp.exercise;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Bộ Unit Test bảo vệ hành vi cho bài tập SRP (EmployeeReportManager).
 * Khi bạn tách thành PayrollCalculator, PayrollRepository, PayrollCsvExporter và PayrollService,
 * hãy cập nhật hoặc bổ sung test tương ứng để đảm bảo toàn bộ nghiệp vụ vẫn pass 100%.
 */
class EmployeeReportManagerTest {

    @Test
    void shouldNotChargeTaxWhenGrossSalaryIsWithinTaxFreeThreshold() {
        EmployeeReportManager manager = new EmployeeReportManager();

        double net = manager.calculateNetSalary(9_000_000, 2_000_000);

        assertEquals(11_000_000, net, 0.01);
    }

    @Test
    void shouldChargeTenPercentTaxOnAmountExceedingThreshold() {
        EmployeeReportManager manager = new EmployeeReportManager();

        // gross = 16_000_000 -> taxable = 5_000_000 -> tax = 500_000 -> net = 15_500_000
        double net = manager.calculateNetSalary(14_000_000, 2_000_000);

        assertEquals(15_500_000, net, 0.01);
    }

    @Test
    void shouldSaveHistoryAndExportCsvReport() {
        EmployeeReportManager manager = new EmployeeReportManager();

        String csv = manager.processPayrollAndExportCsv("EMP-01", "Tran Thi B", 14_000_000, 2_000_000);

        assertEquals("employeeId,fullName,netSalary\nEMP-01,Tran Thi B,15500000", csv);
        assertEquals(1, manager.getPayrollHistory().size());
        assertEquals("EMP-01|Tran Thi B|15500000", manager.getPayrollHistory().get(0));
    }
}
