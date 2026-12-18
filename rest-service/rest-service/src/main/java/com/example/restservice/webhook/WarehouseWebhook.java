package com.example.restservice.webhook;

import com.example.restservice.respondOk;
import com.example.restservice.services.WarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController("warehouseWebhook")
public class WarehouseWebhook {
    @Autowired
    private respondOk acknowledgement;

    @Autowired
    private DeliveryServiceSender sender;

    @PostMapping("/webhook/newOrder")
    public ResponseEntity<String> ping(@RequestBody WarehouseService.Order order) {
        sender.forward(order);
        return acknowledgement.respondOk();
    }
}

@Service
class DeliveryServiceSender {
    @Autowired
    private RestClient restClient;

    @Async
    public void forward(WarehouseService.Order order) {
        restClient.post().uri("/service/delivery/received")
                .body(order).retrieve().toBodilessEntity();
    }
}
