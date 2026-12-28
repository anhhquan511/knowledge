package com.knowledge.solid.s_srp.exercise;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * BÀI TẬP THỰC HÀNH S — SINGLE RESPONSIBILITY PRINCIPLE (SRP)
 *
 * Bối cảnh nghiệp vụ (Quản lý lương nhân sự):
 * Class này hiện đang ôm đồm 3 trách nhiệm thuộc 3 nhóm nghiệp vụ khác nhau:
 * 1. Tính lương thực nhận (net salary) sau thưởng và thuế TNCN (HR / Kế toán).
 * 2. Lưu lịch sử chi trả lương (Hạ tầng / Storage).
 * 3. Xuất báo cáo bảng lương định dạng CSV (Báo cáo / Vận hành).
 *
 * Luật tính lương hiện tại:
 * - Thu nhập gộp (gross) = baseSalary + bonus
 * - Thuế TNCN:
 *   + Nếu gross <= 11_000_000 VND -> thuế = 0
 *   + Nếu gross > 11_000_000 VND  -> thuế = 10% trên phần vượt quá 11_000_000
 * - Lương thực nhận (net) = gross - tax
 *
 * NHIỆM VỤ CỦA BẠN:
 * 1. Tách thành các class có trách nhiệm đơn lẻ:
 *    - PayrollCalculator (tính gross, tax, net salary)
 *    - PayrollRepository (lưu và truy vấn bản ghi lương)
 *    - PayrollCsvExporter (định dạng bảng lương ra chuỗi CSV)
 *    - PayrollService (điều phối 3 thành phần trên)
 * 2. Tạo model/record Employee và PayrollRecord nếu thấy code rõ nghĩa hơn.
 * 3. Cập nhật tương ứng EmployeeReportManagerTest (hoặc viết test mới) và chạy mvn test xanh 100%!
 */
public class EmployeeReportManager {

    private static final double TAX_FREE_THRESHOLD = 11_000_000;
    private static final double TAX_RATE = 0.10;

    private final List<String> payrollHistory = new ArrayList<>();

    public double calculateNetSalary(double baseSalary, double bonus) {
        double gross = baseSalary + bonus;
        double taxableIncome = Math.max(0, gross - TAX_FREE_THRESHOLD);
        double tax = taxableIncome * TAX_RATE;
        return gross - tax;
    }

    public String processPayrollAndExportCsv(String employeeId, String fullName, double baseSalary, double bonus) {
        double netSalary = calculateNetSalary(baseSalary, bonus);

        // Trách nhiệm 2: Lưu lịch sử
        String record = employeeId + "|" + fullName + "|" + String.format(Locale.US, "%.0f", netSalary);
        payrollHistory.add(record);

        // Trách nhiệm 3: Xuất báo cáo CSV
        return "employeeId,fullName,netSalary\n"
                + employeeId + "," + fullName + "," + String.format(Locale.US, "%.0f", netSalary);
    }

    public List<String> getPayrollHistory() {
        return Collections.unmodifiableList(payrollHistory);
    }
}
