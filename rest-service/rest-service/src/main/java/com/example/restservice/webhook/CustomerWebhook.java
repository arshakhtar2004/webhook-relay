package com.example.restservice.webhook;

import com.example.restservice.respondOk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController("customerWebhook")
public class CustomerWebhook {

    @Autowired
    private respondOk acknowledgement;

    @PostMapping("/webhook/notification")
    public String newOrder(@RequestBody byte[] body) {
        return acknowledgement.respondOk();
    }
}
