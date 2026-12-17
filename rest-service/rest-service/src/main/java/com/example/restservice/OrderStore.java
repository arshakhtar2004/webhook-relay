package com.example.restservice;

import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderStore {
    ConcurrentHashMap<String, Database> OrderDirectory = new ConcurrentHashMap<>();

    public void createOrder(String orderId, int productId, int quantity) {
        Database order = new Database(orderId, productId, quantity);
        OrderDirectory.put(orderId, order);
    }

    public void WareHouseUpdate(String orderId, String code) {
        OrderDirectory.get(orderId).updateWarehouse(code, Database.OrderStatus.PACKED);
    }

    public void updateDelivery(String orderId, Database.OrderStatus status) {
        OrderDirectory.get(orderId).updateDelivery(status);
    }

    public void updateCustomer(String orderId) {
        OrderDirectory.get(orderId).updateCustomer();
    }

    public Map<String, Object> getValuesInitialised(String orderId) {
        Database order = OrderDirectory.get(orderId);
        Map<String, Object> values = new LinkedHashMap<>();
        if (order == null) return values;

        try {
            for (Field field : order.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                values.put(field.getName(), field.get(order));
            }
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        return values;
    }
}
