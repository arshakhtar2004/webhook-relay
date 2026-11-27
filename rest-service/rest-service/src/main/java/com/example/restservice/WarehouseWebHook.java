package com.example.restservice;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class WarehouseWebHook {

        private static final String template = "Hello, %s!";
        private final RestClient restClient = RestClient.create() ;

        @PostMapping("/newOrder")
        public StageResult newOrder(@RequestParam(defaultValue = "App") String content,
                                        @RequestParam(defaultValue = "2000") int id) {
                WarehouseClient out = new WarehouseClient(content, id + 1);

                StageResult newOrder = forwardToDelivery(out);

                return new StageResult("Warehouse",out.content(),out.id(),newOrder);
        }
        StageResult forwardToDelivery(WarehouseClient out) {
                StageResult reply = restClient.post()
                        .uri("http://localhost:8080/newDelivery?id="+out.id()+"&content="+out.content())
                        .retrieve()
                        .body(StageResult.class);
                return reply;
        }
}