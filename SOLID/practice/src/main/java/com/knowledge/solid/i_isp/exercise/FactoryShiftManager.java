package com.knowledge.solid.i_isp.exercise;

import java.util.List;

/**
 * Quản lý ca làm việc trong nhà máy.
 * Hiện tại nếu truyền danh sách Worker có cả HumanWorker và RobotWorker vào startLunchBreak(),
 * chương trình sẽ bị ném UnsupportedOperationException!
 */
public class FactoryShiftManager {

    public List<String> startWorkShift(List<Worker> workers) {
        return workers.stream()
                .map(Worker::work)
                .toList();
    }

    public List<String> startLunchBreak(List<Worker> workers) {
        return workers.stream()
                .map(Worker::eat)
                .toList();
    }
}
