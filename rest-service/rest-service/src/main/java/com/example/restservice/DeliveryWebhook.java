package com.example.restservice;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class DeliveryWebhook {

    private static final String template = "Hi. %s";
    private final RestClient restClient = RestClient.create();

    @PostMapping("/newDelivery")
    public StageResult newDelivery(@RequestParam(defaultValue = "WareHouse") String content,
                                      @RequestParam(defaultValue = "3000") int id){
        DeliveryClient out = new DeliveryClient(content, id + 1);

        StageResult newDelivery = forwardToCustomer(out);

        return new StageResult("Delivery",out.content(),out.id(),newDelivery);
    }
    StageResult forwardToCustomer(DeliveryClient out){
        StageResult reply = restClient.post()
                .uri("http://localhost:8080/Delivered?id="+out.id()+"&content="+out.content())
                .retrieve()
                .body(StageResult.class);
        return reply;
    }
}