package com.knowledge.solid.l_lsp.good;

public record Rectangle(int width, int height) implements Shape {
    @Override
    public int area() {
        return width * height;
    }
}
