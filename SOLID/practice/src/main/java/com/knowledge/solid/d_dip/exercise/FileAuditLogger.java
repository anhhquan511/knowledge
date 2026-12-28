package com.knowledge.solid.d_dip.exercise;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Chi tiết cấp thấp: Ghi audit log cụ thể.
 */
public class FileAuditLogger {

    private final List<String> entries = new ArrayList<>();

    public void writeLog(String message) {
        entries.add("[FILE_LOG] " + message);
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}
