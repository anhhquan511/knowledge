package com.knowledge.solid.l_lsp;

import com.knowledge.solid.l_lsp.bad.BadRectangle;
import com.knowledge.solid.l_lsp.bad.BadSquare;
import com.knowledge.solid.l_lsp.good.Rectangle;
import com.knowledge.solid.l_lsp.good.Shape;
import com.knowledge.solid.l_lsp.good.Square;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class LspExampleTest {

    @Test
    void badSquareBreaksRectangleContractWhenSubstituted() {
        BadRectangle normalRect = new BadRectangle();
        normalRect.setWidth(5);
        normalRect.setHeight(4);
        assertEquals(20, normalRect.area());

        // Thay thế BadRectangle bằng BadSquare -> kỳ vọng 5 * 4 = 20 nhưng kết quả bị sai thành 16!
        BadRectangle substitutedSquare = new BadSquare();
        substitutedSquare.setWidth(5);
        substitutedSquare.setHeight(4);
        assertNotEquals(20, substitutedSquare.area());
        assertEquals(16, substitutedSquare.area());
    }

    @Test
    void goodShapesAreFullySubstitutableThroughCommonAbstraction() {
        List<Shape> shapes = List.of(
                new Rectangle(5, 4),
                new Square(4)
        );

        int totalArea = shapes.stream().mapToInt(Shape::area).sum();
        assertEquals(36, totalArea);
    }
}
