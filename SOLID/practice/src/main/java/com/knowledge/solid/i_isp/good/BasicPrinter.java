package com.knowledge.solid.i_isp.good;

/**
 * Máy in cơ bản chỉ implement đúng interface Printer mà nó thực sự hỗ trợ.
 */
public class BasicPrinter implements Printer {
    @Override
    public String print(String document) {
        return "Printing: " + document;
    }
}
