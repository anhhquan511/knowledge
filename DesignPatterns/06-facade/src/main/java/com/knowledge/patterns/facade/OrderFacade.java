package com.knowledge.patterns.facade;

import java.util.Objects;

/**
 * Facade: cung cấp một điểm gọi đơn giản placeOrder(...) thay vì bắt client tự điều phối
 * 4 subsystem và tự xử lý rollback khi có lỗi.
 */
public class OrderFacade {

    private final InventoryService inventoryService;
    private final PaymentService paymentService;
    private final ShippingService shippingService;
    private final NotificationService notificationService;

    public OrderFacade(
            InventoryService inventoryService,
            PaymentService paymentService,
            ShippingService shippingService,
            NotificationService notificationService
    ) {
        this.inventoryService = Objects.requireNonNull(inventoryService);
        this.paymentService = Objects.requireNonNull(paymentService);
        this.shippingService = Objects.requireNonNull(shippingService);
        this.notificationService = Objects.requireNonNull(notificationService);
    }

    public OrderConfirmation placeOrder(OrderRequest request) {
        Objects.requireNonNull(request, "OrderRequest must not be null");

        if (!inventoryService.reserveStock(request.productSku(), request.quantity())) {
            return new OrderConfirmation(false, null, "Out of stock for SKU: " + request.productSku());
        }

        boolean paid = paymentService.charge(request.customerEmail(), request.totalAmount());
        if (!paid) {
            // Rollback tồn kho khi thanh toán thất bại
            inventoryService.releaseStock(request.productSku(), request.quantity());
            return new OrderConfirmation(false, null, "Payment declined; reserved stock released");
        }

        String trackingCode = shippingService.createShipment(
                request.productSku(),
                request.quantity(),
                request.shippingAddress()
        );
        notificationService.sendOrderConfirmation(request.customerEmail(), trackingCode);

        return new OrderConfirmation(true, trackingCode, "Order placed successfully");
    }
}
