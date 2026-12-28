package com.knowledge.cleancode.ch01_naming.good;

/**
 * Dùng Java 17 record + enum để thể hiện rõ mô hình nghiệp vụ (Game Minesweeper).
 */
public record Cell(int row, int column, Status status) {

    public enum Status {
        EMPTY,
        REVEALED,
        MINE,
        FLAGGED
    }

    public boolean isFlagged() {
        return status == Status.FLAGGED;
    }
}
