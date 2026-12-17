package com.example.restservice.services;

import com.example.restservice.OrderStore;
import com.example.restservice.respondOk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@RestController("appService")
public class AppService {
    @Autowired
    private respondOk acknowledgement;

    @Autowired
    private OrderStore order1;

    @Autowired
    private AppWebhookSender appWebhookSender;

    public record Order( String orderId, int productId, int quantity) {}

    @PostMapping("/service/ping")
    public String ping(@RequestBody Order order) {
        order1.createOrder(order.orderId, order.productId, order.quantity);
        appWebhookSender.forward(order);
        return acknowledgement.respondOk();
    }
}
@Service
class AppWebhookSender {

    @Autowired
    private RestClient restClient;

    @Async
    public void forward(AppService.Order body) {
        var request = restClient.post().uri("/webhook/ping");
        request.body(body).retrieve().toBodilessEntity();
    }
}
