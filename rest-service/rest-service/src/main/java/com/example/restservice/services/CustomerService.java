package com.example.restservice.services;

import com.example.restservice.OrderStore;
import com.example.restservice.respondOk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

@RestController("customerService")
public class CustomerService {
    @Autowired
    private respondOk acknowledgement;

    @Autowired
    private OrderStore order1;

    @Autowired
    private CustomerWebhookSender sender;

    public record Order(String orderId) {}

    @PostMapping("/service/notification")
    public ResponseEntity<String> ping(@RequestBody Order order) {
        synchronized (order1) {
            order1.updateCustomer(order.orderId());
        }
        sender.forward(order.orderId());
        return acknowledgement.respondOk();
    }
}

@Service
class CustomerWebhookSender {
    @Autowired
    private RestClient restClient;

    @Async
    public void forward(String order) {
        restClient.post().uri("/webhook/notification").body(order).retrieve().toBodilessEntity();
    }
}
