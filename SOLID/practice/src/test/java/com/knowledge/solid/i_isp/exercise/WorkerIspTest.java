package com.knowledge.solid.i_isp.exercise;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Bộ Unit Test cho bài tập ISP (Worker, HumanWorker, RobotWorker).
 *
 * Lưu ý test thứ 2 (robotWorkerCurrentlyViolatesIspWhenEating):
 * Đang minh họa hậu quả của Fat Interface `Worker`.
 * Sau khi bạn tách thành Workable, Feedable, Restable:
 * - startWorkShift(List<Workable>) chạy được cho cả HumanWorker và RobotWorker.
 * - startLunchBreak(List<Feedable>) chỉ nhận những đối tượng thực sự ăn trưa (HumanWorker).
 */
class WorkerIspTest {

    @Test
    void bothHumanAndRobotCanParticipateInWorkShift() {
        FactoryShiftManager shiftManager = new FactoryShiftManager();
        List<Worker> workers = List.of(
                new HumanWorker("An"),
                new RobotWorker("RX-78")
        );

        List<String> activities = shiftManager.startWorkShift(workers);

        assertEquals(List.of(
                "An is assembling products",
                "Robot RX-78 is welding frames"
        ), activities);
    }

    @Test
    void robotWorkerCurrentlyViolatesIspWhenEating() {
        FactoryShiftManager shiftManager = new FactoryShiftManager();
        List<Worker> workers = List.of(
                new HumanWorker("An"),
                new RobotWorker("RX-78")
        );

        // TODO (Sau khi refactor ISP): startLunchBreak chỉ nhận List<Feedable> để không bao giờ xảy ra lỗi này
        assertThrows(UnsupportedOperationException.class, () -> shiftManager.startLunchBreak(workers));
    }
}
