package com.knowledge.solid.i_isp.exercise;

/**
 * BÀI TẬP THỰC HÀNH I — INTERFACE SEGREGATION PRINCIPLE (ISP)
 *
 * Fat Interface: Ép mọi loại Worker (kể cả RobotWorker) phải implement eat() và takeBreak().
 *
 * NHIỆM VỤ CỦA BẠN:
 * 1. Tách Worker thành các Role Interface nhỏ gọn:
 *    - Workable { String work(); }
 *    - Feedable { String eat(); }
 *    - Restable { String takeBreak(); } (hoặc gộp Breakable tùy ngữ cảnh)
 * 2. HumanWorker implement tất cả các interface phù hợp;
 *    RobotWorker chỉ implement Workable (có thể thêm Rechargeable nếu muốn).
 * 3. Cập nhật FactoryShiftManager để nhận List<Workable> cho ca làm việc
 *    và List<Feedable> cho giờ ăn trưa -> không còn phải check instanceof hay hứng UnsupportedOperationException!
 * 4. Cập nhật WorkerIspTest cho xanh 100%.
 */
public interface Worker {
    String work();
    String eat();
    String takeBreak();
}
