package com.example.restservice.webhook;

import com.example.restservice.respondOk;
import com.example.restservice.services.CustomerService;
import com.example.restservice.services.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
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
    private CustomerServiceSender sender;

    @PostMapping("/webhook/delivery")
    public ResponseEntity<String> ping(@RequestBody DeliveryService.Order order) {
        sender.forward(new CustomerService.Order(order.orderId()));
        return acknowledgement.respondOk();
    }
}

@Service
class CustomerServiceSender {
    @Autowired
    private RestClient restClient;

    @Async
    public void forward(CustomerService.Order order) {
        restClient.post().uri("/service/notification").body(order).retrieve().toBodilessEntity();
    }
}
