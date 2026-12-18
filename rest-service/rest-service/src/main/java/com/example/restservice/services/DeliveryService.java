package com.example.restservice.services;

import com.example.restservice.OrderStore;
import com.example.restservice.respondOk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

@RestController("deliveryService")
public class DeliveryService {
    @Autowired
    private respondOk acknowledgement;

    @Autowired
    private OrderStore order1;

    @Autowired
    private DeliveryWebhookSender sender;

    public record Order(String orderId, int pincode) {}

    @PostMapping("/service/delivery/received")
    public ResponseEntity<String> receive(@RequestBody WarehouseService.Order order) {
        return acknowledgement.respondOk();
    }

    @PostMapping("/service/delivery")
    public ResponseEntity<String> ping(@RequestBody Order order){
        synchronized (order1) {
            order1.updateDelivery(order.orderId(), order.pincode());
        }
        sender.forward(order);
        return acknowledgement.respondOk();
    }
}

@Service
class DeliveryWebhookSender {
    @Autowired
    private RestClient restClient;

    @Async
    public void forward(DeliveryService.Order order) {
        restClient.post().uri("/webhook/delivery").body(order).retrieve().toBodilessEntity();
    }
}
