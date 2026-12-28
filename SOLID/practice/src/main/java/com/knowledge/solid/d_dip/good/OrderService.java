package com.knowledge.solid.d_dip.good;

/**
 * Module cấp cao chỉ phụ thuộc vào abstraction (OrderRepository, NotificationSender)
 * được tiêm từ ngoài qua constructor (Constructor Injection).
 */
public class OrderService {

    private final OrderRepository orderRepository;
    private final NotificationSender notificationSender;

    public OrderService(OrderRepository orderRepository, NotificationSender notificationSender) {
        this.orderRepository = orderRepository;
        this.notificationSender = notificationSender;
    }

    public String placeOrder(Order order) {
        orderRepository.save(order);
        return notificationSender.send(
                order.customerEmail(),
                "Order " + order.id() + " confirmed: " + order.amount()
        );
    }
}
