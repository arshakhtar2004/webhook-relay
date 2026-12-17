package com.example.restservice;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Database {
    public enum OrderStatus {
        CREATED, PACKED, PICKED_UP, DELIVERED
    }

    public record OrderEvent(String name, Instant timestamp) {}

    private final String orderId;
    private final int productId;
    private final int quantity;
    String handlingCode;
    String pincode;
    boolean customerNotified;
    OrderStatus currentStatus = OrderStatus.CREATED;
    final List<OrderEvent> eventHistory = new ArrayList<>();

    public Database(String orderId, int productId, int quantity) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        eventHistory.add(new OrderEvent("CREATED", Instant.now()));
    }

    public void updateWarehouse(String handlingCode, OrderStatus status) {
        this.handlingCode = handlingCode;
        this.currentStatus = status;
        recordEvent(status.name());
    }

    public void updateDelivery(OrderStatus status) {
        currentStatus = status;
        recordEvent(status.name());
    }

    public void updateCustomer() {
        customerNotified = true;
        recordEvent("CUSTOMER_NOTIFIED");
    }

    public void recordEvent(String event) {
        eventHistory.add(new OrderEvent(event, Instant.now()));
    }

}

