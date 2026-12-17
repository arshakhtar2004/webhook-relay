package com.example.restservice.webhook;

import com.example.restservice.OrderStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class DepartmentWebhook {
    @Autowired
    private OrderStore order1;

    @PostMapping("/webhook/department")
    public Map<String, Object> viewOrder(@RequestParam("orderId") String orderId) {
        return order1.getValuesInitialised(orderId);
    }
}
