package com.knowledge.solid.i_isp.bad;

/**
 * Máy in cơ bản bị ép implement scan() và fax() dù phần cứng không có,
 * dẫn tới phải ném UnsupportedOperationException.
 */
public class BadBasicPrinter implements BadMultiFunctionDevice {

    @Override
    public String print(String document) {
        return "Printing: " + document;
    }

    @Override
    public String scan(String document) {
        throw new UnsupportedOperationException("Basic printer does not support scanning");
    }

    @Override
    public String fax(String document) {
        throw new UnsupportedOperationException("Basic printer does not support faxing");
    }
}
