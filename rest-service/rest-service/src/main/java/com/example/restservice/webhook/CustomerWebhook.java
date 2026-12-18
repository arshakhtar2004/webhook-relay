package com.example.restservice.webhook;

import com.example.restservice.OrderStore;
import com.example.restservice.respondOk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController("customerWebhook")
public class CustomerWebhook {
    @Autowired
    private respondOk acknowledgement;

    @Autowired
    private OrderStore order1;

    @PostMapping("/webhook/notification")
    public ResponseEntity<String> ping(@RequestBody String orderId) {
        valuesdena(orderId);
        return acknowledgement.respondOk();
    }

    @PostMapping("/valuedena")
    public void valuesdena(@RequestParam("orderId") String orderId) {
        Map<String, Object> values;
        synchronized (order1) {
            values = order1.getValuesInitialised(orderId);
        }
        values.forEach((name, value) -> {
            if (value != null) System.out.println(name + " = " + value);
        });
    }
}
