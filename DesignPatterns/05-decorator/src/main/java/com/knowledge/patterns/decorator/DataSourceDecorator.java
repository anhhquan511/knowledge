package com.knowledge.patterns.decorator;

import java.util.Objects;

public abstract class DataSourceDecorator implements DataSource {

    protected final DataSource wrappee;

    protected DataSourceDecorator(DataSource wrappee) {
        this.wrappee = Objects.requireNonNull(wrappee, "Wrapped DataSource must not be null");
    }

    @Override
    public void writeData(String data) {
        wrappee.writeData(data);
    }

    @Override
    public String readData() {
        return wrappee.readData();
    }
}
