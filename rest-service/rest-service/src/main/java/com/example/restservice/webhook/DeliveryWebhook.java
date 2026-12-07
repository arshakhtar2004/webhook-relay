package com.example.restservice.webhook;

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

@RestController("deliveryWebhook")
public class DeliveryWebhook {

    @Autowired
    private respondOk acknowledgement;

    @Autowired
    private CustomerServiceSender sender;

    @PostMapping("/webhook/delivery")
    public String ping(@RequestBody byte[] body,
                       @RequestHeader(value = "Content-Type", required = false) MediaType contentType) {
        sender.forward(body, contentType);
        return acknowledgement.respondOk();
    }
}

@Service
class CustomerServiceSender {

    @Autowired
    private RestClient restClient;

    @Async
    public void forward(byte[] body, MediaType contentType) {
        var request = restClient.post().uri("/service/notification");
        if (contentType != null) {
            request.contentType(contentType);
        }
        request.body(body).retrieve().toBodilessEntity();
    }
}
