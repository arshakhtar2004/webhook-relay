package com.example.restservice.webhook;

import com.example.restservice.respondOk;
import com.example.restservice.services.AppService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController("appWebhook")
public class AppWebhook {
    @Autowired
    private respondOk acknowledgement;

    @Autowired
    private WarehouseServiceSender sender;

    @PostMapping("/webhook/ping")
    public ResponseEntity<String> ping(@RequestBody AppService.Order order) {
        sender.forward(order);
        return acknowledgement.respondOk();
    }
}

@Service
class WarehouseServiceSender {
    @Autowired
    private RestClient restClient;

    @Async
    public void forward(AppService.Order order) {
        restClient.post().uri("/service/newOrder/received").body(order).retrieve().toBodilessEntity();
    }
}
