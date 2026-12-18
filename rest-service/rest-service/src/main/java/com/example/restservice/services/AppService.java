package com.example.restservice.services;

import com.example.restservice.OrderStore;
import com.example.restservice.respondOk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

@RestController("appService")
public class AppService {
    @Autowired
    private respondOk acknowledgement;

    @Autowired
    private OrderStore order1;

    @Autowired
    private AppWebhookSender sender;

    public record Order(String orderId, int productId, int quantity) {}

    @PostMapping("/service/ping")
    public ResponseEntity<String> ping(@RequestBody Order order) {
        synchronized (order1) {
            order1.createOrder(order.orderId(), order.productId(), order.quantity());
        }
        sender.forward(order);
        return acknowledgement.respondOk();
    }
}

@Service
class AppWebhookSender {
    @Autowired
    private RestClient restClient;

    @Async
    public void forward(AppService.Order order) {
        restClient.post().uri("/webhook/ping").body(order).retrieve().toBodilessEntity();
    }
}
