package com.example.restservice.services;

import com.example.restservice.OrderStore;
import com.example.restservice.respondOk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController("customerService")
public class CustomerService {
    @Autowired
    private respondOk acknowledgement;

    @Autowired
    private OrderStore order1;

    public record Order(String orderId) {}

    @PostMapping("/service/notification")
    public String ping(@RequestBody Order order) {
        order1.updateCustomer(order.orderId());
        return acknowledgement.respondOk();
    }
}
