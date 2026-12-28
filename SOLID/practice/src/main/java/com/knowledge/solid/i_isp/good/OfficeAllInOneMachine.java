package com.knowledge.solid.i_isp.good;

/**
 * Máy văn phòng đa năng dễ dàng kết hợp nhiều Role Interface nhỏ gọn.
 */
public class OfficeAllInOneMachine implements Printer, Scanner, FaxMachine {

    @Override
    public String print(String document) {
        return "Office printing: " + document;
    }

    @Override
    public String scan(String document) {
        return "Office scanning: " + document;
    }

    @Override
    public String fax(String document) {
        return "Office faxing: " + document;
    }
}
