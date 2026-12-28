package com.knowledge.cleancode.ch01_naming.bad;

import java.util.ArrayList;
import java.util.List;

/**
 * VÍ DỤ CODE "BẨN" (BAD):
 * Đọc đoạn code này bạn khó biết:
 * - theList chứa dữ liệu gì?
 * - x[0] là chỉ số nào?
 * - Số 4 mang ý nghĩa gì?
 * - Hàm getThem() trả về cái gì?
 */
public class BadBoardScanner {

    public List<int[]> getThem(List<int[]> theList) {
        List<int[]> list1 = new ArrayList<>();
        for (int[] x : theList) {
            if (x[0] == 4) {
                list1.add(x);
            }
        }
        return list1;
    }
}
