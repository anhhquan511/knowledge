package com.knowledge.solid.l_lsp.bad;

/**
 * BadSquare kế thừa BadRectangle nhưng override setWidth/setHeight làm thay đổi cả hai cạnh,
 * phá vỡ kỳ vọng của client sử dụng BadRectangle!
 */
public class BadSquare extends BadRectangle {

    @Override
    public void setWidth(int width) {
        this.width = width;
        this.height = width;
    }

    @Override
    public void setHeight(int height) {
        this.width = height;
        this.height = height;
    }
}
