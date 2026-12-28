package com.knowledge.solid.l_lsp.good;

public record Square(int side) implements Shape {
    @Override
    public int area() {
        return side * side;
    }
}
