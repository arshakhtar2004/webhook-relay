package com.example.restservice.webhook;

import com.example.restservice.respondOk;
import com.example.restservice.services.AppService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@RestController("appWebhook")
public class AppWebhook {

    @Autowired
    private respondOk acknowledgement;

    @Autowired
    private WarehouseServiceSender warehouseServiceSender;

    @PostMapping("/webhook/ping")
    public String ping(@RequestBody AppService.Order order) {
        warehouseServiceSender.forward(order);
        return acknowledgement.respondOk();
    }
}

@Service
class WarehouseServiceSender {

    @Autowired
    private RestClient restClient;

    @Async
    public void forward(AppService.Order body) {
        var request = restClient.post().uri("/service/newOrder");
        request.body(body).retrieve().toBodilessEntity();
    }
}
