package com.example.restservice;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class AppWebHook {

    private final RestClient restClient = RestClient.create();

    @PostMapping("/ping")
    public StageResult newOrder(@RequestParam(defaultValue = "App") String content,
                              @RequestParam(defaultValue = "1000") int id) {
        AppClient out = new AppClient(content, id + 1);

        StageResult warehouseReply = forwardToWarehouse(out);

        return new StageResult("App", out.content(),  out.id(), warehouseReply);
    }
    StageResult forwardToWarehouse(AppClient out) {
        StageResult reply = restClient.post()
                .uri("http://localhost:8080/newOrder?id="+out.id()+"&content="+out.content())
                .retrieve()
                .body(StageResult.class);
        return reply;
    }
}