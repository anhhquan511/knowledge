package com.knowledge.cleancode.ch01_naming.exercise;

import java.util.Set;

/**
 * BÀI TẬP THỰC HÀNH BÀI 1 — MEANINGFUL NAMES
 *
 * Bối cảnh nghiệp vụ (E-commerce):
 * Class này tính tổng số tiền khách hàng phải thanh toán cho một đơn hàng
 * và kiểm tra đơn hàng có đủ điều kiện dùng mã giảm giá đặc biệt hay không.
 *
 * Luật nghiệp vụ hiện tại:
 * 1. Hàm calc(a, b, c):
 *    - a: danh sách giá từng sản phẩm (VND)
 *    - b: loại khách hàng (0 = thường, 1 = thành viên giảm 5%, 2 = VIP giảm 15%)
 *    - c: có dùng giao hàng nhanh hay không (true = có)
 *    - Phí giao hàng tiêu chuẩn là 30_000 VND; miễn phí nếu tiền hàng sau giảm >= 500_000 VND.
 *    - Nếu giao hàng nhanh thì cộng thêm 20_000 VND (luôn tính kể cả khi miễn phí ship thường).
 *
 * 2. Hàm chk(itemList, amt, flg):
 *    - Kiểm tra đủ điều kiện áp dụng mã giảm giá đặc biệt:
 *      + Khách chưa bị khóa tài khoản (flg == false)
 *      + Đơn có ít nhất 2 sản phẩm khác nhau
 *      + Tổng tiền >= 300_000 VND
 *
 * NHIỆM VỤ CỦA BẠN:
 * - Tìm tất cả vấn đề về đặt tên trong class này (tên class, hàm, biến, tham số, magic numbers, tên sai kiểu dữ liệu...).
 * - Refactor toàn bộ cho thật rõ nghĩa theo các nguyên tắc trong notes/01-meaningful-names.md.
 * - Gợi ý: Có thể tách hằng số (static final), tạo enum cho loại khách hàng, đổi tên hàm/class
 *   và cập nhật tương ứng trong OrderProcTest.java rồi chạy lại test cho xanh 100%!
 */
public class OrderProc {

    public double calc(double[] a, int b, boolean c) {
        double t = 0;
        for (int i = 0; i < a.length; i++) {
            t += a[i];
        }

        double d = 0;
        if (b == 1) {
            d = t * 0.05;
        } else if (b == 2) {
            d = t * 0.15;
        }

        double res = t - d;

        double s = 0;
        if (res < 500_000) {
            s = 30_000;
        }
        if (c) {
            s += 20_000;
        }

        return res + s;
    }

    public boolean chk(Set<String> itemList, double amt, boolean flg) {
        if (flg) {
            return false;
        }
        return itemList != null && itemList.size() >= 2 && amt >= 300_000;
    }
}
