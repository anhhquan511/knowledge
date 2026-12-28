package com.knowledge.solid.i_isp.exercise;

public class HumanWorker implements Worker {

    private final String name;

    public HumanWorker(String name) {
        this.name = name;
    }

    @Override
    public String work() {
        return name + " is assembling products";
    }

    @Override
    public String eat() {
        return name + " is having lunch";
    }

    @Override
    public String takeBreak() {
        return name + " is taking a 15-minute break";
    }
}
