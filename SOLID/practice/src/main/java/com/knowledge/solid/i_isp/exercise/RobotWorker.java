package com.knowledge.solid.i_isp.exercise;

/**
 * VI PHẠM ISP (và kéo theo vi phạm LSP):
 * RobotWorker không ăn trưa và không nghỉ giải lao như người, nhưng bị interface Worker ép implement!
 */
public class RobotWorker implements Worker {

    private final String modelCode;

    public RobotWorker(String modelCode) {
        this.modelCode = modelCode;
    }

    @Override
    public String work() {
        return "Robot " + modelCode + " is welding frames";
    }

    @Override
    public String eat() {
        throw new UnsupportedOperationException("Robot does not eat");
    }

    @Override
    public String takeBreak() {
        throw new UnsupportedOperationException("Robot does not take human breaks");
    }
}
