package com.knowledge.patterns.decorator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LoggingDecorator extends DataSourceDecorator {

    private final List<String> auditLogs = new ArrayList<>();

    public LoggingDecorator(DataSource wrappee) {
        super(wrappee);
    }

    @Override
    public void writeData(String data) {
        auditLogs.add("WRITE length=" + data.length());
        super.writeData(data);
    }

    @Override
    public String readData() {
        String data = super.readData();
        auditLogs.add("READ length=" + data.length());
        return data;
    }

    public List<String> getAuditLogs() {
        return Collections.unmodifiableList(auditLogs);
    }
}
