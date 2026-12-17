package com.example.restservice.webhook;

import com.example.restservice.Database.OrderStatus;
import com.example.restservice.OrderStore;
import com.example.restservice.respondOk;
import com.example.restservice.services.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController("deliveryWebhook")
public class DeliveryWebhook {
    @Autowired
    private respondOk acknowledgement;

    @Autowired
    private OrderStore order1;

    @Autowired
    private CustomerServiceSender sender;

    @PostMapping("/webhook/delivery")
    public String ping(@RequestBody DeliveryService.Order order) {
        order1.updateDelivery(order.orderId(), order.status());
        if (order.status() == OrderStatus.DELIVERED) {
            sender.forward(order);
        }
        return acknowledgement.respondOk();
    }
}

@Service
class CustomerServiceSender {
    @Autowired
    private RestClient restClient;

    @Async
    public void forward(DeliveryService.Order order) {
        restClient.post().uri("/service/notification").body(order).retrieve().toBodilessEntity();
    }
}
