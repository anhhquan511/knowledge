package com.knowledge.patterns.decorator;

public class InMemoryDataSource implements DataSource {

    private String storedData = "";

    @Override
    public void writeData(String data) {
        this.storedData = data;
    }

    @Override
    public String readData() {
        return storedData;
    }
}
