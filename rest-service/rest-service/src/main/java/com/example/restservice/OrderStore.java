package com.example.restservice;

import com.example.restservice.Database.OrderStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderStore {
    private final ConcurrentHashMap<String, Database> orderDirectory = new ConcurrentHashMap<>();

    public void createOrder(String orderId, int productId, int quantity) {
        checkOrderId(orderId);
        if (productId <= 0 || quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid product or quantity");
        }
        if (orderDirectory.containsKey(orderId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order already exists");
        }
        orderDirectory.put(orderId, new Database(orderId, productId, quantity));
    }

    public void updateWarehouse(String orderId, String handlingCode) {
        if (handlingCode == null || handlingCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing handling code");
        }
        Database order = checkStatus(orderId, OrderStatus.CREATED);
        order.updateWarehouse(handlingCode);
    }

    public void updateDelivery(String orderId, int pincode) {
        if (pincode <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pincode");
        }
        Database order = checkStatus(orderId, OrderStatus.PACKED);
        order.updateDelivery(pincode);
    }

    public void updateCustomer(String orderId) {
        Database order = checkStatus(orderId, OrderStatus.DELIVERED);
        if (order.customerNotified) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Customer already notified");
        }
        order.updateCustomer();
    }

    private void checkOrderId(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing order ID");
        }
    }

    private Database getOrder(String orderId) {
        checkOrderId(orderId);
        Database order = orderDirectory.get(orderId);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        }
        return order;
    }

    private Database checkStatus(String orderId, OrderStatus expected) {
        checkOrderId(orderId);
        Database order = getOrder(orderId);
        if (order.currentStatus != expected) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid order state");
        }
        return order;
    }

    public Map<String, Object> getValuesInitialised(String orderId) {
        Database order = getOrder(orderId);
        Map<String, Object> values = new LinkedHashMap<>();

        try {
            for (Field field : Database.class.getDeclaredFields()) {
                field.setAccessible(true);
                Object value = field.get(order);
                values.put(field.getName(), value instanceof List<?> list ? List.copyOf(list) : value);
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
        return values;
    }
}
