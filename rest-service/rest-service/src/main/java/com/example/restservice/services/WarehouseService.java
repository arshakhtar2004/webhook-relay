package com.example.restservice.services;

import com.example.restservice.OrderStore;
import com.example.restservice.respondOk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController("warehouseService")
public class WarehouseService {
    @Autowired
    private respondOk acknowledgement;

    @Autowired
    private OrderStore order1;

    @Autowired
    private WarehouseWebhookSender sender;

    public record Order(String orderId, String handlingCode) {}

    @PostMapping("/service/newOrder/received")
    public ResponseEntity<String> receive(@RequestBody AppService.Order order) {
        return acknowledgement.respondOk();
    }

    @PostMapping("/service/newOrder")
    public ResponseEntity<String> ping(@RequestBody Order order) {
        synchronized (order1) {
            order1.updateWarehouse(order.orderId(), order.handlingCode());
        }
        sender.forward(order);
        return acknowledgement.respondOk();
    }
}

@Service
class WarehouseWebhookSender {
    @Autowired
    private RestClient restClient;

    @Async
    public void forward(WarehouseService.Order order) {
        restClient.post().uri("/webhook/newOrder").body(order).retrieve().toBodilessEntity();
    }
}
