package com.knowledge.cleancode.ch01_naming.good;

import java.util.List;

/**
 * VÍ DỤ CODE "SẠCH" (GOOD):
 * Chỉ cần đọc tên class, tên hàm, tên tham số là hiểu ngay mục đích mà không cần comment.
 */
public class FlaggedCellFinder {

    public List<Cell> findFlaggedCells(List<Cell> gameBoard) {
        return gameBoard.stream()
                .filter(Cell::isFlagged)
                .toList();
    }
}
