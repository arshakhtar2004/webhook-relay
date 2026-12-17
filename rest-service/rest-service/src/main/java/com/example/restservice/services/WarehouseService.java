package com.example.restservice.services;

import com.example.restservice.OrderStore;
import com.example.restservice.respondOk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@RestController("warehouseService")
public class WarehouseService {
    @Autowired
    private respondOk acknowledgement;

    @Autowired
    private OrderStore order1;

    @Autowired
    private WarehouseWebhookSender warehouseWebhookSender;

    public record Order(String orderId, String handlingCode) {}

    @PostMapping("/service/newOrder")
    public String ping(@RequestBody WarehouseService.Order order) {

        if (order.handlingCode() != null) {
            order1.WareHouseUpdate(order.orderId(), order.handlingCode());
            warehouseWebhookSender.forward(order);
        }
        return acknowledgement.respondOk();
    }

    @PostMapping("/valuedena")
    public void valuesdena(@RequestParam("orderId") String orderId) {
        order1.getValuesInitialised(orderId).forEach((name, value) -> {
            if (value != null) System.out.println(name + " = " + value);
        });
    }
}

@Service
class WarehouseWebhookSender {

    @Autowired
    private RestClient restClient;

    @Async
    public void forward(WarehouseService.Order order) {
        var request = restClient.post().uri("/webhook/newOrder");
        request.body(order).retrieve().toBodilessEntity();
    }
}
