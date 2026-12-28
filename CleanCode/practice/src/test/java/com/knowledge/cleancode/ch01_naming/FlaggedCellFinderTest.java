package com.knowledge.cleancode.ch01_naming;

import com.knowledge.cleancode.ch01_naming.bad.BadBoardScanner;
import com.knowledge.cleancode.ch01_naming.good.Cell;
import com.knowledge.cleancode.ch01_naming.good.Cell.Status;
import com.knowledge.cleancode.ch01_naming.good.FlaggedCellFinder;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FlaggedCellFinderTest {

    @Test
    void shouldFindOnlyFlaggedCells() {
        List<Cell> gameBoard = List.of(
                new Cell(0, 0, Status.EMPTY),
                new Cell(0, 1, Status.FLAGGED),
                new Cell(1, 0, Status.MINE),
                new Cell(1, 1, Status.FLAGGED)
        );

        FlaggedCellFinder finder = new FlaggedCellFinder();
        List<Cell> flaggedCells = finder.findFlaggedCells(gameBoard);

        assertEquals(2, flaggedCells.size());
        assertEquals(new Cell(0, 1, Status.FLAGGED), flaggedCells.get(0));
        assertEquals(new Cell(1, 1, Status.FLAGGED), flaggedCells.get(1));
    }

    @Test
    void badScannerProducesSameCountButHardToRead() {
        List<int[]> rawBoard = List.of(
                new int[]{0},
                new int[]{4},
                new int[]{2},
                new int[]{4}
        );

        BadBoardScanner scanner = new BadBoardScanner();
        assertEquals(2, scanner.getThem(rawBoard).size());
    }
}
