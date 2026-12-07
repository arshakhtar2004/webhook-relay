package com.example.restservice.services;

import com.example.restservice.respondOk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.client.RestClient;

@RestController("warehouseService")
public class WarehouseService {

    @Autowired
    private respondOk acknowledgement;

    @Autowired
    private WarehouseWebhookSender sender;

    @PostMapping("/service/newOrder")
    public String newOrder(@RequestBody byte[] body,
                          @RequestHeader(value = "Content-Type", required = false) MediaType contentType) {
        sender.forward(body, contentType);
        return acknowledgement.respondOk();
    }
}

@Service
class WarehouseWebhookSender {

    @Autowired
    private RestClient restClient;

    @Async
    public void forward(byte[] body, MediaType contentType) {
        var request = restClient.post().uri("/webhook/newOrder");
        if (contentType != null) {
            request.contentType(contentType);
        }
        request.body(body).retrieve().toBodilessEntity();
    }
}
