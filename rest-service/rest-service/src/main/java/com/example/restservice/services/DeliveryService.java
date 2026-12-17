package com.example.restservice.services;

import com.example.restservice.Database.OrderStatus;
import com.example.restservice.respondOk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@RestController("deliveryService")
public class DeliveryService {
    @Autowired
    private respondOk acknowledgement;

    @Autowired
    private DeliveryWebhookSender sender;

    public record Order(String orderId, OrderStatus status) {}

    @PostMapping("/service/delivery")
    public String ping(@RequestBody Order order) {
        if (order.status() == OrderStatus.PICKED_UP || order.status() == OrderStatus.DELIVERED) {
            sender.forward(order);
        }
        return acknowledgement.respondOk();
    }
}

@Service
class DeliveryWebhookSender {
    @Autowired
    private RestClient restClient;

    public void forward(DeliveryService.Order order) {
        restClient.post().uri("/webhook/delivery").body(order).retrieve().toBodilessEntity();
    }
}
