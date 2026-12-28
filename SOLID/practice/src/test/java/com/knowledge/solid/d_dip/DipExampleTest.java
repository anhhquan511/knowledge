package com.knowledge.solid.d_dip;

import com.knowledge.solid.d_dip.bad.BadOrderService;
import com.knowledge.solid.d_dip.good.EmailNotificationSender;
import com.knowledge.solid.d_dip.good.InMemoryOrderRepository;
import com.knowledge.solid.d_dip.good.NotificationSender;
import com.knowledge.solid.d_dip.good.Order;
import com.knowledge.solid.d_dip.good.OrderService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DipExampleTest {

    @Test
    void goodOrderServiceCanSwapImplementationsEasilyViaConstructorInjection() {
        InMemoryOrderRepository repository = new InMemoryOrderRepository();

        // Dùng Email sender
        OrderService emailOrderService = new OrderService(repository, new EmailNotificationSender());
        String emailResult = emailOrderService.placeOrder(new Order("ORD-1", "a@example.com", 250_000));
        assertEquals("EMAIL_TO[a@example.com]: Order ORD-1 confirmed: 250000.0", emailResult);
        assertTrue(repository.findById("ORD-1").isPresent());

        // Đổi sang SMS/Fake sender trong Unit Test mà KHÔNG sửa OrderService!
        NotificationSender smsSender = (recipient, msg) -> "SMS_TO[" + recipient + "]: " + msg;
        OrderService smsOrderService = new OrderService(repository, smsSender);
        String smsResult = smsOrderService.placeOrder(new Order("ORD-2", "0901234567", 500_000));
        assertEquals("SMS_TO[0901234567]: Order ORD-2 confirmed: 500000.0", smsResult);
        assertTrue(repository.findById("ORD-2").isPresent());
    }

    @Test
    void badOrderServiceIsTightlyCoupledToConcreteDetails() {
        BadOrderService badService = new BadOrderService();
        String result = badService.placeOrder("ORD-1", "a@example.com", 250_000);

        assertEquals("SMTP_TO[a@example.com]: Order ORD-1 confirmed: 250000.0", result);
        assertEquals(1, badService.getSavedRows().size());
    }
}
