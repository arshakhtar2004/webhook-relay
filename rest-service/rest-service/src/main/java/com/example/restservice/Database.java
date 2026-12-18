package com.example.restservice;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Database {
    public enum OrderStatus {
        CREATED, PACKED, DELIVERED
    }

    public record OrderEvent(String name, Instant timestamp) {}

    private final String orderId;
    private final int productId;
    private final int quantity;
    String handlingCode;
    Integer pincode;
    boolean customerNotified;
    OrderStatus currentStatus = OrderStatus.CREATED;
    final List<OrderEvent> eventHistory = new ArrayList<>();

    public Database(String orderId, int productId, int quantity) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
        recordEvent(currentStatus.name());
    }

    public void updateWarehouse(String handlingCode) {
        this.handlingCode = handlingCode;
        this.currentStatus = OrderStatus.PACKED;
        recordEvent(currentStatus.name());
    }

    public void updateDelivery(int pincode) {
        this.pincode = pincode;
        this.currentStatus = OrderStatus.DELIVERED;
        recordEvent(currentStatus.name());
    }

    public void updateCustomer() {
        this.customerNotified = true;
        recordEvent("CUSTOMER_NOTIFIED");
    }

    private void recordEvent(String event) {
        eventHistory.add(new OrderEvent(event, Instant.now()));
    }
}
