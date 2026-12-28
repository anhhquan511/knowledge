package com.knowledge.solid.l_lsp.bad;

/**
 * VÍ DỤ VI PHẠM LSP (Liskov Substitution Principle):
 * Lớp cha BadRectangle hứa rằng width và height có thể thay đổi độc lập.
 */
public class BadRectangle {

    protected int width;
    protected int height;

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int area() {
        return width * height;
    }
}
